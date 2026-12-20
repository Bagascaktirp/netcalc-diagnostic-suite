package network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;

/**
 * Provides basic IPv4 host inspection, DNS resolution, and reachability checks.
 */
public class NetworkDiagnostic {

    /**
     * Resolves a host or IPv4 address within the specified timeout in milliseconds.
     */
    public DiagnosticReport checkHost(String host, int timeoutMillis) {
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("Host must not be blank.");
        }
        if (timeoutMillis <= 0) {
            throw new IllegalArgumentException("Timeout must be greater than 0 ms.");
        }

        String trimmedHost = host.trim();
        long startNanos = System.nanoTime();

        try {
            InetAddress[] addresses = InetAddress.getAllByName(trimmedHost);
            List<String> resolvedIps = Arrays.stream(addresses)
                    .map(InetAddress::getHostAddress)
                    .toList();

            // Check reachability on the primary resolved address.
            boolean reachable = addresses[0].isReachable(timeoutMillis);
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;

            return new DiagnosticReport(
                    trimmedHost,
                    true,
                    reachable,
                    elapsedMs,
                    resolvedIps,
                    reachable ? "Host resolved and reachable." : "Host resolved, but ICMP/TCP probe timed out."
            );
        } catch (UnknownHostException e) {
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            return new DiagnosticReport(
                    trimmedHost,
                    false,
                    false,
                    elapsedMs,
                    List.of(),
                    "DNS lookup failed: " + e.getMessage()
            );
        } catch (IOException e) {
            double elapsedMs = (System.nanoTime() - startNanos) / 1_000_000.0;
            return new DiagnosticReport(
                    trimmedHost,
                    true,
                    false,
                    elapsedMs,
                    List.of(),
                    "Reachability check failed: " + e.getMessage()
            );
        }
    }

    /**
     * Immutable summary of a single host diagnostic run.
     */
    public record DiagnosticReport(
            String host,
            boolean resolved,
            boolean reachable,
            double elapsedMs,
            List<String> resolvedAddresses,
            String statusMessage
    ) {}
}