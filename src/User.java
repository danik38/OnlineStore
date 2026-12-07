// Абстрактный родительский класс для всех пользователей системы
public abstract class User {
    private int id;
    private String login;
    private String password;
    private String fullName;

    public User(int id, String login, String password, String fullName) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.fullName = fullName;
    }

    public int getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String inputPassword) {
        return password.equals(inputPassword);
    }

    // Абстрактный метод: каждый наследник сам определяет свою роль
    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + ": " + fullName + " (" + login + ")";
    }
}
