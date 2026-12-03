package xyz.pyrehaven.realsize.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.pyrehaven.realsize.RealSizeMod;
import xyz.pyrehaven.realsize.config.ConfigFile;

/** RealSize's client-only options, shared by Fabric and NeoForge. */
public final class RealSizeClient {
    private static final Logger LOGGER = LoggerFactory.getLogger("realsize/client");
    private static boolean renderDistanceFix;
    private static boolean walkTempoFix;

    private RealSizeClient() {
    }

    public static boolean walkTempoFixEnabled() {
        return walkTempoFix;
    }

    public static boolean renderDistanceFixEnabled() {
        return renderDistanceFix;
    }

    public static void reloadOptions() throws IOException {
        var config = ConfigFile.loadOrCreate(RealSizeMod.configFile(), LOGGER::warn);
        renderDistanceFix = config.clientRenderDistanceFix();
        walkTempoFix = config.clientWalkTempoFix();
    }

    /** Called once by the loader on the client, after {@link RealSizeMod#init}. */
    public static void init() {
        try {
            reloadOptions();
        } catch (IOException exception) {
            throw new UncheckedIOException("RealSize client configuration failed", exception);
        }
        LOGGER.info("RealSize client initialized; local corrections: distance={}, walk tempo={}",
                renderDistanceFix, walkTempoFix);
    }

    /** The /realsize-client reload command. Returns the chat message; throws if the file is broken. */
    public static String reloadCommand() throws IOException {
        reloadOptions();
        return "RealSize client corrections: distance=" + renderDistanceFix + ", walk tempo=" + walkTempoFix;
    }

    public static String reloadFailure(IOException exception) {
        return "RealSize client reload failed; previous options retained: " + exception.getMessage();
    }
}
