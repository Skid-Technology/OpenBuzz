package org.stellardev.anticheat.util;

import org.bukkit.scheduler.BukkitScheduler;
import org.stellardev.anticheat.AntiCheat;

public final class TaskUtil {
    private static final AntiCheat PLUGIN = AntiCheat.getInstance();
    private static final BukkitScheduler SCHEDULER = PLUGIN.getServer().getScheduler();

    public static void runSync(Runnable runnable) {
        SCHEDULER.runTask(PLUGIN.getPlugin(), runnable);
    }

    public static void runAsyncLater(Runnable runnable, long delay) {
        SCHEDULER.runTaskLaterAsynchronously(PLUGIN.getPlugin(), runnable, delay);
    }

    private TaskUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
