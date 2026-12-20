/** Handles seat layout, availability, booking and release with thread synchronization. (K. M. Minhazul Hasan) */
public class SeatMap {
    private final boolean[][] booked;
    private final int rows;
    private final int cols;

    public SeatMap(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.booked = new boolean[rows][cols];
    }

    /** Converts a label like "B3" into {row, col}, or null if invalid. */
    private int[] parse(String label) {
        if (label == null) return null;
        label = label.trim().toUpperCase();
        if (label.length() < 2) return null;
        int r = label.charAt(0) - 'A';
        int c;
        try {
            c = Integer.parseInt(label.substring(1)) - 1;
        } catch (NumberFormatException e) {
            return null;
        }
        if (r < 0 || r >= rows || c < 0 || c >= cols) return null;
        return new int[]{r, c};
    }

    public boolean isValid(String label) { return parse(label) != null; }

    public synchronized boolean isAvailable(String label) {
        int[] p = parse(label);
        return p != null && !booked[p[0]][p[1]];
    }

    public synchronized void book(String label) {
        int[] p = parse(label);
        if (p != null) booked[p[0]][p[1]] = true;
    }

    public synchronized void release(String label) {
        int[] p = parse(label);
        if (p != null) booked[p[0]][p[1]] = false;
    }

    public int getRows() { return rows; }

    public int getCols() { return cols; }

    public synchronized boolean isBooked(int r, int c) { return booked[r][c]; }

    public int getTotalSeats() { return rows * cols; }

    public synchronized int countAvailable() {
        int n = 0;
        for (boolean[] row : booked)
            for (boolean b : row) if (!b) n++;
        return n;
    }

    public synchronized void display() {
        System.out.println("\n            [ SCREEN ]");
        System.out.print("    ");
        for (int c = 1; c <= cols; c++) System.out.printf("%-4d", c);
        System.out.println();
        for (int r = 0; r < rows; r++) {
            System.out.print((char) ('A' + r) + " | ");
            for (int c = 0; c < cols; c++) {
                System.out.print(booked[r][c] ? "[X] " : "[ ] ");
            }
            System.out.println();
        }
        System.out.println("\n[ ] Available   [X] Booked   (" + countAvailable() + " seats free)");
    }
}
