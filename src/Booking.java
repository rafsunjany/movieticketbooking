import java.util.ArrayList;

/** Stores the details of a single booking. (Md. Nadim Hossain) */
public class Booking {
    private final String bookingId;
    private final String customerName;
    private final Movie movie;
    private final ArrayList<String> seats;
    private final double totalPrice;

    public Booking(String bookingId, String customerName, Movie movie, ArrayList<String> seats) {
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.movie = movie;
        this.seats = seats;
        this.totalPrice = seats.size() * movie.getPrice();
    }

    public String getBookingId() { return bookingId; }
    public String getCustomerName() { return customerName; }
    public Movie getMovie() { return movie; }
    public ArrayList<String> getSeats() { return seats; }
    public double getTotalPrice() { return totalPrice; }

    public void display() {
        System.out.println("-------------------------------------");
        System.out.println("Booking ID : " + bookingId);
        System.out.println("Customer   : " + customerName);
        System.out.println("Movie      : " + movie.getName() + " (" + movie.getShowTime() + ")");
        System.out.println("Seats      : " + String.join(", ", seats));
        System.out.printf("Total Price: %.2f BDT%n", totalPrice);
        System.out.println("-------------------------------------");
    }
}
