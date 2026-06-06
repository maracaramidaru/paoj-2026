package biblioteca.exception;

public class BookNotAvailableException extends Exception {
    public BookNotAvailableException(String title) {
        super("Cartea '" + title + "' nu este disponibila pentru imprumut.");
    }
}
