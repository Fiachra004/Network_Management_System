// simple config class that ensure that all configuration are added
// basic attributes nothing complicated

public class DeviceConfiguration {
    String id;
    String Interface;
    String MAC;
    String IPV4;
    String SubnetMask;

    public DeviceConfiguration(String id, String Interface, String MAC, String IPV4, String SubnetMask) {
        this.id = id;
        this.Interface = Interface;
        this.MAC = MAC;
        this.IPV4 = IPV4;
        this.SubnetMask = SubnetMask;
    }

    public String getConfig() {
        return "Interface: " + Interface + " | MAC: " + MAC + " | IPV4: " + IPV4 + " | SubnetMask: " + SubnetMask;
    }

}
