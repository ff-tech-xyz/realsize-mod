package xyz.pyrehaven.realsize.neoforge;

import com.mojang.brigadier.Command;
import java.io.IOException;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import xyz.pyrehaven.realsize.RealSizeMod;
import xyz.pyrehaven.realsize.client.RealSizeClient;

/** NeoForge client start-up: load the client options and add /realsize-client reload. */
@Mod(value = RealSizeMod.MOD_ID, dist = Dist.CLIENT)
public final class RealSizeNeoForgeClient {
    public RealSizeNeoForgeClient() {
        // NeoForge may start this before RealSizeNeoForge, so make sure the config folder is set.
        RealSizeMod.init(FMLPaths.CONFIGDIR.get());
        RealSizeClient.init();
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, event -> event.getDispatcher().register(
                Commands.literal("realsize-client").then(Commands.literal("reload").executes(command -> {
                    try {
                        command.getSource().sendSystemMessage(Component.literal(RealSizeClient.reloadCommand()));
                        return Command.SINGLE_SUCCESS;
                    } catch (IOException exception) {
                        command.getSource().sendFailure(Component.literal(RealSizeClient.reloadFailure(exception)));
                        return 0;
                    }
                }))));
    }
}
