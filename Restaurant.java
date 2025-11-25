import java.util.ArrayList;

public class Restaurant implements RestaurantInterface {
    private int openTime;
    private int closeTime;
    private ArrayList<Table> allTables = new ArrayList<>();

    public Restaurant() {
    };
    
    public Restaurant(int openTime, int closeTime) {
        this.openTime = openTime;
        this.closeTime = closeTime;
        /*this.allTables = new ArrayList<>();*/
    }

    public int getOpenTime() {
        return openTime;
    }

    public int getCloseTime() {
        return closeTime;
    }

    public void addTable(Table t) {
        allTables.add(t);
    }

    // Books a table with the specified number of seats at the given time
    public boolean bookTable(int numSeats, int day, int time) {
        if (time < openTime || time >= closeTime) {
            System.out.println("Restaurant is closed at time: " + time + "open time: " + openTime);
            return false;
        }

        // finds the maximum table size
        int tableMaxSize = 0;
        for (Table t: allTables) {
            if (t.getNumSeats() > tableMaxSize) {
                tableMaxSize = t.getNumSeats();
            }
        }

        // finds the smallest posssible table that fits the party size and is 
        // ...available at the time, returns true if there is an available table 
        // ...and false if not
        for (int i = numSeats; i <= tableMaxSize; i++) {
            for (Table t: allTables) {
                if (t.getNumSeats() == i && t.getTableAvailability(day, time)) {
                    t.setTableAvailability(day, time, false);
                    return true;
                }
                // The 'else { return false; }' was here, and has been removed.
            }
        }
        return false; // added this line -- method requires boolean return type
    }

    // Implements the two-argument interface method by delegating to the 3-argument version.
    public boolean bookTable(int numSeats, int time) {
        // Use a default day (0) for callers that don't specify day.
        return bookTable(numSeats, 0, time);
    }
}