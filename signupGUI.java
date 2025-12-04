

import javax.swing.*;
import java.io.*;
import java.util.Arrays;
// For setting background color
import java.awt.*;

/**
 * I find the layout extremely ugly but now is not the time to be picky :p haha
 *
 * TODOs:
 * Ensure that usernames are unique (I didn't create this condition yet)
 * A rudimentary password check exists though 
 * 
 * @author occasionallysomebody (Ann Kim)
 * @version November 10, 2025
 */

public class signupGUI {
    public static void main(String[] args) {

        // -- COLOR VARIABLES -- //
        /*
         * I am picky about colors
         * Pure black and pure white are no bueno :p
         */
        Color charcoal = new Color(0xFF1b1b1b);
        Color offWhite = new Color(0xFFF2F0EF);

        // 1. Create a JPanel
        JFrame frame = new JFrame("Sign Up");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 600);
        JPanel panel = new JPanel();
        panel.setBackground(charcoal);

        // 2. Use a layout Manager
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        // 3. Create a title, JTextField and a JPasswordField along with JLabels
        JLabel title = new JLabel("Sign Up");
        title.setFont(new Font("Roboto", Font.BOLD, 48));
        title.setForeground(offWhite);

        // Username
        JTextField userField = new JTextField("Create Username", 
            20);

        // Password
        JPasswordField passField = new JPasswordField("Create Password", 
            20);
        JToggleButton showPassButton = new JToggleButton("Show");

        showPassButton.addActionListener(e -> {
            if (showPassButton.isSelected()) {
                passField.setEchoChar((char) 0); // Shows the password
                showPassButton.setText("Hide");
            } else {
                passField.setEchoChar('*'); // Hides the password with a '*'
                showPassButton.setText("Show");
            }
        });

        // Confirm password
        JPasswordField confirmPassField = new JPasswordField("Confirm Password", 
            20);
        JToggleButton showConfirmButton = new JToggleButton("Show");

        showConfirmButton.addActionListener(e -> {
            if (showConfirmButton.isSelected()) {
                confirmPassField.setEchoChar((char) 0);
                showConfirmButton.setText("Hide");
            } else {
                confirmPassField.setEchoChar('*');
                showConfirmButton.setText("Show");
            }
        });


        JButton submitButton = new JButton("Submit");
        /*
         * Pseudocode:
         * If password and confirm password match, allow submission, 
         * ...otherwise display an error message
         
         * store the username and password with a catcherstring and write that 
         * ...to the Username.txt and Password.txt files
         */
        submitButton.addActionListener(e -> {
            // Get Username
            String username = userField.getText();

            // Get passwords
            char[] passChars = passField.getPassword();
            char[] confirmChars = confirmPassField.getPassword();

            // Check if ^ match
            if (Arrays.equals(passChars, confirmChars)) {

                // --- FIX: Corrected try-with-resources syntax ---
                // Both resources must be declared inside the same parentheses, separated by a semicolon.
                try (PrintWriter userWriter = new PrintWriter
                        (new FileWriter("Username.txt", true));
                     PrintWriter passWriter = new PrintWriter
                        (new FileWriter("Password.txt", true))) {

                    // The 'true' in FileWriter means "append to the file"
                    userWriter.println(username);

                    // Convert char[] to String for saving
                    passWriter.println(new String(passChars)); 

                    // Success message
                    JOptionPane.showMessageDialog(frame, "Sign up successful!");

                } catch (IOException ex) {
                    // Error message if file saving fails
                    ex.printStackTrace(); // Good for debugging
                    JOptionPane.showMessageDialog(frame, "Error saving data!", 
                        "File Error", JOptionPane.ERROR_MESSAGE);
                }
                // --- End of FIX ---

            } else {
                // --- This is your "else" for the pseudocode ---
                JOptionPane.showMessageDialog(frame, "Passwords do not match!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }

            // --- Security Best Practice ---
            // Clear the password arrays from memory immediately after use
            Arrays.fill(passChars, '0');
            Arrays.fill(confirmChars, '0');
        });

        // 4. Add ^ components to JPanel
        frame.add(panel);
        
        /*
         * My gosh I already despise this haha
         * tailwind css plzzzzzz
         * radix.ui
         * ah...
         * framer.
         * wix.
         * vercel.
         * anything.
         */
        // --- Set default padding ---
        gbc.insets = new Insets(5, 5, 5, 5);

        // --- Instructions for Title (Row 0) ---
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Make title span 2 columns
        gbc.fill = GridBagConstraints.HORIZONTAL; // Make it fill
        gbc.weightx = 1.0; // Make it claim space
        panel.add(title, gbc);

        // --- Instructions for userField (Row 1) ---
        gbc.gridy = 1; // Move to row 1
        // gridx is still 0, gridwidth is still 2
        // fill and weightx are still set from the title
        panel.add(userField, gbc);

        // --- Instructions for passField (Row 2, Col 0) ---
        gbc.gridy = 2; // Move to row 2
        gbc.gridwidth = 1; // IMPORTANT: Reset to 1 column
        panel.add(passField, gbc);

        // -- Instructions for showPassButton (Row 2, Col 1) ---
        gbc.gridx = 1; // Put in Column 1
        // gridy is still 2 (SAME ROW as passField)
        panel.add(showPassButton, gbc);

        // -- Instructions for confirmPassField (Row 3, Col 0) ---
        gbc.gridx = 0; // Back to Column 0
        gbc.gridy = 3; // Move to row 3
        panel.add(confirmPassField, gbc);

        // -- Instructions for showConfirmButton (Row 3, Col 1) --
        gbc.gridx = 1; // Put in Column 1
        // gridy is still 3 (SAME ROW as confirmPassField)
        panel.add(showConfirmButton, gbc); // You forgot 'gbc' here before

        // --- Instructions for submitButton (Row 4) ---
        gbc.gridx = 0; // Back to Column 0
        gbc.gridy = 4; // Move to row 4
        gbc.gridwidth = 2; // Make button span 2 columns
        panel.add(submitButton, gbc);

        // 5. Display JPanel
        frame.setVisible(true);
    }
}

//End Code CLient GUI