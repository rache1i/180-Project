public class Event implements EventInterface {
    // There might be an issue with vincent's EventInterface.java and Hamza's EventInterface.java.
        // > Those two should be the same file
    // -- CONSTRUCTOR -- //
    public Event(String eventName, int day, int time, int partySize, boolean isSpecialEvent) {
        // errors with the fields will be resolved once EventInterface issues are fixed
        this.eventName = eventName;
        this.day = day;
        this.time = time;
        this.partySize = partySize;
        this.isSpecialEvent = isSpecialEvent;
    }
    
}
