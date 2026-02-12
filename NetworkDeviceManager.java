
/**
 * This class acts as a manager class through which
 * the devices represented by NetworkDevice shall be
 * maintained. This class shall allow adding and
 * removing of devices, and also set configuration
 * for each device added to it. Any other class should use
 * this class to get the latest set of devices maintained
 * by the system.
 * Note: The list of devices should not be held in any
 * other class.
 */
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// class allows for the addition and removal of devies to and from a class, 
// this also includes a configuration dictionary, that shows what devices are configured, 
// and what their configuration is. 

public class NetworkDeviceManager {

    List<NetworkDevice> DeviceList;
    Map<String, Map<String, String>> DeviceConfigDict;

    public NetworkDeviceManager() {
        this.DeviceList = new ArrayList<NetworkDevice>();
        this.DeviceConfigDict = new LinkedHashMap<>();
    }

    public void addDevice(NetworkDevice device) {
        DeviceList.add(device);
    }

    public void removeDevice(String deviceId) {
        DeviceList.removeIf(d -> d.id.equals(deviceId));
        DeviceConfigDict.remove(deviceId);
    }

    public void configureDevice(String deviceId, DeviceConfiguration config) {

        Map<String, String> ConfigurationDict = new LinkedHashMap<>();

        ConfigurationDict.put("Interface", config.Interface);
        ConfigurationDict.put("MAC", config.MAC);
        ConfigurationDict.put("IPV4", config.IPV4);
        ConfigurationDict.put("SubnetMask", config.SubnetMask);

        DeviceConfigDict.put(deviceId, ConfigurationDict);

    }

    public List<NetworkDevice> getDevices() {
        return DeviceList;
    }
}
