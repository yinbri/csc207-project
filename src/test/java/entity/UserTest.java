package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void keepsNameAndPassword() {
        final User user = new User("paul", "secret");
        assertEquals("paul", user.getName());
        assertEquals("secret", user.getPassword());
    }

    @Test
    void emptyNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("", "secret"));
    }

    @Test
    void emptyPasswordIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new User("paul", ""));
    }

    @Test
    void factoryCreatesUser() {
        final User user = new UserFactory().create("paul", "secret");
        assertEquals("paul", user.getName());
        assertEquals("secret", user.getPassword());
    }
}
