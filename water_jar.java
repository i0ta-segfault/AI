import java.util.*;

class water_jar {
    static class State {
        int jar1;
        int jar2;
        int goal;
        int max1;
        int max2;

        State(int x, int y, int z, int m1, int m2) {
            jar1 = x; jar2 = y; goal = z; max1 = m1; max2 = m2;
        }
        boolean isGoal() {
            return jar1 == goal;
        }
        int heuristic() { 
            return Math.abs(jar1 - goal); // assuming final output wil be in jar1
        }
        List<State> getNodes() {
            List<State> next = new ArrayList<>();

            if (jar1 < max1) next.add(new State(max1, jar2, goal, max1, max2)); // fill jar1
            if (jar2 < max2) next.add(new State(jar1, max2, goal, max1, max2)); // fill jar2
            if (jar1 > 0) next.add(new State(0, jar2, goal, max1, max2)); // empty jar1
            if (jar2 > 0) next.add(new State(jar1, 0, goal, max1, max2)); // empty jar2
            
            if (jar2 > 0 && jar1 < max1) {
                int pourto1 = Math.min(jar2, max1 - jar1);
                next.add(new State(jar1 + pourto1, jar2 - pourto1, goal, max1, max2)); // transfer to jar1
            }

            if (jar1 > 0 && jar2 < max2) {
                int pourto2 = Math.min(jar1, max2 - jar2);
                next.add(new State(jar1 - pourto2, jar2 + pourto2, goal, max1, max2)); // transfer to jar2
            }
            return next;
        }
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State) obj;
            return jar1 == s.jar1 && jar2 == s.jar2 &&
                   max1 == s.max1 && max2 == s.max2 &&
                   goal == s.goal;
        }
        @Override
        public int hashCode() {
            return Objects.hash(jar1, jar2, goal, max1, max2);
        }
        @Override
        public String toString() {
            return "(" + jar1 + "," + jar2 + ")";
        }
        List<State> bfs(State start) {
            Queue<State> que = new LinkedList<>();
            Map<State, State> parent = new HashMap<>();
            que.add(start);
            parent.put(start, null); // no parent
            while (que.isEmpty() == false) {
                State curr = que.poll();
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) { // not explored
                        parent.put(next, curr);
                        que.add(next);
                    }
                }
            }
            return null;
        }
        List<State> dfs(State start) {
            Map<State, State> parent = new HashMap<>();
            Stack<State> stack = new Stack<>();
            stack.push(start);
            parent.put(start, null);
            while (stack.isEmpty() == false) {
                State curr = stack.pop();
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) { // not explored
                        parent.put(next, curr);
                        stack.push(next);
                    }
                }
            }
            return null;
        }
        List<State> dls(State start, int limit) {
            class NodeDepth {
                State state;
                int depth;
                NodeDepth(State node, int depth) { state = node; this.depth = depth; }
            }
            Stack<NodeDepth> stack = new Stack<>();
            Map<State, State> parent = new HashMap<>();
            parent.put(start, null);
            stack.push(new NodeDepth(start, 0));
            while (stack.isEmpty() == false) {
                NodeDepth node = stack.pop();
                State curr = node.state;
                int dep = node.depth;
                if (curr.isGoal()) return path(curr, parent);
                if (dep == limit) continue;
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) { // not explored
                        parent.put(next, curr);
                        stack.push(new NodeDepth(next, dep + 1));
                    }
                }
            }
            return null;
        }
        List<State> bestfs(State start) {
            PriorityQueue<State> pque = new PriorityQueue<>(Comparator.comparingInt(st -> st.heuristic()));
            Map<State, State> parent = new HashMap<>();
            pque.add(start);
            parent.put(start, null);
            while (pque.isEmpty() == false) {
                State curr = pque.poll();
                if (curr.isGoal()) {
                    return path(curr, parent);
                }
                for (State next : curr.getNodes()) {
                    if (!parent.containsKey(next)) { // not explored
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
                int f; int g; // f = g + h
                Node(State s, int g, int f) { state = s; this.g = g; this.f = f; }
            }
            PriorityQueue<Node> pque = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
            Map<State, Integer> gScore = new HashMap<>();
            Map<State, State> parent = new HashMap<>();
            parent.put(start, null);
            gScore.put(start, 0);
            pque.add(new Node(start, 0, start.heuristic()));
            while (pque.isEmpty() == false) {
                Node node = pque.poll();
                State curr = node.state;
                int curr_f = node.f;
                int curr_g = node.g;

                if (curr_g > gScore.get(curr)) continue;

                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    int newG = gScore.get(curr) + 1;
                    if ((gScore.containsKey(next) == false) || newG < gScore.get(next)) { // either never visited node or shorter path to node found
                        gScore.put(next, newG);
                        parent.put(next, curr);
                        int newF = newG + next.heuristic();
                        pque.add(new Node(next, newG, newF));
                    }
                }
            }
            return null;
        }
        List<State> path(State goal, Map<State, State> parent) {
            State curr = goal;
            LinkedList<State> path = new LinkedList<>();
            while (curr != null) {
                path.addFirst(curr);
                curr = parent.get(curr);
            }
            return path;
        }
    }

    public static void printPath(List<State> path) {
        if (path == null) {
            System.out.println("No solution found.");
        } 
        else {
            System.out.println("Solution path:");
            for (State s : path) {
                System.out.print(s + "=>");
            }
            System.out.println("end");
        }
    }

    public static void main(String args[]) {
        State state = new State(0, 0, 3, 4, 5);
        int limit = 4;
        System.out.println("Start state : " + state);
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
        System.out.println("Best First Search");
        printPath(path);
        path = state.astar(state);
        System.out.println("A* Search");
        printPath(path);
    }
}