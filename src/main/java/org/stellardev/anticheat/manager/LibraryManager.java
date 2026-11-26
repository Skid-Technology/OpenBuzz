package org.stellardev.anticheat.manager;

import java.io.File;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.util.LibraryUtil;

public class LibraryManager {
    private final AntiCheat plugin = AntiCheat.getInstance();
    private final File dataFolder = this.plugin.getPlugin().getDataFolder();

    public LibraryManager() {
        if (!this.dataFolder.exists()) {
            this.dataFolder.mkdir();
        }
    }

    private void downloadLibrary(String name, String url) {
        try {
            File targetFile = new File(this.dataFolder, "lib/" + name + ".jar");
            if (!targetFile.exists()) {
                if (!targetFile.getParentFile().exists()) {
                    targetFile.getParentFile().mkdir();
                }

                this.plugin.getPlugin().getLogger().info(String.format("Downloading %s...", name));
                LibraryUtil.downloadFile(targetFile, url);
                this.plugin.getPlugin().getLogger().info(String.format("Finished downloading %s", name));
            }
        } catch (Exception e) {
            this.plugin.getPlugin().getLogger().warning(String.format("Failed to download or load %s: %s", name, e.getMessage()));
        }
    }
}
