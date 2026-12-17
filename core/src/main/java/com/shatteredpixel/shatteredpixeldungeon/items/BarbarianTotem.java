/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class BarbarianTotem extends Item {

	public static final String AC_ROAR = "ROAR";

	public static final float MAX_CHARGE = 100f;
	public static final float COST_WARCRY = 50f;
	public static final float COST_GIGANTIFY = 100f;

	public float charge = MAX_CHARGE;

	private static final String CHARGE = "charge";

	{
		image = ItemSpriteSheet.ARTIFACT_HORN1;
		unique = true;
		bones = false;
		defaultAction = AC_ROAR;
	}

	public void gainCharge(float amount) {
		if (charge < MAX_CHARGE) {
			charge = Math.min(MAX_CHARGE, charge + amount);
			updateQuickslot();
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (charge >= COST_GIGANTIFY) {
			return new ItemSprite.Glowing(0xFF4411, 0.45f);
		} else if (charge >= COST_WARCRY) {
			return new ItemSprite.Glowing(0xDD8822, 0.8f);
		}
		return null;
	}

	@Override
	public String name() {
		return "Warhorn of Karui";
	}

	@Override
	public String info() {
		return "A sacred carved warhorn carried by warriors of the Barbarian tribe. "
				+ "It channels primal fury, recharging naturally each turn (+2.5%) and surging whenever you take damage or slay an enemy (+8%).\n\n"
				+ "Current Fury: " + (int) charge + " / 100%\n\n"
				+ "_-_ _Behel-la! Warcry (50%)_: Roar with savage might to gain Adrenaline, Bless (6 turns), a Barrier, and terrify adjacent enemies.\n"
				+ "_-_ _Gigantification (100%)_: Awaken your Barbarian bloodline! Grow to towering giant size for 10 turns, gaining +30% melee damage, massive Barrier, Barkskin, Bless, and Adrenaline.";
	}

	@Override
	public String status() {
		return (int) charge + "%";
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		actions.add(AC_ROAR);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_ROAR.equals(action)) {
			return "BEHEL-LA!";
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ROAR.equals(action)) {
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndOptions(
							new ItemSprite(BarbarianTotem.this),
							"Warhorn of Karui (" + (int) charge + "% Fury)",
							"Channel your Barbarian fury:",
							"Behel-la! Warcry (50% Fury)",
							"Gigantification (100% Fury)"
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								castWarcry(hero);
							} else if (index == 1) {
								castGigantification(hero);
							}
						}

						@Override
						protected boolean enabled(int index) {
							if (index == 0) return charge >= COST_WARCRY;
							if (index == 1) return charge >= COST_GIGANTIFY;
							return false;
						}
					});
				}
			});
		}
	}

	private void castWarcry(Hero hero) {
		if (charge < COST_WARCRY) {
			GLog.w("Not enough Fury! (" + (int) charge + "/50%)");
			return;
		}
		charge -= COST_WARCRY;
		updateQuickslot();

		Buff.prolong(hero, Adrenaline.class, 6f);
		Buff.prolong(hero, Bless.class, 6f);
		Buff.affect(hero, Barrier.class).incShield(6 + hero.lvl);

		hero.sprite.showStatus(CharSprite.WARNING, "BEHEL-LA!!");
		CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 10);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);

		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.adjacent(hero.pos, m.pos)) {
				Buff.affect(m, Terror.class, 3f).object = hero.id();
			}
		}

		GLog.p("BEHEL-LA!! Your fierce warcry shakes the battlefield!");
		hero.spendAndNext(Actor.TICK);
	}

	private void castGigantification(Hero hero) {
		if (charge < COST_GIGANTIFY) {
			GLog.w("Not enough Fury! (" + (int) charge + "/100%)");
			return;
		}
		charge -= COST_GIGANTIFY;
		updateQuickslot();

		Buff.prolong(hero, Gigantification.class, 10f);
		Buff.affect(hero, Barrier.class).incShield(15 + 2 * hero.lvl);
		Barkskin.conditionallyAppend(hero, 5 + hero.lvl / 2, 2);
		Buff.prolong(hero, Bless.class, 10f);
		Buff.prolong(hero, Adrenaline.class, 10f);

		hero.sprite.showStatus(CharSprite.WARNING, "BEHEL-LA!! GIGANTIFY!");
		CellEmitter.center(hero.pos).burst(Speck.factory(Speck.ROCK), 14);
		CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 12);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);

		GLog.p("GIGANTIFICATION! Your Barbarian body swells with colossal power (+30% melee damage, Barrier, Barkskin, Bless, Adrenaline)!");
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
		return 0;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(CHARGE, charge);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		charge = bundle.contains(CHARGE) ? bundle.getFloat(CHARGE) : MAX_CHARGE;
	}

	public static class Gigantification extends FlavourBuff {

		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.BERSERK;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.35f, 0.1f);
		}

		@Override
		public String name() {
			return "Gigantification";
		}

		@Override
		public String desc() {
			return "Your Barbarian bloodline is fully awakened! Your towering body deals +30% bonus melee damage for " + dispTurns() + " more turns.";
		}
	}
}
