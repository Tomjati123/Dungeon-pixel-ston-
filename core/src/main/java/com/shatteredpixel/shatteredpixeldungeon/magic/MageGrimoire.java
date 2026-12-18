/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.magic;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.util.ArrayList;

/**
 * Mage-exclusive quickslot spellbook replacing the Soul Vessel.
 * Channels level-unlocked Arcane Circle spells in exchange for being unable
 * to absorb Monster Essences.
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
		return ModLang.t("Arcane Grimoire", "คัมภีร์วงแหวนเวท");
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		int unlocked = MageArcaneSkills.unlockedCount(hero);
		int total = MageArcaneSkills.Spell.values().length;
		MageArcaneSkills.Spell next = MageArcaneSkills.nextLockedSpell(hero);
		String nextEn = next != null ? "Next Spell: Lv." + next.unlockLevel + " (" + next.nameEn + ")" : "All 7 Arcane Circles mastered!";
		String nextTh = next != null ? "คาถาถัดไป: เลเวล " + next.unlockLevel + " (" + next.nameTh + ")" : "บรรลุครบทั้ง 7 วงแหวนเวทแล้ว!";

		return ModLang.t(
				"A Tower grimoire attuned exclusively to a Mage's mana circuits. Because arcane circuits reject Monster Essences, Mages cannot absorb Essences—instead, leveling up unlocks powerful Arcane Circle spells and passive Circle Resonance.\n\n"
						+ "Circles Unlocked: " + unlocked + " / " + total + "\n"
						+ nextEn + "\n"
						+ "Circle Resonance Passive: " + MageArcaneSkills.passiveSummary(hero) + " & -1t spell CD per kill.\n\n"
						+ "Tip: Sell any Monster Essences you find in Rafdonia Market for extra gold!",
				"คัมภีร์เวทประจำหอคอยที่ผูกติดกับวงจรเวทของจอมเวท เนื่องจากวงจรเวทต่อต้านวิญญาณมอนสเตอร์ จอมเวทจึง _ไม่สามารถดูดซับแกนมอนสเตอร์ได้_ แต่จะปลดล็อกคาถาวงแหวนเวททรงพลังและโบนัสสเตตัสติดตัวตามเลเวลแทน\n\n"
						+ "วงแหวนที่ปลดล็อก: " + unlocked + " / " + total + "\n"
						+ nextTh + "\n"
						+ "โบนัสติดตัว (Circle Resonance): " + MageArcaneSkills.passiveSummary(hero) + " และลดคูลดาวน์สกิล 1 เทิร์นเมื่อสังหารศัตรู\n\n"
						+ "เคล็ดลับ: นำผลึกแกนมอนสเตอร์ที่ดรอปไปขายให้พ่อค้าเมืองราฟโดเนียเพื่อทำเงินได้เลย!");
	}

	@Override
	public String status() {
		Hero hero = Dungeon.hero;
		if (hero == null || hero.heroClass != HeroClass.MAGE) return null;
		return MageArcaneSkills.unlockedCount(hero) + "/" + MageArcaneSkills.Spell.values().length;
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

	public void openSpellMenu(final Hero hero) {
		final MageArcaneSkills skills = MageArcaneSkills.get(hero);
		final ArrayList<MageArcaneSkills.Spell> unlocked = MageArcaneSkills.unlockedSpells(hero);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				MageArcaneSkills.Spell next = MageArcaneSkills.nextLockedSpell(hero);
				String nextLineEn = next != null
						? "\nNext Unlock: _Lv." + next.unlockLevel + "_ (" + next.nameEn + ")"
						: "\n_All 7 Arcane Circles Mastered!_";
				String nextLineTh = next != null
						? "\nปลดล็อกถัดไป: _เลเวล " + next.unlockLevel + "_ (" + next.nameTh + ")"
						: "\n_บรรลุครบทั้ง 7 วงแหวนเวทแล้ว!_";

				String header = ModLang.t(
						"Circles: _" + unlocked.size() + " / " + MageArcaneSkills.Spell.values().length + "_" + nextLineEn
								+ "\nPassive: " + MageArcaneSkills.passiveSummary(hero)
								+ "\n_(Mages cannot absorb Monster Essences)_",
						"วงแหวนเวท: _" + unlocked.size() + " / " + MageArcaneSkills.Spell.values().length + "_" + nextLineTh
								+ "\nโบนัสติดตัว: " + MageArcaneSkills.passiveSummary(hero)
								+ "\n_(จอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้)_");

				ArrayList<String> options = new ArrayList<>();
				for (MageArcaneSkills.Spell s : unlocked) {
					int cd = skills.getCooldown(s);
					String tag = cd == 0
							? ModLang.t("[READY] ", "[พร้อมร่าย] ")
							: "[CD " + cd + "t] ";
					options.add(tag + s.localizedName());
				}
				final int codexIndex = options.size();
				options.add(ModLang.t("View All 7 Arcane Circles", "ดูคู่มือคาถาทั้ง 7 วงแหวน"));
				options.add(ModLang.t("Close", "ปิด"));

				GameScene.show(new WndScrollableOptions(
						new ItemSprite(MageGrimoire.this),
						ModLang.t("Arcane Grimoire", "คัมภีร์วงแหวนเวท"),
						header,
						options.toArray(new String[0])
				) {
					@Override
					protected boolean enabled(int index) {
						if (index < unlocked.size()) {
							return skills.getCooldown(unlocked.get(index)) == 0;
						}
						return true;
					}

					@Override
					protected void onSelect(int index) {
						if (index < unlocked.size()) {
							skills.cast(hero, unlocked.get(index));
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
				"Mages cannot absorb Monster Essences because their arcane circuits reject monster souls. Instead, leveling up automatically unlocks 7 Arcane Circle spells and grants permanent Circle Resonance stats (+5 Max HP, +1 DEF, +2 ACC, +1 EVA per unlocked circle) plus -1t spell cooldown per kill.\n\n",
				"จอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้เนื่องจากวงจรเวทต่อต้านวิญญาณมอนสเตอร์ แต่เมื่ออัปเลเวลจะปลดล็อกคาถาวงแหวนเวททั้ง 7 ขั้นโดยอัตโนมัติ พร้อมโบนัสถาวร (+5 Max HP, +1 DEF, +2 ACC, +1 EVA ต่อวงแหวน) และลดคูลดาวน์สกิล 1 เทิร์นเมื่อสังหารศัตรู\n\n"));

		for (MageArcaneSkills.Spell s : MageArcaneSkills.Spell.values()) {
			boolean unlocked = s.isUnlocked(hero);
			String status;
			if (unlocked) {
				int cd = skills != null ? skills.getCooldown(s) : 0;
				status = cd == 0
						? ModLang.t("[UNLOCKED - READY]", "[ปลดล็อกแล้ว - พร้อมร่าย]")
						: ModLang.t("[UNLOCKED - CD " + cd + "t]", "[ปลดล็อกแล้ว - CD " + cd + "t]");
			} else {
				status = ModLang.t("[LOCKED - Lv." + s.unlockLevel + "]", "[ล็อก - ปลดล็อกที่ Lv." + s.unlockLevel + "]");
			}
			sb.append("_").append(s.circleTag()).append(" (Lv.").append(s.unlockLevel).append("): ")
					.append(s.localizedName()).append("_  ").append(status).append("\n")
					.append(ModLang.t("Cooldown: ", "คูลดาวน์: ")).append(s.cooldown)
					.append(ModLang.t(" turns\n", " เทิร์น\n"))
					.append(s.localizedDesc()).append("\n\n");
		}

		GameScene.show(new WndScrollableMessage(
				new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, null),
				ModLang.t("Arcane Circle Codex (7 Spells)", "คู่มือวงแหวนเวทจอมเวท (7 คาถา)"),
				sb.toString().trim()
		));
	}

	public static void showSpellDetail(final Hero hero, final MageArcaneSkills.Spell spell) {
		final MageArcaneSkills skills = MageArcaneSkills.get(hero);
		boolean unlocked = spell.isUnlocked(hero);
		int cd = skills != null ? skills.getCooldown(spell) : 0;

		String statusLine = unlocked
				? (cd == 0
						? ModLang.t("Status: _Unlocked & Ready to Cast_", "สถานะ: _ปลดล็อกแล้ว (พร้อมร่าย)_")
						: ModLang.t("Status: _Recharging (" + cd + " turns left)_", "สถานะ: _กำลังฟื้นฟู (เหลือ " + cd + " เทิร์น)_"))
				: ModLang.t("Status: _Locked — Reach Level " + spell.unlockLevel + " to unlock_",
						"สถานะ: _ยังไม่ปลดล็อก — อัปถึงเลเวล " + spell.unlockLevel + " เพื่อปลดล็อก_");

		String body = spell.circleTag() + " · " + ModLang.t("Unlock Lv." + spell.unlockLevel, "ปลดล็อกที่ Lv." + spell.unlockLevel)
				+ " · " + ModLang.t("Cooldown: " + spell.cooldown + "t", "คูลดาวน์: " + spell.cooldown + " เทิร์น")
				+ "\n" + statusLine + "\n\n" + spell.localizedDesc();

		if (unlocked && cd == 0) {
			GameScene.show(new WndScrollableOptions(
					new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, null),
					spell.localizedName(),
					body,
					ModLang.t("Cast " + spell.nameEn, "ร่าย " + spell.nameTh),
					ModLang.t("Close", "ปิด")
			) {
				@Override
				protected void onSelect(int index) {
					if (index == 0 && skills != null) {
						skills.cast(hero, spell);
					}
				}
			});
		} else {
			GameScene.show(new WndTitledMessage(
					new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, null),
					spell.localizedName(),
					body
			));
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}
}
