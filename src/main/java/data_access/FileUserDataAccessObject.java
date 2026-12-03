package data_access;

import entity.User;
import entity.UserFactory;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * DAO for user data implemented using a CSV file to persist the data.
 * Passwords are stored as plain text (a known limitation of this project).
 */
public class FileUserDataAccessObject implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface {

    private static final String HEADER = "username,password";

    private final File csvFile;
    private final Map<String, User> accounts = new LinkedHashMap<>();

    private String currentUsername;

    /**
     * Construct this DAO for saving to and reading from a local file.
     *
     * @param csvPath the path of the file to save to
     * @param userFactory factory for creating user objects
     * @throws RuntimeException if there is an IOException when accessing the file
     */
    public FileUserDataAccessObject(String csvPath, UserFactory userFactory) {
        csvFile = new File(csvPath);

        if (csvFile.length() == 0) {
            save();
        } else {
            try (BufferedReader reader = Files.newBufferedReader(
                    csvFile.toPath(), StandardCharsets.UTF_8)) {
                final String header = reader.readLine();
                if (!HEADER.equals(header)) {
                    throw new RuntimeException(String.format(
                            "header should be%n: %s%n but was:%n%s", HEADER, header));
                }

                String row = reader.readLine();
                while (row != null) {
                    if (!row.isEmpty()) {
                        final String[] col = row.split(",");
                        accounts.put(col[0], userFactory.create(col[0], col[1]));
                    }
                    row = reader.readLine();
                }
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void save() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                csvFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(HEADER);
            writer.newLine();
            for (User user : accounts.values()) {
                writer.write(String.format("%s,%s", user.getName(), user.getPassword()));
                writer.newLine();
            }
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void save(User user) {
        accounts.put(user.getName(), user);
        this.save();
    }

    @Override
    public User get(String username) {
        return accounts.get(username);
    }

    @Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public boolean existsByName(String identifier) {
        return accounts.containsKey(identifier);
    }
}
