// Администратор магазина (наследник User)
public class Admin extends User {

    public Admin(int id, String login, String password, String fullName) {
        super(id, login, password, fullName);
    }

    @Override
    public String getRole() {
        return "Admin";
    }
}
