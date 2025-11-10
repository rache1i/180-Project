import static org.junit.Assert.*;
import org.junit.Test;

public class TestCase {
    @Test (timeout=1000)
    public void testTable() {
        Table t = new Table(4, "4A");
        assertEquals(4, t.getNumSeats());
        assertEquals("4A", t.getTableName());
        assertTrue(t.isAvailable());
    }
    @Test (timeout=1000)
    public void testAddTable() {
        Restaurant r = new Restaurant(12,5);
        Table t = new Table(4, "4A");
        r.addTable(t);
        assertTrue(r.getAllTables().contains(t));
    }
    @Test(timeout=1000);
    public void testBookTable() {
        Restaurant r = new Restaurant(12,5);
        Table t = new Table(4, "4A");
        r.addTable(t);
        assertTrue(r.bookTable(4,1));
        assertFalse(t.isAvailable);

    }
    @Test(timeout=1000)
    public void testEvent() {
        Event e = new Event("Dinner", 4, 10, 5, false);
        assertEquals("Dinner", e.getEventName());
        assertEquals(4, e.getDay());
        assertEquals(10, e.getTime());
        assertEquals(6, e.getPartySize());
        assertFalse(e.isSpecialEvent());

    }
    @Test(timeout=1000);
    public void testLogin() {
        User u = new User("Hamza", "123");
        assertEquals("Hamza", u.getUsername());
        assertEquals("123", u.getPassword());
    }

    @Test(timeout = 1000)
    public void testInvalidUserLogin() {
        try {
        new User("", "123");
        fail("Empty username are not allowed");
        
        } catch (IllegalArgumentException e) {
        
        }
    }
}