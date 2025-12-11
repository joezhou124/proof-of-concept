import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class StopwatchMVP {
    private boolean running;
    private long startNanos;
    private long accumulatedNanos;
    private final List<Long> lapsNanos = new ArrayList<>();

    public void start() {
        if (!this.running) {
            this.running = true;
            this.startNanos = System.nanoTime();
        }
    }

    public void stop() {
        if (this.running) {
            this.accumulatedNanos += System.nanoTime() - this.startNanos;
            this.running = false;
        }
    }

    public void reset() {
        this.running = false;
        this.startNanos = 0L;
        this.accumulatedNanos = 0L;
        this.lapsNanos.clear();
    }

    public boolean isRunning() {
        return this.running;
    }

    public long elapsedMillis() {
        long nanos = this.accumulatedNanos;
        if (this.running) {
            nanos += System.nanoTime() - this.startNanos;
        }
        return nanos / 1_000_000L;
    }

    public String getFormattedTime() {
        long ms = this.elapsedMillis();
        long minutes = ms / 60_000;
        long seconds = (ms % 60_000) / 1_000;
        long millis  = ms % 1_000;
        return String.format("%02d:%02d.%03d", minutes, seconds, millis);
    }

    public int recordLap() {
        long snapshot = this.accumulatedNanos + (this.running ? (System.nanoTime() - this.startNanos) : 0L);
        this.lapsNanos.add(snapshot);
        return this.lapsNanos.size();
    }

    public List<String> getLaps() {
        List<String> out = new ArrayList<>(this.lapsNanos.size());
        for (long lapNano : this.lapsNanos) {
            long ms = lapNano / 1_000_000L;
            long minutes = ms / 60_000;
            long seconds = (ms % 60_000) / 1_000;
            long millis  = ms % 1_000;
            out.add(String.format("%02d:%02d.%03d", minutes, seconds, millis));
        }
        return Collections.unmodifiableList(out);
    }

    public static void main(String[] args) throws InterruptedException {
        StopwatchMVP sw = new StopwatchMVP();
        sw.start();
        Thread.sleep(350);
        sw.recordLap();
        Thread.sleep(275);
        sw.stop();
        System.out.println("Elapsed: " + sw.getFormattedTime());
        System.out.println("Laps   : " + sw.getLaps());
        sw.reset();
        System.out.println("After reset: " + sw.getFormattedTime());
    }
}
