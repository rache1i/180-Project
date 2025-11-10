import java.util.ArrayList;

public interface UserInterface {
    public String getUsername();
    public String getPassword();
    public ArrayList<Event> getUserEvent();

    public void setUsername(String username);
    public void setPassword(String password);
}

