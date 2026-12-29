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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/**
 * Dedicated hidden-icon bag tab for Monster Essences and Essence Extractors.
 * Stored as a sibling container on Belongings so it never takes a slot inside the main backpack.
 */
public class EssencePouch extends Bag {

	{
		image = ItemSpriteSheet.SHARD;
	}

	@Override
	public int capacity() {
		return 20;
	}

	@Override
	public boolean canHold(Item item) {
		if (item instanceof MonsterEssence || item instanceof EssenceExtractor) {
			return super.canHold(item);
		}
		return false;
	}

	public static boolean isPouchItem(Item item) {
		return item instanceof MonsterEssence || item instanceof EssenceExtractor;
	}

	public boolean isFull() {
		return items.size() >= capacity();
	}

	@Override
	public String name() {
		return ModLang.t("Essence Pouch", "กระเป๋าแกน");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A soul-bound pouch that stores Monster Essences and Essence Extractors separately from your main backpack.",
				"กระเป๋าผูกวิญญาณสำหรับเก็บผลึกแกนมอนสเตอร์และผลึกสกัดแกนแยกจากช่องเก็บของหลัก");
	}

	@Override
	public int value() {
		return 0;
	}
}
