package xyz.pyrehaven.realsize.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import xyz.pyrehaven.realsize.RealSizeMod;

/** Fabric start-up: forward Fabric's server events to the shared code. */
public final class RealSizeFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RealSizeMod.init(FabricLoader.getInstance().getConfigDir());
        ServerLifecycleEvents.SERVER_STARTING.register(RealSizeMod::onServerStarting);
        ServerLifecycleEvents.SERVER_STARTED.register(RealSizeMod::onServerStarted);
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) ->
                RealSizeMod.registerCommands(dispatcher));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) -> {
            if (success) {
                RealSizeMod.onDataPackReload(server);
            }
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> RealSizeMod.onEntityLoad(entity));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> RealSizeMod.onServerStopped());
    }
}
