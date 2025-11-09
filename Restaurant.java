import java.util.ArrayList;

public class Restaurant {
    private int openTime;
    private int closeTime;
    private ArrayList<Table> allTables;
}

    public Restaurant(int openTime, int closeTime) {
        this.openTime = openTime;
        this.closeTime = closeTime;
        this.allTables = new ArrayList<>();
    }

    public void addTable(Table t) {
        allTables.add(t);
    }

    // Books a table with the specified number of seats at the given time
    public boolean bookTable(int numSeats, int time) {
        if (time < openTime || time >= closeTime) {
            System.out.println("Restaurant is closed at time: " + time);
            return false;
        }

        //finds the maximum table size
        int tableMaxSize = 0;
        for (Table t: allTables) {
            if (t.getNumSeats() > tableMaxSize) {
                tableMaxSize = t.getNumSeats();
            }
        }

        //finds the smallest posssible table that fits the party size and is available at the time, returns true if there is an available table and false if not
        for (int i = numSeats; i <= tableMaxSize; i++) {
            for (Table t: allTables) {
                if (t.getNumSeats() == i && t.getTableAvailability(time)) {
                    t.setTableAvailability(time, false);
                    return true;
                } else {
                    return false;
                }
            }
        }
    }
}
