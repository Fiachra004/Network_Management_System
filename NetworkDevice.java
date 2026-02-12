// Basic network device class utalising inheritance, allowing me to take advantage of polymorphism
// no need for interfaces as both basic classes with simple methods 
// in future could add more attributes, like power on/off, ports etc.

public class NetworkDevice {
    String id;
    String type;
    boolean powerOn = true;

    public NetworkDevice(String id, String type) {
        this.id = id;
        this.type = type;
    }

    public String getId() {
        return id;
    }

}

class EndDevice extends NetworkDevice {
    boolean isConfigured;

    public EndDevice(String id, String type, boolean isConfigured) {
        super(id, type);
        this.isConfigured = isConfigured;
    }
}

class ConnectionDevice extends NetworkDevice {
    public ConnectionDevice(String id, String type) {
        super(id, type);
    }
}