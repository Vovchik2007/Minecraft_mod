package com.soulcontinent.soul;

import com.soulcontinent.SoulContinent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Отложенные действия навыков (эхо, отложенный взрыв, орбита клинков и т.п.). */
@Mod.EventBusSubscriber(modid = SoulContinent.MODID)
public final class SoulScheduler {
    private record Task(int at, Runnable r) {}

    private static final List<Task> TASKS = new ArrayList<>();
    private static int now;

    private SoulScheduler() {}

    public static void later(int ticks, Runnable r) {
        synchronized (TASKS) {
            TASKS.add(new Task(now + Math.max(1, ticks), r));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        now++;
        List<Runnable> run = new ArrayList<>();
        synchronized (TASKS) {
            for (Iterator<Task> it = TASKS.iterator(); it.hasNext(); ) {
                Task t = it.next();
                if (t.at <= now) { run.add(t.r); it.remove(); }
            }
        }
        for (Runnable r : run) {
            try { r.run(); } catch (Exception ex) { SoulContinent.LOGGER.warn("Soul task failed", ex); }
        }
    }
}
