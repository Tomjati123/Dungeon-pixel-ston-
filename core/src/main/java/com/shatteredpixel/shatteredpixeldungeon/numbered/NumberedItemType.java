/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.numbered;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;

public enum NumberedItemType {

	// ===== STANDARD NUMBERED (Tier 1: No. 5000 - 9999) =====
	NO_9104_SPYGLASS(
			9104, "Scavenger's Spyglass", 1, ItemSpriteSheet.SPYGLASS, 0x44EE99,
			0, 0, 0, 0, 0, 0, 0f, 0,
			"Slain enemies grant bonus gold (3 + 3x EXP) and 1.5x Monster Essence drop rate.",
			null,
			"Scan Perimeter", "Gain Mind Vision for 6 turns, revealing all creatures on the floor.", 60,
			140, 380
	),
	NO_8421_IRON_DICE(
			8421, "Ironclad Dice", 1, ItemSpriteSheet.CLOVER, 0x66EE77,
			0, 0, 0, 3, 3, 0, 0f, 0,
			"+3 DEF, +3 ACC. Attacks have a 25% chance to deal +40% Lucky Strike damage.",
			"Attacks have a 10% chance to slip for -20% damage.",
			null, null, 0,
			130, 360
	),
	NO_7730_SALT_FLASK(
			7730, "Salted Ration Flask", 1, ItemSpriteSheet.SALT_CUBE, 0x44CCFF,
			10, 0, 0, 0, 0, -1, 0f, 0,
			"+10 Max HP. Automatically regenerates +1 HP every 25 turns even while fighting.",
			"-1 Evasion from carrying the heavy flask.",
			null, null, 0,
			150, 420
	),
	NO_6512_MIMIC_FANG(
			6512, "Mimic's Fang", 1, ItemSpriteSheet.MIMIC_TOOTH, 0x55BBFF,
			0, 0, 4, 0, 0, 0, 0f, 0,
			"+4 ATK and +10% melee damage. Slaying an enemy restores 2 HP and grants +10 Gold.",
			"You take +10% extra damage from all sources.",
			null, null, 0,
			160, 460
	),

	// ===== HIGH-GRADE NUMBERED (Tier 2: No. 1000 - 4999) =====
	NO_4880_BLOOD_VIAL(
			4880, "Crimson Blood Vial", 2, ItemSpriteSheet.BLOOD_VIAL, 0xCC55FF,
			15, 0, 0, 0, 0, 0, 0f, 0,
			"+15 Max HP. Melee attacks heal you for 12% of damage dealt (minimum 1 HP).",
			"Active skill sacrifices 15% of your current HP.",
			"Blood Surge", "Sacrifice 15% current HP to gain a Barrier worth 30% Max HP and Adrenaline for 6 turns.", 50,
			240, 680
	),
	NO_3715_BERSERKER_SKULL(
			3715, "Berserker's Skull", 2, ItemSpriteSheet.RAT_SKULL, 0xBB44FF,
			0, 0, 5, -3, 0, 0, 0f, 0,
			"+5 ATK. Deal up to +50% bonus melee damage based on your missing HP!",
			"-3 DEF while attuned.",
			null, null, 0,
			260, 740
	),
	NO_2904_AEGIS_STONE(
			2904, "Aegis Stone", 2, ItemSpriteSheet.PETRIFIED_SEED, 0xFF9933,
			20, 0, 0, 6, 0, 0, -0.10f, 0,
			"+20 Max HP, +6 DEF, and -15% incoming damage from all sources.",
			"-10% movement speed while attuned.",
			"Fortress Stance", "Gain heavy Barkskin and Barrier, rooting yourself in place for 2 turns.", 60,
			290, 820
	),
	NO_1842_ABYSS_EYE(
			1842, "Eye of the Abyss", 2, ItemSpriteSheet.EYE_OF_NEWT, 0xFF7722,
			-10, 0, 0, 0, 6, 6, 0f, 0,
			"+6 ACC, +6 EVA, and doubles (2x) Monster Essence drop rate from non-boss foes!",
			"-10 Max HP while gazing through the eye.",
			"Abyssal Sight", "Gain Mind Vision and Awareness for 10 turns, exposing enemies, traps, and secret doors.", 70,
			320, 880
	),

	// ===== THREE-DIGIT MYTHIC NUMBERED (Tier 3: No. 0100 - 0999) =====
	NO_0912_CHRONOS_SUNDIAL(
			912, "Chronos Sundial", 3, ItemSpriteSheet.SUNDIAL, 0xFF4444,
			0, 0, 0, -2, 0, 5, 0.20f, 0,
			"+20% movement speed and +5 EVA. Each turn has a 25% chance to reduce Essence skill cooldowns by an extra turn.",
			"-2 DEF while attuned.",
			"Time Warp", "Gain Haste (8 turns) and Invisibility (4 turns).", 80,
			450, 1250
	),
	NO_0648_CALAMITY_CENSER(
			648, "Censer of Calamity", 3, ItemSpriteSheet.CHAOTIC_CENSER, 0xFF3355,
			0, 0, 8, 0, 0, 0, 0f, 0,
			"+8 ATK and +15% melee damage. 30% chance on hit to inflict Burning, Poison, Chill, Ooze, or Weakness.",
			"10% chance when struck to suffer +20% bonus damage.",
			"Calamity Burst", "Strike all visible enemies for heavy damage and inflict Vulnerable and Weakness.", 65,
			490, 1350
	),
	NO_0377_TITAN_GAUNTLET(
			377, "Titan's War Gauntlet", 3, ItemSpriteSheet.ARTIFACT_ARMBAND, 0xFFCC22,
			30, 2, 6, 4, 0, 0, -0.08f, 0,
			"+2 STR, +30 Max HP, +6 ATK, and +4 DEF!",
			"-8% movement speed from sheer colossal weight.",
			"Earthshaker Slam", "Smash the ground to damage and Paralyze (3 turns) all enemies within 2 tiles.", 60,
			540, 1450
	),
	NO_0109_DEATHLESS_CROWN(
			109, "Sovereign's Deathless Crown", 3, ItemSpriteSheet.CROWN, 0xFFEE88,
			25, 0, 5, 5, 0, 0, 0f, 1,
			"+25 Max HP, +5 ATK, +5 DEF, and +1 Soul Vessel Essence slot! Once every 200 turns, a lethal blow leaves you alive at 25% HP with all debuffs cleansed and a golden Barrier.",
			null,
			null, null, 0,
			620, 1650
	);

	public final int number;
	public final String displayName;
	public final int tier; // 1 = Standard, 2 = High-Grade, 3 = Three-Digit Mythic
	public final int spriteIcon;
	public final int glowColor;

	public final int hpMod;
	public final int strMod;
	public final int atkMod;
	public final int defMod;
	public final int accMod;
	public final int evaMod;
	public final float speedMod;
	public final int extraEssenceSlots;

	public final String effectDesc;
	public final String tradeoffDesc;
	public final String activeName;
	public final String activeDesc;
	public final int activeCooldown;

	public final int sellPrice;
	public final int auctionPrice;

	NumberedItemType(
			int number, String displayName, int tier, int spriteIcon, int glowColor,
			int hpMod, int strMod, int atkMod, int defMod, int accMod, int evaMod, float speedMod, int extraEssenceSlots,
			String effectDesc, String tradeoffDesc,
			String activeName, String activeDesc, int activeCooldown,
			int sellPrice, int auctionPrice
	) {
		this.number = number;
		this.displayName = displayName;
		this.tier = tier;
		this.spriteIcon = spriteIcon;
		this.glowColor = glowColor;
		this.hpMod = hpMod;
		this.strMod = strMod;
		this.atkMod = atkMod;
		this.defMod = defMod;
		this.accMod = accMod;
		this.evaMod = evaMod;
		this.speedMod = speedMod;
		this.extraEssenceSlots = extraEssenceSlots;
		this.effectDesc = effectDesc;
		this.tradeoffDesc = tradeoffDesc;
		this.activeName = activeName;
		this.activeDesc = activeDesc;
		this.activeCooldown = activeCooldown;
		this.sellPrice = sellPrice;
		this.auctionPrice = auctionPrice;
	}

	public String code() {
		return String.format(Locale.ROOT, "No. %04d", number);
	}

	public String shortTag() {
		return "#" + number;
	}

	public String fullTitle() {
		return code() + " " + localizedName();
	}

	public String localizedName() {
		if (!ModLang.isThai()) return displayName;
		switch (this) {
			case NO_9104_SPYGLASS: return "กล้องส่องนักคุ้ย";
			case NO_8421_IRON_DICE: return "ลูกเต๋าหุ้มเหล็ก";
			case NO_7730_SALT_FLASK: return "กระติกเสบียงเกลือ";
			case NO_6512_MIMIC_FANG: return "เขี้ยวมิมิค";
			case NO_4880_BLOOD_VIAL: return "ขวดโลหิตสีชาด";
			case NO_3715_BERSERKER_SKULL: return "กะโหลกเบอร์เซิร์กเกอร์";
			case NO_2904_AEGIS_STONE: return "ศิลาเอจิส";
			case NO_1842_ABYSS_EYE: return "เนตรแห่งห้วงเหว";
			case NO_0912_CHRONOS_SUNDIAL: return "นาฬิกาแดดโครนอส";
			case NO_0648_CALAMITY_CENSER: return "กระถางธูปมหาวิบัติ";
			case NO_0377_TITAN_GAUNTLET: return "ถุงมือศึกไททัน";
			case NO_0109_DEATHLESS_CROWN: return "มงกุฎอมตะแห่งจอมราชัน";
			default: return displayName;
		}
	}

	public String localizedEffect() {
		if (!ModLang.isThai()) return effectDesc;
		switch (this) {
			case NO_9104_SPYGLASS: return "สังหารศัตรูได้รับทองโบนัส (3 + 3×EXP) และเพิ่มโอกาสดรอปเอสเซนส์ 1.5 เท่า";
			case NO_8421_IRON_DICE: return "+3 DEF, +3 ACC โจมตีมีโอกาส 25% สร้างดาเมจเสริม +40%";
			case NO_7730_SALT_FLASK: return "+10 Max HP ฟื้นฟู +1 HP อัตโนมัติทุก 25 เทิร์นแม้ขณะสู้";
			case NO_6512_MIMIC_FANG: return "+4 ATK และตีประชิดแรงขึ้น +10% ฆ่าศัตรูฟื้น 2 HP และได้ทอง +10";
			case NO_4880_BLOOD_VIAL: return "+15 Max HP โจมตีประชิดดูดเลือด 12% ของดาเมจ (อย่างน้อย 1 HP)";
			case NO_3715_BERSERKER_SKULL: return "+5 ATK โจมตีประชิดแรงขึ้นสูงสุด +50% ตามเลือดที่หายไป!";
			case NO_2904_AEGIS_STONE: return "+20 Max HP, +6 DEF และลดดาเมจที่ได้รับทั้งหมด -15%";
			case NO_1842_ABYSS_EYE: return "+6 ACC, +6 EVA และเพิ่มโอกาสดรอปเอสเซนส์จากศัตรูทั่วไปเป็น 2 เท่า!";
			case NO_0912_CHRONOS_SUNDIAL: return "ความเร็วเคลื่อนที่ +20%, +5 EVA และมีโอกาส 25% ทุกเทิร์นที่จะเร่งคูลดาวน์เอสเซนส์เพิ่ม 1 เทิร์น";
			case NO_0648_CALAMITY_CENSER: return "+8 ATK และตีประชิดแรงขึ้น +15% โอกาส 30% เมื่อโจมตีที่จะติดลุกไหม้ พิษ หนาวเย็น เมือกกรด หรืออ่อนแอ";
			case NO_0377_TITAN_GAUNTLET: return "+2 STR, +30 Max HP, +6 ATK และ +4 DEF!";
			case NO_0109_DEATHLESS_CROWN: return "+25 Max HP, +5 ATK, +5 DEF และ +1 สล็อตเอสเซนส์! ทุก 200 เทิร์น หากโดนตีถึงตายจะรอดที่ 25% HP พร้อมล้างดีบัฟและรับโล่สีทอง";
			default: return effectDesc;
		}
	}

	public String localizedTradeoff() {
		if (!ModLang.isThai() || tradeoffDesc == null) return tradeoffDesc;
		switch (this) {
			case NO_8421_IRON_DICE: return "โอกาส 10% ที่การโจมตีจะพลาดจังหวะ เบาลง -20%";
			case NO_7730_SALT_FLASK: return "ลดการหลบหลีก -1 จากน้ำหนักกระติก";
			case NO_6512_MIMIC_FANG: return "ได้รับดาเมจจากทุกแหล่งแรงขึ้น +10%";
			case NO_4880_BLOOD_VIAL: return "สกิลกดใช้ต้องสังเวย HP ปัจจุบัน 15%";
			case NO_3715_BERSERKER_SKULL: return "ลดเกราะ -3 DEF ขณะเชื่อมพลัง";
			case NO_2904_AEGIS_STONE: return "ความเร็วเคลื่อนที่ลดลง -10% ขณะเชื่อมพลัง";
			case NO_1842_ABYSS_EYE: return "ลดพลังชีวิตสูงสุด -10 Max HP ขณะเชื่อมพลัง";
			case NO_0912_CHRONOS_SUNDIAL: return "ลดเกราะ -2 DEF ขณะเชื่อมพลัง";
			case NO_0648_CALAMITY_CENSER: return "โอกาส 10% เมื่อโดนตีที่จะรับดาเมจแรงขึ้น +20%";
			case NO_0377_TITAN_GAUNTLET: return "ความเร็วเคลื่อนที่ลดลง -8% จากน้ำหนักมหาศาล";
			default: return tradeoffDesc;
		}
	}

	public String localizedActiveName() {
		if (!ModLang.isThai() || activeName == null) return activeName;
		switch (this) {
			case NO_9104_SPYGLASS: return "สแกนพื้นที่";
			case NO_4880_BLOOD_VIAL: return "โลหิตพลุ่งพล่าน";
			case NO_2904_AEGIS_STONE: return "ท่าปราการเหล็ก";
			case NO_1842_ABYSS_EYE: return "เนตรห้วงเหว";
			case NO_0912_CHRONOS_SUNDIAL: return "บิดเบือนกาลเวลา";
			case NO_0648_CALAMITY_CENSER: return "ระเบิดมหาวิบัติ";
			case NO_0377_TITAN_GAUNTLET: return "ทุบปฐพีสั่นสะเทือน";
			default: return activeName;
		}
	}

	public String localizedActiveDesc() {
		if (!ModLang.isThai() || activeDesc == null) return activeDesc;
		switch (this) {
			case NO_9104_SPYGLASS: return "รับญาณทิพย์ 6 เทิร์น มองเห็นศัตรูทุกตัวในชั้น";
			case NO_4880_BLOOD_VIAL: return "สังเวย HP ปัจจุบัน 15% เพื่อรับโล่ป้องกัน 30% Max HP และอะดรีนาลีน 6 เทิร์น";
			case NO_2904_AEGIS_STONE: return "รับผิวเปลือกไม้และโล่ป้องกันหนา พร้อมตรึงร่างอยู่กับที่ 2 เทิร์น";
			case NO_1842_ABYSS_EYE: return "รับญาณทิพย์และตระหนักรู้ 10 เทิร์น เผยศัตรู กับดัก และประตูลับ";
			case NO_0912_CHRONOS_SUNDIAL: return "รับเร่งความเร็ว (8 เทิร์น) และล่องหน (4 เทิร์น)";
			case NO_0648_CALAMITY_CENSER: return "โจมตีศัตรูทุกตัวในสายตาอย่างรุนแรง พร้อมทำให้เปราะบางและอ่อนแอ";
			case NO_0377_TITAN_GAUNTLET: return "ทุบพื้นสร้างความเสียหายและทำให้ศัตรูในระยะ 2 ช่องติดอัมพาต 3 เทิร์น";
			default: return activeDesc;
		}
	}

	public String tierLabel() {
		switch (tier) {
			case 1: return ModLang.t("Standard Numbered (4-Digit)", "นัมเบอร์ระดับมาตรฐาน (4 หลัก)");
			case 2: return ModLang.t("High-Grade Numbered (4-Digit)", "นัมเบอร์ระดับสูง (4 หลัก)");
			case 3: return ModLang.t("Mythic Numbered (3-Digit)", "นัมเบอร์ระดับตำนาน (3 หลัก)");
			default: return ModLang.t("Numbered Item", "นัมเบอร์ไอเทม");
		}
	}

	public boolean hasActiveSkill() {
		return activeName != null && activeCooldown > 0;
	}

	// ===== PER-RUN UNIQUENESS REGISTRY =====

	private static final HashSet<NumberedItemType> spawnedThisRun = new HashSet<>();
	private static final String SPAWNED_KEY = "numbered_items_spawned";

	public static void resetRun() {
		spawnedThisRun.clear();
	}

	public static boolean isSpawned(NumberedItemType type) {
		return spawnedThisRun.contains(type);
	}

	public static void markSpawned(NumberedItemType type) {
		if (type != null) {
			spawnedThisRun.add(type);
		}
	}

	public static int remainingCount() {
		return values().length - spawnedThisRun.size();
	}

	public static ArrayList<NumberedItemType> unspawnedList(int maxTier) {
		ArrayList<NumberedItemType> list = new ArrayList<>();
		for (NumberedItemType t : values()) {
			if (!spawnedThisRun.contains(t) && t.tier <= maxTier) {
				list.add(t);
			}
		}
		if (list.isEmpty()) {
			for (NumberedItemType t : values()) {
				if (!spawnedThisRun.contains(t)) {
					list.add(t);
				}
			}
		}
		return list;
	}

	public static NumberedItemType rollUnspawnedForDepth(int depth, boolean allowMythic) {
		int maxTier;
		if (depth <= 5 && !allowMythic) {
			maxTier = 1;
		} else if (depth <= 12 && !allowMythic) {
			maxTier = 2;
		} else {
			maxTier = 3;
		}

		ArrayList<NumberedItemType> pool = unspawnedList(maxTier);
		if (pool.isEmpty()) return null;

		float[] weights = new float[pool.size()];
		for (int i = 0; i < pool.size(); i++) {
			NumberedItemType t = pool.get(i);
			if (t.tier == 1) weights[i] = depth <= 10 ? 5f : 2.5f;
			else if (t.tier == 2) weights[i] = depth <= 10 ? 2.5f : 4f;
			else weights[i] = allowMythic ? 2.0f : (depth >= 16 ? 1.8f : 0.7f);
		}

		return pool.get(Random.chances(weights));
	}

	public static float dropChanceFor(Mob mob) {
		if (mob == null || mob instanceof NPC) return 0f;
		if (mob instanceof YogDzewa) return 1.0f;
		if (mob instanceof DwarfKing) return 0.50f;
		if (mob instanceof Goo || mob instanceof Tengu || mob instanceof DM300) return 0.35f;
		if (mob instanceof Mimic
				|| mob instanceof Statue
				|| mob instanceof YogFist
				|| mob instanceof FetidRat
				|| mob instanceof GreatCrab
				|| mob instanceof GnollTrickster
				|| mob.buff(ChampionEnemy.class) != null) {
			return 0.10f;
		}
		return 0.008f; // 0.8% ultra-rare jackpot on regular mobs
	}

	public static void storeInBundle(Bundle bundle) {
		String[] arr = new String[spawnedThisRun.size()];
		int i = 0;
		for (NumberedItemType t : spawnedThisRun) {
			arr[i++] = t.name();
		}
		bundle.put(SPAWNED_KEY, arr);
	}

	public static void restoreFromBundle(Bundle bundle) {
		spawnedThisRun.clear();
		if (bundle != null && bundle.contains(SPAWNED_KEY)) {
			for (String s : bundle.getStringArray(SPAWNED_KEY)) {
				try {
					spawnedThisRun.add(valueOf(s));
				} catch (IllegalArgumentException ignored) {
				}
			}
		}
	}
}
