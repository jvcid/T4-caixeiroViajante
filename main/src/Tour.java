import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Tour representa um circuito (tour) do TSP como uma lista circular encadeada.
 *
 * Os métodos principais a serem implementados são:
 *   - insertNearest(Point p): heurística nearest insertion
 *   - insertSmallest(Point p): heurística smallest insertion (cheapest insertion)
 */
public class Tour implements Iterable<Point> {

    /** Nó interno da lista circular encadeada */
    private class Node {
        Point p;
        Node next;
    }

    private Node first; // primeiro nó do circuito (lista circular)
    private int size;   // número de cidades no circuito

    /** Cria um tour vazio */
    public Tour() {
        first = null;
        size = 0;
    }

    /** Cria um tour inicial com quatro pontos (usado em testes) */
    public Tour(Point a, Point b, Point c, Point d) {
        Node na = new Node(); na.p = a;
        Node nb = new Node(); nb.p = b;
        Node nc = new Node(); nc.p = c;
        Node nd = new Node(); nd.p = d;
        na.next = nb;
        nb.next = nc;
        nc.next = nd;
        nd.next = na;
        first = na;
        size = 4;
    }

    // -----------------------------------------------------------------------
    // Consultas básicas
    // -----------------------------------------------------------------------

    /** Retorna o número de cidades no circuito */
    public int size() {
        return size;
    }

    /**
     * Retorna o comprimento total do circuito.
     * Percorre todos os nós e soma a distância entre cada par consecutivo,
     * incluindo a aresta de fechamento (último → primeiro).
     */
    public double length() {
        if (first == null) return 0.0;
        double total = 0.0;
        Node current = first;
        do {
            total += current.p.distanceTo(current.next.p);
            current = current.next;
        } while (current != first);
        return total;
    }

    // -----------------------------------------------------------------------
    // Heurística 1: Nearest Insertion
    // -----------------------------------------------------------------------

    /**
     * Insere a cidade p no circuito usando a heurística nearest insertion.
     *
     * Estratégia:
     *   1. Encontra o nó do circuito cujo ponto está mais próximo de p.
     *   2. Insere p imediatamente após esse nó.
     *
     * O critério "inserir após o vizinho mais próximo" é a forma clássica de
     * nearest insertion em lista encadeada: como o vizinho mais próximo já
     * é o ponto de referência, inserir logo após ele minimiza a distorção
     * local no circuito.
     */
    public void insertNearest(Point p) {
        Node newNode = new Node();
        newNode.p = p;

        // Caso base: circuito vazio → p é o único nó (aponta para si mesmo)
        if (first == null) {
            newNode.next = newNode;
            first = newNode;
            size = 1;
            return;
        }

        // Percorre o circuito para encontrar o nó mais próximo de p
        Node nearest = first;
        double minDist = p.distanceTo(first.p);

        Node current = first.next;
        while (current != first) {
            double dist = p.distanceTo(current.p);
            if (dist < minDist) {
                minDist = dist;
                nearest = current;
            }
            current = current.next;
        }

        // Insere p logo após o nó mais próximo
        newNode.next = nearest.next;
        nearest.next = newNode;
        size++;
    }

    // -----------------------------------------------------------------------
    // Heurística 2: Smallest Insertion (Cheapest Insertion)
    // -----------------------------------------------------------------------

    /**
     * Insere a cidade p no circuito usando a heurística smallest insertion
     * (também chamada de cheapest insertion).
     *
     * Estratégia:
     *   Para cada aresta (i → j) do circuito atual, calcula o aumento de custo
     *   causado por substituir essa aresta por (i → p → j):
     *
     *       aumento = dist(i, p) + dist(p, j) − dist(i, j)
     *
     *   Insere p na posição (após o nó i) que produzir o menor aumento.
     */
    public void insertSmallest(Point p) {
        Node newNode = new Node();
        newNode.p = p;

        // Caso base: circuito vazio
        if (first == null) {
            newNode.next = newNode;
            first = newNode;
            size = 1;
            return;
        }

        // Percorre todas as arestas e encontra a de menor aumento de custo
        Node bestPrev = first;
        double minIncrease = Double.POSITIVE_INFINITY;

        Node current = first;
        do {
            Node next = current.next;
            double increase = current.p.distanceTo(p)
                    + p.distanceTo(next.p)
                    - current.p.distanceTo(next.p);
            if (increase < minIncrease) {
                minIncrease = increase;
                bestPrev = current;
            }
            current = current.next;
        } while (current != first);

        // Insere p entre bestPrev e bestPrev.next
        newNode.next = bestPrev.next;
        bestPrev.next = newNode;
        size++;
    }

    // -----------------------------------------------------------------------
    // Utilitários
    // -----------------------------------------------------------------------

    @Override
    public String toString() {
        if (first == null) return "(tour vazio)";
        StringBuilder sb = new StringBuilder();
        Node current = first;
        do {
            sb.append(current.p).append("\n");
            current = current.next;
        } while (current != first);
        return sb.toString();
    }

    /**
     * Iterador que percorre os pontos do circuito na ordem do tour.
     * Usado pelo visualizador para desenhar as arestas.
     */
    @Override
    public Iterator<Point> iterator() {
        return new TourIterator();
    }

    private class TourIterator implements Iterator<Point> {
        private Node current = first;
        private boolean started = false;

        @Override
        public boolean hasNext() {
            return first != null && (!started || current != first);
        }

        @Override
        public Point next() {
            if (!hasNext()) throw new NoSuchElementException();
            started = true;
            Point p = current.p;
            current = current.next;
            return p;
        }
    }
}
