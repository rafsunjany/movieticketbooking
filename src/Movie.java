/** Represents a movie with its own seat map. (Naimul Hasan Nayeem) */
public class Movie {
    private final int id;
    private final String name;
    private final String showTime;
    private final double price;
    private final SeatMap seatMap;

    public Movie(int id, String name, String showTime, double price) {
        this.id = id;
        this.name = name;
        this.showTime = showTime;
        this.price = price;
        this.seatMap = new SeatMap(5, 8);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getShowTime() { return showTime; }
    public double getPrice() { return price; }
    public SeatMap getSeatMap() { return seatMap; }
}
