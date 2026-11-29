/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aetheria.model.character;

import aetheria.model.ability.PhysicalSkillUser;
import aetheria.model.enums.Ability;
import aetheria.model.enums.MonsterType;
import aetheria.util.Dice;

import java.util.EnumMap;

/** Goblin: monster kecil dan cepat dengan serangan tusuk. */
public class Goblin extends Monster implements PhysicalSkillUser {

    private static final String SKILL_NAME = "Stab";

    public Goblin(int heroLevel) {
        super("Goblin",
              scores(),
              scale(12, heroLevel),          // HP
              12 + tier(heroLevel),          // AC
              3 + tier(heroLevel),           // attack bonus
              1, 6, 2 + tier(heroLevel),     // dadu damage: 1d6 + bonus
              scale(50, heroLevel),          // EXP
              scale(10, heroLevel),          // gold
              MonsterType.GOBLIN);
    }

    /** Skor kemampuan Goblin (ala D&D 5e): gesit tapi lemah. */
    private static EnumMap<Ability, Integer> scores() {
        EnumMap<Ability, Integer> s = new EnumMap<>(Ability.class);
        s.put(Ability.STR, 8);
        s.put(Ability.DEX, 14);
        s.put(Ability.CON, 10);
        s.put(Ability.INT, 10);
        s.put(Ability.WIS, 8);
        s.put(Ability.CHA, 8);
        return s;
    }

    /** Tingkat kekuatan: naik 1 setiap 4 level hero. */
    private static int tier(int heroLevel) {
        return (Math.max(1, heroLevel) - 1) / 4;
    }

    @Override
    public String useSkill(Character target) {
        return performPhysicalSkill(target);
    }

    @Override
    public String performPhysicalSkill(Character target) {
        int damage = Dice.roll(2, 4) + getModifier(Ability.DEX);
        int actual = target.takeDamage(Math.max(0, damage));
        return getName() + " menggunakan " + SKILL_NAME + " pada "
             + target.getName() + " - damage: " + actual;
    }
}
