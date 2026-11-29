package aetheria.model.item;

import aetheria.model.character.Hero;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.util.Validator;

/** Kontrak item yang disimpan di inventory dan dapat digunakan oleh hero. */
public abstract class Item {
    private final String name;

    protected Item(String name) {
        this.name = Validator.requireNonBlank(name, "name").strip();
    }

    public String getName() {
        return name;
    }

    public abstract String getDescription();

    /** Menerapkan efek item. Panggil melalui Inventory.useItem untuk memeriksa kepemilikan dan konsumsi. */
    public abstract void use(Hero hero) throws ItemNotUsableException;

    public abstract boolean isConsumable();
}
