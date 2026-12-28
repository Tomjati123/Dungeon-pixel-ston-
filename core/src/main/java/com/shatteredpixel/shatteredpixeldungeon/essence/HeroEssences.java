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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HardcoreSkillBuffs;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulStrain;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs;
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
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.PathFinder;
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
	private int lastHeroPos = -1;
	private boolean tribalFuryReady = false;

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
		reduceCooldowns(1);
	}

	/** Combat-Only Cooldown reduction: called on hit (-1), hurt (-1), and kill (-2). */
	public void reduceCooldowns(int amount) {
		if (amount <= 0 || cooldowns.isEmpty()) return;
		ArrayList<EssenceType> finished = new ArrayList<>();
		for (Map.Entry<EssenceType, Integer> entry : cooldowns.entrySet()) {
			int next = Math.max(0, entry.getValue() - amount);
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

	/** Descending/changing floor reduces remaining Essence cooldowns by 35%. */
	public void onFloorChange() {
		if (cooldowns.isEmpty()) return;
		ArrayList<EssenceType> finished = new ArrayList<>();
		for (Map.Entry<EssenceType, Integer> entry : cooldowns.entrySet()) {
			int next = Math.max(0, (int) Math.floor(entry.getValue() * 0.65f));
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

	/** Returning to Rafdonia resets all Essence cooldowns to 0 (100%). */
	public void onReturnToTown() {
		cooldowns.clear();
	}

	@Override
	public boolean act() {
		// HARDCORE: Essence cooldowns do NOT tick outside combat!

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

		// Hardcore Goo passive: cleanses fire/ooze faster in water (NO free HP regen!)
		if (target instanceof Hero && target.isAlive() && has(EssenceType.GOO)) {
			if (Dungeon.level != null
					&& target.pos >= 0 && target.pos < Dungeon.level.water.length
					&& Dungeon.level.water[target.pos]) {
				Burning b = target.buff(Burning.class);
				if (b != null) b.detach();
				Ooze o = target.buff(Ooze.class);
				if (o != null) o.detach();
			}
		}

		// Hardcore Yog passive: +20% faster hunger drain
		if (target instanceof Hero && target.isAlive() && has(EssenceType.YOG)) {
			Hunger h = target.buff(Hunger.class);
			if (h != null) {
				h.affectHunger(-0.20f);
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
		float mult = 1f + bonus;
		if (target instanceof Hero && target.buff(HardcoreSkillBuffs.Exhausted.class) != null) {
			mult *= 0.75f;
		}
		if (target instanceof Hero && target.buff(BarbarianTotem.Gigantification.class) != null) {
			mult *= 0.75f;
		}
		return mult;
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

		// Blood Oath: +50% damage while active
		if (hero.buff(HardcoreSkillBuffs.BloodOath.class) != null) {
			damage = Math.round(damage * 1.50f);
		}

		// Last Stand: +40% damage while active
		if (hero.buff(HardcoreSkillBuffs.LastStand.class) != null) {
			damage = Math.round(damage * 1.40f);
		}

		// Mire Boar passive: +15% melee dmg after moving on previous turn
		if (isMelee && has(EssenceType.MIRE_BOAR) && lastHeroPos != -1 && lastHeroPos != hero.pos) {
			damage = Math.round(damage * 1.15f);
		}
		lastHeroPos = hero.pos;

		// Goblin Warchief passive: Tribal Fury (+20% next melee hit after taking a hit)
		if (isMelee && has(EssenceType.GOBLIN_WARCHIEF) && tribalFuryReady) {
			tribalFuryReady = false;
			damage = Math.round(damage * 1.20f);
		}

		// Orc Berserker passive: up to +35% melee dmg as HP drops
		if (isMelee && has(EssenceType.ORC_BERSERKER)) {
			float missing = 1f - (hero.HP / (float) Math.max(1, hero.HT));
			damage = Math.round(damage * (1f + missing * 0.35f));
		}

		// Blood Lord passive: +30% dmg vs Bleeding foes + 4 Barrier
		if (has(EssenceType.BLOOD_LORD) && enemy.buff(Bleeding.class) != null) {
			damage = Math.round(damage * 1.30f);
			Barrier b = Buff.affect(hero, Barrier.class);
			int cap = Math.max(4, Math.round(hero.HT * 0.15f));
			if (b.shielding() < cap) b.setShield(Math.min(cap, b.shielding() + 4));
		}

		// Abyssal Executioner passive: +40% dmg vs <35% HP foes (15% instant kill on normal mobs <15% HP)
		if (has(EssenceType.ABYSSAL_EXECUTIONER) && enemy.HP <= enemy.HT * 0.35f) {
			damage = Math.round(damage * 1.40f);
			if (enemy instanceof Mob && enemy.HP <= enemy.HT * 0.15f
					&& !enemy.properties().contains(Char.Property.BOSS)
					&& !enemy.properties().contains(Char.Property.MINIBOSS)
					&& Random.Float() < 0.15f) {
				damage = Math.max(damage, enemy.HP + 5);
			}
		}

		// Bone Stalker passive: 40% Bleeding on ambush/heavy hits
		if (has(EssenceType.BONE_STALKER) && (hero.invisible > 0 || damage >= Math.max(6, hero.lvl))
				&& Random.Float() < 0.40f) {
			Buff.affect(enemy, Bleeding.class).set(Math.max(2, damage / 3));
		}

		// Mimic passive: Greedy Maw (10% bonus gold / 5% foe Adrenaline 1t)
		if (has(EssenceType.MIMIC)) {
			float roll = Random.Float();
			if (roll < 0.10f) {
				int g = Random.NormalIntRange(2, 6);
				Dungeon.gold += g;
				Statistics.goldCollected += g;
			} else if (roll < 0.15f) {
				Buff.prolong(enemy, Adrenaline.class, 1f);
			}
		}

		// Exhausted: -25% damage while recovering
		if (hero.buff(HardcoreSkillBuffs.Exhausted.class) != null) {
			damage = Math.max(1, Math.round(damage * 0.75f));
		}

		// Hardcore Bat: 10% melee lifesteal ONLY vs Bleeding foes OR while hero HP < 50%
		if (isMelee && has(EssenceType.BAT) && damage > 0 && hero.HP < hero.HT
				&& (enemy.buff(Bleeding.class) != null || hero.HP < hero.HT / 2)) {
			int heal = Math.max(1, Math.round(damage * 0.10f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
		}

		// Hardcore Yog Sovereign: 12% heal ONLY vs debuffed enemies
		boolean enemyDebuffed = enemy.buff(Burning.class) != null
				|| enemy.buff(Poison.class) != null
				|| enemy.buff(Ooze.class) != null
				|| enemy.buff(Weakness.class) != null
				|| enemy.buff(Vulnerable.class) != null
				|| enemy.buff(Cripple.class) != null
				|| enemy.buff(Chill.class) != null;
		if (has(EssenceType.YOG) && damage > 0 && hero.HP < hero.HT && enemyDebuffed) {
			int heal = Math.max(1, Math.round(damage * 0.12f));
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

		// Hardcore Yog Sovereign: 35% random affliction
		if (has(EssenceType.YOG) && damage > 0 && Random.Float() < 0.35f) {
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

		// Ash Knight passive: 25% Ash Burn attacker on melee hit (safe for scrolls)
		if (has(EssenceType.ASH_KNIGHT) && Dungeon.level.adjacent(hero.pos, enemy.pos) && Random.Float() < 0.25f) {
			HardcoreSkillBuffs.AshBurn.apply(enemy, 2);
		}

		// Goblin Warchief passive: taking a hit primes Tribal Fury (+20% next melee hit)
		if (has(EssenceType.GOBLIN_WARCHIEF) && damage > 0) {
			tribalFuryReady = true;
		}

		// Hardcore DM-300: Reflect 20% melee damage ONLY while shielded (Barrier/Barkskin) or HP > 40%
		boolean protectedState = hero.buff(Barrier.class) != null
				|| hero.buff(Barkskin.class) != null
				|| hero.HP > hero.HT * 0.40f;
		if (has(EssenceType.DM300) && damage > 0 && protectedState && Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			int refl = Math.max(1, Math.round(damage * 0.20f));
			enemy.damage(refl, this);
		}

		return damage;
	}

	public int modifyIncomingDamage(Hero hero, int dmg, Object src) {
		if (dmg <= 0 || src instanceof Hunger) return dmg;
		if (hasSynergy(EssenceSynergy.SOVEREIGN_DOMINION)) {
			dmg = Math.max(1, Math.round(dmg * 0.90f));
		}
		// Ash Knight passive: -50% fire damage
		if (has(EssenceType.ASH_KNIGHT) && (src instanceof Burning || src instanceof HardcoreSkillBuffs.AshBurn)) {
			dmg = Math.max(1, Math.round(dmg * 0.50f));
		}
		// Rift Conqueror synergy: -12% dmg from Boss/Rift/Champion
		if (hasSynergy(EssenceSynergy.RIFT_CONQUEROR) && src instanceof Mob) {
			Mob m = (Mob) src;
			if (m.properties().contains(Char.Property.BOSS)
					|| m.properties().contains(Char.Property.MINIBOSS)
					|| m.buff(ChampionEnemy.class) != null
					|| m instanceof RiftMobs.RiftMob) {
				dmg = Math.max(1, Math.round(dmg * 0.88f));
			}
		}
		// Hardcore Goo passive: -15% incoming damage while standing in water
		if (has(EssenceType.GOO) && Dungeon.level != null
				&& hero.pos >= 0 && hero.pos < Dungeon.level.water.length
				&& Dungeon.level.water[hero.pos]) {
			dmg = Math.max(1, Math.round(dmg * 0.85f));
		}
		return dmg;
	}

	public void onEnemyKill(Hero hero, Mob mob) {
		if (hero == null || !hero.isAlive()) return;

		// Blood Oath: restore 15% Max HP per kill while active
		if (hero.buff(HardcoreSkillBuffs.BloodOath.class) != null && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(hero.HT * 0.15f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			if (hero.sprite != null) {
				hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
			}
		}

		// Thief: bonus gold (scales with Cycle)
		if (has(EssenceType.THIEF)) {
			int bonus = Math.round(Math.max(3, (mob.EXP + 1) * 3) * Dungeon.cycleRewardModifier());
			Dungeon.gold += bonus;
			Statistics.goldCollected += bonus;
		}

		// Mimic passive: +25% gold drops
		if (has(EssenceType.MIMIC)) {
			int bonus = Math.max(2, Math.round((mob.EXP + 1) * 0.75f * Dungeon.cycleRewardModifier()));
			Dungeon.gold += bonus;
			Statistics.goldCollected += bonus;
		}

		// Rift Conqueror synergy: killing Elite/Rift/Boss cuts all Essence Combat CDs by -2 extra
		if (hasSynergy(EssenceSynergy.RIFT_CONQUEROR)) {
			boolean isEliteOrBoss = mob.properties().contains(Char.Property.BOSS)
					|| mob.properties().contains(Char.Property.MINIBOSS)
					|| mob.buff(ChampionEnemy.class) != null
					|| mob instanceof RiftMobs.RiftMob;
			if (isEliteOrBoss) {
				reduceCooldowns(2);
			}
		}

		// Hardcore Necromancer: +4 temporary Barrier per kill (cap 15% Max HP; no direct heal)
		if (has(EssenceType.NECROMANCER)) {
			Barrier b = Buff.affect(hero, Barrier.class);
			int cap = Math.max(4, Math.round(hero.HT * 0.15f));
			if (b.shielding() < cap) {
				b.setShield(Math.min(cap, b.shielding() + 4));
			}
		}

		// Hardcore Goo: +3 HP ONLY when killing an enemy while standing in water
		if (has(EssenceType.GOO) && Dungeon.level != null
				&& hero.pos >= 0 && hero.pos < Dungeon.level.water.length
				&& Dungeon.level.water[hero.pos] && hero.HP < hero.HT) {
			hero.HP = Math.min(hero.HT, hero.HP + 3);
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}

		// Hardcore Dwarf King: normal kill = +8 Barrier (no heal); Elite/Rift/Boss = +5 HP
		if (has(EssenceType.DWARF_KING)) {
			boolean isEliteOrBoss = mob.properties().contains(Char.Property.BOSS)
					|| mob.properties().contains(Char.Property.MINIBOSS)
					|| mob.buff(ChampionEnemy.class) != null
					|| mob instanceof RiftMobs.RiftMob;
			if (isEliteOrBoss) {
				if (hero.HP < hero.HT) {
					hero.HP = Math.min(hero.HT, hero.HP + 5);
				}
			} else {
				Buff.affect(hero, Barrier.class).incShield(8);
			}
		}

		// Hardcore Blood Reaper Synergy: +5 Barrier (+2 HP ONLY when below 50% HP)
		if (hasSynergy(EssenceSynergy.BLOOD_REAPER)) {
			Buff.affect(hero, Barrier.class).incShield(5);
			if (hero.HP < hero.HT / 2) {
				hero.HP = Math.min(hero.HT, hero.HP + 2);
			}
		}
	}

	private int scaleSkillDmg(int dmg) {
		return hasSynergy(EssenceSynergy.ARCANE_CONDUIT) ? Math.round(dmg * 1.25f) : dmg;
	}

	private static int strainForEssence(EssenceType type) {
		if (type.rank <= 3) return 4;
		if (type.rank <= 6) return 3;
		return 2;
	}

	private static boolean payBloodTollMaxPct(Hero hero, float pct) {
		int cost = Math.max(1, Math.round(hero.HT * pct * SoulStrain.costMultiplier(hero)));
		if (hero.HP <= cost) {
			GLog.n(ModLang.t(
					"Not enough HP to sacrifice! (Need >" + cost + " HP)",
					"พลังชีวิตไม่พอสังเวย! (ต้องมีมากกว่า " + cost + " HP)"));
			return false;
		}
		hero.HP -= cost;
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, "-" + cost);
		return true;
	}

	private static boolean payBloodTollCurrentPct(Hero hero, float pct) {
		if (hero.HP < 3) {
			GLog.n(ModLang.t(
					"Not enough HP to sacrifice! (Need at least 3 HP)",
					"พลังชีวิตไม่พอสังเวย! (ต้องมีอย่างน้อย 3 HP)"));
			return false;
		}
		int cost = Math.max(1, Math.round(hero.HP * pct * SoulStrain.costMultiplier(hero)));
		cost = Math.min(cost, hero.HP - 1); // Always leave at least 1 HP
		hero.HP -= cost;
		if (hero.sprite != null) hero.sprite.showStatus(CharSprite.NEGATIVE, "-" + cost);
		return true;
	}

	private static void payHungerToll(Hero hero, float baseHunger) {
		Hunger h = hero.buff(Hunger.class);
		if (h != null) {
			h.affectHunger(-(baseHunger * SoulStrain.costMultiplier(hero)));
		}
	}

	// ===== ACTIVE ESSENCE SKILLS (HARDCORE REWORK) =====

	public boolean castSkill(Hero hero, EssenceType type) {
		if (!has(type) || !type.hasActiveSkill()) return false;
		if (!SoulStrain.checkCanCast(hero)) return false;

		int cd = getCooldown(type);
		if (cd > 0) {
			GLog.w(ModLang.t(
					type.activeName + " is on cooldown (" + cd + " combat hits/turns left).",
					type.localizedActiveName() + " กำลังคูลดาวน์ (เหลืออีก " + cd + " จังหวะสู้)"));
			return false;
		}

		int lvl = hero.lvl;
		switch (type) {
			case CRAB:
				Barkskin.conditionallyAppend(hero, 4 + lvl / 3, 2);
				Buff.affect(hero, Barrier.class).incShield(6 + lvl);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
				GLog.p(ModLang.t("Carapace Guard! A hardened chitin shell shields your body!", "เกราะกระดอง! เปลือกแข็งห่อหุ้มปกป้องร่างกายคุณ!"));
				break;

			case THIEF: {
				// Predator's Lunge: leap adjacent to nearest visible enemy within 3 tiles, guaranteed crit, Vulnerable 3t
				Mob nearest = null;
				int bestDist = 4;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d > 0 && d <= 3 && d < bestDist) {
							bestDist = d;
							nearest = m;
						}
					}
				}
				if (nearest == null) {
					GLog.w(ModLang.t("No visible enemy within 3 tiles to lunge at!", "ไม่มีศัตรูในสายตาระยะ 3 ช่องให้พุ่งขย้ำ!"));
					return false;
				}
				// Find empty tile adjacent to nearest enemy if not already adjacent
				if (!Dungeon.level.adjacent(hero.pos, nearest.pos)) {
					int dest = -1;
					for (int n : PathFinder.NEIGHBOURS8) {
						int c = nearest.pos + n;
						if (c >= 0 && c < Dungeon.level.length()
								&& Dungeon.level.passable[c] && Actor.findChar(c) == null) {
							if (dest == -1 || Dungeon.level.distance(hero.pos, c) < Dungeon.level.distance(hero.pos, dest)) {
								dest = c;
							}
						}
					}
					if (dest != -1) {
						int oldPos = hero.pos;
						hero.pos = dest;
						hero.sprite.move(oldPos, dest);
						Dungeon.level.occupyCell(hero);
						Dungeon.observe();
						GameScene.updateFog();
					}
				}
				payHungerToll(hero, 40f);
				int critDmg = scaleSkillDmg(Math.round(hero.damageRoll() * 1.45f));
				nearest.damage(critDmg, hero);
				if (nearest.isAlive()) {
					Buff.prolong(nearest, Cripple.class, 2f);
				}
				Buff.prolong(hero, Vulnerable.class, 3f);
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				GLog.p(ModLang.t(
						"Predator's Lunge! Critical strike for " + critDmg + " damage, but your guard drops (Vulnerable 3t)!",
						"พุ่งขย้ำนักล่า! โจมตีคริติคอล " + critDmg + " ดาเมจ แต่เสียสมดุล (เปราะบาง 3 เทิร์น)!"));
				break;
			}

			case SKELETON:
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 14);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent(hero.pos, m.pos)) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(8 + lvl, 14 + 2 * lvl)), hero);
					}
				}
				GLog.p(ModLang.t("Bone Shatter! Razor bone shards erupt around you!", "ระเบิดกระดูก! เศษกระดูกคมกริบระเบิดใส่ศัตรูรอบตัว!"));
				break;

			case GUARD:
				Sample.INSTANCE.play(Assets.Sounds.CHAINS);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]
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
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]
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
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]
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
				// Hardcore Gigantification: 6t (+35% DMG, Barkskin, Paralysis immunity), -30% EVA, -25% SPD, then Exhausted 4t
				payHungerToll(hero, 80f);
				float gDur = 6f;
				Buff.prolong(hero, BarbarianTotem.Gigantification.class, gDur);
				Barkskin.conditionallyAppend(hero, 8 + lvl / 2, 2);
				Buff.prolong(hero, HardcoreSkillBuffs.Exhausted.class, gDur + 4f);
				hero.sprite.showStatus(CharSprite.POSITIVE, ModLang.t("GIGANTIFICATION!", "ขยายร่างยักษ์!"));
				hero.sprite.emitter().burst(Speck.factory(Speck.ROCK), 12);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p(ModLang.t(
						"GIGANTIFICATION (6t)! Massive might, but slower movement and Exhausted afterward!",
						"ขยายร่างยักษ์ (6 เทิร์น)! พลังมหาศาล แต่ช้าลงและจะอ่อนล้าหนักหลังหมดเวลา!"));
				break;
			}

			case SUCCUBUS:
				// Blood Oath: pay 30% current HP -> +50% DMG & Charm/Paralysis immunity (5t), kills heal 15% Max HP
				if (!payBloodTollCurrentPct(hero, 0.30f)) return false;
				Buff.prolong(hero, HardcoreSkillBuffs.BloodOath.class, 5f);
				hero.sprite.emitter().burst(ShadowParticle.UP, 10);
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				GLog.p(ModLang.t(
						"BLOOD OATH! Sacrificed HP for +50% DMG (5t)! Slay foes to reclaim your blood!",
						"พันธสัญญาโลหิต! สังเวยเลือดแลกดาเมจ +50% (5 เทิร์น) สังหารศัตรูเพื่อฟื้นคืนเลือด!"));
				break;

			case EVIL_EYE: {
				// Hardcore Disintegration Ray: single-line beam to nearest visible enemy within 5 tiles, 15% Max HP cost
				Mob targetMob = null;
				int bestDist = 6;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d <= 5 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible target within 5 tiles!", "ไม่มีเป้าหมายในสายตาระยะ 5 ช่อง!"));
					return false;
				}
				if (!payBloodTollMaxPct(hero, 0.15f)) return false;
				Sample.INSTANCE.play(Assets.Sounds.RAY);
				Ballistica ray = new Ballistica(hero.pos, targetMob.pos, Ballistica.WONT_STOP);
				int hitCount = 0;
				for (int cell : ray.subPath(1, Math.min(5, ray.dist))) {
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()) {
						ch.damage(scaleSkillDmg(Random.NormalIntRange(26 + 2 * lvl, 38 + 2 * lvl)), hero);
						if (ch.sprite != null) ch.sprite.emitter().burst(ShadowParticle.CURSE, 8);
						hitCount++;
					}
				}
				GLog.p(ModLang.t(
						"Disintegration Ray pierces " + hitCount + " enemy/enemies in a line!",
						"ลำแสงสลายร่างทะลุศัตรู " + hitCount + " ตัวในแนวเส้นตรง!"));
				break;
			}

			case GOO:
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.BUBBLE), 14);
				Sample.INSTANCE.play(Assets.Sounds.WATER);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(18 + lvl, 28 + 2 * lvl)), hero);
						if (m.isAlive()) {
							Buff.affect(m, Ooze.class).set(Ooze.DURATION);
						}
					}
				}
				GLog.p(ModLang.t("Caustic Surge! Corrosive sludge splashes over surrounding enemies!", "คลื่นเมือกกรด! เมือกกัดกร่อนสาดกระจายใส่ศัตรูรอบตัว!"));
				break;

			case TENGU:
				// Hardcore Smoke Veil: 2t Invisibility only (no Haste), 50 Hunger cost
				payHungerToll(hero, 50f);
				Buff.prolong(hero, Invisibility.class, 2f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.SMOKE), 12);
				Sample.INSTANCE.play(Assets.Sounds.PUFF);
				GLog.p(ModLang.t("Smoke Veil! You vanish for 2 turns!", "ม่านหมอกควัน! คุณหายตัว 2 เทิร์น!"));
				break;

			case DM300:
				// Hardcore Overclock Slam: 3x3 slam + Knockback, 10% Max HP cost, self Slow 3t
				if (!payBloodTollMaxPct(hero, 0.10f)) return false;
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 18);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent(hero.pos, m.pos)) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(26 + 2 * lvl, 40 + 2 * lvl)), hero);
						if (m.isAlive()) {
							Ballistica traj = new Ballistica(hero.pos, m.pos, Ballistica.MAGIC_BOLT);
							WandOfBlastWave.throwChar(m, traj, 2, false, true, hero.getClass());
						}
					}
				}
				Buff.prolong(hero, Slow.class, 3f);
				GLog.p(ModLang.t(
						"OVERCLOCK SLAM! Shockwave blasts surrounding foes, leaving you Slowed (3t)!",
						"โอเวอร์คล็อกสแลม! คลื่นกระแทกซัดศัตรูรอบตัว แต่คุณติดเชื่องช้า 3 เทิร์น!"));
				break;

			case DWARF_KING:
				// Hardcore Royal Decree: radius 3 only, 15% Max HP cost
				if (!payBloodTollMaxPct(hero, 0.15f)) return false;
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(24 + 2 * lvl, 36 + 2 * lvl)), hero);
						if (m.isAlive()) {
							Buff.affect(m, Terror.class, 6f).object = hero.id();
							Buff.prolong(m, Weakness.class, 8f);
						}
					}
				}
				GLog.p(ModLang.t("Royal Decree! Enemies within 3 tiles tremble before your command!", "ราชโองการมืด! ศัตรูในระยะ 3 ช่องถูกบดขยี้และหวาดกลัว!"));
				break;

			case YOG:
				// Hardcore Cataclysm: radius 3, NO Cleanse, 25% current HP cost, Vertigo + Blind 2t
				if (!payBloodTollCurrentPct(hero, 0.25f)) return false;
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(48 + 3 * lvl, 68 + 4 * lvl)), hero);
						if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.CURSE, 10);
					}
				}
				Buff.prolong(hero, Vertigo.class, 2f);
				Buff.prolong(hero, Blindness.class, 2f);
				GLog.p(ModLang.t(
						"CATACLYSM! Old God wrath erupts within 3 tiles, reeling your senses (Vertigo/Blind 2t)!",
						"มหันตภัย! พลังเทพโบราณระเบิดระยะ 3 ช่อง แต่คุณติดมึนงงและตาบอด 2 เทิร์น!"));
				break;

			// ===== 6 NEW ACTIVES ON EXISTING PASSIVE ESSENCES =====
			case DM100: {
				payHungerToll(hero, 35f);
				ArrayList<Mob> targets = new ArrayList<>();
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 4) {
						targets.add(m);
					}
				}
				int hit = 0;
				ArrayList<Lightning.Arc> arcs = new ArrayList<>();
				int prev = hero.pos;
				for (Mob m : targets) {
					if (hit >= 3) break;
					arcs.add(new Lightning.Arc(prev, m.pos));
					prev = m.pos;
					m.damage(scaleSkillDmg(Random.NormalIntRange(10 + lvl, 18 + lvl)), hero);
					hit++;
				}
				if (hero.sprite != null && hero.sprite.parent != null && !arcs.isEmpty()) {
					hero.sprite.parent.add(new Lightning(arcs, null));
				}
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				if (Dungeon.level.water[hero.pos]) {
					int selfZap = Math.max(2, Math.round(hero.HT * 0.10f));
					hero.HP = Math.max(1, hero.HP - selfZap);
					GLog.n(ModLang.t(
							"Arc Discharge shocks YOU in the water for " + selfZap + " damage!",
							"คายประจุสายฟ้าช็อตตัวเองในน้ำ " + selfZap + " ดาเมจ!"));
				} else {
					GLog.p(ModLang.t("Arc Discharge hits " + hit + " foe(s)!", "คายประจุสายฟ้าโดนศัตรู " + hit + " ตัว!"));
				}
				break;
			}

			case NECROMANCER: {
				if (!payBloodTollMaxPct(hero, 0.12f)) return false;
				CellEmitter.center(hero.pos).burst(ShadowParticle.CURSE, 14);
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				int hit = 0;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(12 + lvl, 20 + lvl)), hero);
						if (m.isAlive()) {
							Buff.prolong(m, Cripple.class, 4f);
							Buff.prolong(m, Weakness.class, 4f);
						}
						hit++;
					}
				}
				if (hit > 0) {
					Barrier b = Buff.affect(hero, Barrier.class);
					int cap = Math.max(8, Math.round(hero.HT * 0.15f));
					b.setShield(Math.min(cap, b.shielding() + Math.min(24, hit * 8)));
				}
				GLog.p(ModLang.t("Corpse Detonation hits " + hit + " foe(s)!", "ระเบิดซากวิญญาณโดนศัตรู " + hit + " ตัว!"));
				break;
			}

			case SPINNER: {
				Mob targetMob = null;
				int bestDist = 5;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d <= 4 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible enemy within 4 tiles for Venom Web!", "ไม่มีศัตรูในสายตาระยะ 4 ช่อง!"));
					return false;
				}
				payHungerToll(hero, 45f);
				Buff.prolong(targetMob, Roots.class, 4f);
				Buff.affect(targetMob, Poison.class).set(6 + lvl / 2f);
				Buff.prolong(hero, Slow.class, 2f);
				GLog.p(ModLang.t("Venom Web binds " + targetMob.name() + " (self Slow 2t)!", "ใยพิษพันธนาการ " + targetMob.name() + " (ตัวเองช้าลง 2t)!"));
				break;
			}

			case MONK:
				payHungerToll(hero, 40f);
				Buff.prolong(hero, HardcoreSkillBuffs.IronCounter.class, 2f);
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
				GLog.p(ModLang.t("Iron Counter stance (2t)! -70% next melee hit + counter!", "ตั้งท่าตั้งรับสวนกลับ (2t)! ลดดาเมจประชิด 70% + สวนคริ!"));
				break;

			case WARLOCK: {
				Mob targetMob = null;
				int bestDist = 6;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d <= 5 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible enemy within 5 tiles for Soul Siphon!", "ไม่มีศัตรูในสายตาระยะ 5 ช่อง!"));
					return false;
				}
				if (!payBloodTollMaxPct(hero, 0.10f)) return false;
				Buff.prolong(targetMob, Hex.class, 5f);
				Buff.prolong(targetMob, Vulnerable.class, 5f);
				Buff.prolong(targetMob, HardcoreSkillBuffs.SoulSiphonMark.class, 5f);
				Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
				GLog.p(ModLang.t("Soul Siphon marks " + targetMob.name() + "! Slay it within 5t for -4 CD!", "สาปสูบวิญญาณใส่ " + targetMob.name() + "! ฆ่าใน 5t ลด CD แกนทั้งหมด -4!"));
				break;
			}

			case SCORPIO: {
				Mob targetMob = null;
				int bestDist = 6;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d <= 5 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible enemy within 5 tiles for Acid Barrage!", "ไม่มีศัตรูในสายตาระยะ 5 ช่อง!"));
					return false;
				}
				if (!payBloodTollMaxPct(hero, 0.12f)) return false;
				payHungerToll(hero, 40f);
				Ballistica line = new Ballistica(hero.pos, targetMob.pos, Ballistica.WONT_STOP);
				int hit = 0;
				for (int cell : line.subPath(1, Math.min(5, line.dist))) {
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()) {
						ch.damage(scaleSkillDmg(Random.NormalIntRange(20 + lvl, 32 + 2 * lvl)), hero);
						if (ch.isAlive()) {
							Buff.affect(ch, Ooze.class).set(Ooze.DURATION);
							Buff.prolong(ch, Cripple.class, 4f);
						}
						hit++;
					}
				}
				// Safe recoil 1 tile (never into chasm)
				int w = Dungeon.level.width();
				int dx = Integer.compare(hero.pos % w, targetMob.pos % w);
				int dy = Integer.compare(hero.pos / w, targetMob.pos / w);
				int back = hero.pos + dy * w + dx;
				if (back >= 0 && back < Dungeon.level.length()
						&& Dungeon.level.passable[back] && !Dungeon.level.pit[back] && Actor.findChar(back) == null) {
					int oldPos = hero.pos;
					hero.pos = back;
					hero.sprite.move(oldPos, back);
					Dungeon.level.occupyCell(hero);
				}
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				GLog.p(ModLang.t("Acid Barrage pierces " + hit + " foe(s)!", "ห่าฝนกรดเจาะเกราะโดนศัตรู " + hit + " ตัว!"));
				break;
			}

			// ===== 8 NEW ESSENCE ACTIVES =====
			case MIRE_BOAR: {
				Mob targetMob = null;
				int bestDist = 4;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d > 0 && d <= 3 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible enemy within 3 tiles for Tusker Charge!", "ไม่มีศัตรูในสายตาระยะ 3 ช่อง!"));
					return false;
				}
				payHungerToll(hero, 35f);
				targetMob.damage(scaleSkillDmg(Random.NormalIntRange(8 + lvl, 14 + lvl)), hero);
				if (targetMob.isAlive()) {
					Ballistica traj = new Ballistica(hero.pos, targetMob.pos, Ballistica.MAGIC_BOLT);
					int prevPos = targetMob.pos;
					WandOfBlastWave.throwChar(targetMob, traj, 1, false, true, hero);
					if (targetMob.pos == prevPos && !Dungeon.level.passable[traj.collisionPos]) {
						Buff.prolong(hero, Vertigo.class, 2f);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p(ModLang.t("Tusker Charge smashes " + targetMob.name() + "!", "หมูป่าพุ่งทะลวงชน " + targetMob.name() + "!"));
				break;
			}

			case MIMIC: {
				Mob targetMob = null;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent(hero.pos, m.pos)) {
						targetMob = m;
						break;
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("Move adjacent to an enemy for Gamble Bite!", "ต้องยืนประชิดศัตรูเพื่อใช้เขี้ยวหีบเสี่ยงโชค!"));
					return false;
				}
				payHungerToll(hero, 30f);
				int roll = Random.Int(100);
				if (roll < 45) {
					int dmg = scaleSkillDmg(Math.round(hero.damageRoll() * 1.8f));
					targetMob.damage(dmg, hero);
					int g = Random.NormalIntRange(8, 20);
					Dungeon.gold += g;
					Statistics.goldCollected += g;
					GLog.p(ModLang.t("JACKPOT BITE! " + dmg + " crit damage + " + g + " Gold!", "แจ็กพอต! กัดคริติคอล " + dmg + " + ทอง " + g + "!"));
				} else if (roll < 75) {
					targetMob.damage(scaleSkillDmg(hero.damageRoll()), hero);
					Barrier b = Buff.affect(hero, Barrier.class);
					int cap = Math.max(10, Math.round(hero.HT * 0.15f));
					b.setShield(Math.min(cap, b.shielding() + 10));
					GLog.p(ModLang.t("Gamble Bite grants +10 Barrier!", "เขี้ยวหีบเสี่ยงโชคมอบโล่ +10!"));
				} else {
					targetMob.damage(scaleSkillDmg(Math.round(hero.damageRoll() * 1.4f)), hero);
					int selfDmg = Math.max(2, Math.round(hero.HT * 0.10f));
					hero.HP = Math.max(1, hero.HP - selfDmg);
					Buff.affect(hero, Bleeding.class).set(Math.max(2, hero.HT / 14));
					GLog.n(ModLang.t("FRENZIED CHEST! Bit yourself for " + selfDmg + " + Bleeding (3t)!", "หีบคลั่ง! กัดมือตัวเอง " + selfDmg + " + เลือดออก 3t!"));
				}
				Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH);
				break;
			}

			case BONE_STALKER: {
				Mob targetMob = null;
				int bestDist = 5;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) {
						int d = Dungeon.level.distance(hero.pos, m.pos);
						if (d <= 4 && d < bestDist) {
							bestDist = d;
							targetMob = m;
						}
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("No visible enemy within 4 tiles for Bone Lance!", "ไม่มีศัตรูในสายตาระยะ 4 ช่อง!"));
					return false;
				}
				if (!payBloodTollMaxPct(hero, 0.10f)) return false;
				Ballistica line = new Ballistica(hero.pos, targetMob.pos, Ballistica.WONT_STOP);
				int hit = 0;
				for (int cell : line.subPath(1, Math.min(4, line.dist))) {
					Char ch = Actor.findChar(cell);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()) {
						ch.damage(scaleSkillDmg(Random.NormalIntRange(14 + lvl, 22 + lvl)), hero);
						if (ch.isAlive()) Buff.affect(ch, Bleeding.class).set(Math.max(3, lvl / 2));
						hit++;
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.BONES);
				GLog.p(ModLang.t("Bone Lance pierces " + hit + " foe(s)!", "หอกกระดูกทะลวงโดนศัตรู " + hit + " ตัว!"));
				break;
			}

			case GOBLIN_WARCHIEF:
				if (!payBloodTollCurrentPct(hero, 0.15f)) return false;
				Buff.prolong(hero, Adrenaline.class, 5f);
				Buff.prolong(hero, HardcoreSkillBuffs.Exhausted.class, 8f);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent(hero.pos, m.pos)) {
						Ballistica traj = new Ballistica(hero.pos, m.pos, Ballistica.MAGIC_BOLT);
						WandOfBlastWave.throwChar(m, traj, 1, false, true, hero);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				GLog.p(ModLang.t("Warchief's Roar (5t)! +DMG & knockback, then Exhausted (3t)!", "เสียงคำรามขุนพล (5t)! ตีแรง+ผลักรอบตัว แล้วอ่อนล้า 3t!"));
				break;

			case ORC_BERSERKER:
				payHungerToll(hero, 100f);
				Buff.prolong(hero, HardcoreSkillBuffs.LastStand.class, 2f);
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				GLog.p(ModLang.t("LAST STAND (2t)! Cannot die & +40% DMG, then Exhausted + Bleeding (4t)!", "ยืนหยัดครั้งสุดท้าย (2t)! ไม่ตาย & +40% DMG จบติดอ่อนล้า+เลือดออก 4t!"));
				break;

			case ASH_KNIGHT:
				payHungerToll(hero, 60f);
				HardcoreSkillBuffs.AshBurn.apply(hero, 2);
				CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 16);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						m.damage(scaleSkillDmg(Random.NormalIntRange(20 + lvl, 32 + 2 * lvl)), hero);
						if (m.isAlive()) HardcoreSkillBuffs.AshBurn.apply(m, 3);
					}
				}
				GLog.p(ModLang.t("Ashen Cleave scorches nearby foes! (Safe Ash Burn, no scroll damage)", "ฟาดเพลิงเถ้าถ่านแผดเผาศัตรูรอบข้าง! (ไม่เผาคัมภีร์)"));
				break;

			case BLOOD_LORD: {
				if (!payBloodTollMaxPct(hero, 0.20f)) return false;
				int totalDmg = 0;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive()
							&& Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						int dmg = scaleSkillDmg(Random.NormalIntRange(22 + lvl, 36 + 2 * lvl));
						m.damage(dmg, hero);
						totalDmg += dmg;
						if (m.isAlive()) Buff.affect(m, Bleeding.class).set(Math.max(4, lvl / 2));
					}
				}
				if (totalDmg > 0 && hero.HP < hero.HT) {
					int heal = Math.max(1, Math.round(totalDmg * 0.15f));
					hero.HP = Math.min(hero.HT, hero.HP + heal);
				}
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				GLog.p(ModLang.t("Sanguine Pact drains blood from nearby foes!", "พันธสัญญาโลหิตแดงสูบเลือดศัตรูรอบตัว!"));
				break;
			}

			case ABYSSAL_EXECUTIONER: {
				Mob targetMob = null;
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.adjacent(hero.pos, m.pos)) {
						targetMob = m;
						break;
					}
				}
				if (targetMob == null) {
					GLog.w(ModLang.t("Move adjacent to an enemy for Decapitate!", "ต้องยืนประชิดศัตรูเพื่อใช้ประหารตัดเศียร!"));
					return false;
				}
				if (!payBloodTollMaxPct(hero, 0.18f)) return false;
				float missing = 1f - (targetMob.HP / (float) Math.max(1, targetMob.HT));
				int dmg = scaleSkillDmg(Math.round(hero.damageRoll() * (1.2f + missing * 1.0f)));
				targetMob.damage(dmg, hero);
				Buff.prolong(hero, Vulnerable.class, 3f);
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				GLog.p(ModLang.t("DECAPITATE for " + dmg + " damage (Vulnerable 3t)!", "ประหารตัดเศียร " + dmg + " ดาเมจ (เปราะบาง 3t)!"));
				break;
			}

			default:
				return false;
		}

		cooldowns.put(type, type.activeCooldown);
		SoulStrain.addStrain(hero, strainForEssence(type));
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
