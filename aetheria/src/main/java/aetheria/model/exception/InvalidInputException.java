package aetheria.model.exception;

public class InvalidInputException extends GameException {
    private static final long serialVersionUID = 1L;

    private final int min;
    private final int max;

    public InvalidInputException(int min, int max) {
        super("Masukkan angka dari " + min + " sampai " + max + ".");
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }
}
