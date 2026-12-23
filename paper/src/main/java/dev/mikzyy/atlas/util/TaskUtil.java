package dev.mikzyy.atlas.util;

import dev.mikzyy.atlas.AtlasPaper;
import dev.mikzyy.atlas.time.TimeUtil;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@UtilityClass
public class TaskUtil {

    public ScheduledTask sync(Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getGlobalRegionScheduler().run(AtlasPaper.getPlugin(), ignored -> task.run());
    }

    public ScheduledTask later(long delayTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        long safeDelay = Math.max(1L, delayTicks);
        return Bukkit.getGlobalRegionScheduler().runDelayed(AtlasPaper.getPlugin(), ignored -> task.run(), safeDelay);
    }

    public ScheduledTask later(Duration delay, Runnable task) {
        return later(TimeUtil.toTicks(delay), task);
    }

    public ScheduledTask later(Entity entity, long delayTicks, Runnable task) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(task, "task");
        long safeDelay = Math.max(1L, delayTicks);
        return entity.getScheduler().runDelayed(AtlasPaper.getPlugin(), ignored -> task.run(), null, safeDelay);
    }

    public ScheduledTask timer(Entity entity, long delayTicks, long periodTicks, Runnable task) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(task, "task");
        long safeDelay = Math.max(1L, delayTicks);
        long safePeriod = Math.max(1L, periodTicks);
        return entity.getScheduler().runAtFixedRate(AtlasPaper.getPlugin(), ignored -> task.run(), null, safeDelay, safePeriod);
    }

    public ScheduledTask timer(long delayTicks, long periodTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        long safeDelay = Math.max(1L, delayTicks);
        long safePeriod = Math.max(1L, periodTicks);
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(AtlasPaper.getPlugin(), ignored -> task.run(), safeDelay, safePeriod);
    }

    public ScheduledTask timer(Duration delay, Duration period, Runnable task) {
        return timer(TimeUtil.toTicks(delay), TimeUtil.toTicks(period), task);
    }

    public ScheduledTask sync(Entity entity, Runnable task) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(task, "task");
        return entity.getScheduler().run(AtlasPaper.getPlugin(), ignored -> task.run(), null);
    }

    public ScheduledTask sync(Location location, Runnable task) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(task, "task");
        return Bukkit.getRegionScheduler().run(AtlasPaper.getPlugin(), location, ignored -> task.run());
    }

    public ScheduledTask timer(Location location, long delayTicks, long periodTicks, Runnable task) {
        Objects.requireNonNull(location, "location");
        Objects.requireNonNull(task, "task");
        long safeDelay = Math.max(1L, delayTicks);
        long safePeriod = Math.max(1L, periodTicks);
        return Bukkit.getRegionScheduler().runAtFixedRate(
                AtlasPaper.getPlugin(), location, ignored -> task.run(), safeDelay, safePeriod
        );
    }

    public ScheduledTask async(Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getAsyncScheduler().runNow(AtlasPaper.getPlugin(), ignored -> task.run());
    }

    public ScheduledTask laterAsync(long delayTicks, Runnable task) {
        return laterAsync(TimeUtil.fromTicks(delayTicks), task);
    }

    public ScheduledTask laterAsync(Duration delay, Runnable task) {
        Objects.requireNonNull(delay, "delay");
        Objects.requireNonNull(task, "task");
        return Bukkit.getAsyncScheduler().runDelayed(
                AtlasPaper.getPlugin(), ignored -> task.run(), Math.max(1L, delay.toMillis()), TimeUnit.MILLISECONDS
        );
    }

    public ScheduledTask timerAsync(long delayTicks, long periodTicks, Runnable task) {
        return timerAsync(TimeUtil.fromTicks(delayTicks), TimeUtil.fromTicks(periodTicks), task);
    }

    public ScheduledTask timerAsync(Duration delay, Duration period, Runnable task) {
        Objects.requireNonNull(delay, "delay");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(task, "task");
        return Bukkit.getAsyncScheduler().runAtFixedRate(
                AtlasPaper.getPlugin(),
                ignored -> task.run(),
                Math.max(0L, delay.toMillis()),
                Math.max(1L, period.toMillis()),
                TimeUnit.MILLISECONDS
        );
    }

    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier");
        return CompletableFuture.supplyAsync(supplier, TaskUtil::async);
    }

    public <T> CompletableFuture<T> supplySync(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier");
        return CompletableFuture.supplyAsync(supplier, TaskUtil::sync);
    }
}
