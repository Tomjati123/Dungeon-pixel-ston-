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
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.NewLabyrinthMobs;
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
			null, null, 0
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
			"Predator's Lunge", "Lunge to a visible enemy within 3 tiles for a guaranteed crit, but suffer Vulnerable (3t). Cost: 40 Hunger, Strain +2. [CBT CD]", 18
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
			"Arc Discharge", "Chain lightning hits up to 3 foes (4 tiles). Standing in water shocks you for 10% Max HP! Cost: 35 Hunger, Strain +2. [CBT CD]", 14
	),
	NECROMANCER(
			"Necromancer Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			12, 3, 0, 0, 0, 0f,
			"Soul Harvest", "Gain +4 temporary Barrier per kill (max 15% Max HP; no direct healing).",
			"Corpse Detonation", "Blast foes within 2 tiles (Cripple/Weakness) + Barrier +8/hit (cap 15% HT). Cost: 12% Max HP, Strain +2. [CBT CD]", 16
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
			"Blood Thirst", "Heal 10% of melee damage (min 1 HP) ONLY vs Bleeding foes or while below 50% HP.",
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
			"Venom Web", "Roots & heavily Poisons nearest visible foe (4 tiles), but Slows you (2t). Cost: 45 Hunger, Strain +2. [CBT CD]", 14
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
			"Iron Counter", "Stance (2t): -70% next melee hit & counter-crit, but +25% ranged/magic DMG taken. Cost: 40 Hunger, Strain +3. [CBT CD]", 14
	),
	WARLOCK(
			"Dwarf Warlock Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			22, 9, 6, 0, 0, 0f,
			"Dark Conduit", "25% chance on attack to Weaken the foe and drain 4 HP.",
			"Soul Siphon", "Mark a foe (Hex/Vuln 5t, 5 tiles). Slaying it reduces all Essence CDs by 4! Cost: 10% Max HP, Strain +3. [CBT CD]", 16
	),
	GOLEM(
			"Dwarf Golem Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			42, 0, 10, 0, 0, 0f,
			"Living Stone", "Imparts immense vitality and rock-hard defense.",
			"Gigantification", "Grow for 6t: +35% melee DMG, Barkskin & Paralysis immunity, but -30% EVA, -25% SPD, then Exhausted (4t). Cost: 80 Hunger, Strain +3. [CBT CD]", 28
	),

	// ===== RANK 4 (Demon Halls Tier) =====
	SUCCUBUS(
			"Succubus Essence", 4, ItemSpriteSheet.EMBER,
			32, 11, 0, 0, 10, 0f,
			"Beguiling Aura", "25% chance when struck to Charm the attacker.",
			"Blood Oath", "Sacrifice 30% current HP for +50% DMG & Charm/Paralysis immunity (5t). Kills restore 15% Max HP. Strain +3. [CBT CD]", 24
	),
	EVIL_EYE(
			"Evil Eye Essence", 4, ItemSpriteSheet.EMBER,
			36, 14, 0, 10, 0, 0f,
			"Deathgaze Resonance", "Sharpens lethal precision and devastating raw destructive force.",
			"Disintegration Ray", "Fire a targeted piercing beam at one line of foes (up to 5 tiles). Cost: 15% Max HP, Strain +3. [CBT CD]", 22
	),
	SCORPIO(
			"Scorpio Essence", 4, ItemSpriteSheet.EMBER,
			38, 13, 0, 0, 9, 0f,
			"Acidic Stinger", "30% chance on attack to Cripple and coat foes in Caustic Ooze.",
			"Acid Barrage", "Line shot (5 tiles) ignoring armor + Ooze/Cripple, recoils 1 tile (no chasm). Cost: 12% Max HP + 40 Hunger, Strain +3. [CBT CD]", 15
	),

	// ===== 8 NEW HARDCORE ESSENCES (TOTAL: 34) =====
	MIRE_BOAR(
			"Mire Boar Essence", 8, ItemSpriteSheet.SHARD,
			12, 3, 0, 0, 0, 0f,
			"Momentum Tusk", "Deal +15% melee damage after moving on your previous turn.",
			"Tusker Charge", "Charge a foe within 3 tiles + Knockback (no chasm); hitting a wall inflicts Vertigo (2t). Cost: 35 Hunger, Strain +2. [CBT CD]", 14
	),
	MIMIC(
			"Mimic Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			10, 4, 0, 0, 2, 0f,
			"Greedy Maw", "+25% gold drops; 10% on hit for 2-6 bonus gold, 5% foe gains Adrenaline (1t).",
			"Gamble Bite", "45% crit 1.8x + gold / 30% hit + Barrier 10 / 25% 1.4x but self-bite 10% HT + Bleeding (3t). Cost: 30 Hunger, Strain +2. [CBT CD]", 16
	),
	BONE_STALKER(
			"Bone Stalker Essence", 7, ItemSpriteSheet.OBLIVION_SHARD,
			14, 5, 0, 0, 0, 0f,
			"Marrow Shards", "40% chance on ambush/heavy hits to inflict Bleeding.",
			"Bone Lance", "Pierce foes in a 4-tile line (50% armor pierce + Bleeding). Cost: 10% Max HP, Strain +2. [CBT CD]", 14
	),
	GOBLIN_WARCHIEF(
			"Goblin Warchief Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			20, 6, 0, 0, 0, 0f,
			"Tribal Fury", "Taking a hit empowers your next melee strike by +20%.",
			"Warchief's Roar", "5t: +30% DMG, Terror/Charm immunity, push adjacent foes; then Exhausted (3t). Cost: 15% current HP, Strain +3. [CBT CD]", 18
	),
	ORC_BERSERKER(
			"Orc Berserker Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			28, 7, 0, 0, 0, 0f,
			"Unyielding Rage", "Deal up to +35% melee damage as your HP drops.",
			"Last Stand", "Cannot die (HP floor 1) + +40% DMG for 2t, then Exhausted & Bleeding (4t)! Cost: 100 Hunger, Strain +4. [CBT CD]", 24
	),
	ASH_KNIGHT(
			"Ash Knight Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			32, 0, 8, 0, 0, 0f,
			"Cinder Plate", "-50% fire damage taken; 25% chance when hit in melee to inflict Ash Burn (safe for scrolls).",
			"Ashen Cleave", "Scorch enemies within 3 tiles + Ash Burn, burns yourself 2t. Cost: 60 Hunger, Strain +3. [CBT CD]", 16
	),
	BLOOD_LORD(
			"Blood Lord Essence", 4, ItemSpriteSheet.EMBER,
			30, 10, 0, 0, 0, 0f,
			"Crimson Aristocrat", "+30% damage vs Bleeding foes and gain +4 Barrier on hit.",
			"Sanguine Pact", "Blood wave (2 tiles) inflicts heavy Bleeding & heals 15% of damage dealt. Cost: 20% Max HP, Strain +3. [CBT CD]", 20
	),
	ABYSSAL_EXECUTIONER(
			"Abyssal Executioner Essence", 4, ItemSpriteSheet.EMBER,
			30, 14, 0, 0, 0, 0f,
			"Guillotine Edge", "+40% damage vs foes below 35% HP (15% instant kill on normal mobs <15% HP).",
			"Decapitate", "Execute adjacent foe up to 2.2x missing HP, but suffer Vulnerable (3t)! Cost: 18% Max HP, Strain +4. [CBT CD]", 18
	),

	// ===== RANK 3 - 1 (Boss Sovereign Essences) =====
	GOO(
			"Primordial Goo Essence", 3, ItemSpriteSheet.ENERGY,
			45, 8, 9, 0, 0, 0f,
			"Tidal Resilience", "In water: -15% incoming damage & faster fire/ooze cleansing. Slaying foes in water heals +3 HP.",
			"Caustic Surge", "Erupt in caustic sludge, dealing heavy damage and oozing all foes within 2 tiles. Strain +4. [CBT CD]", 20
	),
	TENGU(
			"Tengu Assassin Essence", 3, ItemSpriteSheet.ENERGY,
			38, 13, 0, 0, 12, 0.20f,
			"Windwalker", "Increases movement speed by +20% and grants elite evasion.",
			"Smoke Veil", "Vanish into Invisibility for 2 turns (no Haste). Cost: 50 Hunger, Strain +4. [CBT CD]", 24
	),
	DM300(
			"DM-300 Titan Essence", 2, ItemSpriteSheet.ENERGY,
			68, 12, 16, 0, 0, 0f,
			"Overclocked Armor", "Reflect 20% of melee damage taken while shielded (Barrier/Barkskin) or above 40% HP.",
			"Overclock Slam", "Slam a 3x3 area for heavy damage + Knockback, then suffer Slow (3t). Cost: 10% Max HP, Strain +4. [CBT CD]", 26
	),
	DWARF_KING(
			"Dwarf King Essence", 2, ItemSpriteSheet.ENERGY,
			60, 16, 12, 0, 0, 0f,
			"Crown of Command", "Normal kills grant +8 Barrier (no heal). Elite/Rift/Boss kills restore +5 HP.",
			"Royal Decree", "Terrify, Weaken, and crush enemies within 3 tiles. Cost: 15% Max HP, Strain +4. [CBT CD]", 26
	),
	YOG(
			"Yog-Dzewa Sovereign Essence", 1, ItemSpriteSheet.ENERGY,
			100, 24, 18, 0, 15, 0f,
			"Old God's Hunger", "35% chance to inflict Burn/Poison/Ooze. Heal 12% ONLY vs debuffed foes. Hunger drains +20% faster.",
			"Cataclysm", "Devastate foes within 3 tiles (no Cleanse), but suffer Vertigo & Blind (2t). Cost: 25% current HP, Strain +4. [CBT CD]", 30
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
			case MIRE_BOAR: return "เอสเซนส์หมูป่าหนองน้ำ";
			case MIMIC: return "เอสเซนส์มิมิคจอมตะกละ";
			case BONE_STALKER: return "เอสเซนส์นักล่าโครงกระดูก";
			case GOBLIN_WARCHIEF: return "เอสเซนส์ขุนพลก็อบลิน";
			case ORC_BERSERKER: return "เอสเซนส์ออร์คคลั่ง";
			case ASH_KNIGHT: return "เอสเซนส์อัศวินเถ้าถ่าน";
			case BLOOD_LORD: return "เอสเซนส์จอมโลหิต";
			case ABYSSAL_EXECUTIONER: return "เอสเซนส์เพชฌฆาตอเวจี";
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
			case MIRE_BOAR: return "เขี้ยวพุ่งชน";
			case MIMIC: return "ปากตะกละเสี่ยงโชค";
			case BONE_STALKER: return "เศษกระดูกสังหาร";
			case GOBLIN_WARCHIEF: return "โทสะชนเผ่า";
			case ORC_BERSERKER: return "คลั่งไม่ยอมสยบ";
			case ASH_KNIGHT: return "เกราะเถ้าถ่าน";
			case BLOOD_LORD: return "ขุนนางโลหิต";
			case ABYSSAL_EXECUTIONER: return "คมกิโยติน";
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
			case NECROMANCER: return "สังหารศัตรูได้รับโล่ชั่วคราว +4 (สูงสุด 15% Max HP, ไม่ฮีล HP จริง)";
			case GUARD: return "เสริมพลังชีวิตและเกราะป้องกันอย่างมาก";
			case BAT: return "ดูดเลือด 10% (ขั้นต่ำ 1 HP) เฉพาะเมื่อศัตรูติดเลือดออกหรือผู้เล่นเลือด <50%";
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
			case GOO: return "ยืนในน้ำลดดาเมจ -15% และดับไฟ/กรดไว 2x; สังหารศัตรูในน้ำฟื้น +3 HP";
			case TENGU: return "เพิ่มความเร็วเคลื่อนที่ +20% และการหลบหลีกขั้นสูง";
			case DM300: return "สะท้อนดาเมจประชิด 20% เมื่อมีโล่/ผิวเปลือกไม้ หรือเลือด >40%";
			case DWARF_KING: return "ฆ่ามอนปกติได้โล่ +8 (ไม่ฮีล) / ฆ่า Elite, Rift หรือบอสฟื้น +5 HP";
			case YOG: return "โอกาส 35% ติดไฟ/พิษ/กรด; ดูดเลือด 12% เฉพาะศัตรูที่ติดดีบัฟ; หิวไวขึ้น +20%";
			case MIRE_BOAR: return "โจมตีประชิดแรงขึ้น +15% หลังเดินในเทิร์นก่อนหน้า";
			case MIMIC: return "ทองดรอป +25%; โจมตีมีโอกาส 10% ได้ทอง 2-6g หรือ 5% ศัตรูติดคลั่ง 1t";
			case BONE_STALKER: return "โอกาส 40% เมื่อโจมตีหนัก/ลอบโจมตีที่จะติดเลือดออก";
			case GOBLIN_WARCHIEF: return "เมื่อโดนตี การโจมตีประชิดครั้งถัดไปแรงขึ้น +20%";
			case ORC_BERSERKER: return "ยิ่งเลือดเหลือน้อย ยิ่งตีประชิดแรงขึ้น (สูงสุด +35%)";
			case ASH_KNIGHT: return "ลดดาเมจไฟ 50%; โอกาส 25% เมื่อโดนตีประชิดที่จะเผาเถ้าถ่าน (ไม่เผาคัมภีร์)";
			case BLOOD_LORD: return "ตีศัตรูที่ติดเลือดออกแรงขึ้น +30% และได้โล่ +4";
			case ABYSSAL_EXECUTIONER: return "ตีศัตรูเลือด <35% แรงขึ้น +40% (มอนปกติ <15% โอกาส 15% ตายทันที)";
			default: return passiveDesc;
		}
	}

	public String localizedActiveName() {
		if (!ModLang.isThai() || activeName == null) return activeName;
		switch (this) {
			case SNAKE: return null;
			case CRAB: return "เกราะกระดอง";
			case THIEF: return "พุ่งขย้ำนักล่า";
			case SKELETON: return "ระเบิดกระดูก";
			case DM100: return "คายประจุสายฟ้า";
			case NECROMANCER: return "ระเบิดซากวิญญาณ";
			case GUARD: return "โซ่ตรวนเหล็ก";
			case BRUTE: return "เสียงคำราม เบเฮลล่า!";
			case SPINNER: return "ใยพิษพันธนาการ";
			case ELEMENTAL: return "โนวาธาตุ";
			case MONK: return "ตั้งรับสวนกลับ";
			case WARLOCK: return "สาปสูบวิญญาณ";
			case GOLEM: return "ขยายร่างยักษ์";
			case SUCCUBUS: return "พันธสัญญาโลหิต";
			case EVIL_EYE: return "ลำแสงสลายร่าง";
			case SCORPIO: return "ห่าฝนกรดเจาะเกราะ";
			case GOO: return "คลื่นเมือกกรด";
			case TENGU: return "ม่านหมอกควัน";
			case DM300: return "โอเวอร์คล็อกสแลม";
			case DWARF_KING: return "ราชโองการมืด";
			case YOG: return "มหันตภัย";
			case MIRE_BOAR: return "หมูป่าพุ่งทะลวง";
			case MIMIC: return "เขี้ยวหีบเสี่ยงโชค";
			case BONE_STALKER: return "หอกกระดูกทะลวง";
			case GOBLIN_WARCHIEF: return "เสียงคำรามขุนพล";
			case ORC_BERSERKER: return "ยืนหยัดครั้งสุดท้าย";
			case ASH_KNIGHT: return "ฟาดเพลิงเถ้าถ่าน";
			case BLOOD_LORD: return "พันธสัญญาโลหิตแดง";
			case ABYSSAL_EXECUTIONER: return "ประหารตัดเศียร";
			default: return activeName;
		}
	}

	public String localizedActiveDesc() {
		if (!ModLang.isThai() || activeDesc == null) return activeDesc;
		switch (this) {
			case SNAKE: return null;
			case CRAB: return "รับเกราะผิวเปลือกไม้และโล่ป้องกัน 8 เทิร์น [CD ลดเฉพาะตอนสู้]";
			case THIEF: return "พุ่งตีศัตรูในสายตาระยะ 3 ช่อง (ติดคริ) แต่ติดเปราะบาง 3 เทิร์น (หิว +40, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case SKELETON: return "ระเบิดเศษกระดูกสร้างความเสียหายแก่ศัตรูรอบตัว [CD ลดเฉพาะตอนสู้]";
			case DM100: return "ชิ่งสายฟ้า 3 ตัว (4 ช่อง) แต่ยืนในน้ำช็อตตัวเอง 10% HT (หิว +35, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case NECROMANCER: return "ระเบิดรัศมี 2 ช่อง + ขาพิการ/อ่อนแอ + โล่ +8/ตัว (เพดาน 15% HT, จ่าย 12% HT, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case GUARD: return "ทำให้ศัตรูในสายตาระยะ 4 ช่องติดขาพิการและอ่อนแอ [CD ลดเฉพาะตอนสู้]";
			case BRUTE: return "คำรามปลุกคลั่ง: รับอะดรีนาลีนและอวยพร 8 เทิร์น พร้อมข่มขวัญศัตรูใกล้เคียง [CD ลดเฉพาะตอนสู้]";
			case SPINNER: return "ตรึงขา (Roots 4t) + พิษหนักระยะ 4 ช่อง แต่ตัวเองช้าลง 2t (หิว +45, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case ELEMENTAL: return "ปลดปล่อยเปลวไฟและไอเย็นใส่ศัตรูในระยะ 3 ช่องรอบตัว [CD ลดเฉพาะตอนสู้]";
			case MONK: return "ตั้งท่า 2t: ลดดาเมจประชิด 70% + สวนคริ แต่โดนเวทแรง +25% (หิว +40, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case WARLOCK: return "สาปศัตรู (Hex/เปราะ 5t) ฆ่าได้ลด CD แกนทั้งหมด -4 (จ่าย 10% HT, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case GOLEM: return "ขยายร่างยักษ์ 6 เทิร์น: ดาเมจ +35%, ผิวเปลือกไม้, กันอัมพาต แต่หลบหลีก -30%, ช้า 0.75x และหมดเวลาติดอ่อนล้าหนัก 4t (หิว +80, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case SUCCUBUS: return "สละ 30% HP ปัจจุบัน รับดาเมจ +50% และกันเสน่ห์/อัมพาต 5t (ฆ่าได้คืน 15% Max HP, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case EVIL_EYE: return "ยิงลำแสงเส้นตรง 1 แนว (ระยะ 5 ช่อง) จ่าย 15% Max HP, Strain +3 [CD ลดเฉพาะตอนสู้]";
			case SCORPIO: return "ยิงกรดเส้นตรง 5 ช่อง เจาะเกราะ 100% + กระเด้งถอย 1 ช่อง (กันตกเหว, จ่าย 12% HT + หิว 40, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case GOO: return "ระเบิดเมือกกรดสร้างดาเมจหนักและติดเมือกกรดใส่ศัตรูในระยะ 2 ช่อง (Strain +4) [CD ลดเฉพาะตอนสู้]";
			case TENGU: return "หายตัวล่องหน 2 เทิร์น (ไม่มีเร่งความเร็ว) จ่ายความหิว +50, Strain +4 [CD ลดเฉพาะตอนสู้]";
			case DM300: return "ทุบพื้น 3×3 ดาเมจหนัก + ผลักกระเด็น แต่ติดเชื่องช้า 3t (จ่าย 10% Max HP, Strain +4) [CD ลดเฉพาะตอนสู้]";
			case DWARF_KING: return "โจมตีและข่มขวัญศัตรูในระยะ 3 ช่อง (จ่าย 15% Max HP, Strain +4) [CD ลดเฉพาะตอนสู้]";
			case YOG: return "ระเบิดพลังเทพโบราณระยะ 3 ช่อง (ไม่ล้างดีบัฟ) ติดมึนงง/ตาบอด 2t (จ่าย 25% HP ปัจจุบัน, Strain +4) [CD ลดเฉพาะตอนสู้]";
			case MIRE_BOAR: return "พุ่งชนระยะ 3 ช่อง + ผลักกระเด็น (กันตกเหว, ชนกำแพงติดมึน 2t, หิว +35, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case MIMIC: return "สุ่มกัด: 45% คริ 1.8x+ทอง / 30% โล่ +10 / 25% กัด 1.4x แต่กัดมือตัวเอง 10% HT+เลือดออก 3t (หิว +30, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case BONE_STALKER: return "ปาหอกกระดูกเส้นตรง 4 ช่อง (เจาะเกราะ 50% + เลือดออก, จ่าย 10% HT, Strain +2) [CD ลดเฉพาะตอนสู้]";
			case GOBLIN_WARCHIEF: return "คลั่ง 5t (+30% DMG, กันหวาดกลัว/เสน่ห์, ผลักรอบตัว) จบติดอ่อนล้า 3t (จ่าย 15% HP, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case ORC_BERSERKER: return "ไม่ตาย 2t (HP>=1) + ตีแรง +40% หมดเวลาติดอ่อนล้าและเลือดออก 4t! (หิว +100, Strain +4) [CD ลดเฉพาะตอนสู้]";
			case ASH_KNIGHT: return "ฟาดเพลิงระยะ 3 ช่อง + เผาเถ้าถ่าน (ไม่เผาคัมภีร์) เผาตัวเอง 2t (หิว +60, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case BLOOD_LORD: return "คลื่นเลือด 2 ช่อง ติดเลือดออกหนัก + ดูดเลือด 15% (จ่าย 20% HT, Strain +3) [CD ลดเฉพาะตอนสู้]";
			case ABYSSAL_EXECUTIONER: return "ฟันประหารสูงสุด 2.2x ตามเลือดที่หาย แต่ติดเปราะบาง 3t! (จ่าย 18% HT, Strain +4) [CD ลดเฉพาะตอนสู้]";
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
			case MIRE_BOAR: return ModLang.t("Sewers (Fl.2-4) - Mire Boar", "ท่อระบายน้ำ (ชั้น 2-4) - หมูป่าหนองน้ำ");
			case MIMIC: return ModLang.t("All Floors - Mimic", "ทุกชั้น - หีบปีศาจมิมิค");
			case BONE_STALKER: return ModLang.t("Prison (Fl.6-9) - Bone Stalker", "คุกใต้ดิน (ชั้น 6-9) - นักล่าโครงกระดูก");
			case GOBLIN_WARCHIEF: return ModLang.t("Rift Boss (Goblin Forest) - Goblin Warchief", "บอสรอยแยก (ป่าก็อบลิน) - ขุนพลก็อบลิน");
			case ORC_BERSERKER: return ModLang.t("Caves (Fl.11-14) - Orc Berserker", "ถ้ำลึก (ชั้น 11-14) - ออร์คคลั่ง");
			case ASH_KNIGHT: return ModLang.t("Dwarf City (Fl.16-19) - Ash Knight", "นครคนแคระ (ชั้น 16-19) - อัศวินเถ้าถ่าน");
			case BLOOD_LORD: return ModLang.t("Rift Boss (Blood Citadel) - Blood Lord", "บอสรอยแยก (ปราสาทโลหิต) - จอมโลหิต");
			case ABYSSAL_EXECUTIONER: return ModLang.t("Demon Halls (Fl.21-24) - Abyssal Executioner", "โถงปีศาจ (ชั้น 21-24) - เพชฌฆาตอเวจี");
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

		// New Labyrinth Zone Monsters (check BEFORE base classes!)
		if (mob instanceof NewLabyrinthMobs.AbyssalExecutioner) return ABYSSAL_EXECUTIONER;
		if (mob instanceof NewLabyrinthMobs.AshKnight) return ASH_KNIGHT;
		if (mob instanceof NewLabyrinthMobs.OrcBerserker) return ORC_BERSERKER;
		if (mob instanceof NewLabyrinthMobs.BoneStalker) return BONE_STALKER;
		if (mob instanceof NewLabyrinthMobs.MireBoar) return MIRE_BOAR;

		// Iconic Dimensional Rift Mobs (Goblin Forest & Blood Citadel)
		if (mob instanceof RiftMobs.GoblinWarchief) return GOBLIN_WARCHIEF;
		if (mob instanceof RiftMobs.GoblinShaman) return SHAMAN;
		if (mob instanceof RiftMobs.GoblinRaider || mob instanceof RiftMobs.GoblinTrapper) return GNOLL;
		if (mob instanceof RiftMobs.BloodLord) return BLOOD_LORD;
		if (mob instanceof RiftMobs.CrimsonNoble) return SUCCUBUS;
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
		if (mob instanceof Mimic) return MIMIC;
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
			return Random.element(new EssenceType[]{RAT, SNAKE, GNOLL, CRAB, SLIME, MIRE_BOAR});
		} else if (depth <= 9) {
			return Random.element(new EssenceType[]{THIEF, SKELETON, DM100, NECROMANCER, GUARD, BONE_STALKER, MIMIC});
		} else if (depth <= 14) {
			return Random.element(new EssenceType[]{BAT, BRUTE, SHAMAN, SPINNER, ORC_BERSERKER});
		} else if (depth <= 19) {
			return Random.element(new EssenceType[]{ELEMENTAL, MONK, WARLOCK, GOLEM, ASH_KNIGHT});
		} else {
			return Random.element(new EssenceType[]{SUCCUBUS, EVIL_EYE, SCORPIO, ABYSSAL_EXECUTIONER});
		}
	}
}
