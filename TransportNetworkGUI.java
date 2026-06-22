import javax.swing.*;
import java.awt.*;
import java.util.*;

public class TransportNetworkGUI extends JFrame {

    private JTextArea outputArea;

    private HashMap<String, HashMap<String, Integer>> graph =
            new HashMap<>();

    public TransportNetworkGUI() {

        setTitle("Transportation Network Application");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel();

        JButton addCityBtn = new JButton("Add City");
        JButton addRoadBtn = new JButton("Add Road");
        JButton shortestPathBtn = new JButton("Shortest Path");
        JButton traversalBtn = new JButton("Traversal");
        JButton reachabilityBtn = new JButton("Reachability");
        JButton mstBtn = new JButton("Minimum Spanning Tree");

        topPanel.add(addCityBtn);
        topPanel.add(addRoadBtn);
        topPanel.add(shortestPathBtn);
        topPanel.add(traversalBtn);
        topPanel.add(reachabilityBtn);
        topPanel.add(mstBtn);

        add(topPanel, BorderLayout.NORTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);

        add(new JScrollPane(outputArea),
                BorderLayout.CENTER);

        // ADD CITY
        addCityBtn.addActionListener(e -> {

            String city =
                    JOptionPane.showInputDialog(
                            this,
                            "Enter City Name:"
                    );

            if (city != null &&
                    !city.trim().isEmpty()) {

                if (!graph.containsKey(city)) {

                    graph.put(
                            city,
                            new HashMap<>()
                    );

                    outputArea.append(
                            "City Added: "
                                    + city
                                    + "\n"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "City already exists!"
                    );
                }
            }
        });

        // ADD ROAD
        addRoadBtn.addActionListener(e -> {

            String source =
                    JOptionPane.showInputDialog(
                            this,
                            "Source City:"
                    );

            String destination =
                    JOptionPane.showInputDialog(
                            this,
                            "Destination City:"
                    );

            String distanceStr =
                    JOptionPane.showInputDialog(
                            this,
                            "Distance:"
                    );

            try {

                int distance =
                        Integer.parseInt(
                                distanceStr
                        );

                if (graph.containsKey(source)
                        &&
                        graph.containsKey(destination)) {

                    graph.get(source)
                            .put(
                                    destination,
                                    distance
                            );

                    graph.get(destination)
                            .put(
                                    source,
                                    distance
                            );

                    outputArea.append(
                            "Road Added: "
                                    + source
                                    + " <-> "
                                    + destination
                                    + " = "
                                    + distance
                                    + "\n"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "City not found!"
                    );
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid distance!"
                );
            }
        });

        // NETWORK DISPLAY
        traversalBtn.addActionListener(e -> {

            outputArea.append(
                    "\n===== NETWORK =====\n"
            );

            for (String city :
                    graph.keySet()) {

                outputArea.append(
                        city
                                + " -> "
                                + graph.get(city)
                                + "\n"
                );
            }

            outputArea.append(
                    "===================\n"
            );
        });

        // REACHABILITY (BFS)
        reachabilityBtn.addActionListener(e -> {

            String start =
                    JOptionPane.showInputDialog(
                            this,
                            "Enter Source City:"
                    );

            if (!graph.containsKey(start)) {

                outputArea.append(
                        "\nCity not found!\n"
                );

                return;
            }

            Set<String> visited =
                    new HashSet<>();

            Queue<String> queue =
                    new LinkedList<>();

            visited.add(start);
            queue.add(start);

            outputArea.append(
                    "\nReachable Cities from "
                            + start + ":\n"
            );

            while (!queue.isEmpty()) {

                String current =
                        queue.poll();

                outputArea.append(
                        current + "\n"
                );

                for (String neighbor :
                        graph.get(current).keySet()) {

                    if (!visited.contains(
                            neighbor)) {

                        visited.add(
                                neighbor
                        );

                        queue.add(
                                neighbor
                        );
                    }
                }
            }
        });

        // DIJKSTRA
        shortestPathBtn.addActionListener(e -> {

            String source =
                    JOptionPane.showInputDialog(
                            this,
                            "Enter Source City:"
                    );

            if (!graph.containsKey(source)) {

                outputArea.append(
                        "\nCity not found!\n"
                );

                return;
            }

            Map<String, Integer> dist =
                    new HashMap<>();

            for (String city :
                    graph.keySet()) {

                dist.put(
                        city,
                        Integer.MAX_VALUE
                );
            }

            dist.put(source, 0);

            PriorityQueue<String> pq =
                    new PriorityQueue<>(
                            Comparator.comparingInt(
                                    dist::get
                            )
                    );

            pq.add(source);

            while (!pq.isEmpty()) {

                String current =
                        pq.poll();

                for (Map.Entry<String, Integer> edge :
                        graph.get(current)
                                .entrySet()) {

                    String neighbor =
                            edge.getKey();

                    int weight =
                            edge.getValue();

                    if (dist.get(current)
                            + weight
                            < dist.get(neighbor)) {

                        dist.put(
                                neighbor,
                                dist.get(current)
                                        + weight
                        );

                        pq.add(
                                neighbor
                        );
                    }
                }
            }

            outputArea.append(
                    "\nShortest Paths from "
                            + source
                            + ":\n"
            );

            for (String city :
                    dist.keySet()) {

                outputArea.append(
                        city
                                + " = "
                                + dist.get(city)
                                + "\n"
                );
            }
        });

        // PRIM MST
        mstBtn.addActionListener(e -> {

            if (graph.isEmpty()) {
                return;
            }

            Set<String> visited =
                    new HashSet<>();

            String start =
                    graph.keySet()
                            .iterator()
                            .next();

            visited.add(start);

            int totalCost = 0;

            outputArea.append(
                    "\nMinimum Spanning Tree:\n"
            );

            while (visited.size()
                    < graph.size()) {

                String from = "";
                String to = "";

                int min =
                        Integer.MAX_VALUE;

                for (String city :
                        visited) {

                    for (Map.Entry<String, Integer> edge :
                            graph.get(city)
                                    .entrySet()) {

                        if (!visited.contains(
                                edge.getKey())
                                &&
                                edge.getValue()
                                        < min) {

                            min =
                                    edge.getValue();

                            from =
                                    city;

                            to =
                                    edge.getKey();
                        }
                    }
                }

                if (to.equals("")) {
                    break;
                }

                visited.add(to);

                totalCost += min;

                outputArea.append(
                        from
                                + " -> "
                                + to
                                + " = "
                                + min
                                + "\n"
                );
            }

            outputArea.append(
                    "Total Cost = "
                            + totalCost
                            + "\n"
            );
        });

        setVisible(true);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                TransportNetworkGUI::new
        );
    }
}