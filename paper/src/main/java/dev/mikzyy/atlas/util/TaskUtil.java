package dev.mikzyy.atlas.util;

import dev.mikzyy.atlas.AtlasPaper;
import dev.mikzyy.atlas.time.TimeUtil;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@UtilityClass
public class TaskUtil {

    public BukkitTask sync(Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTask(AtlasPaper.getPlugin(), task);
    }

    public BukkitTask later(long delayTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTaskLater(
                AtlasPaper.getPlugin(),
                task,
                Math.max(1L, delayTicks)
        );
    }

    public BukkitTask later(Duration delay, Runnable task) {
        return later(TimeUtil.toTicks(delay), task);
    }

    public BukkitTask timer(long delayTicks, long periodTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTaskTimer(
                AtlasPaper.getPlugin(),
                task,
                Math.max(1L, delayTicks),
                Math.max(1L, periodTicks)
        );
    }

    public BukkitTask timer(Duration delay, Duration period, Runnable task) {
        return timer(TimeUtil.toTicks(delay), TimeUtil.toTicks(period), task);
    }

    public BukkitTask async(Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTaskAsynchronously(AtlasPaper.getPlugin(), task);
    }

    public BukkitTask laterAsync(long delayTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTaskLaterAsynchronously(
                AtlasPaper.getPlugin(),
                task,
                Math.max(1L, delayTicks)
        );
    }

    public BukkitTask laterAsync(Duration delay, Runnable task) {
        return laterAsync(TimeUtil.toTicks(delay), task);
    }

    public BukkitTask timerAsync(long delayTicks, long periodTicks, Runnable task) {
        Objects.requireNonNull(task, "task");
        return Bukkit.getScheduler().runTaskTimerAsynchronously(
                AtlasPaper.getPlugin(),
                task,
                Math.max(1L, delayTicks),
                Math.max(1L, periodTicks)
        );
    }

    public BukkitTask timerAsync(Duration delay, Duration period, Runnable task) {
        return timerAsync(TimeUtil.toTicks(delay), TimeUtil.toTicks(period), task);
    }

    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier");
        return CompletableFuture.supplyAsync(supplier, task -> async(task));
    }

    public <T> CompletableFuture<T> supplySync(Supplier<T> supplier) {
        Objects.requireNonNull(supplier, "supplier");
        return CompletableFuture.supplyAsync(supplier, task -> sync(task));
    }
}