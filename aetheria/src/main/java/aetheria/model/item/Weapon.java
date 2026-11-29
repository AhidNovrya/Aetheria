package aetheria.model.item;

import aetheria.model.character.Hero;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.util.Validator;

/** Senjata yang menambah bonus serangan dan menentukan dadu damage hero. */
public final class Weapon extends Item {
    private final int damageDiceCount;
    private final int damageDieSides;
    private final int bonusAttack;

    public Weapon(String name, int diceCount, int dieSides, int bonusAttack) {
        super(name);
        if (diceCount <= 0 || dieSides < 2) {
            throw new IllegalArgumentException("Senjata membutuhkan minimal satu dadu dengan dua sisi atau lebih.");
        }
        this.damageDiceCount = diceCount;
        this.damageDieSides = dieSides;
        this.bonusAttack = Validator.requireNonNegative(bonusAttack, "bonusAttack");
    }

    public int getDamageDiceCount() {
        return damageDiceCount;
    }

    public int getDamageDieSides() {
        return damageDieSides;
    }

    public int getBonusAttack() {
        return bonusAttack;
    }

    @Override
    public String getDescription() {
        return "Weapon | Damage " + damageDiceCount + "d" + damageDieSides + " | Serangan +" + bonusAttack;
    }

    @Override
    public void use(Hero hero) throws ItemNotUsableException {
        hero.getInventory().equipWeapon(this);
    }

    @Override
    public boolean isConsumable() {
        return false;
    }
}
