/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class BarbarianAxe extends MeleeWeapon {

	{
		image = ItemSpriteSheet.HAND_AXE;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.85f;

		tier = 1;
		bones = false;
	}

	@Override
	public int min(int lvl) {
		return 2 + lvl;
	}

	@Override
	public int max(int lvl) {
		return 11 + 2 * lvl;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0xCC4422, 1.2f);
	}

	@Override
	public String name() {
		return "Tribal Cleaver";
	}

	@Override
	public String desc() {
		return "A notched, heavy iron cleaver forged in the Barbarian sanctuary of the northern wastes. "
				+ "Slightly cruder than a soldier's blade, yet far more devastating in brute hands.";
	}

	@Override
	public String targetingPrompt() {
		return "Choose an enemy to cleave";
	}

	@Override
	protected int baseChargeUse(Hero hero, Char target) {
		if (hero.buff(Sword.CleaveTracker.class) != null) {
			return 0;
		} else {
			return 1;
		}
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(4 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 4 + buffedLvl() : 4;
		return "Deliver a brutal overhead cleave dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.";
	}
}
