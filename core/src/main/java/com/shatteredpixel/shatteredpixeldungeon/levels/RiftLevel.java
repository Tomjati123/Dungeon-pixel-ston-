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
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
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

	public Theme theme = Theme.GOBLIN_FOREST;
	public boolean cleared = false;

	private static final String THEME = "rift_theme";
	private static final String CLEARED = "rift_cleared";

	{
		color1 = 0x552288;
		color2 = 0xCC66FF;
		viewDistance = 8;
	}

	public static boolean isInRift() {
		return Dungeon.branch == BRANCH || Dungeon.level instanceof RiftLevel;
	}

	public int entranceCell() {
		return 20 * WIDTH + MID;
	}

	public int vaultCell() {
		return 4 * WIDTH + MID;
	}

	public int guardianCell() {
		return 7 * WIDTH + MID;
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
		theme = rollRandomTheme();

		setSize(WIDTH, HEIGHT);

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
		} else if (theme == Theme.GOBLIN_FOREST) {
			// Goblin camp weapon/armor plunder + camp rations
			Item plunder = Random.Int(2) == 0
					? Generator.random(Generator.Category.WEAPON)
					: Generator.random(Generator.Category.ARMOR);
			if (plunder != null) {
				plunder.cursed = false;
				if (plunder.isUpgradable() && plunder.level() < 1) {
					plunder.level(1);
				}
				drop(plunder, vault);
			}
			drop(new Food(), vault);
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

	public void checkCleared() {
		if (cleared) return;
		for (Mob m : mobs) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive()) {
				return;
			}
		}
		cleared = true;
		int bonusGold = Math.round((100 + Dungeon.depth * 20) * Dungeon.cycleRewardModifier());
		if (Dungeon.hero != null) {
			Dungeon.level.drop(new Gold(bonusGold), Dungeon.hero.pos).sprite.drop();
		}
		GuildProgression.onRiftCleared();
		Sample.INSTANCE.play(Assets.Sounds.BADGE);
		GLog.p(ModLang.t(
				"The " + theme.title + " stabilizes! Every foe is vanquished (+" + bonusGold + " bonus Gold). Claim the North Vault Chest and step through the South Return Rift!",
				theme.titleTh + " สงบลงแล้ว! ศัตรูทั้งหมดถูกกำจัด (โบนัส +" + bonusGold + " ทอง) เก็บหีบคลังทางทิศเหนือแล้วเดินออกทางรอยแยกกลับทิศใต้ได้เลย!"));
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
		visuals.add(new RiftPortalEmitter(vaultCell(), theme.particleColor));
		return visuals;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(THEME, theme.name());
		bundle.put(CLEARED, cleared);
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
		cleared = bundle.getBoolean(CLEARED);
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
