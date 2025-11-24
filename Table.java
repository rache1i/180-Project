public class Table implements TableInterface {
    private Restaurant myRestaurant;
    private int numSeats;
    private int availableSeats;
    private String tableName;
    private boolean[][] tableAvailability;

    // create a new table, assign a 2d matrix for restaurant hours up to 7 days in advance
    public Table(int numSeats, String tableName, Restaurant r) {
        this.numSeats = numSeats;
        this.availableSeats = numSeats;
        this.tableName = tableName;
        this.myRestaurant = r;
        /*this.tableAvailability = new boolean[7][r.getCloseTime() - r.getOpenTime()];*/

        int totalHours = r.getCloseTime() - r.getOpenTime();
        // 7 represents days, totalHours represents operating hours of restaurant
        this.tableAvailability = new boolean[7][totalHours];

        // set all slots to open (true) at first
        // in Java, boolean arrays default to 'false'
        // if we don't do this, the table looks "booked" forever
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < totalHours; j++) {
                tableAvailability[i][j] = true;
            }
        }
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
        /*return tableAvailability[day][time];*/

        // Convert: e.g., Time 14:00 -> Index 5 because 14 - 9 = 5
        int openTime = this.myRestaurant.getOpenTime();

        int adjustedIndex = time - openTime;

        return tableAvailability[day][adjustedIndex];
    }

    public void setTableAvailability(int day, int time, boolean isAvailable) {
        /*tableAvailability[day][time] = isAvailable;*/

        int openTime = this.myRestaurant.getOpenTime();
        int adjustedIndex = time - openTime;

        tableAvailability[day][adjustedIndex] = isAvailable;
    }
}
