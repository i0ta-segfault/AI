import java.util.*;

class missionary_cannibal {
    static class State {
        int total_m, total_c, left_m, left_c, right_m, right_c;
        int boat; // 0 for left and 1 for right
        State(int m, int c, int boat, int t_m, int t_c) {
            total_m = t_m;
            total_c = t_c;
            left_m = m; left_c = c;
            this.boat = boat;
        }
        int mr() { return total_m - left_m; }
        int cr() { return total_c - left_c; }
        boolean isGoal() {
            return left_m == 0 && left_c == 0 && boat == 1;
        }
        boolean isValid() {
            if (left_m < 0 || left_c < 0 || left_m > total_m || left_c > total_c) return false;
            right_m = mr(); right_c = cr();
            if (right_m < 0 || right_c < 0 || right_m > total_m || right_c > total_c) return false;
            if (left_m > 0 && left_m < left_c) return false;
            if (right_m > 0 && right_m < right_c) return false;
            return true;
        }
        List<State> getNodes() {
            List<State> next = new ArrayList<>();
            int moves[][] = {
                {1, 0}, // 1 missionary 0 cannibal
                {2, 0},
                {0, 1},
                {0, 2},
                {1, 1}
            };
            for (int move[] : moves) {
                int qty_m = move[0], qty_c = move[1];
                int new_m = left_m, new_c = left_c;
                int newboat = boat ^ 1;
                if (boat == 0) {
                    new_m = left_m - qty_m; new_c = left_c - qty_c;
                }
                else {
                    new_m = left_m + qty_m; new_c = left_c + qty_c;
                }
                State state = new State(new_m, new_c, newboat, total_m, total_c);
                if (state.isValid()) next.add(state);
            }
            return next;
        }
        int heuristic() {
            return left_m + left_c;
        }
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State) obj;
            return this.left_m == s.left_m && this.left_c == s.left_c && this.boat == s.boat;
        }
        @Override
        public int hashCode() {
            return Objects.hash(left_c, left_m, boat);
        }
        @Override
        public String toString() {
            return "Left: M=" + left_m + ", C=" + left_c +
               " | Right: M=" + mr() + ", C=" + cr() +
               " | Boat: " + (boat == 0 ? "Left" : "Right");
        }
        List<State> bfs(State start) {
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
    public static void main(String argsp[]) {
        State state = new State(3, 3, 0, 3, 3);
        int limit = 6;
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