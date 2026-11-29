package aetheria.model.exception;

public class InventoryFullException extends GameException {
    private static final long serialVersionUID = 1L;

    public InventoryFullException(String itemName) {
        super("Inventory penuh. " + itemName + " tidak dapat disimpan.");
    }
}
