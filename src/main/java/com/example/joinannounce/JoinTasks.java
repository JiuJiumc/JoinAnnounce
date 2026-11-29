package com.example.joinannounce;
import java.util.HashMap;
import java.util.UUID;
import org.bukkit.entity.Player;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

/** 区域线程可并发进入。停用先封闭入口，再取消未执行任务。 */
final class JoinTasks {
    private final HashMap<UUID,ScheduledTask> tasks = new HashMap<>();
    private boolean closed;
    synchronized void add(JoinAnnouncePlugin plugin, Player player, int ticks) {
        if (closed) return;
        UUID key = UUID.randomUUID();
        ScheduledTask task = player.getScheduler().runDelayed(plugin, t -> {
            if (finish(key) && plugin.isEnabled()) plugin.announcements().announce(player,true);
        }, () -> finish(key), Math.max(1,ticks));
        if (task != null) tasks.put(key,task);
    }
    private synchronized boolean finish(UUID key) { return tasks.remove(key) != null && !closed; }
    void close() {
        java.util.List<ScheduledTask> rest;
        synchronized(this) { closed=true; rest=java.util.List.copyOf(tasks.values()); tasks.clear(); }
        rest.forEach(ScheduledTask::cancel);
    }
}
