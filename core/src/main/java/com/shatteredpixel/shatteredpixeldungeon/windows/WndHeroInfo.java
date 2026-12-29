/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.MageSkillPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

public class WndHeroInfo extends WndTabbed {

	private HeroInfoTab heroInfo;
	private ProgressionInfoTab progressionInfo;
	private SubclassInfoTab subclassInfo;
	private ArmorAbilityInfoTab abilityInfo;

	private static int WIDTH = 120;
	private static int MIN_HEIGHT = 125;
	private static int MARGIN = 2;

	public WndHeroInfo( HeroClass cl ){

		Image tabIcon;
		switch (cl){
			case WARRIOR: default:
				tabIcon = new ItemSprite(ItemSpriteSheet.SEAL, null);
				break;
			case MAGE:
				tabIcon = new ItemSprite(ItemSpriteSheet.MAGES_STAFF, null);
				break;
			case ROGUE:
				tabIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK, null);
				break;
			case HUNTRESS:
				tabIcon = new ItemSprite(ItemSpriteSheet.SPIRIT_BOW, null);
				break;
			case DUELIST:
				tabIcon = new ItemSprite(ItemSpriteSheet.RAPIER, null);
				break;
			case CLERIC:
				tabIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_TOME, null);
				break;
			case BARBARIAN:
				tabIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_HORN1, null);
				break;
		}

		int finalHeight = MIN_HEIGHT;

		heroInfo = new HeroInfoTab(cl);
		add(heroInfo);
		heroInfo.setSize(WIDTH, MIN_HEIGHT);
		finalHeight = (int)Math.max(finalHeight, heroInfo.height());

		add( new IconTab( tabIcon ){
			@Override
			protected void select(boolean value) {
				super.select(value);
				heroInfo.visible = heroInfo.active = value;
			}
		});

		progressionInfo = new ProgressionInfoTab(cl);
		add(progressionInfo);
		progressionInfo.setSize(WIDTH, MIN_HEIGHT);
		finalHeight = (int)Math.max(finalHeight, progressionInfo.height());

		Image progressionIcon;
		if (cl == HeroClass.MAGE) {
			ItemSprite spellIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK, null);
			spellIcon.hardlight(0x44CCFF);
			spellIcon.glow(new ItemSprite.Glowing(0x44CCFF, 0.8f));
			progressionIcon = spellIcon;
		} else {
			ItemSprite essenceIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON, null);
			essenceIcon.glow(new ItemSprite.Glowing(0x9955FF, 0.8f));
			progressionIcon = essenceIcon;
		}

		add( new IconTab( progressionIcon ){
			@Override
			protected void select(boolean value) {
				super.select(value);
				progressionInfo.visible = progressionInfo.active = value;
			}
		});

		if (Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_2) || DeviceCompat.isDebug()) {
			subclassInfo = new SubclassInfoTab(cl);
			add(subclassInfo);
			subclassInfo.setSize(WIDTH, MIN_HEIGHT);
			finalHeight = (int)Math.max(finalHeight, subclassInfo.height());

			add(new IconTab(new ItemSprite(ItemSpriteSheet.MASK, null)) {
				@Override
				protected void select(boolean value) {
					super.select(value);
					subclassInfo.visible = subclassInfo.active = value;
				}
			});
		}

		if (Badges.isUnlocked(Badges.Badge.BOSS_SLAIN_4) || DeviceCompat.isDebug()) {
			abilityInfo = new ArmorAbilityInfoTab(cl);
			add(abilityInfo);
			abilityInfo.setSize(WIDTH, MIN_HEIGHT);
			finalHeight = (int)Math.max(finalHeight, abilityInfo.height());

			add(new IconTab(new ItemSprite(ItemSpriteSheet.CROWN, null)) {
				@Override
				protected void select(boolean value) {
					super.select(value);
					abilityInfo.visible = abilityInfo.active = value;
				}
			});
		}

		resize(WIDTH, finalHeight);

		layoutTabs();
		progressionInfo.setSize(WIDTH, finalHeight);

		select(0);

	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		progressionInfo.layout();
	}

	private static class HeroInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock[] info;
		private Image[] icons;

		public HeroInfoTab(HeroClass cls){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(cls.title()), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			String[] desc_entries = cls.desc().split("\n\n");

			info = new RenderedTextBlock[desc_entries.length];

			for (int i = 0; i < desc_entries.length; i++){
				info[i] = PixelScene.renderTextBlock(desc_entries[i], 6);
				add(info[i]);
			}

			switch (cls){
				case WARRIOR: default:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.SEAL),
							new ItemSprite(ItemSpriteSheet.WORN_SHORTSWORD),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case MAGE:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.MAGES_STAFF),
							new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK),
							new ItemSprite(ItemSpriteSheet.WAND_MAGIC_MISSILE),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case ROGUE:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_CLOAK),
							Icons.get(Icons.STAIRS),
							new ItemSprite(ItemSpriteSheet.DAGGER),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case HUNTRESS:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.SPIRIT_BOW),
							Icons.GRASS.get(),
							new ItemSprite(ItemSpriteSheet.GLOVES),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case DUELIST:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.RAPIER),
							new ItemSprite(ItemSpriteSheet.WAR_HAMMER),
							new ItemSprite(ItemSpriteSheet.THROWING_SPIKE),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case CLERIC:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_TOME),
							Icons.TALENT.get(),
							new ItemSprite(ItemSpriteSheet.CUDGEL),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
				case BARBARIAN:
					icons = new Image[]{ new ItemSprite(ItemSpriteSheet.ARTIFACT_HORN1),
							new ItemSprite(ItemSpriteSheet.HAND_AXE),
							new ItemSprite(ItemSpriteSheet.GREATAXE),
							new ItemSprite(ItemSpriteSheet.SCROLL_ISAZ)};
					break;
			}
			for (Image im : icons) {
				add(im);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);

			float pos = title.bottom()+4*MARGIN;

			for (int i = 0; i < info.length; i++){
				info[i].maxWidth((int)width - 20);
				info[i].setPos(20, pos);

				if (i < icons.length) {
					icons[i].visible = true;
					icons[i].x = (20-icons[i].width())/2;
					icons[i].y = info[i].top() + (info[i].height() - icons[i].height())/2;
					PixelScene.align(icons[i]);
				}

				pos = info[i].bottom() + 4*MARGIN;
			}

			for (int i = info.length; i < icons.length; i++){
				icons[i].visible = false;
			}

			height = Math.max(height, pos - 4*MARGIN);

		}
	}

	private static class ProgressionInfoTab extends Component {

		private final boolean isMage;
		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private MageSkillPane mageSkillPane;
		private ScrollPane essenceScroll;
		private RenderedTextBlock essenceText;

		public ProgressionInfoTab( HeroClass cls ){
			super();
			this.isMage = (cls == HeroClass.MAGE);

			if (isMage) {
				title = PixelScene.renderTextBlock(
						ModLang.t("Arcane Skills", "สกิลเวท 3 สาย"), 9);
				title.hardlight(TITLE_COLOR);
				add(title);

				message = PixelScene.renderTextBlock(
						ModLang.t(
								"Mages cannot absorb Essences. Invest Skill Points across 3 Arcane Branches (12 active spells).",
								"จอมเวทดูดซับแกนไม่ได้ แต่อัปแต้มสกิลเวท 3 สาย (12 สกิลกดใช้) แทน"
						), 6);
				add(message);

				mageSkillPane = new MageSkillPane(MageSkillPane.Mode.INFO);
				add(mageSkillPane);
			} else {
				title = PixelScene.renderTextBlock(
						ModLang.t("Monster Essences", "ระบบแกนมอนสเตอร์"), 9);
				title.hardlight(TITLE_COLOR);
				add(title);

				essenceText = PixelScene.renderTextBlock(
						ModLang.t(
								"Classic Talents are replaced by the _Monster Essence System_.\n\n"
										+ "_• 26 Essences (Rank 9 -> 1):_\n"
										+ "Slay monsters and bosses to drop Essence crystals, then absorb them for permanent stats, passives, and active skills via your _Soul Vessel_.\n\n"
										+ "_• Level-Based Slots:_\n"
										+ "Capacity is _1 + Level / 5_ (up to 7 base slots) + bonuses from Essence Synergies, Numbered Items, and Potions of Inspiration.\n\n"
										+ "_• 6 Essence Synergies:_\n"
										+ "Absorb 2 Essences from the same family to awaken permanent Synergy set bonuses.\n\n"
										+ "_• Extraction:_\n"
										+ "Extract absorbed Essences back into crystals at _Rafdonia's Extraction Altar (500 Gold)_ or with a portable _Essence Extractor_.",
								"ระบบพรสวรรค์แบบเดิมถูกแทนที่ด้วย _ระบบแกน (Monster Essences)_\n\n"
										+ "_• ผลึกแกน 26 ชนิด (แรงก์ 9 → 1):_\n"
										+ "สังหารมอนสเตอร์และบอสเพื่อรับผลึกแกน แล้วดูดซับรับสเตตัสถาวร พาสซีฟ และสกิลกดใช้ผ่าน _ภาชนะวิญญาณ (Soul Vessel)_\n\n"
										+ "_• จำกัดสล็อตแกนตามเลเวล:_\n"
										+ "พื้นฐาน _1 + เลเวล ÷ 5_ (สูงสุด 7 ช่อง) + โบนัสจากคอมโบแกน ไอเทมหมายเลข และน้ำยาแรงบันดาลใจ\n\n"
										+ "_• คอมโบแกน 6 ชุด (Essence Synergies):_\n"
										+ "จับคู่แกนตระกูลเดียวกัน 2 ชิ้นเพื่อปลุกโบนัสคอมโบถาวร\n\n"
										+ "_• การถอดแกนคืนเป็นผลึก:_\n"
										+ "ถอดแกนคืนเข้ากระเป๋าได้ที่ _แท่นสกัดแกนในเมืองราฟโดเนีย (500 ทอง)_ หรือใช้ _ผลึกสกัดแกนพกพา_"
						), 6);

				Component content = new Component();
				content.add(essenceText);
				essenceScroll = new ScrollPane(content);
				add(essenceScroll);
			}
		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width - title.width()) / 2, MARGIN);

			if (isMage) {
				message.maxWidth((int) width);
				message.setPos(0, title.bottom() + 2 * MARGIN);

				float paneTop = message.bottom() + 2 * MARGIN;
				float paneH = Math.max(85, height - paneTop);
				mageSkillPane.setRect(0, paneTop, width, paneH);
				height = Math.max(height, mageSkillPane.bottom());
			} else {
				float paneTop = title.bottom() + 2 * MARGIN;
				float paneH = Math.max(85, height - paneTop);

				essenceText.maxWidth((int) width - 4);
				essenceText.setPos(2, 0);
				essenceScroll.content().setSize(width, essenceText.bottom() + 4);
				essenceScroll.setRect(0, paneTop, width, paneH);
				height = Math.max(height, essenceScroll.bottom());
			}
		}
	}

	private static class SubclassInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private RenderedTextBlock[] subClsDescs;
		private IconButton[] subClsInfos;

		public SubclassInfoTab( HeroClass cls ){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(WndHeroInfo.class, "subclasses")), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "subclasses_msg"), 6);
			add(message);

			HeroSubClass[] subClasses = cls.subClasses();

			subClsDescs = new RenderedTextBlock[subClasses.length];
			subClsInfos = new IconButton[subClasses.length];

			for (int i = 0; i < subClasses.length; i++){
				subClsDescs[i] = PixelScene.renderTextBlock(subClasses[i].shortDesc(), 6);
				int finalI = i;
				subClsInfos[i] = new IconButton( Icons.get(Icons.INFO) ){
					@Override
					protected void onClick() {
						Game.scene().addToFront(new WndInfoSubclass(cls, subClasses[finalI]));
					}
				};
				add(subClsDescs[i]);
				add(subClsInfos[i]);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);
			message.maxWidth((int)width);
			message.setPos(0, title.bottom()+4*MARGIN);

			float pos = message.bottom()+4*MARGIN;

			for (int i = 0; i < subClsDescs.length; i++){
				subClsDescs[i].maxWidth((int)width - 20);
				subClsDescs[i].setPos(0, pos);

				subClsInfos[i].setRect(width-20, subClsDescs[i].top() + (subClsDescs[i].height()-20)/2, 20, 20);

				pos = subClsDescs[i].bottom() + 4*MARGIN;
			}

			height = Math.max(height, pos - 4*MARGIN);

		}
	}

	private static class ArmorAbilityInfoTab extends Component {

		private RenderedTextBlock title;
		private RenderedTextBlock message;
		private RenderedTextBlock[] abilityDescs;
		private IconButton[] abilityInfos;

		public ArmorAbilityInfoTab(HeroClass cls){
			super();
			title = PixelScene.renderTextBlock(Messages.titleCase(Messages.get(WndHeroInfo.class, "abilities")), 9);
			title.hardlight(TITLE_COLOR);
			add(title);

			message = PixelScene.renderTextBlock(Messages.get(WndHeroInfo.class, "abilities_msg"), 6);
			add(message);

			ArmorAbility[] abilities = cls.armorAbilities();

			abilityDescs = new RenderedTextBlock[abilities.length];
			abilityInfos = new IconButton[abilities.length];

			for (int i = 0; i < abilities.length; i++){
				abilityDescs[i] = PixelScene.renderTextBlock(abilities[i].shortDesc(), 6);
				int finalI = i;
				abilityInfos[i] = new IconButton( Icons.get(Icons.INFO) ){
					@Override
					protected void onClick() {
						Game.scene().addToFront(new WndInfoArmorAbility(cls, abilities[finalI]));
					}
				};
				add(abilityDescs[i]);
				add(abilityInfos[i]);
			}

		}

		@Override
		protected void layout() {
			super.layout();

			title.setPos((width-title.width())/2, MARGIN);
			message.maxWidth((int)width);
			message.setPos(0, title.bottom()+4*MARGIN);

			float pos = message.bottom()+4*MARGIN;

			for (int i = 0; i < abilityDescs.length; i++){
				abilityDescs[i].maxWidth((int)width - 20);
				abilityDescs[i].setPos(0, pos);

				abilityInfos[i].setRect(width-20, abilityDescs[i].top() + (abilityDescs[i].height()-20)/2, 20, 20);

				pos = abilityDescs[i].bottom() + 4*MARGIN;
			}

			height = Math.max(height, pos - 4*MARGIN);

		}
	}

}
