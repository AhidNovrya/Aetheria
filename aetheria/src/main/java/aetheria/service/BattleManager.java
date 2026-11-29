// bagian Gyan
package aetheria.service;

import aetheria.model.character.Bard;
import aetheria.model.character.Character;
import aetheria.model.character.Cleric;
import aetheria.model.character.Hero;
import aetheria.model.character.Monster;
import aetheria.model.enums.StatusType;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.model.exception.SkillAlreadyUsedException;
import aetheria.model.item.Potion;
import aetheria.util.Validator;

import java.util.Random;

/**
 * Layanan logika pertarungan turn-based Aetheria (tanpa I/O console).
 * Mengatur aksi pemain, aksi monster, efek status, dan pembersihan efek battle.
 */
public class BattleManager {

    private static final double MONSTER_SKILL_CHANCE = 0.4;

    private final Random random;
    private Hero hero;
    private Monster monster;
    private int turnCount;

    public BattleManager() {
        this(new Random());
    }

    /** Menerima Random agar perilaku aksi monster dapat diuji secara deterministik. */
    public BattleManager(Random random) {
        this.random = Validator.requireNonNull(random, "random");
    }

    // ─── Siklus hidup battle ────────────────────────────────────────────────

    /** Memulai battle baru dan mereset slot skill hero agar bisa dipakai sekali. */
    public void start(Hero hero, Monster monster) {
        this.hero = Validator.requireNonNull(hero, "hero");
        this.monster = Validator.requireNonNull(monster, "monster");
        this.turnCount = 0;
        this.hero.resetSkill();
    }

    /** Membersihkan seluruh efek status dan perubahan bentuk setelah battle selesai. */
    public void finish() {
        if (hero != null) {
            hero.clearBattleEffects();
        }
        if (monster != null) {
            monster.clearBattleEffects();
        }
    }

    public boolean isOver() {
        return hero == null || monster == null || !hero.isAlive() || !monster.isAlive();
    }

    public boolean isHeroWinner() {
        return hero != null && monster != null && hero.isAlive() && !monster.isAlive();
    }

    public Hero getHero() {
        return hero;
    }

    public Monster getMonster() {
        return monster;
    }

    public int getTurnCount() {
        return turnCount;
    }

    // ─── Aksi pemain ────────────────────────────────────────────────────────

    /** Menjalankan serangan biasa hero ke monster menggunakan aturan attack roll. */
    public String playerAttack() {
        requireActiveBattle();
        int damage = hero.attack(monster);
        if (damage > 0) {
            return hero.getName() + " menyerang " + monster.getName()
                    + " dan memberikan " + damage + " damage!";
        }
        return "Serangan " + hero.getName() + " ke " + monster.getName() + " meleset!";
    }

    /**
     * Menjalankan special skill hero (maksimal sekali per battle).
     * Khusus Bard dan Cleric yang skill-nya menyembuhkan target, target diarahkan ke diri sendiri.
     */
    public String playerSkill() throws SkillAlreadyUsedException {
        requireActiveBattle();
        Character target = (hero instanceof Bard || hero instanceof Cleric) ? hero : monster;
        return hero.useSkill(target);
    }

    /** Menggunakan potion dari inventory hero saat giliran battle. */
    public String playerUsePotion(Potion potion) throws ItemNotUsableException {
        requireActiveBattle();
        if (potion == null) {
            throw new ItemNotUsableException("Potion tidak valid.");
        }
        int previousHp = hero.getHp();
        hero.getInventory().useItem(potion, hero);
        int healed = hero.getHp() - previousHp;
        return hero.getName() + " menggunakan " + potion.getName()
                + " dan memulihkan " + healed + " HP.";
    }

    // ─── Aksi monster ───────────────────────────────────────────────────────

    /** Menjalankan giliran monster: memilih antara skill khusus atau serangan biasa. */
    public String monsterTurn() {
        requireActiveBattle();
        if (random.nextDouble() < MONSTER_SKILL_CHANCE) {
            try {
                return monster.useSkill(hero);
            } catch (SkillAlreadyUsedException ignored) {
                // Fallback ke serangan biasa bila subclass monster membatasi skill.
            }
        }
        int damage = monster.attack(hero);
        if (damage > 0) {
            return monster.getName() + " menyerang " + hero.getName()
                    + " dan memberikan " + damage + " damage!";
        }
        return "Serangan " + monster.getName() + " ke " + hero.getName() + " meleset!";
    }

    // ─── Siklus status awal dan akhir giliran ───────────────────────────────

    /**
     * Memeriksa kondisi awal giliran karakter.
     * Mengembalikan false jika terkena ROOT sehingga aksi giliran dilewati.
     */
    public boolean processTurnStart(Character actor) {
        Validator.requireNonNull(actor, "actor");
        if (actor == hero) {
            turnCount++;
        }
        return !actor.hasStatus(StatusType.ROOT);
    }

    /**
     * Memproses efek status di akhir giliran pemilik (BURN, POISON, dan pengurangan durasi).
     * Mengembalikan teks log bila ada efek yang terjadi, atau string kosong bila tidak ada.
     */
    public String processTurnEnd(Character actor) {
        Validator.requireNonNull(actor, "actor");
        boolean hadRoot = actor.hasStatus(StatusType.ROOT);
        int statusDamage = actor.tickStatusEffects();
        if (statusDamage > 0) {
            return actor.getName() + " menerima " + statusDamage + " damage dari efek status!";
        }
        if (hadRoot && !actor.hasStatus(StatusType.ROOT)) {
            return actor.getName() + " terbebas dari efek ROOT.";
        }
        return "";
    }

    private void requireActiveBattle() {
        if (hero == null || monster == null) {
            throw new IllegalStateException("Battle belum dimulai. Panggil start() terlebih dahulu.");
        }
    }
}
