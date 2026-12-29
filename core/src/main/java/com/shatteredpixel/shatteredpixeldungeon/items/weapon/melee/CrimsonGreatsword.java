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
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class CrimsonGreatsword extends MeleeWeapon {

	{
		image = ItemSpriteSheet.CRIMSON_GREATSWORD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.85f;

		tier = 4;
	}

	@Override
	public int max(int lvl) {
		return 5 * (tier + 1) + lvl * (tier + 1);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0xCC1133, 0.9f);
	}

	@Override
	public String name() {
		return ModLang.t("Crimson Greatsword", "ดาบคลั่งโลหิต");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A gothic blood-forged greatsword from the Blood Citadel. Restores 3–6% Max HP when slaying an enemy "
						+ "and deals +20% damage while your HP is below 35%.",
				"ดาบใหญ่กอธิกหลอมด้วยโลหิตจากปราสาทโลหิต เมื่อสังหารศัตรูจะฟื้นฟู HP 3–6% ของ HP สูงสุด "
						+ "และสร้างดาเมจเพิ่ม +20% เมื่อ HP ต่ำกว่า 35%");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker != null && attacker.HP <= attacker.HT * 0.35f) {
			damage = Math.round(damage * 1.2f);
		}
		int result = super.proc(attacker, defender, damage);
		if (attacker instanceof Hero && defender != null && result >= defender.HP && defender.isAlive()) {
			int heal = Math.max(2, Math.round(attacker.HT * (0.03f + 0.005f * Math.min(6, Math.max(0, buffedLvl())))));
			int actual = Math.min(heal, attacker.HT - attacker.HP);
			if (actual > 0) {
				attacker.HP += actual;
				if (attacker.sprite != null) {
					attacker.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(actual), FloatingText.HEALING);
				}
			}
		}
		return result;
	}

	@Override
	public String targetingPrompt() {
		return ModLang.t("Choose an enemy to rend", "เลือกศัตรูที่จะฟันสะบั้น");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(7 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 7 + buffedLvl() : 7;
		return ModLang.t(
				"Unleash a crimson cleave dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.",
				"ปลดปล่อยเพลงดาบโลหิตฟาดฟัน สร้างดาเมจเสริม +" + augment.damageFactor(dmgBoost));
	}
}
