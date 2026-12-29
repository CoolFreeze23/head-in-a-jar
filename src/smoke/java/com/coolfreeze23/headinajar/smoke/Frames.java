package com.coolfreeze23.headinajar.smoke;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * {@code frames NAME TICKS} captures rendered frames for the requested number of client ticks while the
 * script keeps running. Files go in a timestamped subfolder of {@code SMOKE_FRAMES_DIR}, which defaults
 * to {@code frames} in the game folder. Numbered PNGs start at {@code NAME_00000.png}.
 * <p>
 * {@code frames.csv} records the frame index, client tick, partial tick and elapsed milliseconds.
 * A stall flag of 1 means the render thread waited for a writer slot. The capture timestamp precedes
 * that wait. A row records a capture attempt even if the PNG write fails.
 */
final class Frames {
    private static final int MAX_PENDING_FRAMES = 48;
    private static final ExecutorService WRITERS = Executors.newFixedThreadPool(6, r -> {
        Thread t = new Thread(r, "smoke-frames");
        t.setDaemon(true);
        return t;
    });
    private static final Semaphore BACKLOG = new Semaphore(MAX_PENDING_FRAMES);

    private final List<String> report;
    private String name;
    private Path folder;
    private int ticksLeft;
    private int frame;
    private long firstNanos;
    private long tick;
    private int stalled;
    private int saved;
    private long savedBytes;
    private boolean checkpointWarned;
    private final List<String> csv = new ArrayList<>();

    Frames(List<String> report) {
        this.report = report;
    }

    static Path root() {
        String env = System.getenv("SMOKE_FRAMES_DIR");
        return Path.of(env != null && !env.isBlank() ? env : "frames");
    }

    void start(String name, int ticks) throws IOException {
        if (this.name != null) stop();
        this.name = name;
        this.folder = root().resolve(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "_" + name);
        Files.createDirectories(folder);
        this.ticksLeft = ticks;
        this.frame = 0;
        this.stalled = 0;
        this.csv.clear();
        this.saved = 0;
        this.savedBytes = 0;
        this.checkpointWarned = false;
        this.csv.add("frame,tick,partial,ms,stalled");
    }

    boolean active() {
        return name != null;
    }

    void tick() {
        tick++;
        if (name != null && --ticksLeft <= 0) stop();
    }

    void onFrame(RenderFrameEvent.Post event) {
        if (name == null) return;
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        if (frame == 0) firstNanos = now;
        boolean waited = !BACKLOG.tryAcquire();
        if (waited) {
            stalled++;
            BACKLOG.acquireUninterruptibly();
        }
        NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
        Path file = folder.resolve(String.format(Locale.ROOT, "%s_%05d.png", name, frame));
        WRITERS.execute(() -> {
            try (image) {
                image.writeToFile(file);
            } catch (IOException e) {
                // The CSV counts captures. A failed PNG write leaves a gap in the numbered files.
            } finally {
                BACKLOG.release();
            }
        });
        csv.add(String.format(Locale.ROOT, "%d,%d,%.3f,%.1f,%s", frame, tick, event.getPartialTick().getGameTimeDeltaPartialTick(false),
                (now - firstNanos) / 1e6, waited ? "1" : "0"));
        frame++;
        // Keep the monotonic clock through an interrupted run. Image writers can finish
        // out of order under pressure, so file modification dates aren't frame times.
        if (frame % 20 == 0) checkpoint();
    }

    private void checkpoint() {
        // Retry from the last complete batch, even if a failed write left part of a row.
        // Bound catch-up work on the render thread after prolonged file contention.
        int end = Math.min(csv.size(), saved + 1024);
        long next;
        try (FileChannel out = FileChannel.open(folder.resolve("frames.partial.csv"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
            out.truncate(savedBytes).position(savedBytes);
            String newline = System.lineSeparator();
            ByteBuffer rows = StandardCharsets.UTF_8.encode(String.join(newline, csv.subList(saved, end)) + newline);
            while (rows.hasRemaining()) {
                if (out.write(rows) == 0) throw new IOException("Checkpoint write made no progress");
            }
            next = out.position();
        } catch (IOException e) {
            if (!checkpointWarned) {
                report.add("frames " + name + " checkpoint failed, will retry: " + e);
                checkpointWarned = true;
            }
            return;
        }
        savedBytes = next;
        saved = end;
    }

    long elapsedMillis() {
        return name == null || frame == 0 ? 0 : (System.nanoTime() - firstNanos) / 1_000_000L;
    }

    void stop() {
        if (name == null) return;
        try {
            Files.write(folder.resolve("frames.csv"), csv);
        } catch (IOException e) {
            report.add("frames " + name + " csv failed: " + e);
        }
        double seconds = csv.size() > 2 ? Double.parseDouble(csv.get(csv.size() - 1).split(",")[3]) / 1000 : 0;
        report.add(String.format(Locale.ROOT, "frames %s -> %d frames in %.2f s (%.1f fps), %d stalled, in %s", name, frame, seconds,
                seconds > 0 ? (frame - 1) / seconds : 0, stalled, folder));
        name = null;
    }

    /** Wait for all pending writes to finish before shutting down the worker pool. */
    static void drain() {
        BACKLOG.acquireUninterruptibly(MAX_PENDING_FRAMES);
        BACKLOG.release(MAX_PENDING_FRAMES);
        WRITERS.shutdown();
        try {
            WRITERS.awaitTermination(60, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
