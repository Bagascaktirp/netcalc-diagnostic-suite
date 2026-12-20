package core;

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

    public String getInputCidr() { return inputCidr; }
    public String getIpClass() { return ipClass; }
    public String getNetworkAddress() { return networkAddress; }
    public String getBroadcastAddress() { return broadcastAddress; }
    public String getSubnetMask() { return subnetMask; }
    public String getWildcardMask() { return wildcardMask; }
    public String getFirstUsableHost() { return firstUsableHost; }
    public String getLastUsableHost() { return lastUsableHost; }
    public long getUsableHosts() { return usableHosts; }
    public long getTotalAddresses() { return totalAddresses; }
    public String getBinaryIp() { return binaryIp; }
    public String getBinaryMask() { return binaryMask; }
}