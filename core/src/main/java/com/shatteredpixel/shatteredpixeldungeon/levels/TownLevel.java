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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownEssenceAltar;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownGuildMaster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownInnkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.TownReturnStone;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;

public class TownLevel extends Level {

	public static final int WIDTH = 31;
	public static final int HEIGHT = 31;
	public static final int MID_X = WIDTH / 2;
	public static final int MID_Y = HEIGHT / 2;

	{
		color1 = 0x4b6636;
		color2 = 0xf2f2f2;
		viewDistance = 12;
	}

	public int gateCell() {
		return MID_Y * width + MID_X;
	}

	public int startCell() {
		return (MID_Y + 2) * width + MID_X;
	}

	public int altarCell() {
		return 12 * width + 25;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.playTracks(CityLevel.CITY_TRACK_LIST, CityLevel.CITY_TRACK_CHANCES, false);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CITY;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CITY;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);
		Arrays.fill(map, Terrain.EMPTY);

		// Outer fortified city walls
		Painter.fill(this, 0, 0, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, HEIGHT - 1, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, 0, 1, HEIGHT, Terrain.WALL);
		Painter.fill(this, WIDTH - 1, 0, 1, HEIGHT, Terrain.WALL);

		// Four decorative corner gardens with water fountains
		paintGarden(2, 2);
		paintGarden(22, 2);
		paintGarden(2, 22);
		paintGarden(22, 22);

		// Four wide paved boulevards meeting at the center
		Painter.fill(this, MID_X - 1, 8, 3, 15, Terrain.EMPTY_SP);
		Painter.fill(this, 8, MID_Y - 1, 15, 3, Terrain.EMPTY_SP);

		// Grand Central Plaza surrounding the Labyrinth Gate
		Painter.fill(this, MID_X - 4, MID_Y - 4, 9, 9, Terrain.EMPTY_DECO);
		Painter.fill(this, MID_X - 3, MID_Y - 3, 7, 7, Terrain.EMPTY_SP);

		// Keep boulevard entrances cleanly paved through the plaza rim
		Painter.fill(this, MID_X - 1, MID_Y - 4, 3, 1, Terrain.EMPTY_SP);
		Painter.fill(this, MID_X - 1, MID_Y + 4, 3, 1, Terrain.EMPTY_SP);
		Painter.fill(this, MID_X - 4, MID_Y - 1, 1, 3, Terrain.EMPTY_SP);
		Painter.fill(this, MID_X + 4, MID_Y - 1, 1, 3, Terrain.EMPTY_SP);

		// Four guardian statues framing the central plaza
		map[(MID_Y - 3) * WIDTH + (MID_X - 3)] = Terrain.STATUE_SP;
		map[(MID_Y - 3) * WIDTH + (MID_X + 3)] = Terrain.STATUE_SP;
		map[(MID_Y + 3) * WIDTH + (MID_X - 3)] = Terrain.STATUE_SP;
		map[(MID_Y + 3) * WIDTH + (MID_X + 3)] = Terrain.STATUE_SP;

		// North Building: Explorers' Guild Hall (x: 10..20, y: 2..8)
		paintBuilding(10, 2, 11, 7, MID_X, 8);
		Painter.fill(this, 11, 3, 9, 1, Terrain.BOOKSHELF);
		map[3 * WIDTH + MID_X] = Terrain.PEDESTAL;
		map[2 * WIDTH + 12] = Terrain.WALL_DECO;
		map[2 * WIDTH + 18] = Terrain.WALL_DECO;

		// West Building: Rafdonia Market (x: 2..8, y: 10..20)
		paintBuilding(2, 10, 7, 11, 8, MID_Y);
		map[10 * WIDTH + 4] = Terrain.WALL_DECO;
		map[10 * WIDTH + 6] = Terrain.WALL_DECO;

		// East Building: Alchemy Workshop & Storage (x: 22..28, y: 10..20)
		paintBuilding(22, 10, 7, 11, 22, MID_Y);
		map[MID_Y * WIDTH + 26] = Terrain.ALCHEMY;
		map[11 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[12 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[18 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[19 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[12 * WIDTH + 25] = Terrain.PEDESTAL;
		map[18 * WIDTH + 25] = Terrain.PEDESTAL;
		map[10 * WIDTH + 24] = Terrain.WALL_DECO;
		map[10 * WIDTH + 26] = Terrain.WALL_DECO;

		// South Building: The Barbarian's Rest Inn (x: 10..20, y: 22..28)
		paintBuilding(10, 22, 11, 7, MID_X, 22);
		map[24 * WIDTH + 12] = Terrain.PEDESTAL;
		map[24 * WIDTH + 18] = Terrain.PEDESTAL;
		map[26 * WIDTH + 12] = Terrain.PEDESTAL;
		map[26 * WIDTH + 18] = Terrain.PEDESTAL;
		map[22 * WIDTH + 12] = Terrain.WALL_DECO;
		map[22 * WIDTH + 18] = Terrain.WALL_DECO;

		// Exact Center: The Labyrinth Gate (leads down to Depth 1)
		int gate = gateCell();
		map[gate] = Terrain.EXIT;
		LevelTransition labyrinthGate = new LevelTransition(
				this,
				gate,
				LevelTransition.Type.REGULAR_EXIT,
				1,
				0,
				LevelTransition.Type.SURFACE
		);
		transitions.add(labyrinthGate);

		feeling = Feeling.NONE;
		viewDistance = 12;

		// Reveal the whole town map so the player sees the city layout immediately
		Arrays.fill(mapped, true);

		return true;
	}

	private void paintBuilding(int x, int y, int w, int h, int doorX, int doorY) {
		Painter.fill(this, x, y, w, h, Terrain.WALL);
		Painter.fill(this, x + 1, y + 1, w - 2, h - 2, Terrain.EMPTY_SP);
		map[doorY * WIDTH + doorX] = Terrain.DOOR;
	}

	private void paintGarden(int x, int y) {
		Painter.fill(this, x, y, 7, 7, Terrain.GRASS);
		Painter.fill(this, x + 2, y + 2, 3, 3, Terrain.WATER);
		map[(y + 3) * WIDTH + (x + 3)] = Terrain.STATUE;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		TownGuildMaster guildMaster = new TownGuildMaster();
		guildMaster.pos = 4 * WIDTH + MID_X;
		mobs.add(guildMaster);

		TownShopkeeper shopkeeper = new TownShopkeeper();
		shopkeeper.pos = MID_Y * WIDTH + 4;
		mobs.add(shopkeeper);

		TownInnkeeper innkeeper = new TownInnkeeper();
		innkeeper.pos = 26 * WIDTH + MID_X;
		mobs.add(innkeeper);

		TownEssenceAltar altar = new TownEssenceAltar();
		altar.pos = altarCell();
		mobs.add(altar);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ensureEssenceAltar();
	}

	private void ensureEssenceAltar() {
		for (Mob m : mobs) {
			if (m instanceof TownEssenceAltar) {
				return;
			}
		}
		TownEssenceAltar altar = new TownEssenceAltar();
		altar.pos = altarCell();
		mobs.add(altar);
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		restockMarket();
	}

	public void restockMarket() {
		placeShopItemIfEmpty(new PotionOfHealing(), 5, 12);
		placeShopItemIfEmpty(new PotionOfHealing(), 6, 12);
		placeShopItemIfEmpty(new SmallRation(), 5, 13);
		placeShopItemIfEmpty(new SmallRation(), 6, 13);
		placeShopItemIfEmpty(new ScrollOfIdentify(), 5, 17);
		placeShopItemIfEmpty(new ScrollOfRemoveCurse(), 6, 17);
		placeShopItemIfEmpty(new Torch(), 5, 18);
		placeShopItemIfEmpty(new StoneOfAugmentation(), 6, 18);
		placeShopItemIfEmpty(new Ankh(), 3, 13);
		placeShopItemIfEmpty(new TownReturnStone(), 3, 14);
		placeShopItemIfEmpty(new TownReturnStone(), 3, 16);
		placeShopItemIfEmpty(new ScrollOfMagicMapping(), 3, 17);
		placeShopItemIfEmpty(new EssenceExtractor(), 3, 18);

		// Explorer Rank specialty market stock
		GuildProgression.ExplorerRank rank = GuildProgression.rank();
		if (rank.ordinal() >= GuildProgression.ExplorerRank.E.ordinal()) {
			placeShopItemIfEmpty(new PotionOfHealing(), 4, 12);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.D.ordinal()) {
			placeShopItemIfEmpty(new PotionOfExperience(), 4, 13);
			placeShopItemIfEmpty(new ScrollOfUpgrade(), 4, 17);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.B.ordinal()) {
			placeShopItemIfEmpty(new ScrollOfTransmutation(), 4, 18);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.A.ordinal()) {
			placeShopItemIfEmpty(new PotionOfStrength(), 3, 12);
		}
	}

	private void placeShopItemIfEmpty(Item item, int x, int y) {
		int cell = y * WIDTH + x;
		if (heaps.get(cell) == null) {
			Heap h = drop(item, cell);
			h.type = Heap.Type.FOR_SALE;
			if (h.sprite != null) {
				h.sprite.view(h).place(cell);
			}
		}
	}

	@Override
	public int randomRespawnCell(Char ch) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8) {
			int cell = startCell() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])) {
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? startCell() : Random.element(candidates);
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.EXIT:
				return ModLang.t("Labyrinth Gate", "ประตูเขาวงกต");
			case Terrain.WATER:
				return Messages.get(CityLevel.class, "water_name");
			case Terrain.HIGH_GRASS:
				return Messages.get(CityLevel.class, "high_grass_name");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CityLevel.class, "region_deco_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.EXIT:
				return ModLang.t(
						"The massive portal at the heart of Rafdonia leading down into Floor 1 of the Labyrinth. Step inside when you are prepared to begin your expedition.",
						"ประตูมิติขนาดมหึมาใจกลางเมืองราฟโดเนียที่เชื่อมลงสู่เขาวงกตชั้น 1 ก้าวเข้าไปเมื่อคุณเตรียมพร้อมออกสำรวจแล้ว");
			case Terrain.BOOKSHELF:
				return Messages.get(CityLevel.class, "bookshelf_desc");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return Messages.get(CityLevel.class, "region_deco_desc");
			default:
				return super.tileDesc(tile);
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		CityLevel.addCityVisuals(this, visuals);
		visuals.add(new LabyrinthGateAura(gateCell()));
		visuals.add(new RiftLevel.RiftPortalEmitter(altarCell(), 0xFFCC44));
		return visuals;
	}

	public static class LabyrinthGateAura extends Emitter {

		private int pos;

		private static final Emitter.Factory FACTORY = new Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				GateSpark p = (GateSpark) emitter.recycle(GateSpark.class);
				p.reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public LabyrinthGateAura(int pos) {
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 5, p.y - 5, 10, 10);
			pour(FACTORY, 0.12f);
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class GateSpark extends PixelParticle {

		public GateSpark() {
			super();
			color(0xA066FF);
			lifespan = 0.8f;
			acc.set(0, -25);
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = Random.Float(1.5f, 3f);
			speed.set(Random.Float(-8, 8), Random.Float(-16, -4));
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p > 0.7f ? (1f - p) / 0.3f : p / 0.7f;
		}
	}
}
