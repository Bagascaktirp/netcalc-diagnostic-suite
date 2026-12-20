package network;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Performs bounded, multi-threaded TCP port scans against a target host.
 */
public class PortScanner {

    private static final int MIN_PORT = 1;
    private static final int MAX_PORT = 65535;

    /**
     * Scans TCP ports from startPort to endPort (inclusive) using a fixed thread pool.
     */
    public List<ScanResult> scanRange(
            String host,
            int startPort,
            int endPort,
            int timeoutMillis,
            int threadCount,
            AtomicBoolean cancelFlag,
            Consumer<ScanResult> onProgress) {

        validateScanParameters(host, startPort, endPort, timeoutMillis, threadCount);

        String targetHost = host.trim();
        int poolSize = Math.min(threadCount, endPort - startPort + 1);
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        List<ScanResult> openPorts = Collections.synchronizedList(new ArrayList<>());

        for (int port = startPort; port <= endPort; port++) {
            if (cancelFlag != null && cancelFlag.get()) {
                break;
            }

            final int currentPort = port;
            executor.submit(() -> {
                if (cancelFlag != null && cancelFlag.get()) {
                    return;
                }

                ScanResult result = probeTcpPort(targetHost, currentPort, timeoutMillis);
                if (result.open()) {
                    openPorts.add(result);
                }
                if (onProgress != null) {
                    onProgress.accept(result);
                }
            });
        }

        executor.shutdown();
        try {
            // Wait long enough for in-flight probes without hanging indefinitely on cancellation.
            if (!executor.awaitTermination(10, TimeUnit.MINUTES)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        openPorts.sort((a, b) -> Integer.compare(a.port(), b.port()));
        return List.copyOf(openPorts);
    }

    private ScanResult probeTcpPort(String host, int port, int timeoutMillis) {
        long startNanos = System.nanoTime();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMillis);
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            return new ScanResult(port, true, elapsedMs, "Open");
        } catch (IOException e) {
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            return new ScanResult(port, false, elapsedMs, "Closed or filtered");
        }
    }

    private void validateScanParameters(
            String host,
            int startPort,
            int endPort,
            int timeoutMillis,
            int threadCount) {

        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Target host must not be blank.");
        }
        if (startPort < MIN_PORT || endPort > MAX_PORT || startPort > endPort) {
            throw new IllegalArgumentException("Port range must be within 1-65535 with startPort <= endPort.");
        }
        if (timeoutMillis <= 0) {
            throw new IllegalArgumentException("Timeout must be greater than 0 ms.");
        }
        if (threadCount <= 0) {
            throw new IllegalArgumentException("Thread count must be greater than 0.");
        }
    }

    /**
     * Immutable result of a single TCP port probe.
     */
    public record ScanResult(
            int port,
            boolean open,
            double elapsedMs,
            String status
    ) {}
}