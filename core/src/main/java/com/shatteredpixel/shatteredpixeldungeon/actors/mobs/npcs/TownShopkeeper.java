/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

public class TownShopkeeper extends Shopkeeper {

	@Override
	public String name() {
		return "Rafdonia Merchant";
	}

	@Override
	public String description() {
		return "A sharp-eyed merchant supplying Labyrinth explorers with potions, rations, scrolls, and survival gear. He also buys back any loot you haul out of the depths.";
	}

	@Override
	public void processHarm() {
		yell("Hey! No brawling in Rafdonia's market!");
	}

	@Override
	public String chatText() {
		return "Every coin spent on potions and rations is a coin that keeps you breathing in the Labyrinth.\n\n"
				+ "Bring back spare gear from your expeditions and I'll give you fair gold for it!";
	}
}
