/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.numbered;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class NumberedItem extends Item {

	public static final String AC_ATTUNE = "ATTUNE";
	public static final String AC_UNATTUNE = "UNATTUNE";
	public static final String AC_USE = "USE";

	public NumberedItemType relicType = NumberedItemType.NO_9104_SPYGLASS;
	public boolean attuned = false;
	public int cooldown = 0;
	public int cheatDeathCooldown = 0;
	public int passiveCounter = 0;

	private static final String RELIC_TYPE = "relic_type";
	private static final String ATTUNED = "attuned";
	private static final String COOLDOWN = "cooldown";
	private static final String CHEAT_CD = "cheat_death_cd";
	private static final String PASSIVE_COUNTER = "passive_counter";

	public NumberedItem() {
		this(NumberedItemType.NO_9104_SPYGLASS);
	}

	public NumberedItem(NumberedItemType type) {
		this.relicType = type != null ? type : NumberedItemType.NO_9104_SPYGLASS;
		this.image = this.relicType.spriteIcon;
		this.stackable = false;
		this.bones = false;
		refreshDefaultAction();
	}

	public void refreshDefaultAction() {
		if (attuned && relicType.hasActiveSkill()) {
			defaultAction = AC_USE;
		} else if (!attuned) {
			defaultAction = AC_ATTUNE;
		} else {
			defaultAction = null;
		}
	}

	@Override
	public int image() {
		return relicType != null ? relicType.spriteIcon : super.image();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(relicType.glowColor, attuned ? 0.35f : 0.85f);
	}

	@Override
	public String name() {
		return relicType.fullTitle() + (attuned ? " [ON]" : "");
	}

	@Override
	public String status() {
		if (attuned) {
			if (relicType.hasActiveSkill() && cooldown > 0) {
				return Integer.toString(cooldown);
			}
			if (relicType == NumberedItemType.NO_0109_DEATHLESS_CROWN && cheatDeathCooldown > 0) {
				return "CD";
			}
			return "ON";
		}
		return relicType.shortTag();
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		int used = hero != null ? HeroNumberedItems.attunedCount(hero) : 0;
		int max = hero != null ? HeroNumberedItems.maxAttuned(hero) : 2;

		StringBuilder sb = new StringBuilder();
		sb.append("A one-of-a-kind Numbered Relic stamped _").append(relicType.code()).append("_. ");
		sb.append("Only one of each number can ever appear in a single expedition!\n\n");
		sb.append("Grade: ").append(relicType.tierLabel()).append("\n");
		sb.append("Status: ").append(attuned ? "_ATTUNED (Active)_" : "Unattuned (Inactive)")
				.append("  [Slots: ").append(used).append("/").append(max).append("]\n\n");
		sb.append("Effect: ").append(relicType.effectDesc);
		if (relicType.tradeoffDesc != null) {
			sb.append("\nTrade-off: ").append(relicType.tradeoffDesc);
		}
		if (relicType.hasActiveSkill()) {
			sb.append("\n\nActive - _").append(relicType.activeName).append("_ (CD ")
					.append(relicType.activeCooldown).append("t): ").append(relicType.activeDesc);
			if (cooldown > 0) {
				sb.append("\n(Cooldown remaining: ").append(cooldown).append(" turns)");
			}
		}
		if (relicType == NumberedItemType.NO_0109_DEATHLESS_CROWN && cheatDeathCooldown > 0) {
			sb.append("\n\n(Deathless Ward recharging: ").append(cheatDeathCooldown).append(" turns)");
		}
		sb.append("\n\n_(You can attune up to 2 Numbered Items, or 3 starting at Level 15. Unattune before dropping or selling.)_");
		return sb.toString();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (attuned) {
			if (relicType.hasActiveSkill()) {
				actions.add(AC_USE);
			}
			actions.add(AC_UNATTUNE);
			actions.remove(AC_DROP);
			actions.remove(AC_THROW);
		} else {
			actions.add(AC_ATTUNE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_ATTUNE.equals(action)) return "ATTUNE";
		if (AC_UNATTUNE.equals(action)) return "UNATTUNE";
		if (AC_USE.equals(action)) return "USE";
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ATTUNE.equals(action)) {
			if (attuned) return;
			int max = HeroNumberedItems.maxAttuned(hero);
			int cur = HeroNumberedItems.attunedCount(hero);
			if (cur >= max) {
				GLog.w("You can only attune " + max + " Numbered Items at once (" + cur + "/" + max + ")! Unattune one first, or reach Level 15 for a 3rd slot.");
				return;
			}
			attuned = true;
			refreshDefaultAction();
			hero.updateHT(false);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			updateQuickslot();
			GLog.p("Attuned " + relicType.fullTitle() + "! (" + (cur + 1) + "/" + max + " slots)");
			hero.spendAndNext(Actor.TICK);
		} else if (AC_UNATTUNE.equals(action)) {
			if (!attuned) return;
			if (relicType.extraEssenceSlots > 0) {
				HeroEssences he = HeroEssences.peek(hero);
				int newMax = he != null ? he.maxSlots(hero) - relicType.extraEssenceSlots : 0;
				if (he != null && he.count() > newMax) {
					GLog.w("Cannot unattune " + relicType.fullTitle() + " while holding "
							+ he.count() + "/" + newMax + " Essences! Purify an Essence in Rafdonia first.");
					return;
				}
			}
			attuned = false;
			refreshDefaultAction();
			hero.updateHT(false);
			Sample.INSTANCE.play(Assets.Sounds.READ);
			updateQuickslot();
			GLog.i("Unattuned " + relicType.fullTitle() + ".");
			hero.spendAndNext(Actor.TICK);
		} else if (AC_USE.equals(action)) {
			if (!attuned) {
				GLog.w("You must ATTUNE " + relicType.fullTitle() + " before using its active ability!");
				return;
			}
			castActive(hero);
		}
	}

	private void castActive(Hero hero) {
		if (!relicType.hasActiveSkill()) return;
		if (cooldown > 0) {
			GLog.w(relicType.activeName + " is recharging (" + cooldown + " turns left).");
			return;
		}

		int lvl = hero.lvl;
		switch (relicType) {
			case NO_9104_SPYGLASS:
				Buff.prolong(hero, MindVision.class, 6f);
				Dungeon.observe();
				Sample.INSTANCE.play(Assets.Sounds.SCAN);
				GLog.p(relicType.code() + " Scan Perimeter! All enemies on this floor are revealed!");
				break;

			case NO_4880_BLOOD_VIAL: {
				int cost = Math.max(1, Math.round(hero.HP * 0.15f));
				if (hero.HP <= cost) {
					GLog.w("Your health is too low to trigger Blood Surge!");
					return;
				}
				hero.HP -= cost;
				int shield = Math.max(8, Math.round(hero.HT * 0.30f));
				Buff.affect(hero, Barrier.class).incShield(shield);
				Buff.prolong(hero, Adrenaline.class, 6f);
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
				Sample.INSTANCE.play(Assets.Sounds.DRINK);
				GLog.p(relicType.code() + " Blood Surge! Sacrificed " + cost + " HP for +" + shield + " Barrier & Adrenaline!");
				break;
			}

			case NO_2904_AEGIS_STONE:
				Barkskin.conditionallyAppend(hero, 6 + lvl / 2, 2);
				Buff.affect(hero, Barrier.class).incShield(16 + lvl);
				Buff.prolong(hero, Roots.class, 2f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.ROCK), 10);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p(relicType.code() + " Fortress Stance! You brace into an immovable wall!");
				break;

			case NO_1842_ABYSS_EYE:
				Buff.prolong(hero, MindVision.class, 10f);
				Buff.prolong(hero, Awareness.class, 10f);
				Dungeon.observe();
				Sample.INSTANCE.play(Assets.Sounds.SCAN);
				GLog.p(relicType.code() + " Abyssal Sight! Foes, traps, and secrets lay bare before you!");
				break;

			case NO_0912_CHRONOS_SUNDIAL:
				Buff.prolong(hero, Haste.class, 8f);
				Buff.prolong(hero, Invisibility.class, 4f);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 10);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.p(relicType.code() + " Time Warp! Time bends around you!");
				break;

			case NO_0648_CALAMITY_CENSER:
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				CellEmitter.center(hero.pos).burst(ShadowParticle.CURSE, 14);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(Random.NormalIntRange(18 + lvl, 24 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.prolong(m, Vulnerable.class, 8f);
							Buff.prolong(m, Weakness.class, 8f);
						}
					}
				}
				GLog.p(relicType.code() + " Calamity Burst! Ruinous smoke engulfs every foe in sight!");
				break;

			case NO_0377_TITAN_GAUNTLET:
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 16);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(Random.NormalIntRange(15 + lvl, 22 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.prolong(m, Paralysis.class, 3f);
						}
					}
				}
				GLog.p(relicType.code() + " Earthshaker Slam! Shockwaves shatter and stun nearby foes!");
				break;

			default:
				return;
		}

		cooldown = relicType.activeCooldown;
		updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return relicType.sellPrice;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RELIC_TYPE, relicType.name());
		bundle.put(ATTUNED, attuned);
		bundle.put(COOLDOWN, cooldown);
		bundle.put(CHEAT_CD, cheatDeathCooldown);
		bundle.put(PASSIVE_COUNTER, passiveCounter);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(RELIC_TYPE)) {
			try {
				relicType = NumberedItemType.valueOf(bundle.getString(RELIC_TYPE));
			} catch (IllegalArgumentException e) {
				relicType = NumberedItemType.NO_9104_SPYGLASS;
			}
		}
		attuned = bundle.getBoolean(ATTUNED);
		cooldown = bundle.getInt(COOLDOWN);
		cheatDeathCooldown = bundle.getInt(CHEAT_CD);
		passiveCounter = bundle.getInt(PASSIVE_COUNTER);
		image = relicType.spriteIcon;
		refreshDefaultAction();
	}
}
