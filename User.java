import java.util.*;
import java.io.*;

// extend a class, implement an interface...
// pre-created text files

public class User implements UserInterface {
    // -- FIELDS -- //
    private String username;
    private String password;
    private ArrayList<Event> userEvent; // users can only "own" have 1 event at a time

    // -- CONSTRUCTORS -- //
    public User(String username, String password, ArrayList<Event> userEvent) {
        this.username = username;
        this.password = password;
        this.userEvent = new ArrayList<>();
    }

    // CRITICAL empty constructor for Server.java logic
    public User() {
        this.username = null;
    }

    // -- METHODS -- //
    /* UserInterface.java:
        public interface UserInterface {
        public String getUsername();
        public String getPassword();
        public ArrayList<Event> getUserEvent();

        public String setUsername();
        public String setPassword();
    
        }
    */

    // --- METHODS REQUIRED BY USERINTERFACE --- //

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public void setUsername(String username) {
        // This interface is unusual. It requires setters to return a String.
        // We will assume it wants the new value returned.
        // A standard setter would return 'void'.
        this.username = username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public void setPassword(String password) {
        // Like setUsername(), this is an unusual setter.
        this.password = password;
    }

    @Override
    public ArrayList<Event> getUserEvent() {
        return this.userEvent;
    }

    // -- CLASS-SPECIFIC METHODS -- //
    /**
     * Helper Method
     * Saves the entire userEvent ArrayList to Reservations.txt
     * ...overwriting its current contents
     */
    private void saveEventsToFile() {
        // `false` means OVERWRITE
        try (FileWriter fw = new FileWriter("Reservations.txt", false);
             PrintWriter pw = new PrintWriter(fw)) {

            // Loop for each Event object called e in the userEvent ArrayList 
            for (Event e : userEvent) {
                String reservationData = username + "," +
                                         e.getEventName() + "," +
                                         e.getDay() + "," +
                                         e.getTime() + "," +
                                         e.getPartySize() + "," +
                                         e.getIsSpecialEvent();
                pw.println(reservationData);
            }

        } catch (IOException ex) {
            System.err.println("Failed to update Reservations.txt: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    public void addEvent(String eventName, int day, int time, int partySize, boolean isSpecialEvent) {
        // Create a call to a constructor outside User.java
            //> No need to extend a class
            //> Extensions are for parent-child relations
        Event e = new Event(eventName, day, time, partySize, isSpecialEvent);
        userEvent.add(e); // add's event e to userEvent arraylist
        
        // Call helper method to save the *entire* updated list to the file
        saveEventsToFile();
        System.out.println("Reservation " + eventName 
                           + " for a party of " + partySize 
                           + " was successfully booked for " + day + time);
    }

    public void removeEvent(String eventName, int day, int time, int partySize, boolean isSpecialEvent) {
        // Remove the event from the in-memory list
        // check fields instead of object references
        boolean removed = userEvent.removeIf(e ->
            e.getEventName().equals(eventName) &&
            e.getDay() == day                  &&
            e.getTime()  == time
        );

        // If removing was successful, call the helper
        if (removed) {
            saveEventsToFile();
            System.out.println("Event " + eventName + " was successfully cancelled.");
        } else {
            System.err.println("Event " + eventName + " does not exist. No changes made.");
        }
    }
}