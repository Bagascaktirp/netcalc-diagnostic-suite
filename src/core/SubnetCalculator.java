package core;

/**
 * Calculates IPv4 subnet properties from CIDR notation.
 */
public class SubnetCalculator {

    /**
     * Parses an IPv4 CIDR string (for example, "192.168.10.14/26") and returns its subnet details.
     */
    public SubnetResult calculate(String cidrInput) {
        if (cidrInput == null || !cidrInput.contains("/")) {
            throw new IllegalArgumentException("Input must follow IP/prefix format, e.g. 192.168.10.14/26.");
        }

        String[] parts = cidrInput.trim().split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid CIDR format.");
        }

        int ipInt = parseIpv4ToInt(parts[0].trim());
        int prefix;
        try {
            prefix = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("CIDR prefix must be an integer between 0 and 32.");
        }

        if (prefix < 0 || prefix > 32) {
            throw new IllegalArgumentException("CIDR prefix must be between 0 and 32.");
        }

        // Shift from -1 so host bits stay 0; prefix 0 needs a guard because << 32 is a no-op in Java.
        int maskInt = prefix == 0 ? 0 : (-1 << (32 - prefix));
        int wildcardInt = ~maskInt;
        int networkInt = ipInt & maskInt;
        int broadcastInt = networkInt | wildcardInt;

        // Use long to avoid 32-bit signed overflow when computing address counts.
        long totalAddresses = 1L << (32 - prefix);
        long usableHosts;
        String firstUsable;
        String lastUsable;

        // RFC 3021 (/31) and host routes (/32) do not follow the standard total - 2 host rule.
        if (prefix == 32) {
            usableHosts = 1;
            firstUsable = intToIpv4(networkInt);
            lastUsable = intToIpv4(networkInt);
        } else if (prefix == 31) {
            usableHosts = 2;
            firstUsable = intToIpv4(networkInt);
            lastUsable = intToIpv4(broadcastInt);
        } else {
            usableHosts = Math.max(0, totalAddresses - 2);
            firstUsable = usableHosts > 0 ? intToIpv4(networkInt + 1) : "N/A";
            lastUsable = usableHosts > 0 ? intToIpv4(broadcastInt - 1) : "N/A";
        }

        return new SubnetResult(
                cidrInput.trim(),
                detectIpClass(ipInt),
                intToIpv4(networkInt),
                intToIpv4(broadcastInt),
                intToIpv4(maskInt),
                intToIpv4(wildcardInt),
                firstUsable,
                lastUsable,
                usableHosts,
                totalAddresses,
                toDottedBinary(ipInt),
                toDottedBinary(maskInt)
        );
    }

    private int parseIpv4ToInt(String ip) {
        String[] octets = ip.split("\\.");
        if (octets.length != 4) {
            throw new IllegalArgumentException("IPv4 address must contain exactly 4 octets.");
        }

        int result = 0;
        for (String octet : octets) {
            int value;
            try {
                value = Integer.parseInt(octet);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid IPv4 octet: " + octet);
            }
            if (value < 0 || value > 255) {
                throw new IllegalArgumentException("IPv4 octet out of range (0-255): " + value);
            }
            result = (result << 8) | value;
        }
        return result;
    }

    private String intToIpv4(int value) {
        // Unsigned shift avoids sign extension on octets with MSB set (e.g., 128-255).
        return ((value >>> 24) & 0xFF) + "."
                + ((value >>> 16) & 0xFF) + "."
                + ((value >>> 8) & 0xFF) + "."
                + (value & 0xFF);
    }

    private String toDottedBinary(int value) {
        StringBuilder sb = new StringBuilder(35);
        for (int i = 0; i < 4; i++) {
            if (i > 0) {
                sb.append('.');
            }
            int octet = (value >>> (24 - i * 8)) & 0xFF;
            String bin = Integer.toBinaryString(octet);
            sb.append("0".repeat(8 - bin.length())).append(bin);
        }
        return sb.toString();
    }

    private String detectIpClass(int ipInt) {
        int firstOctet = (ipInt >>> 24) & 0xFF;
        if (firstOctet < 128) return "Class A";
        if (firstOctet < 192) return "Class B";
        if (firstOctet < 224) return "Class C";
        if (firstOctet < 240) return "Class D (Multicast)";
        return "Class E (Reserved)";
    }
}