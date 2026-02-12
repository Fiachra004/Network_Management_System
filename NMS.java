
/**
 * This is the primary class of the system.
 * It will be used to launch the system and perform
 * the necessary actions, like adding devices,
 * removing devices, getting optimal route between
 * devices, filtering and searching for devices,
 * creating alerts etc.
 * NOTE: DO NOT MOVE THIS CLASS TO ANY PACKAGE.
 *
 */
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.util.Set;
import java.util.logging.Level;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

public class NMS {

    public static void main(String[] args) {
        // Necessary Objects that will be used to store data allowing for routing
        // process
        NetworkDeviceManager manager = new NetworkDeviceManager();
        RouterManager routeManager = new RouterManager();
        LoggingManager loggingManager = new LoggingManager();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss ");
        LocalDateTime now = LocalDateTime.now();

        Scanner scanner = new Scanner(System.in);

        String[] newArgs = new String[4];
        // Only copy if args has elements
        if (args.length > 0) {
            System.arraycopy(args, 0, newArgs, 0, args.length);
        }

        if (args.length != 4) {
            newArgs = inputErrorHandle(newArgs, loggingManager, dtf, now, scanner);
        }

        // This part reads the Connections.txt file and creates the connections between

        // data is secured ensuring that it is the right format and right amount of data
        File Devices = new File(newArgs[0]);
        File Connections = new File(newArgs[1]);
        String source = newArgs[2];
        String destination = newArgs[3];

        // This parts Strips the Devices.txt file, creating the network device, which
        // can be either End Device or Connection Device,
        // depending configuration is also added to device which have it listed.
        try {
            Scanner DeviceReader = new Scanner(Devices);
            while (DeviceReader.hasNextLine()) {
                String DeviceData = DeviceReader.nextLine();
                String DeviceClean = DeviceData.replace(",", "").trim();
                String[] DeviceParts = DeviceClean.split(" ", 3);

                if (DeviceParts.length > 2) {
                    String configuration = DeviceParts[2];
                    String cleaned = configuration
                            .replaceAll("(Config:|\\{|\\}|Interface=|MAC=|IPV4:|IPV4=|Subnet=)", "")
                            .trim();
                    String[] dataArr = cleaned.split(";");

                    DeviceConfiguration config = new DeviceConfiguration(DeviceParts[0], dataArr[0], dataArr[1],
                            dataArr[2], dataArr[3]);

                    EndDevice device = new EndDevice(DeviceParts[0], DeviceParts[1], true);
                    manager.configureDevice(config.id, config);
                    manager.addDevice(device);
                    routeManager.addDevice(device);
                    String ConfigDetails = config.getConfig();
                    loggingManager.logEvent(Level.INFO,
                            dtf.format(now) + device.id + " type " + device.type + " Added. Configuration: configured");
                    loggingManager.logEvent(Level.CONFIG,
                            dtf.format(now) + "Config: " + ConfigDetails);

                } else if (DeviceParts.length > 1 &&
                        (DeviceParts[1].equals("Server") || DeviceParts[1].equals("Laptop")
                                || DeviceParts[1].equals("PC"))) {
                    EndDevice device = new EndDevice(DeviceParts[0], DeviceParts[1], false);
                    manager.addDevice(device);
                    routeManager.addDevice(device);
                    loggingManager.logEvent(Level.INFO,
                            dtf.format(now) + device.id + " type " + device.type + " Added. Configuration: None");

                } else if (DeviceParts.length > 1) {
                    ConnectionDevice device = new ConnectionDevice(DeviceParts[0], DeviceParts[1]);
                    manager.addDevice(device);
                    routeManager.addDevice(device);
                    loggingManager.logEvent(Level.INFO,
                            dtf.format(now) + device.id + " type " + device.type + " Added");
                } else {
                    System.out.println("Invalid device data: " + DeviceData);
                }
            }
            DeviceReader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        // This section is for addition of routes, starting in same manor as earlier
        // section where text is stripped
        // allowing for text to be read leading to the creating a graph from the
        // connections
        // listed allowing for route traveral

        try (Scanner routeReader = new Scanner(Connections)) {
            while (routeReader.hasNextLine()) {
                String routeData = routeReader.nextLine().trim();
                String[] routeParts = routeData.replace(",", "").split("\\s+");

                if (routeParts.length == 2) {
                    String connection1 = routeParts[0];
                    String connection2 = routeParts[1];

                    NetworkDevice device1 = findDeviceById(manager, connection1);
                    NetworkDevice device2 = findDeviceById(manager, connection2);

                    if (device1 != null && device2 != null) {
                        routeManager.addRoute(device1, device2, 1); // Weight is 1 for simplicity
                        loggingManager.logEvent(Level.INFO,
                                dtf.format(now) + "Added route " + device1.id + " -> " + device2.id);
                    } else {
                        System.out.println("Error: One or both devices not found for connection: "
                                + connection1 + " -> " + connection2);
                    }
                } else {
                    System.out.println("Invalid route data: " + routeData);
                    loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Invalid route data: " + routeData);
                }

            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - ");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "File not found");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());

        }

        // part that calculates the inital path between two devices on the network. also
        // error handles between devices

        NetworkDevice startDevice = findDeviceById(manager, source);
        NetworkDevice endDevice = findDeviceById(manager, destination);

        if (startDevice != null || endDevice != null) {
            System.out.println(routeManager.printRoute(routeManager.findRoute(startDevice, endDevice)));
        } else {
            System.out.println("Error: One or both devices not found.");
            loggingManager.logEvent(Level.WARNING,
                    dtf.format(now) + "One or both devices not found for source: " + source + " and destination: "
                            + destination);
        }
        // here begins the application loop that allows for user/actior to interact with
        // the NMS.
        // features such as showing logs, devives, route graph, calcuating new routes,
        // adding and removing device, and adding configuration
        Scanner newInput = new Scanner(System.in);
        String input = "Empty";
        while (!input.equals("close")) {

            System.out.println("Type Help For Commands");
            System.out.print("> ");
            input = newInput.nextLine().trim();

            // Switch Case statment allowing to interface with the NMS

            switch (input.toLowerCase()) {
                case "help":
                    System.out.println(
                            "Available commands:\n sh logs\n sh devices\n sh routes\n calc route\n add device\n rm device\n add conf\n close");
                    break;
                case "sh logs":
                    loggingManager.showConsoleLogs();
                    break;
                case "sh devices":
                    for (NetworkDevice device : manager.getDevices()) {
                        System.out.println(device.id + " - " + device.type);
                    }
                    break;
                case "sh routes":
                    System.out.println(routeManager.getRoutes());
                    break;
                case "calc route":
                    Scanner newSourceInput = new Scanner(System.in);
                    Scanner newDestinationInput = new Scanner(System.in);
                    String newSource = "";
                    String newDestination = "";

                    NetworkDevice newDevice1 = null;
                    NetworkDevice newDevice2 = null;
                    while (newDevice1 == null) {
                        System.out.print("Enter source device ID: ");
                        newSource = newSourceInput.nextLine().toUpperCase();
                        newDevice1 = findDeviceById(manager, newSource);
                        if (newDevice1 == null) {
                            System.out.println("Device not found. Please enter a valid source device ID.");
                            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Device Not Found");
                        }
                    }

                    while (newDevice2 == null) {
                        System.out.print("Enter destination device ID: ");
                        newDestination = newDestinationInput.nextLine().toUpperCase();
                        newDevice2 = findDeviceById(manager, newDestination);
                        if (newDevice2 == null) {
                            System.out.println("Device not found. Please enter a valid destination device ID.");
                            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Device Not Found");
                        }
                    }

                    System.out.println(routeManager.printRoute(routeManager.findRoute(newDevice1, newDevice2)));

                    break;

                case "add device":
                    Scanner inputScanner = new Scanner(System.in);

                    String deviceID = "";
                    String deviceType = "";
                    NetworkDevice newDevice = null;

                    while (true) {
                        System.out.print("Enter the new device ID: ");
                        deviceID = inputScanner.nextLine().trim();

                        if (!deviceID.isEmpty() && findDeviceById(manager, deviceID) == null) {
                            break;
                        } else if (deviceID.isEmpty()) {
                            System.out.println("Device ID cannot be empty. Please try again.");
                        } else {
                            System.out.println("Device ID already exists. Please enter a new ID.");
                        }
                    }

                    Set<String> endDeviceTypes = Set.of("Server", "Laptop", "PC");
                    Set<String> connectionDeviceTypes = Set.of("Router", "Firewall", "Switch", "WAP");

                    while (true) {
                        System.out.print("Enter the new device type: ");
                        deviceType = inputScanner.nextLine().trim();
                        deviceID = deviceID.toUpperCase();

                        if (endDeviceTypes.contains(deviceType) || connectionDeviceTypes.contains(deviceType)) {
                            if (endDeviceTypes.contains(deviceType)) {
                                newDevice = new EndDevice(deviceID, deviceType, true);
                                manager.addDevice(newDevice);
                                routeManager.addDevice(newDevice);

                                // Configure end device
                                String interfaceConfig = promptForNonEmptyInput(inputScanner, "Enter the Interface: ");
                                String macAddress = promptForNonEmptyInput(inputScanner, "Enter the MAC Address: ");
                                String ipAddress = promptForNonEmptyInput(inputScanner, "Enter the IP Address: ");
                                String subnetMask = promptForNonEmptyInput(inputScanner, "Enter the Subnet Mask: ");

                                DeviceConfiguration config = new DeviceConfiguration(deviceID, interfaceConfig,
                                        macAddress,
                                        ipAddress, subnetMask);
                                manager.configureDevice(config.id, config);

                                loggingManager.logEvent(Level.INFO,
                                        dtf.format(now) + " Device added: " + deviceID + ", Type: " + deviceType);
                                loggingManager.logEvent(Level.CONFIG,
                                        dtf.format(now) + " Configuration: " + config.getConfig());

                            } else if (connectionDeviceTypes.contains(deviceType)) {
                                newDevice = new ConnectionDevice(deviceID, deviceType);
                                manager.addDevice(newDevice);
                                routeManager.addDevice(newDevice);
                                loggingManager.logEvent(Level.INFO,
                                        dtf.format(now) + " Device added: " + deviceID + ", Type: " + deviceType);
                            }
                            System.out.println("\nNow setting up connections for the device:");
                            while (true) {
                                System.out.print("Add a connection (type 'done' to finish): ");
                                String connectionID = inputScanner.nextLine().trim().toUpperCase();

                                if (connectionID.equalsIgnoreCase("done")) {
                                    break;
                                } else if (connectionID.isEmpty()) {
                                    System.out.println("Connection ID cannot be empty.");
                                } else {
                                    NetworkDevice connectedDevice = findDeviceById(manager, connectionID);
                                    if (connectedDevice == null) {
                                        System.out.println("Device not found. Please enter a valid connection ID.");
                                    } else {
                                        handleRouteCreation(routeManager, loggingManager, dtf, now, newDevice,
                                                connectedDevice);
                                    }
                                }
                            }
                            break;
                        } else {
                            System.out.println(
                                    "Must be valid device type. Router, Firewall, Server, Switch WAP, PC, Laptop");
                        }

                    }
                    break;

                case "rm device":
                    Scanner RemoveScanner = new Scanner(System.in);

                    while (true) {
                        System.out.print("Enter the device ID to remove: ");
                        String deviceId = RemoveScanner.nextLine().trim().toUpperCase();

                        NetworkDevice deviceToRemove = findDeviceById(manager, deviceId);

                        if (deviceToRemove == null) {
                            System.out.println("Device not found. Please enter a valid device ID.");
                        } else {
                            manager.removeDevice(deviceId);
                            routeManager.removeRoute(deviceToRemove);

                            System.out.println("Device removed successfully.");
                            loggingManager.logEvent(Level.INFO,
                                    dtf.format(now) + " Device removed: " + deviceId);

                            break;
                        }
                    }

                    break;

                case "add conf":
                    Scanner ConfScanner = new Scanner(System.in);

                    while (true) {
                        System.out.print("Enter the device ID: ");
                        String deviceId = ConfScanner.nextLine().trim().toUpperCase();

                        NetworkDevice device = findDeviceById(manager, deviceId);

                        if (device == null || (device instanceof ConnectionDevice)) {
                            System.out.println(
                                    "Device not found or Invalid Device Type. Please enter a valid device ID.");
                        } else {
                            String interfaceConfig = promptForNonEmptyInput(ConfScanner, "Enter the Interface: ");
                            String macAddress = promptForNonEmptyInput(ConfScanner, "Enter the MAC Address: ");
                            String ipAddress = promptForNonEmptyInput(ConfScanner, "Enter the IP Address: ");
                            String subnetMask = promptForNonEmptyInput(ConfScanner, "Enter the Subnet Mask: ");

                            DeviceConfiguration config = new DeviceConfiguration(device.id, interfaceConfig,
                                    macAddress,
                                    ipAddress, subnetMask);
                            manager.configureDevice(config.id, config);

                            System.out.println("Configuration set successfully.");
                            loggingManager.logEvent(Level.INFO,
                                    dtf.format(now) + " Configuration set: " + deviceId + ", Config: " + config);
                            loggingManager.logEvent(Level.CONFIG,
                                    dtf.format(now) + " Configuration: " + config.getConfig());

                            break;
                        }
                    }
                    break;
            }

        }
        newInput.close();
    }

    // function used to ensure a device exits by checking its id against the device
    // list

    private static NetworkDevice findDeviceById(NetworkDeviceManager manager, String deviceId) {
        for (NetworkDevice device : manager.getDevices()) {
            if (device.id.equals(deviceId)) {
                return device;
            }
        }
        return null;

    }

    // ensuring that no input is left empty by the user

    private static String promptForNonEmptyInput(Scanner scanner, String message) {
        String input;
        do {
            System.out.print(message);
            input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("Input cannot be empty. Please try again.");
            }
        } while (input.isEmpty());
        return input;
    }

    // addition of routes taking advatage of polymorphism by making sure that two
    // end devices are not connected to each other

    private static void handleRouteCreation(RouterManager routeManager, LoggingManager loggingManager,
            DateTimeFormatter dtf, LocalDateTime now, NetworkDevice source, NetworkDevice target) {
        if (source instanceof EndDevice && target instanceof EndDevice) {
            System.out.println("Cannot connect EndDevice to EndDevice.");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + " Cannot connect EndDevice to EndDevice.");
        } else {
            routeManager.addRoute(source, target, 1);
            loggingManager.logEvent(Level.INFO, dtf.format(now) + " Route added: " + source.id + " -> " + target.id);
        }

    }

    private static String[] inputErrorHandle(String[] newArgs, LoggingManager loggingManager,
            DateTimeFormatter dtf, LocalDateTime now, Scanner scanner) { // Add Scanner parameter
        // error handling meaning that if the incorrect amount of arguments are passed
        // you must re pass them

        loggingManager.logEvent(Level.WARNING, "Invalid Inputs");

        System.out.print("Devices File: ");
        String deviceFilePath = scanner.nextLine();
        while (!new File(deviceFilePath).exists()) {
            System.out.println("Error: Devices file does not exist. Please enter a valid file path.");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Invalid File Path");
            System.out.print("Devices File: ");
            deviceFilePath = scanner.nextLine();
        }
        newArgs[0] = deviceFilePath;

        System.out.print("Connections File: ");
        String connectionFilePath = scanner.nextLine();
        while (!new File(connectionFilePath).exists()) {
            System.out.println("Error: Connections file does not exist. Please enter a valid file path.");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Invalid File Path");
            System.out.print("Connections File: ");
            connectionFilePath = scanner.nextLine();
        }
        newArgs[1] = connectionFilePath;

        System.out.print("Start Device: ");
        String startDevice = scanner.nextLine();
        while (startDevice.isEmpty()) {
            System.out.println("Error: Start device cannot be empty. Please enter a valid device name.");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Invalid Device Name");
            System.out.print("Start Device: ");
            startDevice = scanner.nextLine();
        }
        newArgs[2] = startDevice.toUpperCase();

        System.out.print("End Device: ");
        String endDevice = scanner.nextLine();
        while (endDevice.isEmpty()) {
            System.out.println("Error: End device cannot be empty. Please enter a valid device name.");
            loggingManager.logEvent(Level.WARNING, dtf.format(now) + "Invalid Device Name");
            System.out.print("End Device: ");
            endDevice = scanner.nextLine();
        }
        newArgs[3] = endDevice.toUpperCase();

        if (new File(newArgs[0]).exists() && new File(newArgs[1]).exists() && !newArgs[2].isEmpty()
                && !newArgs[3].isEmpty()) {
        }
        return newArgs;
    }
}
