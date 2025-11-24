public interface RestaurantInterface {
    public void addTable(Table t);
    public boolean bookTable(int partySize, int day, int time);
}