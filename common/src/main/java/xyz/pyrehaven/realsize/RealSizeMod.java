package xyz.pyrehaven.realsize;

import com.mojang.brigadier.CommandDispatcher;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.pyrehaven.realsize.config.ConfigFile;
import xyz.pyrehaven.realsize.config.RealSizeConfig;
import xyz.pyrehaven.realsize.config.ResolvedSettings;
import xyz.pyrehaven.realsize.sizing.EntitySizing;

/**
 * RealSize's server side, shared by Fabric and NeoForge.
 *
 * Each loader's start-up class only forwards its own events here (server starting,
 * commands, datapack reload, entity load, server stopped), so both loaders behave the same.
 */
public final class RealSizeMod {
    public static final String MOD_ID = "realsize";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static Path configDir;
    private static EntitySizing sizing;
    // Minecraft 26.4 removed Commands.getDispatcher(), so keep the one the loader gives us.
    private static CommandDispatcher<CommandSourceStack> commandDispatcher;

    private RealSizeMod() {
    }

    public static EntitySizing currentSizing() {
        return sizing;
    }

    public static Path configFile() {
        return configDir.resolve("realsize.json");
    }

    /** Called by the loader when the mod starts. Safe to call more than once. */
    public static void init(Path loaderConfigDir) {
        if (configDir != null) {
            return;
        }
        configDir = loaderConfigDir;
        LOGGER.info("RealSize initialized; transient entity sizing lifecycle registered.");
    }

    /** Before any world or entity loads. */
    public static void onServerStarting(MinecraftServer server) {
        try {
            sizing = loadCandidate(server);
        } catch (IOException exception) {
            throw new UncheckedIOException("RealSize startup configuration failed", exception);
        }
    }

    public static void onServerStarted(MinecraftServer server) {
        SelfTest.onServerStarted(server);
    }

    /** The command dispatcher last handed to {@link #registerCommands}, or null before that. */
    static CommandDispatcher<CommandSourceStack> commandDispatcher() {
        return commandDispatcher;
    }

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        commandDispatcher = dispatcher;
        // Same as Commands.LEVEL_GAMEMASTERS, which moved in 26.4; this form exists in 26.1 to 26.4.
        dispatcher.register(Commands.literal("realsize")
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(Commands.literal("reload").executes(command -> reload(command.getSource()))));
    }

    /** After a successful /reload: tags may have changed, so re-resolve the active config. */
    public static void onDataPackReload(MinecraftServer server) {
        if (sizing == null) {
            return;
        }
        try {
            // Datapack reloads re-resolve the active config, not uncommitted disk edits.
            activate(server, resolve(server, sizing.config()));
        } catch (IllegalArgumentException exception) {
            LOGGER.error("RealSize tag reload failed; previous settings retained: {}", exception.getMessage());
        }
    }

    /** A server-side entity was spawned or loaded from disk. */
    public static void onEntityLoad(Entity entity) {
        if (sizing != null) {
            sizing.onLoad(entity);
        }
    }

    public static void onServerStopped() {
        sizing = null;
    }

    private static EntitySizing loadCandidate(MinecraftServer server) throws IOException {
        return ConfigFile.loadOrCreate(configFile(), LOGGER::warn, config -> resolve(server, config));
    }

    private static EntitySizing resolve(MinecraftServer server, RealSizeConfig config) {
        return new EntitySizing(ResolvedSettings.resolve(config,
                server.registryAccess().lookupOrThrow(Registries.ENTITY_TYPE), LOGGER::warn), LOGGER::warn);
    }

    static int reload(CommandSourceStack source) {
        EntitySizing candidate;
        try {
            candidate = loadCandidate(source.getServer());
        } catch (IOException exception) {
            source.sendFailure(Component.literal("RealSize reload failed; previous settings retained: " + exception.getMessage()));
            return 0;
        }
        activate(source.getServer(), candidate);
        source.sendSuccess(() -> Component.literal("RealSize reloaded; loaded mobs reconciled."), true);
        return 1;
    }

    private static void activate(MinecraftServer server, EntitySizing candidate) {
        if (!server.isSameThread()) {
            throw new IllegalStateException("RealSize settings must be activated on the server thread");
        }
        sizing = candidate;
        for (var level : server.getAllLevels()) {
            for (var entity : level.getAllEntities()) {
                sizing.reconcile(entity);
            }
        }
    }
}
