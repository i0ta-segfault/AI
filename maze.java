import java.util.*;

class maze {
    static class State {
        int maze[][];
        int row; int col;
        int goal_row; int goal_col;
        State(int maze[][], int row, int col, int goal_row, int goal_col) {
            this.maze = maze;
            this.row = row; this.col = col; this.goal_row = goal_row; this.goal_col = goal_col;
        }
        int heuristic() {
            return Math.abs(row - goal_row) + Math.abs(col - goal_col);
        }
        boolean isGoal() {
            return row == goal_row && col == goal_col;
        }
        List<State> getNodes() {
            List<State> next = new ArrayList<>();
            int dir[][] = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int d[] : dir) {
                int new_row = row + d[0],
                    new_col = col + d[1];
                if (new_row >= 0 && new_row < maze.length && new_col >= 0 && new_col < maze[0].length && maze[new_row][new_col] == 0) {
                    next.add(new State(maze, new_row, new_col, goal_row, goal_col));
                }
            }
            return next;
        }
        @Override
        public boolean equals(Object obj) {
            if(!(obj instanceof State)) return false;
            State s = (State)obj;
            return this.row == s.row && this.col == s.col;
        }
        @Override
        public int hashCode() {
            return Objects.hash(row, col);
        }
        @Override
        public String toString() {
            return "(" + row + "," + col + ")";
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
                State state;
                int f; int g;
                Node(State s, int g, int f) { state = s; this.g = g; this.f = f; }
            }
            PriorityQueue<Node> pque = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
            Map<State, Integer> gScore = new HashMap<>();
            Map<State, State> parent = new HashMap<>();
            parent.put(start, null);
            gScore.put(start, 0);
            pque.add(new Node(start, 0, start.heuristic()));
            while(pque.isEmpty() == false) {
                Node n = pque.poll();
                State curr = n.state;
                int curr_g = n.g, curr_f = n.f;
                if (curr_g > gScore.get(curr)) continue;
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    int newG = gScore.get(curr) + 1;
                    if (!(gScore.containsKey(next)) || newG < gScore.get(next)) {
                        gScore.put(next, newG);
                        parent.put(next, curr);
                        pque.add(new Node(next, newG, next.heuristic() + newG));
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
                System.out.print(s + "=>");
            }
            System.out.println("end");
        }
    }
    public static void main(String args[]) {
        int maze[][] = {
            {0, 1, 1, 0},
            {0, 0, 1, 1},
            {1, 0, 0, 0}
        };
        int start_r = 1, start_c = 1, end_r = maze.length - 1, end_c = maze[0].length - 1;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[0].length; j++) {
                if (i == start_r && j == start_c) sb.append("S").append(" ");
                else if (i == end_r && j == end_c) sb.append("G").append(" ");
                else sb.append(maze[i][j]).append(" ");
            }
            sb.append("\n");
        }
        System.out.println(sb);
        int limit = 5;
        State state = new State(maze, start_r, start_c, end_r, end_c);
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