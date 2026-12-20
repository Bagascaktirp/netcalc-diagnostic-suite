package util;

import core.SubnetResult;
import java.util.Locale;

/**
 * Formatting and base-conversion helpers for IPv4 subnets and diagnostic outputs.
 */
public final class NetworkFormatter {

    private NetworkFormatter() {
        // Prevent instantiation of utility class.
    }

    /**
     * Converts a non-negative integer into binary, octal, decimal, and hex representations.
     */
    public static String formatBaseConversions(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("Value must be non-negative.");
        }
        return String.format(
                Locale.ROOT,
                "DEC: %d | HEX: 0x%s | OCT: %s | BIN: %s",
                value,
                Long.toHexString(value).toUpperCase(Locale.ROOT),
                Long.toOctalString(value),
                Long.toBinaryString(value)
        );
    }

    /**
     * Formats a SubnetResult into a clean, readable summary block.
     */
    public static String formatSubnetSummary(SubnetResult result) {
        if (result == null) {
            throw new IllegalArgumentException("SubnetResult must not be null.");
        }
        return String.join(System.lineSeparator(),
                "CIDR:            " + result.getInputCidr(),
                "Class:           " + result.getIpClass(),
                "Network:         " + result.getNetworkAddress(),
                "Broadcast:       " + result.getBroadcastAddress(),
                "Subnet Mask:     " + result.getSubnetMask(),
                "Wildcard Mask:   " + result.getWildcardMask(),
                "First Usable:    " + result.getFirstUsableHost(),
                "Last Usable:     " + result.getLastUsableHost(),
                "Usable Hosts:    " + result.getUsableHosts(),
                "Total Addresses: " + result.getTotalAddresses(),
                "IP Binary:       " + result.getBinaryIp(),
                "Mask Binary:     " + result.getBinaryMask()
        );
    }

    /**
     * Formats elapsed time in milliseconds consistently for UI and logs.
     */
    public static String formatDurationMs(double elapsedMs) {
        return String.format(Locale.ROOT, "%.2f ms", Math.max(0.0, elapsedMs));
    }
}