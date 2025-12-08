import java.util.*;

class non_AI {

    // Board indexing: 1..9
    // Values: 2 = blank, 3 = X, 5 = O
    static int[] BOARD = new int[10];
    static int TURN = 1; // 1 to 9

    static final int BLANK = 2;
    static final int X = 3;  // computer
    static final int O = 5;  // human

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Initialize board with 2 (blank)
        Arrays.fill(BOARD, BLANK);

        System.out.println("Tic-Tac-Toe (Non-AI, Rule-based)");
        System.out.println("Computer: X, You: O");
        printBoard();

        while (true) {

            if (TURN % 2 == 1) {
                // Computer's turn (X) on odd turns
                int move = computerMove();
                GO(move);  // sets X and increments TURN
                System.out.println("Computer plays at position " + move);
            } else {
                // Human's turn (O) on even turns
                int move;
                while (true) {
                    System.out.print("Enter your move (1-9): ");
                    move = sc.nextInt();
                    if (move < 1 || move > 9) {
                        System.out.println("Invalid position. Try 1-9.");
                        continue;
                    }
                    if (BOARD[move] != BLANK) {
                        System.out.println("Square already occupied. Try again.");
                        continue;
                    }
                    break;
                }
                // Human is O, TURN is even, so GO will assign 5
                GO(move);
            }

            printBoard();

            int winner = checkWinner();
            if (winner == X) {
                System.out.println("Computer (X) wins!");
                break;
            } else if (winner == O) {
                System.out.println("You (O) win!");
                break;
            } else if (TURN > 9) {
                System.out.println("It's a draw!");
                break;
            }
        }

        sc.close();
    }

    // ---------- Core Helper Functions ----------

    // GO(n): set BOARD[n] to 3 if TURN is odd (X), 5 if TURN even (O)
    // and increment TURN.
    static void GO(int n) {
        if (TURN % 2 == 1) {
            BOARD[n] = X;
        } else {
            BOARD[n] = O;
        }
        TURN++;
    }

    // MAKE2:
    // If center (5) is blank, return 5.
    // Else, return any blank non-corner square: 2,4,6,8.
    // If none available, return any blank square.
    static int MAKE2() {
        if (BOARD[5] == BLANK) return 5;
        int[] nonCorners = {2, 4, 6, 8};
        for (int pos : nonCorners) {
            if (BOARD[pos] == BLANK) return pos;
        }
        // fallback: any blank
        for (int i = 1; i <= 9; i++) {
            if (BOARD[i] == BLANK) return i;
        }
        return 0;
    }

    // POSSWIN(p):
    // p is X (3) or O (5).
    // Returns 0 if player p cannot win on next move,
    // otherwise returns the square number (1-9) that gives a winning move.
    static int POSSWIN(int p) {
        int targetProduct = p * p * BLANK; // 3*3*2=18, 5*5*2=50

        int[][] lines = {
            {1,2,3},
            {4,5,6},
            {7,8,9},
            {1,4,7},
            {2,5,8},
            {3,6,9},
            {1,5,9},
            {3,5,7}
        };

        for (int[] line : lines) {
            int a = line[0], b = line[1], c = line[2];
            int prod = BOARD[a] * BOARD[b] * BOARD[c];
            if (prod == targetProduct) {
                if (BOARD[a] == BLANK) return a;
                if (BOARD[b] == BLANK) return b;
                if (BOARD[c] == BLANK) return c;
            }
        }
        return 0;
    }

    // Check winner: returns X, O, or 0 if no winner yet.
    static int checkWinner() {
        int[][] lines = {
            {1,2,3},
            {4,5,6},
            {7,8,9},
            {1,4,7},
            {2,5,8},
            {3,6,9},
            {1,5,9},
            {3,5,7}
        };

        for (int[] line : lines) {
            int a = line[0], b = line[1], c = line[2];
            int prod = BOARD[a] * BOARD[b] * BOARD[c];
            if (prod == X * X * X) return X;
            if (prod == O * O * O) return O;
        }
        return 0;
    }

    // Computer's move logic using your PPT strategy for TURN = 1,3,5,7,9
    static int computerMove() {
        int move = 0;

        switch (TURN) {
            case 1:
                // TURN=1: Go(1) (upper-left corner)
                move = 1;
                break;

            case 3:
                // TURN=3: If Board[9] blank, Go(9), else Go(3)
                if (BOARD[9] == BLANK) move = 9;
                else move = 3;
                break;

            case 5:
                // TURN=5:
                // If POSSWIN(X) != 0, then Go(POSSWIN(X)) [win]
                // else if POSSWIN(O) != 0, then Go(POSSWIN(O)) [block]
                // else if BOARD[7] blank, Go(7)
                // else Go(3).
                int winX = POSSWIN(X);
                int winO = POSSWIN(O);
                if (winX != 0) move = winX;
                else if (winO != 0) move = winO;
                else if (BOARD[7] == BLANK) move = 7;
                else if (BOARD[3] == BLANK) move = 3;
                else move = anyBlank();
                break;

            case 7:
                // TURN=7:
                // If POSSWIN(X) != 0, then Go(POSSWIN(X))
                // else if POSSWIN(O) != 0, then Go(POSSWIN(O))
                // else go anywhere blank.
                winX = POSSWIN(X);
                winO = POSSWIN(O);
                if (winX != 0) move = winX;
                else if (winO != 0) move = winO;
                else move = anyBlank();
                break;

            case 9:
                // TURN=9: Same as TURN 7
                winX = POSSWIN(X);
                winO = POSSWIN(O);
                if (winX != 0) move = winX;
                else if (winO != 0) move = winO;
                else move = anyBlank();
                break;

            default:
                // Should not hit here for computer=X, but safe fallback
                move = anyBlank();
        }

        return move;
    }

    static int anyBlank() {
        for (int i = 1; i <= 9; i++) {
            if (BOARD[i] == BLANK) return i;
        }
        return 0;
    }

    static void printBoard() {
        System.out.println();
        for (int i = 1; i <= 9; i++) {
            char ch;
            if (BOARD[i] == X) ch = 'X';
            else if (BOARD[i] == O) ch = 'O';
            else ch = ' ';

            System.out.print(" " + ch + " ");
            if (i % 3 != 0) System.out.print("|");
            if (i % 3 == 0 && i != 9) {
                System.out.println("\n---+---+---");
            }
        }
        System.out.println("\n");
    }
}
