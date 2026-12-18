/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class WndMageSkill extends Window {

	private static final float GAP = 2;
	private static final int WIDTH_MIN = 120;
	private static final int WIDTH_MAX = 220;
	private static final int BTN_HEIGHT = 18;

	public WndMageSkill(Hero hero, MageArcaneSkills.Spell spell, boolean allowInteract, Runnable onChanged) {
		this(hero, null, spell, allowInteract, onChanged, null);
	}

	public WndMageSkill(final Hero hero, final MageArcaneSkills.Spell spell,
						final boolean allowInteract, final Runnable onChanged, final Window parentWindow) {
		this(hero, null, spell, allowInteract, onChanged, parentWindow);
	}

	public WndMageSkill(final Hero hero, final MageArcaneSkills skillsOverride, final MageArcaneSkills.Spell spell,
						final boolean allowInteract, final Runnable onChanged, final Window parentWindow) {
		super();

		final MageArcaneSkills skills = skillsOverride != null
				? skillsOverride
				: (hero != null ? (allowInteract ? MageArcaneSkills.get(hero) : MageArcaneSkills.peek(hero)) : null);
		final int rank = skills != null ? skills.getRank(spell) : 0;
		final int cdLeft = skills != null ? skills.cooldown(spell) : 0;
		final MageArcaneSkills.Branch branch = spell.branch();

		int width = WIDTH_MIN;

		// Header with skill icon, localized title, branch color, and current rank
		ItemSprite iconSprite = new ItemSprite(spell.icon);
		if (rank > 0) {
			iconSprite.glow(new ItemSprite.Glowing(branch.color(), 0.7f));
		}

		IconTitle titlebar = new IconTitle();
		titlebar.icon(iconSprite);
		titlebar.label(spell.title() + " (Lv." + rank + "/" + MageArcaneSkills.MAX_RANK + ")", branch.color());
		titlebar.setRect(0, 0, width, 0);
		add(titlebar);

		// Branch, Tier & Unlock Level, and Cooldown status
		String tierLine = branch.title() + "  ·  " + ModLang.t(
				"Tier " + spell.tier() + " — Unlock Lv." + spell.unlockLevel(),
				"ขั้น " + spell.tier() + " — ปลดล็อก Lv." + spell.unlockLevel());

		String cdLine;
		if (rank > 0) {
			int baseCd = spell.cooldownForRank(rank);
			if (cdLeft <= 0) {
				cdLine = ModLang.t(
						"CD: " + baseCd + "t  ·  _Ready to Cast_",
						"คูลดาวน์: " + baseCd + " เทิร์น  ·  _พร้อมใช้_");
			} else {
				cdLine = ModLang.t(
						"CD: " + baseCd + "t  ·  Recharging (" + cdLeft + "t left)",
						"คูลดาวน์: " + baseCd + " เทิร์น  ·  คูลดาวน์เหลือ " + cdLeft + " เทิร์น");
			}
		} else {
			cdLine = ModLang.t(
					"CD: " + spell.cooldownForRank(1) + "/" + spell.cooldownForRank(2) + "/" + spell.cooldownForRank(3) + "t  ·  Unlearned",
					"คูลดาวน์: " + spell.cooldownForRank(1) + "/" + spell.cooldownForRank(2) + "/" + spell.cooldownForRank(3) + " เทิร์น  ·  ยังไม่เรียนรู้");
		}

		RenderedTextBlock metaInfo = PixelScene.renderTextBlock(tierLine + "\n" + cdLine, 6);
		metaInfo.hardlight(0xCCCCCC);
		metaInfo.maxWidth(width);
		add(metaInfo);

		RenderedTextBlock txtInfo = PixelScene.renderTextBlock(spell.desc(rank), 6);
		txtInfo.maxWidth(width);
		add(txtInfo);

		// Expand width in landscape if content is tall (matching WndInfoTalent)
		while (PixelScene.landscape()
				&& (metaInfo.height() + txtInfo.height()) > 120
				&& width < WIDTH_MAX) {
			width += 20;
			metaInfo.maxWidth(width);
			txtInfo.maxWidth(width);
		}

		titlebar.setRect(0, 0, width, 0);
		metaInfo.setPos(0, titlebar.bottom() + GAP);
		txtInfo.setPos(0, metaInfo.bottom() + GAP * 2);

		float pos = txtInfo.bottom() + GAP;

		if (allowInteract && hero != null && hero.isAlive() && skills != null) {
			// Upgrade / Learn button
			if (skills.canUpgrade(hero, spell)) {
				String upgradeLabel = rank == 0
						? ModLang.t("Learn Skill (1 pt)", "เรียนรู้สกิล (ใช้ 1 แต้ม)")
						: ModLang.t("Upgrade to Lv." + (rank + 1) + " (1 pt)", "อัปเกรดเป็น Lv." + (rank + 1) + " (ใช้ 1 แต้ม)");
				RedButton btnUpgrade = new RedButton(upgradeLabel, 8) {
					@Override
					protected void onClick() {
						super.onClick();
						if (skills.upgradeSpell(hero, spell)) {
							if (onChanged != null) {
								onChanged.run();
								hide();
							} else {
								hide();
								WndMageSkill refreshed = new WndMageSkill(hero, spell, true, null, parentWindow);
								if (ShatteredPixelDungeon.scene() instanceof GameScene) {
									GameScene.show(refreshed);
								} else {
									ShatteredPixelDungeon.scene().addToFront(refreshed);
								}
							}
						}
					}
				};
				btnUpgrade.icon(Icons.get(Icons.TALENT));
				btnUpgrade.setRect(0, pos + GAP, width, BTN_HEIGHT);
				add(btnUpgrade);
				pos = btnUpgrade.bottom() + GAP;
			} else if (rank < MageArcaneSkills.MAX_RANK) {
				String hintText;
				int hintColor;
				if (!skills.isTierUnlocked(hero, spell.tier())) {
					hintText = ModLang.t(
							"Unlocks at Hero Level " + spell.unlockLevel() + ".",
							"ปลดล็อกที่เลเวลตัวละคร " + spell.unlockLevel());
					hintColor = 0xFF8866;
				} else {
					hintText = ModLang.t(
							"No Skill Points left. Level up to earn +1 pt.",
							"ไม่มีแต้มสกิลคงเหลือ อัปเลเวลเพื่อรับเพิ่ม +1 แต้ม");
					hintColor = 0xAAAAAA;
				}
				RenderedTextBlock hint = PixelScene.renderTextBlock(hintText, 6);
				hint.hardlight(hintColor);
				hint.maxWidth(width);
				hint.setPos(0, pos + GAP);
				add(hint);
				pos = hint.bottom() + GAP;
			}

			// Cast button (when learned)
			if (skills.isLearned(spell)) {
				if (skills.isReady(spell)) {
					RedButton btnCast = new RedButton(ModLang.t("Cast Skill", "ร่ายสกิล"), 8) {
						@Override
						protected void onClick() {
							super.onClick();
							hide();
							if (parentWindow != null && parentWindow.parent != null) {
								parentWindow.hide();
							}
							skills.cast(hero, spell);
						}
					};
					btnCast.icon(new ItemSprite(spell.icon));
					btnCast.textColor(branch.color());
					btnCast.setRect(0, pos + GAP, width, BTN_HEIGHT);
					add(btnCast);
					pos = btnCast.bottom() + GAP;
				} else {
					RedButton btnCd = new RedButton(ModLang.t(
							"Cooldown: " + cdLeft + " turns",
							"คูลดาวน์ " + cdLeft + " เทิร์น"), 8);
					btnCd.enable(false);
					btnCd.setRect(0, pos + GAP, width, BTN_HEIGHT);
					add(btnCd);
					pos = btnCd.bottom() + GAP;
				}
			}
		}

		resize(width, (int) Math.ceil(pos));
	}
}
