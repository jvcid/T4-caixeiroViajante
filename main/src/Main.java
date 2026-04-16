import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Main — ponto de entrada do T4.
 *
 * Lê um arquivo de cidades no formato:
 *   largura altura
 *   x0 y0
 *   x1 y1
 *   ...
 *
 * Constrói dois tours (nearest e smallest insertion) e aciona o visualizador.
 *
 * Uso: java Main <arquivo>
 * Exemplo: java Main dados/tsp10.txt
 */
public class Main {

    public static void main(String[] args) throws FileNotFoundException {
        String filename = (args.length > 0) ? args[0] : "dados/usa13509.txt";

        Scanner sc = new Scanner(new File(filename)).useLocale(Locale.US);

        // Primeira linha: dimensões do plano
        int width  = sc.nextInt();
        int height = sc.nextInt();

        // Lê todos os pontos
        List<Point> points = new ArrayList<>();
        while (sc.hasNextDouble()) {
            double x = sc.nextDouble();
            double y = sc.nextDouble();
            points.add(new Point(x, y));
        }
        sc.close();

        System.out.println("Arquivo : " + filename);
        System.out.println("Pontos  : " + points.size());


        // Tour 1: Nearest Insertion

        Tour nearestTour = new Tour();
        for (Point p : points) {
            nearestTour.insertNearest(p);
        }
        System.out.printf("Nearest Insertion  → comprimento: %.2f%n", nearestTour.length());


        // Tour 2: Smallest Insertion (Cheapest Insertion)

        Tour smallestTour = new Tour();
        for (Point p : points) {
            smallestTour.insertSmallest(p);
        }
        System.out.printf("Smallest Insertion → comprimento: %.2f%n", smallestTour.length());


        // Visualização

        TSPVisualizer.draw(nearestTour, smallestTour, points, width, height);
    }
}
