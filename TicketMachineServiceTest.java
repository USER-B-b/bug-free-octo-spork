package edu.jju.subway.service;

import edu.jju.subway.model.PurchaseResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TicketMachineServiceTest {

    @Test
    void shouldCalculateTransferRouteFare() {
        SubwayNetwork network = new SubwayNetwork();

        assertEquals(3.0, network.calculateFare("南门", "湿地公园"));
        assertEquals(
                "南门 -> 图书馆 -> 人民广场 -> 火车站 -> 湿地公园",
                String.join(" -> ", network.findRoute("南门", "湿地公园"))
        );
    }

    @Test
    void shouldDeductTransitCardBalanceAfterPurchase() {
        TicketMachineService service = new TicketMachineService();

        PurchaseResult result = service.buyWithCard("南门", "体育中心");

        assertTrue(result.isSuccess());
        assertEquals(27.0, service.getTransitCard().getBalance());
    }

    @Test
    void shouldReturnChangeForCashPayment() {
        TicketMachineService service = new TicketMachineService();

        PurchaseResult result = service.buyWithCash("大学城", "火车站", 10.0);

        assertTrue(result.isSuccess());
        assertEquals(7.0, result.getTicket().getChange());
    }

    @Test
    void shouldBlockWrongExitStation() {
        TicketMachineService service = new TicketMachineService();
        service.buyWithCard("大学城", "湿地公园");

        String message = service.validateExit("火车站");

        assertTrue(message.contains("出站失败"));
        assertFalse(message.contains("出站成功"));
    }
}
