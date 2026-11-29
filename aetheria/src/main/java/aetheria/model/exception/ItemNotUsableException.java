package aetheria.model.exception;

public class ItemNotUsableException extends GameException {
    private static final long serialVersionUID = 1L;

    public ItemNotUsableException(String message) {
        super(message);
    }
}
