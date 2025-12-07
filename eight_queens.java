import java.util.*;

class eight_queens {
    static class State {
        static final int N = 8;
        int cols[];
        int row;
        State() {
            this.cols = new int[N];
            Arrays.fill(this.cols, -1);
            this.row = 0;
        }
        State(int cols[], int row) {
            this.cols = cols;
            this.row = row;
        }
        boolean isGoal() {
            return row == N;
        }
        int heuristic() {
            return N - row;
        }
        boolean isValid(int r, int c) {
            for (int i = 0; i < r; i++) {
                int queen_c = cols[i];
                if (queen_c == c) return false;
                if (Math.abs(i - r) == Math.abs(queen_c - c)) return false;
            }
            return true;
        }
        List<State> getNodes() {
            List<State> next = new ArrayList<>();
            if (row >= N) return next;
            for (int c = 0; c < N; c++) {
                if (isValid(row, c)) {
                    int newCols[] = cols.clone();
                    newCols[row] = c;
                    next.add(new State(newCols, row + 1));
                }
            }
            return next;
        }
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State) obj;
            return this.row == s.row && Arrays.equals(this.cols, s.cols);
        }
        @Override
        public int hashCode() {
            return 31 * row + Arrays.hashCode(cols);
        }
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int r = 0; r < N; r++) {
                for (int c = 0; c < N; c++) {
                    if (cols[r] == c) sb.append("Q ");
                    else sb.append(". ");
                }
                sb.append("\n");
            }
            return sb.toString();
        }
        List<State> bfs(State start){
            Queue<State> que = new LinkedList<>();
            Map<State, State> parent = new HashMap<>();
            que.add(start);
            parent.put(start, null);
            while (que.isEmpty() == false) {
                State curr = que.poll();
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) {
                        que.add(next);
                        parent.put(next, curr);
                    }
                }
            }
            return null;
        }
        List<State> dfs(State start) {
            Stack<State> stack = new Stack<>();
            Map<State, State> parent = new HashMap<>();
            stack.push(start);
            parent.put(start, null);
            while (stack.isEmpty() == false) {
                State curr = stack.pop();
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) {
                        stack.push(next);
                        parent.put(next, curr);
                    }
                }
            }
            return null;
        }
        List<State> dls(State start, int limit) {
            class NodeDepth {
                State state;
                int depth;
                NodeDepth(State s, int d) { state = s; depth = d; }
            }
            Stack<NodeDepth> stack = new Stack<>();
            Map<State, State> parent = new HashMap<>();
            stack.push(new NodeDepth(start, 0));
            parent.put(start, null);
            while (stack.isEmpty() == false) {
                NodeDepth temp = stack.pop();
                State curr = temp.state;
                int dep = temp.depth;
                if (curr.isGoal()) return path(curr, parent);
                if (limit == dep) continue;
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) {
                        parent.put(next, curr);
                        stack.push(new NodeDepth(next, dep + 1));
                    }
                }
            }
            return null;
        }
        List<State> bestfs(State start) {
            PriorityQueue<State> pque = new PriorityQueue<>(Comparator.comparingInt(State::heuristic));
            Map<State, State> parent = new HashMap<>();
            parent.put(start, null);
            pque.add(start);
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
            class Node{
                State state; int f; int g;
                Node(State state, int f, int g) { this.state = state; this.f = f; this.g = g; }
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
                    int newG = gScore.get(curr) + 1;
                    if (!(gScore.containsKey(next)) || newG < gScore.get(next)) {
                        parent.put(next, curr);
                        gScore.put(next, newG);
                        pque.add(new Node(next, next.heuristic() + newG, newG));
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
                System.out.println(s);
            }
        }
    }
    public static void main(String args[]) {
        State state = new State();
        int limit = 8;
        List<State> path = state.bfs(state);
        System.out.println("BFS");
        printPath(path);
        path = state.dfs(state);
        System.out.println("DFS");
        printPath(path);
        path = state.dls(state, limit);
        System.out.println("DLS with limit " + limit);
        printPath(path);
        path = state.bestfs(state);
        System.out.println("Best first search");
        printPath(path);
        path = state.astar(state);
        System.out.println("A* search");
        printPath(path);
    }
}