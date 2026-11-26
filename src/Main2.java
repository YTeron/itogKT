import java.util.*;
import java.util.stream.Collectors;

public class Main2 {

    static class Edge {
        int u, v, w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
    }

    // Быстрая структура для объединения/поиска в Kruskal
    static class DSU {
        int[] p, r;
        DSU(int n) {
            p = new int[n];
            r = new int[n];
            for (int i = 0; i < n; i++) p[i] = i;
        }
        int find(int x) {
            if (p[x] != x) p[x] = find(p[x]);
            return p[x];
        }
        boolean union(int a, int b) {
            int pa = find(a), pb = find(b);
            if (pa == pb) return false;
            if (r[pa] < r[pb]) p[pa] = pb;
            else if (r[pb] < r[pa]) p[pb] = pa;
            else { p[pb] = pa; r[pa]++; }
            return true;
        }
    }

    static class PrimResult {
        List<Edge> edges;
        int total;
        PrimResult(List<Edge> edges, int total) { this.edges = edges; this.total = total; }
    }

    // Прима: старт в start
    static PrimResult primMST(int n, List<Edge> edges, int start) {
        // соберём двустороннюю аджайсентность
        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.u).add(new Edge(e.u, e.v, e.w));
            adj.get(e.v).add(new Edge(e.v, e.u, e.w));
        }

        boolean[] inMST = new boolean[n];
        inMST[start] = true;
        int total = 0;
        List<Edge> mst = new ArrayList<>();
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.w));

        for (Edge e : adj.get(start)) if (!inMST[e.v]) pq.add(new Edge(e.u, e.v, e.w));

        while (mst.size() < n - 1 && !pq.isEmpty()) {
            Edge e = pq.poll();
            boolean uIn = inMST[e.u];
            boolean vIn = inMST[e.v];
            if (uIn && vIn) continue;
            int newNode = uIn ? e.v : e.u;
            mst.add(new Edge(e.u, e.v, e.w));
            total += e.w;
            inMST[newNode] = true;

            for (Edge ee : adj.get(newNode)) {
                if (!inMST[ee.v]) pq.add(new Edge(ee.u, ee.v, ee.w));
            }
        }

        return new PrimResult(mst, total);
    }

    // Краскал
    static PrimResult kruskalMST(int n, List<Edge> edges) {
        List<Edge> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparingInt(e -> e.w));

        DSU dsu = new DSU(n);
        List<Edge> mst = new ArrayList<>();
        int total = 0;
        for (Edge e : sorted) {
            if (dsu.find(e.u) != dsu.find(e.v)) {
                dsu.union(e.u, e.v);
                mst.add(new Edge(e.u, e.v, e.w));
                total += e.w;
                if (mst.size() == n - 1) break;
            }
        }
        return new PrimResult(mst, total);
    }

    // Дейкстра для полного графа (один источник) — нужна для проверки кратчайшего пути A->B
    static int[] dijkstraAll(int n, List<Edge> edges, int src) {
        List<List<Edge>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) {
            adj.get(e.u).add(new Edge(e.u, e.v, e.w));
            adj.get(e.v).add(new Edge(e.v, e.u, e.w));
        }

        int INF = 1_000_000_000;
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(x -> x.w));
        pq.add(new Edge(src, src, 0)); // можно обойтись без стартового ребра, но так проще

        while (!pq.isEmpty()) {
            Edge cur = pq.poll();
            int u = cur.u;
            for (Edge e : adj.get(u)) {
                int nd = dist[u] + e.w;
                if (nd < dist[e.v]) {
                    dist[e.v] = nd;
                    pq.add(new Edge(e.v, e.v, nd));
                }
            }
        }
        return dist;
    }

    // Длина и путь по MST между start и target (пусть MST уже построен)
    static int pathLengthInMST(List<Edge> mst, int n, int start, int target) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : mst) {
            adj.get(e.u).add(new int[]{e.v, e.w});
            adj.get(e.v).add(new int[]{e.u, e.w});
        }

        int[] dist = new int[n];
        Arrays.fill(dist, -1);
        Queue<Integer> q = new ArrayDeque<>();
        dist[start] = 0;
        q.add(start);

        while (!q.isEmpty()) {
            int u = q.poll();
            if (u == target) break;
            for (int[] nb : adj.get(u)) {
                int v = nb[0], w = nb[1];
                if (dist[v] == -1) {
                    dist[v] = dist[u] + w;
                    q.add(v);
                }
            }
        }
        return dist[target];
    }

    // Путь между start и target по MST в виде списка узлов
    static List<Integer> pathNodesInMST(List<Edge> mst, int n, int start, int target) {
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (Edge e : mst) {
            adj.get(e.u).add(new int[]{e.v, e.w});
            adj.get(e.v).add(new int[]{e.u, e.w});
        }

        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        boolean[] vis = new boolean[n];
        ArrayDeque<Integer> dq = new ArrayDeque<>();
        dq.add(start);
        vis[start] = true;

        while (!dq.isEmpty()) {
            int u = dq.poll();
            if (u == target) break;
            for (int[] nb : adj.get(u)) {
                int v = nb[0];
                if (!vis[v]) {
                    vis[v] = true;
                    parent[v] = u;
                    dq.add(v);
                }
            }
        }

        List<Integer> path = new ArrayList<>();
        int cur = target;
        if (parent[cur] == -1 && cur != start) {
            return path; // пустой, нет пути (хотя в MST должен быть)
        }
        while (cur != -1) {
            path.add(cur);
            if (cur == start) break;
            cur = parent[cur];
        }
        Collections.reverse(path);
        return path;
    }

    // Формат печатиEdge
    static String edgeToStr(Edge e) {
        return name(e.u) + "-" + name(e.v) + " " + e.w;
    }

    static String name(int v) {
        return String.valueOf((char) ('A' + v));
    }

    // Проверка, что граф MST соединяет всех и содержит ровно 5 ребер
    static boolean isConnected(List<Edge> mst, int n) {
        DSU d = new DSU(n);
        for (Edge e : mst) d.union(e.u, e.v);
        int root = d.find(0);
        for (int i = 1; i < n; i++) if (d.find(i) != root) return false;
        return true;
    }

    public static void main(String[] args) {
        // Узлы: A(0), B(1), C(2), D(3), E(4), F(5)
        int n = 6;
        List<Edge> edges = List.of(
                new Edge(0, 1, 6), // A-B 6
                new Edge(0, 2, 3), // A-C 3
                new Edge(1, 2, 2), // B-C 2
                new Edge(1, 3, 5), // B-D 5
                new Edge(2, 3, 4), // C-D 4
                new Edge(2, 4, 7), // C-E 7
                new Edge(3, 4, 2), // D-E 2
                new Edge(3, 5, 6), // D-F 6
                new Edge(4, 5, 3)  // E-F 3
        );

        // 1) Прима со стартом в A (0)
        PrimResult prim = primMST(n, edges, 0);

        System.out.println("1) Прима (старт A): выбранные участки (в порядке добавления):");
        for (Edge e : prim.edges) {
            System.out.println("  " + edgeToStr(e));
        }
        System.out.println("Итого: " + prim.total);
        System.out.println();

        // 2) Краскалла
        PrimResult kruskal = kruskalMST(n, edges);
        System.out.println("2) Краскалла: выбранные участки (в порядке добавления):");
        for (Edge e : kruskal.edges) {
            System.out.println("  " + edgeToStr(e));
        }
        System.out.println("Итого: " + kruskal.total);
        System.out.println();

        // Проверки
        System.out.println("Проверки:");
        System.out.println(" - соединяет все корпуса: прима=" + isConnected(prim.edges, n) +
                ", краскал=" + isConnected(kruskal.edges, n));
        System.out.println(" - количество участков: прима=" + prim.edges.size() +
                ", краскал=" + kruskal.edges.size());
        System.out.println(" - стоимость совпадает: прима=" + prim.total +
                ", краскал=" + kruskal.total);
        System.out.println();

        // Короткий ответ по задаче: путь A->B в MST и в полном графе
        int[] distFullFromA = dijkstraAll(n, edges, 0);
        int shortestFullAB = distFullFromA[1]; // A(0) -> B(1)

        int distInMST_AB = pathLengthInMST(prim.edges, n, 0, 1);

        List<Integer> pathABInMST = pathNodesInMST(prim.edges, n, 0, 1);

        // Формируем строку пути (например, A-C-B)
        StringBuilder pathStr = new StringBuilder();
        for (int i = 0; i < pathABInMST.size(); i++) {
            pathStr.append(name(pathABInMST.get(i)));
            if (i < pathABInMST.size() - 1) pathStr.append("-");
        }
        String pathABInMSTStr = pathABInMST.isEmpty() ? "(нет пути)" : pathStr.toString();

        System.out.println("Короткий ответ:");
        System.out.println("- Расстояние A->B в полном графе: " + shortestFullAB);
        System.out.println("- Путь A->B в MST Prim: " + pathABInMSTStr + " (длина: " + distInMST_AB + ")");

        if (shortestFullAB == distInMST_AB) {
            System.out.println("- Ответ: да — путь A→B остаётся кратчайшим по сумме весов в MST (длина совпадает).");
        } else {
            System.out.println("- Ответ: нет — путь в MST не совпадает по длине с кратчайшим путём в полном графе.");
        }
    }

    // Доп-методы для вспомогательных задач в main

    // Путь в виде списка узлов (для печати)
}