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
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class TribalBattleaxe extends MeleeWeapon {

	{
		image = ItemSpriteSheet.TRIBAL_BATTLEAXE;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 0.8f;

		tier = 3;
		ACC = 1.15f;
	}

	@Override
	public int max(int lvl) {
		return 5 * (tier + 1) + lvl * (tier + 1);
	}

	@Override
	public int damageRoll(Char owner) {
		int dmg = super.damageRoll(owner);
		if (owner instanceof Hero) {
			int excessStr = ((Hero) owner).STR() - STRReq();
			if (excessStr >= 2) {
				dmg += excessStr / 2;
			}
		}
		return dmg;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0xDD6622, 1.3f);
	}

	@Override
	public String name() {
		return ModLang.t("Tribal Battleaxe", "ขวานศึกชนเผ่า");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A broad iron war axe etched with northern clan totems. Slightly more accurate than common axes "
						+ "and gains +1 bonus damage for every 2 points of Strength above its requirement.",
				"ขวานศึกเหล็กกว้างสลักลวดลายเผ่าคนเถื่อนทางเหนือ แม่นยำกว่าขวานทั่วไป "
						+ "และได้รับดาเมจเสริม +1 ต่อทุก ๆ ค่า Strength ที่เกินความต้องการ 2 แต้ม");
	}

	@Override
	public String targetingPrompt() {
		return ModLang.t("Choose an enemy to cleave", "เลือกศัตรูที่จะฟันผ่า");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(5 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 5 + buffedLvl() : 5;
		return ModLang.t(
				"Perform a heavy clan cleave dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.",
				"ฟาดขวานศึกชนเผ่าอย่างรุนแรง สร้างดาเมจเสริม +" + augment.damageFactor(dmgBoost));
	}
}
