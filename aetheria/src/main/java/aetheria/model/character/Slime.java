/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.model.character;

import aetheria.model.ability.Healer;
import aetheria.model.ability.SpellCaster;
import aetheria.model.enums.Ability;
import aetheria.model.enums.MonsterType;
import aetheria.util.Dice;

import java.util.EnumMap;

/** Slime: monster lembek yang meregenerasi diri saat terluka. */
public class Slime extends Monster implements SpellCaster, Healer {

    private static final String SKILL_NAME = "Arcane Regenerate";

    public Slime(int heroLevel) {
        super("Slime",
              scores(),
              scale(14, heroLevel),          // HP
              10 + tier(heroLevel),          // AC
              2 + tier(heroLevel),           // attack bonus
              1, 6, tier(heroLevel),         // dadu damage: 1d6 + bonus
              scale(40, heroLevel),          // EXP
              scale(5, heroLevel),           // gold
              MonsterType.SLIME);
    }

    /** Skor kemampuan Slime (ala D&D 5e): tahan banting, tidak pintar. */
    private static EnumMap<Ability, Integer> scores() {
        EnumMap<Ability, Integer> s = new EnumMap<>(Ability.class);
        s.put(Ability.STR, 8);
        s.put(Ability.DEX, 6);
        s.put(Ability.CON, 12);
        s.put(Ability.INT, 3);
        s.put(Ability.WIS, 6);
        s.put(Ability.CHA, 2);
        return s;
    }

    /** Tingkat kekuatan: naik 1 setiap 4 level hero. */
    private static int tier(int heroLevel) {
        return (Math.max(1, heroLevel) - 1) / 4;
    }

    /** Heal diri sendiri bila HP di bawah 50%, selain itu serang dengan spell. */
    @Override
    public String useSkill(Character target) {
        if (getHp() * 2 < getMaxHp()) {
            return healTarget(this);
        }
        return castSpell(target);
    }

    @Override
    public String castSpell(Character target) {
        int damage = Dice.roll(1, 8);
        int actual = target.takeDamage(damage);
        return getName() + " menyemburkan lendir asam ke " + target.getName()
             + " - damage: " + actual;
    }

    @Override
    public String healTarget(Character target) {
        int amount = Dice.roll(2, 4) + getModifier(Ability.CON);
        int healed = healBy(target, amount);
        return getName() + " memakai " + SKILL_NAME + " - memulihkan "
             + healed + " HP pada " + target.getName();
    }
}
