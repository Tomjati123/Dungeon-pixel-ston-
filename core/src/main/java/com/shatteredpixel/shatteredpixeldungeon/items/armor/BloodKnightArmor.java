/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class BloodKnightArmor extends Armor {

	{
		image = ItemSpriteSheet.BLOOD_KNIGHT_ARMOR;
	}

	public BloodKnightArmor() {
		super(4);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing g = super.glowing();
		return g != null ? g : new ItemSprite.Glowing(0xCC2244, 1.0f);
	}

	@Override
	public String name() {
		return ModLang.t("Blood Knight Armor", "เกราะอัศวินโลหิต");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Crimson-plated armor forged in the Blood Citadel. Razor edges have a 25% chance to inflict "
						+ "Bleeding back on melee attackers.",
				"เกราะเกล็ดสีชาดจากปราสาทโลหิต คมเกราะมีโอกาส 25% สะท้อนสถานะเลือดไหลกลับใส่ศัตรูที่โจมตีระยะประชิด");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker != null && attacker.isAlive() && attacker != defender && Random.Int(4) == 0) {
			Buff.affect(attacker, Bleeding.class).set(Math.max(2, damage * 0.25f));
		}
		return super.proc(attacker, defender, damage);
	}
}
