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

/** Skeleton: monster tanky dengan serangan tulang yang berat. */
public class Skeleton extends Monster implements PhysicalSkillUser {

    private static final String SKILL_NAME = "Bone Strike";

    public Skeleton(int heroLevel) {
        super("Skeleton",
              scores(),
              scale(16, heroLevel),          // HP (lebih tebal dari Goblin)
              13 + tier(heroLevel),          // AC
              3 + tier(heroLevel),           // attack bonus
              1, 6, 1 + tier(heroLevel),     // dadu damage: 1d6 + bonus
              scale(60, heroLevel),          // EXP
              scale(8, heroLevel),           // gold
              MonsterType.SKELETON);
    }

    /** Skor kemampuan Skeleton (ala D&D 5e): kuat tahan, otak kosong. */
    private static EnumMap<Ability, Integer> scores() {
        EnumMap<Ability, Integer> s = new EnumMap<>(Ability.class);
        s.put(Ability.STR, 10);
        s.put(Ability.DEX, 14);
        s.put(Ability.CON, 15);
        s.put(Ability.INT, 6);
        s.put(Ability.WIS, 8);
        s.put(Ability.CHA, 5);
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
        int damage = Dice.roll(2, 6) + getModifier(Ability.DEX);
        int actual = target.takeDamage(Math.max(0, damage));
        return getName() + " menghantam " + target.getName() + " dengan "
             + SKILL_NAME + " - damage: " + actual;
    }
}
