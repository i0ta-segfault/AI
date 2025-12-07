import java.util.*;

class csp_graph_color {
    public static boolean isValid(int idx, int graph[][], int color, int node_colors[]) {
        for (int v = 0; v < graph.length; v++) {
            if (graph[idx][v] == 1 && node_colors[v] == color) return false;
        }
        return true;
    }
    public static boolean solve(int idx, int graph[][], int color_count, int node_colors[]) {
        if (idx == graph.length) return true;
        for (int color = 0; color < color_count; color++) {
            if (isValid(idx, graph, color, node_colors)) {
                node_colors[idx] = color;
                if (solve(idx + 1, graph, color_count, node_colors)) return true;
                node_colors[idx] = -1;
            }
        }
        return false;
    }
    public static void printSolution(int[] colors, String[] colorNames) {
        System.out.println("Coloring Solution:");
        for (int i = 0; i < colors.length; i++) {
            System.out.println("Vertex V" + i + " -> " + colorNames[colors[i]]);
        }
    }
    public static void main(String argsp[]) {
        int graph[][] = {
            {0, 1, 1, 0, 0}, // V0 connected to V1, V2
            {1, 0, 1, 1, 0}, // V1 connected to V0, V2, V3
            {1, 1, 0, 1, 1}, // V2 connected to V0, V1, V3, V4
            {0, 1, 1, 0, 0}, // V3 connected to V1, V2
            {0, 0, 1, 0, 0}  // V4 connected to V2
        };
        int color_count = 3;
        int node_colors[] = new int[graph.length];
        String colorNames[] = {"Red", "Green", "Blue"};
        Arrays.fill(node_colors, -1);
        if (solve(0, graph, color_count, node_colors)) {
            printSolution(node_colors, colorNames);
        }
        else {
            System.out.println("No valid coloring possible with " + color_count + " colors.");
        }
    }
}