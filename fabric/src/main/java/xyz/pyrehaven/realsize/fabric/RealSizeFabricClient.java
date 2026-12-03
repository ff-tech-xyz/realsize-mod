package xyz.pyrehaven.realsize.fabric;

import java.io.IOException;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import xyz.pyrehaven.realsize.client.RealSizeClient;

/** Fabric client start-up: load the client options and add /realsize-client reload. */
public final class RealSizeFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RealSizeClient.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
                ClientCommands.literal("realsize-client").then(ClientCommands.literal("reload")
                        .executes(command -> {
                            try {
                                command.getSource().sendFeedback(Component.literal(RealSizeClient.reloadCommand()));
                                return 1;
                            } catch (IOException exception) {
                                command.getSource().sendError(Component.literal(RealSizeClient.reloadFailure(exception)));
                                return 0;
                            }
                        }))));
    }
}
