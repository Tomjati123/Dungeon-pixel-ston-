/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class TownShopkeeper extends Shopkeeper {

	private int warnCooldown = 0;

	@Override
	protected boolean act() {
		if (warnCooldown > 0) {
			warnCooldown--;
		}
		return super.act();
	}

	@Override
	public String name() {
		return ModLang.t("Rafdonia Merchant", "พ่อค้าเมืองราฟโดเนีย");
	}

	@Override
	public String description() {
		return ModLang.t(
				"A sharp-eyed merchant supplying Labyrinth explorers with potions, rations, scrolls, and survival gear. He also buys back any loot you haul out of the depths.",
				"พ่อค้าตาคมผู้จำหน่ายน้ำยา เสบียง คัมภีร์ และอุปกรณ์เอาชีวิตรอดให้เหล่านักสำรวจเขาวงกต พร้อมรับซื้อของที่ขนกลับมาจากส่วนลึกด้วย");
	}

	@Override
	public void processHarm() {
		if (!Dungeon.level.heroFOV[pos]) {
			return;
		}
		if (warnCooldown <= 0) {
			warnCooldown = 5;
			yell(ModLang.t("Hey! No brawling in Rafdonia's market!", "เฮ้ย! ห้ามทะเลาะวิวาทในตลาดราฟโดเนียนะ!"));
		}

		// Cleanse harmful gas/fire around the market stall without fleeing
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				ArrayList<Blob> blobs = new ArrayList<>();
				for (Class c : new BlobImmunity().immunities()) {
					Blob b = Dungeon.level.blobs.get(c);
					if (b != null && b.volume > 0) {
						blobs.add(b);
					}
				}
				if (!blobs.isEmpty()) {
					PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 4);
					for (int i = 0; i < Dungeon.level.length(); i++) {
						if (PathFinder.distance[i] < Integer.MAX_VALUE) {
							boolean affected = false;
							for (Blob blob : blobs) {
								if (blob.cur[i] > 0) {
									blob.clear(i);
									affected = true;
								}
							}
							if (affected && Dungeon.level.heroFOV[i]) {
								CellEmitter.get(i).burst(Speck.factory(Speck.DISCOVER), 2);
							}
						}
					}
				}
				Actor.remove(this);
				return true;
			}
		});
	}

	@Override
	public String chatText() {
		return ModLang.t(
				"Every coin spent on potions and rations is a coin that keeps you breathing in the Labyrinth.\n\n"
						+ "Bring back spare gear from your expeditions and I'll give you fair gold for it!",
				"ทุกเหรียญที่จ่ายไปกับน้ำยาและเสบียงคือเหรียญที่ช่วยให้คุณรอดกลับมาหายใจจากเขาวงกตได้\n\n"
						+ "ขนของเหลือใช้กลับมาขายให้ข้าได้เลย ข้าให้ราคายุติธรรมเสมอ!");
	}
}
