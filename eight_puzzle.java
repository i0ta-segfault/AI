import java.util.*;

class eight_puzzle {
    static class State {
        int board[];
        int goal[];
        int zeropos; // 0...8

        State(int start[], int goal[]) {
            this.board = start.clone();
            this.goal = goal.clone();
            for (int i = 0; i < 9; i++) {
                if (this.board[i] == 0) {
                    zeropos = i;
                    break;
                }
            }
        }
        boolean isGoal() {
            return Arrays.equals(board, goal);
        }
        int heuristic() { // all misplaced tiles
            int h = 0;
            for (int i = 0; i < 9; i++) {
                if (board[i] != 0 && board[i] != goal[i]) {
                    h++;
                }
            }
            return h;
        }
        List<State> getNodes() { // basically move blank cell up down left right
            List<State> next = new ArrayList<>();
            int row = zeropos / 3, col = zeropos % 3;
            int dir[][] = {{-1, 0}, {1, 0}, {0, 1}, {0, -1}};
            for (int d[] : dir) {
                int new_row = row + d[0],
                    new_col = col + d[1];
                if (new_row >= 0 && new_row < 3 && new_col >= 0 && new_col < 3) {
                    int newPos = new_row * 3 + new_col;
                    int newBoard[] = board.clone();
                    newBoard[zeropos] = newBoard[newPos];
                    newBoard[newPos] = 0;
                    next.add(new State(newBoard, goal));
                }
            }
            return next;
        }
        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof State)) return false;
            State s = (State) obj;
            return Arrays.equals(this.board, s.board) && Arrays.equals(this.goal, s.goal);
        }
        @Override
        public int hashCode() {
            return Arrays.hashCode(board) * 31 + Arrays.hashCode(goal); // 31 is just a prime and shouldn't matter
        }
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 9; i++) {
                sb.append(board[i]).append(" ");
                if (i % 3 == 2) sb.append("\n");
            }
            return sb.toString();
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
            while (pque.isEmpty() == false) {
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
                Node (State s, int f, int g) {
                    this.state = s;
                    this.f = f;
                    this.g = g;
                }
            }
            PriorityQueue<Node> pque = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
            Map<State, State> parent = new HashMap<>();
            Map<State, Integer> gScore = new HashMap<>();
            parent.put(start, null);
            pque.add(new Node(start, start.heuristic(), 0));
            gScore.put(start, 0);
            while(pque.isEmpty() == false) {
                Node n = pque.poll();
                State curr = n.state;
                int f = n.f; int g = n.g;
                if (g > gScore.get(curr)) continue;
                if (curr.isGoal()) return path(curr, parent);
                for (State next : curr.getNodes()) {
                    int newG = gScore.get(curr) + 1;
                    if ((gScore.containsKey(next) == false) || newG < gScore.get(next)) {
                        gScore.put(next, newG);
                        parent.put(next, curr);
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
        int start[] = {1, 2, 3, 4, 5, 6, 7, 8, 0};
        int goal[] = {1, 2, 3, 4, 5, 6, 7, 0, 8};
        int limit = 4;
        State state = new State(start, goal);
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