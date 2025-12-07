import java.util.*;

class csp_queen {
    public static boolean isValid(int cols[], int row, int col) {
        for (int r = 0; r < row; r++) {
            int queen_c = cols[r];
            if (queen_c == col) return false;
            if (Math.abs(r - row) == Math.abs(queen_c - col)) return false;
        }
        return true;
    }

    public static boolean place(int cols[], int row) {
        if (row == 8) return true;
        for (int c = 0; c < 8; c++) {
            if (isValid(cols, row, c)) {
                cols[row] = c;
                if (place(cols, row + 1)) {
                    return true;
                }
            }
        }
        return false;
    }
    public static void main(String args[]) {
        int cols[] = new int[8];
        if (place(cols, 0)) {
            System.out.println("Solution:");
            for (int r = 0; r < 8; r++) {
                for (int c = 0; c < 8; c++) {
                    if (cols[r] == c) System.out.print("Q ");
                    else System.out.print(". ");
                }
                System.out.println();
            }
        }
        else {
            System.out.println("No solution.");
        }
    }
}