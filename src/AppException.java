// Собственное исключение для ошибок пользователя и бизнес-логики
public class AppException extends Exception {
    public AppException(String message) {
        super(message);
    }
}
