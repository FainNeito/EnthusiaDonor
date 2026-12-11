package com.enthusia.donors.service;

import com.enthusia.donors.cache.DonorCache;
import java.util.function.BooleanSupplier;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

/** Display-only name reconciliation, rate limited separately from Tebex and menu work. */
public final class OfficialDonorNames implements Listener, AutoCloseable {
    private final JavaPlugin plugin;
    private final DonorCache cache;
    private final BooleanSupplier allowOfficialReads;
    private final HashMap<UUID, Instant> due = new HashMap<>(); // Only the worker touches this map.
    private final ScheduledExecutorService worker = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "EnthusiaDonors-current-names");
        thread.setDaemon(true);
        return thread;
    });
    private BukkitTask onlineSweep;
    private volatile boolean closed;

    public OfficialDonorNames(JavaPlugin plugin, DonorCache cache, BooleanSupplier allowOfficialReads) {
        this.plugin = plugin;
        this.cache = cache;
        this.allowOfficialReads = allowOfficialReads;
    }

    public void start() {
        Bukkit.getPluginManager().registerEvents(this, plugin);
        onlineSweep = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            Instant now = Instant.now();
            for (var player : Bukkit.getOnlinePlayers())
                cache.observeDisplayName(player.getUniqueId(), player.getName(), now);
        }, 0L, 200L);
        worker.scheduleWithFixedDelay(this::checkNext, 2, 10, TimeUnit.SECONDS);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        cache.observeDisplayName(player.getUniqueId(), player.getName(), Instant.now());
    }

    private void checkNext() {
        if (closed || !allowOfficialReads.getAsBoolean()) return;
        var ids = cache.snapshot().byUuid().keySet();
        due.keySet().retainAll(ids);
        Instant now = Instant.now();
        // One outstanding Java profile lookup. Non-Java UUIDs still get server-observed names.
        var candidate = ids.stream().filter(id -> id.version() == 4)
                .filter(id -> !due.getOrDefault(id, Instant.EPOCH).isAfter(now))
                .min(java.util.Comparator.<UUID, Instant>comparing(id -> due.getOrDefault(id, Instant.EPOCH))
                        .thenComparing(java.util.Comparator.naturalOrder()));
        if (candidate.isEmpty()) return;
        UUID uuid = candidate.get();
        var resolved = MojangNames.currentName(uuid);
        if (closed || !allowOfficialReads.getAsBoolean()) return;
        due.put(uuid, Instant.now().plus(resolved.isPresent() ? Duration.ofHours(2) : Duration.ofMinutes(30)));
        // Use request time so an intervening authenticated join observation wins over a late response.
        resolved.ifPresent(name -> cache.observeDisplayName(uuid, name, now));
    }

    @Override public void close() {
        closed = true;
        if (onlineSweep != null) onlineSweep.cancel();
        HandlerList.unregisterAll(this);
        worker.shutdownNow();
    }
}
