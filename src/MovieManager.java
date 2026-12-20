import java.util.ArrayList;

/** Manages the list of movies. (Naimul Hasan Nayeem) */
public class MovieManager {
    private final ArrayList<Movie> movies = new ArrayList<>();

    public MovieManager() {
        movies.add(new Movie(1, "Interstellar", "10:00 AM", 350.0));
        movies.add(new Movie(2, "Inception", "01:00 PM", 300.0));
        movies.add(new Movie(3, "The Dark Knight", "04:00 PM", 320.0));
        movies.add(new Movie(4, "Avengers: Endgame", "07:00 PM", 400.0));
    }

    public void displayMovies() {
        System.out.println("\n===== AVAILABLE MOVIES =====");
        System.out.printf("%-4s %-22s %-10s %-12s %s%n", "ID", "Movie", "Time", "Price (BDT)", "Seats Free");
        System.out.println("---------------------------------------------------------------");
        for (Movie m : movies) {
            SeatMap sm = m.getSeatMap();
            String free = sm.countAvailable() == 0 ? "FULL" : sm.countAvailable() + "/" + sm.getTotalSeats();
            System.out.printf("%-4d %-22s %-10s %-12.2f %s%n", m.getId(), m.getName(), m.getShowTime(), m.getPrice(), free);
        }
    }

    public ArrayList<Movie> getMovies() { return movies; }

    public Movie getMovieById(int id) {
        for (Movie m : movies) {
            if (m.getId() == id) return m;
        }
        return null;
    }
}
