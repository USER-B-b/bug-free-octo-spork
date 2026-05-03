package edu.jju.subway;

import edu.jju.subway.service.TicketMachineService;
import edu.jju.subway.ui.SubwayTicketMachineFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class SubwayTicketMachineApp {
    private SubwayTicketMachineApp() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            SubwayTicketMachineFrame frame = new SubwayTicketMachineFrame(new TicketMachineService());
            frame.setVisible(true);
        });
    }
}
