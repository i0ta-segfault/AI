import java.util.*;

class shortest_route {
    static class State {
        int idx;
        int goal;
        int graph[][];
        int h[];

        State(int idx, int goal, int graph[][], int h[]) {
            this.idx = idx;
            this.goal = goal;
            this.graph = graph;
            this.h = h;
        }
        boolean isGoal() {
            return idx == goal;
        }
        int heuristic() {
            return h[idx];
        }
        List<State> getNodes() {
            List<State> next = new ArrayList<>();
            for (int v = 0; v < graph.length; v++) {
                if (graph[idx][v] > 0) {
                    next.add(new State(v, goal, graph, h));
                }
            }
            return next;
        }
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State) obj;
            return this.idx == s.idx;
        }
        @Override
        public int hashCode() {
            return Objects.hash(this.idx);
        }
        @Override
        public String toString() {
            return "Node " + this.idx;
        }
        List<State> bestfs(State start) {
            PriorityQueue<State> pque = new PriorityQueue<>(Comparator.comparingInt(State::heuristic));
            Map<State, State> parent = new HashMap<>();
            pque.add(start);
            parent.put(start, null);
            while(pque.isEmpty() == false) {
                State curr = pque.poll();
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) {
                        parent.put(next, curr);
                        pque.add(next);
                    }
                }
            }
            return null;
        }
        List<State> astar(State start) {
            class Node {
                State state;
                int f; int g;
                Node(State state, int f, int g) {
                    this.state = state;
                    this.f = f;
                    this.g = g;
                }
            }
            PriorityQueue<Node> pque = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
            Map<State, State> parent = new HashMap<>();
            Map<State, Integer> gScore = new HashMap<>();
            pque.add(new Node(start, start.heuristic(), 0));
            parent.put(start, null);
            gScore.put(start, 0);
            while(pque.isEmpty() == false) {
                Node n = pque.poll();
                State curr = n.state;
                int curr_g = n.g;
                if (curr_g > gScore.get(curr)) continue;
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    int newG = gScore.get(curr) + graph[curr.idx][next.idx];
                    if (!(gScore.containsKey(next)) || newG < gScore.get(next)) {
                        gScore.put(next, newG);
                        parent.put(next, curr);
                        pque.add(new Node(next, newG + next.heuristic(), newG));
                    }
                }
            }
            return null;
        }
        List<State> path(State goal, Map<State, State> parent) {
            LinkedList<State> ret = new LinkedList<>();
            State curr = goal;
            while (curr != null) {
                ret.addFirst(curr);
                curr = parent.get(curr);
            }
            return ret;
        }
    }
    public static void printPath(List<State> path) {
        if (path == null) {
            System.out.println("No solution found.");
        } 
        else {
            System.out.println("Solution path:");
            for (State s : path) {
                System.out.print(s + "->");
            }
            System.out.println("END");
        }
    }
    public static void main(String args[]) {
        int INF = -1;
        int[][] graph = {
            {INF,  2,  4, INF, INF},
            {2,   INF, 1,  7, INF},
            {4,    1, INF,  3,  5},
            {INF,  7,  3, INF,  2},
            {INF, INF, 5,  2, INF}
        };
        int start = 0, end = 4;
        int h[] = {7, 6, 2, 1, 0};
        State state = new State(start, end, graph, h);
        List<State> path = state.bestfs(state);
        System.out.println("Best first search : ");
        printPath(path);
        path = state.astar(state);
        System.out.println("A* search : ");
        printPath(path);
    }
}