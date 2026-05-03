package edu.jju.subway.ui;

import edu.jju.subway.model.Line;
import edu.jju.subway.service.SubwayNetwork;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SubwayMapPanel extends JPanel {
    private final SubwayNetwork network;
    private final Map<String, Point> points = new HashMap<>();
    private List<String> highlightedRoute = List.of();

    public SubwayMapPanel(SubwayNetwork network) {
        this.network = network;
        setBackground(new Color(248, 250, 252));
        initPoints();
    }

    public void setHighlightedRoute(List<String> highlightedRoute) {
        this.highlightedRoute = highlightedRoute == null ? List.of() : List.copyOf(highlightedRoute);
        repaint();
    }

    private void initPoints() {
        points.put("南门", new Point(70, 190));
        points.put("图书馆", new Point(165, 190));
        points.put("人民广场", new Point(270, 190));
        points.put("体育中心", new Point(385, 190));
        points.put("高铁站", new Point(500, 190));

        points.put("大学城", new Point(270, 60));
        points.put("科技园", new Point(270, 125));
        points.put("火车站", new Point(270, 265));
        points.put("湿地公园", new Point(270, 330));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2);
        drawLine(g2, Line.LINE_1, new Color(20, 138, 78));
        drawLine(g2, Line.LINE_2, new Color(220, 93, 0));
        drawHighlight(g2);
        drawStations(g2);
        drawLegend(g2);

        g2.dispose();
    }

    private void drawBackground(Graphics2D g2) {
        g2.setColor(new Color(230, 236, 242));
        for (int x = 20; x < getWidth(); x += 40) {
            g2.drawLine(x, 20, x, getHeight() - 20);
        }
        for (int y = 20; y < getHeight(); y += 40) {
            g2.drawLine(20, y, getWidth() - 20, y);
        }
    }

    private void drawLine(Graphics2D g2, Line line, Color color) {
        List<String> stations = network.getLineStations().get(line);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < stations.size() - 1; i++) {
            Point start = points.get(stations.get(i));
            Point end = points.get(stations.get(i + 1));
            g2.drawLine(start.x, start.y, end.x, end.y);
        }
    }

    private void drawHighlight(Graphics2D g2) {
        if (highlightedRoute.size() < 2) {
            return;
        }
        g2.setColor(new Color(36, 99, 235));
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < highlightedRoute.size() - 1; i++) {
            Point start = points.get(highlightedRoute.get(i));
            Point end = points.get(highlightedRoute.get(i + 1));
            if (start != null && end != null) {
                g2.drawLine(start.x, start.y, end.x, end.y);
            }
        }
    }

    private void drawStations(Graphics2D g2) {
        g2.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 15));
        for (Map.Entry<String, Point> entry : points.entrySet()) {
            String station = entry.getKey();
            Point point = entry.getValue();
            boolean highlighted = highlightedRoute.contains(station);

            g2.setColor(highlighted ? new Color(30, 64, 175) : Color.WHITE);
            g2.fillOval(point.x - 11, point.y - 11, 22, 22);
            g2.setColor(new Color(31, 41, 55));
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(point.x - 11, point.y - 11, 22, 22);

            int textX = point.x - 24;
            int textY = point.y - 18;
            if ("人民广场".equals(station)) {
                textX = point.x - 32;
                textY = point.y - 20;
            }
            if ("大学城".equals(station) || "湿地公园".equals(station)) {
                textX = point.x + 16;
                textY = point.y + 5;
            }
            if ("科技园".equals(station) || "火车站".equals(station)) {
                textX = point.x + 16;
                textY = point.y + 5;
            }
            g2.drawString(station, textX, textY);
        }
    }

    private void drawLegend(Graphics2D g2) {
        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Microsoft YaHei UI", Font.BOLD, 18));
        g2.drawString("地铁线路示意图", 28, 30);

        g2.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 13));
        g2.setColor(new Color(20, 138, 78));
        g2.fillRoundRect(30, 355, 18, 8, 8, 8);
        g2.setColor(new Color(31, 41, 55));
        g2.drawString("1号线", 58, 364);

        g2.setColor(new Color(220, 93, 0));
        g2.fillRoundRect(120, 355, 18, 8, 8, 8);
        g2.setColor(new Color(31, 41, 55));
        g2.drawString("2号线", 148, 364);

        g2.setColor(new Color(36, 99, 235));
        g2.fillRoundRect(210, 355, 18, 8, 8, 8);
        g2.setColor(new Color(31, 41, 55));
        g2.drawString("当前路线", 238, 364);
    }
}
