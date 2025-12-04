import javax.swing.*;
import java.awt.*;
import java.util.List;

public class mainPageGUI {

    // COLORS
    Color charcoal = Color.decode("#222222");
    Color cream = Color.decode("#F5F0E7");
    Color dangerRed = Color.decode("#e74c3c");
    Color emeraldGreen = Color.decode("#2ecc71");


    User u = new User();

    public mainPageGUI() {
        JFrame frame = new JFrame("Main Page");

        // 1. Create the Tab Container
        JTabbedPane tabbedPane = new JTabbedPane();

        // ---------------------------------------------------
        // TAB 1: The Reservation
        // ---------------------------------------------------
        JPanel reservationPanel = new JPanel();
        reservationPanel.setBackground(charcoal);
        reservationPanel.setLayout(new BoxLayout(reservationPanel, BoxLayout.Y_AXIS));
        reservationPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Content for Tab 1
        JLabel restaurantLabel = new JLabel("180 Bistro");
        restaurantLabel.setFont(new Font("Times New Roman", Font.ITALIC, 32));
        restaurantLabel.setForeground(cream);
        restaurantLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel statusLabel = new JLabel("No active reservations found.");
        statusLabel.setForeground(Color.LIGHT_GRAY);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        reservationPanel.add(Box.createRigidArea(new Dimension(0, 40))); // Top spacer
        reservationPanel.add(restaurantLabel);
        reservationPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        reservationPanel.add(statusLabel);

        // Ask Server for data
        // FIXME??
        User u = new User();
        Event e = new Event();
        List<Event> existingReservation = u.getUserEvent();

        if (existingReservation.isEmpty()) {
            // Call helper method to create the "Book Table" button
            reservationPanel.add(Box.createRigidArea(new Dimension(0, 24)));
            reservationPanel.add(createBookTableButton());
        } else {
            // call helper method to create the "current reservation" view
            reservationPanel.add(Box.createRigidArea(new Dimension(0, 24)));
            reservationPanel.add(existingReservationCard(e.getEventName(), 
                                                         e.getDay(), 
                                                         e.getTime(), 
                                                         e.getPartySize()));
        }

        // ---------------------------------------------------
        // TAB 2: The Account (Holds settings buttons)
        // ---------------------------------------------------
        JPanel accountPanel = new JPanel();
        accountPanel.setBackground(charcoal);
        accountPanel.setLayout(new BoxLayout(accountPanel, BoxLayout.Y_AXIS));
        accountPanel.setBorder(BorderFactory.createEmptyBorder(20, 50, 20, 50));

        // Content for Tab 2
        JLabel userLabel = new JLabel("Settings for " + u.getUsername());
        userLabel.setForeground(cream);
        userLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        userLabel.setFont(new Font("Helvetica", Font.BOLD, 18));

        JButton logout = new JButton("Log Out");
        JButton deleteAcc = new JButton("Delete Account");

        // Apply Styles
        styleStandardButton(logout);
        styleDangerButton(deleteAcc);

        // Add to Panel
        accountPanel.add(userLabel);
        accountPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        accountPanel.add(logout);
        accountPanel.add(Box.createVerticalGlue()); // Pushes delete button to bottom
        accountPanel.add(deleteAcc);

        // ---------------------------------------------------
        // FINAL ASSEMBLY
        // ---------------------------------------------------
        
        // Add the panels to the TabbedPane
        tabbedPane.addTab("My Reservations", reservationPanel);
        tabbedPane.addTab("Account Settings", accountPanel);

        // Add TabbedPane to Frame
        frame.add(tabbedPane);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Helper: Red button style
    private void styleDangerButton(JButton btn) {
        btn.setBackground(dangerRed);
        btn.setForeground(cream);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setFont(new Font("Helvetica", Font.BOLD, 12));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
    }

    // Helper: Standard button style (to keep it clean)
    private void styleStandardButton(JButton btn) {
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        // You can add your custom styling here
    }

    // Returns a fully styled, ready-to-use button
    private JButton createBookTableButton() {
        JButton btn = new JButton("Book a Table +");
        
        // Style it to look like a green circle/box
        btn.setBackground(emeraldGreen); // Emerald Green
        btn.setForeground(charcoal);
        btn.setFont(new Font("Helvetica", Font.BOLD, 24));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        
        // Alignment for BoxLayout
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add the action listener here (what happens when clicked)
        btn.addActionListener(e -> {
            System.out.println("Switching to Booking Screen...");
            // Logic to open booking tab/window goes here
        });

        return btn;
    }

    /*
     * Didn't include "isSpecialEvent" param because that's more of a 
     * ...restaurant-owner side metric and might confuse the user
     * 
     * I haven't been able to test how this actually looks yet
     */ 
    private JPanel existingReservationCard(String eventName, int day, int time, int partySize) {
       // 1. The Container (The Card itself)
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(cream); // Contrast against the charcoal background
        card.setMaximumSize(new Dimension(400, 200)); // Limit size so it looks like a card
        
        // Add a border for a "clean" look
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.GRAY, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15) // Padding inside the card
        ));

        // 2. The Content (Labels)
        JLabel title = new JLabel("Confirmed Reservation");
        title.setFont(new Font("Helvetica", Font.BOLD, 16));
        title.setForeground(charcoal);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel timeLabel = new JLabel("Date: " + day + " @ " + time);
        timeLabel.setFont(new Font("Helvetica", Font.PLAIN, 14));
        timeLabel.setForeground(charcoal);
        timeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel partyLabel = new JLabel("Party of " + partySize);
        partyLabel.setFont(new Font("Helvetica", Font.PLAIN, 14));
        partyLabel.setForeground(charcoal);
        partyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // 3. The Interaction (Cancel Button)
        JButton cancelBtn = new JButton("Cancel Reservation");
        styleDangerButton(cancelBtn); // Reuse your existing style method!
        
        // Add Action Listener to Cancel
        cancelBtn.addActionListener(e -> {
            // LOGIC: Call server to delete reservation
            System.out.println("Cancelling reservation: " + u.getUserEvent());
        });

        // 4. Assembly
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 10))); // Spacer
        card.add(timeLabel);
        card.add(partyLabel);
        card.add(Box.createRigidArea(new Dimension(0, 15))); // Spacer before button
        card.add(cancelBtn);

        return card;
    }
   
    // The main method is what actually gets run
    public static void main(String[] args) {
        new mainPageGUI();
    }
}