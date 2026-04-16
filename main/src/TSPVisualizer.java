import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.util.List;

/**
 * TSPVisualizer — janela Swing que exibe os dois circuitos (tours) do TSP.
 *
 * - Tour nearest insertion: azul
 * - Tour smallest insertion: vermelho
 * - Pontos das cidades: preto
 * - Legenda com os comprimentos de cada tour
 */
public class TSPVisualizer {

    private static final Color COLOR_NEAREST  = new Color(30, 100, 220);   // azul
    private static final Color COLOR_SMALLEST = new Color(200, 40,  40);   // vermelho
    private static final Color COLOR_POINTS   = Color.BLACK;
    private static final int   WINDOW_SIZE    = 700;
    private static final int   PADDING        = 40;
    private static final double POINT_RADIUS  = 3.0;

    /**
     * Abre uma janela e desenha os dois tours sobre os pontos da instância.
     *
     * @param nearestTour  tour construído por nearest insertion
     * @param smallestTour tour construído por smallest insertion
     * @param points       lista de cidades (para calcular bounding box)
     * @param width        largura do plano definida no arquivo de entrada
     * @param height       altura do plano definida no arquivo de entrada
     */
    public static void draw(Tour nearestTour, Tour smallestTour,
                            List<Point> points, int width, int height) {

        JFrame frame = new JFrame("T4 – TSP Heurísticas de Inserção");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(WINDOW_SIZE + 2 * PADDING, WINDOW_SIZE + 2 * PADDING + 60);
        frame.setResizable(false);

        DrawPanel panel = new DrawPanel(nearestTour, smallestTour, points, width, height);
        frame.add(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // -----------------------------------------------------------------------

    private static class DrawPanel extends JPanel {

        private final Tour nearestTour;
        private final Tour smallestTour;
        private final List<Point> points;
        private final double scaleX;
        private final double scaleY;

        DrawPanel(Tour nearestTour, Tour smallestTour,
                  List<Point> points, int planeWidth, int planeHeight) {
            this.nearestTour  = nearestTour;
            this.smallestTour = smallestTour;
            this.points       = points;
            this.scaleX = (double) WINDOW_SIZE / planeWidth;
            this.scaleY = (double) WINDOW_SIZE / planeHeight;
            setPreferredSize(new Dimension(
                    WINDOW_SIZE + 2 * PADDING,
                    WINDOW_SIZE + 2 * PADDING + 60));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            // --- Tour nearest (azul) ---
            g2.setColor(COLOR_NEAREST);
            g2.setStroke(new BasicStroke(1.2f));
            drawTour(g2, nearestTour);

            // --- Tour smallest (vermelho) ---
            g2.setColor(COLOR_SMALLEST);
            g2.setStroke(new BasicStroke(1.2f));
            drawTour(g2, smallestTour);

            // --- Pontos das cidades ---
            g2.setColor(COLOR_POINTS);
            for (Point p : points) {
                double cx = toScreenX(p.x());
                double cy = toScreenY(p.y());
                g2.fill(new Ellipse2D.Double(cx - POINT_RADIUS, cy - POINT_RADIUS,
                        POINT_RADIUS * 2, POINT_RADIUS * 2));
            }

            // --- Legenda ---
            drawLegend(g2);
        }

        private void drawTour(Graphics2D g2, Tour tour) {
            Point prev = null;
            Point firstPoint = null;
            for (Point p : tour) {
                if (firstPoint == null) firstPoint = p;
                if (prev != null) {
                    g2.draw(new Line2D.Double(
                            toScreenX(prev.x()), toScreenY(prev.y()),
                            toScreenX(p.x()),    toScreenY(p.y())));
                }
                prev = p;
            }
            // fecha o circuito
            if (prev != null && firstPoint != null && prev != firstPoint) {
                g2.draw(new Line2D.Double(
                        toScreenX(prev.x()),       toScreenY(prev.y()),
                        toScreenX(firstPoint.x()), toScreenY(firstPoint.y())));
            }
        }

        private void drawLegend(Graphics2D g2) {
            int legendX = PADDING;
            int legendY = WINDOW_SIZE + PADDING + 15;
            int boxSize = 12;
            int gap     = 8;

            g2.setFont(new Font("SansSerif", Font.PLAIN, 13));

            // Nearest
            g2.setColor(COLOR_NEAREST);
            g2.fillRect(legendX, legendY, boxSize, boxSize);
            g2.setColor(Color.BLACK);
            g2.drawString(String.format("Nearest Insertion  →  comprimento: %.2f",
                    nearestTour.length()), legendX + boxSize + gap, legendY + boxSize);

            // Smallest
            legendY += 22;
            g2.setColor(COLOR_SMALLEST);
            g2.fillRect(legendX, legendY, boxSize, boxSize);
            g2.setColor(Color.BLACK);
            g2.drawString(String.format("Smallest Insertion →  comprimento: %.2f",
                    smallestTour.length()), legendX + boxSize + gap, legendY + boxSize);
        }

        private double toScreenX(double x) {
            return PADDING + x * scaleX;
        }

        private double toScreenY(double y) {
            // Y invertido: a origem do arquivo é canto inferior esquerdo
            return PADDING + WINDOW_SIZE - y * scaleY;
        }
    }
}
