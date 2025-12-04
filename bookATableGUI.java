import javax.swing.*;
import java.awt.*;
import java.text.*;
import java.util.*;

public class bookATableGUI {
    public bookATableGUI() {
        JFrame frame = new JFrame("Book A Table");
        frame.add(dateTimePicker());


        // left off here
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

// -- HELPER METHODS

// (1.) Date and time
    private JPanel dateTimePicker() {
        // Creates a text box that only accepts dates
        JPanel panel = new JPanel();
        panel.setLaytout(BorderLayout);
        
        // Users should only be able to schedule 7 days in advance
        // Date and time needs to update
        JButton west = new JButton("Previous Day");
        JButton east = new JButton("Next Day");
        JLabel date = new JLabel(//this needs to be dynamic?);



    }
        
// (2.) partysize

// (3.) choose a table

// (4.) popup (success or error message)


// -- MAIN METHOD
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new dateTimePicker();
            }
        });

        // fix me
        new bookATableGUI();
    }
}
