/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class GoblinHideArmor extends Armor {

	{
		image = ItemSpriteSheet.GOBLIN_HIDE_ARMOR;
	}

	public GoblinHideArmor() {
		super(2);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing g = super.glowing();
		return g != null ? g : new ItemSprite.Glowing(0x44BB55, 1.3f);
	}

	@Override
	public String name() {
		return ModLang.t("Goblin Hide Armor", "เกราะหนังก็อบลิน");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Supple stitched hide taken from Goblin Forest hunters. Grants +15% evasion and occasionally "
						+ "shakes off Poison faster when struck.",
				"เกราะหนังเย็บอย่างคล่องตัวจากพรานป่าก็อบลิน เพิ่มอัตราหลบหลีก +15% "
						+ "และช่วยลดระยะเวลาพิษได้เป็นบางครั้ง");
	}

	@Override
	public float evasionFactor(Char owner, float evasion) {
		return super.evasionFactor(owner, evasion) * 1.15f;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender != null && defender.buff(Poison.class) != null && Random.Int(3) == 0) {
			defender.buff(Poison.class).detach();
		}
		return super.proc(attacker, defender, damage);
	}
}
