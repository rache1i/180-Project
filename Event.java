public class Event implements EventInterface {
    // There might be an issue with vincent's EventInterface.java and Hamza's EventInterface.java.
        // > Those two should be the same file
    private String eventName;
    private int day;
    private int time;
    private int partySize;
    private boolean isSpecialEvent;

    // -- CONSTRUCTOR -- //
    public Event(String eventName, int day, int time, int partySize, boolean isSpecialEvent) {
        // errors with the fields will be resolved once EventInterface issues are fixed
        this.eventName = eventName;
        this.day = day;
        this.time = time;
        this.partySize = partySize;
        this.isSpecialEvent = isSpecialEvent;
    }

    //Methods
    public String getEventName() {
        return eventName;
    }

    public int getDay() {
        return day;
    }

    public int getTime() {
        return time;
    }
    
    public int getPartySize() {
        return partySize;
    }

    public boolean getIsSpecialEvent() {
        return isSpecialEvent;
    }

    // Setters (These will need to be worked on)
    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public void setTime(int time) {
        this.time = time;
    }

    public void setPartySize(int partySize) {
        this.partySize = partySize;
    }

    public void setIsSpecialEvent(boolean isSpecialEvent) {
        this.isSpecialEvent = isSpecialEvent;
    }
}
