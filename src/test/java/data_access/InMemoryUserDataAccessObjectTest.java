package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.User;
import org.junit.jupiter.api.Test;

class InMemoryUserDataAccessObjectTest {

    @Test
    void savesAndFindsUsers() {
        final InMemoryUserDataAccessObject dao = new InMemoryUserDataAccessObject();
        assertFalse(dao.existsByName("paul"));
        dao.save(new User("paul", "secret"));
        assertTrue(dao.existsByName("paul"));
        assertEquals("secret", dao.get("paul").getPassword());
        assertNull(dao.get("nobody"));
    }

    @Test
    void remembersCurrentUsername() {
        final InMemoryUserDataAccessObject dao = new InMemoryUserDataAccessObject();
        assertNull(dao.getCurrentUsername());
        dao.setCurrentUsername("paul");
        assertEquals("paul", dao.getCurrentUsername());
    }
}
