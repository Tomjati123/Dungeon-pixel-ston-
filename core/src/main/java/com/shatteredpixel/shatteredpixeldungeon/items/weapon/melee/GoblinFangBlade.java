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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class GoblinFangBlade extends MeleeWeapon {

	{
		image = ItemSpriteSheet.GOBLIN_FANG_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.25f;

		tier = 3;
		DLY = 0.75f; // Swift curved blade
	}

	@Override
	public int max(int lvl) {
		return Math.round(4f * (tier + 1)) + lvl * tier;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0x44CC55, 1.1f);
	}

	@Override
	public String name() {
		return ModLang.t("Goblin Fang Blade", "มีดเขี้ยวก็อบลิน");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A serrated emerald-stained blade prized by Goblin Forest raiders. Strikes quickly (0.75x delay), "
						+ "has a 25% chance to inflict Poison, and deals +25% bonus damage to poisoned or bleeding foes.",
				"มีดโค้งหยักอาบพิษสีมรกตของนักรบป่าก็อบลิน โจมตีรวดเร็ว (ดีเลย์ 0.75x) "
						+ "มีโอกาส 25% ติดพิษ และสร้างดาเมจเสริม +25% ใส่ศัตรูที่ติดพิษหรือเลือดไหล");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender != null && defender.isAlive()) {
			if (defender.buff(Poison.class) != null || defender.buff(Bleeding.class) != null) {
				damage = Math.round(damage * 1.25f);
			}
			if (Random.Int(4) == 0) {
				Buff.affect(defender, Poison.class).set(3 + buffedLvl());
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return ModLang.t("Choose an enemy to slash", "เลือกศัตรูที่จะฟันเฉือน");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(3 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 3 + buffedLvl() : 3;
		return ModLang.t(
				"Deliver a venomous slashing strike dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.",
				"ตวัดคมมีดพิษโจมตีฉับพลัน สร้างดาเมจเสริม +" + augment.damageFactor(dmgBoost));
	}
}
