/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class TitanBulwarkArmor extends Armor {

	{
		image = ItemSpriteSheet.TITAN_BULWARK_ARMOR;
	}

	public TitanBulwarkArmor() {
		super(5);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing g = super.glowing();
		return g != null ? g : new ItemSprite.Glowing(0xFFAA33, 1.0f);
	}

	@Override
	public String name() {
		return ModLang.t("Titan Bulwark Armor", "เกราะปราการไททัน");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Colossal golden-bound plate crafted for frontline juggernauts. Grants +1 extra max defense, "
						+ "and another +1 while your Strength exceeds its requirement by 2 or more.",
				"เกราะแผ่นเหล็กยักษ์ขอบทองสำหรับนักรบแนวหน้า เพิ่มพลังป้องกันสูงสุด +1 "
						+ "และเพิ่มอีก +1 เมื่อค่า Strength สูงกว่าความต้องการตั้งแต่ 2 แต้มขึ้นไป");
	}

	@Override
	public int DRMax(int lvl) {
		int bonus = 1;
		if (Dungeon.hero != null && isEquipped(Dungeon.hero) && Dungeon.hero.STR() - STRReq(lvl) >= 2) {
			bonus += 1;
		}
		return super.DRMax(lvl) + bonus;
	}
}
