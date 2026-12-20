import java.util.ArrayList;

/** Handles thread-safe booking, 4-ticket user limit, cancellation, and booking history. */
public class BookingManager {
    public static final int MAX_TICKETS_PER_USER = 4;

    private final ArrayList<Booking> bookings = new ArrayList<>();
    private int counter = 1000;
    private String lastError = "";

    /** Reason the last booking failed (used by both console and GUI). */
    public synchronized String getLastError() { return lastError; }

    /** Counts total active tickets booked by a specific user. */
    public synchronized int getUserBookedTicketCount(String customerName) {
        int total = 0;
        for (Booking b : bookings) {
            if (b.getCustomerName().equalsIgnoreCase(customerName)) {
                total += b.getSeats().size();
            }
        }
        return total;
    }

    /**
     * Synchronized booking method: prevents race conditions on seats and enforces
     * the maximum 4 tickets per user rule atomically.
     */
    public synchronized Booking bookTickets(String customer, Movie movie, ArrayList<String> seats) {
        lastError = "";
        if (seats == null || seats.isEmpty()) {
            lastError = "No seats selected.";
            return null;
        }

        // Enforce 4-ticket limit per user across all their active bookings
        int alreadyBooked = getUserBookedTicketCount(customer);
        if (alreadyBooked + seats.size() > MAX_TICKETS_PER_USER) {
            int remaining = Math.max(0, MAX_TICKETS_PER_USER - alreadyBooked);
            lastError = "Ticket limit exceeded! Each user can book a maximum of "
                    + MAX_TICKETS_PER_USER + " tickets. You already have "
                    + alreadyBooked + " ticket(s) (Remaining allowed: " + remaining + ").";
            return null;
        }

        SeatMap map = movie.getSeatMap();
        synchronized (map) {
            java.util.HashSet<String> seen = new java.util.HashSet<>();
            for (String s : seats) {
                if (s != null && !seen.add(s.trim().toUpperCase())) {
                    lastError = "Duplicate seat selected: " + s;
                    return null;
                }
                if (!map.isValid(s)) {
                    lastError = "Invalid seat: " + s;
                    return null;
                }
                if (!map.isAvailable(s)) {
                    lastError = "Seat already booked: " + s;
                    return null;
                }
            }
            for (String s : seats) {
                map.book(s);
            }
        }

        counter++;
        Booking b = new Booking("BK" + counter, customer, movie, new ArrayList<>(seats));
        bookings.add(b);
        return b;
    }

    /** Synchronized cancellation: releases seats back to the movie's seat map. */
    public synchronized boolean cancelBooking(String bookingId) {
        for (int i = 0; i < bookings.size(); i++) {
            Booking b = bookings.get(i);
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                SeatMap map = b.getMovie().getSeatMap();
                synchronized (map) {
                    for (String s : b.getSeats()) {
                        map.release(s);
                    }
                }
                bookings.remove(i);
                return true;
            }
        }
        return false;
    }

    /** Cancels a booking only if it belongs to the given user (case-insensitive). */
    public synchronized boolean cancelBookingForUser(String bookingId, String customerName) {
        for (Booking b : bookings) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)
                    && b.getCustomerName().equalsIgnoreCase(customerName)) {
                return cancelBooking(bookingId);
            }
        }
        return false;
    }

    /** Returns all bookings (used by Admin dashboard). */
    public synchronized ArrayList<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    /** Bookings made under the given customer name (case-insensitive). */
    public synchronized ArrayList<Booking> getBookingsByCustomer(String customerName) {
        ArrayList<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getCustomerName().equalsIgnoreCase(customerName)) result.add(b);
        }
        return result;
    }

    /** Console version of "My Bookings". */
    public synchronized void viewBookings(String customerName) {
        ArrayList<Booking> mine = getBookingsByCustomer(customerName);
        if (mine.isEmpty()) {
            System.out.println("\nNo bookings found for \"" + customerName + "\".");
            return;
        }
        System.out.println("\n===== MY BOOKINGS: " + customerName + " =====");
        for (Booking b : mine) b.display();
        System.out.println("Total bookings: " + mine.size());
    }
}
