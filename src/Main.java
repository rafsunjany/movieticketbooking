import java.util.ArrayList;
import java.util.Scanner;

/** Entry point with menu-driven console interface supporting User/Admin Login & Registration. (Md. Rafsun Jany) */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final MovieManager movieManager = new MovieManager();
    private static final BookingManager bookingManager = new BookingManager();
    private static final UserManager userManager = new UserManager();
    private static User currentUser = null;

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("     MOVIE TICKET BOOKING SYSTEM     ");
        System.out.println("=====================================");

        while (true) {
            if (currentUser == null) {
                if (!authMenu()) break;
            } else if (currentUser.isAdmin()) {
                adminMenu();
            } else {
                userMenu();
            }
        }
        System.out.println("Thank you for using the system. Goodbye!");
    }

    private static boolean authMenu() {
        System.out.println("\n----------- AUTHENTICATION -----------");
        System.out.println("1. User Login");
        System.out.println("2. Admin Login");
        System.out.println("3. User Registration");
        System.out.println("4. Exit");
        int choice = readInt("Enter your choice: ");
        switch (choice) {
            case 1:
                handleLogin("USER");
                return true;
            case 2:
                handleLogin("ADMIN");
                return true;
            case 3:
                handleRegister();
                return true;
            case 4:
                return false;
            default:
                System.out.println("Invalid choice.");
                return true;
        }
    }

    private static void handleLogin(String role) {
        System.out.print("Username: ");
        String u = readLine().trim();
        System.out.print("Password: ");
        String p = readLine().trim();
        User logged = userManager.login(u, p, role);
        if (logged != null) {
            currentUser = logged;
            System.out.println("Welcome, " + logged.getFullName() + " [" + logged.getRole() + "]!");
        } else {
            System.out.println("Login failed: " + userManager.getLastError());
        }
    }

    private static void handleRegister() {
        System.out.print("Full Name: ");
        String name = readLine().trim();
        System.out.print("Choose Username: ");
        String u = readLine().trim();
        System.out.print("Choose Password (min 4 chars): ");
        String p = readLine().trim();
        if (userManager.registerUser(name, u, p)) {
            System.out.println("Registration successful! You can now log in as User.");
        } else {
            System.out.println("Registration failed: " + userManager.getLastError());
        }
    }

    private static void userMenu() {
        int used = bookingManager.getUserBookedTicketCount(currentUser.getUsername());
        System.out.println("\n----------- USER MENU (" + currentUser.getUsername() + " | Quota: " + used + "/" + BookingManager.MAX_TICKETS_PER_USER + ") -----------");
        System.out.println("1. View Movies");
        System.out.println("2. View Seats");
        System.out.println("3. Book Tickets (Max " + BookingManager.MAX_TICKETS_PER_USER + " total)");
        System.out.println("4. Cancel My Booking");
        System.out.println("5. View My Bookings");
        System.out.println("6. Logout");
        int choice = readInt("Enter your choice: ");
        switch (choice) {
            case 1: browseMovies(); break;
            case 2: viewSeats(); break;
            case 3: bookFromMenu(); break;
            case 4: cancelBooking(); break;
            case 5: bookingManager.viewBookings(currentUser.getUsername()); break;
            case 6: currentUser = null; break;
            default: System.out.println("Invalid choice. Please select 1-6.");
        }
    }

    private static void adminMenu() {
        System.out.println("\n----------- ADMIN MENU (" + currentUser.getFullName() + ") -----------");
        System.out.println("1. View All Booked Users & Tickets");
        System.out.println("2. Cancel Any User Booking");
        System.out.println("3. View Movies & Seat Availability");
        System.out.println("4. Logout");
        int choice = readInt("Enter your choice: ");
        switch (choice) {
            case 1:
                ArrayList<Booking> all = bookingManager.getAllBookings();
                if (all.isEmpty()) {
                    System.out.println("\nNo bookings found.");
                } else {
                    System.out.println("\n===== ALL USER BOOKINGS =====");
                    for (Booking b : all) b.display();
                }
                break;
            case 2:
                cancelBooking();
                break;
            case 3:
                movieManager.displayMovies();
                break;
            case 4:
                currentUser = null;
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    /** Reads a line; exits cleanly if input is closed (Ctrl+D / piped input ends). */
    private static String readLine() {
        if (!sc.hasNextLine()) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return sc.nextLine();
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String line = readLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static Movie selectMovie() {
        movieManager.displayMovies();
        int id = readInt("\nEnter movie ID: ");
        Movie m = movieManager.getMovieById(id);
        if (m == null) System.out.println("Movie not found.");
        return m;
    }

    private static void viewSeats() {
        Movie m = selectMovie();
        if (m != null) {
            System.out.println("\nSeats for: " + m.getName() + " (" + m.getShowTime() + ")");
            m.getSeatMap().display();
        }
    }

    private static void browseMovies() {
        movieManager.displayMovies();
        int id = readInt("\nEnter a movie ID to see its seats and book (0 = back to menu): ");
        if (id == 0) return;
        Movie m = movieManager.getMovieById(id);
        if (m == null) {
            System.out.println("Movie not found.");
            return;
        }
        System.out.println("\nSeats for: " + m.getName() + " (" + m.getShowTime() + ")");
        m.getSeatMap().display();
        if (m.getSeatMap().countAvailable() == 0) {
            System.out.println("Sorry, this show is sold out.");
            return;
        }
        bookTickets(m, false);
    }

    private static void bookFromMenu() {
        Movie m = selectMovie();
        if (m != null) bookTickets(m, true);
    }

    private static void bookTickets(Movie m, boolean showMap) {
        if (m.getSeatMap().countAvailable() == 0) {
            System.out.println("Sorry, this show is sold out.");
            return;
        }
        if (showMap) m.getSeatMap().display();

        System.out.print("\nEnter seats to book, separated by commas (e.g. B1,B2), or press Enter to go back: ");
        String input = readLine().trim();
        if (input.isEmpty()) {
            System.out.println("Booking cancelled.");
            return;
        }
        ArrayList<String> seats = new ArrayList<>();
        for (String p : input.split(",")) {
            String s = p.trim().toUpperCase();
            if (s.isEmpty()) continue;
            if (seats.contains(s)) {
                System.out.println("Duplicate seat entered: " + s);
                return;
            }
            seats.add(s);
        }

        Booking b = bookingManager.bookTickets(currentUser.getUsername(), m, seats);
        if (b != null) {
            System.out.println("\nBooking successful!");
            b.display();
        } else {
            System.out.println(bookingManager.getLastError());
        }
    }

    private static void cancelBooking() {
        System.out.print("Enter booking ID to cancel: ");
        String id = readLine().trim();
        boolean ok = currentUser.isAdmin()
                ? bookingManager.cancelBooking(id)
                : bookingManager.cancelBookingForUser(id, currentUser.getUsername());
        if (ok) {
            System.out.println("Booking " + id.toUpperCase() + " cancelled. Seats are available again.");
        } else {
            System.out.println("Booking ID not found" + (currentUser.isAdmin() ? "." : " among your bookings."));
        }
    }
}
