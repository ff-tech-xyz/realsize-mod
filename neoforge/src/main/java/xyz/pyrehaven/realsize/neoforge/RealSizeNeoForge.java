package xyz.pyrehaven.realsize.neoforge;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import xyz.pyrehaven.realsize.RealSizeMod;

/** NeoForge start-up: forward NeoForge's server events to the shared code. */
@Mod(RealSizeMod.MOD_ID)
public final class RealSizeNeoForge {
    public RealSizeNeoForge() {
        RealSizeMod.init(FMLPaths.CONFIGDIR.get());
        var bus = NeoForge.EVENT_BUS;
        // About-to-start runs before any world or entity loads (same moment as Fabric's SERVER_STARTING).
        bus.addListener(ServerAboutToStartEvent.class, event -> RealSizeMod.onServerStarting(event.getServer()));
        bus.addListener(ServerStartedEvent.class, event -> RealSizeMod.onServerStarted(event.getServer()));
        bus.addListener(RegisterCommandsEvent.class, event -> RealSizeMod.registerCommands(event.getDispatcher()));
        // With no player this is the end of a successful /reload (same as Fabric's END_DATA_PACK_RELOAD).
        bus.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                RealSizeMod.onDataPackReload(event.getPlayerList().getServer());
            }
        });
        bus.addListener(EntityJoinLevelEvent.class, event -> {
            if (event.getLevel() instanceof ServerLevel) {
                RealSizeMod.onEntityLoad(event.getEntity());
            }
        });
        bus.addListener(ServerStoppedEvent.class, event -> RealSizeMod.onServerStopped());
    }
}
