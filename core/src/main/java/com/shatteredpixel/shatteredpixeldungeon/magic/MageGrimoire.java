/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.magic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMageSkill;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * Mage-exclusive quickslot spellbook replacing the Soul Vessel.
 * Channels learned active skills from the Mage's 3-Branch Active Skill Tree.
 */
public class MageGrimoire extends Item {

	public static final String AC_CAST = "CAST";

	{
		image = ItemSpriteSheet.ARTIFACT_SPELLBOOK;
		unique = true;
		bones = false;
		defaultAction = AC_CAST;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0x44CCFF, 0.7f);
	}

	@Override
	public String name() {
		return ModLang.t("Arcane Grimoire", "คัมภีร์เวท 3 สาย");
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		MageArcaneSkills skills = MageArcaneSkills.peek(hero);
		int learned = skills != null ? skills.learnedCount() : 0;
		int ready = skills != null ? skills.readyCount() : 0;
		int avail = skills != null ? skills.availablePoints(hero) : (hero != null ? Math.max(1, hero.lvl) : 1);
		int total = MageArcaneSkills.Spell.values().length;
		int maxCharges = Math.max(0, level());
		int curCharges = skills != null ? skills.grimoireCharges(hero) : 0;
		String passive = MageArcaneSkills.passiveSummary(hero);

		return ModLang.t(
				"A Tower grimoire attuned exclusively to a Mage's mana circuits. Because arcane circuits reject Monster Essences, Mages cannot absorb Essences—instead, they earn +1 Skill Point per level to learn and upgrade 12 Active Skills across 3 Branches (Pyromancy, Cryo-Storm, Arcane & Void).\n\n"
						+ "Upgrade with Scroll of Upgrade: Each +1 adds +1 Bonus Cast Charge (bypassing spell cooldown). Recharges: full in Rafdonia, +1 per floor descended, +1 per " + MageArcaneSkills.KILLS_PER_GRIMOIRE_CHARGE + " kills.\n"
						+ "Grimoire Charges: " + curCharges + " / " + maxCharges + " (Grimoire +" + maxCharges + ")\n"
						+ "Learned Skills: " + learned + " / " + total + " (" + ready + " ready)\n"
						+ "Available Skill Points: " + avail + "\n"
						+ "Arcane Mastery Passive: " + passive + " & -1t spell CD per kill.\n\n"
						+ "Tip: Sell any Monster Essences you find in Rafdonia Market for extra gold!",
				"คัมภีร์เวทประจำหอคอยที่ผูกติดกับวงจรเวทของจอมเวท เนื่องจากวงจรเวทต่อต้านวิญญาณมอนสเตอร์ จอมเวทจึง _ไม่สามารถดูดซับแกนมอนสเตอร์ได้_ แต่จะได้รับ +1 แต้มสกิลต่อเลเวลเพื่อเรียนรู้และอัปเกรดสกิลกดใช้ 12 สกิล แยก 3 สาย (สายเพลิง, สายน้ำแข็ง-อัสนี, สายอาร์เคน-มิติ)\n\n"
						+ "อัปเกรดด้วยม้วนกระดาษอัปเกรด: ทุก +1 จะเพิ่มชาร์จการใช้งานพิเศษ +1 ครั้ง (ใช้ร่ายสกิลซ้ำขณะติดคูลดาวน์ได้ทันที!) ฟื้นชาร์จ: เต็มที่เมืองราฟโดเนีย, +1 เมื่อลงชั้นใหม่, +1 ทุก " + MageArcaneSkills.KILLS_PER_GRIMOIRE_CHARGE + " คิล\n"
						+ "ชาร์จคัมภีร์คงเหลือ: " + curCharges + " / " + maxCharges + " (คัมภีร์ +" + maxCharges + ")\n"
						+ "สกิลที่เรียนรู้แล้ว: " + learned + " / " + total + " (พร้อมใช้ " + ready + " สกิล)\n"
						+ "แต้มสกิลคงเหลือ: " + avail + " แต้ม\n"
						+ "โบนัสติดตัว (Arcane Mastery): " + passive + " และลดคูลดาวน์สกิล 1 เทิร์นเมื่อสังหารศัตรู\n\n"
						+ "เคล็ดลับ: นำผลึกแกนมอนสเตอร์ที่ดรอปไปขายให้พ่อค้าเมืองราฟโดเนียเพื่อทำเงินได้เลย!");
	}

	@Override
	public String status() {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.heroClass != HeroClass.MAGE) return null;
		MageArcaneSkills skills = MageArcaneSkills.peek(hero);
		if (skills == null) {
			return "+" + Math.max(1, hero.lvl);
		}
		int learned = skills.learnedCount();
		int avail = skills.availablePoints(hero);
		if (learned == 0) {
			return "+" + avail;
		}
		int maxCharges = Math.max(0, level());
		if (maxCharges > 0) {
			return skills.grimoireCharges(hero) + "/" + maxCharges;
		}
		return skills.readyCount() + "/" + learned;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		actions.add(AC_CAST);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_CAST.equals(action)) {
			return ModLang.t("CAST", "ร่ายเวท");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (AC_CAST.equals(action)) {
			if (hero.heroClass != HeroClass.MAGE) {
				GLog.w(ModLang.t("Only a Mage can channel the Arcane Grimoire.", "มีเพียงจอมเวทเท่านั้นที่ร่ายเวทจากคัมภีร์นี้ได้"));
				return;
			}
			openSpellMenu(hero);
		}
	}

	public static void openSpellMenu(final Hero hero) {
		final MageArcaneSkills skills = MageArcaneSkills.get(hero);
		if (skills == null) return;

		final ArrayList<MageArcaneSkills.Spell> learned = skills.learnedSpells();
		final int avail = skills.availablePoints(hero);
		final int curCharges = skills.grimoireCharges(hero);
		final int maxCharges = MageArcaneSkills.maxGrimoireCharges(hero);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				String chargeLineEn = maxCharges > 0 ? "\nGrimoire Charges: _" + curCharges + " / " + maxCharges + "_ (use to recast on CD)" : "";
				String chargeLineTh = maxCharges > 0 ? "\nชาร์จคัมภีร์: _" + curCharges + " / " + maxCharges + "_ (ใช้ร่ายซ้ำขณะติด CD)" : "";
				String header = ModLang.t(
						"Learned: _" + learned.size() + " / " + MageArcaneSkills.Spell.values().length + "_  ·  Skill Pts: _" + avail + "_"
								+ chargeLineEn
								+ "\nPassive: " + skills.passiveSummary()
								+ (learned.isEmpty() ? "\n_Tap Upgrade below to learn your first active skill!_" : ""),
						"เรียนรู้แล้ว: _" + learned.size() + " / " + MageArcaneSkills.Spell.values().length + "_  ·  แต้มสกิล: _" + avail + "_"
								+ chargeLineTh
								+ "\nพลังแฝงเวท: " + skills.passiveSummary()
								+ (learned.isEmpty() ? "\n_กดอัปเกรดสกิลด้านล่างเพื่อเรียนรู้สกิลกดใช้แรกของคุณ!_" : ""));

				ArrayList<String> options = new ArrayList<>();
				for (MageArcaneSkills.Spell s : learned) {
					int rank = skills.getRank(s);
					int cd = skills.cooldown(s);
					String branchTag = "[" + s.branch().shortTitle() + "] ";
					String statusTag;
					if (cd == 0) {
						statusTag = ModLang.t(" [READY]", " [พร้อมใช้]");
					} else if (curCharges > 0) {
						statusTag = ModLang.t(" [CD " + cd + "t · USE CHARGE]", " [CD " + cd + "t · ใช้ชาร์จ]");
					} else {
						statusTag = " [CD " + cd + "t]";
					}
					options.add(branchTag + s.title() + " Lv." + rank + statusTag);
				}

				final int upgradeIndex;
				if (avail > 0 || learned.isEmpty()) {
					upgradeIndex = options.size();
					options.add(ModLang.t(
							"Upgrade 3-Branch Skills (" + avail + " pts)",
							"อัปเกรดสกิลเวท 3 สาย (คงเหลือ " + avail + " แต้ม)"));
				} else {
					upgradeIndex = -1;
				}

				final int codexIndex = options.size();
				options.add(ModLang.t("3-Branch Spell Codex (12 Spells)", "สารานุกรมสกิลเวท 3 สาย (12 สกิล)"));
				options.add(ModLang.t("Close", "ปิด"));

				GameScene.show(new WndScrollableOptions(
						new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, new ItemSprite.Glowing(0x44CCFF, 0.7f)),
						ModLang.t("Arcane Grimoire", "คัมภีร์เวท 3 สาย"),
						header,
						options.toArray(new String[0])
				) {
					@Override
					protected boolean enabled(int index) {
						if (index < learned.size()) {
							return skills.isReady(learned.get(index)) || curCharges > 0;
						}
						return true;
					}

					@Override
					protected void onSelect(int index) {
						if (index < learned.size()) {
							skills.cast(hero, learned.get(index));
						} else if (upgradeIndex != -1 && index == upgradeIndex) {
							WndHero.lastIdx = 1;
							GameScene.show(new WndHero());
						} else if (index == codexIndex) {
							showSpellCodex(hero);
						}
					}
				});
			}
		});
	}

	public static void showSpellCodex(Hero hero) {
		MageArcaneSkills skills = MageArcaneSkills.peek(hero);
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"Mages cannot absorb Monster Essences. Instead, they earn +1 Skill Point per level to learn & upgrade 12 Active Skills (Rank 1–3) across 3 Branches. Tiers unlock at Lv.1, Lv.6, Lv.12, and Lv.18.\n"
						+ "Arcane Mastery Passive: +2 Max HP, +1 ACC per point spent (+1 DEF per 3 pts, +1 EVA per 4 pts) & -1t spell CD per kill.\n\n",
				"จอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้ แต่จะได้รับ +1 แต้มสกิลต่อเลเวล เพื่อเรียนรู้และอัปเกรดสกิลกดใช้ 12 สกิล (Lv.1–3) แยก 3 สาย ปลดล็อกแต่ละขั้นที่เลเวล 1, 6, 12 และ 18\n"
						+ "โบนัสติดตัว (Arcane Mastery): +2 Max HP, +1 ACC ต่อแต้มที่อัป (+1 DEF ทุก 3 แต้ม, +1 EVA ทุก 4 แต้ม) และลดคูลดาวน์สกิล 1 เทิร์นเมื่อสังหารศัตรู\n\n"));

		for (MageArcaneSkills.Branch branch : MageArcaneSkills.Branch.values()) {
			sb.append("_=== ").append(branch.title()).append(" ===_\n");
			sb.append(branch.desc()).append("\n\n");

			for (MageArcaneSkills.Spell s : MageArcaneSkills.Spell.spellsForBranch(branch)) {
				int rank = skills != null ? skills.getRank(s) : 0;
				String status;
				if (rank > 0) {
					int cd = skills.cooldown(s);
					status = cd == 0
							? ModLang.t("[Lv." + rank + "/3 - READY]", "[Lv." + rank + "/3 - พร้อมใช้]")
							: "[Lv." + rank + "/3 - CD " + cd + "t]";
				} else if (hero != null && hero.lvl >= s.unlockLevel()) {
					status = ModLang.t("[Unlocked - Lv.0/3]", "[ปลดล็อกแล้ว - Lv.0/3]");
				} else {
					status = ModLang.t("[Unlock Lv." + s.unlockLevel() + "]", "[ปลดล็อกที่ Lv." + s.unlockLevel() + "]");
				}

				sb.append("_T").append(s.tier()).append(" (Lv.").append(s.unlockLevel()).append(") ")
						.append(s.title()).append("_  ").append(status).append("\n")
						.append(s.shortRankDesc(rank)).append("\n\n");
			}
		}

		GameScene.show(new WndScrollableMessage(
				new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, null),
				ModLang.t("3-Branch Spell Codex (12 Spells)", "สารานุกรมสกิลเวท 3 สาย (12 สกิล)"),
				sb.toString().trim()
		));
	}

	public static void showSpellDetail(final Hero hero, final MageArcaneSkills.Spell spell) {
		WndMageSkill wnd = new WndMageSkill(hero, spell, true, null);
		if (ShatteredPixelDungeon.scene() instanceof GameScene) {
			GameScene.show(wnd);
		} else {
			ShatteredPixelDungeon.scene().addToFront(wnd);
		}
	}

	@Override
	public boolean isUpgradable() {
		return true;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
