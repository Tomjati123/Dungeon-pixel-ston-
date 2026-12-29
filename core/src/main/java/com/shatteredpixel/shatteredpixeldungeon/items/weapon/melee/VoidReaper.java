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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class VoidReaper extends MeleeWeapon {

	{
		image = ItemSpriteSheet.VOID_REAPER;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.7f;

		tier = 5;
		RCH = 2; // Reach weapon
	}

	@Override
	public int max(int lvl) {
		return Math.round(5.5f * (tier + 1)) + lvl * (tier + 1);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0xAA44FF, 0.8f);
	}

	@Override
	public String name() {
		return ModLang.t("Void Reaper", "เคียวแห่งห้วงมิติ");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"An abyssal scythe that slices through space itself. Attacks up to 2 tiles away "
						+ "with a 30% chance to inflict deep Bleeding.",
				"เคียวอาถรรพ์จากห้วงมิติที่ฟาดฟันทะลุอากาศ โจมตีไกลได้ 2 ช่อง "
						+ "และมีโอกาส 30% สร้างสถานะเลือดไหลอย่างรุนแรง");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender != null && defender.isAlive() && Random.Float() < 0.30f) {
			Buff.affect(defender, Bleeding.class).set(Math.max(2, damage * 0.35f));
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return ModLang.t("Choose an enemy to reap", "เลือกศัตรูที่จะเกี่ยววิญญาณ");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(8 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 8 + buffedLvl() : 8;
		return ModLang.t(
				"Reap through the void dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.",
				"ตวัดเคียวผ่ามิติ สร้างดาเมจเสริม +" + augment.damageFactor(dmgBoost));
	}
}
