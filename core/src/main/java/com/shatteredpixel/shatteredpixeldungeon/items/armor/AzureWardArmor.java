/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.armor;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class AzureWardArmor extends Armor {

	{
		image = ItemSpriteSheet.AZURE_WARD_ARMOR;
	}

	public AzureWardArmor() {
		super(4);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing g = super.glowing();
		return g != null ? g : new ItemSprite.Glowing(0x33AAFF, 0.9f);
	}

	@Override
	public String name() {
		return ModLang.t("Azure Ward Armor", "เกราะผลึกอาซูร์");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Crystal-woven mail from the Azure Rift. When struck, has a 20% chance to raise a small "
						+ "arcane Barrier shielding you from incoming damage.",
				"เกราะโซ่ผลึกเวทจากรอยแยกอาซูร์ เมื่อถูกโจมตีมีโอกาส 20% กางเกราะโล่อาร์เคนช่วยรับดาเมจ");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender != null && defender.isAlive() && Random.Int(5) == 0) {
			int shield = 3 + Math.max(0, buffedLvl());
			Barrier b = Buff.affect(defender, Barrier.class);
			if (b.shielding() < shield * 2) {
				b.incShield(shield);
			}
		}
		return super.proc(attacker, defender, damage);
	}
}
