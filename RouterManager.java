/* This class primarily does the calculation of
* routes between devices. The actions will be based
* on the devices added to a particular route.
* The devices added here should be a subset of the ones
* added to the NetworkDeviceManager. You shouldn't add
* a device to the RouteManager if they aren't in the
* NetworkDeviceManager. 
*/

import java.util.Map;
import java.util.PriorityQueue;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;

// route manager for the construction of graph, and finding the 
// shortest route between two devies. 

public class RouterManager {

    Map<NetworkDevice, List<Map.Entry<NetworkDevice, Integer>>> routes;

    public RouterManager() {
        this.routes = new LinkedHashMap<>();
    }

    public void addDevice(NetworkDevice device) {
        if (!routes.containsKey(device)) {
            routes.put(device, new ArrayList<>());
        }
    }

    public boolean addRoute(NetworkDevice source, NetworkDevice destination, int weight) {

        if (routes.containsKey(source) && routes.containsKey(destination)) {
            List<Map.Entry<NetworkDevice, Integer>> routeList = routes.get(source);
            routeList.add(new AbstractMap.SimpleEntry<>(destination, weight));

            List<Map.Entry<NetworkDevice, Integer>> routeList2 = routes.get(destination);
            routeList2.add(new AbstractMap.SimpleEntry<>(source, weight));

        }
        return false;

    }

    public void removeRoute(NetworkDevice Device) {
        routes.remove(Device);
        for (List<Map.Entry<NetworkDevice, Integer>> connections : routes.values()) {
            connections.removeIf(entry -> entry.getKey().equals(Device));
        }
    }

    // Implementation of A* algorithm, for finding distance between two points

    public List<String> findRoute(NetworkDevice source, NetworkDevice destination) {
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(Node::getF));
        Map<NetworkDevice, Integer> gScore = new HashMap<>();
        Map<NetworkDevice, NetworkDevice> cameFrom = new HashMap<>();

        for (NetworkDevice node : routes.keySet()) {
            gScore.put(node, Integer.MAX_VALUE);
        }
        gScore.put(source, 0);

        openSet.add(new Node(source, 0, heuristic(source, destination)));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            if (current.device.equals(destination)) {
                return reconstructPath(cameFrom, current.device);
            }

            for (Map.Entry<NetworkDevice, Integer> neighbor : routes.get(current.device)) {
                NetworkDevice neighborDevice = neighbor.getKey();
                int tentativeGScore = gScore.get(current.device) + neighbor.getValue();

                if (tentativeGScore < gScore.get(neighborDevice)) {
                    cameFrom.put(neighborDevice, current.device);
                    gScore.put(neighborDevice, tentativeGScore);

                    int fScore = tentativeGScore + heuristic(neighborDevice, destination);
                    openSet.add(new Node(neighborDevice, tentativeGScore, fScore));
                }
            }
        }

        return Collections.emptyList();
    }

    // prints the routes found between two devices using the find route method.
    public String printRoute(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            System.out.println("No route available");
        }
        String route = String.join(" -> ", paths);
        return route;
    }

    private int heuristic(NetworkDevice current, NetworkDevice goal) {
        return 0;
    }

    // once path is founds its used for the reconstruction of the path.
    private List<String> reconstructPath(Map<NetworkDevice, NetworkDevice> cameFrom, NetworkDevice current) {
        List<String> path = new LinkedList<>();
        while (current != null) {
            path.add(0, current.id);
            current = cameFrom.get(current);
        }
        return path;
    }

    // Specific node storage, giving them the g and f values
    private static class Node {
        NetworkDevice device;
        int g;
        int f;

        Node(NetworkDevice device, int g, int f) {
            this.device = device;
            this.g = g;
            this.f = f;
        }

        public int getF() {
            return f;
        }
    }

    // Method to print the graph in format of a dictionary, with subdict, that shows
    // the weigh of each route, allowing determiation of fastest route

    public Map<String, List<Map.Entry<String, Integer>>> getRoutes() {
        Map<String, List<Map.Entry<String, Integer>>> transformedRoutes = new LinkedHashMap<>();

        for (Map.Entry<NetworkDevice, List<Map.Entry<NetworkDevice, Integer>>> entry : routes.entrySet()) {
            String deviceId = entry.getKey().id;

            // Transform the list of routes
            List<Map.Entry<String, Integer>> transformedList = new ArrayList<>();
            for (Map.Entry<NetworkDevice, Integer> route : entry.getValue()) {
                String destinationId = route.getKey().id;
                transformedList.add(new AbstractMap.SimpleEntry<>(destinationId, route.getValue()));
            }

            transformedRoutes.put(deviceId, transformedList);
        }

        return Collections.unmodifiableMap(transformedRoutes);
    }

}
