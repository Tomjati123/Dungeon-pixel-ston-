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
			12, 3, 0, 0, 3, 0f,
			"Blood Leech", "Heal for 15% of melee damage dealt (minimum 1 HP).",
			null, null, 0
	),
	BRUTE(
			"Gnoll Brute Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			20, 5, 0, 0, 0, 0f,
			"Barbarian Blood", "Deal +30% melee damage while below 40% HP!",
			"Behel-la! Warcry", "Unleash a barbarian roar: gain Adrenaline & Bless for 8 turns and terrify nearby foes.", 50
	),
	SHAMAN(
			"Gnoll Shaman Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			10, 3, 0, 4, 0, 0f,
			"Hex Weaver", "20% chance on attack to inflict Weakness or Vulnerability.",
			null, null, 0
	),
	SPINNER(
			"Cave Spinner Essence", 6, ItemSpriteSheet.EXOTIC_CRYSTALS,
			14, 4, 0, 0, 2, 0f,
			"Venom Fangs", "25% chance on attack to inflict deadly Poison.",
			null, null, 0
	),

	// ===== RANK 5 (Metropolis Tier) =====
	ELEMENTAL(
			"Elemental Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			15, 6, 0, 0, 0, 0f,
			"Primal Surge", "25% chance on attack to inflict Burning or Chill.",
			"Elemental Nova", "Unleash fire and frost in a 3-tile radius around you.", 45
	),
	MONK(
			"Dwarf Monk Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			15, 0, 0, 5, 6, 0.10f,
			"Focus Stance", "Grants +10% movement speed and masterful combat reflexes.",
			null, null, 0
	),
	WARLOCK(
			"Dwarf Warlock Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			14, 6, 4, 0, 0, 0f,
			"Dark Conduit", "25% chance on attack to Weaken the foe and drain 2 HP.",
			null, null, 0
	),
	GOLEM(
			"Dwarf Golem Essence", 5, ItemSpriteSheet.EXOTIC_CRYSTALS,
			28, 0, 7, 0, 0, 0f,
			"Living Stone", "Imparts immense vitality and rock-hard defense.",
			"Gigantification", "Grow to towering size for 10 turns: +30% melee damage, massive Shield, Barkskin, Bless, and Adrenaline!", 65
	),

	// ===== RANK 4 (Demon Halls Tier) =====
	SUCCUBUS(
			"Succubus Essence", 4, ItemSpriteSheet.EMBER,
			20, 7, 0, 0, 6, 0f,
			"Beguiling Aura", "20% chance when struck to Charm the attacker.",
			"Abyssal Blink", "Gain Haste, Invisibility for 4 turns, and a protective Barrier.", 45
	),
	EVIL_EYE(
			"Evil Eye Essence", 4, ItemSpriteSheet.EMBER,
			22, 8, 0, 6, 0, 0f,
			"Deathgaze Resonance", "Sharpens lethal precision and raw destructive force.",
			"Disintegration Ray", "Blast all visible enemies within 5 tiles with pure arcane energy.", 55
	),
	SCORPIO(
			"Scorpio Essence", 4, ItemSpriteSheet.EMBER,
			24, 8, 0, 0, 5, 0f,
			"Acidic Stinger", "30% chance on attack to Cripple and coat foes in Caustic Ooze.",
			null, null, 0
	),

	// ===== RANK 3 - 1 (Boss Sovereign Essences) =====
	GOO(
			"Primordial Goo Essence", 3, ItemSpriteSheet.ENERGY,
			25, 4, 5, 0, 0, 0f,
			"Water Regeneration", "Regenerate +1 HP every turn while standing in water.",
			"Caustic Surge", "Erupt in caustic sludge, damaging and oozing all foes within 2 tiles.", 40
	),
	TENGU(
			"Tengu Assassin Essence", 3, ItemSpriteSheet.ENERGY,
			20, 8, 0, 0, 8, 0.15f,
			"Windwalker", "Increases movement speed by +15% and elevates evasion.",
			"Smoke Veil", "Gain both Invisibility and Haste for 6 turns.", 45
	),
	DM300(
			"DM-300 Titan Essence", 2, ItemSpriteSheet.ENERGY,
			40, 6, 10, 0, 0, 0f,
			"Overclocked Armor", "Reflect 25% of melee damage taken back onto the attacker.",
			"Supercharge", "Engage overdrive: massive Shield, Adrenaline, and Haste for 8 turns.", 60
	),
	DWARF_KING(
			"Dwarf King Essence", 2, ItemSpriteSheet.ENERGY,
			35, 10, 7, 0, 0, 0f,
			"Crown of Command", "Every kill restores 6 HP and grants +5 Barrier.",
			"Royal Decree", "Terrify, Weaken, and strike all visible enemies with dark authority.", 55
	),
	YOG(
			"Yog-Dzewa Sovereign Essence", 1, ItemSpriteSheet.ENERGY,
			60, 15, 12, 0, 10, 0f,
			"Old God's Dominion", "Attacks heal 15% of damage dealt and inflict Burning, Poison, or Ooze.",
			"Cataclysm", "Annihilate all visible foes with apocalyptic power and cleanse all debuffs.", 60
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
