package use_case.logout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.Test;

class LogoutInteractorTest {

    @Test
    void successTest() {
        final InMemoryUserDataAccessObject userRepository = new InMemoryUserDataAccessObject();
        userRepository.save(new User("paul", "password"));
        userRepository.setCurrentUsername("paul");

        final String[] reportedUsername = new String[1];
        final LogoutOutputBoundary presenter = outputData -> {
            reportedUsername[0] = outputData.getUsername();
            // By the time the presenter is told, nobody is logged in any more.
            assertNull(userRepository.getCurrentUsername());
        };

        new LogoutInteractor(userRepository, presenter).execute();

        assertEquals("paul", reportedUsername[0]);
        assertNull(userRepository.getCurrentUsername());
        // The account itself is kept.
        assertEquals("password", userRepository.get("paul").getPassword());
    }
}
