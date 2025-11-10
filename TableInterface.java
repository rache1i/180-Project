public interface TableInterface {
    public int getNumSeats();
    public void setNumSeats(int numSeats);


    public int getAvailableSeats();
    public void setAvailableSeats(int availableSeats);


    public boolean getSpecialEvents();
    public void setSpecialEvents(boolean specialEvents);


    public String getTableName();


    public boolean getTableAvailability(int day, int time);
    public void setTableAvailability(int day, int time, boolean isAvailable);
}
