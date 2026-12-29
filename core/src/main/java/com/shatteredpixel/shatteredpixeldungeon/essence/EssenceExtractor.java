/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.List;

public class EssenceExtractor extends Item {

	public static final String AC_EXTRACT = "EXTRACT";

	{
		image = ItemSpriteSheet.MAGIC_INFUSE;
		stackable = true;
		defaultAction = AC_EXTRACT;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0xFFAA44, 0.7f);
	}

	@Override
	public String name() {
		return ModLang.t("Essence Extractor", "ผลึกสกัดแกน");
	}

	@Override
	public String info() {
		return ModLang.t(
				"A finely tuned arcane prism crafted in Rafdonia's Alchemy Workshop. Use it anywhere—even deep inside the Labyrinth—to safely extract 1 absorbed Monster Essence from your Soul Vessel back into a crystallized item.\n\n"
						+ "Unlike the Guild Master's Purification (which permanently erases an Essence), extraction preserves the crystal so you can re-absorb, store, or sell it later.",
				"ผลึกเวทมนตร์ที่หลอมขึ้นอย่างประณีตในโรงแปรธาตุเมืองราฟโดเนีย ใช้ได้ทุกที่แม้ในส่วนลึกของเขาวงกต เพื่อถอดแกนมอนสเตอร์ที่ดูดซับแล้ว 1 ชิ้นกลับคืนเป็นผลึกเอสเซนส์เข้ากระเป๋า\n\n"
						+ "ต่างจากพิธีชำระล้างของหัวหน้ากิลด์ที่ลบแกนทิ้งถาวร การสกัดแกนจะคงผลึกไว้ครบถ้วนให้คุณนำไปเก็บ ดูดซับใหม่ หรือขายได้");
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_EXTRACT);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_EXTRACT.equals(action)) {
			return ModLang.t("EXTRACT", "สกัดแกน");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!AC_EXTRACT.equals(action)) return;

		final HeroEssences he = HeroEssences.get(hero);
		final List<EssenceType> absorbed = new ArrayList<>(he.list());
		if (absorbed.isEmpty()) {
			GLog.w(ModLang.t(
					"You have no absorbed Essences in your Soul Vessel to extract.",
					"คุณยังไม่มีแกนที่ดูดซับในภาชนะวิญญาณให้ถอดออก"));
			return;
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				String[] options = new String[absorbed.size() + 1];
				for (int i = 0; i < absorbed.size(); i++) {
					EssenceType t = absorbed.get(i);
					options[i] = ModLang.t(
							"Extract [R" + t.rank + "] " + t.displayName,
							"ถอด [R" + t.rank + "] " + t.localizedName());
				}
				options[absorbed.size()] = ModLang.t("Cancel", "ยกเลิก");

				GameScene.show(new WndScrollableOptions(
						new ItemSprite(EssenceExtractor.this),
						ModLang.t("Essence Extractor", "ผลึกสกัดแกน"),
						ModLang.t(
								"Choose an absorbed Essence to safely extract back into your backpack (" + he.count() + "/" + he.maxSlots(hero) + " slots used).\n\n"
										+ "Consumes 1 Essence Extractor.",
								"เลือกแกนที่ดูดซับแล้วเพื่อถอดคืนเป็นผลึกเอสเซนส์เข้ากระเป๋า (ใช้ไป " + he.count() + "/" + he.maxSlots(hero) + " สล็อต)\n\n"
										+ "ใช้ผลึกสกัดแกน 1 ชิ้น"),
						options
				) {
					@Override
					protected void onSelect(int index) {
						if (index < 0 || index >= absorbed.size()) return;
						if (quantity() <= 0 || !hero.belongings.contains(EssenceExtractor.this)) return;

						EssenceType target = absorbed.get(index);
						if (!he.has(target)) return;

						if (hero.belongings.essencePouch != null && hero.belongings.essencePouch.isFull()) {
							GLog.w(ModLang.t(
									"Your Essence Pouch is full (20/20)! Sell or drop a crystal first.",
									"กระเป๋าแกนเต็มแล้ว (20/20)! กรุณาขายหรือทิ้งผลึกแกนก่อน"));
							return;
						}

						if (he.purge(hero, target)) {
							detach(hero.belongings.essencePouch != null ? hero.belongings.essencePouch : hero.belongings.backpack);
							MonsterEssence crystal = new MonsterEssence(target);
							crystal.identify();
							if (!crystal.doPickUp(hero)) {
								Dungeon.level.drop(crystal, hero.pos).sprite.drop();
							}
							hero.spend(1f);
							hero.busy();
							hero.sprite.operate(hero.pos);
							hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
							Sample.INSTANCE.play(Assets.Sounds.EVOKE);
							GLog.p(ModLang.t(
									"Extracted [Rank " + target.rank + "] " + target.displayName
											+ " back into crystal form! (Slots: " + he.count() + "/" + he.maxSlots(hero) + ")",
									"ถอดแกน [ระดับ " + target.rank + "] " + target.localizedName()
											+ " คืนเป็นผลึกเรียบร้อย! (สล็อต: " + he.count() + "/" + he.maxSlots(hero) + ")"));
						}
					}
				});
			}
		});
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 110 * quantity;
	}
}
