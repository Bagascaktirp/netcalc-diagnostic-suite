package core;

/**
 * Immutable data model holding computed IPv4 subnet details for a CIDR input.
 */
public class SubnetResult {
    private final String inputCidr;
    private final String ipClass;
    private final String networkAddress;
    private final String broadcastAddress;
    private final String subnetMask;
    private final String wildcardMask;
    private final String firstUsableHost;
    private final String lastUsableHost;
    private final long usableHosts;
    private final long totalAddresses;
    private final String binaryIp;
    private final String binaryMask;

    /**
     * Creates a read-only subnet result snapshot with all calculated values.
     */
    public SubnetResult(
            String inputCidr,
            String ipClass,
            String networkAddress,
            String broadcastAddress,
            String subnetMask,
            String wildcardMask,
            String firstUsableHost,
            String lastUsableHost,
            long usableHosts,
            long totalAddresses,
            String binaryIp,
            String binaryMask) {
        this.inputCidr = inputCidr;
        this.ipClass = ipClass;
        this.networkAddress = networkAddress;
        this.broadcastAddress = broadcastAddress;
        this.subnetMask = subnetMask;
        this.wildcardMask = wildcardMask;
        this.firstUsableHost = firstUsableHost;
        this.lastUsableHost = lastUsableHost;
        this.usableHosts = usableHosts;
        this.totalAddresses = totalAddresses;
        this.binaryIp = binaryIp;
        this.binaryMask = binaryMask;
    }

    /** Returns the normalized CIDR string that was evaluated. */
    public String getInputCidr() { return inputCidr; }

    /** Returns the IPv4 class label (e.g., Class C). */
    public String getIpClass() { return ipClass; }

    /** Returns the network address in dotted-decimal form. */
    public String getNetworkAddress() { return networkAddress; }

    /** Returns the broadcast address in dotted-decimal form. */
    public String getBroadcastAddress() { return broadcastAddress; }

    /** Returns the subnet mask in dotted-decimal form. */
    public String getSubnetMask() { return subnetMask; }

    /** Returns the wildcard mask in dotted-decimal form. */
    public String getWildcardMask() { return wildcardMask; }

    /** Returns the first usable host IP, or N/A when none exist. */
    public String getFirstUsableHost() { return firstUsableHost; }

    /** Returns the last usable host IP, or N/A when none exist. */
    public String getLastUsableHost() { return lastUsableHost; }

    /** Returns the number of assignable host addresses. */
    public long getUsableHosts() { return usableHosts; }

    /** Returns the total IPv4 addresses covered by the prefix. */
    public long getTotalAddresses() { return totalAddresses; }

    /** Returns the input IPv4 address formatted as dotted 8-bit binary. */
    public String getBinaryIp() { return binaryIp; }

    /** Returns the subnet mask formatted as dotted 8-bit binary. */
    public String getBinaryMask() { return binaryMask; }
}