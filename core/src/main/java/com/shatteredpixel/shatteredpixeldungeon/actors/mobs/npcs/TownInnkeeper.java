/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.TownReturnStone;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class TownInnkeeper extends NPC {

	{
		spriteClass = BlacksmithSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	private static final int REST_COST = 25;
	private static final int RETURN_STONE_COST = 60;
	private boolean freeRestUsed = false;
	private static final String FREE_REST_USED = "free_rest_used";

	@Override
	public String name() {
		return ModLang.t("Innkeeper", "เจ้าของโรงเตี๊ยม");
	}

	@Override
	public String description() {
		return ModLang.t(
				"The hearty keeper of the Barbarian's Rest tavern. A warm meal and a sturdy bunk here can mend almost any wound.",
				"เจ้าของโรงเตี๊ยม 'ที่พักคนเถื่อน' ผู้ใจกว้าง สตูว์ร้อนๆ กับเตียงนุ่มๆ ที่นี่ช่วยเยียวยาได้แทบทุกบาดแผล");
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && sprite != null) {
			sprite.turnTo(pos, Dungeon.hero.pos);
		}
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		// Safe in town
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		sprite.turnTo(pos, Dungeon.hero.pos);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				final int cost = freeRestUsed ? GuildProgression.discountedPrice(REST_COST) : 0;
				final int stoneCost = GuildProgression.discountedPrice(RETURN_STONE_COST);
				String restLabel = cost == 0
						? ModLang.t("Rest & Feast (Free First Stay)", "พักผ่อนและกินอิ่ม (ฟรีครั้งแรก)")
						: ModLang.t("Rest & Feast (" + cost + " Gold)", "พักผ่อนและกินอิ่ม (" + cost + " ทอง)");

				CurrencyIndicator.showGold = true;
				GameScene.show(new WndOptions(
						sprite(),
						name(),
						ModLang.t(
								"Welcome to the Barbarian's Rest! Looking beat up from the Labyrinth? "
										+ "Take a bed and a hot stew to recover your full health, cleanse afflictions, and fill your stomach.",
								"ยินดีต้อนรับสู่โรงเตี๊ยม 'ที่พักคนเถื่อน'! สะบักสะบอมกลับมาจากเขาวงกตล่ะสิ? "
										+ "มานอนพักและกินสตูว์ร้อนๆ เพื่อฟื้นพลังชีวิตเต็ม รักษาสถานะผิดปกติ และเติมพลังท้องให้เต็มสิ"),
						restLabel,
						ModLang.t("Buy Return Stone (" + stoneCost + " Gold)", "ซื้อหินวาร์ปกลับเมือง (" + stoneCost + " ทอง)"),
						ModLang.t("Hear Tavern Rumors", "ฟังข่าวลือในโรงเตี๊ยม"),
						ModLang.t("Leave", "ออก")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							if (Dungeon.gold < cost) {
								GLog.w(ModLang.t("You don't have enough gold for a room.", "คุณมีทองไม่พอสำหรับค่าที่พัก"));
								return;
							}
							if (cost > 0) {
								Dungeon.gold -= cost;
							} else {
								freeRestUsed = true;
							}

							Dungeon.hero.HP = Dungeon.hero.HT;
							PotionOfHealing.cure(Dungeon.hero);
							Hunger hunger = Dungeon.hero.buff(Hunger.class);
							if (hunger != null) {
								hunger.satisfy(Hunger.STARVING);
							}
							Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 8);
							Sample.INSTANCE.play(Assets.Sounds.DRINK);
							GLog.p(ModLang.t(
									"You rest soundly at the inn. Your health and vigor are fully restored!",
									"คุณหลับพักผ่อนเต็มอิ่มที่โรงเตี๊ยม พลังชีวิตและเรี่ยวแรงฟื้นฟูสมบูรณ์!"));
						} else if (index == 1) {
							if (Dungeon.gold < stoneCost) {
								GLog.w(ModLang.t(
										"You need " + stoneCost + " Gold for a Rafdonia Return Stone.",
										"คุณต้องใช้ " + stoneCost + " ทองเพื่อซื้อหินวาร์ปกลับราฟโดเนีย"));
								return;
							}
							Dungeon.gold -= stoneCost;
							TownReturnStone stone = new TownReturnStone();
							if (!stone.doPickUp(Dungeon.hero)) {
								Dungeon.level.drop(stone, Dungeon.hero.pos).sprite.drop();
							}
							Sample.INSTANCE.play(Assets.Sounds.GOLD);
							GLog.p(ModLang.t(
									"Purchased a Rafdonia Return Stone! Crush it inside the Labyrinth to warp back to Town.",
									"ซื้อหินวาร์ปกลับราฟโดเนียแล้ว! กดใช้ในเขาวงกตเพื่อวาร์ปกลับเมืองทันที"));
						} else if (index == 2) {
							GameScene.show(new WndTitledMessage(
									sprite(),
									ModLang.t("Tavern Rumors", "ข่าวลือในโรงเตี๊ยม"),
									ModLang.t(
											"\"Heard the veterans talking last night? Some monsters deep inside the Labyrinth leave behind glowing Essences—swallow matching pairs and you'll awaken hidden Essence Synergies!\n\n"
													+ "And don't forget to check the Guild Master's Bounty Board. Higher Explorer Ranks earn hefty discounts here and unlock rare goods at the Market.\"",
											"\"ได้ยินพวกนักสำรวจรุ่นเก๋าคุยกันเมื่อคืนไหม? มอนสเตอร์ในเขาวงกตจะทิ้งผลึกเอสเซนส์เรืองแสงไว้ หากดูดซับคู่ที่เข้าตระกูลกันได้จะปลุกพลังคอมโบลับ (Essence Synergy)!\n\n"
													+ "แล้วอย่าลืมแวะรับภารกิจที่กิลด์นักสำรวจล่ะ ยิ่งแรงก์สูงยิ่งได้ส่วนลดที่นี่แถมปลดล็อกของหายากในตลาดด้วยนะ\"")
							));
						}
					}

					@Override
					protected boolean enabled(int index) {
						if (index == 0) {
							return Dungeon.gold >= cost;
						} else if (index == 1) {
							return Dungeon.gold >= stoneCost;
						}
						return super.enabled(index);
					}

					@Override
					public void hide() {
						super.hide();
						CurrencyIndicator.showGold = false;
					}
				});
			}
		});
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FREE_REST_USED, freeRestUsed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		freeRestUsed = bundle.getBoolean(FREE_REST_USED);
	}
}
