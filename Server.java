import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(4242);
            // Wait for a client to connect
            System.out.println("Waiting for the client to connect...");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected!");

            BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            FileWriter unfw = new FileWriter("Username.txt", true);
            FileWriter pwfw = new FileWriter("Password.txt", true);
            PrintWriter userWriter = new PrintWriter(unfw, true);
            PrintWriter passWriter = new PrintWriter(pwfw, true);

            // Read the username sent by the client
            String username = reader.readLine();
            userWriter.write(username);
            userWriter.println();

            // Read the password sent by the client
            String password = reader.readLine();
            passWriter.write(password);
            passWriter.println();
            

            serverSocket.close();
            reader.close();
            userWriter.close();
            passWriter.close();
        } catch (IOException e) {
             System.err.println("Error in Server: " + e.getMessage());
             e.printStackTrace();
        } 
    }
}
