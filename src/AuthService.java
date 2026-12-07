
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Регистрация и вход пользователей
public class AuthService {

    // Агрегация: сервис хранит пользователей
    private final List<User> users = new ArrayList<>();
    private int nextId = 1;

    public Customer register(String login, String password,
                             String fullName, String phone, String address)
            throws AppException {

        if (login == null || password == null || fullName == null ||
                phone == null || address == null ||
                login.trim().isEmpty() || fullName.trim().isEmpty() ||
                phone.trim().isEmpty() || address.trim().isEmpty()) {
            throw new AppException("Fields must not be empty.");
        }

        if (password.length() < 4) {
            throw new AppException("Password must contain at least 4 characters.");
        }

        if (findByLogin(login) != null) {
            throw new AppException("User with this login already exists.");
        }

        String sql = "INSERT INTO customers " +
                "(login, password, full_name, phone, address) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, login);
                statement.setString(2, password);
                statement.setString(3, fullName);
                statement.setString(4, phone);
                statement.setString(5, address);

                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);

                        Customer customer = new Customer(
                                id, login, password, fullName, phone, address
                        );

                        users.add(customer);
                        return customer;
                    }
                }
            }

        } catch (SQLException e) {
            throw new AppException("Registration database error: " + e.getMessage());
        }

        throw new AppException("Could not register customer.");
    }

    public Admin addAdmin(String login, String password, String fullName) {
        Admin admin = new Admin(nextId++, login, password, fullName);
        users.add(admin);
        return admin;
    }

    public User login(String login, String password) throws AppException {

        User user = findByLogin(login);

        if (user == null) {
            throw new AppException("User not found.");
        }

        if (!user.checkPassword(password)) {
            throw new AppException("Wrong password.");
        }

        return user;
    }

    private User findByLogin(String login) throws AppException {

        // Сначала ищем администратора и уже загруженных пользователей
        for (User user : users) {
            if (user.getLogin().equals(login)) {
                return user;
            }
        }

        // Если пользователя нет в памяти, ищем его в MySQL
        String sql = "SELECT * FROM customers WHERE login = ?";

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (connection == null) {
                throw new AppException("Database connection failed.");
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, login);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        Customer customer = new Customer(
                                result.getInt("id"),
                                result.getString("login"),
                                result.getString("password"),
                                result.getString("full_name"),
                                result.getString("phone"),
                                result.getString("address")
                        );

                        users.add(customer);
                        return customer;
                    }
                }
            }

        } catch (SQLException e) {
            throw new AppException("Login database error: " + e.getMessage());
        }

        return null;
    }
}
