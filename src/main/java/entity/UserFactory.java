package entity;

/**
 * Factory for creating User objects.
 */
public class UserFactory {

    /**
     * Creates a user.
     *
     * @param name the username
     * @param password the password
     * @return the new user
     */
    public User create(String name, String password) {
        return new User(name, password);
    }
}
