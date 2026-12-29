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
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.essence.SoulVessel;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageGrimoire;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PylonSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.List;

public class TownEssenceAltar extends NPC {

	public static final int EXTRACT_COST = 500;
	public static final int EXTRACTOR_PRICE = 550;

	{
		spriteClass = AltarSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	public static class AltarSprite extends PylonSprite {
		public AltarSprite() {
			super();
			activate();
		}

		@Override
		public void turnTo(int from, int to) {
			// Stationary crystalline altar
		}
	}

	@Override
	public String name() {
		return ModLang.t("Essence Extraction Altar", "แท่นสกัดแกน");
	}

	@Override
	public String description() {
		return ModLang.t(
				"A resonant arcane spire erected inside Rafdonia's Eastern Workshop. For 500 Gold, it safely separates an absorbed Monster Essence from your soul and returns it intact as a crystallized item.\n\n"
						+ "It also dispenses portable Essence Extractors for deep Labyrinth expeditions.",
				"เสาผลึกเวทมนตร์เรืองแสงประจำโรงแปรธาตุทิศตะวันออกของเมืองราฟโดเนีย ใช้เงิน 500 ทองเพื่อถอดแกนมอนสเตอร์ที่ดูดซับแล้วกลับคืนเป็นผลึกเอสเซนส์เข้ากระเป๋าอย่างปลอดภัย\n\n"
						+ "นอกจากนี้ยังสามารถซื้อผลึกสกัดแกนแบบพกพาสำหรับใช้กลางเขาวงกตได้อีกด้วย");
	}

	@Override
	protected boolean act() {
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

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				final HeroEssences he = HeroEssences.get(Dungeon.hero);
				if (!HeroEssences.canAbsorbEssences(Dungeon.hero)) {
					GameScene.show(new WndScrollableOptions(
							sprite(),
							name(),
							ModLang.t(
									"The crystalline spire vibrates uneasily against your Mage's mana circuits.\n\n"
											+ "Mages cannot absorb Monster Essences—instead, you master _3 Arcane Skill Branches_ (_Flame / Frost-Storm / Arcane-Spatial_, 12 active spells) using Skill Points in your Hero tab and _Arcane Grimoire_! You can still sell dropped Essences to the Rafdonia Merchant for gold.",
									"เสาผลึกสกัดแกนสั่นสะเทือนเมื่อสัมผัสกับวงจรเวทของจอมเวท\n\n"
											+ "จอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้ แต่จะใช้ระบบ _สกิลเวท 3 สาย_ (_เพลิง / น้ำแข็ง-อัสนี / อาร์เคน-มิติ_ รวม 12 สกิลกดใช้) ผ่านหน้าต่างฮีโร่และ _คัมภีร์เวทจอมเวท_ แทน! ส่วนผลึกแกนที่ดรอปสามารถนำไปขายทำเงินที่ตลาดเมืองราฟโดเนียได้เลย"),
							ModLang.t("View Arcane Skill Codex (12 Spells)", "ดูคู่มือสกิลเวท 3 สาย (12 สกิล)"),
							ModLang.t("View Essence Codex (" + EssenceType.values().length + " Types)", "ดูสารานุกรมแกนทั้งหมด (" + EssenceType.values().length + " ชนิด)"),
							ModLang.t("Leave", "ออก")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								MageGrimoire.showSpellCodex(Dungeon.hero);
							} else if (index == 1) {
								SoulVessel.showEssenceCodex(he);
							}
						}
					});
					return;
				}
				int nextLvl = he.nextSlotLevel(Dungeon.hero);
				String slotLineEn = "Slots: _" + he.count() + " / " + he.maxSlots(Dungeon.hero) + "_"
						+ (nextLvl > 0 ? " (Next base slot at Lv." + nextLvl + ")" : " (Max base slots reached)");
				String slotLineTh = "สล็อตแกน: _" + he.count() + " / " + he.maxSlots(Dungeon.hero) + "_"
						+ (nextLvl > 0 ? " (สล็อตพื้นฐานถัดไปที่เลเวล " + nextLvl + ")" : " (ครบสล็อตพื้นฐานสูงสุดแล้ว)");

				CurrencyIndicator.showGold = true;
				GameScene.show(new WndScrollableOptions(
						sprite(),
						name(),
						ModLang.t(
								"The crystalline spire hums in harmony with your Soul Vessel.\n\n"
										+ slotLineEn + "\n\n"
										+ "Extraction costs _500 Gold_ per use and returns the Essence intact as a crystal item (unlike the Guild Master's 50g Purification which permanently erases it).",
								"เสาผลึกเวทมนตร์สั่นพ้องตอบรับกับภาชนะวิญญาณของคุณ\n\n"
										+ slotLineTh + "\n\n"
										+ "การถอดแกนที่แท่นนี้ใช้ _500 ทอง_ ต่อครั้ง และคืนแกนกลับเป็นผลึกไอเทมเข้ากระเป๋าอย่างสมบูรณ์ (ต่างจากการชำระล้าง 50 ทองของหัวหน้ากิลด์ที่ลบแกนทิ้งถาวร)"),
						ModLang.t("Extract an Essence (" + EXTRACT_COST + " Gold)", "ถอดแกนคืนเป็นผลึก (" + EXTRACT_COST + " ทอง)"),
						ModLang.t("Buy Portable Extractor (" + EXTRACTOR_PRICE + " Gold)", "ซื้อผลึกสกัดแกนพกพา (" + EXTRACTOR_PRICE + " ทอง)"),
						ModLang.t("View Essence Codex (" + EssenceType.values().length + " Types)", "ดูสารานุกรมแกนทั้งหมด (" + EssenceType.values().length + " ชนิด)"),
						ModLang.t("Leave", "ออก")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							showExtractMenu();
						} else if (index == 1) {
							buyPortableExtractor();
						} else if (index == 2) {
							SoulVessel.showEssenceCodex(he);
						}
					}

					@Override
					protected boolean enabled(int index) {
						if (index == 1) {
							return Dungeon.gold >= EXTRACTOR_PRICE;
						}
						return true;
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

	private void showExtractMenu() {
		final HeroEssences he = HeroEssences.get(Dungeon.hero);
		final List<EssenceType> absorbed = new ArrayList<>(he.list());
		if (absorbed.isEmpty()) {
			GameScene.show(new WndTitledMessage(
					sprite(),
					name(),
					ModLang.t(
							"Your Soul Vessel has no absorbed Essences to extract right now.",
							"ภาชนะวิญญาณของคุณยังไม่มีแกนที่ดูดซับให้ถอดออกในตอนนี้")
			));
			return;
		}

		String[] options = new String[absorbed.size() + 1];
		for (int i = 0; i < absorbed.size(); i++) {
			EssenceType t = absorbed.get(i);
			options[i] = ModLang.t(
					"Extract [R" + t.rank + "] " + t.displayName + " (" + EXTRACT_COST + "g)",
					"ถอด [R" + t.rank + "] " + t.localizedName() + " (" + EXTRACT_COST + "g)");
		}
		options[absorbed.size()] = ModLang.t("Cancel", "ยกเลิก");

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndScrollableOptions(
				sprite(),
				ModLang.t("Extract Essence (" + EXTRACT_COST + " Gold)", "ถอดแกนคืนเป็นผลึก (" + EXTRACT_COST + " ทอง)"),
				ModLang.t(
						"Select an absorbed Essence to extract (" + he.count() + "/" + he.maxSlots(Dungeon.hero) + " slots used).\n\n"
								+ "The extracted Essence will be placed safely into your backpack as a crystal item.",
						"เลือกแกนที่ต้องการถอดออก (ใช้ไป " + he.count() + "/" + he.maxSlots(Dungeon.hero) + " สล็อต)\n\n"
								+ "แกนที่ถอดออกจะกลับคืนเป็นผลึกเอสเซนส์เข้ากระเป๋าของคุณทันที"),
				options
		) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= absorbed.size()) return;
				if (Dungeon.gold < EXTRACT_COST) {
					GLog.w(ModLang.t(
							"You need " + EXTRACT_COST + " Gold to extract an Essence at the altar.",
							"คุณต้องใช้ " + EXTRACT_COST + " ทองเพื่อถอดแกนที่แท่นสกัด"));
					return;
				}
				EssenceType target = absorbed.get(index);
				if (!he.has(target)) return;

				if (Dungeon.hero.belongings.essencePouch != null && Dungeon.hero.belongings.essencePouch.isFull()) {
					GLog.w(ModLang.t(
							"Your Essence Pouch is full (20/20)! Sell or drop a crystal first.",
							"กระเป๋าแกนเต็มแล้ว (20/20)! กรุณาขายหรือทิ้งผลึกแกนก่อน"));
					return;
				}

				Dungeon.gold -= EXTRACT_COST;
				he.purge(Dungeon.hero, target);
				MonsterEssence crystal = new MonsterEssence(target);
				crystal.identify();
				if (!crystal.doPickUp(Dungeon.hero)) {
					Dungeon.level.drop(crystal, Dungeon.hero.pos).sprite.drop();
				}
				Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 14);
				Sample.INSTANCE.play(Assets.Sounds.GOLD);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				GLog.p(ModLang.t(
						"Extracted [Rank " + target.rank + "] " + target.displayName
								+ " for " + EXTRACT_COST + " Gold! (Slots: " + he.count() + "/" + he.maxSlots(Dungeon.hero) + ")",
						"ถอดแกน [ระดับ " + target.rank + "] " + target.localizedName()
								+ " คืนเป็นผลึกแล้ว (" + EXTRACT_COST + " ทอง | สล็อต: " + he.count() + "/" + he.maxSlots(Dungeon.hero) + ")"));
			}

			@Override
			protected boolean enabled(int index) {
				if (index < absorbed.size()) {
					return Dungeon.gold >= EXTRACT_COST;
				}
				return true;
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	private void buyPortableExtractor() {
		if (Dungeon.gold < EXTRACTOR_PRICE) {
			GLog.w(ModLang.t(
					"You need " + EXTRACTOR_PRICE + " Gold to purchase an Essence Extractor.",
					"คุณต้องใช้ " + EXTRACTOR_PRICE + " ทองเพื่อซื้อผลึกสกัดแกนพกพา"));
			return;
		}
		Dungeon.gold -= EXTRACTOR_PRICE;
		EssenceExtractor item = new EssenceExtractor();
		if (!item.doPickUp(Dungeon.hero)) {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		Sample.INSTANCE.play(Assets.Sounds.EVOKE);
		GLog.p(ModLang.t(
				"Purchased a portable Essence Extractor (" + EXTRACTOR_PRICE + " Gold)! Use it anytime to extract an absorbed Essence.",
				"ซื้อผลึกสกัดแกนพกพาแล้ว (" + EXTRACTOR_PRICE + " ทอง)! กดใช้ได้ทุกที่เพื่อถอดแกนคืนเป็นผลึก"));
	}
}
