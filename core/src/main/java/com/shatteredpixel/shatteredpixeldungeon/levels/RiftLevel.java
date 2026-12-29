/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DemonSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.AzureWardArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.BloodKnightArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.GoblinHideArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.TitanBulwarkArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.special.RiftEmber;
import com.shatteredpixel.shatteredpixeldungeon.items.special.WhetstoneOfFury;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AzureWarhammer;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.CrimsonGreatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.GoblinFangBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.VoidReaper;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.GrippingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PoisonDartTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItem;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItemType;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Random Dimensional Rift realms branching off dungeon floors (branch = 2).
 * Features iconic Surviving the Game as a Barbarian dimensions:
 * - Goblin Forest (ป่าก็อบลิน): Overgrown ambush glade, goblin raiders/trappers/shamans & Goblin Warchief.
 * - Blood Citadel (ปราสาทโลหิต): Gothic crimson fortress, blood bats/vampire knights/nobles & Blood Citadel Lord.
 * - Azure Crystal Rift (รอยแยกผลึกคราม): Floating crystal arena with double Essence vault.
 * - Golden Vault Rift (รอยแยกคลังทองคำ): Floating golden arena with 2x Gold & 65% Numbered Item vault.
 */
public class RiftLevel extends Level {

	public static final int BRANCH = 2;

	public static final int WIDTH = 25;
	public static final int HEIGHT = 25;
	public static final int MID = WIDTH / 2;

	public enum Theme {
		GOBLIN_FOREST(
				"Goblin Forest",
				"ป่าก็อบลิน (Goblin Forest)",
				0x55DD44,
				Assets.Environment.TILES_SEWERS,
				Assets.Environment.WATER_SEWERS,
				Assets.Music.SEWERS_TENSE
		),
		BLOOD_CITADEL(
				"Blood Citadel",
				"ปราสาทโลหิต (Blood Citadel)",
				0xFF2244,
				Assets.Environment.TILES_HALLS,
				Assets.Environment.WATER_HALLS,
				Assets.Music.HALLS_TENSE
		),
		AZURE(
				"Azure Crystal Rift",
				"รอยแยกผลึกคราม (Azure Crystal Rift)",
				0x44CCFF,
				Assets.Environment.TILES_CAVES_CRYSTAL,
				Assets.Environment.WATER_CAVES,
				Assets.Music.CAVES_TENSE
		),
		GOLDEN(
				"Golden Vault Rift",
				"รอยแยกคลังทองคำ (Golden Vault Rift)",
				0xFFCC33,
				Assets.Environment.TILES_CITY,
				Assets.Environment.WATER_CITY,
				Assets.Music.CITY_TENSE
		);

		public final String title;
		public final String titleTh;
		public final int particleColor;
		public final String tiles;
		public final String water;
		public final String music;

		Theme(String title, String titleTh, int particleColor, String tiles, String water, String music) {
			this.title = title;
			this.titleTh = titleTh;
			this.particleColor = particleColor;
			this.tiles = tiles;
			this.water = water;
			this.music = music;
		}

		public String displayTitle() {
			return ModLang.t(title, titleTh);
		}
	}

	public enum RiftMode {
		STANDARD,
		VAULT,
		BLOOD_ARENA,
		MERCHANT_SHRINE,
		ABYSSAL_SHORTCUT
	}

	public Theme theme = Theme.GOBLIN_FOREST;
	public RiftMode mode = RiftMode.STANDARD;
	public boolean cleared = false;
	public boolean vaultChoiceMade = false;
	public int arenaWave = 1;
	public int shrineStockMask = 0;

	private static final String THEME = "rift_theme";
	private static final String MODE = "rift_mode";
	private static final String CLEARED = "rift_cleared";
	private static final String VAULT_CHOICE = "rift_vault_choice";
	private static final String ARENA_WAVE = "rift_arena_wave";
	private static final String SHRINE_STOCK = "rift_shrine_stock";

	{
		color1 = 0x552288;
		color2 = 0xCC66FF;
		viewDistance = 8;
	}

	public static boolean isInRift() {
		return Dungeon.branch == BRANCH || Dungeon.level instanceof RiftLevel;
	}

	public int entranceCell() {
		return mode == RiftMode.BLOOD_ARENA ? 17 * WIDTH + MID : 20 * WIDTH + MID;
	}

	public int vaultCell() {
		return 4 * WIDTH + MID;
	}

	public int vaultRedCell() {
		return 10 * WIDTH + (MID - 3);
	}

	public int vaultBlueCell() {
		return 10 * WIDTH + MID;
	}

	public int vaultGreenCell() {
		return 10 * WIDTH + (MID + 3);
	}

	public int shrineCell() {
		return 11 * WIDTH + MID;
	}

	public int shortcutExitCell() {
		return 8 * WIDTH + MID;
	}

	public int guardianCell() {
		return 7 * WIDTH + MID;
	}

	private RiftMode rollRandomMode() {
		if (Dungeon.depth == 2) {
			return RiftMode.STANDARD;
		}
		float roll = Random.Float();
		if (Dungeon.depth < 24 && roll < 0.10f) return RiftMode.ABYSSAL_SHORTCUT; // 10%
		if (roll < 0.35f) return RiftMode.VAULT;                                  // 25%
		if (roll < 0.60f) return RiftMode.BLOOD_ARENA;                            // 25%
		if (roll < 0.75f) return RiftMode.MERCHANT_SHRINE;                        // 15%
		return RiftMode.STANDARD;                                                 // 25%
	}

	private Theme rollRandomTheme() {
		// Floor 2 guaranteed Rift always picks randomly between the two iconic manhwa realms
		if (Dungeon.depth == 2) {
			return Random.Int(2) == 0 ? Theme.GOBLIN_FOREST : Theme.BLOOD_CITADEL;
		}
		// Other dungeon floors roll across all 4 random dimensions (60% iconic realms, 40% crystal/golden)
		float roll = Random.Float();
		if (roll < 0.30f) return Theme.GOBLIN_FOREST;
		if (roll < 0.60f) return Theme.BLOOD_CITADEL;
		if (roll < 0.80f) return Theme.AZURE;
		return Theme.GOLDEN;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(theme.music, true);
	}

	@Override
	public String tilesTex() {
		return theme.tiles;
	}

	@Override
	public String waterTex() {
		return theme.water;
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		// Prevent accidentally jumping off the floating Rift arena into a chasm
		for (int i = 0; i < length(); i++) {
			if (pit[i]) {
				passable[i] = avoid[i] = false;
				solid[i] = true;
			}
		}
	}

	@Override
	public void updateCellFlags(int cell) {
		super.updateCellFlags(cell);
		if (pit[cell]) {
			passable[cell] = avoid[cell] = false;
			solid[cell] = true;
		}
	}

	@Override
	protected boolean build() {
		mode = rollRandomMode();
		theme = rollRandomTheme();

		setSize(WIDTH, HEIGHT);

		if (mode == RiftMode.VAULT) {
			theme = Theme.GOLDEN;
			buildVaultRift();
			color1 = 0x554411;
			color2 = 0xFFCC44;
			viewDistance = 8;
		} else if (mode == RiftMode.BLOOD_ARENA) {
			theme = Theme.BLOOD_CITADEL;
			buildBloodArenaRift();
			color1 = 0x660011;
			color2 = 0xFF3344;
			viewDistance = 8;
		} else if (mode == RiftMode.MERCHANT_SHRINE) {
			theme = Theme.AZURE;
			buildMerchantShrineRift();
			color1 = 0x114455;
			color2 = 0x44EECC;
			viewDistance = 8;
		} else if (mode == RiftMode.ABYSSAL_SHORTCUT) {
			theme = Theme.AZURE;
			buildAbyssalShortcutRift();
			color1 = 0x112266;
			color2 = 0x44CCFF;
			viewDistance = 8;
		} else {
			switch (theme) {
				case GOBLIN_FOREST:
					buildGoblinForest();
					color1 = 0x3b6628;
					color2 = 0x88dd66;
					viewDistance = 8;
					break;
				case BLOOD_CITADEL:
					buildBloodCitadel();
					color1 = 0x551122;
					color2 = 0xff3355;
					viewDistance = 7;
					break;
				default:
					buildFloatingArena();
					color1 = 0x552288;
					color2 = 0xCC66FF;
					viewDistance = 8;
					break;
			}
		}

		// South Return Rift Portal (returns back to parent floor on branch 0)
		int entry = entranceCell();
		map[entry] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(
				this,
				entry,
				LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth,
				0,
				LevelTransition.Type.BRANCH_EXIT
		));

		feeling = Feeling.NONE;
		return true;
	}

	private void buildVaultRift() {
		Arrays.fill(map, Terrain.WALL);
		// Mirror Vault Chamber (x: 6..18, y: 6..21)
		Painter.fill(this, 6, 6, 13, 16, Terrain.EMPTY_SP);
		Painter.fill(this, 7, 7, 11, 14, Terrain.EMPTY);
		// Grand mirror carpet
		Painter.fill(this, MID - 4, 8, 9, 12, Terrain.EMPTY_SP);
		// Decorative pillars
		map[8 * WIDTH + 8] = Terrain.STATUE_SP;
		map[8 * WIDTH + 16] = Terrain.STATUE_SP;
		map[14 * WIDTH + 8] = Terrain.STATUE_SP;
		map[14 * WIDTH + 16] = Terrain.STATUE_SP;
		// 3 Choice Chest Pedestals (Red / Blue / Green)
		map[vaultRedCell()] = Terrain.PEDESTAL;
		map[vaultBlueCell()] = Terrain.PEDESTAL;
		map[vaultGreenCell()] = Terrain.PEDESTAL;
	}

	private void buildBloodArenaRift() {
		Arrays.fill(map, Terrain.WALL);
		// Strict 13x13 Blood Arena (x: 6..18, y: 6..18)
		Painter.fill(this, 6, 6, 13, 13, Terrain.EMPTY);
		Painter.fill(this, 8, 8, 9, 9, Terrain.EMPTY_SP);
		// Corner braziers & minimal cover pillars
		map[7 * WIDTH + 7] = Terrain.EMBERS;
		map[7 * WIDTH + 17] = Terrain.EMBERS;
		map[17 * WIDTH + 7] = Terrain.EMBERS;
		map[17 * WIDTH + 17] = Terrain.EMBERS;
		map[10 * WIDTH + 10] = Terrain.STATUE_SP;
		map[10 * WIDTH + 14] = Terrain.STATUE_SP;
		map[14 * WIDTH + 10] = Terrain.STATUE_SP;
		map[14 * WIDTH + 14] = Terrain.STATUE_SP;
		// Center blood pool
		map[MID * WIDTH + MID] = Terrain.WATER;
		// Safe alcove for return portal after clearing
		map[17 * WIDTH + MID] = Terrain.EMPTY_SP;
	}

	private void buildMerchantShrineRift() {
		Arrays.fill(map, Terrain.WALL);
		Painter.fill(this, 7, 8, 11, 14, Terrain.EMPTY_SP);
		Painter.fill(this, 8, 9, 9, 12, Terrain.EMPTY);
		map[9 * WIDTH + 9] = Terrain.EMBERS;
		map[9 * WIDTH + 15] = Terrain.EMBERS;
		map[15 * WIDTH + 9] = Terrain.EMBERS;
		map[15 * WIDTH + 15] = Terrain.EMBERS;
		map[shrineCell()] = Terrain.PEDESTAL;
	}

	private void buildAbyssalShortcutRift() {
		Arrays.fill(map, Terrain.WALL);
		Painter.fill(this, 7, 6, 11, 16, Terrain.EMPTY_SP);
		Painter.fill(this, 9, 7, 7, 14, Terrain.EMPTY);
		map[8 * WIDTH + 9] = Terrain.STATUE_SP;
		map[8 * WIDTH + 15] = Terrain.STATUE_SP;
		map[shortcutExitCell()] = Terrain.PEDESTAL;
		map[14 * WIDTH + MID] = Terrain.PEDESTAL;
	}

	private void buildGoblinForest() {
		Arrays.fill(map, Terrain.WALL);

		// Main woodland clearing
		Painter.fill(this, 2, 2, WIDTH - 4, HEIGHT - 4, Terrain.GRASS);

		// Organic rocky/tree-line corners so the glade feels natural
		Painter.fill(this, 1, 1, 4, 4, Terrain.WALL);
		Painter.fill(this, WIDTH - 5, 1, 4, 4, Terrain.WALL);
		Painter.fill(this, 1, HEIGHT - 5, 4, 4, Terrain.WALL);
		Painter.fill(this, WIDTH - 5, HEIGHT - 5, 4, 4, Terrain.WALL);

		// Winding shallow forest brook across the southern clearing
		Painter.fill(this, 5, 15, 15, 2, Terrain.WATER);
		// Stepping-stone bridge on the main trail
		Painter.fill(this, MID - 1, 15, 3, 2, Terrain.EMPTY_SP);

		// Dense tall grass ambush thickets
		Painter.fill(this, 4, 9, 4, 5, Terrain.HIGH_GRASS);
		Painter.fill(this, 17, 9, 4, 5, Terrain.HIGH_GRASS);
		Painter.fill(this, 5, 17, 4, 3, Terrain.HIGH_GRASS);
		Painter.fill(this, 16, 17, 4, 3, Terrain.HIGH_GRASS);

		// Central Goblin Campfire Clearing
		Painter.fill(this, MID - 2, MID - 2, 5, 5, Terrain.EMPTY);
		map[(MID - 1) * WIDTH + (MID - 1)] = Terrain.EMBERS;
		map[(MID - 1) * WIDTH + (MID + 1)] = Terrain.EMBERS;
		map[(MID + 1) * WIDTH + (MID - 1)] = Terrain.EMBERS;
		map[(MID + 1) * WIDTH + (MID + 1)] = Terrain.EMBERS;
		map[MID * WIDTH + MID] = Terrain.PEDESTAL;

		// North Goblin Warchief Camp with wooden barricades & flanking paths
		Painter.fill(this, MID - 4, 2, 9, 6, Terrain.EMPTY);
		Painter.fill(this, MID - 5, 2, 1, 5, Terrain.WALL);
		Painter.fill(this, MID + 5, 2, 1, 5, Terrain.WALL);
		Painter.fill(this, MID - 5, 1, 11, 1, Terrain.WALL);
		// Front wooden palisades with open 3-tile central breach
		Painter.fill(this, MID - 4, 8, 3, 1, Terrain.BARRICADE);
		Painter.fill(this, MID + 2, 8, 3, 1, Terrain.BARRICADE);
		Painter.fill(this, MID - 1, 8, 3, 1, Terrain.EMPTY_SP);
		map[3 * WIDTH + (MID - 2)] = Terrain.EMBERS;
		map[3 * WIDTH + (MID + 2)] = Terrain.EMBERS;
		map[vaultCell()] = Terrain.PEDESTAL;

		// West & East Hunter Supply Groves
		Painter.fill(this, 2, MID - 1, 3, 3, Terrain.EMPTY);
		Painter.fill(this, 20, MID - 1, 3, 3, Terrain.EMPTY);
		map[MID * WIDTH + 3] = Terrain.PEDESTAL;
		map[MID * WIDTH + 21] = Terrain.PEDESTAL;

		// South Entry Clearing (always safe and clear)
		Painter.fill(this, MID - 2, 18, 5, 5, Terrain.EMPTY_SP);

		// Scatter organic tall grass & dirt patches (avoiding key landmarks & spawn spots)
		for (int y = 3; y < HEIGHT - 3; y++) {
			for (int x = 3; x < WIDTH - 3; x++) {
				int cell = y * WIDTH + x;
				if (map[cell] == Terrain.GRASS) {
					int roll = Random.Int(10);
					if (roll < 3) {
						map[cell] = Terrain.HIGH_GRASS;
					} else if (roll < 5) {
						map[cell] = Terrain.EMPTY;
					}
				}
			}
		}

		// Ensure guardian & central approach remain clean
		map[guardianCell()] = Terrain.EMPTY;
		map[entranceCell()] = Terrain.EMPTY_SP;
		map[vaultCell()] = Terrain.PEDESTAL;

		// Place a few visible tactical goblin forest traps on the side flanks
		int[] trapCells = new int[]{
				10 * WIDTH + 8,
				10 * WIDTH + 16,
				14 * WIDTH + 8,
				14 * WIDTH + 16
		};
		for (int cell : trapCells) {
			if (map[cell] == Terrain.EMPTY || map[cell] == Terrain.GRASS || map[cell] == Terrain.HIGH_GRASS) {
				if (Random.Int(2) == 0) {
					map[cell] = Terrain.TRAP;
					setTrap((Random.Int(2) == 0 ? new GrippingTrap() : new PoisonDartTrap()).reveal(), cell);
				}
			}
		}
	}

	private void buildBloodCitadel() {
		Arrays.fill(map, Terrain.WALL);

		// Grand Gothic Nave & Central Hall
		Painter.fill(this, 5, 5, 15, 15, Terrain.EMPTY);

		// Fortified corner walls (citadel cruciform layout)
		Painter.fill(this, 1, 1, 4, 4, Terrain.WALL);
		Painter.fill(this, WIDTH - 5, 1, 4, 4, Terrain.WALL);
		Painter.fill(this, 1, HEIGHT - 5, 4, 4, Terrain.WALL);
		Painter.fill(this, WIDTH - 5, HEIGHT - 5, 4, 4, Terrain.WALL);

		// Royal Crimson Carpeted Nave from South Vestibule to North Throne
		Painter.fill(this, MID - 2, 3, 5, 19, Terrain.EMPTY_SP);

		// Flanking Crimson Blood Pools (WATER_HALLS renders blood-red!)
		Painter.fill(this, 6, 10, 3, 5, Terrain.WATER);
		Painter.fill(this, 16, 10, 3, 5, Terrain.WATER);

		// Central Blood Altar dais
		Painter.fill(this, MID - 1, MID - 1, 3, 3, Terrain.EMPTY_SP);
		map[MID * WIDTH + MID] = Terrain.PEDESTAL;

		// Gothic Pillars & Braziers lining the cathedral nave
		map[8 * WIDTH + 9] = Terrain.STATUE_SP;
		map[8 * WIDTH + 15] = Terrain.STATUE_SP;
		map[16 * WIDTH + 9] = Terrain.STATUE_SP;
		map[16 * WIDTH + 15] = Terrain.STATUE_SP;

		map[6 * WIDTH + 9] = Terrain.EMBERS;
		map[6 * WIDTH + 15] = Terrain.EMBERS;
		map[18 * WIDTH + 9] = Terrain.EMBERS;
		map[18 * WIDTH + 15] = Terrain.EMBERS;

		// North Blood Throne Sanctum
		Painter.fill(this, MID - 4, 2, 9, 4, Terrain.EMPTY_SP);
		Painter.fill(this, MID - 5, 2, 1, 4, Terrain.WALL);
		Painter.fill(this, MID + 5, 2, 1, 4, Terrain.WALL);
		Painter.fill(this, MID - 5, 1, 11, 1, Terrain.WALL);
		map[3 * WIDTH + (MID - 3)] = Terrain.STATUE_SP;
		map[3 * WIDTH + (MID + 3)] = Terrain.STATUE_SP;
		map[4 * WIDTH + (MID - 2)] = Terrain.EMBERS;
		map[4 * WIDTH + (MID + 2)] = Terrain.EMBERS;
		map[vaultCell()] = Terrain.PEDESTAL;

		// West & East Crypt Libraries (behind gothic doors)
		Painter.fill(this, 2, 10, 3, 5, Terrain.EMPTY_SP);
		Painter.fill(this, 20, 10, 3, 5, Terrain.EMPTY_SP);
		Painter.fill(this, 2, 9, 3, 1, Terrain.BOOKSHELF);
		Painter.fill(this, 2, 15, 3, 1, Terrain.BOOKSHELF);
		Painter.fill(this, 20, 9, 3, 1, Terrain.BOOKSHELF);
		Painter.fill(this, 20, 15, 3, 1, Terrain.BOOKSHELF);
		map[MID * WIDTH + 5] = Terrain.DOOR;
		map[MID * WIDTH + 19] = Terrain.DOOR;
		map[MID * WIDTH + 3] = Terrain.PEDESTAL;
		map[MID * WIDTH + 21] = Terrain.PEDESTAL;

		// South Entry Vestibule
		Painter.fill(this, MID - 2, 19, 5, 4, Terrain.EMPTY_SP);
		map[21 * WIDTH + (MID - 2)] = Terrain.STATUE_SP;
		map[21 * WIDTH + (MID + 2)] = Terrain.STATUE_SP;

		// Subtle gothic floor cracks & decorative masonry
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(5) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}
	}

	private void buildFloatingArena() {
		Arrays.fill(map, Terrain.CHASM);

		// Central octagonal floating arena (x: 5..19, y: 5..19)
		Painter.fill(this, 6, 5, 13, 15, Terrain.EMPTY);
		Painter.fill(this, 5, 6, 15, 13, Terrain.EMPTY);
		Painter.fill(this, 8, 8, 9, 9, Terrain.EMPTY_SP);

		// Central glowing rift symbol ring
		Painter.fill(this, MID - 2, MID - 2, 5, 5, Terrain.WATER);
		Painter.fill(this, MID - 1, MID - 1, 3, 3, Terrain.EMPTY_SP);
		map[MID * WIDTH + MID] = Terrain.PEDESTAL;

		// Four corner pillars for tactical cover
		map[8 * WIDTH + 8] = Terrain.STATUE_SP;
		map[8 * WIDTH + 16] = Terrain.STATUE_SP;
		map[16 * WIDTH + 8] = Terrain.STATUE_SP;
		map[16 * WIDTH + 16] = Terrain.STATUE_SP;

		// North Sanctum (Rift Vault Dais)
		Painter.fill(this, MID - 2, 2, 5, 4, Terrain.EMPTY_SP);
		Painter.fill(this, MID - 3, 2, 1, 4, Terrain.WALL);
		Painter.fill(this, MID + 3, 2, 1, 4, Terrain.WALL);
		Painter.fill(this, MID - 3, 1, 7, 1, Terrain.WALL);
		map[vaultCell()] = Terrain.PEDESTAL;
		map[3 * WIDTH + (MID - 2)] = Terrain.STATUE_SP;
		map[3 * WIDTH + (MID + 2)] = Terrain.STATUE_SP;

		// South Entry Bridge & Return Rift
		Painter.fill(this, MID - 2, 19, 5, 4, Terrain.EMPTY_SP);
		map[21 * WIDTH + (MID - 2)] = Terrain.STATUE_SP;
		map[21 * WIDTH + (MID + 2)] = Terrain.STATUE_SP;

		// West & East Side Alcoves
		Painter.fill(this, 2, MID - 1, 4, 3, Terrain.EMPTY_SP);
		Painter.fill(this, 19, MID - 1, 4, 3, Terrain.EMPTY_SP);
		map[MID * WIDTH + 3] = Terrain.PEDESTAL;
		map[MID * WIDTH + 21] = Terrain.PEDESTAL;

		// Sprinkle decorative floor variance
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(5) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}
	}

	@Override
	public Mob createMob() {
		return null;
	}

	private Mob instantiateSafeMob(int targetDepth) {
		int clamped = Math.max(1, Math.min(24, targetDepth));
		ArrayList<Class<? extends Mob>> rotation = MobSpawner.getMobRotation(clamped);
		for (Class<? extends Mob> cls : rotation) {
			if (cls == DemonSpawner.class) continue;
			Mob m = Reflection.newInstance(cls);
			if (m != null) return m;
		}
		return Reflection.newInstance(rotation.get(0));
	}

	private Mob instantiateThemedMob(int index) {
		int targetDepth = Math.max(1, Math.min(24, Dungeon.depth + 1));
		if (theme == Theme.GOBLIN_FOREST) {
			RiftMobs.RiftMob mob;
			if (index == 0) {
				mob = new RiftMobs.GoblinShaman();
			} else if (index == 1) {
				mob = new RiftMobs.GoblinTrapper();
			} else {
				int r = Random.Int(4);
				if (r == 0) mob = new RiftMobs.GoblinShaman();
				else if (r == 1) mob = new RiftMobs.GoblinTrapper();
				else mob = new RiftMobs.GoblinRaider();
			}
			mob.scaleToDepth(targetDepth);
			return mob;
		} else if (theme == Theme.BLOOD_CITADEL) {
			RiftMobs.RiftMob mob;
			if (index == 0) {
				mob = new RiftMobs.VampireKnight();
			} else if (index == 1) {
				mob = new RiftMobs.BloodBat();
			} else {
				int r = Random.Int(4);
				if (r == 0) mob = new RiftMobs.CrimsonNoble();
				else if (r == 1) mob = new RiftMobs.VampireKnight();
				else mob = new RiftMobs.BloodBat();
			}
			mob.scaleToDepth(targetDepth);
			return mob;
		}
		return instantiateSafeMob(targetDepth);
	}

	private Mob instantiateThemedGuardian() {
		int targetDepth = Math.max(1, Math.min(24, Dungeon.depth + 2));
		if (theme == Theme.GOBLIN_FOREST) {
			RiftMobs.GoblinWarchief boss = new RiftMobs.GoblinWarchief();
			boss.scaleToDepth(targetDepth);
			return boss;
		} else if (theme == Theme.BLOOD_CITADEL) {
			RiftMobs.BloodLord boss = new RiftMobs.BloodLord();
			boss.scaleToDepth(targetDepth);
			return boss;
		} else if (theme == Theme.AZURE) {
			RiftMobs.CrystalWarden boss = new RiftMobs.CrystalWarden();
			boss.scaleToDepth(targetDepth);
			return boss;
		} else if (theme == Theme.GOLDEN) {
			RiftMobs.GildedAutomaton boss = new RiftMobs.GildedAutomaton();
			boss.scaleToDepth(targetDepth);
			return boss;
		}
		return instantiateSafeMob(targetDepth);
	}

	@SuppressWarnings("unchecked")
	private void applyRiftChampion(Mob mob, int depth) {
		Class<? extends ChampionEnemy>[] pool;
		if (depth <= 4) {
			pool = new Class[]{ChampionEnemy.Blessed.class, ChampionEnemy.Projecting.class, ChampionEnemy.Growing.class};
		} else {
			pool = new Class[]{
					ChampionEnemy.Blazing.class,
					ChampionEnemy.Projecting.class,
					ChampionEnemy.AntiMagic.class,
					ChampionEnemy.Giant.class,
					ChampionEnemy.Blessed.class,
					ChampionEnemy.Growing.class
			};
		}
		Buff.affect(mob, Random.element(pool));
	}

	@Override
	protected void createMobs() {
		if (mode == RiftMode.VAULT || mode == RiftMode.MERCHANT_SHRINE || mode == RiftMode.ABYSSAL_SHORTCUT) {
			cleared = true;
			return;
		}

		if (mode == RiftMode.BLOOD_ARENA) {
			spawnBloodArenaWave(1);
			return;
		}

		int[] arenaSpots = new int[]{
				9 * WIDTH + 6,
				9 * WIDTH + 18,
				15 * WIDTH + 6,
				15 * WIDTH + 18,
				6 * WIDTH + 10,
				6 * WIDTH + 14,
				12 * WIDTH + 7,
				12 * WIDTH + 17
		};
		Random.shuffle(arenaSpots);

		// Goblin Forest swarms slightly more raiders!
		int mobCount = (theme == Theme.GOBLIN_FOREST ? 5 : 4) + Math.min(2, Dungeon.depth / 8);
		int champCount = Math.min(mobCount, (Dungeon.depth >= 12 ? 2 : 1) + Math.max(0, Dungeon.labyrinthCycle - 1));

		int spawned = 0;
		for (int i = 0; i < arenaSpots.length && spawned < mobCount; i++) {
			int spot = arenaSpots[i];
			if (!passable[spot]) continue;
			Mob m = instantiateThemedMob(spawned);
			if (m == null) continue;
			m.pos = spot;
			if (spawned < champCount) {
				applyRiftChampion(m, Dungeon.depth);
			}
			m.state = m.WANDERING;
			mobs.add(m);
			spawned++;
		}

		// Rift Guardian at North Sanctum
		Mob guardian = instantiateThemedGuardian();
		if (guardian != null) {
			guardian.pos = guardianCell();
			applyRiftChampion(guardian, Dungeon.depth + 2);
			guardian.state = guardian.SLEEPING;
			mobs.add(guardian);
		}
	}

	@Override
	public Actor addRespawner() {
		return null; // Rifts do not respawn mobs once cleared
	}

	@Override
	protected void createItems() {
		if (mode == RiftMode.VAULT) {
			// Vault Rift uses interactive 1-of-3 pedestals handled in interactRiftCell()
			GLog.p(ModLang.t(
					"Vault Rift! Choose ONLY 1 of the 3 chests (Red: Gear | Blue: Essence/Arcane | Green: Supplies + Gold).",
					"คลังสมบัติกระจก! เลือกเปิดได้เพียง 1 ใน 3 หีบ (แดง: อุปกรณ์ | น้ำเงิน: แกน/เวท | เขียว: เสบียง + ทอง)"));
			return;
		}
		if (mode == RiftMode.BLOOD_ARENA) {
			GLog.w(ModLang.t(
					"Blood Arena Rift (13×13)! Survive 2 waves of intensified foes for rich Essence & Gear!",
					"ลานท้าดวลโลหิต (13×13)! เอาชนะศัตรู 2 คลื่นเพื่อรับแกนมอนสเตอร์และอุปกรณ์แรร์!"));
			return;
		}
		if (mode == RiftMode.MERCHANT_SHRINE) {
			GLog.p(ModLang.t(
					"Wandering Shrine Rift! Step on the center pedestal for rare rift-only services.",
					"ห้องร้านค้าเร่ / แท่นหลอมลับ! เหยียบแท่นกลางห้องเพื่อรับบริการพิเศษเฉพาะในรอยแยก"));
			return;
		}
		if (mode == RiftMode.ABYSSAL_SHORTCUT) {
			int goldAmt = Math.round((150 + Dungeon.depth * 30) * Dungeon.cycleRewardModifier());
			drop(new Gold(goldAmt), 14 * WIDTH + MID);
			drop(Random.Int(2) == 0 ? new PotionOfHealing() : new ScrollOfUpgrade(), 14 * WIDTH + MID);
			GLog.p(ModLang.t(
					"Abyssal Shortcut Rift! Claim the treasure and step on the cyan altar to stay or skip +1/+2 floors.",
					"ทางลับข้ามชั้น! เก็บสมบัติแล้วเหยียบแท่นฟ้าครามเพื่อเลือกกลับชั้นเดิม หรือทะลุลง +1/+2 ชั้น"));
			return;
		}

		int vault = vaultCell();

		// Vault gold hoard (scales with Labyrinth Cycle)
		int goldAmt = Math.round((120 + Dungeon.depth * 35) * Dungeon.cycleRewardModifier());
		if (theme == Theme.GOLDEN) goldAmt *= 2;
		drop(new Gold(goldAmt), vault).type = Heap.Type.CHEST;

		// Guaranteed Monster Essence(s) in the vault
		int essenceDepth = Math.min(24, Dungeon.depth + 2);
		if (theme == Theme.GOBLIN_FOREST) {
			// Guaranteed Goblin-tribe Essence!
			EssenceType goblinEss = Random.element(new EssenceType[]{EssenceType.GNOLL, EssenceType.SHAMAN, EssenceType.BRUTE});
			drop(new MonsterEssence(goblinEss), vault);
		} else if (theme == Theme.BLOOD_CITADEL) {
			// Guaranteed Blood-citadel vampire Essence!
			EssenceType bloodEss = Random.element(new EssenceType[]{EssenceType.BAT, EssenceType.NECROMANCER, EssenceType.SUCCUBUS});
			drop(new MonsterEssence(bloodEss), vault);
		} else {
			drop(new MonsterEssence(EssenceType.randomForDepth(essenceDepth)), vault);
			if (theme == Theme.AZURE) {
				drop(new MonsterEssence(EssenceType.randomForDepth(Math.min(24, Dungeon.depth + 3))), vault);
			}
		}

		float extractorChance = (theme == Theme.BLOOD_CITADEL) ? 0.40f : 0.35f;
		if (Random.Float() < extractorChance) {
			drop(new EssenceExtractor(), vault);
		}

		// High chance for a unique Numbered Item!
		float numberedChance;
		switch (theme) {
			case GOLDEN:        numberedChance = 0.65f; break;
			case BLOOD_CITADEL: numberedChance = 0.55f; break;
			case GOBLIN_FOREST: numberedChance = 0.45f; break;
			default:            numberedChance = 0.40f; break;
		}
		if (Random.Float() < numberedChance) {
			NumberedItemType ni = NumberedItemType.rollUnspawnedForDepth(
					Dungeon.depth + 2,
					Dungeon.depth >= 10 || theme == Theme.GOLDEN || theme == Theme.BLOOD_CITADEL
			);
			if (ni != null) {
				NumberedItemType.markSpawned(ni);
				drop(new NumberedItem(ni), vault);
			}
		}

		// Theme-specific signature vault rewards
		if (theme == Theme.BLOOD_CITADEL) {
			drop(new PotionOfHealing(), vault);
			drop(new ScrollOfUpgrade(), vault);
			drop(new RiftEmber(), vault);
			if (Random.Float() < 0.45f) {
				Item bloodGear = Random.Int(2) == 0 ? new CrimsonGreatsword() : new BloodKnightArmor();
				bloodGear.cursed = false;
				if (bloodGear.isUpgradable() && bloodGear.level() < 1) bloodGear.level(1);
				drop(bloodGear, vault);
			}
		} else if (theme == Theme.GOBLIN_FOREST) {
			// Goblin camp weapon/armor plunder + camp rations
			Item plunder;
			if (Random.Float() < 0.45f) {
				plunder = Random.Int(2) == 0 ? new GoblinFangBlade() : new GoblinHideArmor();
			} else {
				plunder = Random.Int(2) == 0
						? Generator.random(Generator.Category.WEAPON)
						: Generator.random(Generator.Category.ARMOR);
			}
			if (plunder != null) {
				plunder.cursed = false;
				if (plunder.isUpgradable() && plunder.level() < 1) {
					plunder.level(1);
				}
				drop(plunder, vault);
			}
			drop(new WhetstoneOfFury(), vault);
			drop(new Food(), vault);
		} else if (theme == Theme.AZURE) {
			drop(new WhetstoneOfFury(), vault);
			if (Random.Float() < 0.45f) {
				Item azureGear = Random.Int(2) == 0 ? new AzureWarhammer() : new AzureWardArmor();
				azureGear.cursed = false;
				if (azureGear.isUpgradable() && azureGear.level() < 1) azureGear.level(1);
				drop(azureGear, vault);
			}
		} else if (theme == Theme.GOLDEN) {
			drop(new RiftEmber(), vault);
			if (Random.Float() < 0.35f) {
				Item goldGear = Random.Int(2) == 0 ? new VoidReaper() : new TitanBulwarkArmor();
				goldGear.cursed = false;
				if (goldGear.isUpgradable() && goldGear.level() < 1) goldGear.level(1);
				drop(goldGear, vault);
			}
		}

		// Cycle 2+ Rift bonus upgraded gear
		if (Dungeon.labyrinthCycle >= 2) {
			Item gear = Random.oneOf(
					Generator.random(Generator.Category.WEAPON),
					Generator.random(Generator.Category.ARMOR),
					Generator.random(Generator.Category.RING)
			);
			if (gear != null) {
				gear.cursed = false;
				if (gear.isUpgradable()) {
					int bonusLvl = Math.min(3, Dungeon.labyrinthCycle - 1);
					if (gear.level() < bonusLvl) {
						gear.level(bonusLvl);
					}
				}
				drop(gear, vault);
			}
		}

		// Side alcove / grove / crypt library supplies
		if (theme == Theme.GOBLIN_FOREST) {
			drop(Generator.random(Generator.Category.MISSILE), MID * WIDTH + 3);
			drop(Generator.random(Generator.Category.POTION), MID * WIDTH + 21);
			drop(new Food(), MID * WIDTH + MID);
		} else if (theme == Theme.BLOOD_CITADEL) {
			drop(Generator.random(Generator.Category.SCROLL), MID * WIDTH + 3);
			drop(new PotionOfHealing(), MID * WIDTH + 21);
			drop(Generator.random(Generator.Category.SCROLL), MID * WIDTH + MID);
		} else {
			drop(Generator.random(Generator.Category.POTION), MID * WIDTH + 3);
			drop(Generator.random(Generator.Category.SCROLL), MID * WIDTH + 21);
			drop(Generator.random(Generator.Category.FOOD), MID * WIDTH + MID);
		}
	}

	private void spawnBloodArenaWave(int wave) {
		arenaWave = wave;
		int targetDepth = Math.max(1, Math.min(24, Dungeon.depth + (wave == 1 ? 1 : 2)));
		int[] spots = new int[]{
				7 * WIDTH + 9, 7 * WIDTH + 15,
				9 * WIDTH + 7, 9 * WIDTH + 17,
				12 * WIDTH + 7, 12 * WIDTH + 17
		};
		Random.shuffle(spots);
		int count = wave == 1 ? 3 : 4;
		for (int i = 0; i < count && i < spots.length; i++) {
			Mob m = instantiateSafeMob(targetDepth);
			if (m == null) continue;
			m.pos = spots[i];
			if (wave == 2 && i == 0) {
				applyRiftChampion(m, targetDepth);
			}
			m.state = m.HUNTING;
			if (wave == 2 && Game.scene() instanceof GameScene) {
				GameScene.add(m);
			} else {
				mobs.add(m);
			}
		}
	}

	@Override
	public void pressCell(int cell) {
		super.pressCell(cell);
		if (Dungeon.hero != null && Dungeon.hero.pos == cell) {
			interactRiftCell(cell, Dungeon.hero);
		}
	}

	public boolean interactRiftCell(int cell, final Hero hero) {
		if (hero == null) return false;

		if (mode == RiftMode.VAULT && !vaultChoiceMade) {
			if (cell == vaultRedCell()) {
				confirmVaultChoice(hero, 0);
				return true;
			} else if (cell == vaultBlueCell()) {
				confirmVaultChoice(hero, 1);
				return true;
			} else if (cell == vaultGreenCell()) {
				confirmVaultChoice(hero, 2);
				return true;
			}
		} else if (mode == RiftMode.MERCHANT_SHRINE && cell == shrineCell()) {
			openMerchantShrine(hero);
			return true;
		} else if (mode == RiftMode.ABYSSAL_SHORTCUT && cell == shortcutExitCell()) {
			openShortcutGate(hero);
			return true;
		}
		return false;
	}

	private boolean isBackpackFull(Hero hero) {
		return hero.belongings.backpack.items.size() >= hero.belongings.backpack.capacity();
	}

	private void confirmVaultChoice(final Hero hero, final int colorIdx) {
		final String title;
		final String desc;
		if (colorIdx == 0) {
			title = ModLang.t("Red Vault Chest (Gear)", "หีบแดง (อุปกรณ์ตีบวก)");
			desc = ModLang.t("Upgraded Weapon/Armor/Ring. The other 2 chests will vanish!", "อุปกรณ์อาวุธ/เกราะ/แหวนตีบวก อีก 2 หีบจะสลายหายไปทันที!");
		} else if (colorIdx == 1) {
			title = ModLang.t("Blue Vault Chest (Essence / Arcane)", "หีบน้ำเงิน (แกนมอนสเตอร์ / เวท)");
			desc = hero.heroClass == HeroClass.MAGE
					? ModLang.t("Mage Parity: Upgraded Wand + Scroll of Upgrade + Gold. The other 2 chests vanish!", "สำหรับจอมเวท: ไม้เท้า + คัมภีร์อัปเกรด + ทอง อีก 2 หีบจะสลายหายไปทันที!")
					: ModLang.t("Guaranteed Monster Essence(s) + chance of Extractor. The other 2 chests vanish!", "การันตีแกนมอนสเตอร์ + ลุ้นผลึกสกัดแกน อีก 2 หีบจะสลายหายไปทันที!");
		} else {
			title = ModLang.t("Green Vault Chest (Supplies + Gold)", "หีบเขียว (เสบียง + ทอง)");
			desc = ModLang.t("Healing Potion + Food + Scroll + large Gold hoard. The other 2 chests vanish!", "ยาฟื้นเลือด + อาหาร + คัมภีร์ + ทองก้อนใหญ่ อีก 2 หีบจะสลายหายไปทันที!");
		}

		final boolean bagFull = isBackpackFull(hero);
		final String fullWarn = bagFull
				? ModLang.t("\n\n_WARNING: Your backpack is FULL!_", "\n\n_คำเตือน: กระเป๋าของคุณเต็มแล้ว!_")
				: "";

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (bagFull) {
					GameScene.show(new WndOptions(
							Icons.get(Icons.WARNING),
							title,
							desc + fullWarn,
							ModLang.t("Open (Convert excess to Gold)", "เปิดและแปลงของเกินเป็นทอง"),
							ModLang.t("Open (Drop on floor)", "เปิดและวางลงพื้น"),
							ModLang.t("Cancel", "ยกเลิก")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) grantVaultReward(hero, colorIdx, true);
							else if (index == 1) grantVaultReward(hero, colorIdx, false);
						}
					});
				} else {
					GameScene.show(new WndOptions(
							Icons.get(Icons.BACKPACK),
							title,
							desc,
							ModLang.t("Open This Chest", "เปิดหีบนี้"),
							ModLang.t("Cancel", "ยกเลิก")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) grantVaultReward(hero, colorIdx, false);
						}
					});
				}
			}
		});
	}

	private void giveVaultItem(Hero hero, Item item, int cell, boolean autoSellIfFull) {
		if (item == null) return;
		if (item instanceof Gold) {
			((Gold) item).doPickUp(hero, cell);
			return;
		}
		if (autoSellIfFull && isBackpackFull(hero)) {
			int value = Math.max(40, item.value() > 0 ? item.value() : (35 + Dungeon.depth * 10));
			Dungeon.gold += value;
			GLog.i(ModLang.t(
					"Converted " + item.name() + " into +" + value + " Gold.",
					"แปลง " + item.name() + " เป็นทอง +" + value + " แล้ว"));
			return;
		}
		if (!item.collect(hero.belongings.backpack)) {
			drop(item, cell).sprite.drop();
		}
	}

	private void grantVaultReward(Hero hero, int colorIdx, boolean autoSellIfFull) {
		if (vaultChoiceMade) return;
		vaultChoiceMade = true;
		int[] allCells = new int[]{vaultRedCell(), vaultBlueCell(), vaultGreenCell()};
		int targetCell = allCells[colorIdx];
		for (int c : allCells) {
			if (c != targetCell) {
				CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 10);
			}
		}
		CellEmitter.center(targetCell).burst(Speck.factory(Speck.STAR), 14);
		Sample.INSTANCE.play(Assets.Sounds.SECRET);

		if (colorIdx == 0) {
			int bonusLvl = Math.min(3, Math.max(1, Dungeon.labyrinthCycle));
			Item gear = Random.oneOf(
					Generator.random(Generator.Category.WEAPON),
					Generator.random(Generator.Category.ARMOR),
					Generator.random(Generator.Category.RING)
			);
			if (gear != null) {
				gear.cursed = false;
				if (gear.isUpgradable() && gear.level() < bonusLvl) gear.level(bonusLvl);
				giveVaultItem(hero, gear, targetCell, autoSellIfFull);
			}
			giveVaultItem(hero, new ScrollOfUpgrade(), targetCell, autoSellIfFull);
		} else if (colorIdx == 1) {
			if (hero.heroClass == HeroClass.MAGE) {
				Item wand = Generator.random(Generator.Category.WAND);
				if (wand != null) {
					wand.cursed = false;
					giveVaultItem(hero, wand, targetCell, autoSellIfFull);
				}
				giveVaultItem(hero, new ScrollOfUpgrade(), targetCell, autoSellIfFull);
				Dungeon.gold += Math.round((90 + Dungeon.depth * 20) * Dungeon.cycleRewardModifier());
			} else {
				int essDepth = Math.min(24, Dungeon.depth + 2);
				giveVaultItem(hero, new MonsterEssence(EssenceType.randomForDepth(essDepth)), targetCell, autoSellIfFull);
				if (Random.Float() < 0.50f) {
					giveVaultItem(hero, new EssenceExtractor(), targetCell, autoSellIfFull);
				}
			}
		} else {
			int goldAmt = Math.round((200 + Dungeon.depth * 45) * Dungeon.cycleRewardModifier());
			Dungeon.gold += goldAmt;
			giveVaultItem(hero, new PotionOfHealing(), targetCell, autoSellIfFull);
			giveVaultItem(hero, new Food(), targetCell, autoSellIfFull);
			giveVaultItem(hero, Generator.random(Generator.Category.SCROLL), targetCell, autoSellIfFull);
			GLog.p(ModLang.t("Gained +" + goldAmt + " Gold from the Green Chest!", "ได้รับทอง +" + goldAmt + " จากหีบเขียว!"));
		}
		GuildProgression.onRiftCleared();
		GLog.w(ModLang.t("The other two vault chests shatter into dust!", "หีบคลังอีก 2 ใบสลายกลายเป็นเถ้าถ่าน!"));
	}

	private void openMerchantShrine(final Hero hero) {
		final int healCost = Math.round((50 + Dungeon.depth * 10) * Dungeon.cycleRewardModifier());
		final int upgCost = Math.round((180 + Dungeon.depth * 25) * Dungeon.cycleRewardModifier());
		final int extCost = Math.round((240 + Dungeon.depth * 25) * Dungeon.cycleRewardModifier());
		final boolean boughtHeal = (shrineStockMask & 1) != 0;
		final boolean boughtUpg = (shrineStockMask & 2) != 0;
		final boolean boughtExt = (shrineStockMask & 4) != 0;

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						Icons.get(Icons.GOLD),
						ModLang.t("Rift Merchant Shrine", "ร้านค้าเร่ / แท่นหลอมลับ"),
						ModLang.t(
								"Exclusive rift-only wares! Gold: _" + Dungeon.gold + "_",
								"บริการพิเศษเฉพาะในรอยแยก! ทองคงเหลือ: _" + Dungeon.gold + "_"),
						(boughtHeal ? "[X] " : "") + ModLang.t("Full Heal + Rations (" + healCost + "g)", "ฟื้นเลือดเต็ม + อาหาร (" + healCost + "g)"),
						(boughtUpg ? "[X] " : "") + ModLang.t("Scroll of Upgrade (" + upgCost + "g)", "คัมภีร์อัปเกรด (" + upgCost + "g)"),
						(boughtExt ? "[X] " : "") + ModLang.t("Extractor / Identify Pack (" + extCost + "g)", "ผลึกสกัดแกน / คัมภีร์ระบุ (" + extCost + "g)"),
						ModLang.t("Close", "ปิด")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0 && !boughtHeal) {
							if (Dungeon.gold < healCost) {
								GLog.w(ModLang.t("Not enough Gold!", "ทองไม่พอ!"));
								return;
							}
							Dungeon.gold -= healCost;
							shrineStockMask |= 1;
							hero.HP = hero.HT;
							giveVaultItem(hero, new Food(), shrineCell(), false);
							Sample.INSTANCE.play(Assets.Sounds.DRINK);
							GLog.p(ModLang.t("Fully restored!", "ฟื้นฟูพลังชีวิตเต็มเปี่ยมแล้ว!"));
						} else if (index == 1 && !boughtUpg) {
							if (Dungeon.gold < upgCost) {
								GLog.w(ModLang.t("Not enough Gold!", "ทองไม่พอ!"));
								return;
							}
							Dungeon.gold -= upgCost;
							shrineStockMask |= 2;
							giveVaultItem(hero, new ScrollOfUpgrade(), shrineCell(), false);
							Sample.INSTANCE.play(Assets.Sounds.GOLD);
							GLog.p(ModLang.t("Acquired Scroll of Upgrade!", "ได้รับคัมภีร์อัปเกรด!"));
						} else if (index == 2 && !boughtExt) {
							if (Dungeon.gold < extCost) {
								GLog.w(ModLang.t("Not enough Gold!", "ทองไม่พอ!"));
								return;
							}
							Dungeon.gold -= extCost;
							shrineStockMask |= 4;
							giveVaultItem(hero, hero.heroClass == HeroClass.MAGE ? new ScrollOfIdentify() : new EssenceExtractor(), shrineCell(), false);
							Sample.INSTANCE.play(Assets.Sounds.GOLD);
							GLog.p(ModLang.t("Rare item acquired!", "ได้รับไอเทมหายากแล้ว!"));
						}
					}
				});
			}
		});
	}

	private void openShortcutGate(final Hero hero) {
		final int d1 = Math.min(24, Dungeon.depth + 1);
		final int d2 = Math.min(24, Dungeon.depth + 2);
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						Icons.get(Icons.STAIRS),
						ModLang.t("Abyssal Shortcut Gate", "ประตูทางลับข้ามชั้น"),
						ModLang.t(
								"Choose where the rift sends you:\n\nCurrent floor: _" + Dungeon.depth + "_",
								"เลือกปลายทางของทางลับข้ามชั้น:\n\nชั้นปัจจุบัน: _" + Dungeon.depth + "_"),
						ModLang.t("Return to Floor " + Dungeon.depth, "กลับชั้นเดิม (" + Dungeon.depth + ")"),
						ModLang.t("Skip to Floor " + d1 + " (+1)", "ทะลุลงชั้น " + d1 + " (+1)"),
						ModLang.t("Skip to Floor " + d2 + " (+2)", "ทะลุลงชั้น " + d2 + " (+2)"),
						ModLang.t("Stay Here", "อยู่ต่อก่อน")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							LevelTransition t = getTransition(LevelTransition.Type.BRANCH_ENTRANCE);
							if (t != null) activateTransition(hero, t);
						} else if (index == 1 || index == 2) {
							int targetDepth = (index == 1) ? d1 : d2;
							beforeTransition();
							InterlevelScene.curTransition = new LevelTransition(
									RiftLevel.this,
									shortcutExitCell(),
									LevelTransition.Type.BRANCH_ENTRANCE,
									targetDepth,
									0,
									LevelTransition.Type.REGULAR_ENTRANCE
							);
							InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
							Game.switchScene(InterlevelScene.class);
						}
					}
				});
			}
		});
	}

	public void checkCleared() {
		if (cleared) return;
		for (Mob m : mobs) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive()) {
				return;
			}
		}
		if (mode == RiftMode.BLOOD_ARENA && arenaWave == 1) {
			Sample.INSTANCE.play(Assets.Sounds.ALERT);
			com.watabou.noosa.Camera.main.shake(2f, 0.25f);
			spawnBloodArenaWave(2);
			GLog.w(ModLang.t(
					"WAVE 2 INCOMING! A Champion leads the next ambush!",
					"คลื่นที่ 2 มาแล้ว! ศัตรูแชมเปี้ยนนำทัพบุกเข้ามา!"));
			return;
		}
		cleared = true;
		int bonusGold = Math.round((100 + Dungeon.depth * 20) * Dungeon.cycleRewardModifier());
		if (Dungeon.hero != null) {
			Dungeon.level.drop(new Gold(bonusGold), Dungeon.hero.pos).sprite.drop();
			if (mode == RiftMode.BLOOD_ARENA) {
				int essDepth = Math.min(24, Dungeon.depth + 2);
				Dungeon.level.drop(new MonsterEssence(EssenceType.randomForDepth(essDepth)), Dungeon.hero.pos).sprite.drop();
				Item gear = Random.Int(2) == 0 ? Generator.randomWeapon() : Generator.randomArmor();
				if (gear != null) {
					gear.cursed = false;
					if (gear.isUpgradable() && gear.level() < 1) gear.level(1);
					Dungeon.level.drop(gear, Dungeon.hero.pos).sprite.drop();
				}
			}
		}
		GuildProgression.onRiftCleared();
		Sample.INSTANCE.play(Assets.Sounds.BADGE);
		GLog.p(ModLang.t(
				"The " + theme.title + " stabilizes! Every foe is vanquished (+" + bonusGold + " bonus Gold). Claim the reward and step through the South Return Rift!",
				theme.titleTh + " สงบลงแล้ว! ศัตรูทั้งหมดถูกกำจัด (โบนัส +" + bonusGold + " ทอง) เก็บรางวัลแล้วเดินออกทางรอยแยกกลับทิศใต้ได้เลย!"));
	}

	@Override
	public int randomRespawnCell(Char ch) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = entranceCell() + i;
			if (cell >= 0 && cell < length() && passable[cell] && Actor.findChar(cell) == null) {
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? entranceCell() : Random.element(candidates);
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.ENTRANCE) {
			return ModLang.t("Return Rift", "รอยแยกกลับสู่เขาวงกต");
		}
		if (theme == Theme.BLOOD_CITADEL && tile == Terrain.WATER) {
			return ModLang.t("Pool of Blood", "บ่อโลหิต");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		if (tile == Terrain.ENTRANCE) {
			return ModLang.t(
					"A shimmering tear leading safely back to Floor " + Dungeon.depth + " of the Labyrinth.",
					"รอยแยกมิติเรืองแสงที่นำคุณกลับสู่เขาวงกตชั้น " + Dungeon.depth + " อย่างปลอดภัย");
		}
		if (theme == Theme.BLOOD_CITADEL && tile == Terrain.WATER) {
			return ModLang.t(
					"A shallow basin of dark crimson blood staining the citadel floor.",
					"แอ่งโลหิตสีแดงฉานที่เจิ่งนองอยู่บนพื้นปราสาทแวมไพร์");
		}
		return super.tileDesc(tile);
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		visuals.add(new RiftPortalEmitter(entranceCell(), theme.particleColor));
		if (mode == RiftMode.VAULT) {
			if (!vaultChoiceMade) {
				visuals.add(new RiftPortalEmitter(vaultRedCell(), 0xFF4444));
				visuals.add(new RiftPortalEmitter(vaultBlueCell(), 0x44AAFF));
				visuals.add(new RiftPortalEmitter(vaultGreenCell(), 0x44EE66));
			}
		} else if (mode == RiftMode.MERCHANT_SHRINE) {
			visuals.add(new RiftPortalEmitter(shrineCell(), 0x44EECC));
		} else if (mode == RiftMode.ABYSSAL_SHORTCUT) {
			visuals.add(new RiftPortalEmitter(shortcutExitCell(), 0x44CCFF));
		} else if (mode == RiftMode.STANDARD) {
			visuals.add(new RiftPortalEmitter(vaultCell(), theme.particleColor));
		}
		return visuals;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(THEME, theme.name());
		bundle.put(MODE, mode.name());
		bundle.put(CLEARED, cleared);
		bundle.put(VAULT_CHOICE, vaultChoiceMade);
		bundle.put(ARENA_WAVE, arenaWave);
		bundle.put(SHRINE_STOCK, shrineStockMask);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(THEME)) {
			String saved = bundle.getString(THEME);
			if ("CRIMSON".equals(saved)) {
				// Backward compatibility with pre-Blood Citadel saves
				theme = Theme.BLOOD_CITADEL;
			} else {
				try {
					theme = Theme.valueOf(saved);
				} catch (IllegalArgumentException ignored) {
					theme = Theme.GOBLIN_FOREST;
				}
			}
		}
		if (bundle.contains(MODE)) {
			try {
				mode = RiftMode.valueOf(bundle.getString(MODE));
			} catch (IllegalArgumentException ignored) {
				mode = RiftMode.STANDARD;
			}
		}
		cleared = bundle.getBoolean(CLEARED);
		vaultChoiceMade = bundle.getBoolean(VAULT_CHOICE);
		arenaWave = bundle.contains(ARENA_WAVE) ? bundle.getInt(ARENA_WAVE) : 1;
		shrineStockMask = bundle.getInt(SHRINE_STOCK);
	}

	// Reusable swirling emitter for Dimensional Rift portals
	public static class RiftPortalEmitter extends Emitter {

		private int pos;
		private int color;

		public RiftPortalEmitter(int pos) {
			this(pos, 0xCC44FF);
		}

		public RiftPortalEmitter(int pos, int color) {
			super();
			this.pos = pos;
			this.color = color;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 6, p.y - 6, 12, 12);
			pour(new Factory() {
				@Override
				public void emit(Emitter emitter, int index, float x, float y) {
					RiftSpark sp = (RiftSpark) emitter.recycle(RiftSpark.class);
					sp.reset(x, y, RiftPortalEmitter.this.color);
				}

				@Override
				public boolean lightMode() {
					return true;
				}
			}, 0.08f);
		}

		@Override
		public void update() {
			if (visible = (Dungeon.level != null && pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class RiftSpark extends PixelParticle {

		public void reset(float x, float y, int color) {
			revive();
			color(color);
			this.x = x;
			this.y = y;
			lifespan = 0.7f;
			left = lifespan;
			size = Random.Float(1.8f, 3.6f);
			speed.set(Random.Float(-12, 12), Random.Float(-20, -4));
			acc.set(0, -18);
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.65f ? (1f - p) / 0.35f : p / 0.65f;
		}
	}
}
