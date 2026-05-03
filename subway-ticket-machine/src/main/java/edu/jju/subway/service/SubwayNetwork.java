package edu.jju.subway.service;

import edu.jju.subway.model.Line;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class SubwayNetwork {
    private final Map<Line, List<String>> lineStations = new EnumMap<>(Line.class);
    private final Map<String, List<String>> adjacency = new LinkedHashMap<>();
    private final Map<String, List<Line>> stationLines = new HashMap<>();

    public SubwayNetwork() {
        lineStations.put(Line.LINE_1, List.of("南门", "图书馆", "人民广场", "体育中心", "高铁站"));
        lineStations.put(Line.LINE_2, List.of("大学城", "科技园", "人民广场", "火车站", "湿地公园"));

        for (Map.Entry<Line, List<String>> entry : lineStations.entrySet()) {
            registerLine(entry.getKey(), entry.getValue());
        }
    }

    private void registerLine(Line line, List<String> stations) {
        for (int i = 0; i < stations.size(); i++) {
            String station = stations.get(i);
            adjacency.computeIfAbsent(station, key -> new ArrayList<>());
            stationLines.computeIfAbsent(station, key -> new ArrayList<>()).add(line);

            if (i > 0) {
                connect(stations.get(i - 1), station);
            }
        }
    }

    private void connect(String stationA, String stationB) {
        adjacency.get(stationA).add(stationB);
        adjacency.get(stationB).add(stationA);
    }

    public List<String> getStations() {
        return new ArrayList<>(adjacency.keySet());
    }

    public Map<Line, List<String>> getLineStations() {
        return Collections.unmodifiableMap(lineStations);
    }

    public List<Line> getStationLines(String station) {
        return stationLines.getOrDefault(station, List.of());
    }

    public List<String> findRoute(String startStation, String endStation) {
        if (!adjacency.containsKey(startStation) || !adjacency.containsKey(endStation)) {
            return List.of();
        }
        if (startStation.equals(endStation)) {
            return List.of(startStation);
        }

        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> previous = new HashMap<>();
        Set<String> visited = new LinkedHashSet<>();

        queue.offer(startStation);
        visited.add(startStation);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(endStation)) {
                break;
            }
            for (String next : adjacency.getOrDefault(current, List.of())) {
                if (!visited.contains(next)) {
                    visited.add(next);
                    previous.put(next, current);
                    queue.offer(next);
                }
            }
        }

        if (!visited.contains(endStation)) {
            return List.of();
        }

        List<String> route = new ArrayList<>();
        String current = endStation;
        while (current != null) {
            route.add(current);
            current = previous.get(current);
        }
        Collections.reverse(route);
        return route;
    }

    public double calculateFare(String startStation, String endStation) {
        int stops = Math.max(0, findRoute(startStation, endStation).size() - 1);
        if (stops <= 2) {
            return 2.0;
        }
        if (stops <= 4) {
            return 3.0;
        }
        return 4.0;
    }

    public String buildRouteDescription(List<String> route) {
        if (route.isEmpty()) {
            return "未查询到有效路径。";
        }
        if (route.size() == 1) {
            return "起点与终点相同，无需购票。";
        }

        StringBuilder builder = new StringBuilder();
        builder.append(String.join(" -> ", route));
        builder.append(System.lineSeparator())
               .append("共经过 ").append(route.size() - 1).append(" 站");

        if (isTransferRoute(route)) {
            builder.append("，在人民广场换乘。");
        } else {
            builder.append("，无需换乘。");
        }
        return builder.toString();
    }

    private boolean isTransferRoute(List<String> route) {
        if (!route.contains("人民广场")) {
            return false;
        }
        String start = route.get(0);
        String end = route.get(route.size() - 1);
        return !sharesLine(start, end);
    }

    private boolean sharesLine(String stationA, String stationB) {
        for (Line line : getStationLines(stationA)) {
            if (getStationLines(stationB).contains(line)) {
                return true;
            }
        }
        return false;
    }
}
