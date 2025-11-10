public class Table implements TableInterface {
    private int numSeats;
    private int availableSeats;
    private String tableName;
    private boolean[][] tableAvailability;

    // create a new table, assign a 2d matrix for restaurant hours up to 7 days in advance
    public Table(int numSeats, String tableName, Restaurant r) {
        this.numSeats = numSeats;
        this.availableSeats = numSeats;
        this.tableName = tableName;
        this.tableAvailability = new boolean[7][r.getCloseTime() - r.getOpenTime()];
    }

    // getters and setters
    public int getNumSeats() {
        return numSeats;
    }

    public void setNumSeats(int numSeats) {
        this.numSeats = numSeats;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public String getTableName() {
        return tableName;
    }

    public boolean getTableAvailability(int day, int time) {
        return tableAvailability[day][time];
    }

    public void setTableAvailability(int day, int time, boolean isAvailable) {
        tableAvailability[day][time] = isAvailable;
    }
}
