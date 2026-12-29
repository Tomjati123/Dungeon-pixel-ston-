/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.features;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MobSpawner;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.RiftLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.watabou.noosa.Camera;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItem;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItemType;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.HashMap;
import java.util.Map;

/**
 * Phase A dungeon anomalies:
 * - Cracked Wall (3-hit breakable alcove wall hiding loot)
 * - Blood-Toll Slab (confirm-gated % HP sacrifice OR mob kill/debuff, with Pure Toll secret bonus)
 * - Hidden Vein Portal Altars (pair of Risk/Safe pedestals inside SecretRiftRoom)
 * All interactions are mobile-safe (2-button confirm dialogs on risky tiles) and Mage-friendly.
 */
public final class DungeonAnomaly {

	public static final int TYPE_NONE            = 0;
	public static final int TYPE_CRACKED_WALL    = 1;
	public static final int TYPE_BLOOD_TOLL      = 2;
	public static final int TYPE_VEIN_RISK       = 3;
	public static final int TYPE_VEIN_SAFE       = 4;
	public static final int TYPE_FLOOR_CRACK     = 5;
	public static final int TYPE_GLOW_GRASS      = 6;
	public static final int TYPE_UNLIT_BRAZIER   = 7;
	public static final int TYPE_RUNE_PLATE      = 8;
	public static final int TYPE_FLAWLESS_CHEST  = 9;
	public static final int TYPE_CORE_PEDESTAL   = 10;
	public static final int TYPE_BLOOD_ALTAR     = 11;
	public static final int TYPE_WISHING_WELL    = 12;

	private static final String KEY_CELLS  = "anomaly_cells";
	private static final String KEY_TYPES  = "anomaly_types";
	private static final String KEY_STATES = "anomaly_states";
	private static final String KEY_LINKS  = "anomaly_links";

	public static int flawlessDamageTaken = 0;
	public static int runeStepsRemaining = 0;

	private DungeonAnomaly() {
	}

	public static void showConfirm(Image icon, String title, String message,
								   String confirmLabel, String cancelLabel, final Callback onConfirm) {
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(icon, title, message, confirmLabel, cancelLabel) {
					@Override
					protected void onSelect(int index) {
						if (index == 0 && onConfirm != null) {
							onConfirm.call();
						}
					}
				});
			}
		});
	}

	public static void placeRegularFloorAnomalies(Level level) {
		if (!(level instanceof RegularLevel)) return;
		if (Dungeon.depth < 2 || Dungeon.bossLevel()) return;
		flawlessDamageTaken = 0;
		runeStepsRemaining = 0;

		// 1. Place 1 Cracked Wall alcove adjacent to a walkable floor tile (70% chance)
		if (Random.Float() < 0.70f) {
			for (int attempt = 0; attempt < 120; attempt++) {
				int cell = Random.Int(level.length());
				int x = cell % level.width();
				int y = cell / level.width();
				if (x <= 1 || x >= level.width() - 2 || y <= 1 || y >= level.height() - 2) continue;
				if (level.map[cell] != Terrain.WALL) continue;
				if (level.hasAnomaly(cell)) continue;

				int floorNeighbors = 0;
				boolean touchesSpecial = false;
				for (int n : PathFinder.NEIGHBOURS4) {
					int t = level.map[cell + n];
					if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMPTY_SP) {
						floorNeighbors++;
					}
					if (t == Terrain.ENTRANCE || t == Terrain.EXIT || t == Terrain.LOCKED_DOOR
							|| t == Terrain.CRYSTAL_DOOR || t == Terrain.SECRET_DOOR) {
						touchesSpecial = true;
					}
				}
				if (floorNeighbors == 1 && !touchesSpecial) {
					level.setAnomaly(cell, TYPE_CRACKED_WALL, 3, -1);
					level.map[cell] = Terrain.WALL_DECO;
					break;
				}
			}
		}

		// 2. Place 1 Blood-Toll Slab on an open floor tile (55% chance)
		if (Random.Float() < 0.55f) {
			for (int attempt = 0; attempt < 120; attempt++) {
				int cell = Random.Int(level.length());
				if (level.map[cell] != Terrain.EMPTY) continue;
				if (level.hasAnomaly(cell)) continue;
				if (level.heaps.get(cell) != null || level.traps.get(cell) != null) continue;
				if (level.getTransition(cell) != null) continue;

				boolean ok = true;
				for (int n : PathFinder.NEIGHBOURS8) {
					int t = level.map[cell + n];
					if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.ENTRANCE || t == Terrain.EXIT) {
						ok = false;
						break;
					}
				}
				if (ok) {
					level.setAnomaly(cell, TYPE_BLOOD_TOLL, 0, -1);
					level.map[cell] = Terrain.CUSTOM_DECO_EMPTY;
					break;
				}
			}
		}

		// 3. Place Glowing Floor Crack (55% chance)
		if (Random.Float() < 0.55f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				level.setAnomaly(cell, TYPE_FLOOR_CRACK, 0, -1);
				level.map[cell] = Terrain.EMPTY_DECO;
			}
		}

		// 4. Place Glowing Grass (50% chance)
		if (Random.Float() < 0.50f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				level.setAnomaly(cell, TYPE_GLOW_GRASS, 0, -1);
				level.map[cell] = Terrain.HIGH_GRASS;
			}
		}

		// 5. Place Wishing Well (35% chance)
		if (Random.Float() < 0.35f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				level.setAnomaly(cell, TYPE_WISHING_WELL, 0, -1);
				level.map[cell] = Terrain.WATER;
			}
		}

		// 6. Place Blood Altar (35% chance)
		if (Random.Float() < 0.35f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				level.setAnomaly(cell, TYPE_BLOOD_ALTAR, 0, -1);
				level.map[cell] = Terrain.PEDESTAL;
			}
		}

		// 7. Place Core Pedestal (35% chance, stores required EssenceType ordinal in link)
		if (Random.Float() < 0.35f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				EssenceType req = EssenceType.randomForDepth(Math.max(1, Dungeon.depth));
				int ord = req != null ? req.ordinal() : 0;
				level.setAnomaly(cell, TYPE_CORE_PEDESTAL, 0, ord);
				level.map[cell] = Terrain.PEDESTAL;
			}
		}

		// 8. Place Unlit Braziers puzzle pair (25% chance, same room/nearby)
		if (Random.Float() < 0.25f) {
			int c1 = findSafeFloorCell(level);
			if (c1 >= 0) {
				int c2 = findNearbySafeCell(level, c1, 2, 4);
				if (c2 >= 0) {
					level.setAnomaly(c1, TYPE_UNLIT_BRAZIER, 0, c2);
					level.setAnomaly(c2, TYPE_UNLIT_BRAZIER, 0, c1);
					level.map[c1] = Terrain.EMBERS;
					level.map[c2] = Terrain.EMBERS;
				}
			}
		}

		// 9. Place Rune Pressure Plates puzzle pair (25% chance, same room/nearby)
		if (Random.Float() < 0.25f) {
			int c1 = findSafeFloorCell(level);
			if (c1 >= 0) {
				int c2 = findNearbySafeCell(level, c1, 2, 4);
				if (c2 >= 0) {
					level.setAnomaly(c1, TYPE_RUNE_PLATE, 0, c2);
					level.setAnomaly(c2, TYPE_RUNE_PLATE, 0, c1);
					level.map[c1] = Terrain.EMPTY_SP;
					level.map[c2] = Terrain.EMPTY_SP;
				}
			}
		}

		// 10. Place Flawless / Combat Chest (40% chance)
		if (Random.Float() < 0.40f) {
			int cell = findSafeFloorCell(level);
			if (cell >= 0) {
				level.setAnomaly(cell, TYPE_FLAWLESS_CHEST, 0, -1);
				level.map[cell] = Terrain.PEDESTAL;
			}
		}
	}

	private static int findSafeFloorCell(Level level) {
		for (int attempt = 0; attempt < 100; attempt++) {
			int cell = Random.Int(level.length());
			if (level.map[cell] != Terrain.EMPTY) continue;
			if (level.hasAnomaly(cell)) continue;
			if (level.heaps.get(cell) != null || level.traps.get(cell) != null) continue;
			if (level.getTransition(cell) != null) continue;
			boolean ok = true;
			for (int n : PathFinder.NEIGHBOURS8) {
				int nc = cell + n;
				if (nc < 0 || nc >= level.length()) { ok = false; break; }
				int t = level.map[nc];
				if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.LOCKED_DOOR
						|| t == Terrain.SECRET_DOOR || t == Terrain.ENTRANCE || t == Terrain.EXIT) {
					ok = false;
					break;
				}
			}
			if (ok) return cell;
		}
		return -1;
	}

	private static int findNearbySafeCell(Level level, int origin, int minDist, int maxDist) {
		int ox = origin % level.width();
		int oy = origin / level.width();
		for (int attempt = 0; attempt < 60; attempt++) {
			int dx = Random.IntRange(-maxDist, maxDist);
			int dy = Random.IntRange(-maxDist, maxDist);
			int dist = Math.max(Math.abs(dx), Math.abs(dy));
			if (dist < minDist || dist > maxDist) continue;
			int x = ox + dx;
			int y = oy + dy;
			if (x <= 1 || x >= level.width() - 2 || y <= 1 || y >= level.height() - 2) continue;
			int c = y * level.width() + x;
			if (c == origin || level.map[c] != Terrain.EMPTY || level.hasAnomaly(c)) continue;
			if (level.heaps.get(c) != null || level.traps.get(c) != null || level.getTransition(c) != null) continue;
			boolean nearDoor = false;
			for (int n : PathFinder.NEIGHBOURS8) {
				int t = level.map[c + n];
				if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.ENTRANCE || t == Terrain.EXIT) {
					nearDoor = true;
					break;
				}
			}
			if (!nearDoor) return c;
		}
		return -1;
	}

	public static String tileName(Level level, int cell) {
		int type = level.getAnomalyType(cell);
		int state = level.getAnomalyState(cell);
		switch (type) {
			case TYPE_CRACKED_WALL:
				return ModLang.t("Cracked Wall (" + state + "/3)", "กำแพงแตกร้าว (" + state + "/3)");
			case TYPE_BLOOD_TOLL:
				if (state >= 2) return ModLang.t("Spent Blood-Toll Slab", "ศิลาโลหิต (ใช้แล้ว)");
				return ModLang.t("Blood-Toll Slab (" + state + "/2)", "ศิลาโลหิต (" + state + "/2)");
			case TYPE_VEIN_RISK:
				return state >= 1
						? ModLang.t("Sealed Rift Altar", "แท่นรอยแยก (ปิดผนึกแล้ว)")
						: ModLang.t("Hidden Vein Risk Altar", "แท่นรากซ่อน (สายเสี่ยง)");
			case TYPE_VEIN_SAFE:
				return state >= 1
						? ModLang.t("Sealed Sanctuary Altar", "แท่นพักพิง (ปิดผนึกแล้ว)")
						: ModLang.t("Hidden Vein Safe Altar", "แท่นรากซ่อน (สายปลอดภัย)");
			case TYPE_FLOOR_CRACK:
				return state >= 2
						? ModLang.t("Opened Floor Cache", "หลุมสมบัติที่เปิดแล้ว")
						: ModLang.t("Sparkling Floor Crack (" + state + "/2)", "พื้นร้าวประกาย (" + state + "/2)");
			case TYPE_GLOW_GRASS:
				return state >= 1
						? ModLang.t("Trampled Glow Grass", "หญ้าเรืองแสง (เก็บแล้ว)")
						: ModLang.t("Glowing Tall Grass", "หญ้าเรืองแสงปริศนา");
			case TYPE_UNLIT_BRAZIER:
				return state >= 1
						? ModLang.t("Lit Puzzle Brazier", "คบไฟปริศนา (จุดแล้ว)")
						: ModLang.t("Unlit Puzzle Brazier", "คบไฟปริศนา (ดับอยู่)");
			case TYPE_RUNE_PLATE:
				return state >= 1
						? ModLang.t("Activated Rune Plate", "แผ่นรูน (เหยียบแล้ว)")
						: ModLang.t("Rune Pressure Plate", "แผ่นรูนเหยียบจับก้าว");
			case TYPE_FLAWLESS_CHEST:
				return state >= 1
						? ModLang.t("Claimed Challenge Pedestal", "แท่นหีบท้าทาย (รับแล้ว)")
						: ModLang.t("Flawless Combat Pedestal", "หีบเงื่อนไขการต่อสู้");
			case TYPE_CORE_PEDESTAL:
				return state >= 1
						? ModLang.t("Unlocked Core Pedestal", "แท่นแกนมอนสเตอร์ (รับแล้ว)")
						: ModLang.t("Core Pedestal", "แท่นแกนมอนสเตอร์");
			case TYPE_BLOOD_ALTAR:
				return state >= 1
						? ModLang.t("Spent Blood Altar", "แท่นโลหิต (ใช้แล้ว)")
						: ModLang.t("Blood Altar", "แท่นโลหิต");
			case TYPE_WISHING_WELL:
				return state >= 1
						? ModLang.t("Dry Wishing Well", "บ่อน้ำอธิษฐาน (ใช้แล้ว)")
						: ModLang.t("Wishing Well", "บ่อน้ำอธิษฐาน");
			default:
				return null;
		}
	}

	public static String tileDesc(Level level, int cell) {
		int type = level.getAnomalyType(cell);
		int state = level.getAnomalyState(cell);
		switch (type) {
			case TYPE_CRACKED_WALL:
				return ModLang.t(
						"Dust trickles from deep fractures. Tap it while adjacent to strike it open (" + state + " hits left) — no bomb required!",
						"ฝุ่นร่วงหล่นจากรอยร้าวลึก แตะขณะยืนติดกันเพื่อทุบเปิด (เหลือ " + state + " ครั้ง) — ไม่จำเป็นต้องใช้ระเบิด!");
			case TYPE_BLOOD_TOLL:
				if (state >= 2) {
					return ModLang.t("The crimson cracks have gone cold.", "รอยแตกสีแดงฉานได้ดับลงแล้ว");
				}
				return ModLang.t(
						"Step on this slab to offer 20% Max HP (confirmed safely, never below 1 HP), OR slay a foe beside/on it, OR step while Bleeding/Crippled/Poisoned. Pure Toll bonus below 35% HP!",
						"เหยียบศิลานี้เพื่อสังเวยเลือด 20% ของ Max HP (มีหน้าต่างยืนยัน ไม่ลดต่ำกว่า 1 HP) หรือฆ่ามอนสเตอร์บน/ติดศิลา หรือเหยียบขณะติดเลือดออก/ขาหัก/พิษ หากเติมเต็มตอน HP ต่ำกว่า 35% จะได้โบนัสลับ!");
			case TYPE_VEIN_RISK:
				return state >= 1
						? ModLang.t("This altar has been sealed.", "แท่นนี้ถูกปิดผนึกแล้ว")
						: ModLang.t(
								"Claim Essence / Numbered Item / Arcane loot — but awakens 1 Guardian! Seals the Safe Altar.",
								"รับ Essence / ลุ้น Numbered Item / ของสายเวท แต่จะปลุกยามเฝ้า 1 ตัว และปิดผนึกแท่นสายปลอดภัย");
			case TYPE_VEIN_SAFE:
				return state >= 1
						? ModLang.t("This altar has been sealed.", "แท่นนี้ถูกปิดผนึกแล้ว")
						: ModLang.t(
								"Restore health and claim food + a potion or scroll safely. Seals the Risk Altar.",
								"ฟื้นฟูพลังชีวิตพร้อมรับเสบียงและยา/คัมภีร์อย่างปลอดภัย และปิดผนึกแท่นสายเสี่ยง");
			case TYPE_FLOOR_CRACK:
				return state >= 2
						? ModLang.t("The hidden cache beneath this floor is empty.", "สมบัติใต้พื้นร้าวถูกเก็บไปแล้ว")
						: ModLang.t("Golden sparks glint beneath the cracks. Step on it twice to shatter it open!", "ประกายทองลอดออกมาจากรอยร้าวใต้พื้น เหยียบซ้ำ 2 ครั้งเพื่อเปิดหีบฝังพื้น!");
			case TYPE_GLOW_GRASS:
				return state >= 1
						? ModLang.t("Only dim leaves remain.", "เหลือเพียงเศษหญ้าธรรมดา")
						: ModLang.t("Soft light pulses beneath this grass. Step through to uncover what's hidden.", "แสงจางๆ กระพริบใต้พงหญ้า เดินเหยียบเพื่อค้นพบของลับหรือสวิตช์!");
			case TYPE_UNLIT_BRAZIER:
				return state >= 1
						? ModLang.t("This brazier burns with arcane fire.", "คบไฟดวงนี้ลุกโชติช่วงด้วยเพลิงเวทแล้ว")
						: ModLang.t("Step onto all unlit braziers in this area to unlock a hidden reward!", "เดินเหยียบคบไฟที่ดับอยู่ให้ครบทุกดวงในบริเวณนี้เพื่อเปิดรางวัลลับ!");
			case TYPE_RUNE_PLATE:
				return state >= 1
						? ModLang.t("The rune glows steadily.", "แผ่นรูนเปล่งแสงมั่นคงแล้ว")
						: ModLang.t("Step on all paired rune plates within 12 steps without repeating!", "เหยียบแผ่นรูนให้ครบภายใน 12 ก้าว ห้ามเหยียบซ้ำ (พลาดแล้วรีเซ็ตได้ทันที)");
			case TYPE_FLAWLESS_CHEST:
				return state >= 1
						? ModLang.t("Already claimed.", "รับรางวัลไปแล้ว")
						: ModLang.t("Clear nearby foes without taking damage on this floor to unlock rare loot!", "เคลียร์ศัตรูใกล้เคียงโดยไม่เสีย HP เพื่อปลดล็อกของหายาก!");
			case TYPE_CORE_PEDESTAL:
				return state >= 1
						? ModLang.t("The pedestal is spent.", "แท่นแกนถูกปลดผนึกแล้ว")
						: ModLang.t("Requires a specific Essence (or Gold/Arcane alternative for Mage) for bonus loot.", "ต้องการแกนมอนสเตอร์ที่ระบุ (จอมเวทใช้ทอง/พลังเวทแทนได้) เพื่อรับรางวัลโบนัส");
			case TYPE_BLOOD_ALTAR:
				return state >= 1
						? ModLang.t("The altar has gone cold.", "แท่นโลหิตสงบลงแล้ว")
						: ModLang.t("Sacrifice 25% Max HP (never lethal) or 1 Healing Potion to unlock a rare stash.", "ยอมสละ -25% Max HP (ไม่ตายคาที่) หรือ -1 ยาฟื้นเลือด เพื่อปลดผนึกหีบแรร์");
			case TYPE_WISHING_WELL:
				return state >= 1
						? ModLang.t("The well waters are still.", "น้ำในบ่อสงบนิ่งแล้ว")
						: ModLang.t("Toss Gold into the glowing water: Full heal, random gear, or an ambush!", "โยนทองลงบ่อน้ำอธิษฐาน: ลุ้นฟื้นเลือดเต็ม, อุปกรณ์สุ่ม, หรือมอนเฝ้าสมบัติ");
			default:
				return null;
		}
	}

	public static boolean handleAdjacentWallTap(final Level level, final int cell, final Hero hero) {
		if (level == null || hero == null) return false;
		if (level.getAnomalyType(cell) != TYPE_CRACKED_WALL) return false;
		if (!level.adjacent(hero.pos, cell)) {
			GLog.i(ModLang.t("Move next to the cracked wall to break it open.", "เดินเข้าไปติดกำแพงแตกร้าวเพื่อทุบเปิด"));
			return false;
		}

		int hitsLeft = level.getAnomalyState(cell) - 1;
		hero.spendAndNext(1f);
		hero.sprite.attack(cell);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 6);

		if (hitsLeft > 0) {
			level.setAnomaly(cell, TYPE_CRACKED_WALL, hitsLeft, -1);
			GLog.i(ModLang.t(
					"You strike the cracked wall! (" + hitsLeft + " hit" + (hitsLeft == 1 ? "" : "s") + " left)",
					"คุณทุบกำแพงแตกร้าว! (เหลือ " + hitsLeft + " ครั้ง)"));
		} else {
			level.clearAnomaly(cell);
			level.set(cell, Terrain.EMPTY_DECO);
			GameScene.updateMap(cell);
			Dungeon.observe();
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
			CellEmitter.get(cell).burst(Speck.factory(Speck.DUST), 12);

			dropCrackedWallLoot(level, cell, hero);
			GuildProgression.onSecretBroken();
			GLog.p(ModLang.t(
					"The cracked wall crumbles open, revealing a hidden stash!",
					"กำแพงแตกร้าวพังทลายลง เผยให้เห็นของที่ซ่อนอยู่!"));
		}
		return true;
	}

	public static void onMobKilled(Mob mob) {
		if (mob == null || Dungeon.level == null) return;
		Level level = Dungeon.level;
		// Check mob tile and adjacent tiles for an active Blood-Toll Slab
		int[] checkCells = new int[PathFinder.NEIGHBOURS8.length + 1];
		checkCells[0] = mob.pos;
		System.arraycopy(PathFinder.NEIGHBOURS8, 0, checkCells, 1, PathFinder.NEIGHBOURS8.length);
		for (int c : checkCells) {
			if (c >= 0 && c < level.length() && level.getAnomalyType(c) == TYPE_BLOOD_TOLL) {
				int state = level.getAnomalyState(c);
				if (state < 2) {
					advanceBloodToll(level, c, Dungeon.hero, false);
					break;
				}
			}
		}
	}

	public static void onHeroTakeDamage(int dmg) {
		if (dmg > 0) {
			flawlessDamageTaken += dmg;
		}
	}

	public static void onHeroStep(Level level, Hero hero) {
		if (runeStepsRemaining > 0) {
			runeStepsRemaining--;
			if (runeStepsRemaining == 0) {
				// Reset any half-completed rune plates
				for (int i = 0; i < level.length(); i++) {
					if (level.getAnomalyType(i) == TYPE_RUNE_PLATE && level.getAnomalyState(i) == 1) {
						level.setAnomaly(i, TYPE_RUNE_PLATE, 0, level.getAnomalyLink(i));
					}
				}
				GLog.w(ModLang.t("Rune plates reset! Try again.", "แผ่นรูนหมดเวลาและรีเซ็ตแล้ว! ลองเหยียบใหม่ได้ทันที"));
			}
		}
	}

	public static void trySpawnSynergyRift(Level level, int originCell) {
		if (level == null || !(level instanceof RegularLevel)) return;
		if (Dungeon.branch != 0 || Dungeon.bossLevel()) return;
		if (level.getTransition(LevelTransition.Type.BRANCH_EXIT) != null && !level.riftSpent) return;
		if (Random.Float() >= 0.30f) return; // ~30% Cross-Synergy!

		int spot = findNearbySafeCell(level, originCell, 1, 3);
		if (spot < 0) return;

		level.riftSpent = false;
		level.riftReqType = 0; // Bonus synergy rift opens free!
		level.set(spot, Terrain.EXIT);
		level.updateCellFlags(spot);
		level.transitions.add(new LevelTransition(
				level,
				spot,
				LevelTransition.Type.BRANCH_EXIT,
				Dungeon.depth,
				RiftLevel.BRANCH,
				LevelTransition.Type.BRANCH_ENTRANCE
		));
		GameScene.updateMap(spot);
		Sample.INSTANCE.play(Assets.Sounds.SECRET);
		Camera.main.shake(2.5f, 0.3f);
		CellEmitter.center(spot).burst(Speck.factory(Speck.STAR), 16);
		GLog.p(ModLang.t(
				"CROSS-SYNERGY! Solving the secret awakened a BONUS Dimensional Rift nearby!",
				"CROSS-SYNERGY! แก้ปริศนาสำเร็จ ปลุกประตูมิติโบนัสขึ้นมาในห้องนี้ทันที!"));
	}

	public static void onHeroPressCell(final Level level, final int cell, final Hero hero) {
		if (level == null || hero == null) return;
		int type = level.getAnomalyType(cell);
		int state = level.getAnomalyState(cell);

		if (type == TYPE_FLOOR_CRACK && state < 2) {
			int next = state + 1;
			level.setAnomaly(cell, TYPE_FLOOR_CRACK, next, -1);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			CellEmitter.get(cell).burst(Speck.factory(Speck.ROCK), 6);
			if (next == 1) {
				GLog.i(ModLang.t("The floor cracks widen! Step once more to break open (1/2).", "พื้นร้าวขยายกว้างขึ้น! เหยียบซ้ำอีกครั้งเพื่อเปิดหีบ (1/2)"));
			} else {
				Sample.INSTANCE.play(Assets.Sounds.SECRET);
				dropCrackedWallLoot(level, cell, hero);
				trySpawnSynergyRift(level, cell);
				GLog.p(ModLang.t("The floor cache breaks open!", "เปิดหีบฝังพื้นร้าวสำเร็จ!"));
			}
			return;
		} else if (type == TYPE_GLOW_GRASS && state == 0) {
			level.setAnomaly(cell, TYPE_GLOW_GRASS, 1, -1);
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
			CellEmitter.get(cell).burst(Speck.factory(Speck.STAR), 10);
			int gold = Math.round((30 + Dungeon.depth * 10) * Dungeon.cycleRewardModifier());
			level.drop(new Gold(gold), cell).sprite.drop();
			if (Random.Float() < 0.45f) {
				Item item = Random.Int(2) == 0 ? Generator.random(Generator.Category.POTION) : Generator.random(Generator.Category.SEED);
				if (item != null) level.drop(item, cell).sprite.drop();
			}
			trySpawnSynergyRift(level, cell);
			GLog.p(ModLang.t("Hidden treasure glimmers beneath the glowing grass!", "พบสมบัติซ่อนอยู่ใต้หญ้าเรืองแสง!"));
			return;
		} else if (type == TYPE_UNLIT_BRAZIER && state == 0) {
			int partner = level.getAnomalyLink(cell);
			level.setAnomaly(cell, TYPE_UNLIT_BRAZIER, 1, partner);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			CellEmitter.center(cell).burst(Speck.factory(Speck.STAR), 8);
			if (partner >= 0 && level.getAnomalyType(partner) == TYPE_UNLIT_BRAZIER && level.getAnomalyState(partner) == 1) {
				level.setAnomaly(cell, TYPE_UNLIT_BRAZIER, 2, partner);
				level.setAnomaly(partner, TYPE_UNLIT_BRAZIER, 2, cell);
				dropBloodTollLoot(level, cell, hero, false);
				trySpawnSynergyRift(level, cell);
				GLog.p(ModLang.t("All braziers lit! A secret reward appears!", "จุดคบไฟครบทุกดวง! รางวัลลับปรากฏขึ้นแล้ว!"));
			} else {
				GLog.i(ModLang.t("Brazier lit! (1/2) Find and ignite the paired brazier.", "จุดคบไฟแล้ว! (1/2) จุดอีกดวงในห้องเดียวกันให้ครบ"));
			}
			return;
		} else if (type == TYPE_RUNE_PLATE && state == 0) {
			int partner = level.getAnomalyLink(cell);
			level.setAnomaly(cell, TYPE_RUNE_PLATE, 1, partner);
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			CellEmitter.center(cell).burst(Speck.factory(Speck.LIGHT), 8);
			if (partner >= 0 && level.getAnomalyType(partner) == TYPE_RUNE_PLATE && level.getAnomalyState(partner) == 1) {
				runeStepsRemaining = 0;
				level.setAnomaly(cell, TYPE_RUNE_PLATE, 2, partner);
				level.setAnomaly(partner, TYPE_RUNE_PLATE, 2, cell);
				Sample.INSTANCE.play(Assets.Sounds.SECRET);
				dropBloodTollLoot(level, cell, hero, false);
				trySpawnSynergyRift(level, cell);
				GLog.p(ModLang.t("Rune seal unlocked! Secret cache revealed!", "เหยียบแผ่นรูนครบสำเร็จ! รางวัลลับปรากฏขึ้นแล้ว!"));
			} else {
				runeStepsRemaining = 12;
				GLog.i(ModLang.t("Rune glowing! Step on the paired plate (12 steps left).", "รูนเรืองแสง! เหยียบแผ่นรูนที่เหลือให้ครบ (เหลือ 12 ก้าว)"));
			}
			return;
		} else if (type == TYPE_FLAWLESS_CHEST && state == 0) {
			int aliveNear = 0;
			for (Mob m : level.mobs) {
				if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && level.distance(m.pos, cell) <= 7) aliveNear++;
			}
			if (aliveNear > 0) {
				GLog.w(ModLang.t("Defeat " + aliveNear + " nearby foe(s) to unlock this chest!", "กำจัดมอนสเตอร์ใกล้เคียงอีก " + aliveNear + " ตัวเพื่อปลดล็อกหีบนี้!"));
				return;
			}
			level.setAnomaly(cell, TYPE_FLAWLESS_CHEST, 1, -1);
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
			CellEmitter.center(cell).burst(Speck.factory(Speck.STAR), 14);
			boolean flawless = (flawlessDamageTaken == 0);
			dropBloodTollLoot(level, cell, hero, flawless);
			trySpawnSynergyRift(level, cell);
			GLog.p(flawless
					? ModLang.t("FLAWLESS VICTORY! Rare bonus gear unlocked!", "FLAWLESS! เคลียร์โดยไม่เสียเลือด รับรางวัลระดับแรร์!")
					: ModLang.t("Combat Chest unlocked!", "ปลดล็อกหีบเงื่อนไขการต่อสู้แล้ว!"));
			return;
		} else if (type == TYPE_CORE_PEDESTAL && state == 0) {
			int ord = level.getAnomalyLink(cell);
			EssenceType[] vals = EssenceType.values();
			final EssenceType req = (ord >= 0 && ord < vals.length) ? vals[ord] : EssenceType.RAT;
			final boolean isMage = (hero.heroClass == HeroClass.MAGE);
			final boolean hasEssence = !isMage && HeroEssences.peek(hero) != null && HeroEssences.peek(hero).has(req);
			final int altGold = Math.round((80 + Dungeon.depth * 18) * Dungeon.cycleRewardModifier());
			showConfirm(
					Icons.get(Icons.INFO),
					ModLang.t("Core Pedestal", "แท่นแกนมอนสเตอร์"),
					isMage
							? ModLang.t("Mage Alternative: Pay _" + altGold + " Gold_ to resonate with the pedestal?", "ทางเลือกสำหรับจอมเวท: จ่าย _" + altGold + " ทอง_ เพื่อปลดผนึกแท่นแกน?")
							: (hasEssence
									? ModLang.t("Your absorbed _" + req.localizedName() + "_ matches! Claim bonus loot?", "แกน _" + req.localizedName() + "_ ที่ดูดซับอยู่ตรงเงื่อนไข! รับรางวัลโบนัสเลยไหม?")
									: ModLang.t("Requires _" + req.localizedName() + "_ Essence (bonus only). Or pay _" + altGold + " Gold_?", "ต้องการแกน _" + req.localizedName() + "_ (รางวัลโบนัสเท่านั้น) หรือจ่าย _" + altGold + " ทอง_?")),
					hasEssence ? ModLang.t("Resonate & Claim", "ปลดผนึกและรับรางวัล") : ModLang.t("Pay " + altGold + "g", "จ่าย " + altGold + "g"),
					ModLang.t("Leave", "ไว้ทีหลัง"),
					new Callback() {
						@Override
						public void call() {
							if (!hasEssence) {
								if (Dungeon.gold < altGold) {
									GLog.w(ModLang.t("Not enough Gold!", "ทองไม่พอ!"));
									return;
								}
								Dungeon.gold -= altGold;
							}
							level.setAnomaly(cell, TYPE_CORE_PEDESTAL, 1, ord);
							Sample.INSTANCE.play(Assets.Sounds.SECRET);
							dropVeinRiskLoot(level, cell, hero);
							trySpawnSynergyRift(level, cell);
							GLog.p(ModLang.t("Core Pedestal unlocked!", "ปลดผนึกแท่นแกนมอนสเตอร์สำเร็จ!"));
						}
					}
			);
			return;
		} else if (type == TYPE_BLOOD_ALTAR && state == 0) {
			final int hpCost = Math.max(1, Math.min(hero.HP - 1, Math.round(hero.HT * 0.25f)));
			final PotionOfHealing pot = hero.belongings.getItem(PotionOfHealing.class);
			final String btn2 = pot != null ? ModLang.t("Offer 1 Healing Potion", "สละ 1 ยาฟื้นเลือด") : ModLang.t("Cancel", "ยกเลิก");
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(
							Icons.get(Icons.WARNING),
							ModLang.t("Blood Altar", "แท่นโลหิต"),
							ModLang.t(
									"Sacrifice _" + hpCost + " HP_ (25% Max HP, never lethal) OR _1 Healing Potion_ to unlock a rare stash?",
									"ยอมสละ _" + hpCost + " HP_ (25% Max HP ไม่ตายคาที่) หรือ _1 ยาฟื้นเลือด_ เพื่อปลดผนึกหีบแรร์?"),
							ModLang.t("Offer -" + hpCost + " HP", "สละเลือด -" + hpCost + " HP"),
							btn2
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								if (hero.HP <= 1) return;
								int dmg = Math.max(1, Math.min(hero.HP - 1, Math.round(hero.HT * 0.25f)));
								hero.damage(dmg, DungeonAnomaly.class);
								level.setAnomaly(cell, TYPE_BLOOD_ALTAR, 1, -1);
								Sample.INSTANCE.play(Assets.Sounds.CURSED);
								dropBloodTollLoot(level, cell, hero, true);
								trySpawnSynergyRift(level, cell);
								GLog.p(ModLang.t("The Blood Altar accepts your sacrifice!", "แท่นโลหิตยอมรับการสังเวยของคุณแล้ว!"));
							} else if (index == 1 && pot != null) {
								pot.detach(hero.belongings.backpack);
								level.setAnomaly(cell, TYPE_BLOOD_ALTAR, 1, -1);
								Sample.INSTANCE.play(Assets.Sounds.DRINK);
								dropBloodTollLoot(level, cell, hero, true);
								trySpawnSynergyRift(level, cell);
								GLog.p(ModLang.t("The Blood Altar drinks your potion and yields rare loot!", "แท่นโลหิตดูดซับยาฟื้นเลือดและมอบของแรร์ให้คุณ!"));
							}
						}
					});
				}
			});
			return;
		} else if (type == TYPE_WISHING_WELL && state == 0) {
			final int cost = Math.round((40 + Dungeon.depth * 12) * Dungeon.cycleRewardModifier());
			showConfirm(
					Icons.get(Icons.INFO),
					ModLang.t("Wishing Well", "บ่อน้ำอธิษฐาน"),
					ModLang.t(
							"Toss _" + cost + " Gold_ into the glowing water?\n\nOutcomes: Full Heal, random upgraded gear, or an ambush!",
							"โยนทอง _" + cost + " ทอง_ ลงบ่อน้ำอธิษฐาน?\n\nผลลัพธ์: ฟื้นเลือดเต็ม, อุปกรณ์สุ่ม, หรือมอนเฝ้าสมบัติ!"),
					ModLang.t("Toss " + cost + "g", "โยนทอง " + cost + "g"),
					ModLang.t("Walk Away", "เดินจากไป"),
					new Callback() {
						@Override
						public void call() {
							if (Dungeon.gold < cost) {
								GLog.w(ModLang.t("Not enough Gold!", "ทองไม่พอ!"));
								return;
							}
							Dungeon.gold -= cost;
							level.setAnomaly(cell, TYPE_WISHING_WELL, 1, -1);
							float r = Random.Float();
							if (r < 0.40f) {
								hero.HP = hero.HT;
								Sample.INSTANCE.play(Assets.Sounds.DRINK);
								CellEmitter.center(cell).burst(Speck.factory(Speck.HEALING), 14);
								GLog.p(ModLang.t("The well grants a miracle! HP fully restored!", "บ่อน้ำอธิษฐานประทานปาฏิหาริย์! ฟื้นเลือดเต็มแล้ว!"));
							} else if (r < 0.78f) {
								Sample.INSTANCE.play(Assets.Sounds.SECRET);
								Item gear = Random.Int(2) == 0 ? Generator.randomWeapon() : Generator.randomArmor();
								if (gear != null) {
									gear.cursed = false;
									if (gear.isUpgradable() && gear.level() < 1) gear.level(1);
									level.drop(gear, cell).sprite.drop();
								}
								GLog.p(ModLang.t("A shining relic rises from the well!", "อุปกรณ์ส่องประกายลอยขึ้นมาจากบ่อน้ำ!"));
							} else {
								spawnVeinGuardian(level, cell);
								GLog.w(ModLang.t("A guardian lunges out of the cursed well!", "มอนสเตอร์เฝ้าสมบัติพุ่งขึ้นมาจากบ่อน้ำ!"));
							}
							trySpawnSynergyRift(level, cell);
						}
					}
			);
			return;
		}

		if (type == TYPE_BLOOD_TOLL && state < 2) {
			// Free progress if hero is currently Bleeding, Crippled, or Poisoned!
			boolean hasBloodDebuff = hero.buff(Bleeding.class) != null
					|| hero.buff(Cripple.class) != null
					|| hero.buff(Poison.class) != null;
			if (hasBloodDebuff) {
				GLog.i(ModLang.t(
						"Your affliction feeds the Blood-Toll Slab!",
						"บาดแผลของคุณหล่อเลี้ยงศิลาโลหิต!"));
				advanceBloodToll(level, cell, hero, false);
				return;
			}

			final int hpCost = Math.max(1, Math.min(hero.HP - 1, Math.round(hero.HT * 0.20f)));
			if (hero.HP <= 1) {
				GLog.w(ModLang.t(
						"You are too weakened to bleed upon the slab. Slay a foe nearby instead.",
						"พลังชีวิตคุณอ่อนแอเกินกว่าจะสังเวยได้ ลองสังหารมอนสเตอร์ข้างศิลาแทน"));
				return;
			}

			boolean willBePureToll = (state + 1 >= 2) && ((hero.HP - hpCost) * 100 / Math.max(1, hero.HT) < 35);
			String bonusHint = willBePureToll
					? ModLang.t("\n\n_Pure Toll Bonus READY! (HP will drop below 35%)_", "\n\n_พร้อมรับโบนัสลับ Pure Toll! (HP จะต่ำกว่า 35%)_")
					: "";

			showConfirm(
					Icons.get(Icons.WARNING),
					ModLang.t("Blood-Toll Slab (" + state + "/2)", "ศิลาโลหิต (" + state + "/2)"),
					ModLang.t(
							"Offer _" + hpCost + " HP_ (20% Max HP, never kills you) to awaken the slab?\n\nAlternative: slay a monster on/beside it, or step on while Bleeding/Crippled/Poisoned.",
							"สังเวย _" + hpCost + " HP_ (20% ของ Max HP ไม่ทำให้ตาย) เพื่อปลุกศิลา?\n\nทางเลือกอื่น: สังหารมอนสเตอร์บน/ติดศิลา หรือเหยียบขณะติดเลือดออก/ขาหัก/พิษ") + bonusHint,
					ModLang.t("Offer Blood (-" + hpCost + " HP)", "หลั่งเลือด (-" + hpCost + " HP)"),
					ModLang.t("Step Away", "ถอยออกก่อน"),
					new Callback() {
						@Override
						public void call() {
							int cost = Math.max(1, Math.min(hero.HP - 1, Math.round(hero.HT * 0.20f)));
							hero.damage(cost, DungeonAnomaly.class);
							Sample.INSTANCE.play(Assets.Sounds.CURSED);
							advanceBloodToll(level, cell, hero, true);
						}
					}
			);
		} else if (type == TYPE_VEIN_RISK && state == 0) {
			final int linked = level.getAnomalyLink(cell);
			showConfirm(
					Icons.get(Icons.WARNING),
					ModLang.t("Hidden Vein Risk Altar", "แท่นรากซ่อน (สายเสี่ยง)"),
					ModLang.t(
							"Awaken this rift altar for rich loot (Essence / Arcane gear + chance of Numbered Item)?\n\n_Warning:_ Spawns 1 Guardian and seals the Safe Altar.",
							"ปลุกแท่นรอยแยกเพื่อรับรางวัลใหญ่ (Essence / ของสายเวท + ลุ้น Numbered Item)?\n\n_คำเตือน:_ จะเรียกยามเฝ้า 1 ตัว และปิดผนึกแท่นสายปลอดภัย"),
					ModLang.t("Claim & Face Guardian", "รับรางวัลและสู้ยาม"),
					ModLang.t("Cancel", "ยกเลิก"),
					new Callback() {
						@Override
						public void call() {
							if (level.getAnomalyState(cell) != 0) return;
							level.setAnomaly(cell, TYPE_VEIN_RISK, 1, linked);
							if (linked >= 0) level.setAnomaly(linked, TYPE_VEIN_SAFE, 1, cell);
							Sample.INSTANCE.play(Assets.Sounds.SECRET);
							CellEmitter.center(cell).burst(Speck.factory(Speck.STAR), 12);
							dropVeinRiskLoot(level, cell, hero);
							spawnVeinGuardian(level, cell);
							GuildProgression.onAnomalyResolved();
							GLog.w(ModLang.t("A Rift Guardian materializes to defend the treasure!", "ยามผู้พิทักษ์ปรากฏตัวเพื่อปกป้องสมบัติ!"));
						}
					}
			);
		} else if (type == TYPE_VEIN_SAFE && state == 0) {
			final int linked = level.getAnomalyLink(cell);
			showConfirm(
					Icons.get(Icons.CHECKED),
					ModLang.t("Hidden Vein Safe Altar", "แท่นรากซ่อน (สายปลอดภัย)"),
					ModLang.t(
							"Restore 40% HP and receive food + a potion/scroll safely?\n\nSeals the Risk Altar.",
							"ฟื้นฟู HP 40% พร้อมรับเสบียงและยา/คัมภีร์อย่างปลอดภัย?\n\nจะปิดผนึกแท่นสายเสี่ยง"),
					ModLang.t("Accept Blessing", "รับพรอย่างปลอดภัย"),
					ModLang.t("Cancel", "ยกเลิก"),
					new Callback() {
						@Override
						public void call() {
							if (level.getAnomalyState(cell) != 0) return;
							level.setAnomaly(cell, TYPE_VEIN_SAFE, 1, linked);
							if (linked >= 0) level.setAnomaly(linked, TYPE_VEIN_RISK, 1, cell);
							int heal = Math.max(10, Math.round(hero.HT * 0.40f));
							hero.HP = Math.min(hero.HT, hero.HP + heal);
							Sample.INSTANCE.play(Assets.Sounds.DRINK);
							CellEmitter.center(cell).burst(Speck.factory(Speck.HEALING), 12);
							level.drop(new Food(), cell).sprite.drop();
							Item bonus = Random.Int(2) == 0 ? Generator.random(Generator.Category.POTION) : Generator.random(Generator.Category.SCROLL);
							if (bonus != null) level.drop(bonus, cell).sprite.drop();
							GuildProgression.onAnomalyResolved();
							GLog.p(ModLang.t(
									"Sanctuary restored " + heal + " HP and left supplies!",
									"แท่นพักพิงฟื้นฟู " + heal + " HP และมอบเสบียงให้คุณ!"));
						}
					}
			);
		}
	}

	private static void advanceBloodToll(Level level, int cell, Hero hero, boolean fromSelfSacrifice) {
		int nextState = level.getAnomalyState(cell) + 1;
		level.setAnomaly(cell, TYPE_BLOOD_TOLL, Math.min(2, nextState), -1);
		CellEmitter.center(cell).burst(Speck.factory(Speck.RED_LIGHT), 10);

		if (nextState < 2) {
			GLog.i(ModLang.t(
					"The Blood-Toll Slab absorbs the offering (1/2).",
					"ศิลาโลหิตดูดซับเครื่องสังเวยแล้ว (1/2)"));
		} else {
			Sample.INSTANCE.play(Assets.Sounds.SECRET);
			boolean pureToll = hero != null && (hero.HP * 100 / Math.max(1, hero.HT) < 35);
			dropBloodTollLoot(level, cell, hero, pureToll);
			GuildProgression.onAnomalyResolved();
			if (pureToll) {
				GLog.p(ModLang.t(
						"PURE TOLL! The Blood-Toll Slab rewards your defiance with bonus treasure!",
						"PURE TOLL! ศิลาโลหิตตอบรับความเด็ดเดี่ยวของคุณด้วยสมบัติโบนัสลับ!"));
			} else {
				GLog.p(ModLang.t(
						"The Blood-Toll Slab opens and yields its hidden reward!",
						"ศิลาโลหิตเปิดออกและมอบรางวัลลับให้คุณ!"));
			}
		}
	}

	private static void dropCrackedWallLoot(Level level, int cell, Hero hero) {
		int gold = Math.round((25 + Dungeon.depth * 8) * Dungeon.cycleRewardModifier());
		level.drop(new Gold(gold), cell).sprite.drop();
		Item supply = Random.Int(2) == 0
				? Generator.random(Generator.Category.POTION)
				: Generator.random(Generator.Category.SCROLL);
		if (supply != null) level.drop(supply, cell).sprite.drop();

		if (hero != null && hero.heroClass != HeroClass.MAGE && Random.Float() < 0.25f) {
			EssenceType ess = EssenceType.randomForDepth(Dungeon.depth);
			if (ess != null) level.drop(new MonsterEssence(ess), cell).sprite.drop();
		} else if (Random.Float() < 0.25f) {
			level.drop(Generator.random(Generator.Category.STONE), cell).sprite.drop();
		}
	}

	private static void dropBloodTollLoot(Level level, int cell, Hero hero, boolean pureToll) {
		int gold = Math.round((50 + Dungeon.depth * 12) * Dungeon.cycleRewardModifier());
		level.drop(new Gold(gold), cell).sprite.drop();
		level.drop(Random.Int(2) == 0 ? new PotionOfHealing() : new ScrollOfUpgrade(), cell).sprite.drop();

		if (pureToll) {
			// Secret Bonus: upgraded weapon/armor or Numbered Item chance (capped at 12%)
			if (Random.Float() < 0.12f) {
				NumberedItemType rolled = NumberedItemType.rollUnspawnedForDepth(Dungeon.depth, Dungeon.labyrinthCycle >= 2);
				if (rolled != null) {
					level.drop(new NumberedItem(rolled), cell).sprite.drop();
					return;
				}
			}
			Item gear = Random.Int(2) == 0 ? Generator.randomWeapon() : Generator.randomArmor();
			if (gear != null) {
				gear.upgrade(Dungeon.labyrinthCycle >= 2 ? 2 : 1);
				gear.identify();
				level.drop(gear, cell).sprite.drop();
			}
		} else if (hero != null && hero.heroClass != HeroClass.MAGE && Random.Float() < 0.35f) {
			EssenceType ess = EssenceType.randomForDepth(Dungeon.depth);
			if (ess != null) level.drop(new MonsterEssence(ess), cell).sprite.drop();
		}
	}

	private static void dropVeinRiskLoot(Level level, int cell, Hero hero) {
		int gold = Math.round((65 + Dungeon.depth * 15) * Dungeon.cycleRewardModifier());
		level.drop(new Gold(gold), cell).sprite.drop();

		if (hero != null && hero.heroClass == HeroClass.MAGE) {
			// Mage parity: Arcane scrolls / wand instead of Essence
			level.drop(new ScrollOfUpgrade(), cell).sprite.drop();
			Item wand = Generator.random(Generator.Category.WAND);
			if (wand != null) level.drop(wand, cell).sprite.drop();
		} else {
			EssenceType ess = EssenceType.randomForDepth(Dungeon.depth);
			if (ess != null) level.drop(new MonsterEssence(ess), cell).sprite.drop();
		}

		if (Random.Float() < (Dungeon.labyrinthCycle >= 2 ? 0.30f : 0.18f)) {
			NumberedItemType rolled = NumberedItemType.rollUnspawnedForDepth(Dungeon.depth, Dungeon.labyrinthCycle >= 2);
			if (rolled != null) {
				level.drop(new NumberedItem(rolled), cell).sprite.drop();
			}
		}
	}

	private static void spawnVeinGuardian(Level level, int cell) {
		com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs.VeinStalker stalker =
				new com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs.VeinStalker();
		stalker.scaleToDepth(Math.max(1, Dungeon.depth + 1));
		stalker.state = stalker.HUNTING;

		int spawnCell = -1;
		for (int n : PathFinder.NEIGHBOURS8) {
			int c = cell + n;
			if (c >= 0 && c < level.length() && level.passable[c] && Actor.findChar(c) == null) {
				spawnCell = c;
				break;
			}
		}
		if (spawnCell == -1) spawnCell = cell;
		stalker.pos = spawnCell;
		GameScene.add(stalker);
		if (level.heroFOV[spawnCell]) {
			CellEmitter.center(spawnCell).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.UP, 10);
			Sample.INSTANCE.play(Assets.Sounds.CURSED);
		}
	}

	public static class AnomalyEmitter extends Emitter {
		private final int color;

		public AnomalyEmitter(int cell, int type) {
			super();
			PointF p = DungeonTilemap.tileCenterToWorld(cell);
			pos(p.x - 5, p.y - 5, 10, 10);
			switch (type) {
				case TYPE_CRACKED_WALL:   color = 0xE8B878; break;
				case TYPE_BLOOD_TOLL:     color = 0xDD2233; break;
				case TYPE_VEIN_RISK:      color = 0xBB66FF; break;
				case TYPE_VEIN_SAFE:      color = 0x44EEAA; break;
				case TYPE_FLOOR_CRACK:    color = 0xFFD966; break;
				case TYPE_GLOW_GRASS:     color = 0x66FF99; break;
				case TYPE_UNLIT_BRAZIER:  color = 0xFF9933; break;
				case TYPE_RUNE_PLATE:     color = 0x66CCFF; break;
				case TYPE_FLAWLESS_CHEST: color = 0xFFEE55; break;
				case TYPE_CORE_PEDESTAL:  color = 0xCC77FF; break;
				case TYPE_BLOOD_ALTAR:    color = 0xFF2244; break;
				case TYPE_WISHING_WELL:   color = 0x44DDFF; break;
				default:                  color = 0xFFFFFF; break;
			}
			pour(new Factory() {
				@Override
				public void emit(Emitter emitter, int index, float x, float y) {
					PixelParticle part = (PixelParticle) emitter.recycle(PixelParticle.class);
					part.reset(x, y, color, 0, Random.Float(0.6f, 1.1f));
					part.size(1.6f);
					part.speed.set(Random.Float(-4, 4), type == TYPE_CRACKED_WALL ? Random.Float(4, 10) : Random.Float(-12, -5));
					part.acc.set(0, type == TYPE_CRACKED_WALL ? 12 : -4);
					part.alpha(0.75f);
				}
			}, type == TYPE_CRACKED_WALL ? 0.55f : 0.35f);
		}
	}

	public static void storeInBundle(Bundle bundle, Map<Integer, int[]> anomalies) {
		if (anomalies == null || anomalies.isEmpty()) return;
		int n = anomalies.size();
		int[] cells = new int[n];
		int[] types = new int[n];
		int[] states = new int[n];
		int[] links = new int[n];
		int i = 0;
		for (Map.Entry<Integer, int[]> e : anomalies.entrySet()) {
			cells[i] = e.getKey();
			types[i] = e.getValue()[0];
			states[i] = e.getValue()[1];
			links[i] = e.getValue()[2];
			i++;
		}
		bundle.put(KEY_CELLS, cells);
		bundle.put(KEY_TYPES, types);
		bundle.put(KEY_STATES, states);
		bundle.put(KEY_LINKS, links);
	}

	public static Map<Integer, int[]> restoreFromBundle(Bundle bundle) {
		Map<Integer, int[]> map = new HashMap<>();
		if (bundle != null && bundle.contains(KEY_CELLS)) {
			int[] cells = bundle.getIntArray(KEY_CELLS);
			int[] types = bundle.getIntArray(KEY_TYPES);
			int[] states = bundle.getIntArray(KEY_STATES);
			int[] links = bundle.getIntArray(KEY_LINKS);
			for (int i = 0; i < cells.length; i++) {
				map.put(cells[i], new int[]{types[i], states[i], links[i]});
			}
		}
		return map;
	}
}
