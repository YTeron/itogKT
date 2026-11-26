import java.util.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    public static class ShortestPathsJava21 {

        static final int INF = 1_000_000_000;


        static record Edge(int u, int v, int w) {}


        static record SimpleEdge(int to, int w) {}

        static final class DijkstraResult {
            int[] dist;
            int[] prev;
            DijkstraResult(int[] dist, int[] prev) {
                this.dist = dist;
                this.prev = prev;
            }
        }

        static final class BFResult {
            int[] dist;
            boolean hasNegCycleAffectsTarget;
            BFResult(int[] dist, boolean hasNegCycleAffectsTarget) {
                this.dist = dist;
                this.hasNegCycleAffectsTarget = hasNegCycleAffectsTarget;
            }
        }

        public static void main(String[] args) {
            Scanner scanner = new Scanner(System.in);
            List<Edge> baseEdges = new ArrayList<>();
            int n = 6;


            System.out.println("Введите рёбра в формате: u v weight диапозон 0-5");
            for (int i = 0; i < 8; i++) {
                System.out.print("Ребро " + (i + 1) + ": ");
                int u = scanner.nextInt();
                int v = scanner.nextInt();
                int w = scanner.nextInt();
                baseEdges.add(new Edge(u, v, w));
            }

            DijkstraResult dr = dijkstra(n, baseEdges, 0);
            String pathAtoF = pathFromPrev(dr.prev, 0, 5);
            System.out.println("1) Дейкстра. Минимальные задержки от A:");
            for (int i = 0; i < n; i++) {
                System.out.println("A→" + indexToName(i) + " = " + dr.dist[i]);
            }
            System.out.println("Путь A->F: " + pathAtoF);

            BFResult bfOriginal = bellmanFord(n, baseEdges, 0, 5);
            System.out.println("\n2) Беллман–Форд (оригинальные веса): A->F = " +
                    (bfOriginal.dist[5] >= INF ? "|" : bfOriginal.dist[5]));

            List<Edge> edgesWithMinusDE = new ArrayList<>(baseEdges);
            for (int i = 0; i < edgesWithMinusDE.size(); i++) {
                Edge e = edgesWithMinusDE.get(i);
                if (e.u() == 3 && e.v() == 4) {
                    edgesWithMinusDE.set(i, new Edge(3, 4, -2));
                    break;
                }
            }
            BFResult bfMinusDE = bellmanFord(n, edgesWithMinusDE, 0, 5);
            System.out.println("A->F = " + (bfMinusDE.dist[5] >= INF ? "|" : bfMinusDE.dist[5]));

            List<Edge> edgesWithNegCycle = new ArrayList<>(edgesWithMinusDE);
            edgesWithNegCycle.add(new Edge(4, 1, -4));

            BFResult bfWithNegCycle = bellmanFord(n, edgesWithNegCycle, 0, 5);
            if (bfWithNegCycle.hasNegCycleAffectsTarget) {
                System.out.println("После добавления E->B(-4): существует отрицательный цикл, достижимый из A, который может повлиять на путь к F. Минимальная стоимость не существует (стремится к -∞).");
            } else {
                System.out.println("После добавления E->B(-4): A->F = " +
                        (bfWithNegCycle.dist[5] >= INF ? "∞" : bfWithNegCycle.dist[5]));
            }

            int[][] fw = floydWarshall(n, baseEdges);
            System.out.println("\n3) Флойд - Уоршелл: матрица кратчайших расстояний (| = бесконечность):");
            printMatrix(fw);

            boolean rowMatches = Arrays.equals(dr.dist, fw[0]);
            System.out.println("\nПроверка: строка A FW совпадает с результатами Дейкстры? " + (rowMatches ? "да" : "нет"));
        }

        static DijkstraResult dijkstra(int n, List<Edge> edges, int src) {
            List<List<SimpleEdge>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (Edge e : edges) adj.get(e.u()).add(new SimpleEdge(e.v(), e.w()));

            int[] dist = new int[n];
            int[] prev = new int[n];
            Arrays.fill(dist, INF);
            Arrays.fill(prev, -1);
            dist[src] = 0;

            PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(nd -> nd.dist));
            pq.add(new Node(src, 0));

            while (!pq.isEmpty()) {
                Node cur = pq.poll();
                if (cur.dist != dist[cur.v]) continue;
                for (SimpleEdge e : adj.get(cur.v)) {
                    int nd = cur.dist + e.w();
                    if (nd < dist[e.to()]) {
                        dist[e.to()] = nd;
                        prev[e.to()] = cur.v;
                        pq.add(new Node(e.to(), nd));
                    }
                }
            }
            return new DijkstraResult(dist, prev);
        }

        static String pathFromPrev(int[] prev, int src, int dest) {
            if (dest == src) return "A";
            if (prev[dest] == -1) return "unreachable";

            List<Character> nodes = new ArrayList<>();
            for (int cur = dest; cur != -1; cur = prev[cur]) {
                nodes.add(indexToName(cur).charAt(0));
                if (cur == src) break;
            }
            if (nodes.get(nodes.size() - 1) != indexToName(src).charAt(0)) {
                return "unreachable";
            }
            Collections.reverse(nodes);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < nodes.size(); i++) {
                sb.append(nodes.get(i));
                if (i < nodes.size() - 1) sb.append(" -> ");
            }
            return sb.toString();
        }

        static BFResult bellmanFord(int n, List<Edge> edges, int src, int target) {
            int[] dist = new int[n];
            Arrays.fill(dist, INF);
            dist[src] = 0;

            for (int i = 0; i < n - 1; i++) {
                boolean updated = false;
                for (Edge e : edges) {
                    if (dist[e.u()] != INF && dist[e.u()] + e.w() < dist[e.v()]) {
                        dist[e.v()] = dist[e.u()] + e.w();
                        updated = true;
                    }
                }
                if (!updated) break;
            }

            boolean[] affected = new boolean[n];
            for (Edge e : edges) {
                if (dist[e.u()] != INF && dist[e.u()] + e.w() < dist[e.v()]) {
                    affected[e.v()] = true;
                }
            }

            List<List<Integer>> adj = new ArrayList<>();
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
            for (Edge e : edges) adj.get(e.u()).add(e.v());

            boolean[] seen = new boolean[n];
            ArrayDeque<Integer> dq = new ArrayDeque<>();
            for (int i = 0; i < n; i++) {
                if (affected[i]) {
                    dq.add(i);
                    seen[i] = true;
                }
            }

            boolean reachableToTarget = false;
            while (!dq.isEmpty()) {
                int u = dq.poll();
                if (u == target) {
                    reachableToTarget = true;
                    break;
                }
                for (int v : adj.get(u)) {
                    if (!seen[v]) {
                        seen[v] = true;
                        dq.add(v);
                    }
                }
            }

            return new BFResult(dist, reachableToTarget);
        }

        static int[][] floydWarshall(int n, List<Edge> edges) {
            int[][] dist = new int[n][n];
            for (int i = 0; i < n; i++) Arrays.fill(dist[i], INF);
            for (int i = 0; i < n; i++) dist[i][i] = 0;

            for (Edge e : edges) dist[e.u()][e.v()] = Math.min(dist[e.u()][e.v()], e.w());

            for (int k = 0; k < n; k++) {
                for (int i = 0; i < n; i++) {
                    if (dist[i][k] == INF) continue;
                    for (int j = 0; j < n; j++) {
                        if (dist[k][j] == INF) continue;
                        int nd = dist[i][k] + dist[k][j];
                        if (nd < dist[i][j]) dist[i][j] = nd;
                    }
                }
            }
            return dist;
        }

        static void printMatrix(int[][] dist) {
            int n = dist.length;
            System.out.print("   ");
            for (int j = 0; j < n; j++) {
                System.out.print(indexToName(j) + "  ");
            }
            System.out.println();
            for (int i = 0; i < n; i++) {
                System.out.print(indexToName(i) + "  ");
                for (int j = 0; j < n; j++) {
                    if (dist[i][j] >= INF) System.out.print("|  ");
                    else System.out.print(dist[i][j] + "  ");
                }
                System.out.println();
            }
        }

        static String indexToName(int i) {
            return String.valueOf((char) ('A' + i));
        }

        static final class Node {
            int v;
            int dist;
            Node(int v, int dist) { this.v = v; this.dist = dist; }
        }
    }
}