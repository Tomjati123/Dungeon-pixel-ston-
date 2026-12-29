/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.bags;

import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.essence.SoulVessel;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.special.RiftEmber;
import com.shatteredpixel.shatteredpixeldungeon.items.special.WhetstoneOfFury;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageGrimoire;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItem;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class SpecialRelicBag extends Bag {

	{
		image = ItemSpriteSheet.SPECIAL_RELIC_BAG;
	}

	@Override
	public boolean canHold(Item item) {
		if (item instanceof MonsterEssence
				|| item instanceof EssenceExtractor
				|| item instanceof SoulVessel
				|| item instanceof MageGrimoire
				|| item instanceof NumberedItem
				|| item instanceof RiftEmber
				|| item instanceof WhetstoneOfFury) {
			return super.canHold(item);
		}
		return false;
	}

	@Override
	public int capacity() {
		return 19;
	}

	@Override
	public String name() {
		return ModLang.t("Special Vault", "คลังไอเทมพิเศษ");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A gilded dimensional pouch that keeps your Monster Essences, Numbered Relics, Soul Vessel, "
						+ "Arcane Grimoire, and Special Rift Consumables neatly organized.",
				"กระเป๋ามิติขอบทองสำหรับจัดเก็บผลึกแกนมอนสเตอร์ รีลิกหมายเลข ภาชนะวิญญาณ คัมภีร์วงแหวนเวท "
						+ "และไอเทมพิเศษจากรอยแยกอย่างเป็นระเบียบ");
	}

	@Override
	public int value() {
		return 50;
	}
}
