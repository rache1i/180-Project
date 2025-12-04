import java.net.Socket;
import java.io.*;

public class ServerConnection {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ServerConnection(String ip, int port) {
        try {
            // Establish the tunnel to the server
            this.socket = new Socket(ip, port);
            // Setup streams to send/receive data
            this.out = new ObjectOutputStream(socket.getOutputStream());
            this.in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // The method your GUI calls
    public Object getReservations(String userID) {
        try {
            // 1. Send a command to the server (e.g., "CHECK_RES:User123")
            out.writeObject("CHECK_RES:" + userID);
            
            // 2. Wait for the server to reply
            // The code 'freezes' here until the server responds
            return in.readObject(); 
            
        } catch (Exception e) {
            return null;
        }
    }
}