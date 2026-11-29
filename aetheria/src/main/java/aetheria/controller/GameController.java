// bagian Gyan
package aetheria.controller;

import aetheria.model.character.Barbarian;
import aetheria.model.character.Bard;
import aetheria.model.character.Cleric;
import aetheria.model.character.Druid;
import aetheria.model.character.Fighter;
import aetheria.model.character.Hero;
import aetheria.model.character.Monk;
import aetheria.model.character.Monster;
import aetheria.model.character.Paladin;
import aetheria.model.character.Ranger;
import aetheria.model.character.Rogue;
import aetheria.model.character.Sorcerer;
import aetheria.model.character.Warlock;
import aetheria.model.character.Wizard;
import aetheria.model.enums.HeroClass;
import aetheria.model.enums.HeroRace;
import aetheria.model.exception.GameException;
import aetheria.model.exception.InventoryFullException;
import aetheria.model.item.Item;
import aetheria.service.BattleManager;
import aetheria.service.EncounterManager;
import aetheria.util.Validator;
import aetheria.view.ConsoleView;

import java.util.NoSuchElementException;

/**
 * Controller utama yang mengatur alur permainan Aetheria:
 * pembuatan hero, menu utama, explore/battle, hadiah kemenangan, dan navigasi fitur.
 */
public class GameController {

    private final ConsoleView view;
    private final BattleController battleController;
    private final InventoryController inventoryController;
    private final EncounterManager encounterManager;
    // TODO integrasi QuestManager & QuestController (bagian Fergie)

    private Hero hero;
    private boolean running;

    public GameController(ConsoleView view) {
        this(view,
                new BattleController(view, new BattleManager()),
                new InventoryController(view),
                new EncounterManager());
    }

    /** Constructor dengan dependency injection untuk memudahkan pengujian terintegrasi. */
    public GameController(ConsoleView view,
                          BattleController battleController,
                          InventoryController inventoryController,
                          EncounterManager encounterManager) {
        this.view = Validator.requireNonNull(view, "view");
        this.battleController = Validator.requireNonNull(battleController, "battleController");
        this.inventoryController = Validator.requireNonNull(inventoryController, "inventoryController");
        this.encounterManager = Validator.requireNonNull(encounterManager, "encounterManager");
    }

    // ─── Alur utama permainan ───────────────────────────────────────────────

    /** Memulai permainan dari pembuatan hero hingga keluar atau kalah. */
    public void start() {
        view.showMessage("=========================================");
        view.showMessage("   Selamat Datang di Dunia Aetheria!");
        view.showMessage("=========================================");

        try {
            chooseHero();
        } catch (NoSuchElementException endOfInput) {
            return;
        }

        running = true;
        while (running && hero.isAlive()) {
            handleMenu();
        }

        if (!hero.isAlive()) {
            view.showMessage("\n=== GAME OVER ===");
            view.showMessage("Petualangan " + hero.getName() + " berakhir di sini.");
        } else {
            view.showMessage("\nTerima kasih telah bermain Aetheria!");
        }
    }

    // ─── Pembuatan hero (nama, class, dan ras dipilih terpisah) ─────────────

    private void chooseHero() {
        String name = readHeroName();
        HeroClass heroClass = chooseHeroClass();
        HeroRace race = chooseRace();

        hero = createHero(heroClass, name, race);
        view.showMessage("\nPetualang berhasil dibuat!");
        view.showHeroStatus(hero);
    }

    private String readHeroName() {
        while (true) {
            String input = view.readLine("Masukkan nama petualang: ").strip();
            if (!input.isBlank()) {
                return input;
            }
            view.showError("Nama petualang tidak boleh kosong.");
        }
    }

    private HeroClass chooseHeroClass() {
        HeroClass[] classes = HeroClass.values();
        view.showClassMenu();
        while (true) {
            try {
                int choice = view.readInt(1, classes.length);
                return classes[choice - 1];
            } catch (GameException exception) {
                view.showError(exception.getMessage());
            }
        }
    }

    private HeroRace chooseRace() {
        HeroRace[] races = HeroRace.values();
        view.showRaceMenu();
        while (true) {
            try {
                int choice = view.readInt(1, races.length);
                return races[choice - 1];
            } catch (GameException exception) {
                view.showError(exception.getMessage());
            }
        }
    }

    /** Membuat instance subclass Hero sesuai HeroClass dan HeroRace yang dipilih. */
    private Hero createHero(HeroClass type, String name, HeroRace race) {
        return switch (type) {
            case BARBARIAN -> new Barbarian(name, race);
            case BARD      -> new Bard(name, race);
            case CLERIC    -> new Cleric(name, race);
            case DRUID     -> new Druid(name, race);
            case FIGHTER   -> new Fighter(name, race);
            case MONK      -> new Monk(name, race);
            case PALADIN   -> new Paladin(name, race);
            case RANGER    -> new Ranger(name, race);
            case ROGUE     -> new Rogue(name, race);
            case SORCERER  -> new Sorcerer(name, race);
            case WARLOCK   -> new Warlock(name, race);
            case WIZARD    -> new Wizard(name, race);
        };
    }

    // ─── Menu utama, explore, dan hadiah kemenangan ─────────────────────────

    private void handleMenu() {
        view.showMainMenu();
        try {
            int choice = view.readInt(1, 5);
            switch (choice) {
                case 1 -> view.showHeroStatus(hero);
                case 2 -> explore();
                case 3 -> inventoryController.open(hero);
                case 4 -> {
                    // TODO integrasi QuestController (bagian Fergie): questController.open(hero);
                    view.showMessage("Quest Board belum tersedia (menunggu integrasi modul Quest).");
                }
                case 5 -> running = false;
                default -> view.showError("Pilihan tidak dikenali.");
            }
        } catch (GameException exception) {
            view.showError(exception.getMessage());
        } catch (NoSuchElementException endOfInput) {
            running = false;
        }
    }

    /** Memicu encounter monster dan menjalankan pertarungan turn-based. */
    private void explore() {
        // TODO integrasi QuestManager (bagian Fergie): cek quest aktif untuk encounter target quest
        Monster monster = encounterManager.generateRandomMonster(hero.getLevel());
        view.showMessage("\nSaat menjelajah, kamu bertemu " + monster.getName() + "!");

        boolean won = battleController.runBattle(hero, monster);
        if (won) {
            handleVictory(monster);
        } else {
            running = false;
        }
    }

    /** Memproses hadiah kemenangan: EXP, gold, level-up, progres quest, dan drop item. */
    private void handleVictory(Monster monster) {
        int previousLevel = hero.getLevel();
        int expReward = monster.getExpReward();
        int goldReward = monster.getGoldReward();

        int newLevel = hero.gainExp(expReward);
        hero.addGold(goldReward);

        view.showMessage("Hadiah kemenangan: +" + expReward + " EXP, +" + goldReward + " Gold.");
        if (newLevel > previousLevel) {
            view.showMessage("LEVEL UP! " + hero.getName() + " naik ke Level " + newLevel
                    + " (HP: " + hero.getHp() + "/" + hero.getMaxHp() + ").");
        }

        // TODO integrasi QuestManager (bagian Fergie): questManager.recordKill(monster.getType());

        Item drop = encounterManager.rollDrop(monster);
        if (drop != null) {
            try {
                hero.getInventory().addItem(drop);
                view.showMessage("Drop diperoleh: " + drop.getName()
                        + " (" + drop.getDescription() + ") dimasukkan ke inventory.");
            } catch (InventoryFullException exception) {
                view.showError(exception.getMessage()
                        + " Drop '" + drop.getName() + "' ditolak karena inventory penuh.");
            }
        }
    }
}
