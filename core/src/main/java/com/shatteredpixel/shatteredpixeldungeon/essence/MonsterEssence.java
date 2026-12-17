/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class MonsterEssence extends Item {

	public static final String AC_ABSORB = "ABSORB";

	public EssenceType essenceType = EssenceType.RAT;

	private static final String ESSENCE_TYPE = "essence_type";

	public MonsterEssence() {
		this(EssenceType.RAT);
	}

	public MonsterEssence(EssenceType type) {
		this.essenceType = type != null ? type : EssenceType.RAT;
		this.image = this.essenceType.spriteIcon;
		this.defaultAction = AC_ABSORB;
		this.stackable = false;
	}

	@Override
	public int image() {
		return essenceType != null ? essenceType.spriteIcon : super.image();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(essenceType.rankColor(), 0.6f);
	}

	@Override
	public String name() {
		return "[Rank " + essenceType.rank + "] " + essenceType.displayName;
	}

	@Override
	public String info() {
		StringBuilder sb = new StringBuilder();
		sb.append("A crystallized monster soul left behind in the Labyrinth. ");
		sb.append("Swallow it to permanently bind its power into your Soul Vessel, or sell it to the Rafdonia Merchant.\n\n");
		sb.append("Rank: ").append(essenceType.rank).append("\n");
		sb.append("Stats: ").append(essenceType.statSummary()).append("\n");
		sb.append("Passive - ").append(essenceType.passiveName).append(": ").append(essenceType.passiveDesc);
		if (essenceType.hasActiveSkill()) {
			sb.append("\nActive - ").append(essenceType.activeName)
					.append(" (CD ").append(essenceType.activeCooldown).append("t): ")
					.append(essenceType.activeDesc);
		}
		return sb.toString();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_ABSORB);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_ABSORB.equals(action)) {
			return "ABSORB";
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ABSORB.equals(action)) {
			HeroEssences he = HeroEssences.get(hero);
			if (he.has(essenceType)) {
				GLog.w("You have already absorbed " + essenceType.displayName + ". Sell duplicates in Rafdonia!");
				return;
			}
			if (he.count() >= he.maxSlots(hero)) {
				GLog.w("Your Soul Vessel is full (" + he.count() + "/" + he.maxSlots(hero)
						+ " slots)! Level up or purify an Essence at the Rafdonia Guild Hall.");
				return;
			}

			if (he.absorb(hero, essenceType)) {
				detach(hero.belongings.backpack);
				hero.spend(1f);
				hero.busy();
				hero.sprite.operate(hero.pos);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);

				String msg = "Absorbed [Rank " + essenceType.rank + "] " + essenceType.displayName
						+ "! (" + essenceType.statSummary() + ")";
				if (essenceType.hasActiveSkill()) {
					msg += " Unlocked active skill: " + essenceType.activeName + "!";
				}
				GLog.p(msg);
			}
		}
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
		return essenceType.sellValue();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ESSENCE_TYPE, essenceType.name());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(ESSENCE_TYPE)) {
			try {
				essenceType = EssenceType.valueOf(bundle.getString(ESSENCE_TYPE));
			} catch (IllegalArgumentException e) {
				essenceType = EssenceType.RAT;
			}
		}
		image = essenceType.spriteIcon;
	}
}
