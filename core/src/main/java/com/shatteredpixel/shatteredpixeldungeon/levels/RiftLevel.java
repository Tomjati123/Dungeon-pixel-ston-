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
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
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

public class RiftLevel extends Level {

	public static final int BRANCH = 2;

	public static final int WIDTH = 25;
	public static final int HEIGHT = 25;
	public static final int MID = WIDTH / 2;

	public enum Theme {
		CRIMSON("Crimson Rift", "รอยแยกสีชาด (Crimson Rift)", 0xFF3355, Assets.Environment.TILES_HALLS, Assets.Environment.WATER_HALLS, Assets.Music.HALLS_TENSE),
		AZURE("Azure Crystal Rift", "รอยแยกผลึกคราม (Azure Crystal Rift)", 0x44CCFF, Assets.Environment.TILES_CAVES_CRYSTAL, Assets.Environment.WATER_CAVES, Assets.Music.CAVES_TENSE),
		GOLDEN("Golden Vault Rift", "รอยแยกคลังทองคำ (Golden Vault Rift)", 0xFFCC33, Assets.Environment.TILES_CITY, Assets.Environment.WATER_CITY, Assets.Music.CITY_TENSE);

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

	public Theme theme = Theme.AZURE;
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
		theme = Random.oneOf(Theme.CRIMSON, Theme.AZURE, Theme.GOLDEN);

		setSize(WIDTH, HEIGHT);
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
		viewDistance = 8;

		return true;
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

		int mobCount = 4 + Math.min(2, Dungeon.depth / 8);
		int champCount = Math.min(mobCount, (Dungeon.depth >= 12 ? 2 : 1) + Math.max(0, Dungeon.labyrinthCycle - 1));

		for (int i = 0; i < mobCount && i < arenaSpots.length; i++) {
			Mob m = instantiateSafeMob(Dungeon.depth + 1);
			if (m == null) continue;
			m.pos = arenaSpots[i];
			if (i < champCount) {
				applyRiftChampion(m, Dungeon.depth);
			}
			m.state = m.WANDERING;
			mobs.add(m);
		}

		// Rift Guardian at North Sanctum
		Mob guardian = instantiateSafeMob(Dungeon.depth + 2);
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

		// Guaranteed higher-tier Monster Essence(s) in the vault
		int essenceDepth = Math.min(24, Dungeon.depth + 2);
		drop(new MonsterEssence(EssenceType.randomForDepth(essenceDepth)), vault);
		if (theme == Theme.AZURE) {
			drop(new MonsterEssence(EssenceType.randomForDepth(Math.min(24, Dungeon.depth + 3))), vault);
		}
		if (Random.Float() < 0.35f) {
			drop(new EssenceExtractor(), vault);
		}

		// High chance for a unique Numbered Item!
		float numberedChance = (theme == Theme.GOLDEN) ? 0.65f : 0.40f;
		if (Random.Float() < numberedChance) {
			NumberedItemType ni = NumberedItemType.rollUnspawnedForDepth(Dungeon.depth + 2, Dungeon.depth >= 10 || theme == Theme.GOLDEN);
			if (ni != null) {
				NumberedItemType.markSpawned(ni);
				drop(new NumberedItem(ni), vault);
			}
		}

		// Crimson Rift combat bonus
		if (theme == Theme.CRIMSON) {
			drop(new PotionOfHealing(), vault);
			drop(new ScrollOfUpgrade(), vault);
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

		// Side alcove supplies
		drop(Generator.random(Generator.Category.POTION), MID * WIDTH + 3);
		drop(Generator.random(Generator.Category.SCROLL), MID * WIDTH + 21);
		drop(Generator.random(Generator.Category.FOOD), MID * WIDTH + MID);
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
		return super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		if (tile == Terrain.ENTRANCE) {
			return ModLang.t(
					"A shimmering tear leading safely back to Floor " + Dungeon.depth + " of the Labyrinth.",
					"รอยแยกมิติเรืองแสงที่นำคุณกลับสู่เขาวงกตชั้น " + Dungeon.depth + " อย่างปลอดภัย");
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
			try {
				theme = Theme.valueOf(bundle.getString(THEME));
			} catch (IllegalArgumentException ignored) {
				theme = Theme.AZURE;
			}
		}
		cleared = bundle.getBoolean(CLEARED);
	}

	// Reusable swirling violet-magenta emitter for Dimensional Rift portals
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
