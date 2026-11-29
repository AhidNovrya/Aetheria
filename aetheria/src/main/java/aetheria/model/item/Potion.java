package aetheria.model.item;

import aetheria.model.character.Hero;
import aetheria.model.exception.ItemNotUsableException;

/** Item habis pakai yang memulihkan HP hero. */
public final class Potion extends Item {
    private final int healAmount;

    public Potion(String name, int healAmount) {
        super(name);
        if (healAmount <= 0) {
            throw new IllegalArgumentException("Jumlah pemulihan HP harus lebih dari nol.");
        }
        this.healAmount = healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public String getDescription() {
        return "Potion | Memulihkan hingga " + healAmount + " HP";
    }

    @Override
    public void use(Hero hero) throws ItemNotUsableException {
        if (!hero.isAlive()) {
            throw new ItemNotUsableException("Potion tidak dapat digunakan oleh hero yang sudah kalah.");
        }
        if (hero.heal(healAmount) == 0) {
            throw new ItemNotUsableException("HP sudah penuh. Potion disimpan.");
        }
    }

    @Override
    public boolean isConsumable() {
        return true;
    }
}
