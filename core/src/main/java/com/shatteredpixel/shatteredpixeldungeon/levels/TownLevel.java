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
import com.shatteredpixel.shatteredpixeldungeon.tiles.CustomTilemap;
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
 * Wide fortified castle town layout featuring a northern cliffside Labyrinth Gate
 * flanked by runic pillars, a central Fountain Plaza with cross cobblestone boulevards,
 * NW Barbarian's Rest Tavern, West Explorers' Guild Forge, SW Alchemy Cottage & Essence Altar,
 * open-air Market Stalls, a cozy Campfire & Bounty Board square, village cottages with gardens,
 * a cascading waterfall & eastern river crossed by an oak bridge, and a twin-tower South Gatehouse.
 */
public class TownLevel extends Level {

	public static final int WIDTH = 39;
	public static final int HEIGHT = 27;
	public static final int MID_X = 18;
	public static final int MID_Y = 13;

	private static final String[] TOWN_MUSIC_LIST = new String[]{
			Assets.Music.THEME_1, Assets.Music.THEME_2
	};
	private static final float[] TOWN_MUSIC_CHANCES = new float[]{1, 1};

	{
		color1 = 0x5ca641;
		color2 = 0xf5e8c8;
		viewDistance = 24;
	}

	public int gateCell() {
		return 3 * width + MID_X;
	}

	public int startCell() {
		return 19 * width + MID_X;
	}

	public int altarCell() {
		return 19 * width + 8;
	}

	public int alchemyCell() {
		return 19 * width + 6;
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

		// 1. Lush sunlit green outdoor meadow as the base of Rafdonia & surrounding forest
		Arrays.fill(map, Terrain.GRASS);

		// Outer map boundary walls (invisible/edge cliffs enclosing the valley)
		Painter.fill(this, 0, 0, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, HEIGHT - 1, WIDTH, 1, Terrain.WALL);
		Painter.fill(this, 0, 0, 1, HEIGHT, Terrain.WALL);
		Painter.fill(this, WIDTH - 1, 0, 1, HEIGHT, Terrain.WALL);

		// Outer forest greenery (west belt, south belt, east shore beyond river)
		for (int y = 2; y < HEIGHT - 2; y += 2) {
			map[y * WIDTH + 1] = Terrain.HIGH_GRASS;
			map[y * WIDTH + (WIDTH - 2)] = Terrain.HIGH_GRASS;
			if (y % 4 == 0) {
				map[y * WIDTH + (WIDTH - 3)] = Terrain.HIGH_GRASS;
			}
		}
		for (int x = 2; x < WIDTH - 2; x += 3) {
			if (x < 16 || x > 20) {
				map[24 * WIDTH + x] = Terrain.HIGH_GRASS;
				map[25 * WIDTH + x] = Terrain.HIGH_GRASS;
			}
		}

		// 2. Fortified Castle Walls & Corner Watchtowers (West, North-West, South)
		// West fortress wall
		Painter.fill(this, 2, 2, 1, 22, Terrain.WALL);
		// North-west fortress wall stopping at the northern cliff terrace
		Painter.fill(this, 2, 2, 11, 1, Terrain.WALL);
		// South fortress wall from SW tower to SE riverbank tower
		Painter.fill(this, 2, 23, 29, 1, Terrain.WALL);
		// Watchtowers (NW, Mid-West, SW, SE, NW-End)
		Painter.fill(this, 2, 1, 2, 2, Terrain.WALL);
		Painter.fill(this, 12, 1, 2, 2, Terrain.WALL);
		Painter.fill(this, 1, 12, 2, 2, Terrain.WALL);
		Painter.fill(this, 2, 22, 2, 2, Terrain.WALL);
		Painter.fill(this, 29, 22, 2, 2, Terrain.WALL);

		// Twin-Tower South Main Gatehouse (x: 15..21, y: 22..24)
		Painter.fill(this, 15, 22, 2, 3, Terrain.WALL);
		Painter.fill(this, 20, 22, 2, 3, Terrain.WALL);
		// Open gate archway & south dirt road leading out into the forest
		Painter.fill(this, 17, 22, 3, 4, Terrain.EMPTY);
		Painter.fill(this, 17, 23, 3, 1, Terrain.EMPTY_SP);
		map[21 * WIDTH + 16] = Terrain.EMBERS;
		map[21 * WIDTH + 20] = Terrain.EMBERS;

		// 3. Eastern Cliff Waterfall, Sparkling River & Oak Wooden Bridge
		// Northern rocky cliff wall (both sides of the Labyrinth Gate and behind waterfall)
		Painter.fill(this, 13, 1, 3, 2, Terrain.WALL);
		Painter.fill(this, 21, 1, 11, 2, Terrain.WALL);
		Painter.fill(this, 32, 1, 3, 1, Terrain.WALL);
		// Sparkling blue river running north-to-south on the right side of Rafdonia
		Painter.fill(this, 32, 2, 3, 24, Terrain.WATER);
		// Waterfall cascade accents at the top of the river
		map[2 * WIDTH + 32] = Terrain.STATUE_SP;
		map[2 * WIDTH + 34] = Terrain.STATUE_SP;
		// Wide Oak Wooden Bridge crossing the river on the east road
		Painter.fill(this, 31, 12, 5, 3, Terrain.EMPTY_SP);
		// Eastern forest trail extending east from the bridge
		Painter.fill(this, 36, 13, 2, 2, Terrain.EMPTY);
		map[12 * WIDTH + 35] = Terrain.HIGH_GRASS;
		map[14 * WIDTH + 35] = Terrain.HIGH_GRASS;
		map[11 * WIDTH + 36] = Terrain.HIGH_GRASS;
		map[15 * WIDTH + 36] = Terrain.HIGH_GRASS;

		// 4. Top Center: Northern Cliffside Labyrinth Gate Terrace
		Painter.fill(this, 16, 1, 5, 2, Terrain.WALL);
		// Raised stone ceremony terrace
		Painter.fill(this, 15, 3, 7, 4, Terrain.EMPTY_SP);
		// Runic stone pillars flanking the glowing Labyrinth Gate
		map[3 * WIDTH + 16] = Terrain.STATUE_SP;
		map[3 * WIDTH + 20] = Terrain.STATUE_SP;
		map[2 * WIDTH + 16] = Terrain.WALL_DECO;
		map[2 * WIDTH + 20] = Terrain.WALL_DECO;
		// Flanking flower hedges at the foot of the terrace
		map[6 * WIDTH + 15] = Terrain.HIGH_GRASS;
		map[6 * WIDTH + 16] = Terrain.HIGH_GRASS;
		map[6 * WIDTH + 20] = Terrain.HIGH_GRASS;
		map[6 * WIDTH + 21] = Terrain.HIGH_GRASS;
		// Grand 3-tile stone stairway leading south to Central Fountain Plaza
		Painter.fill(this, MID_X - 1, 6, 3, 3, Terrain.EMPTY_SP);

		// 5. Cross Cobblestone Boulevards & Grand Central Fountain Plaza
		// Main North-South Boulevard (Gate Terrace <-> Fountain <-> South Gatehouse)
		Painter.fill(this, MID_X - 1, 8, 3, 15, Terrain.EMPTY);
		// Main East-West Boulevard (Guild Forge <-> Fountain <-> East Wooden Bridge)
		Painter.fill(this, 9, MID_Y - 1, 22, 3, Terrain.EMPTY);
		// Central Fountain Plaza (x: 14..22, y: 9..17)
		Painter.fill(this, MID_X - 4, MID_Y - 4, 9, 9, Terrain.EMPTY);
		Painter.fill(this, MID_X - 3, MID_Y - 3, 7, 7, Terrain.EMPTY_DECO);
		Painter.fill(this, MID_X - 1, MID_Y - 1, 3, 3, Terrain.EMPTY_SP);
		// Sparkling stone town fountain at the exact center
		map[MID_Y * WIDTH + MID_X] = Terrain.WELL;
		// 4 cozy street lanterns framing the Central Fountain Plaza
		map[(MID_Y - 3) * WIDTH + (MID_X - 3)] = Terrain.EMBERS;
		map[(MID_Y - 3) * WIDTH + (MID_X + 3)] = Terrain.EMBERS;
		map[(MID_Y + 3) * WIDTH + (MID_X - 3)] = Terrain.EMBERS;
		map[(MID_Y + 3) * WIDTH + (MID_X + 3)] = Terrain.EMBERS;

		// 6. North-West District: The Barbarian's Rest Tavern & Inn (x: 4..11, y: 4..8)
		paintOpenBuilding(4, 4, 8, 5);
		// Wide 2-tile welcoming tavern entrance facing south into its yard
		Painter.fill(this, 7, 8, 2, 1, Terrain.EMPTY_SP);
		// Cozy tavern hearth, tables, barrels & courtyard fence
		map[5 * WIDTH + 5] = Terrain.EMBERS;
		map[5 * WIDTH + 10] = Terrain.REGION_DECO;
		map[7 * WIDTH + 5] = Terrain.PEDESTAL;
		map[7 * WIDTH + 10] = Terrain.PEDESTAL;
		map[4 * WIDTH + 6] = Terrain.WALL_DECO;
		map[4 * WIDTH + 9] = Terrain.WALL_DECO;
		// Walkway connecting Tavern yard straight to Main Plaza & East-West road
		Painter.fill(this, 7, 9, 2, 4, Terrain.EMPTY);
		Painter.fill(this, 9, 9, 6, 2, Terrain.EMPTY);
		map[9 * WIDTH + 4] = Terrain.BARRICADE;
		map[9 * WIDTH + 5] = Terrain.BARRICADE;
		map[9 * WIDTH + 11] = Terrain.BARRICADE;
		map[8 * WIDTH + 3] = Terrain.HIGH_GRASS;

		// 7. Mid-West District: Explorers' Guild Hall & Forge (x: 4..9, y: 11..15)
		paintOpenBuilding(4, 11, 6, 5);
		// Wide 2-tile welcoming entrance opening east onto the main cobblestone road
		Painter.fill(this, 9, 12, 1, 2, Terrain.EMPTY_SP);
		// Glowing forge furnace, records bookshelf, anvil counter & weapon rack
		map[12 * WIDTH + 5] = Terrain.EMBERS;
		map[14 * WIDTH + 5] = Terrain.BOOKSHELF;
		map[13 * WIDTH + 7] = Terrain.PEDESTAL;
		map[11 * WIDTH + 7] = Terrain.WALL_DECO;
		map[14 * WIDTH + 8] = Terrain.REGION_DECO;
		map[15 * WIDTH + 10] = Terrain.BARRICADE;

		// 8. South-West District: Alchemy Cottage & Essence Extraction Altar (x: 4..10, y: 17..21)
		paintOpenBuilding(4, 17, 7, 5);
		// Wide 2-tile entrance opening north toward the Market Stalls & Plaza
		Painter.fill(this, 7, 17, 2, 1, Terrain.EMPTY_SP);
		// Alchemy cauldron, shelves, potion barrels & Essence Altar
		map[alchemyCell()] = Terrain.ALCHEMY;
		map[20 * WIDTH + 5] = Terrain.BOOKSHELF;
		map[20 * WIDTH + 9] = Terrain.REGION_DECO;
		map[18 * WIDTH + 5] = Terrain.REGION_DECO;
		map[17 * WIDTH + 5] = Terrain.WALL_DECO;
		map[17 * WIDTH + 9] = Terrain.WALL_DECO;
		// Herb garden outside the cottage
		map[19 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[20 * WIDTH + 3] = Terrain.HIGH_GRASS;
		map[21 * WIDTH + 3] = Terrain.HIGH_GRASS;
		// Walkway connecting Alchemy Cottage to Market Square & South Gate road
		Painter.fill(this, 10, 18, 7, 2, Terrain.EMPTY);
		Painter.fill(this, 7, 15, 2, 2, Terrain.EMPTY);

		// 9. Open-Air Market Stalls (lower-left quadrant of Central Plaza)
		Painter.fill(this, 11, 15, 5, 4, Terrain.EMPTY);
		map[16 * WIDTH + 12] = Terrain.REGION_DECO;
		map[16 * WIDTH + 13] = Terrain.PEDESTAL;
		map[17 * WIDTH + 14] = Terrain.REGION_DECO;
		map[18 * WIDTH + 12] = Terrain.EMBERS;

		// 10. Cozy Campfire Circle & Guild Bounty Board (lower-right quadrant of Central Plaza)
		Painter.fill(this, 21, 15, 5, 5, Terrain.GRASS);
		map[15 * WIDTH + 22] = Terrain.REGION_DECO_ALT; // Guild Bounty / Notice Board
		map[17 * WIDTH + 23] = Terrain.EMBERS; // Campfire center
		map[16 * WIDTH + 23] = Terrain.EMPTY_SP;
		map[18 * WIDTH + 23] = Terrain.EMPTY_SP;
		map[17 * WIDTH + 22] = Terrain.EMPTY_SP;
		map[17 * WIDTH + 24] = Terrain.EMPTY_SP;
		map[16 * WIDTH + 22] = Terrain.BARRICADE;
		map[18 * WIDTH + 24] = Terrain.BARRICADE;
		// Connecting path to East Road & SE cottages
		Painter.fill(this, 20, 19, 6, 2, Terrain.EMPTY);

		// 11. East District: Village Cottages & Gardens (west bank of the river)
		// North-East Twin Cottages (x: 23..26, y: 6..9 and x: 27..30, y: 6..9)
		paintOpenBuilding(23, 6, 4, 4);
		Painter.fill(this, 24, 9, 2, 1, Terrain.EMPTY_SP);
		map[7 * WIDTH + 24] = Terrain.REGION_DECO;

		paintOpenBuilding(27, 6, 4, 4);
		Painter.fill(this, 28, 9, 2, 1, Terrain.EMPTY_SP);
		map[7 * WIDTH + 29] = Terrain.REGION_DECO;

		// NE cottage garden & walkway down to East-West Boulevard
		Painter.fill(this, 23, 10, 7, 2, Terrain.EMPTY);
		map[5 * WIDTH + 25] = Terrain.HIGH_GRASS;
		map[5 * WIDTH + 26] = Terrain.HIGH_GRASS;
		map[5 * WIDTH + 28] = Terrain.HIGH_GRASS;
		map[10 * WIDTH + 26] = Terrain.HIGH_GRASS;

		// South-East Cottages & Garden (x: 26..30, y: 16..21)
		paintOpenBuilding(26, 16, 5, 3);
		Painter.fill(this, 28, 16, 2, 1, Terrain.EMPTY_SP);
		map[17 * WIDTH + 27] = Terrain.REGION_DECO;
		// SE cottage garden & lower house
		paintOpenBuilding(25, 19, 5, 3);
		Painter.fill(this, 26, 19, 2, 1, Terrain.EMPTY_SP);
		map[20 * WIDTH + 28] = Terrain.REGION_DECO;
		map[20 * WIDTH + 24] = Terrain.HIGH_GRASS;
		map[21 * WIDTH + 24] = Terrain.HIGH_GRASS;

		// Subtle sunlit cobblestone wear on open streets
		for (int i = 0; i < length(); i++) {
			if (map[i] == Terrain.EMPTY && Random.Int(7) == 0) {
				map[i] = Terrain.EMPTY_DECO;
			}
		}

		// 12. Northern Cliffside Labyrinth Gate (leads down to Depth 1)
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

		// 13. Custom pixel-art templates (structures, fountain, bridge, stalls, campfire, props)
		addTownCustomArt();

		feeling = Feeling.NONE;
		viewDistance = 24;

		// Reveal the whole sunlit town immediately
		Arrays.fill(mapped, true);
		Arrays.fill(visited, true);

		return true;
	}

	private void addTownCustomArt() {
		String STR = Assets.Environment.TOWN_STRUCTURES;
		String PRP = Assets.Environment.TOWN_PROPS;
		String BLD = Assets.Environment.TOWN_BUILDINGS;

		// Ground-layer custom overlays (walkable surfaces & central landmarks)
		customTiles.add(new TownArtOverlay(STR, 256, 31, 12, 5, 3, 5, 0)); // East Wooden Bridge
		customTiles.add(new TownArtOverlay(PRP, 128, MID_X, MID_Y, 1, 1, 0, 0)); // Central Fountain
		customTiles.add(new TownArtOverlay(PRP, 128, 22, 16, 3, 3, 0, 1));      // Campfire & Log Circle

		// Rocky Northern Cliff Wall Strips (flanking the Labyrinth Gate & leading to waterfall)
		customWalls.add(new TownArtOverlay(BLD, 256, 13, 1, 3, 2, 2, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 21, 1, 3, 2, 2, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 24, 1, 3, 2, 2, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 27, 1, 3, 2, 2, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 29, 1, 3, 2, 2, 6));

		// Fortified Landmarks: Labyrinth Gate, South Gatehouse, Waterfall
		customWalls.add(new TownArtOverlay(STR, 256, 16, 1, 5, 3, 0, 0));  // Northern Cliffside Labyrinth Gate
		customWalls.add(new TownArtOverlay(STR, 256, 15, 22, 7, 3, 0, 3)); // Twin-Tower South Gatehouse
		customWalls.add(new TownArtOverlay(STR, 256, 32, 0, 3, 3, 10, 0)); // Northern Waterfall

		// Corner & Wall Watchtowers (NW, NW-End, Mid-W, SW, SE)
		customWalls.add(new TownArtOverlay(BLD, 256, 2, 1, 2, 2, 0, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 12, 1, 2, 2, 0, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 1, 12, 2, 2, 0, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 2, 22, 2, 2, 0, 6));
		customWalls.add(new TownArtOverlay(BLD, 256, 29, 22, 2, 2, 0, 6));

		// Building Roofs & Chimneys (placed above each building's north wall so interiors stay clear)
		customWalls.add(new TownArtOverlay(BLD, 256, 4, 3, 8, 2, 0, 0));   // NW Red Tavern / Inn
		customWalls.add(new TownArtOverlay(BLD, 256, 4, 10, 6, 2, 0, 2));  // West Blue Guild Hall & Forge
		customWalls.add(new TownArtOverlay(BLD, 256, 4, 16, 7, 2, 0, 4));  // SW Green Alchemy Cottage
		customWalls.add(new TownArtOverlay(BLD, 256, 23, 5, 4, 2, 8, 0));  // NE Blue Cottage
		customWalls.add(new TownArtOverlay(BLD, 256, 27, 5, 4, 2, 12, 0)); // NE Red Cottage
		customWalls.add(new TownArtOverlay(BLD, 256, 26, 15, 5, 2, 8, 2)); // SE Red Cottage (upper)
		customWalls.add(new TownArtOverlay(BLD, 256, 25, 18, 5, 2, 8, 2)); // SE Red Cottage (lower)

		// Props: Bounty Board, Market Stalls, Lanterns, Forge, Anvil, Gardens, Barrels, Clothesline, Planters
		customWalls.add(new TownArtOverlay(PRP, 128, 22, 15, 1, 1, 1, 0)); // Guild Bounty Board
		customWalls.add(new TownArtOverlay(PRP, 128, 12, 16, 2, 1, 2, 0)); // Red-White Market Stall
		customWalls.add(new TownArtOverlay(PRP, 128, 14, 17, 2, 1, 4, 0)); // Blue-Yellow Market Stall
		customWalls.add(new TownArtOverlay(PRP, 128, MID_X - 3, MID_Y - 3, 1, 1, 3, 1)); // Plaza Lantern NW
		customWalls.add(new TownArtOverlay(PRP, 128, MID_X + 3, MID_Y - 3, 1, 1, 3, 1)); // Plaza Lantern NE
		customWalls.add(new TownArtOverlay(PRP, 128, MID_X - 3, MID_Y + 3, 1, 1, 3, 1)); // Plaza Lantern SW
		customWalls.add(new TownArtOverlay(PRP, 128, MID_X + 3, MID_Y + 3, 1, 1, 3, 1)); // Plaza Lantern SE
		customWalls.add(new TownArtOverlay(PRP, 128, 5, 12, 1, 1, 4, 1));  // Forge Furnace
		customWalls.add(new TownArtOverlay(PRP, 128, 7, 13, 1, 1, 5, 2));  // Anvil on Stump
		customWalls.add(new TownArtOverlay(PRP, 128, 9, 20, 1, 1, 6, 1));  // Potion Barrels
		customWalls.add(new TownArtOverlay(PRP, 128, 3, 20, 1, 1, 5, 1));  // Herb Garden (SW)
		customWalls.add(new TownArtOverlay(PRP, 128, 26, 10, 1, 1, 5, 1)); // Veg Garden (NE)
		customWalls.add(new TownArtOverlay(PRP, 128, 24, 20, 1, 1, 5, 1)); // Veg Garden (SE)
		customWalls.add(new TownArtOverlay(PRP, 128, 26, 8, 1, 1, 6, 2));  // Clothesline
		customWalls.add(new TownArtOverlay(PRP, 128, 15, 6, 1, 1, 7, 2));  // Flower Planter W
		customWalls.add(new TownArtOverlay(PRP, 128, 21, 6, 1, 1, 7, 2));  // Flower Planter E

		// Wooden Fences around building yards
		int[][] fences = new int[][]{{4, 9}, {5, 9}, {11, 9}, {10, 15}};
		for (int[] f : fences) {
			customWalls.add(new TownArtOverlay(PRP, 128, f[0], f[1], 1, 1, 4, 2));
		}

		// Oak & Pine Trees framing the outer forest greenbelt and scenic town corners
		int[][] oakTrees = new int[][]{
				{0, 3}, {0, 11}, {0, 20}, {1, 5}, {1, 15}, {1, 22},
				{3, 25}, {9, 25}, {14, 25}, {22, 25}, {28, 25},
				{36, 2}, {35, 6}, {36, 10}, {36, 16}, {37, 21},
				{13, 4}, {22, 4}, {30, 4}
		};
		for (int[] t : oakTrees) {
			customWalls.add(new TownArtOverlay(PRP, 128, t[0], t[1], 1, 1, 7, 1));
		}

		int[][] pineTrees = new int[][]{
				{0, 7}, {0, 16}, {1, 9}, {1, 19},
				{6, 25}, {12, 25}, {25, 25}, {30, 25},
				{37, 4}, {37, 8}, {35, 19}, {36, 24}
		};
		for (int[] t : pineTrees) {
			customWalls.add(new TownArtOverlay(PRP, 128, t[0], t[1], 1, 1, 3, 2));
		}
	}

	public static class TownArtOverlay extends CustomTilemap {
		private int texW;
		private int txX;
		private int txY;
		private String texPath;

		private static final String TEX_W = "tex_w";
		private static final String TX_X = "tx_x";
		private static final String TX_Y = "tx_y";
		private static final String TEX_PATH = "tex_path";

		public TownArtOverlay() {
			super();
		}

		public TownArtOverlay(String tex, int texW, int x, int y, int w, int h, int txX, int txY) {
			this.texture = tex;
			this.texPath = tex;
			this.texW = texW;
			this.tileX = x;
			this.tileY = y;
			this.tileW = w;
			this.tileH = h;
			this.txX = txX;
			this.txY = txY;
		}

		@Override
		public com.watabou.noosa.Tilemap create() {
			com.watabou.noosa.Tilemap v = super.create();
			v.map(mapSimpleImage(txX, txY, texW), tileW);
			return v;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TEX_W, texW);
			bundle.put(TX_X, txX);
			bundle.put(TX_Y, txY);
			bundle.put(TEX_PATH, texPath != null ? texPath : Assets.Environment.TOWN_STRUCTURES);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			texW = bundle.getInt(TEX_W);
			txX = bundle.getInt(TX_X);
			txY = bundle.getInt(TX_Y);
			texPath = bundle.contains(TEX_PATH) ? bundle.getString(TEX_PATH)
					: (bundle.getBoolean("use_props") ? Assets.Environment.TOWN_PROPS : Assets.Environment.TOWN_STRUCTURES);
			texture = texPath;
		}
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
		// NW Tavern & Inn
		TownInnkeeper innkeeper = new TownInnkeeper();
		innkeeper.pos = 6 * WIDTH + 7;
		mobs.add(innkeeper);

		// West Explorers' Guild Hall & Forge
		TownGuildMaster guildMaster = new TownGuildMaster();
		guildMaster.pos = 13 * WIDTH + 6;
		mobs.add(guildMaster);

		// Lower-Left Central Plaza Open-Air Market Stalls
		TownShopkeeper shopkeeper = new TownShopkeeper();
		shopkeeper.pos = 17 * WIDTH + 13;
		shopkeeper.restockInventory();
		mobs.add(shopkeeper);

		// SW Alchemy Cottage & Essence Extraction Altar
		TownEssenceAltar altar = new TownEssenceAltar();
		altar.pos = altarCell();
		mobs.add(altar);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		viewDistance = 24;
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
			case Terrain.WELL:
				return ModLang.t("Town Fountain", "น้ำพุกลางเมือง");
			case Terrain.REGION_DECO_ALT:
				return ModLang.t("Guild Bounty Board", "กระดานภารกิจกิลด์");
			case Terrain.WATER:
				return ModLang.t("Rafdonia River", "แม่น้ำเมืองราฟโดเนีย");
			case Terrain.GRASS:
				return ModLang.t("Town Lawn", "สนามหญ้าในเมือง");
			case Terrain.HIGH_GRASS:
				return ModLang.t("Flowering Hedge & Garden", "พุ่มไม้ดอกและแปลงสวน");
			case Terrain.REGION_DECO:
				return ModLang.t("Merchant Barrel", "ถังไม้สินค้า");
			case Terrain.EMPTY_SP:
				return ModLang.t("Timber Floor & Terrace", "พื้นไม้ สะพาน และลานพิธี");
			case Terrain.PEDESTAL:
				return ModLang.t("Town Counter / Table", "เคาน์เตอร์ / โต๊ะไม้");
			case Terrain.EMBERS:
				return ModLang.t("Lantern / Campfire / Hearth", "โคมไฟ กองไฟ และเตาผิง");
			case Terrain.BARRICADE:
				return ModLang.t("Fence / Wooden Bench", "รั้วไม้และขอนไม้ที่นั่ง");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return ModLang.t("Runic Pillar / Statue", "เสารูนและรูปปั้นประดับเมือง");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.EXIT:
				return ModLang.t(
						"The runic portal carved into the northern cliff terrace above Rafdonia, leading down into Floor 1 of the Labyrinth. Step inside when you are prepared to begin your expedition.",
						"ประตูมิติสลักรูนบนหน้าผาทิศเหนือของเมืองราฟโดเนีย เชื่อมลงสู่เขาวงกตชั้น 1 ก้าวเข้าไปเมื่อคุณเตรียมพร้อมออกสำรวจแล้ว");
			case Terrain.WELL:
				return ModLang.t(
						"A sparkling stone fountain at the heart of Rafdonia's central cobblestone plaza.",
						"น้ำพุหินใสสะอาดใจกลางจัตุรัสหินกรวดของเมืองราฟโดเนีย");
			case Terrain.REGION_DECO_ALT:
				return ModLang.t(
						"A weathered wooden notice board posted with guild bounties and Labyrinth warnings. Speak with the Guild Master to accept quests.",
						"กระดานไม้ติดประกาศภารกิจล่าค่าหัวและคำเตือนจากเขาวงกต คุยกับหัวหน้ากิลด์เพื่อรับภารกิจ");
			case Terrain.WATER:
				return ModLang.t(
						"A cascading waterfall feeding the clear blue river flowing along the eastern edge of Rafdonia.",
						"น้ำตกและสายน้ำสีฟ้าใสที่ไหลเลียบกำแพงฝั่งตะวันออกของเมืองราฟโดเนีย");
			case Terrain.GRASS:
				return ModLang.t(
						"Fresh sunlit grass carpeting the yards, parks, and forest borders around Rafdonia.",
						"ผืนหญ้าเขียวขจีต้องแสงแดดที่ปูลาดทั่วลานบ้าน สวน และชายป่ารอบเมืองราฟโดเนีย");
			case Terrain.HIGH_GRASS:
				return ModLang.t(
						"Trimmed ornamental hedges, herb gardens, and forest trees surrounding Rafdonia.",
						"พุ่มไม้ดอก แปลงสมุนไพร และแนวป่ารอบนอกเมืองราฟโดเนีย");
			case Terrain.REGION_DECO:
				return ModLang.t(
						"Sturdy oak barrels filled with market provisions, herbs, and tavern ale.",
						"ถังไม้โอ๊คที่บรรจุเสบียงตลาด สมุนไพร และเอลชั้นดีของโรงเตี๊ยม");
			case Terrain.EMPTY_SP:
				return ModLang.t(
						"Warm polished oak planks and ceremonial stone tiles across Rafdonia's buildings, east river bridge, and northern gate terrace.",
						"พื้นไม้โอ๊คขัดเงาและหินลานพิธีที่ปูตามอาคาร สะพานไม้ข้ามแม่น้ำฝั่งตะวันออก และลานประตูเขาวงกตทิศเหนือ");
			case Terrain.PEDESTAL:
				return ModLang.t(
						"A sturdy wooden table or counter used by Rafdonia's merchants, guild officers, and tavern guests.",
						"โต๊ะหรือเคาน์เตอร์ไม้เนื้อแข็งสำหรับวางแผนภารกิจ ค้าขาย และนั่งพักในโรงเตี๊ยม");
			case Terrain.EMBERS:
				return ModLang.t(
						"A warm burning campfire, street lantern, forge furnace, or hearth lighting Rafdonia's streets and homes.",
						"กองไฟ โคมไฟริมถนน เตาตีเหล็ก และเตาผิงที่ลุกโชติช่วงอบอุ่นทั่วเมืองราฟโดเนีย");
			case Terrain.BARRICADE:
				return ModLang.t(
						"Low wooden fences and cozy log seating around the town's yards and campfire.",
						"รั้วไม้และขอนไม้นั่งพักรอบลานบ้านและวงกองไฟของเมืองราฟโดเนีย");
			case Terrain.STATUE:
			case Terrain.STATUE_SP:
				return ModLang.t(
						"Carved stone runic pillars flanking the northern Labyrinth Gate and waterfall cliff.",
						"เสาหินสลักรูนขนาบประตูเขาวงกตทิศเหนือและแนวผาน้ำตก");
			default:
				return super.tileDesc(tile);
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		// Glowing aura at the Northern Cliffside Labyrinth Gate
		visuals.add(new LabyrinthGateAura(gateCell()));
		// Essence Extraction Altar & Alchemy Cauldron glows inside SW Alchemy Cottage
		visuals.add(new RiftLevel.RiftPortalEmitter(altarCell(), 0xFFCC44));
		visuals.add(new RiftLevel.RiftPortalEmitter(alchemyCell(), 0x66EECC));
		// Warm living flames on street lanterns, campfire, forge, tavern hearth & gatehouse braziers
		int[] flameCells = new int[]{
				(MID_Y - 3) * WIDTH + (MID_X - 3), (MID_Y - 3) * WIDTH + (MID_X + 3),
				(MID_Y + 3) * WIDTH + (MID_X - 3), (MID_Y + 3) * WIDTH + (MID_X + 3),
				18 * WIDTH + 12, // Market stall lantern
				17 * WIDTH + 23, // Cozy campfire circle
				5 * WIDTH + 5,   // NW Tavern hearth
				12 * WIDTH + 5,  // West Guild Forge furnace
				21 * WIDTH + 16, 21 * WIDTH + 20 // South Gatehouse braziers
		};
		for (int cell : flameCells) {
			visuals.add(new HearthFlameEmitter(cell));
		}
		// Sparkles on Central Fountain, Northern Waterfall & Eastern River
		int[] waterCells = new int[]{
				MID_Y * WIDTH + MID_X,
				2 * WIDTH + 33, 4 * WIDTH + 33,
				10 * WIDTH + 33, 16 * WIDTH + 33, 21 * WIDTH + 33
		};
		for (int cell : waterCells) {
			visuals.add(new WaterSparkleEmitter(cell));
		}
		// Gentle sunlit breeze motes floating over the Gate Terrace, Fountain, Market & Bridge
		visuals.add(new SunlitBreezeEmitter(4 * WIDTH + MID_X));
		visuals.add(new SunlitBreezeEmitter(MID_Y * WIDTH + MID_X));
		visuals.add(new SunlitBreezeEmitter(17 * WIDTH + 13));
		visuals.add(new SunlitBreezeEmitter(MID_Y * WIDTH + 33));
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
