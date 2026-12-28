/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public enum EssenceSynergy {

	TITAN_BLOODLINE(
			"Titan Bloodline", "สายเลือดไททัน",
			2,
			20, 0, 3, 0, 0f, 0,
			"+20 Max HP, +3 DEF; Gigantification lasts +5t, deals +10% extra melee dmg & grants Paralysis immunity.",
			"+20 Max HP, +3 DEF; ขยายร่างยักษ์นานขึ้น +5 เทิร์น, ตีประชิดแรงขึ้นเป็น +40% และป้องกันอัมพาต",
			EssenceType.CRAB, EssenceType.GUARD, EssenceType.BRUTE, EssenceType.GOLEM, EssenceType.MIRE_BOAR, EssenceType.ASH_KNIGHT
	),
	SHADOW_STEP(
			"Shadow Step", "ย่างก้าวเงา",
			2,
			0, 0, 0, 4, 0.10f, 0,
			"+10% SPD, +4 EVA; attacks from Invisibility deal +35% ambush damage.",
			"+10% SPD, +4 EVA; โจมตีจากสถานะล่องหนแรงขึ้น +35%",
			EssenceType.RAT, EssenceType.SNAKE, EssenceType.THIEF, EssenceType.MONK, EssenceType.TENGU, EssenceType.MIMIC
	),
	VENOM_LORD(
			"Venom Lord", "เจ้าแห่งพิษกรด",
			2,
			0, 4, 0, 0, 0f, 0,
			"+4 ATK; deal +25% bonus damage to enemies afflicted with Poison or Caustic Ooze.",
			"+4 ATK; โจมตีศัตรูที่ติดพิษหรือเมือกกรดแรงขึ้น +25%",
			EssenceType.SLIME, EssenceType.SPINNER, EssenceType.SCORPIO, EssenceType.GOO
	),
	ARCANE_CONDUIT(
			"Arcane Conduit", "สื่อเวทอาคม",
			2,
			0, 0, 0, 0, 0f, 0,
			"Essence active skills deal +25% bonus damage and cool down 25% faster.",
			"สกิลกดใช้ของเอสเซนส์แรงขึ้น +25% และคูลดาวน์เร็วขึ้น 25%",
			EssenceType.DM100, EssenceType.SHAMAN, EssenceType.ELEMENTAL, EssenceType.WARLOCK, EssenceType.EVIL_EYE
	),
	BLOOD_REAPER(
			"Blood Reaper", "ยมทูตกระหายเลือด",
			2,
			15, 4, 0, 0, 0f, 0,
			"+15 Max HP, +4 ATK; slaying eligible enemies grants +5 Barrier (and +2 HP only if below 50% HP).",
			"+15 Max HP, +4 ATK; สังหารศัตรูรับโล่ป้องกัน +5 (และฟื้น +2 HP เฉพาะเมื่อเลือด <50%)",
			EssenceType.GNOLL, EssenceType.SKELETON, EssenceType.NECROMANCER, EssenceType.BAT, EssenceType.SUCCUBUS, EssenceType.BONE_STALKER, EssenceType.BLOOD_LORD
	),
	SOVEREIGN_DOMINION(
			"Sovereign's Dominion", "อาณาเขตจอมราชัน",
			2,
			0, 0, 0, 0, 0f, 1,
			"+1 Soul Vessel Essence slot, +10% attack damage, and -10% incoming damage from all sources.",
			"+1 สล็อตเอสเซนส์ในภาชนะวิญญาณ, โจมตีแรงขึ้น +10% และลดดาเมจที่รับ -10%",
			EssenceType.GOO, EssenceType.TENGU, EssenceType.DM300, EssenceType.DWARF_KING, EssenceType.YOG
	),
	RIFT_CONQUEROR(
			"Rift Conqueror", "ผู้พิชิตรอยแยก",
			2,
			15, 6, 0, 0, 0f, 0,
			"+15 Max HP, +6 ATK, -12% dmg from Boss/Rift/Elite; slaying Elite/Rift/Boss cuts all Essence Combat CDs by -2 extra!",
			"+15 Max HP, +6 ATK, ลดดาเมจจากบอส/รอยแยก/Elite -12% และฆ่า Elite/Rift/บอส ลดคูลดาวน์แกนทั้งหมดเพิ่ม -2!",
			EssenceType.GOBLIN_WARCHIEF, EssenceType.BLOOD_LORD, EssenceType.ORC_BERSERKER, EssenceType.ABYSSAL_EXECUTIONER
	);

	public final String title;
	public final String titleTh;
	public final int requiredCount;
	public final int hpBonus;
	public final int atkBonus;
	public final int defBonus;
	public final int evaBonus;
	public final float speedBonus;
	public final int extraSlots;
	public final String desc;
	public final String descTh;
	public final List<EssenceType> members;

	EssenceSynergy(
			String title, String titleTh,
			int requiredCount,
			int hpBonus, int atkBonus, int defBonus, int evaBonus, float speedBonus, int extraSlots,
			String desc, String descTh,
			EssenceType... members
	) {
		this.title = title;
		this.titleTh = titleTh;
		this.requiredCount = requiredCount;
		this.hpBonus = hpBonus;
		this.atkBonus = atkBonus;
		this.defBonus = defBonus;
		this.evaBonus = evaBonus;
		this.speedBonus = speedBonus;
		this.extraSlots = extraSlots;
		this.desc = desc;
		this.descTh = descTh;
		this.members = Collections.unmodifiableList(Arrays.asList(members));
	}

	public String displayTitle() {
		return ModLang.t(title, titleTh);
	}

	public String displayDesc() {
		return ModLang.t(desc, descTh);
	}

	public int matchCount(Collection<EssenceType> absorbed) {
		if (absorbed == null || absorbed.isEmpty()) return 0;
		int count = 0;
		for (EssenceType t : members) {
			if (absorbed.contains(t)) {
				count++;
			}
		}
		return count;
	}

	public boolean isActive(Collection<EssenceType> absorbed) {
		return matchCount(absorbed) >= requiredCount;
	}

	public static ArrayList<EssenceSynergy> activeFor(Collection<EssenceType> absorbed) {
		ArrayList<EssenceSynergy> result = new ArrayList<>();
		for (EssenceSynergy syn : values()) {
			if (syn.isActive(absorbed)) {
				result.add(syn);
			}
		}
		return result;
	}

	public String memberNames() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < members.size(); i++) {
			if (i > 0) sb.append(", ");
			sb.append(members.get(i).localizedName().replace(" Essence", "").replace("เอสเซนส์", ""));
		}
		return sb.toString();
	}
}
