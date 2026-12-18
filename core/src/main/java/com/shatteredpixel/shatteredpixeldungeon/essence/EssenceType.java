/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Bat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Brute;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM200;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM300;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DwarfKing;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Ghoul;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Golem;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Goo;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Guard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Monk;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Necromancer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Piranha;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RipperDemon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Scorpio;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Shaman;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Skeleton;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Spinner;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Succubus;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Tengu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Thief;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogDzewa;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public enum EssenceType {

	// ===== RANK 9 (Sewers - Common) =====
	RAT(
			"Rat Essence", 9, ItemSpriteSheet.SHARD,
			5, 0, 0, 0, 2, 0.05f,
			"Scavenger's Nimbleness", "Slightly increases movement speed (+5%) and agility.",
			null, null, 0
	),
	SNAKE(
			"Sewer Snake Essence", 9, ItemSpriteSheet.SHARD,
			0, 0, 0, 2, 4, 0f,
			"Slippery Scales", "Boosts evasion and precision.",
			"Quick Step", "Gain Haste for 4 turns to outmaneuver enemies.", 30
	),
	GNOLL(
			"Gnoll Scout Essence", 9, ItemSpriteSheet.SHARD,
			0, 2, 0, 3, 0, 0f,
			"Pack Hunter", "Deal +15% bonus melee damage against wounded foes (<50% HP).",
			null, null, 0
	),

	// ===== RANK 8 (Upper Labyrinth) =====
	CRAB(
			"Sewer Crab Essence", 8, ItemSpriteSheet.SHARD,
			8, 0, 2, 0, 0, 0f,
			"Chitin Shell", "Hardens your body with natural defense.",
			"Carapace Guard", "Gain Barkskin armor and a protective shield for 8 turns.", 35
	),
	SLIME(
			"Caustic Slime Essence", 8, ItemSpriteSheet.SHARD,
			10, 0, 1, 0, 0, 0f,
			"Ooze Coating", "20% chance on attack to coat the enemy in Caustic Ooze.",
			null, null, 0
	),
	THIEF(
			"Crazy Thief Essence", 8, ItemSpriteSheet.SHARD,
			0, 2, 0, 0, 3, 0f,
			"Mugger's Greed", "Slain enemies grant bonus gold (3 + 3x EXP) directly into your purse.",
			"Shadow Dash", "Vanish into Invisibility for 5 turns.", 45
	),

	// ===== RANK 7 (Prison Tier) =====
	SKELETON(
			"Skeleton Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			10, 3, 0, 0, 0, 0f,
			"Rattling Bones", "Increases raw physical power and toughness.",
			"Bone Shatter", "Detonate bone shards around yourself, damaging all adjacent enemies.", 35
	),
	DM100(
			"DM-100 Automaton Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			0, 0, 3, 4, 0, 0f,
			"Arcane Capacitor", "20% chance on attack to discharge extra lightning damage.",
			null, null, 0
	),
	NECROMANCER(
			"Necromancer Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			12, 3, 0, 0, 0, 0f,
			"Soul Harvest", "Restore 3 HP every time you slay an enemy.",
			null, null, 0
	),
	GUARD(
			"Prison Guard Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			16, 0, 4, 0, 0, 0f,
			"Iron Warden", "Substantially fortifies health and armor.",
			"Iron Chains", "Cripple and Weaken all visible enemies within 4 tiles.", 40
	),

	// ===== RANK 6 (Caves Tier) =====
	BAT(
			"Vampire Bat Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			15, 4, 0, 0, 4, 0f,
			"Blood Leech", "Heal for 15% of melee damage dealt (minimum 1 HP).",
			null, null, 0
	),
	BRUTE(
			"Gnoll Brute Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			26, 7, 0, 0, 0, 0f,
			"Barbarian Blood", "Deal +30% melee damage while below 40% HP!",
			"Behel-la! Warcry", "Unleash a barbarian roar: gain Adrenaline & Bless for 8 turns and terrify nearby foes.", 50
	),
	SHAMAN(
			"Gnoll Shaman Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			14, 4, 0, 6, 0, 0f,
			"Hex Weaver", "20% chance on attack to inflict Weakness or Vulnerability.",
			null, null, 0
	),
	SPINNER(
			"Cave Spinner Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			18, 5, 0, 0, 3, 0f,
			"Venom Fangs", "25% chance on attack to inflict deadly Poison.",
			null, null, 0
	),

	// ===== RANK 5 (Metropolis Tier) =====
	ELEMENTAL(
			"Elemental Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			24, 9, 3, 0, 0, 0f,
			"Primal Surge", "25% chance on attack to inflict Burning or Chill.",
			"Elemental Nova", "Unleash fire and frost in a 3-tile radius around you.", 45
	),
	MONK(
			"Dwarf Monk Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			24, 3, 0, 8, 9, 0.15f,
			"Focus Stance", "Grants +15% movement speed and masterful combat reflexes.",
			null, null, 0
	),
	WARLOCK(
			"Dwarf Warlock Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			22, 9, 6, 0, 0, 0f,
			"Dark Conduit", "25% chance on attack to Weaken the foe and drain 4 HP.",
			null, null, 0
	),
	GOLEM(
			"Dwarf Golem Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			42, 0, 10, 0, 0, 0f,
			"Living Stone", "Imparts immense vitality and rock-hard defense.",
			"Gigantification", "Grow to towering size for 10 turns: +30% melee damage, huge Shield, Barkskin, Bless, and Adrenaline!", 65
	),

	// ===== RANK 4 (Demon Halls Tier) =====
	SUCCUBUS(
			"Succubus Essence", 4, ItemSpriteSheet.EMBER,
			32, 11, 0, 0, 10, 0f,
			"Beguiling Aura", "25% chance when struck to Charm the attacker.",
			"Abyssal Blink", "Gain Haste, Invisibility for 5 turns, and a strong protective Barrier.", 45
	),
	EVIL_EYE(
			"Evil Eye Essence", 4, ItemSpriteSheet.EMBER,
			36, 14, 0, 10, 0, 0f,
			"Deathgaze Resonance", "Sharpens lethal precision and devastating raw destructive force.",
			"Disintegration Ray", "Blast all visible enemies within 5 tiles with high-power arcane beams.", 55
	),
	SCORPIO(
			"Scorpio Essence", 4, ItemSpriteSheet.EMBER,
			38, 13, 0, 0, 9, 0f,
			"Acidic Stinger", "30% chance on attack to Cripple and coat foes in Caustic Ooze.",
			null, null, 0
	),

	// ===== RANK 3 - 1 (Boss Sovereign Essences) =====
	GOO(
			"Primordial Goo Essence", 3, ItemSpriteSheet.ENERGY,
			45, 8, 9, 0, 0, 0f,
			"Water Regeneration", "Regenerate +2 HP every turn while standing in water.",
			"Caustic Surge", "Erupt in caustic sludge, dealing heavy damage and oozing all foes within 2 tiles.", 40
	),
	TENGU(
			"Tengu Assassin Essence", 3, ItemSpriteSheet.ENERGY,
			38, 13, 0, 0, 12, 0.20f,
			"Windwalker", "Increases movement speed by +20% and grants elite evasion.",
			"Smoke Veil", "Gain both Invisibility and Haste for 7 turns.", 45
	),
	DM300(
			"DM-300 Titan Essence", 2, ItemSpriteSheet.ENERGY,
			68, 12, 16, 0, 0, 0f,
			"Overclocked Armor", "Reflect 35% of melee damage taken back onto the attacker.",
			"Supercharge", "Engage overdrive: massive Shield, Adrenaline, and Haste for 10 turns.", 60
	),
	DWARF_KING(
			"Dwarf King Essence", 2, ItemSpriteSheet.ENERGY,
			60, 16, 12, 0, 0, 0f,
			"Crown of Command", "Every kill restores 10 HP and grants +8 Barrier.",
			"Royal Decree", "Terrify, Weaken, and crush all visible enemies with dark sovereign authority.", 55
	),
	YOG(
			"Yog-Dzewa Sovereign Essence", 1, ItemSpriteSheet.ENERGY,
			100, 24, 18, 0, 15, 0f,
			"Old God's Dominion", "Attacks heal 20% of damage dealt and have a 45% chance to inflict Burning, Poison, or Ooze.",
			"Cataclysm", "Annihilate all visible foes with apocalyptic Old God power and cleanse all debuffs.", 60
	);

	public final String displayName;
	public final int rank; // 9 (lowest) to 1 (sovereign)
	public final int spriteIcon;

	public final int hpBonus;
	public final int atkBonus;
	public final int defBonus;
	public final int accBonus;
	public final int evaBonus;
	public final float speedBonus;

	public final String passiveName;
	public final String passiveDesc;
	public final String activeName;
	public final String activeDesc;
	public final int activeCooldown;

	EssenceType(
			String displayName, int rank, int spriteIcon,
			int hpBonus, int atkBonus, int defBonus, int accBonus, int evaBonus, float speedBonus,
			String passiveName, String passiveDesc,
			String activeName, String activeDesc, int activeCooldown
	) {
		this.displayName = displayName;
		this.rank = rank;
		this.spriteIcon = spriteIcon;
		this.hpBonus = hpBonus;
		this.atkBonus = atkBonus;
		this.defBonus = defBonus;
		this.accBonus = accBonus;
		this.evaBonus = evaBonus;
		this.speedBonus = speedBonus;
		this.passiveName = passiveName;
		this.passiveDesc = passiveDesc;
		this.activeName = activeName;
		this.activeDesc = activeDesc;
		this.activeCooldown = activeCooldown;
	}

	public boolean hasActiveSkill() {
		return activeName != null && activeCooldown > 0;
	}

	public String localizedName() {
		if (!ModLang.isThai()) return displayName;
		switch (this) {
			case RAT: return "เอสเซนส์หนูท่อ";
			case SNAKE: return "เอสเซนส์งูท่อระบายน้ำ";
			case GNOLL: return "เอสเซนส์โนลล์ลาดตระเวน";
			case CRAB: return "เอสเซนส์ปูท่อระบายน้ำ";
			case SLIME: return "เอสเซนส์สไลม์กรด";
			case THIEF: return "เอสเซนส์โจรคลั่ง";
			case SKELETON: return "เอสเซนส์โครงกระดูก";
			case DM100: return "เอสเซนส์หุ่นยนต์ DM-100";
			case NECROMANCER: return "เอสเซนส์เนโครแมนเซอร์";
			case GUARD: return "เอสเซนส์ผู้คุมคุก";
			case BAT: return "เอสเซนส์ค้างคาวดูดเลือด";
			case BRUTE: return "เอสเซนส์โนลล์จอมคลั่ง";
			case SHAMAN: return "เอสเซนส์โนลล์หมอผี";
			case SPINNER: return "เอสเซนส์แมงมุมถ้ำ";
			case ELEMENTAL: return "เอสเซนส์ภูตธาตุ";
			case MONK: return "เอสเซนส์นักบวชหมัดคนแคระ";
			case WARLOCK: return "เอสเซนส์วอร์ล็อกคนแคระ";
			case GOLEM: return "เอสเซนส์โกเลมคนแคระ";
			case SUCCUBUS: return "เอสเซนส์ซัคคิวบัส";
			case EVIL_EYE: return "เอสเซนส์ดวงตาปีศาจ";
			case SCORPIO: return "เอสเซนส์แมงป่องอสูร";
			case GOO: return "เอสเซนส์กูว์บรรพกาล";
			case TENGU: return "เอสเซนส์เท็งงุนักฆ่า";
			case DM300: return "เอสเซนส์ไททัน DM-300";
			case DWARF_KING: return "เอสเซนส์ราชาคนแคระ";
			case YOG: return "เอสเซนส์เทพโบราณย็อก-เซวา";
			default: return displayName;
		}
	}

	public String localizedPassiveName() {
		if (!ModLang.isThai()) return passiveName;
		switch (this) {
			case RAT: return "ความคล่องแคล่วของนักคุ้ย";
			case SNAKE: return "เกล็ดลื่นไหล";
			case GNOLL: return "นักล่าเป็นฝูง";
			case CRAB: return "กระดองแข็งแกร่ง";
			case SLIME: return "เคลือบเมือกกรด";
			case THIEF: return "ความโลภของโจร";
			case SKELETON: return "กระดูกสั่นสะท้าน";
			case DM100: return "ตัวเก็บประจุเวท";
			case NECROMANCER: return "เก็บเกี่ยววิญญาณ";
			case GUARD: return "ผู้คุมเกราะเหล็ก";
			case BAT: return "ดูดกลืนโลหิต";
			case BRUTE: return "สายเลือดคนเถื่อน";
			case SHAMAN: return "ผู้ทอคำสาป";
			case SPINNER: return "เขี้ยวพิษ";
			case ELEMENTAL: return "คลื่นพลังธาตุ";
			case MONK: return "ท่วงท่าสมาธิ";
			case WARLOCK: return "สื่อนำความมืด";
			case GOLEM: return "ศิลามีชีวิต";
			case SUCCUBUS: return "ออร่ายั่วยวน";
			case EVIL_EYE: return "คลื่นสายตามรณะ";
			case SCORPIO: return "เหล็กไนกรด";
			case GOO: return "ฟื้นฟูในสายน้ำ";
			case TENGU: return "ผู้ย่างกรายสายลม";
			case DM300: return "เกราะโอเวอร์คล็อก";
			case DWARF_KING: return "มงกุฎแห่งอำนาจ";
			case YOG: return "อำนาจเทพโบราณ";
			default: return passiveName;
		}
	}

	public String localizedPassiveDesc() {
		if (!ModLang.isThai()) return passiveDesc;
		switch (this) {
			case RAT: return "เพิ่มความเร็วเคลื่อนที่ +5% และความคล่องตัว";
			case SNAKE: return "เพิ่มการหลบหลีกและความแม่นยำ";
			case GNOLL: return "โจมตีประชิดแรงขึ้น +15% ใส่ศัตรูที่บาดเจ็บ (<50% HP)";
			case CRAB: return "เสริมความแข็งแกร่งและเกราะธรรมชาติให้ร่างกาย";
			case SLIME: return "โอกาส 20% เมื่อโจมตีที่จะเคลือบเมือกกรดใส่ศัตรู";
			case THIEF: return "สังหารศัตรูได้รับทองโบนัส (3 + 3×EXP) เข้ากระเป๋าทันที";
			case SKELETON: return "เพิ่มพลังโจมตีกายภาพและความอึด";
			case DM100: return "โอกาส 20% เมื่อโจมตีที่จะปล่อยสายฟ้าเสริมดาเมจ";
			case NECROMANCER: return "ฟื้นฟู 3 HP ทุกครั้งที่สังหารศัตรู";
			case GUARD: return "เสริมพลังชีวิตและเกราะป้องกันอย่างมาก";
			case BAT: return "ดูดเลือด 15% จากดาเมจโจมตีประชิด (อย่างน้อย 1 HP)";
			case BRUTE: return "โจมตีประชิดแรงขึ้น +30% เมื่อพลังชีวิตต่ำกว่า 40%!";
			case SHAMAN: return "โอกาส 20% เมื่อโจมตีที่จะทำให้ศัตรูอ่อนแอหรือเปราะบาง";
			case SPINNER: return "โอกาส 25% เมื่อโจมตีที่จะทำให้ศัตรูติดพิษร้ายแรง";
			case ELEMENTAL: return "โอกาส 25% เมื่อโจมตีที่จะติดลุกไหม้หรือหนาวเย็น";
			case MONK: return "เพิ่มความเร็วเคลื่อนที่ +15% และปฏิกิริยาการต่อสู้ชั้นยอด";
			case WARLOCK: return "โอกาส 25% เมื่อโจมตีที่จะทำให้ศัตรูอ่อนแอและดูดเลือด 4 HP";
			case GOLEM: return "มอบพลังชีวิตมหาศาลและเกราะแข็งดุจหินผา";
			case SUCCUBUS: return "โอกาส 25% เมื่อถูกโจมตีที่จะทำให้ผู้โจมตีติดหลงใหล";
			case EVIL_EYE: return "เสริมความแม่นยำสังหารและพลังทำลายล้างมหาศาล";
			case SCORPIO: return "โอกาส 30% เมื่อโจมตีที่จะทำให้ขาพิการและติดเมือกกรด";
			case GOO: return "ฟื้นฟู +2 HP ทุกเทิร์นขณะยืนอยู่ในน้ำ";
			case TENGU: return "เพิ่มความเร็วเคลื่อนที่ +20% และการหลบหลีกขั้นสูง";
			case DM300: return "สะท้อนดาเมจประชิดที่ได้รับ 35% กลับใส่ผู้โจมตี";
			case DWARF_KING: return "ทุกการสังหารฟื้นฟู 10 HP และรับโล่ป้องกัน +8";
			case YOG: return "การโจมตีดูดเลือด 20% และโอกาส 45% ติดลุกไหม้ พิษ หรือเมือกกรด";
			default: return passiveDesc;
		}
	}

	public String localizedActiveName() {
		if (!ModLang.isThai() || activeName == null) return activeName;
		switch (this) {
			case SNAKE: return "ก้าวพริบตา";
			case CRAB: return "เกราะกระดอง";
			case THIEF: return "พุ่งเงา";
			case SKELETON: return "ระเบิดกระดูก";
			case GUARD: return "โซ่ตรวนเหล็ก";
			case BRUTE: return "เสียงคำราม เบเฮลล่า!";
			case ELEMENTAL: return "โนวาธาตุ";
			case GOLEM: return "ขยายร่างยักษ์";
			case SUCCUBUS: return "ย้ายเงาห้วงลึก";
			case EVIL_EYE: return "ลำแสงสลายร่าง";
			case GOO: return "คลื่นเมือกกรด";
			case TENGU: return "ม่านหมอกควัน";
			case DM300: return "โอเวอร์ชาร์จ";
			case DWARF_KING: return "ราชโองการมืด";
			case YOG: return "มหันตภัย";
			default: return activeName;
		}
	}

	public String localizedActiveDesc() {
		if (!ModLang.isThai() || activeDesc == null) return activeDesc;
		switch (this) {
			case SNAKE: return "รับสถานะเร่งความเร็ว 4 เทิร์นเพื่อหลบหลีกศัตรู";
			case CRAB: return "รับเกราะผิวเปลือกไม้และโล่ป้องกัน 8 เทิร์น";
			case THIEF: return "หายตัวเข้าสู่สถานะล่องหน 5 เทิร์น";
			case SKELETON: return "ระเบิดเศษกระดูกสร้างความเสียหายแก่ศัตรูรอบตัว";
			case GUARD: return "ทำให้ศัตรูในสายตาระยะ 4 ช่องติดขาพิการและอ่อนแอ";
			case BRUTE: return "คำรามปลุกคลั่ง: รับอะดรีนาลีนและอวยพร 8 เทิร์น พร้อมข่มขวัญศัตรูใกล้เคียง";
			case ELEMENTAL: return "ปลดปล่อยเปลวไฟและไอเย็นใส่ศัตรูในระยะ 3 ช่องรอบตัว";
			case GOLEM: return "ขยายร่างยักษ์ 10 เทิร์น: ดาเมจประชิด +30%, โล่หนา, ผิวเปลือกไม้, อวยพร และอะดรีนาลีน!";
			case SUCCUBUS: return "รับเร่งความเร็ว, ล่องหน 5 เทิร์น และโล่ป้องกันหนา";
			case EVIL_EYE: return "ยิงลำแสงเวทพลังสูงทะลุทะลวงใส่ศัตรูทุกตัวในสายตาระยะ 5 ช่อง";
			case GOO: return "ระเบิดเมือกกรดสร้างดาเมจหนักและติดเมือกกรดใส่ศัตรูในระยะ 2 ช่อง";
			case TENGU: return "รับทั้งล่องหนและเร่งความเร็ว 7 เทิร์น";
			case DM300: return "เปิดโหมดโอเวอร์ไดรฟ์: โล่ป้องกันมหาศาล, อะดรีนาลีน และเร่งความเร็ว 10 เทิร์น";
			case DWARF_KING: return "โจมตีและทำให้ศัตรูทุกตัวในสายตาหวาดกลัวและอ่อนแอ";
			case YOG: return "ล้างดีบัฟทั้งหมดและทำลายล้างศัตรูทุกตัวในสายตาด้วยพลังเทพโบราณ";
			default: return activeDesc;
		}
	}

	public int rankColor() {
		switch (rank) {
			case 9: return 0xCCCCCC;
			case 8: return 0x44DD66;
			case 7: return 0x44AAFF;
			case 6: return 0xAA55FF;
			case 5: return 0xFFCC33;
			case 4: return 0xFF6622;
			case 3: return 0xFF2244;
			case 2: return 0x33FFFF;
			case 1: return 0xFFEE55;
			default: return 0xFFFFFF;
		}
	}

	public int sellValue() {
		switch (rank) {
			case 9: return 40;
			case 8: return 65;
			case 7: return 100;
			case 6: return 145;
			case 5: return 200;
			case 4: return 275;
			case 3: return 360;
			case 2: return 450;
			case 1: return 600;
			default: return 50;
		}
	}

	public String localizedSource() {
		switch (this) {
			case RAT: return ModLang.t("Sewers (Fl.1-4) - Marsupial Rat", "ท่อระบายน้ำ (ชั้น 1-4) - หนูท่อ");
			case SNAKE: return ModLang.t("Sewers (Fl.1-4) - Sewer Snake", "ท่อระบายน้ำ (ชั้น 1-4) - งูท่อ");
			case GNOLL: return ModLang.t("Sewers (Fl.1-4) - Gnoll Scout", "ท่อระบายน้ำ (ชั้น 1-4) - โนลล์ลาดตระเวน");
			case CRAB: return ModLang.t("Sewers (Fl.3-4) - Crab / Piranha", "ท่อระบายน้ำ (ชั้น 3-4) - ปู / ปิรันยา");
			case SLIME: return ModLang.t("Sewers (Fl.3-4) - Slime", "ท่อระบายน้ำ (ชั้น 3-4) - สไลม์");
			case THIEF: return ModLang.t("Prison (Fl.6-9) - Thief / Mimic", "คุกใต้ดิน (ชั้น 6-9) - โจรคลั่ง / มิมิค");
			case SKELETON: return ModLang.t("Prison (Fl.6-9) - Skeleton", "คุกใต้ดิน (ชั้น 6-9) - โครงกระดูก");
			case DM100: return ModLang.t("Prison/Caves - DM-100 / DM-200", "คุก/ถ้ำ - หุ่น DM-100 / DM-200");
			case NECROMANCER: return ModLang.t("Prison/City - Necromancer / Ghoul / Wraith", "คุก/นครคนแคระ - เนโครแมนเซอร์ / กูล / เรธ");
			case GUARD: return ModLang.t("Prison (Fl.7-9) - Prison Guard", "คุกใต้ดิน (ชั้น 7-9) - ผู้คุมคุก");
			case BAT: return ModLang.t("Caves (Fl.11-14) - Vampire Bat / Swarm", "ถ้ำลึก (ชั้น 11-14) - ค้างคาวดูดเลือด / ฝูงแมลงวัน");
			case BRUTE: return ModLang.t("Caves/Halls - Gnoll Brute / Ripper Demon", "ถ้ำ/โถงปีศาจ - โนลล์จอมคลั่ง / ริปเปอร์");
			case SHAMAN: return ModLang.t("Caves (Fl.11-14) - Gnoll Shaman", "ถ้ำลึก (ชั้น 11-14) - โนลล์หมอผี");
			case SPINNER: return ModLang.t("Caves (Fl.12-14) - Cave Spinner", "ถ้ำลึก (ชั้น 12-14) - แมงมุมถ้ำ");
			case ELEMENTAL: return ModLang.t("Dwarf City (Fl.16-19) - Elemental", "นครคนแคระ (ชั้น 16-19) - ภูตธาตุ");
			case MONK: return ModLang.t("Dwarf City (Fl.16-19) - Dwarf Monk", "นครคนแคระ (ชั้น 16-19) - นักบวชหมัด");
			case WARLOCK: return ModLang.t("Dwarf City (Fl.16-19) - Dwarf Warlock", "นครคนแคระ (ชั้น 16-19) - วอร์ล็อกคนแคระ");
			case GOLEM: return ModLang.t("Dwarf City (Fl.17-19) - Golem / Animated Statue", "นครคนแคระ (ชั้น 17-19) - โกเลม / รูปปั้นมีชีวิต");
			case SUCCUBUS: return ModLang.t("Demon Halls (Fl.21-24) - Succubus", "โถงปีศาจ (ชั้น 21-24) - ซัคคิวบัส");
			case EVIL_EYE: return ModLang.t("Demon Halls (Fl.21-24) - Evil Eye / Yog Fist", "โถงปีศาจ (ชั้น 21-24) - ดวงตาปีศาจ / กำปั้นย็อก");
			case SCORPIO: return ModLang.t("Demon Halls (Fl.22-24) - Scorpio", "โถงปีศาจ (ชั้น 22-24) - แมงป่องอสูร");
			case GOO: return ModLang.t("Boss (Fl.5) - Goo (100% drop)", "บอส (ชั้น 5) - กูว์ (ดรอป 100%)");
			case TENGU: return ModLang.t("Boss (Fl.10) - Tengu (100% drop)", "บอส (ชั้น 10) - เท็งงุ (ดรอป 100%)");
			case DM300: return ModLang.t("Boss (Fl.15) - DM-300 (100% drop)", "บอส (ชั้น 15) - ไททัน DM-300 (ดรอป 100%)");
			case DWARF_KING: return ModLang.t("Boss (Fl.20) - Dwarf King (100% drop)", "บอส (ชั้น 20) - ราชาคนแคระ (ดรอป 100%)");
			case YOG: return ModLang.t("Final Boss (Fl.25) - Yog-Dzewa (100% drop)", "บอสใหญ่ (ชั้น 25) - เทพโบราณย็อก-เซวา (ดรอป 100%)");
			default: return "";
		}
	}

	public String statSummary() {
		StringBuilder sb = new StringBuilder();
		if (hpBonus > 0) appendStat(sb, "+" + hpBonus + " Max HP");
		if (atkBonus > 0) appendStat(sb, "+" + atkBonus + " ATK");
		if (defBonus > 0) appendStat(sb, "+" + defBonus + " DEF");
		if (accBonus > 0) appendStat(sb, "+" + accBonus + " ACC");
		if (evaBonus > 0) appendStat(sb, "+" + evaBonus + " EVA");
		if (speedBonus > 0) appendStat(sb, "+" + Math.round(speedBonus * 100) + "% SPD");
		return sb.toString();
	}

	private static void appendStat(StringBuilder sb, String part) {
		if (sb.length() > 0) sb.append(", ");
		sb.append(part);
	}

	public static EssenceType fromMob(Mob mob) {
		if (mob == null || mob instanceof NPC) return null;

		// Bosses first (most specific)
		if (mob instanceof YogDzewa) return YOG;
		if (mob instanceof DwarfKing) return DWARF_KING;
		if (mob instanceof DM300) return DM300;
		if (mob instanceof Tengu) return TENGU;
		if (mob instanceof Goo) return GOO;

		// Iconic Dimensional Rift Mobs (Goblin Forest & Blood Citadel)
		if (mob instanceof RiftMobs.GoblinWarchief) return BRUTE;
		if (mob instanceof RiftMobs.GoblinShaman) return SHAMAN;
		if (mob instanceof RiftMobs.GoblinRaider || mob instanceof RiftMobs.GoblinTrapper) return GNOLL;
		if (mob instanceof RiftMobs.BloodLord || mob instanceof RiftMobs.CrimsonNoble) return SUCCUBUS;
		if (mob instanceof RiftMobs.VampireKnight) return NECROMANCER;
		if (mob instanceof RiftMobs.BloodBat) return BAT;

		// Demon Halls
		if (mob instanceof YogFist) return EVIL_EYE;
		if (mob instanceof Scorpio) return SCORPIO;
		if (mob instanceof Eye) return EVIL_EYE;
		if (mob instanceof Succubus) return SUCCUBUS;
		if (mob instanceof RipperDemon) return BRUTE;

		// Dwarf City
		if (mob instanceof Golem) return GOLEM;
		if (mob instanceof Warlock) return WARLOCK;
		if (mob instanceof Monk) return MONK;
		if (mob instanceof Elemental) return ELEMENTAL;
		if (mob instanceof Ghoul) return NECROMANCER;

		// Caves
		if (mob instanceof DM200) return DM100;
		if (mob instanceof Spinner) return SPINNER;
		if (mob instanceof Shaman) return SHAMAN;
		if (mob instanceof Brute) return BRUTE;
		if (mob instanceof Bat) return BAT;

		// Prison
		if (mob instanceof Guard) return GUARD;
		if (mob instanceof Necromancer) return NECROMANCER;
		if (mob instanceof DM100) return DM100;
		if (mob instanceof Skeleton) return SKELETON;
		if (mob instanceof Thief) return THIEF;

		// Sewers & Misc
		if (mob instanceof Slime) return SLIME;
		if (mob instanceof Crab) return CRAB;
		if (mob instanceof Gnoll) return GNOLL;
		if (mob instanceof Snake) return SNAKE;
		if (mob instanceof Rat) return RAT;
		if (mob instanceof Swarm) return BAT;
		if (mob instanceof Wraith) return NECROMANCER;
		if (mob instanceof Mimic) return THIEF;
		if (mob instanceof Statue) return GOLEM;
		if (mob instanceof Piranha) return CRAB;

		return null;
	}

	public static boolean isBoss(Mob mob) {
		return mob instanceof Goo
				|| mob instanceof Tengu
				|| mob instanceof DM300
				|| mob instanceof DwarfKing
				|| mob instanceof YogDzewa;
	}

	public static boolean canDropModLoot(Mob mob) {
		if (mob == null || mob instanceof NPC) return false;
		if (mob.EXP > 0 || isBoss(mob)) return true;
		return mob instanceof Mimic
				|| mob instanceof Statue
				|| mob instanceof Piranha
				|| mob instanceof FetidRat
				|| mob instanceof GreatCrab
				|| mob instanceof GnollTrickster
				|| mob instanceof YogFist;
	}

	public static float dropChanceFor(Mob mob) {
		if (isBoss(mob)) return 1.0f;
		if (mob.buff(ChampionEnemy.class) != null
				|| mob instanceof RiftMobs.GoblinWarchief
				|| mob instanceof RiftMobs.BloodLord
				|| mob instanceof FetidRat
				|| mob instanceof GreatCrab
				|| mob instanceof GnollTrickster
				|| mob instanceof Mimic
				|| mob instanceof Statue
				|| mob instanceof YogFist) {
			return 0.50f;
		}
		return 0.05f;
	}

	public static EssenceType randomForDepth(int depth) {
		if (depth <= 4) {
			return Random.element(new EssenceType[]{RAT, SNAKE, GNOLL, CRAB, SLIME});
		} else if (depth <= 9) {
			return Random.element(new EssenceType[]{THIEF, SKELETON, DM100, NECROMANCER, GUARD});
		} else if (depth <= 14) {
			return Random.element(new EssenceType[]{BAT, BRUTE, SHAMAN, SPINNER});
		} else if (depth <= 19) {
			return Random.element(new EssenceType[]{ELEMENTAL, MONK, WARLOCK, GOLEM});
		} else {
			return Random.element(new EssenceType[]{SUCCUBUS, EVIL_EYE, SCORPIO});
		}
	}
}
