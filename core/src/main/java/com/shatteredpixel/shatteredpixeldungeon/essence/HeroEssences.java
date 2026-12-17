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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.BarbarianTotem;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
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

	private final ArrayList<EssenceType> absorbed = new ArrayList<>();
	private final HashMap<EssenceType, Integer> cooldowns = new HashMap<>();

	private static final String ABSORBED = "absorbed_essences";
	private static final String CD_KEYS = "cd_keys";
	private static final String CD_VALS = "cd_vals";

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

	public int maxSlots(Hero hero) {
		int lvl = hero == null ? 1 : hero.lvl;
		int base = Math.min(9, 2 + (lvl - 1) / 4);
		return base + HeroNumberedItems.extraEssenceSlots(hero);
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
		if (type == null || has(type) || absorbed.size() >= maxSlots(hero)) {
			return false;
		}
		absorbed.add(type);
		hero.updateHT(true);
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

		// Passive: Goo Essence water regeneration
		if (target instanceof Hero && target.isAlive() && has(EssenceType.GOO)) {
			if (Dungeon.level != null
					&& target.pos >= 0 && target.pos < Dungeon.level.water.length
					&& Dungeon.level.water[target.pos]
					&& target.HP < target.HT) {
				target.HP = Math.min(target.HT, target.HP + 1);
			}
		}

		spend(TICK);
		return true;
	}

	// ===== STAT AGGREGATION =====

	public int bonusHT() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.hpBonus;
		return sum;
	}

	public int bonusATK() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.atkBonus;
		return sum;
	}

	public int bonusDEF() {
		int sum = 0;
		for (EssenceType t : absorbed) sum += t.defBonus;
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
		return sum;
	}

	public float speedMultiplier() {
		float bonus = 0f;
		for (EssenceType t : absorbed) bonus += t.speedBonus;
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
		return sb.length() == 0 ? "No bonuses yet" : sb.toString().trim();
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

		// Bat: 15% melee lifesteal
		if (isMelee && has(EssenceType.BAT) && damage > 0 && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(damage * 0.15f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
		}

		// Yog Sovereign: 15% heal
		if (has(EssenceType.YOG) && damage > 0 && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(damage * 0.15f));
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

		// Warlock: 25% Weaken + 2 HP drain
		if (has(EssenceType.WARLOCK) && Random.Float() < 0.25f) {
			Buff.prolong(enemy, Weakness.class, 6f);
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 2);
			}
		}

		// Scorpio: 30% Cripple + Ooze
		if (has(EssenceType.SCORPIO) && Random.Float() < 0.30f) {
			Buff.prolong(enemy, Cripple.class, 5f);
			Buff.affect(enemy, Ooze.class).set(Ooze.DURATION);
		}

		// Yog Sovereign: random affliction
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

		// Succubus: 20% Charm attacker
		if (has(EssenceType.SUCCUBUS) && Random.Float() < 0.20f) {
			Buff.affect(enemy, Charm.class, 5f).object = hero.id();
		}

		// DM-300: Reflect 25% melee damage back
		if (has(EssenceType.DM300) && damage > 0 && Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			int refl = Math.max(1, Math.round(damage * 0.25f));
			enemy.damage(refl, this);
		}

		return damage;
	}

	public void onEnemyKill(Hero hero, Mob mob) {
		if (hero == null || !hero.isAlive()) return;

		// Thief: +25% bonus gold (minimum 3g)
		if (has(EssenceType.THIEF)) {
			int bonus = Math.max(3, (mob.EXP + 1) * 3);
			Dungeon.gold += bonus;
			Statistics.goldCollected += bonus;
		}

		// Necromancer: heal 3 HP per kill
		if (has(EssenceType.NECROMANCER) && hero.HP < hero.HT) {
			hero.HP = Math.min(hero.HT, hero.HP + 3);
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}

		// Dwarf King: heal 6 HP + 5 Barrier per kill
		if (has(EssenceType.DWARF_KING)) {
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 6);
			}
			Buff.affect(hero, Barrier.class).incShield(5);
		}
	}

	// ===== ACTIVE ESSENCE SKILLS =====

	public boolean castSkill(Hero hero, EssenceType type) {
		if (!has(type) || !type.hasActiveSkill()) return false;
		int cd = getCooldown(type);
		if (cd > 0) {
			GLog.w(type.activeName + " is on cooldown (" + cd + " turns left).");
			return false;
		}

		int lvl = hero.lvl;
		switch (type) {
			case SNAKE:
				Buff.prolong(hero, Haste.class, 4f);
				hero.sprite.emitter().burst(Speck.factory(Speck.JET), 6);
				Sample.INSTANCE.play(Assets.Sounds.MISS);
				GLog.p("Quick Step! Your reflexes surge with serpentine speed!");
				break;

			case CRAB:
				Barkskin.conditionallyAppend(hero, 4 + lvl / 3, 2);
				Buff.affect(hero, Barrier.class).incShield(6 + lvl);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
				Sample.INSTANCE.play(Assets.Sounds.HIT_PARRY);
				GLog.p("Carapace Guard! A hardened chitin shell shields your body!");
				break;

			case THIEF:
				Buff.prolong(hero, Invisibility.class, 5f);
				hero.sprite.emitter().burst(Speck.factory(Speck.WOOL), 6);
				Sample.INSTANCE.play(Assets.Sounds.MELD);
				GLog.p("Shadow Dash! You fade out of sight!");
				break;

			case SKELETON:
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 14);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(hero.pos, m.pos)) {
						m.damage(Random.NormalIntRange(8 + lvl, 14 + 2 * lvl), hero);
					}
				}
				GLog.p("Bone Shatter! Razor bone shards erupt around you!");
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
				GLog.p("Iron Chains! Nearby foes are bound and weakened!");
				break;

			case BRUTE:
				Buff.prolong(hero, Adrenaline.class, 8f);
				Buff.prolong(hero, Bless.class, 8f);
				hero.sprite.showStatus(CharSprite.WARNING, "BEHEL-LA!!");
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						Buff.affect(m, Terror.class, 5f).object = hero.id();
					}
				}
				GLog.p("BEHEL-LA!! Your barbarian warcry shakes the Labyrinth!");
				break;

			case ELEMENTAL:
				CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 16);
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
						m.damage(Random.NormalIntRange(12 + lvl, 18 + 2 * lvl), hero);
						if (m.isAlive()) {
							if (Dungeon.level.water[m.pos] || m.isImmune(Burning.class) || Random.Int(2) == 0) {
								Buff.prolong(m, Chill.class, 5f);
							} else {
								Buff.affect(m, Burning.class).reignite(m);
							}
						}
					}
				}
				GLog.p("Elemental Nova! Fire and frost engulf nearby enemies!");
				break;

			case GOLEM:
				Buff.prolong(hero, BarbarianTotem.Gigantification.class, 10f);
				Buff.affect(hero, Barrier.class).incShield(20 + 2 * lvl);
				Barkskin.conditionallyAppend(hero, 8 + lvl / 2, 2);
				Buff.prolong(hero, Bless.class, 10f);
				Buff.prolong(hero, Adrenaline.class, 10f);
				hero.sprite.showStatus(CharSprite.POSITIVE, "GIGANTIFICATION!");
				hero.sprite.emitter().burst(Speck.factory(Speck.ROCK), 12);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p("GIGANTIFICATION! Your frame swells with unstoppable titan might (+30% melee damage, Shield, Barkskin, Bless, Adrenaline)!");
				break;

			case SUCCUBUS:
				Buff.prolong(hero, Haste.class, 4f);
				Buff.prolong(hero, Invisibility.class, 4f);
				Buff.affect(hero, Barrier.class).incShield(10 + lvl);
				hero.sprite.emitter().burst(ShadowParticle.UP, 10);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.p("Abyssal Blink! You slip into the shadows with a dark barrier!");
				break;

			case EVIL_EYE:
				Sample.INSTANCE.play(Assets.Sounds.RAY);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= 5) {
						m.damage(Random.NormalIntRange(18 + lvl, 26 + 2 * lvl), hero);
						if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.CURSE, 8);
					}
				}
				GLog.p("Disintegration Ray! Beams of lethal violet light pierce your foes!");
				break;

			case GOO:
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.BUBBLE), 14);
				Sample.INSTANCE.play(Assets.Sounds.WATER);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(Random.NormalIntRange(12 + lvl, 18 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.affect(m, Ooze.class).set(Ooze.DURATION);
						}
					}
				}
				GLog.p("Caustic Surge! Corrosive sludge splashes over surrounding enemies!");
				break;

			case TENGU:
				Buff.prolong(hero, Invisibility.class, 6f);
				Buff.prolong(hero, Haste.class, 6f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.SMOKE), 12);
				Sample.INSTANCE.play(Assets.Sounds.PUFF);
				GLog.p("Smoke Veil! You vanish into the wind like a phantom!");
				break;

			case DM300:
				Buff.affect(hero, Barrier.class).incShield(30 + 2 * lvl);
				Buff.prolong(hero, Adrenaline.class, 8f);
				Buff.prolong(hero, Haste.class, 8f);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				GLog.p("Supercharge! Overclocked titan energy courses through you!");
				break;

			case DWARF_KING:
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(Random.NormalIntRange(16 + lvl, 24 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.affect(m, Terror.class, 6f).object = hero.id();
							Buff.prolong(m, Weakness.class, 8f);
						}
					}
				}
				GLog.p("Royal Decree! Your sovereign command crushes all enemies in sight!");
				break;

			case YOG:
				PotionOfHealing.cure(hero);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(Random.NormalIntRange(35 + 2 * lvl, 45 + 3 * lvl), hero);
						if (m.sprite != null) m.sprite.emitter().burst(ShadowParticle.CURSE, 10);
					}
				}
				GLog.p("CATACLYSM! Old God power devastates every enemy in view!");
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
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		absorbed.clear();
		cooldowns.clear();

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
