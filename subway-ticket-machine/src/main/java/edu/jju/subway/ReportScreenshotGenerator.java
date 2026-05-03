package edu.jju.subway;

import edu.jju.subway.service.TicketMachineService;
import edu.jju.subway.ui.SubwayTicketMachineFrame;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportScreenshotGenerator {
    private ReportScreenshotGenerator() {
    }

    public static void main(String[] args) throws Exception {
        Path outputDir = args.length > 0
                ? Path.of(args[0])
                : Path.of("..", "提交材料", "截图");
        Files.createDirectories(outputDir);

        SwingUtilities.invokeAndWait(() -> {
            SubwayTicketMachineFrame frame = new SubwayTicketMachineFrame(new TicketMachineService());
            frame.setVisible(true);
            frame.validate();

            try {
                saveFrame(frame, outputDir.resolve("初始界面.png"));
                frame.setDemoState("南门", "湿地公园", "现金", "10", "湿地公园");
                frame.performPurchaseForDemo();
                saveFrame(frame, outputDir.resolve("运行界面.png"));
            } catch (IOException exception) {
                throw new RuntimeException(exception);
            } finally {
                frame.dispose();
            }
        });
    }

    private static void saveFrame(SubwayTicketMachineFrame frame, Path outputPath) throws IOException {
        BufferedImage image = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        frame.paint(graphics);
        graphics.dispose();
        ImageIO.write(image, "png", outputPath.toFile());
    }
}
