/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BarbarianTotem;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.numbered.HeroNumberedItems;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HeroEssences extends Buff {

	{
		revivePersists = true;
	}

	public static final int MAX_BONUS_SLOTS = 2;

	private final ArrayList<EssenceType> absorbed = new ArrayList<>();
	private final HashMap<EssenceType, Integer> cooldowns = new HashMap<>();
	private int bonusSlots = 0;

	private static final String ABSORBED = "absorbed_essences";
	private static final String CD_KEYS = "cd_keys";
	private static final String CD_VALS = "cd_vals";
	private static final String BONUS_SLOTS = "bonus_slots";

	public static HeroEssences get(Hero hero) {
		if (hero == null) return null;
		HeroEssences he = hero.buff(HeroEssences.class);
		if (he == null) {
			he = Buff.affect(hero, HeroEssences.class);
		}
		return he;
	}

	public static HeroEssences peek(Hero hero) {
		return hero == null ? null : hero.buff(HeroEssences.class);
	}

	public static boolean canAbsorbEssences(Hero hero) {
		return hero == null || hero.heroClass != HeroClass.MAGE;
	}

	public int baseSlots(Hero hero) {
		if (!canAbsorbEssences(hero)) return 0;
		int lvl = hero == null ? 1 : hero.lvl;
		return 1 + (lvl / 5);
	}

	public int bonusSlots() {
		return bonusSlots;
	}

	public boolean addBonusSlot(Hero hero) {
		if (!canAbsorbEssences(hero) || bonusSlots >= MAX_BONUS_SLOTS) {
			return false;
		}
		bonusSlots++;
		return true;
	}

	public int maxSlots(Hero hero) {
		if (!canAbsorbEssences(hero)) return 0;
		int synSlots = 0;
		for (EssenceSynergy syn : activeSynergies()) {
			synSlots += syn.extraSlots;
		}
		return baseSlots(hero) + bonusSlots + synSlots + HeroNumberedItems.extraEssenceSlots(hero);
	}

	public int nextSlotLevel(Hero hero) {
		if (!canAbsorbEssences(hero)) return -1;
		int lvl = hero == null ? 1 : hero.lvl;
		int next = ((lvl / 5) + 1) * 5;
		return next <= Hero.MAX_LEVEL ? next : -1;
	}

	public ArrayList<EssenceSynergy> activeSynergies() {
		return EssenceSynergy.activeFor(absorbed);
	}

	public boolean hasSynergy(EssenceSynergy syn) {
		return syn != null && syn.isActive(absorbed);
	}

	public String activeSynergiesText() {
		ArrayList<EssenceSynergy> active = activeSynergies();
		if (active.isEmpty()) return ModLang.t("None", "ไม่มี");
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < active.size(); i++) {
			if (i > 0) sb.append(", ");
			sb.append(active.get(i).displayTitle());
		}
		return sb.toString();
	}

	public List<EssenceType> list() {
		return Collections.unmodifiableList(absorbed);
	}

	public int count() {
		return absorbed.size();
	}

	public boolean has(EssenceType type) {
		return absorbed.contains(type);
	}

	public int getCooldown(EssenceType type) {
		Integer cd = cooldowns.get(type);
		return cd == null ? 0 : cd;
	}

	public boolean absorb(Hero hero, EssenceType type) {
		if (!canAbsorbEssences(hero) || type == null || has(type) || absorbed.size() >= maxSlots(hero)) {
			return false;
		}
		ArrayList<EssenceSynergy> before = activeSynergies();
		absorbed.add(type);
		hero.updateHT(true);
		ArrayList<EssenceSynergy> after = activeSynergies();
		for (EssenceSynergy syn : after) {
			if (!before.contains(syn)) {
				Sample.INSTANCE.play(Assets.Sounds.BADGE);
				GLog.p(ModLang.t(
						"ESSENCE SYNERGY AWAKENED: _" + syn.title + "_! (" + syn.desc + ")",
						"ปลุกคอมโบ SYNERGY สำเร็จ: _" + syn.titleTh + "_! (" + syn.descTh + ")"));
			}
		}
		return true;
	}

	public boolean purge(Hero hero, EssenceType type) {
		if (!absorbed.remove(type)) {
			return false;
		}
		cooldowns.remove(type);
		hero.updateHT(false);
		return true;
	}

	public void tickCooldownsOnce() {
		if (!cooldowns.isEmpty()) {
			ArrayList<EssenceType> finished = new ArrayList<>();
			for (Map.Entry<EssenceType, Integer> entry : cooldowns.entrySet()) {
				int next = entry.getValue() - 1;
				if (next <= 0) {
					finished.add(entry.getKey());
				} else {
					entry.setValue(next);
				}
			}
			for (EssenceType t : finished) {
				cooldowns.remove(t);
			}
		}
	}

	@Override
	public boolean act() {
		// Tick skill cooldowns
		tickCooldownsOnce();
		if (hasSynergy(EssenceSynergy.ARCANE_CONDUIT) && Random.Float() < 0.25f) {
			tickCooldownsOnce();
		}

		// Tick attuned Numbered Items & cooldowns
		if (target instanceof Hero && target.isAlive()) {
			HeroNumberedItems.tick((Hero) target);
		}

		// Passive: recharge Barbarian's Warhorn of Karui each turn
		if (target instanceof Hero && target.isAlive()) {
			BarbarianTotem totem = ((Hero) target).belongings.getItem(BarbarianTotem.class);
			if (totem != null) {
				totem.gainCharge(2.5f);
			}
		}

		// Passive: Goo Essence water regeneration (+2 HP/turn in water)
		if (target instanceof Hero && target.isAlive() && has(EssenceType.GOO)) {
			if (Dungeon.level != null
					&& target.pos >= 0 && target.pos < Dungeon.level.water.length
					&& Dungeon.level.water[target.pos]
					&& target.HP < target.HT) {
				target.HP = Math.min(target.HT, target.HP + 2);
			}
		}

		spend(TICK);
		return true;
	}

	// ===== STAT AGGREGATION =====

	public int bonusHT() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.hpBonus;
		for (EssenceSynergy syn : activeSynergies()) sum += syn.hpBonus;
		return sum;
	}

	public int bonusATK() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.atkBonus;
		for (EssenceSynergy syn : activeSynergies()) sum += syn.atkBonus;
		return sum;
	}

	public int bonusDEF() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.defBonus;
		for (EssenceSynergy syn : activeSynergies()) sum += syn.defBonus;
		return sum;
	}

	public int bonusACC() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.accBonus;
		return sum;
	}

	public int bonusEVA() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.evaBonus;
		for (EssenceSynergy syn : activeSynergies()) sum += syn.evaBonus;
		return sum;
	}

	public float speedMultiplier() {
		float bonus = 0f;
		for (EssenceType t : absorbed) bonus += t.speedBonus;
		for (EssenceSynergy syn : activeSynergies()) bonus += syn.speedBonus;
		return 1f + bonus;
	}

	public String totalStatsText() {
		StringBuilder sb = new StringBuilder();
		if (bonusHT() > 0) sb.append("+").append(bonusHT()).append(" HP  ");
		if (bonusATK() > 0) sb.append("+").append(bonusATK()).append(" ATK  ");
		if (bonusDEF() > 0) sb.append("+").append(bonusDEF()).append(" DEF  ");
		if (bonusACC() > 0) sb.append("+").append(bonusACC()).append(" ACC  ");
		if (bonusEVA() > 0) sb.append("+").append(bonusEVA()).append(" EVA  ");
		int spdPct = Math.round((speedMultiplier() - 1f) * 100);
		if (spdPct > 0) sb.append("+").append(spdPct).append("% SPD");
		return sb.length() == 0 ? ModLang.t("No bonuses yet", "ยังไม่มีโบนัส") : sb.toString().trim();
	}

	// ===== COMBAT PROCS =====

	public int onAttackProc(Hero hero, Char enemy, int damage) {
		return onAttackProc(hero, enemy, damage, true);
	}

	public int onAttackProc(Hero hero, Char enemy, int damage, boolean isMelee) {
		if (enemy == null || !enemy.isAlive()) return damage;

		// Gnoll: +15% melee dmg vs wounded enemies (<50% HP)
		if (isMelee && has(EssenceType.GNOLL) && enemy.HP < enemy.HT / 2) {
			damage = Math.round(damage * 1.15f);
		}

		// Brute: +30% melee dmg when hero <=40% HP
		if (isMelee && has(EssenceType.BRUTE) && hero.HP <= hero.HT * 0.40f) {
			damage = Math.round(damage * 1.30f);
		}

		// Synergy: Shadow Step (+35% ambush dmg from Invisibility)
		if (hasSynergy(EssenceSynergy.SHADOW_STEP) && hero.invisible > 0) {
			damage = Math.round(damage * 1.35f);
		}

		// Synergy: Venom Lord (+25% dmg vs Poisoned or Oozed foes)
		if (hasSynergy(EssenceSynergy.VENOM_LORD)
				&& (enemy.buff(Poison.class) != null || enemy.buff(Ooze.class) != null)) {
			damage = Math.round(damage * 1.25f);
		}

		// Synergy: Sovereign's Dominion (+10% attack dmg)
		if (hasSynergy(EssenceSynergy.SOVEREIGN_DOMINION)) {
			damage = Math.round(damage * 1.10f);
		}

		// Bat: 15% melee lifesteal
		if (isMelee && has(EssenceType.BAT) && damage > 0 && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(damage * 0.15f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
		}

		// Yog Sovereign: 20% heal
		if (has(EssenceType.YOG) && damage > 0 && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(damage * 0.20f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
		}

		// DM100: 20% Lightning zap
		if (has(EssenceType.DM100) && Random.Float() < 0.20f) {
			int zap = Random.NormalIntRange(3, 5 + hero.lvl / 2);
			enemy.damage(zap, this);
			if (hero.sprite != null && enemy.sprite != null) {
				hero.sprite.parent.add(new Lightning(hero.pos, enemy.pos, null));
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING, 0.7f);
			if (!enemy.isAlive()) return damage;
		}

		// Slime: 20% Ooze
		if (has(EssenceType.SLIME) && Random.Float() < 0.20f) {
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
		}

		// Shaman: 20% Weakness or Vulnerable
		if (has(EssenceType.SHAMAN) && Random.Float() < 0.20f) {
			if (Random.Int(2) == 0) {
				Buff.prolong(enemy, Weakness.class, 6f);
			} else {
				Buff.prolong(enemy, Vulnerable.class, 6f);
			}
		}

		// Spinner: 25% Poison
		if (has(EssenceType.SPINNER) && Random.Float() < 0.25f) {
			Buff.affect(enemy, Poison.class).set(4 + hero.lvl / 4f);
		}

		// Elemental: 25% Burn or Chill
		if (has(EssenceType.ELEMENTAL) && Random.Float() < 0.25f) {
			if (Random.Int(2) == 0) {
				Buff.affect(enemy, Burning.class).reignite(enemy);
			} else {
				Buff.prolong(enemy, Chill.class, 5f);
			}
		}

		// Warlock: 25% Weaken + 4 HP drain
		if (has(EssenceType.WARLOCK) && Random.Float() < 0.25f) {
			Buff.prolong(enemy, Weakness.class, 6f);
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 4);
			}
		}

		// Scorpio: 30% Cripple + Ooze
		if (has(EssenceType.SCORPIO) && Random.Float() < 0.30f) {
			Buff.prolong(enemy, Cripple.class, 5f);
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
		}

		// Yog Sovereign: 45% random affliction
		if (has(EssenceType.YOG) && damage > 0 && Random.Float() < 0.45f) {
			switch (Random.Int(3)) {
				case 0: Buff.affect(enemy, Burning.class).reignite(enemy); break;
				case 1: Buff.affect(enemy, Poison.class).set(6f); break;
				default: Buff.affect(enemy, Ooze.class).set(Ooze.DURATION); break;
			}
		}

		return damage;
	}

	public int onDefenseProc(Hero hero, Char enemy, int damage) {
		if (enemy == null || !enemy.isAlive()) return damage;

		// Succubus: 25% Charm attacker
		if (has(EssenceType.SUCCUBUS) && Random.Float() < 0.25f) {
			Buff.affect(enemy, Charm.class, 5f).object = hero.id();
		}

		// DM-300: Reflect 35% melee damage back
		if (has(EssenceType.DM300) && damage > 0 && Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			int refl = Math.max(1, Math.round(damage * 0.35f));
			enemy.damage(refl, this);
		}

		return damage;
	}

	public int modifyIncomingDamage(Hero hero, int dmg, Object src) {
		if (dmg <= 0 || src instanceof Hunger) return dmg;
		if (hasSynergy(EssenceSynergy.SOVEREIGN_DOMINION)) {
			dmg = Math.max(1, Math.round(dmg * 0.90f));
		}
		return dmg;
	}

	public void onEnemyKill(Hero hero, Mob mob) {
		if (hero == null || !hero.isAlive()) return;

		// Thief: bonus gold (scales with Cycle)
		if (has(EssenceType.THIEF)) {
			int bonus = Math.round(Math.max(3, (mob.EXP + 1) * 3) * Dungeon.cycleRewardModifier());
			Dungeon.gold += bonus;
			Statistics.goldCollected += bonus;
		}

		// Necromancer: heal 3 HP per kill
		if (has(EssenceType.NECROMANCER) && hero.HP < hero.HT) {
			hero.HP = Math.min(hero.HT, hero.HP + 3);
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}

		// Dwarf King: heal 10 HP + 8 Barrier per kill
		if (has(EssenceType.DWARF_KING)) {
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 10);
			}
			Buff.affect(hero, Barrier.class).incShield(8);
		}

		// Synergy: Blood Reaper (+4 HP and +4 Barrier per eligible kill)
		if (hasSynergy(EssenceSynergy.BLOOD_REAPER)) {
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 4);
			}
			Buff.affect(hero, Barrier.class).incShield(4);
		}
	}

	private int scaleSkillDmg(int dmg) {
		return hasSynergy(EssenceSynergy.ARCANE_CONDUIT) ? Math.round(dmg * 1.25f) : dmg;
	}

	// ===== ACTIVE ESSENCE SKILLS =====

	public boolean castSkill(Hero hero, EssenceType type) {
		if (!has(type) || !type.hasActiveSkill()) return false;
		int cd = getCooldown(type);
		if (cd > 0) {
			GLog.w(ModLang.t(
					type.activeName + " is on cooldown (" + cd + " turns left).",
					type.localizedActiveName() + " กำลังคูลดาวน์ (เหลืออีก " + cd + " เทิร์น)"));
			return false;
		}

		int lvl = hero.lvl;
		switch (type) {
			case SNAKE:
				Buff.prolong(hero, Haste.class, 4f);
				hero.sprite.emitter().burst(Speck.factory(Speck.JET), 6);
				Sample.INSTANCE.play(Assets.Sounds.MISS);
				GLog.p(ModLang.t("Quick Step! Your reflexes surge with serpentine speed!", "ก้าวพริบตา! ร่างกายคุณพุ่งทะยานว่องไวดุจงู!"));
				break;

			case CRAB:
				Barkskin.conditionallyAppend(hero, 4 + lvl / 3, 2);
				Buff.affect(hero, Barrier.class).incShield(6 + lvl);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
				GLog.p(ModLang.t("Carapace Guard! A hardened chitin shell shields your body!", "เกราะกระดอง! เปลือกแข็งห่อหุ้มปกป้องร่างกายคุณ!"));
				break;

			case THIEF:
				Buff.prolong(hero, Invisibility.class, 5f);
				hero.sprite.emitter().burst(Speck.factory(Speck.WOOL), 6);
				Sample.INSTANCE.play(Assets.Sounds.MELD);
				GLog.p(ModLang.t("Shadow Dash! You fade out of sight!", "พุ่งเงา! คุณกลืนหายไปในความมืด!"));
				break;

			case SKELETON:
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 14);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(hero.pos, m.pos)) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(8 + lvl, 14 + 2 * lvl)), hero);
					}
				}
				GLog.p(ModLang.t("Bone Shatter! Razor bone shards erupt around you!", "ระเบิดกระดูก! เศษกระดูกคมกริบระเบิดใส่ศัตรูรอบตัว!"));
				break;

			case GUARD:
				Sample.INSTANCE.play(Assets.Sounds.CHAINS);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 4) {
						Buff.prolong(m, Cripple.class, 6f);
						Buff.prolong(m, Weakness.class, 8f);
						if (m.sprite != null) m.sprite.emitter().burst(Speck.factory(Speck.SMOKE), 4);
					}
				}
				GLog.p(ModLang.t("Iron Chains! Nearby foes are bound and weakened!", "โซ่ตรวนเหล็ก! ศัตรูใกล้เคียงถูกพันธนาการและอ่อนแอ!"));
				break;

			case BRUTE:
				Buff.prolong(hero, Adrenaline.class, 8f);
				Buff.prolong(hero, Bless.class, 8f);
				hero.sprite.showStatus(CharSprite.WARNING, ModLang.t("BEHEL-LA!!", "เบเฮลล่า!!"));
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						Buff.affect(m, Terror.class, 5f).object = hero.id();
					}
				}
				GLog.p(ModLang.t("BEHEL-LA!! Your barbarian warcry shakes the Labyrinth!", "เบเฮลล่า!! เสียงคำรามคนเถื่อนสั่นสะเทือนเขาวงกต!"));
				break;

			case ELEMENTAL:
				CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 16);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(16 + lvl, 24 + 2 * lvl)), hero);
						if (m.isAlive()) {
							if (Dungeon.level.water[m.pos] || m.isImmune(Burning.class) || Random.Int(2) == 0) {
								Buff.prolong(m, Chill.class, 5f);
							} else {
								Buff.affect(m, Burning.class).reignite(m);
							}
						}
					}
				}
				GLog.p(ModLang.t("Elemental Nova! Fire and frost engulf nearby enemies!", "โนวาธาตุ! เปลวเพลิงและไอเย็นโหมกระหน่ำใส่ศัตรูรอบตัว!"));
				break;

			case GOLEM: {
				float gDur = hasSynergy(EssenceSynergy.TITAN_BLOODLINE) ? 15f : 10f;
				Buff.prolong(hero, BarbarianTotem.Gigantification.class, gDur);
				Buff.affect(hero, Barrier.class).incShield(30 + 3 * lvl);
				Barkskin.conditionallyAppend(hero, 10 + lvl / 2, 2);
				Buff.prolong(hero, Bless.class, gDur);
				Buff.prolong(hero, Adrenaline.class, gDur);
				hero.sprite.showStatus(CharSprite.POSITIVE, ModLang.t("GIGANTIFICATION!", "ขยายร่างยักษ์!"));
				hero.sprite.emitter().burst(Speck.factory(Speck.ROCK), 12);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p(ModLang.t("GIGANTIFICATION! Your frame swells with unstoppable titan might!", "ขยายร่างยักษ์! ร่างคุณพองโตด้วยพลังไททันอันไร้เทียมทาน!"));
				break;
			}

			case SUCCUBUS:
				Buff.prolong(hero, Haste.class, 5f);
				Buff.prolong(hero, Invisibility.class, 5f);
				Buff.affect(hero, Barrier.class).incShield(16 + lvl);
				hero.sprite.emitter().burst(ShadowParticle.UP, 10);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.p(ModLang.t("Abyssal Blink! You slip into the shadows with a dark barrier!", "ย้ายเงาห้วงลึก! คุณเลือนหายสู่เงามืดพร้อมโล่พลังทมิฬ!"));
				break;

			case EVIL_EYE:
				Sample.INSTANCE.play(Assets.Sounds.RAY);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 5) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(24 + 2 * lvl, 36 + 2 * lvl)), hero);
						if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.CURSE, 8);
					}
				}
				GLog.p(ModLang.t("Disintegration Ray! Beams of lethal violet light pierce your foes!", "ลำแสงสลายร่าง! ลำแสงสีม่วงมรณะทะลุทะลวงศัตรู!"));
				break;

			case GOO:
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.BUBBLE), 14);
				Sample.INSTANCE.play(Assets.Sounds.WATER);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(18 + lvl, 28 + 2 * lvl)), hero);
						if (m.isAlive()) {
							Buff.affect(m, Ooze.class).set(Ooze.DURATION);
						}
					}
				}
				GLog.p(ModLang.t("Caustic Surge! Corrosive sludge splashes over surrounding enemies!", "คลื่นเมือกกรด! เมือกกัดกร่อนสาดกระจายใส่ศัตรูรอบตัว!"));
				break;

			case TENGU:
				Buff.prolong(hero, Invisibility.class, 7f);
				Buff.prolong(hero, Haste.class, 7f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.SMOKE), 12);
				Sample.INSTANCE.play(Assets.Sounds.PUFF);
				GLog.p(ModLang.t("Smoke Veil! You vanish into the wind like a phantom!", "ม่านหมอกควัน! คุณหายวับไปกับสายลมดั่งภูตพราย!"));
				break;

			case DM300:
				Buff.affect(hero, Barrier.class).incShield(45 + 3 * lvl);
				Buff.prolong(hero, Adrenaline.class, 10f);
				Buff.prolong(hero, Haste.class, 10f);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				GLog.p(ModLang.t("Supercharge! Overclocked titan energy courses through you!", "โอเวอร์ชาร์จ! พลังงานไททันพลุ่งพล่านทั่วร่าง!"));
				break;

			case DWARF_KING:
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(24 + 2 * lvl, 36 + 2 * lvl)), hero);
						if (m.isAlive()) {
							Buff.affect(m, Terror.class, 6f).object = hero.id();
							Buff.prolong(m, Weakness.class, 8f);
						}
					}
				}
				GLog.p(ModLang.t("Royal Decree! Your sovereign command crushes all enemies in sight!", "ราชโองการมืด! อำนาจแห่งราชันบดขยี้ศัตรูทุกตัวในสายตา!"));
				break;

			case YOG:
				PotionOfHealing.cure(hero);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(50 + 3 * lvl, 70 + 4 * lvl)), hero);
						if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.CURSE, 10);
					}
				}
				GLog.p(ModLang.t("CATACLYSM! Old God power devastates every enemy in view!", "มหันตภัย! พลังเทพโบราณทำลายล้างศัตรูทุกตัวในสายตา!"));
				break;

			default:
				return false;
		}

		cooldowns.put(type, type.activeCooldown);
		hero.spendAndNext(Actor.TICK);
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		String[] names = new String[absorbed.size()];
		for (int i = 0; i < absorbed.size(); i++) {
			names[i] = absorbed.get(i).name();
		}
		bundle.put(ABSORBED, names);

		String[] keys = new String[cooldowns.size()];
		int[] vals = new int[cooldowns.size()];
		int idx = 0;
		for (Map.Entry<EssenceType, Integer> e : cooldowns.entrySet()) {
			keys[idx] = e.getKey().name();
			vals[idx] = e.getValue();
			idx++;
		}
		bundle.put(CD_KEYS, keys);
		bundle.put(CD_VALS, vals);
		bundle.put(BONUS_SLOTS, bonusSlots);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		absorbed.clear();
		cooldowns.clear();
		bonusSlots = Math.max(0, Math.min(MAX_BONUS_SLOTS, bundle.getInt(BONUS_SLOTS)));

		if (bundle.contains(ABSORBED)) {
			for (String s : bundle.getStringArray(ABSORBED)) {
				try {
					absorbed.add(EssenceType.valueOf(s));
				} catch (IllegalArgumentException ignored) {
				}
			}
		}

		if (bundle.contains(CD_KEYS) && bundle.contains(CD_VALS)) {
			String[] keys = bundle.getStringArray(CD_KEYS);
			int[] vals = bundle.getIntArray(CD_VALS);
			for (int i = 0; i < Math.min(keys.length, vals.length); i++) {
				try {
					cooldowns.put(EssenceType.valueOf(keys[i]), vals[i]);
				} catch (IllegalArgumentException ignored) {
				}
			}
		}
	}
}
