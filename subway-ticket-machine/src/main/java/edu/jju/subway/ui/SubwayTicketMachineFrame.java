package edu.jju.subway.ui;

import edu.jju.subway.model.PurchaseResult;
import edu.jju.subway.model.Ticket;
import edu.jju.subway.service.TicketMachineService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SubwayTicketMachineFrame extends JFrame {
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final TicketMachineService service;
    private final JComboBox<String> startComboBox;
    private final JComboBox<String> endComboBox;
    private final JComboBox<String> paymentComboBox;
    private final JComboBox<String> exitComboBox;
    private final JTextField cashField;
    private final JTextArea outputArea;
    private final JLabel fareLabel;
    private final JLabel routeLabel;
    private final JLabel cardLabel;
    private final SubwayMapPanel mapPanel;

    public SubwayTicketMachineFrame(TicketMachineService service) {
        this.service = service;

        setTitle("地铁售票机系统");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(16, 16));

        List<String> stations = service.getNetwork().getStations();
        startComboBox = new JComboBox<>(stations.toArray(String[]::new));
        endComboBox = new JComboBox<>(stations.toArray(String[]::new));
        paymentComboBox = new JComboBox<>(new String[]{"一卡通", "现金"});
        exitComboBox = new JComboBox<>(stations.toArray(String[]::new));
        cashField = new JTextField(8);
        outputArea = new JTextArea();
        fareLabel = new JLabel();
        routeLabel = new JLabel();
        cardLabel = new JLabel();
        mapPanel = new SubwayMapPanel(service.getNetwork());

        initFrame();
        bindEvents();
        refreshStatus();
    }

    private void initFrame() {
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(16, 16, 16, 16));
        add(buildTopPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
    }

    private JPanel buildTopPanel() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        topPanel.setOpaque(false);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        inputPanel.setBorder(buildTitledBorder("购票输入区"));
        inputPanel.setBackground(Color.WHITE);

        inputPanel.add(buildLabel("起点站"));
        inputPanel.add(startComboBox);
        inputPanel.add(buildLabel("终点站"));
        inputPanel.add(endComboBox);
        inputPanel.add(buildLabel("支付方式"));
        inputPanel.add(paymentComboBox);
        inputPanel.add(buildLabel("现金金额"));
        inputPanel.add(cashField);

        JButton buyButton = new JButton("确认购票");
        JButton resetCardButton = new JButton("重置一卡通");
        JButton clearLogButton = new JButton("清空日志");
        inputPanel.add(buyButton);
        inputPanel.add(resetCardButton);
        inputPanel.add(clearLogButton);

        buyButton.addActionListener(event -> handlePurchase());
        resetCardButton.addActionListener(event -> {
            service.resetDemoCard();
            appendLog("系统", "已将演示一卡通余额重置为 30.00 元。");
            refreshStatus();
        });
        clearLogButton.addActionListener(event -> outputArea.setText(""));

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 0));
        statusPanel.setBorder(buildTitledBorder("运行状态"));
        statusPanel.setBackground(Color.WHITE);

        JLabel exitLabel = buildLabel("出站校验");
        JButton exitButton = new JButton("尝试出站");
        exitButton.addActionListener(event -> handleExitCheck());

        statusPanel.add(fareLabel);
        statusPanel.add(routeLabel);
        statusPanel.add(cardLabel);
        statusPanel.add(exitLabel);
        statusPanel.add(exitComboBox);
        statusPanel.add(exitButton);

        topPanel.add(inputPanel);
        topPanel.add(statusPanel);
        return topPanel;
    }

    private JPanel buildCenterPanel() {
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        centerPanel.setOpaque(false);

        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(buildTitledBorder("运行结果输出"));
        logPanel.setBackground(Color.WHITE);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 15));
        outputArea.setMargin(new java.awt.Insets(12, 12, 12, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        logPanel.add(scrollPane, BorderLayout.CENTER);

        mapPanel.setBorder(buildTitledBorder("线路展示"));
        mapPanel.setPreferredSize(new Dimension(520, 420));

        centerPanel.add(logPanel);
        centerPanel.add(mapPanel);
        return centerPanel;
    }

    private void bindEvents() {
        startComboBox.addActionListener(event -> refreshStatus());
        endComboBox.addActionListener(event -> refreshStatus());
        paymentComboBox.addActionListener(event -> updatePaymentInputState());
    }

    private void refreshStatus() {
        String startStation = getSelectedStation(startComboBox);
        String endStation = getSelectedStation(endComboBox);
        List<String> route = service.getNetwork().findRoute(startStation, endStation);

        if (startStation.equals(endStation)) {
            fareLabel.setText("当前票价：0.00 元");
            routeLabel.setText("路线预览：起点与终点相同");
            mapPanel.setHighlightedRoute(List.of(startStation));
        } else {
            double fare = service.getNetwork().calculateFare(startStation, endStation);
            fareLabel.setText(String.format("当前票价：%.2f 元", fare));
            routeLabel.setText("路线预览：" + String.join(" -> ", route));
            mapPanel.setHighlightedRoute(route);
        }

        cardLabel.setText(String.format("一卡通余额：%.2f 元", service.getTransitCard().getBalance()));
        updatePaymentInputState();
    }

    private void updatePaymentInputState() {
        boolean cashSelected = "现金".equals(paymentComboBox.getSelectedItem());
        cashField.setEnabled(cashSelected);
        cashField.setBackground(cashSelected ? Color.WHITE : new Color(229, 231, 235));
        if (!cashSelected) {
            cashField.setText("");
        }
    }

    private void handlePurchase() {
        String startStation = getSelectedStation(startComboBox);
        String endStation = getSelectedStation(endComboBox);
        PurchaseResult result;

        if ("现金".equals(paymentComboBox.getSelectedItem())) {
            double cash;
            try {
                cash = Double.parseDouble(cashField.getText().trim());
            } catch (NumberFormatException exception) {
                JOptionPane.showMessageDialog(this, "请输入有效的现金金额。", "输入错误", JOptionPane.WARNING_MESSAGE);
                return;
            }
            result = service.buyWithCash(startStation, endStation, cash);
        } else {
            result = service.buyWithCard(startStation, endStation);
        }

        appendLog(result.isSuccess() ? "购票成功" : "购票失败", result.getMessage());
        if (result.getTicket() != null) {
            mapPanel.setHighlightedRoute(result.getTicket().getRoute());
        }
        refreshStatus();
    }

    private void handleExitCheck() {
        String exitStation = getSelectedStation(exitComboBox);
        Ticket currentTicket = service.getCurrentTicket();
        String message = service.validateExit(exitStation);
        appendLog("出站校验", message);

        if (currentTicket == null) {
            mapPanel.setHighlightedRoute(List.of());
        } else if (!currentTicket.getEndStation().equals(exitStation)) {
            mapPanel.setHighlightedRoute(currentTicket.getRoute());
        } else {
            refreshStatus();
        }
        refreshStatus();
    }

    private void appendLog(String title, String content) {
        String time = LocalTime.now().format(TIME_FORMATTER);
        outputArea.append("[" + time + "] " + title + System.lineSeparator());
        outputArea.append(content + System.lineSeparator());
        outputArea.append("----------------------------------------" + System.lineSeparator());
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private JLabel buildLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei UI", Font.PLAIN, 14));
        label.setHorizontalAlignment(SwingConstants.LEFT);
        return label;
    }

    private javax.swing.border.Border buildTitledBorder(String title) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(6, 8, 8, 8),
                        title,
                        0,
                        0,
                        new Font("Microsoft YaHei UI", Font.BOLD, 15),
                        new Color(15, 23, 42))
        );
    }

    private String getSelectedStation(JComboBox<String> comboBox) {
        return String.valueOf(comboBox.getSelectedItem());
    }

    public void setDemoState(String startStation, String endStation, String paymentMethod,
                             String cashAmount, String exitStation) {
        Runnable runnable = () -> {
            startComboBox.setSelectedItem(startStation);
            endComboBox.setSelectedItem(endStation);
            paymentComboBox.setSelectedItem(paymentMethod);
            cashField.setText(cashAmount);
            exitComboBox.setSelectedItem(exitStation);
            refreshStatus();
        };
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            SwingUtilities.invokeLater(runnable);
        }
    }

    public void performPurchaseForDemo() {
        Runnable runnable = this::handlePurchase;
        if (SwingUtilities.isEventDispatchThread()) {
            runnable.run();
        } else {
            SwingUtilities.invokeLater(runnable);
        }
    }
}
