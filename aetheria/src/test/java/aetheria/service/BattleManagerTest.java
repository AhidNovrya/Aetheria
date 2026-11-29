// bagian Gyan
package aetheria.service;

import aetheria.controller.BattleController;
import aetheria.controller.GameController;
import aetheria.controller.InventoryController;
import aetheria.model.character.Bard;
import aetheria.model.character.Cleric;
import aetheria.model.character.Druid;
import aetheria.model.character.Fighter;
import aetheria.model.character.Goblin;
import aetheria.model.character.Hero;
import aetheria.model.character.Monster;
import aetheria.model.character.Slime;
import aetheria.model.character.Wizard;
import aetheria.model.enums.FormType;
import aetheria.model.enums.HeroRace;
import aetheria.model.enums.StatusType;
import aetheria.model.exception.ItemNotUsableException;
import aetheria.model.exception.SkillAlreadyUsedException;
import aetheria.model.item.Potion;
import aetheria.util.Dice;
import aetheria.view.ConsoleView;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Pengujian unit dan integrasi untuk BattleManager, BattleController, dan GameController. */
class BattleManagerTest {

    // ─── Pengujian BattleManager (service) ──────────────────────────────────

    @Test
    void skillHanyaSekaliPerBattleDanDiresetPadaBattleBaru() throws Exception {
        Dice.setSeed(7);
        Hero hero = new Fighter("Gyan", HeroRace.HUMAN);
        Monster monster = new Slime(5);
        BattleManager manager = new BattleManager(fixedRandom(0.9));

        manager.start(hero, monster);
        String firstLog = manager.playerSkill();
        assertFalse(firstLog.isBlank());
        assertTrue(hero.isSkillUsed());
        assertThrows(SkillAlreadyUsedException.class, manager::playerSkill);

        // Battle baru mereset flag skill hero.
        manager.start(hero, new Slime(5));
        assertFalse(hero.isSkillUsed());
        assertFalse(manager.playerSkill().isBlank());
    }

    @Test
    void skillBardDanClericMenyembuhkanHeroBukanMonster() throws Exception {
        Dice.setSeed(11);
        Hero bard = new Bard("Lira", HeroRace.ELF);
        Monster slime = new Slime(1);
        bard.takeDamage(5);
        slime.takeDamage(5);
        int monsterHpBefore = slime.getHp();

        BattleManager manager = new BattleManager(fixedRandom(0.9));
        manager.start(bard, slime);
        manager.playerSkill();

        assertTrue(bard.getHp() > bard.getMaxHp() - 5);
        assertEquals(monsterHpBefore, slime.getHp());

        Hero cleric = new Cleric("Sera", HeroRace.DWARF);
        cleric.takeDamage(5);
        manager.start(cleric, slime);
        manager.playerSkill();

        assertTrue(cleric.getHp() > cleric.getMaxHp() - 5);
        assertEquals(monsterHpBefore, slime.getHp());
    }

    @Test
    void potionMemulihkanHpDanDitolakSaatHpPenuh() throws Exception {
        Hero hero = new Fighter("Gyan", HeroRace.HUMAN);
        Potion potion = new Potion("Potion Kecil", 6);
        hero.getInventory().addItem(potion);

        BattleManager manager = new BattleManager(fixedRandom(0.9));
        manager.start(hero, new Goblin(1));

        // Saat HP penuh, potion ditolak dan tetap ada di inventory.
        assertThrows(ItemNotUsableException.class, () -> manager.playerUsePotion(potion));
        assertEquals(1, hero.getInventory().size());

        hero.takeDamage(5);
        String log = manager.playerUsePotion(potion);
        assertTrue(log.contains("memulihkan 5 HP"));
        assertEquals(hero.getMaxHp(), hero.getHp());
        assertEquals(0, hero.getInventory().size());
    }

    @Test
    void siklusStatusRootBurnPoisonDanPembersihanFinish() throws Exception {
        Dice.setSeed(3);
        Druid druid = new Druid("Raka", HeroRace.ELF);
        Monster monster = new Slime(5);
        BattleManager manager = new BattleManager(fixedRandom(0.9));

        manager.start(druid, monster);
        druid.addStatus(StatusType.ROOT, 1);
        monster.addStatus(StatusType.BURN, 2);

        // ROOT membuat giliran dilewati di awal giliran.
        assertFalse(manager.processTurnStart(druid));
        assertTrue(manager.processTurnStart(monster));

        // Akhir giliran mengurangi durasi ROOT dan memberi damage BURN.
        String heroEnd = manager.processTurnEnd(druid);
        assertTrue(heroEnd.contains("ROOT"));
        assertFalse(druid.hasStatus(StatusType.ROOT));

        int monsterHpBefore = monster.getHp();
        String monsterEnd = manager.processTurnEnd(monster);
        assertTrue(monster.getHp() < monsterHpBefore);
        assertTrue(monsterEnd.contains("efek status"));

        // Transformasi Druid dibersihkan kembali ke NORMAL saat finish().
        manager.playerSkill();
        assertEquals(FormType.BEAST, druid.getForm());

        manager.finish();
        assertEquals(FormType.NORMAL, druid.getForm());
        assertFalse(monster.hasStatus(StatusType.BURN));
    }

    @Test
    void monsterTurnMemilihSkillAtauSeranganBiasaSesuaiRandom() {
        Dice.setSeed(21);
        Hero hero = new Fighter("Gyan", HeroRace.HUMAN);
        Monster goblin = new Goblin(1);

        // Nilai < 0.4 memicu skill monster (Stab).
        BattleManager skillBattle = new BattleManager(fixedRandom(0.1));
        skillBattle.start(hero, goblin);
        String skillLog = skillBattle.monsterTurn();
        assertTrue(skillLog.contains("Stab"));

        // Nilai >= 0.4 memicu serangan biasa monster.
        BattleManager attackBattle = new BattleManager(fixedRandom(0.9));
        attackBattle.start(hero, goblin);
        String attackLog = attackBattle.monsterTurn();
        assertTrue(attackLog.contains("Goblin"));
    }

    // ─── Pengujian BattleController & GameController (integrasi console) ────

    @Test
    void battleControllerMenanganiInputSalahSkillGandaDanKemenangan() {
        Dice.setSeed(5);
        Hero hero = new Wizard("Arka", HeroRace.ELF);
        Monster monster = new Goblin(1);
        // Kurangi HP monster agar pertarungan cepat selesai dengan Fireball.
        monster.takeDamage(Math.max(0, monster.getHp() - 3));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Input: "abc" (invalid), "9" (invalid), "2" (pakai skill -> monster langsung kalah).
        String scriptedInput = "abc\n9\n2\n";
        try (ConsoleView view = new ConsoleView(new Scanner(scriptedInput),
                new PrintStream(out, true, StandardCharsets.UTF_8))) {
            BattleController controller = new BattleController(view, new BattleManager(fixedRandom(0.9)));
            boolean won = controller.runBattle(hero, monster);

            assertTrue(won);
            assertFalse(monster.isAlive());
            assertFalse(monster.hasStatus(StatusType.BURN)); // sudah dibersihkan oleh finish()
        }

        String text = out.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Masukkan angka dari 1 sampai 3"));
        assertTrue(text.contains("Kemenangan!"));
    }

    @Test
    void gameControllerMenjalankanAlurUtamaDariBuatHeroSampaiKeluar() {
        Dice.setSeed(10);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Alur: nama kosong -> nama "Gyan" -> class 5 (Fighter) -> ras 1 (Human)
        // -> menu 1 (Status) -> menu 4 (Quest placeholder) -> menu 3 (Inventory) -> 0 (Kembali)
        // -> menu 2 (Explore/Battle) -> aksi 2 (Skill) & beberapa aksi 1 (Serangan)
        // -> menu 5 (Keluar).
        StringBuilder script = new StringBuilder();
        script.append("   \n");
        script.append("Gyan\n");
        script.append("5\n");
        script.append("1\n");
        script.append("1\n");
        script.append("4\n");
        script.append("3\n0\n");
        script.append("2\n");
        script.append("2\n");
        for (int i = 0; i < 20; i++) {
            script.append("1\n");
        }
        script.append("5\n");

        // Encounter deterministik yang selalu menghasilkan Goblin dan pasti drop (roll 0.0).
        EncounterManager deterministicEncounter = new EncounterManager(fixedRandom(0.0));

        try (ConsoleView view = new ConsoleView(new Scanner(script.toString()),
                new PrintStream(out, true, StandardCharsets.UTF_8))) {
            BattleController battleController = new BattleController(view, new BattleManager(fixedRandom(0.9)));
            InventoryController inventoryController = new InventoryController(view);
            GameController game = new GameController(view, battleController, inventoryController, deterministicEncounter);
            game.start();
        }

        String text = out.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Nama petualang tidak boleh kosong."));
        assertTrue(text.contains("Petualang berhasil dibuat!"));
        assertTrue(text.contains("== Status Hero =="));
        assertTrue(text.contains("Quest Board belum tersedia"));
        assertTrue(text.contains("Inventory kosong."));
        assertTrue(text.contains("Pertarungan Dimulai"));
    }

    private Random fixedRandom(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }

            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
    }
}
