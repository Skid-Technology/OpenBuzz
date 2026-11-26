package org.stellardev.anticheat.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URL;
import java.nio.channels.Channels;
import org.stellardev.anticheat.AntiCheat;

public final class LibraryUtil {
    public static void downloadFile(File target, String url) throws IOException {
        try (FileOutputStream output = new FileOutputStream(target)) {
            output.getChannel().transferFrom(Channels.newChannel(new URL(url).openStream()), 0L, Long.MAX_VALUE);
        }
    }

    public static void loadJar(File jarFile) {
        AntiCheat.getInstance().getLogger().info("I didn't fix library injection for 1.7 servers in the rebuild RIP");
    }

    private static byte[] readBytes(File file) {
        byte[] bytes = new byte[(int)file.length()];

        try (FileInputStream input = new FileInputStream(file)) {
            input.read(bytes);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        return bytes;
    }

    private LibraryUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
