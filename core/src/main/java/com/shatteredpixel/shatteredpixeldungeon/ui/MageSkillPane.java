/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMageSkill;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * 3-Branch Active Skill Tree ScrollPane for the Mage class.
 * Replaces the standard passive TalentsPane in WndHero, WndHeroInfo, and WndRanking.
 */
public class MageSkillPane extends ScrollPane {

	public enum Mode {
		UPGRADE,
		INFO
	}

	private static final int BTN_WIDTH = TalentButton.WIDTH;   // 20
	private static final int BTN_HEIGHT = TalentButton.HEIGHT; // 26

	private final Mode mode;
	private final Hero hero;
	private final MageArcaneSkills skills;
	private final int heroLevel;

	private RenderedTextBlock headerTitle;
	private RenderedTextBlock headerSub;
	private ColorBlock topSep;

	private final RenderedTextBlock[] branchHeaders = new RenderedTextBlock[3];
	private ColorBlock branchSep;

	private final ArrayList<SkillTierRow> tierRows = new ArrayList<>();
	private final ArrayList<ColorBlock> tierSeps = new ArrayList<>();

	public MageSkillPane(Mode mode) {
		this(
				mode,
				mode == Mode.UPGRADE && Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE
						? MageArcaneSkills.get(Dungeon.hero)
						: null,
				mode == Mode.UPGRADE && Dungeon.hero != null
						? Dungeon.hero.lvl
						: 30
		);
	}

	public MageSkillPane(Mode mode, MageArcaneSkills skills, int heroLevel) {
		super(new Component());
		this.mode = mode;
		this.skills = skills;
		this.hero = (mode == Mode.UPGRADE && Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE)
				? Dungeon.hero
				: (skills != null && Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE ? Dungeon.hero : null);
		this.heroLevel = heroLevel;

		headerTitle = PixelScene.renderTextBlock(7);
		content.add(headerTitle);

		headerSub = PixelScene.renderTextBlock(6);
		content.add(headerSub);

		topSep = new ColorBlock(0, 1, 0xFF000000);
		content.add(topSep);

		MageArcaneSkills.Branch[] branches = MageArcaneSkills.Branch.values();
		for (int i = 0; i < 3; i++) {
			branchHeaders[i] = PixelScene.renderTextBlock(branches[i].shortTitle(), 6);
			branchHeaders[i].hardlight(branches[i].color());
			content.add(branchHeaders[i]);
		}

		branchSep = new ColorBlock(0, 1, 0xFF000000);
		content.add(branchSep);

		for (int tier = 1; tier <= 4; tier++) {
			SkillTierRow row = new SkillTierRow(tier);
			tierRows.add(row);
			content.add(row);

			if (tier < 4) {
				ColorBlock sep = new ColorBlock(0, 1, 0xFF000000);
				tierSeps.add(sep);
				content.add(sep);
			}
		}

		updateHeaderText();
	}

	private int currentHeroLevel() {
		if (mode == Mode.UPGRADE && hero != null) {
			return hero.lvl;
		}
		return heroLevel;
	}

	private boolean isTierLocked(int tier) {
		if (mode == Mode.INFO && skills == null) {
			return false; // Class info preview shows all 4 tiers unlocked
		}
		return currentHeroLevel() < MageArcaneSkills.TIER_UNLOCK_LEVELS[tier];
	}

	private void updateHeaderText() {
		if (mode == Mode.UPGRADE && hero != null && skills != null) {
			int avail = skills.availablePoints(hero);
			int spent = skills.totalPointsSpent();
			headerTitle.text(ModLang.t(
					"Skill Pts: " + avail + "  (Spent: " + spent + ")",
					"แต้มสกิล: " + avail + "  (ใช้แล้ว: " + spent + ")"));
			headerTitle.hardlight(avail > 0 ? Window.TITLE_COLOR : 0xCCCCCC);

			headerSub.text(ModLang.t("Arcane Mastery: ", "พลังแฝงเวท: ") + skills.passiveSummary());
			headerSub.hardlight(0x88DDFF);
		} else if (skills != null) {
			int spent = skills.totalPointsSpent();
			headerTitle.text(ModLang.t(
					"3-Branch Mage Skills (" + spent + " pts)",
					"สกิลจอมเวท 3 สาย (อัป " + spent + " แต้ม)"));
			headerTitle.hardlight(Window.TITLE_COLOR);

			headerSub.text(ModLang.t("Arcane Mastery: ", "พลังแฝงเวท: ") + skills.passiveSummary());
			headerSub.hardlight(0x88DDFF);
		} else {
			headerTitle.text(ModLang.t("3-Branch Active Skill Tree", "ผังสกิลกดใช้จอมเวท 3 สาย"));
			headerTitle.hardlight(Window.TITLE_COLOR);

			headerSub.text(ModLang.t(
					"No Monster Essences. Gain 1 Skill Point per level to learn & upgrade 12 Active Skills.",
					"ดูดซับแกนมอนสเตอร์ไม่ได้ ได้รับ 1 แต้มสกิล/เลเวล เพื่อเรียนและอัปเกรด 12 สกิลกดใช้"));
			headerSub.hardlight(0xCCCCCC);
		}
	}

	public void refresh() {
		updateHeaderText();
		for (SkillTierRow row : tierRows) {
			row.refresh();
		}
		float scrollY = content.camera != null ? content.camera.scroll.y : 0;
		layout();
		if (content.camera != null) {
			scrollTo(0, scrollY);
		}
	}

	private Window findParentWindow() {
		Group p = parent;
		while (p != null) {
			if (p instanceof Window) {
				return (Window) p;
			}
			p = p.parent;
		}
		return null;
	}

	@Override
	protected void layout() {
		if (width <= 0) {
			super.layout();
			return;
		}

		float usableW = width - 2; // leave 2px for scroll thumb
		float top = 2;

		headerTitle.maxWidth((int) usableW);
		headerTitle.align(RenderedTextBlock.CENTER_ALIGN);
		headerTitle.setPos((usableW - headerTitle.width()) / 2f, top);
		PixelScene.align(headerTitle);
		top = headerTitle.bottom() + 2;

		headerSub.maxWidth((int) (usableW - 2));
		headerSub.align(RenderedTextBlock.CENTER_ALIGN);
		headerSub.setPos((usableW - headerSub.width()) / 2f, top);
		PixelScene.align(headerSub);
		top = headerSub.bottom() + 3;

		topSep.x = 0;
		topSep.y = top;
		topSep.size(width, 1);
		top += 3;

		// Align branch column headers directly above the 3 skill buttons
		float gap = (usableW - 3f * BTN_WIDTH) / 4f;
		float maxBranchH = 0;
		for (int i = 0; i < 3; i++) {
			float colCenter = gap + i * (BTN_WIDTH + gap) + BTN_WIDTH / 2f;
			branchHeaders[i].maxWidth((int) (usableW / 3f));
			branchHeaders[i].align(RenderedTextBlock.CENTER_ALIGN);
			branchHeaders[i].setPos(colCenter - branchHeaders[i].width() / 2f, top);
			PixelScene.align(branchHeaders[i]);
			if (branchHeaders[i].height() > maxBranchH) {
				maxBranchH = branchHeaders[i].height();
			}
		}
		top += maxBranchH + 2;

		branchSep.x = 0;
		branchSep.y = top;
		branchSep.size(width, 1);
		top += 2;

		for (int i = 0; i < tierRows.size(); i++) {
			SkillTierRow row = tierRows.get(i);
			row.setRect(0, top, usableW, 0);
			top = row.bottom() + 2;

			if (i < tierSeps.size()) {
				ColorBlock sep = tierSeps.get(i);
				sep.x = 0;
				sep.y = top;
				sep.size(width, 1);
				top += 3;
			}
		}

		float bottom = Math.max(height, top + 2);
		content.setSize(width, bottom);
		super.layout();
	}

	@Override
	public void onClick(float x, float y) {
		for (SkillTierRow row : tierRows) {
			if (row.onClick(x, y)) {
				return;
			}
		}
	}

	private class SkillTierRow extends Component {

		private final int tier;
		private final RenderedTextBlock tierTitle;
		private final MageSkillButton[] buttons = new MageSkillButton[3];
		private final ColorBlock lockOverlay;
		private final RenderedTextBlock lockText;

		public SkillTierRow(int tier) {
			super();
			this.tier = tier;

			tierTitle = PixelScene.renderTextBlock(7);
			add(tierTitle);

			MageArcaneSkills.Spell[] spells = MageArcaneSkills.Spell.spellsForTier(tier);
			for (int i = 0; i < 3; i++) {
				buttons[i] = new MageSkillButton(spells[i]);
				add(buttons[i]);
			}

			lockOverlay = new ColorBlock(0, 0, 0x88000000);
			add(lockOverlay);

			lockText = PixelScene.renderTextBlock(
					ModLang.t("Unlock at Lv." + MageArcaneSkills.TIER_UNLOCK_LEVELS[tier],
							"ปลดล็อกที่เลเวล " + MageArcaneSkills.TIER_UNLOCK_LEVELS[tier]), 6);
			lockText.hardlight(0xFFDDAA);
			add(lockText);

			refresh();
		}

		public void refresh() {
			boolean locked = isTierLocked(tier);
			int unlockLv = MageArcaneSkills.TIER_UNLOCK_LEVELS[tier];
			tierTitle.text(ModLang.t(
					"Tier " + tier + " (Lv." + unlockLv + ")",
					"ขั้น " + tier + " (Lv." + unlockLv + ")"));
			tierTitle.hardlight(locked ? 0x888888 : Window.TITLE_COLOR);

			for (MageSkillButton btn : buttons) {
				btn.refresh(locked);
			}

			lockOverlay.visible = locked;
			lockText.visible = locked;
		}

		public boolean onClick(float x, float y) {
			for (MageSkillButton btn : buttons) {
				if (btn.inside(x, y)) {
					btn.triggerClick();
					return true;
				}
			}
			return false;
		}

		@Override
		protected void layout() {
			super.layout();
			if (width <= 0) return;

			tierTitle.maxWidth((int) width);
			tierTitle.align(RenderedTextBlock.CENTER_ALIGN);
			tierTitle.setPos(x + (width - tierTitle.width()) / 2f, y + 1);
			PixelScene.align(tierTitle);

			float gap = (width - 3f * BTN_WIDTH) / 4f;
			float left = x + gap;
			float btnTop = tierTitle.bottom() + 3;

			for (int i = 0; i < 3; i++) {
				buttons[i].setPos(left, btnTop);
				PixelScene.align(buttons[i]);
				left += BTN_WIDTH + gap;
			}

			height = (btnTop + BTN_HEIGHT + 2) - y;

			if (lockOverlay.visible) {
				lockOverlay.x = x;
				lockOverlay.y = btnTop - 1;
				lockOverlay.size(width, BTN_HEIGHT + 2);

				lockText.maxWidth((int) (width - 4));
				lockText.align(RenderedTextBlock.CENTER_ALIGN);
				lockText.setPos(
						x + (width - lockText.width()) / 2f,
						lockOverlay.y + (lockOverlay.height() - lockText.height()) / 2f
				);
				PixelScene.align(lockText);
			}
		}
	}

	private class MageSkillButton extends Button {

		private final MageArcaneSkills.Spell spell;
		private int rank;
		private int cdLeft;
		private boolean locked;

		private ColorBlock fill;
		private Image bg;
		private ItemSprite icon;
		private ColorBlock cdBg;
		private RenderedTextBlock cdLabel;

		public MageSkillButton(MageArcaneSkills.Spell spell) {
			super();
			hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			this.spell = spell;

			// Use the 3-pip talent frame from TALENT_BUTTON (offset = 20 * (3 - 1) = 40)
			bg.frame(20 * (MageArcaneSkills.MAX_RANK - 1), 0, BTN_WIDTH, BTN_HEIGHT);

			icon = new ItemSprite(spell.icon);
			add(icon);

			cdBg = new ColorBlock(1, 1, 0xCC111122);
			cdBg.visible = false;
			add(cdBg);

			cdLabel = PixelScene.renderTextBlock(5);
			cdLabel.hardlight(0xFFAA44);
			cdLabel.visible = false;
			add(cdLabel);

			width = BTN_WIDTH;
			height = BTN_HEIGHT;
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			fill = new ColorBlock(0, 5, 0xFFFFFF44);
			add(fill);

			bg = new Image(Assets.Interfaces.TALENT_BUTTON);
			add(bg);
		}

		public void refresh(boolean tierLocked) {
			this.locked = tierLocked;
			this.rank = skills != null ? skills.getRank(spell) : 0;
			this.cdLeft = (mode == Mode.UPGRADE && skills != null) ? skills.cooldown(spell) : 0;

			applyVisualState();
			layout();
		}

		private void applyVisualState() {
			bg.resetColor();
			icon.resetColor();

			if (locked) {
				bg.alpha(0.45f);
				icon.alpha(0.35f);
				cdBg.visible = false;
				cdLabel.visible = false;
			} else if (rank > 0) {
				bg.alpha(1.0f);
				bg.tint(spell.branch().color(), 0.22f);
				if (cdLeft > 0) {
					icon.alpha(0.65f);
					cdLabel.text(Integer.toString(cdLeft));
					cdLabel.visible = true;
					cdBg.visible = true;
				} else {
					icon.alpha(1.0f);
					cdLabel.visible = false;
					cdBg.visible = false;
				}
			} else {
				boolean upgradable = mode == Mode.UPGRADE && hero != null && skills != null && skills.canUpgrade(hero, spell);
				bg.alpha(upgradable ? 0.85f : 0.60f);
				icon.alpha(upgradable ? 0.80f : 0.45f);
				cdBg.visible = false;
				cdLabel.visible = false;
			}
		}

		public void burstStars(float oldFillWidth) {
			if (parent == null) return;
			Emitter emitter = (Emitter) parent.recycle(Emitter.class);
			if (emitter != null) {
				emitter.revive();
				emitter.pos(fill.x + (fill.width() + oldFillWidth) / 2f, fill.y + fill.height() / 2f);
				emitter.burst(Speck.factory(Speck.STAR), 12);
			}
		}

		@Override
		protected void layout() {
			width = BTN_WIDTH;
			height = BTN_HEIGHT;

			super.layout();

			fill.x = x + 2;
			fill.y = y + BTN_WIDTH - 1;
			fill.size(rank / (float) MageArcaneSkills.MAX_RANK * (BTN_WIDTH - 4), 5);

			bg.x = x;
			bg.y = y;

			if (icon != null) {
				icon.x = x + 2 + (16 - icon.width()) / 2f;
				icon.y = y + 2 + (16 - icon.height()) / 2f;
				PixelScene.align(icon);
			}

			if (cdLabel != null && cdLabel.visible) {
				float lw = cdLabel.width();
				float lh = cdLabel.height();
				cdBg.size(lw + 2, lh + 1);
				cdBg.x = x + BTN_WIDTH - cdBg.width() - 1;
				cdBg.y = y + 1;
				cdLabel.setPos(cdBg.x + 1, cdBg.y + 0.5f);
				PixelScene.align(cdLabel);
			}
		}

		@Override
		protected void onClick() {
			// Intentionally handled via MageSkillPane.onClick(x, y) -> triggerClick()
			// so ScrollPane suppresses clicks after vertical drag-scrolling.
		}

		public void triggerClick() {
			Sample.INSTANCE.play(Assets.Sounds.CLICK);
			final int prevRank = rank;
			final float prevFillW = fill.width();

			Runnable onChanged = (mode == Mode.UPGRADE) ? new Runnable() {
				@Override
				public void run() {
					MageSkillPane.this.refresh();
					if (skills != null && skills.getRank(spell) > prevRank) {
						burstStars(prevFillW);
					}
				}
			} : null;

			Window wnd = new WndMageSkill(hero, skills, spell, mode == Mode.UPGRADE, onChanged, findParentWindow());
			if (ShatteredPixelDungeon.scene() instanceof GameScene) {
				GameScene.show(wnd);
			} else {
				ShatteredPixelDungeon.scene().addToFront(wnd);
			}
		}

		@Override
		protected void onPointerDown() {
			icon.brightness(1.5f);
			bg.brightness(1.5f);
		}

		@Override
		protected void onPointerUp() {
			applyVisualState();
		}

		@Override
		protected String hoverText() {
			return spell.title() + " (" + rank + "/" + MageArcaneSkills.MAX_RANK + ")";
		}
	}
}
