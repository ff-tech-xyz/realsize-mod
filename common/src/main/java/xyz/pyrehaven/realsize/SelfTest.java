package xyz.pyrehaven.realsize;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.pyrehaven.realsize.sizing.SizingPolicy;

/**
 * A quick check that the finished jar really works on this loader and Minecraft version.
 *
 * Only runs when the game is started with -Drealsize.selfTest=true (the neoforge-smoke and
 * fabric-smoke test runs do this). It spawns a few mobs, checks they got their RealSize size,
 * checks the spawn-space check and /realsize reload, makes Mixin apply every RealSize hook,
 * then prints REALSIZE SELF-TEST PASSED (or FAILED with reasons) and stops the server.
 */
final class SelfTest {
    private static final Logger LOGGER = LoggerFactory.getLogger("realsize/selftest");

    private SelfTest() {
    }

    private record Spawned(String id, LivingEntity living, double expected) {
    }

    static void onServerStarted(MinecraftServer server) {
        if (!Boolean.getBoolean("realsize.selfTest")) {
            return;
        }
        List<String> problems = new ArrayList<>();
        List<Spawned> spawned = new ArrayList<>();
        try {
            spawn(server, problems, spawned);
        } catch (Throwable error) {
            LOGGER.error("Self-test crashed", error);
            problems.add("crashed: " + error);
        }
        // Fabric sizes a new mob once its chunk has loaded its entities, which can be a few
        // ticks after the server starts. Wait (up to 10 seconds) from a separate thread so
        // the server keeps running normally meanwhile.
        Thread waiter = new Thread(() -> {
            for (int i = 0; i < 40; i++) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException ignored) {
                    break;
                }
                boolean ready = server.submit(() -> spawned.stream().allMatch(SelfTest::sized)).join();
                if (ready) {
                    break;
                }
            }
            server.execute(() -> finish(server, problems, spawned));
        }, "RealSize self-test");
        waiter.setDaemon(true);
        waiter.start();
    }

    private static boolean sized(Spawned s) {
        return Math.abs(s.living().getScale() - s.expected()) <= 1.0E-4;
    }

    private static void finish(MinecraftServer server, List<String> problems, List<Spawned> spawned) {
        try {
            check(server, problems, spawned);
        } catch (Throwable error) {
            LOGGER.error("Self-test crashed", error);
            problems.add("crashed: " + error);
        }
        if (problems.isEmpty()) {
            LOGGER.info("REALSIZE SELF-TEST PASSED");
        } else {
            LOGGER.error("REALSIZE SELF-TEST FAILED: {}", String.join("; ", problems));
        }
        server.halt(false);
    }

    private static void spawn(MinecraftServer server, List<String> problems, List<Spawned> spawned) {
        var sizing = RealSizeMod.currentSizing();
        if (sizing == null) {
            problems.add("settings were not loaded when the server started");
            return;
        }
        var config = sizing.config();
        var policy = new SizingPolicy(config.floor(), config.hostileFloor(), config.cap());
        var level = server.overworld();
        // Keep the test chunk loaded so new mobs are fully added (and the loader's
        // entity-load event fires) like in a normal world.
        level.setChunkForced(0, 0, true);
        level.getChunk(0, 0);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, 8, 8) + 1;

        for (String id : List.of("minecraft:bee", "minecraft:spider", "minecraft:chicken")) {
            Double rule = config.entityScales().get(id);
            if (rule == null) {
                problems.add(id + " has no rule in the config");
                continue;
            }
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(id));
            var entity = type.create(level, EntitySpawnReason.COMMAND);
            if (!(entity instanceof LivingEntity living)) {
                problems.add(id + " could not be created");
                continue;
            }
            living.setPos(8.5, y, 8.5);
            level.addFreshEntity(living);
            double expected = policy.multiplier(rule, type.getCategory() == MobCategory.MONSTER, 1.0);
            spawned.add(new Spawned(id, living, expected));

            AABB vanilla = type.getSpawnAABB(0.5, 64, 0.5);
            AABB checked = sizing.spawnBounds(type, vanilla);
            if (Math.abs(checked.getYsize() - vanilla.getYsize() * expected) > 1.0E-4) {
                problems.add(id + " spawn-space check not scaled");
            }
        }
    }

    private static void check(MinecraftServer server, List<String> problems, List<Spawned> spawned) throws Exception {
        for (var s : spawned) {
            if (!sized(s)) {
                problems.add(s.id() + " scale " + s.living().getScale() + ", expected " + s.expected());
            } else {
                LOGGER.info("{} -> scale {}", s.id(), s.expected());
            }
            s.living().discard();
        }

        var dispatcher = RealSizeMod.commandDispatcher();
        int reloaded = dispatcher == null ? -1
                : dispatcher.execute("realsize reload", server.createCommandSourceStack());
        if (reloaded != 1) {
            problems.add("/realsize reload returned " + reloaded);
        }

        // Make Mixin apply every RealSize hook now, so a hook that no longer fits this
        // Minecraft version fails here instead of later in someone's world.
        try {
            org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
        } catch (Throwable error) {
            problems.add("Mixin audit: " + error);
        }
    }
}
