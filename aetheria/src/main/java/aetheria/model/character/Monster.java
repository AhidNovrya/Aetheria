/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.model.character;

import aetheria.model.enums.Ability;
import aetheria.model.enums.MonsterType;
import aetheria.util.Dice;
import aetheria.util.Validator;

import java.util.EnumMap;
import java.util.Map;

/**
 * Kelas dasar abstrak semua monster di Aetheria.
 * Mengikuti docs/uml/04_Monster.puml.
 */
public abstract class Monster extends Character {

    private final int expReward;
    private final int goldReward;
    private final MonsterType type;
    private final int armorClass;
    private final int attackBonus;
    private final int damageDiceCount;
    private final int damageDieSides;
    private final int damageBonus;

    protected Monster(String name, Map<Ability, Integer> scores, int hp, int ac,
                      int attackBonus, int dmgCount, int dmgSides, int dmgBonus,
                      int exp, int gold, MonsterType type) {
        super(name, toEnumMap(scores), hp);
        this.armorClass      = Validator.requireNonNegative(ac, "ac");
        this.attackBonus     = attackBonus;
        this.damageDiceCount = Validator.requireNonNegative(dmgCount, "dmgCount");
        this.damageDieSides  = Validator.requireNonNegative(dmgSides, "dmgSides");
        this.damageBonus     = dmgBonus;
        this.expReward       = Validator.requireNonNegative(exp, "exp");
        this.goldReward      = Validator.requireNonNegative(gold, "gold");
        this.type            = Validator.requireNonNull(type, "type");
    }

    private static EnumMap<Ability, Integer> toEnumMap(Map<Ability, Integer> scores) {
        Validator.requireNonNull(scores, "scores");
        EnumMap<Ability, Integer> copy = new EnumMap<>(Ability.class);
        copy.putAll(scores);
        return copy;
    }

    @Override
    public int getProficiencyBonus() {
        return 2; // Monster memakai attackBonus tetap, bukan proficiency.
    }

    @Override
    public int getArmorClass() {
        return armorClass + getFormDefenseBonus();
    }

    @Override
    public int getAttackBonus() {
        return attackBonus + getFormAttackBonus();
    }

    /** Dadu digandakan saat critical, bonus tetap. */
    @Override
    public int rollDamage(boolean critical) {
        int count = critical ? damageDiceCount * 2 : damageDiceCount;
        return Dice.roll(count, damageDieSides) + damageBonus;
    }

    public int getExpReward()   { return expReward; }
    public int getGoldReward()  { return goldReward; }
    public MonsterType getType() { return type; }

    /** Menskalakan nilai dasar menurut level hero (rumus sementara, bisa disetel). */
    protected static int scale(int base, int heroLevel) {
        int level = Math.max(1, heroLevel);
        return base + (base * (level - 1)) / 4;
    }
}
