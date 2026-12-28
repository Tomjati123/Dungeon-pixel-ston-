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
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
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

/**
 * Rafdonia: Open-Air Sunlit Fantasy Town Hub (depth = 0).
 * Designed with bright outdoor daylight (full-town FOV), sunlit cobblestone streets,
 * lush green meadow parks, sparkling blue town canals with oak footbridges,
 * an open-air Market Square, Explorers' Guild Hall, Alchemy Cottage & Essence Altar,
 * and The Barbarian's Rest Tavern surrounding the central Labyrinth Gate.
 */
public class TownLevel extends Level {

	public static final int WIDTH = 31;
	public static final int HEIGHT = 31;
	public static final int MID_X = WIDTH / 2;
	public static final int MID_Y = HEIGHT / 2;

	private static final String[] TOWN_MUSIC_LIST = new String[]{
			Assets.Music.THEME_1, Assets.Music.THEME_2
	};
	private static final float[] TOWN_MUSIC_CHANCES = new float[]{1, 1};

	{
		color1 = 0x5ca641;
		color2 = 0xf5e8c8;
		viewDistance = 20;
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
		Music.INSTANCE.playTracks(TOWN_MUSIC_LIST, TOWN_MUSIC_CHANCES, false);
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_TOWN;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_TOWN;
	}

	@Override
	public void updateFieldOfView(Char c, boolean[] fieldOfView) {
		if (c == Dungeon.hero && fieldOfView != null) {
			// Bright open-air daylight across the entire town (no dark dungeon shadows!)
			Arrays.fill(fieldOfView, true);
			if (visited != null) Arrays.fill(visited, true);
			if (mapped != null) Arrays.fill(mapped, true);
			return;
		}
		super.updateFieldOfView(c, fieldOfView);
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		// 1. Lush sunlit green outdoor meadow as the base of Rafdonia
		Arrays.fill(map, Terrain.GRASS);

		// Outer fortified sunlit limestone city walls
		Painter.fill(this, 0, 0, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, HEIGHT - 1, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, 0, 1, HEIGHT, Terrain.WALL);
		Painter.fill(this, WIDTH - 1, 0, 1, HEIGHT, Terrain.WALL);

		// Decorative flowering hedges along the outer greenbelt edges
		for (int x = 2; x < WIDTH - 2; x += 2) {
			map[1 * WIDTH + x] = Terrain.HIGH_GRASS;
			map[(HEIGHT - 2) * WIDTH + x] = Terrain.HIGH_GRASS;
		}
		for (int y = 2; y < HEIGHT - 2; y += 2) {
			map[y * WIDTH + 1] = Terrain.HIGH_GRASS;
			map[y * WIDTH + (WIDTH - 2)] = Terrain.HIGH_GRASS;
		}

		// 2. Sparkling Blue Town Canals & Corner Park Ponds
		// North-West Park Duck Pond
		Painter.fill(this, 3, 3, 4, 3, Terrain.WATER);
		map[4 * WIDTH + 5] = Terrain.STATUE;

		// South-West & South-East Scenic Canals
		Painter.fill(this, 2, 20, 8, 2, Terrain.WATER);
		Painter.fill(this, 21, 20, 8, 2, Terrain.WATER);

		// Warm Oak Wooden Footbridges crossing the canals
		Painter.fill(this, 5, 20, 2, 2, Terrain.EMPTY_SP);
		Painter.fill(this, 24, 20, 2, 2, Terrain.EMPTY_SP);

		// 3. Sunlit Cobblestone Streets, Promenade & Grand Town Square
		// Outer walkable cobblestone ring road around the town districts
		Painter.fill(this, 9, 8, 13, 2, Terrain.EMPTY);
		Painter.fill(this, 9, 20, 13, 2, Terrain.EMPTY);
		Painter.fill(this, 9, 8, 2, 14, Terrain.EMPTY);
		Painter.fill(this, 20, 8, 2, 14, Terrain.EMPTY);

		// Wide Cobblestone Boulevards connecting the 4 districts to Central Square
		Painter.fill(this, MID_X - 1, 7, 3, 16, Terrain.EMPTY);
		Painter.fill(this, 6, MID_Y - 1, 18, 3, Terrain.EMPTY);

		// Grand Central Town Square (x: 11..19, y: 11..19)
		Painter.fill(this, MID_X - 4, MID_Y - 4, 9, 9, Terrain.EMPTY);
		Painter.fill(this, MID_X - 3, MID_Y - 3, 7, 7, Terrain.EMPTY_DECO);
		// Ceremonial warm timber/stone inner dais around the Labyrinth Gate
		Painter.fill(this, MID_X - 2, MID_Y - 2, 5, 5, Terrain.EMPTY_SP);

		// Four classical town statues & plaza greenery framing the square
		map[(MID_Y - 3) * WIDTH + (MID_X - 3)] = Terrain.STATUE_SP;
		map[(MID_Y - 3) * WIDTH + (MID_X + 3)] = Terrain.STATUE_SP;
		map[(MID_Y + 3) * WIDTH + (MID_X - 3)] = Terrain.STATUE_SP;
		map[(MID_Y + 3) * WIDTH + (MID_X + 3)] = Terrain.STATUE_SP;

		// 4. North District: Explorers' Guild Hall (x: 10..20, y: 2..7) - Open Grand Archway
		paintOpenBuilding(10, 2, 11, 6);
		// Wide 3-tile welcoming archway facing south into the sunlit square
		Painter.fill(this, MID_X - 1, 7, 3, 1, Terrain.EMPTY_SP);
		Painter.fill(this, 11, 3, 9, 1, Terrain.BOOKSHELF);
		map[3 * WIDTH + MID_X] = Terrain.PEDESTAL;
		map[2 * WIDTH + 12] = Terrain.WALL_DECO;
		map[2 * WIDTH + 18] = Terrain.WALL_DECO;
		map[7 * WIDTH + 13] = Terrain.STATUE;
		map[7 * WIDTH + 17] = Terrain.STATUE;

		// Guild Hall furnishings (leaving center archway & Guild Master clear)
		map[4 * WIDTH + 11] = Terrain.REGION_DECO;
		map[4 * WIDTH + 19] = Terrain.REGION_DECO;
		map[5 * WIDTH + 12] = Terrain.PEDESTAL;
		map[5 * WIDTH + 18] = Terrain.PEDESTAL;
		map[6 * WIDTH + 12] = Terrain.EMBERS;
		map[6 * WIDTH + 18] = Terrain.EMBERS;

		// Plaza approach lantern braziers (4 corners outside the central dais)
		map[10 * WIDTH + 13] = Terrain.EMBERS;
		map[10 * WIDTH + 17] = Terrain.EMBERS;
		map[20 * WIDTH + 13] = Terrain.EMBERS;
		map[20 * WIDTH + 17] = Terrain.EMBERS;

		// 5. West District: Rafdonia Open-Air Market Square (x: 2..9, y: 10..18)
		// Open outdoor cobbled market courtyard (NO dungeon walls trapping the shop!)
		Painter.fill(this, 3, 11, 7, 8, Terrain.EMPTY);
		// Timber market stall platform & back awning wall on the west
		Painter.fill(this, 2, 12, 1, 7, Terrain.WALL);
		Painter.fill(this, 3, 12, 4, 1, Terrain.WALL);
		Painter.fill(this, 3, 18, 4, 1, Terrain.WALL);
		Painter.fill(this, 3, 13, 4, 5, Terrain.EMPTY_SP);
		// Merchant stall shelves, counter pedestal, market barrels & cozy street lanterns
		map[13 * WIDTH + 3] = Terrain.BOOKSHELF;
		map[17 * WIDTH + 3] = Terrain.BOOKSHELF;
		map[13 * WIDTH + 4] = Terrain.REGION_DECO;
		map[17 * WIDTH + 4] = Terrain.REGION_DECO;
		map[MID_Y * WIDTH + 6] = Terrain.PEDESTAL;
		map[12 * WIDTH + 7] = Terrain.EMBERS;
		map[18 * WIDTH + 7] = Terrain.EMBERS;

		// 6. East District: Alchemy Cottage, Storage Yard & Essence Sanctuary (x: 22..28, y: 10..18)
		// Outdoor paved storage courtyard in front of the cottage
		Painter.fill(this, 21, 11, 2, 8, Terrain.EMPTY);
		paintOpenBuilding(23, 10, 6, 9);
		// Wide 3-tile welcoming entrance opening onto the courtyard
		Painter.fill(this, 23, MID_Y - 1, 1, 3, Terrain.EMPTY_SP);
		map[MID_Y * WIDTH + 26] = Terrain.ALCHEMY;
		map[11 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[12 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[16 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[17 * WIDTH + 27] = Terrain.BOOKSHELF;
		map[12 * WIDTH + 25] = Terrain.PEDESTAL;
		map[17 * WIDTH + 25] = Terrain.PEDESTAL;
		map[10 * WIDTH + 25] = Terrain.WALL_DECO;
		map[10 * WIDTH + 27] = Terrain.WALL_DECO;

		// 7. South District: The Barbarian's Rest Tavern (x: 10..20, y: 22..28)
		paintOpenBuilding(10, 22, 11, 7);
		// Wide 3-tile inviting tavern entrance facing north onto the square
		Painter.fill(this, MID_X - 1, 22, 3, 1, Terrain.EMPTY_SP);
		// Cozy wooden tables, tavern hearths & ale barrels
		map[24 * WIDTH + 12] = Terrain.PEDESTAL;
		map[24 * WIDTH + 13] = Terrain.PEDESTAL;
		map[24 * WIDTH + 17] = Terrain.PEDESTAL;
		map[24 * WIDTH + 18] = Terrain.PEDESTAL;
		map[26 * WIDTH + 12] = Terrain.EMBERS;
		map[26 * WIDTH + 18] = Terrain.EMBERS;
		map[23 * WIDTH + 11] = Terrain.REGION_DECO;
		map[23 * WIDTH + 19] = Terrain.REGION_DECO;
		map[27 * WIDTH + 11] = Terrain.REGION_DECO;
		map[27 * WIDTH + 19] = Terrain.REGION_DECO;
		map[22 * WIDTH + 12] = Terrain.WALL_DECO;
		map[22 * WIDTH + 18] = Terrain.WALL_DECO;

		// 8. Neighborhood Outdoor Corners (Parks & Barbarian Sparring Yard)
		// North-East Open-Air Training Yard (x: 23..28, y: 3..8)
		Painter.fill(this, 23, 3, 5, 5, Terrain.EMPTY);
		map[4 * WIDTH + 24] = Terrain.BARRICADE;
		map[4 * WIDTH + 25] = Terrain.BARRICADE;
		map[4 * WIDTH + 26] = Terrain.STATUE;
		map[3 * WIDTH + 23] = Terrain.REGION_DECO;
		map[3 * WIDTH + 27] = Terrain.REGION_DECO;
		map[6 * WIDTH + 25] = Terrain.EMBERS;
		// Path from NE Training Yard to East Courtyard
		Painter.fill(this, 21, 5, 2, 6, Terrain.EMPTY);

		// North-West Park Walkways around the duck pond (connected cleanly to north ring road)
		Painter.fill(this, 5, 6, 2, 5, Terrain.EMPTY);
		Painter.fill(this, 7, 4, 3, 2, Terrain.EMPTY);
		Painter.fill(this, 9, 4, 2, 4, Terrain.EMPTY);
		map[2 * WIDTH + 2] = Terrain.HIGH_GRASS;
		map[2 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[6 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[7 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[7 * WIDTH + 4] = Terrain.HIGH_GRASS;
		map[8 * WIDTH + 2] = Terrain.HIGH_GRASS;
		map[8 * WIDTH + 4] = Terrain.HIGH_GRASS;

		// South-West Riverside Park & Garden (x: 3..8, y: 23..28)
		Painter.fill(this, 5, 22, 2, 5, Terrain.EMPTY);
		map[23 * WIDTH + 2] = Terrain.HIGH_GRASS;
		map[24 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[25 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[26 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 7] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 8] = Terrain.HIGH_GRASS;
		map[24 * WIDTH + 8] = Terrain.REGION_DECO;
		map[25 * WIDTH + 7] = Terrain.STATUE;
		map[27 * WIDTH + 5] = Terrain.EMBERS;

		// South-East Fountain Park (fixed walkway so water no longer floods path)
		Painter.fill(this, 23, 22, 2, 5, Terrain.EMPTY);
		Painter.fill(this, 25, 24, 3, 3, Terrain.WATER);
		map[25 * WIDTH + 26] = Terrain.STATUE;
		map[23 * WIDTH + 22] = Terrain.HIGH_GRASS;
		map[23 * WIDTH + 27] = Terrain.HIGH_GRASS;
		map[23 * WIDTH + 28] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 23] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 24] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 27] = Terrain.HIGH_GRASS;
		map[27 * WIDTH + 28] = Terrain.HIGH_GRASS;

		// Subtle sunlit cobblestone wear on open streets
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(6) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		// 9. Exact Center: The Labyrinth Gate (leads down to Depth 1)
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
		viewDistance = 20;

		// Reveal the whole sunlit town immediately
		Arrays.fill(mapped, true);
		Arrays.fill(visited, true);

		return true;
	}

	private void paintOpenBuilding(int x, int y, int w, int h) {
		Painter.fill(this, x, y, w, h, Terrain.WALL);
		Painter.fill(this, x + 1, y + 1, w - 2, h - 2, Terrain.EMPTY_SP);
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
		shopkeeper.pos = MID_Y * WIDTH + 5;
		shopkeeper.restockInventory();
		mobs.add(shopkeeper);

		TownInnkeeper innkeeper = new TownInnkeeper();
		innkeeper.pos = 25 * WIDTH + MID_X;
		mobs.add(innkeeper);

		TownEssenceAltar altar = new TownEssenceAltar();
		altar.pos = altarCell();
		mobs.add(altar);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		viewDistance = 20;
		ensureEssenceAltar();
		migrateLegacyShopHeaps();
	}

	private void ensureEssenceAltar() {
		for (Mob m : mobs) {
			if (m instanceof TownEssenceAltar) {
				return;
			}
		}
		int cell = altarCell();
		if (cell >= 0 && cell < length() && map[cell] != Terrain.WALL && Actor.findChar(cell) == null) {
			TownEssenceAltar altar = new TownEssenceAltar();
			altar.pos = cell;
			mobs.add(altar);
		}
	}

	/**
	 * Removes legacy FOR_SALE floor heaps from older saves now that Rafdonia Merchant
	 * uses an interactive Buy/Sell shop window.
	 */
	private void migrateLegacyShopHeaps() {
		ArrayList<Heap> legacy = new ArrayList<>();
		for (Heap h : heaps.valueList()) {
			if (h.type == Heap.Type.FOR_SALE) {
				legacy.add(h);
			}
		}
		for (Heap h : legacy) {
			h.destroy();
		}
		for (Mob m : mobs) {
			if (m instanceof TownShopkeeper) {
				((TownShopkeeper) m).ensureStockInitialized();
			}
		}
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
		for (Mob m : mobs) {
			if (m instanceof TownShopkeeper) {
				((TownShopkeeper) m).restockInventory();
				return;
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
				return ModLang.t("Rafdonia Canal", "ลำคลองเมืองราฟโดเนีย");
			case Terrain.GRASS:
				return ModLang.t("Town Lawn", "สนามหญ้าในเมือง");
			case Terrain.HIGH_GRASS:
				return ModLang.t("Flowering Hedge", "พุ่มไม้ดอกในสวน");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return ModLang.t("Merchant Barrel", "ถังไม้สินค้า");
			case Terrain.EMPTY_SP:
				return ModLang.t("Timber Floor & Plaza", "พื้นไม้และลานพิธีเมืองราฟโดเนีย");
			case Terrain.PEDESTAL:
				return ModLang.t("Town Counter / Table", "เคาน์เตอร์ / โต๊ะไม้");
			case Terrain.EMBERS:
				return ModLang.t("Lit Brazier / Hearth", "เตาผิงและกองไฟให้แสงสว่าง");
			case Terrain.BARRICADE:
				return ModLang.t("Training Dummy", "หุ่นฝึกซ้อมของนักสำรวจ");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return ModLang.t("Rafdonia Statue", "รูปปั้นประดับเมืองราฟโดเนีย");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.EXIT:
				return ModLang.t(
						"The massive portal at the heart of Rafdonia's sunlit plaza leading down into Floor 1 of the Labyrinth. Step inside when you are prepared to begin your expedition.",
						"ประตูมิติขนาดมหึมากลางจัตุรัสเมืองราฟโดเนียที่เชื่อมลงสู่เขาวงกตชั้น 1 ก้าวเข้าไปเมื่อคุณเตรียมพร้อมออกสำรวจแล้ว");
			case Terrain.WATER:
				return ModLang.t(
						"Clear blue water flowing gently through Rafdonia's town canals and park fountains.",
						"สายน้ำสีฟ้าใสที่ไหลเอื่อยผ่านลำคลองและน้ำพุในสวนสาธารณะเมืองราฟโดเนีย");
			case Terrain.GRASS:
				return ModLang.t(
						"Fresh sunlit grass carpeting the parks and avenues of Rafdonia.",
						"ผืนหญ้าเขียวขจีต้องแสงแดดที่ปูลาดทั่วสวนและริมถนนเมืองราฟโดเนีย");
			case Terrain.HIGH_GRASS:
				return ModLang.t(
						"Trimmed ornamental hedges and flower bushes lining Rafdonia's city gardens.",
						"พุ่มไม้ดอกที่ได้รับการดูแลอย่างดีเรียงรายตามสวนสาธารณะของเมืองราฟโดเนีย");
			case Terrain.REGION_DECO:
			case Terrain.REGION_DECO_ALT:
				return ModLang.t(
						"Sturdy oak barrels filled with market provisions and tavern ale.",
						"ถังไม้โอ๊คที่บรรจุเสบียงตลาดและเอลชั้นดีของโรงเตี๊ยม");
			case Terrain.EMPTY_SP:
				return ModLang.t(
						"Warm polished oak planks and ceremonial stone tiles across Rafdonia's buildings, bridges, and gate dais.",
						"พื้นไม้โอ๊คขัดเงาและหินลานพิธีที่ปูตามอาคาร สะพานข้ามคลอง และแท่นประตูเขาวงกต");
			case Terrain.PEDESTAL:
				return ModLang.t(
						"A sturdy wooden table or counter used by Rafdonia's merchants, guild officers, and tavern guests.",
						"โต๊ะหรือเคาน์เตอร์ไม้เนื้อแข็งสำหรับวางแผนภารกิจ ค้าขาย และนั่งพักในโรงเตี๊ยม");
			case Terrain.EMBERS:
				return ModLang.t(
						"A warm burning brazier or camp hearth illuminating Rafdonia's lively streets and halls.",
						"เตาผิงและกองไฟที่ลุกโชติช่วงอบอุ่น คอยให้แสงสว่างทั่วท้องถนนและอาคารเมืองราฟโดเนีย");
			case Terrain.BARRICADE:
				return ModLang.t(
						"A battered wooden sparring dummy used by barbarians and rookies before entering the Labyrinth.",
						"หุ่นไม้ฝึกซ้อมที่เต็มไปด้วยรอยฟัน ไว้ให้นักสำรวจและคนเถื่อนวอร์มมือก่อนลงเขาวงกต");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return ModLang.t(
						"A weathered monument honoring explorers who survived the depths of the Labyrinth.",
						"รูปปั้นอนุสรณ์เพื่อเป็นเกียรติแก่เหล่านักสำรวจที่รอดชีวิตกลับมาจากเขาวงกต");
			default:
				return super.tileDesc(tile);
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		visuals.add(new LabyrinthGateAura(gateCell()));
		visuals.add(new RiftLevel.RiftPortalEmitter(altarCell(), 0xFFCC44));
		visuals.add(new RiftLevel.RiftPortalEmitter(MID_Y * WIDTH + 26, 0x66EECC));
		// Warm living flames on every brazier, tavern hearth, and camp fire in Rafdonia
		int[] flameCells = new int[]{
				12 * WIDTH + 7, 18 * WIDTH + 7,
				6 * WIDTH + 12, 6 * WIDTH + 18,
				26 * WIDTH + 12, 26 * WIDTH + 18,
				6 * WIDTH + 25, 27 * WIDTH + 5,
				10 * WIDTH + 13, 10 * WIDTH + 17,
				20 * WIDTH + 13, 20 * WIDTH + 17
		};
		for (int cell : flameCells) {
			visuals.add(new HearthFlameEmitter(cell));
		}
		// Sparkles on outdoor park ponds, fountain & canals
		int[] waterCells = new int[]{
				4 * WIDTH + 4, 25 * WIDTH + 26, 20 * WIDTH + 5, 20 * WIDTH + 24
		};
		for (int cell : waterCells) {
			visuals.add(new WaterSparkleEmitter(cell));
		}
		// Gentle sunlit breeze motes floating over the outdoor parks & plaza
		visuals.add(new SunlitBreezeEmitter(4 * WIDTH + 5));
		visuals.add(new SunlitBreezeEmitter(25 * WIDTH + 26));
		visuals.add(new SunlitBreezeEmitter(MID_Y * WIDTH + 7));
		visuals.add(new SunlitBreezeEmitter(12 * WIDTH + MID_X));
		return visuals;
	}

	public static class HearthFlameEmitter extends Emitter {

		private int pos;

		private static final Emitter.Factory FACTORY = new Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				FlameMote p = (FlameMote) emitter.recycle(FlameMote.class);
				p.reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public HearthFlameEmitter(int pos) {
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 4, p.y - 3, 8, 5);
			pour(FACTORY, 0.18f);
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class FlameMote extends PixelParticle {
		public FlameMote() {
			super();
			color(Random.Int(2) == 0 ? 0xFF9933 : 0xFFDD55);
			am = 0.85f;
			lifespan = 0.55f;
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			speed.set(Random.Float(-6, 6), Random.Float(-22, -10));
			size(Random.Float(1.4f, 2.6f));
		}

		@Override
		public void update() {
			super.update();
			float ratio = left / lifespan;
			am = ratio * 0.85f;
			size(1.0f + ratio * 1.6f);
		}
	}

	public static class WaterSparkleEmitter extends Emitter {

		private int pos;

		private static final Emitter.Factory FACTORY = new Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				SparkleMote p = (SparkleMote) emitter.recycle(SparkleMote.class);
				p.reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public WaterSparkleEmitter(int pos) {
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 10, p.y - 10, 20, 20);
			pour(FACTORY, 0.45f);
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class SparkleMote extends PixelParticle {
		public SparkleMote() {
			super();
			color(0xCCEEFF);
			am = 0.7f;
			lifespan = 0.8f;
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			speed.set(Random.Float(-3, 3), Random.Float(-3, 3));
			size(1.2f);
		}

		@Override
		public void update() {
			super.update();
			am = (float) Math.sin((left / lifespan) * Math.PI) * 0.75f;
		}
	}

	public static class SunlitBreezeEmitter extends Emitter {

		private int pos;

		private static final Emitter.Factory FACTORY = new Factory() {
			@Override
			public void emit(Emitter emitter, int index, float x, float y) {
				SunMote p = (SunMote) emitter.recycle(SunMote.class);
				p.reset(x, y);
			}

			@Override
			public boolean lightMode() {
				return true;
			}
		};

		public SunlitBreezeEmitter(int pos) {
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileCenterToWorld(pos);
			pos(p.x - 24, p.y - 24, 48, 48);
			pour(FACTORY, 0.35f);
		}

		@Override
		public void update() {
			if (visible = (Dungeon.level != null && pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}

	public static class SunMote extends PixelParticle {

		public SunMote() {
			super();
			color(0xFFF3B0);
			lifespan = 2.2f;
		}

		public void reset(float x, float y) {
			revive();
			this.x = x;
			this.y = y;
			left = lifespan;
			size = Random.Float(1.0f, 2.2f);
			speed.set(Random.Float(3f, 8f), Random.Float(-4f, 2f));
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = (p > 0.5f ? (1f - p) : p) * 1.1f;
		}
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
