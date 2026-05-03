package edu.jju.subway.service;

import edu.jju.subway.model.PurchaseResult;
import edu.jju.subway.model.Ticket;
import edu.jju.subway.model.TransitCard;

import java.util.List;

public class TicketMachineService {
    private final SubwayNetwork network = new SubwayNetwork();
    private final TransitCard transitCard = new TransitCard("8888-2026", 30.0);
    private Ticket currentTicket;

    public SubwayNetwork getNetwork() {
        return network;
    }

    public TransitCard getTransitCard() {
        return transitCard;
    }

    public Ticket getCurrentTicket() {
        return currentTicket;
    }

    public PurchaseResult buyWithCard(String startStation, String endStation) {
        if (currentTicket != null) {
            return new PurchaseResult(false, "当前已有未出站车票，请先完成出站校验。", null);
        }
        if (startStation.equals(endStation)) {
            return new PurchaseResult(false, "起点与终点不能相同。", null);
        }

        List<String> route = network.findRoute(startStation, endStation);
        double fare = network.calculateFare(startStation, endStation);
        if (route.isEmpty()) {
            return new PurchaseResult(false, "路线不存在，无法购票。", null);
        }
        if (!transitCard.deduct(fare)) {
            return new PurchaseResult(false,
                    String.format("一卡通余额不足，当前余额为 %.2f 元。", transitCard.getBalance()), null);
        }

        currentTicket = new Ticket(startStation, endStation, route, fare, "一卡通", fare, 0.0);
        return new PurchaseResult(true, buildSuccessMessage(currentTicket), currentTicket);
    }

    public PurchaseResult buyWithCash(String startStation, String endStation, double cashReceived) {
        if (currentTicket != null) {
            return new PurchaseResult(false, "当前已有未出站车票，请先完成出站校验。", null);
        }
        if (startStation.equals(endStation)) {
            return new PurchaseResult(false, "起点与终点不能相同。", null);
        }

        List<String> route = network.findRoute(startStation, endStation);
        double fare = network.calculateFare(startStation, endStation);
        if (route.isEmpty()) {
            return new PurchaseResult(false, "路线不存在，无法购票。", null);
        }
        if (cashReceived < fare) {
            return new PurchaseResult(false,
                    String.format("现金不足，本次票价 %.2f 元，当前投入 %.2f 元。", fare, cashReceived), null);
        }

        double change = cashReceived - fare;
        currentTicket = new Ticket(startStation, endStation, route, fare, "现金", cashReceived, change);
        return new PurchaseResult(true, buildSuccessMessage(currentTicket), currentTicket);
    }

    public String validateExit(String exitStation) {
        if (currentTicket == null) {
            return "当前没有已购票记录，请先完成购票。";
        }
        if (currentTicket.getEndStation().equals(exitStation)) {
            String message = String.format("出站成功，欢迎到达 %s。", exitStation);
            currentTicket = null;
            return message;
        }
        return String.format("出站失败：当前车票终点为 %s，不能在 %s 出站。",
                currentTicket.getEndStation(), exitStation);
    }

    public void resetDemoCard() {
        transitCard.resetBalance();
    }

    private String buildSuccessMessage(Ticket ticket) {
        StringBuilder builder = new StringBuilder();
        builder.append("购票成功").append(System.lineSeparator())
               .append("起点：").append(ticket.getStartStation()).append(System.lineSeparator())
               .append("终点：").append(ticket.getEndStation()).append(System.lineSeparator())
               .append("票价：").append(String.format("%.2f 元", ticket.getFare())).append(System.lineSeparator())
               .append("支付方式：").append(ticket.getPaymentMethod()).append(System.lineSeparator())
               .append("路线：").append(String.join(" -> ", ticket.getRoute())).append(System.lineSeparator());

        if ("现金".equals(ticket.getPaymentMethod())) {
            builder.append("投入金额：").append(String.format("%.2f 元", ticket.getAmountPaid())).append(System.lineSeparator())
                   .append("找零：").append(String.format("%.2f 元", ticket.getChange())).append(System.lineSeparator());
        } else {
            builder.append("扣费后余额：")
                   .append(String.format("%.2f 元", transitCard.getBalance()))
                   .append(System.lineSeparator());
        }

        builder.append("请按照终点站出站，否则闸机将阻拦。");
        return builder.toString();
    }
}
