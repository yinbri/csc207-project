package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.User;
import entity.UserFactory;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileUserDataAccessObjectTest {

    @TempDir
    Path tempDir;

    @Test
    void newFileGetsHeaderAndNoUsers() throws IOException {
        final Path file = tempDir.resolve("users.csv");
        final FileUserDataAccessObject dao =
                new FileUserDataAccessObject(file.toString(), new UserFactory());
        assertFalse(dao.existsByName("paul"));
        assertEquals("username,password", Files.readAllLines(file).get(0));
    }

    @Test
    void accountsSurviveReopening() {
        final String file = tempDir.resolve("users.csv").toString();
        final FileUserDataAccessObject first = new FileUserDataAccessObject(file, new UserFactory());
        first.save(new User("paul", "secret"));
        first.save(new User("anna_2", "p w"));

        final FileUserDataAccessObject reopened =
                new FileUserDataAccessObject(file, new UserFactory());
        assertTrue(reopened.existsByName("paul"));
        assertEquals("secret", reopened.get("paul").getPassword());
        assertEquals("p w", reopened.get("anna_2").getPassword());
        assertNull(reopened.get("nobody"));
    }

    @Test
    void nonAsciiPasswordSurvivesReopening() {
        final String file = tempDir.resolve("users.csv").toString();
        new FileUserDataAccessObject(file, new UserFactory()).save(new User("paul", "moté中"));
        final FileUserDataAccessObject reopened =
                new FileUserDataAccessObject(file, new UserFactory());
        assertEquals("moté中", reopened.get("paul").getPassword());
    }

    @Test
    void blankLinesInFileAreIgnored() throws IOException {
        final Path file = tempDir.resolve("users.csv");
        Files.write(file, "username,password\n\npaul,secret\n".getBytes(StandardCharsets.UTF_8));
        final FileUserDataAccessObject dao =
                new FileUserDataAccessObject(file.toString(), new UserFactory());
        assertTrue(dao.existsByName("paul"));
    }

    @Test
    void wrongHeaderIsRejected() throws IOException {
        final Path file = tempDir.resolve("users.csv");
        Files.write(file, "name,pwd\npaul,secret\n".getBytes(StandardCharsets.UTF_8));
        assertThrows(RuntimeException.class,
                () -> new FileUserDataAccessObject(file.toString(), new UserFactory()));
    }

    @Test
    void unreadablePathIsReportedAsRuntimeException() {
        // A folder cannot be read as a file.
        assertThrows(RuntimeException.class,
                () -> new FileUserDataAccessObject(tempDir.toString(), new UserFactory()));
    }

    @Test
    void currentUsernameIsRememberedUntilCleared() {
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(
                tempDir.resolve("users.csv").toString(), new UserFactory());
        assertNull(dao.getCurrentUsername());
        dao.setCurrentUsername("paul");
        assertEquals("paul", dao.getCurrentUsername());
        dao.setCurrentUsername(null);
        assertNull(dao.getCurrentUsername());
    }
}
