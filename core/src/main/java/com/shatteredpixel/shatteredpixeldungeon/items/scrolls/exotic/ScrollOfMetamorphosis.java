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

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.essence.MonsterEssence;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;

public class ScrollOfMetamorphosis extends ExoticScroll {
	
	{
		icon = ItemSpriteSheet.Icons.SCROLL_METAMORPH;

		talentFactor = 2f;
	}

	protected static boolean identifiedByUse = false;
	
	@Override
	public void doRead() {
		identify();
		final Hero hero = curUser;

		if (hero.heroClass == HeroClass.MAGE) {
			MageArcaneSkills skills = MageArcaneSkills.get(hero);
			int refunded = skills != null ? skills.resetAllSkills(hero) : 0;
			if (refunded > 0) {
				if (!anonymous) {
					detach(hero.belongings.backpack);
				}
				readAnimation();
				Sample.INSTANCE.play(Assets.Sounds.READ);
				if (hero.sprite != null) {
					hero.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
				}
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
				GLog.p(ModLang.t(
						"Reset " + refunded + " Mage skill points! You can now re-learn your 3 magic branches.",
						"รีเซ็ตแต้มสกิลเวทคืน " + refunded + " แต้มแล้ว! สามารถเลือกอัปสกิลทั้ง 3 สายใหม่ได้ทันที"));
			} else {
				GLog.w(ModLang.t(
						"You have not learned any Mage skills yet. The scroll was not consumed.",
						"คุณยังไม่ได้เรียนรู้สกิลเวทใด ๆ คัมภีร์จึงไม่ถูกใช้งาน"));
			}
			return;
		}

		final HeroEssences he = HeroEssences.get(hero);
		final List<EssenceType> absorbed = new ArrayList<>(he.list());
		if (absorbed.isEmpty()) {
			GLog.w(ModLang.t(
					"You have no absorbed Essences in your Soul Vessel to extract. The scroll was not consumed.",
					"คุณยังไม่มีแกนที่ดูดซับในภาชนะวิญญาณให้ถอดออก คัมภีร์จึงไม่ถูกใช้งาน"));
			return;
		}

		String[] options = new String[absorbed.size() + 1];
		for (int i = 0; i < absorbed.size(); i++) {
			EssenceType t = absorbed.get(i);
			options[i] = ModLang.t(
					"Extract [R" + t.rank + "] " + t.displayName,
					"ถอด [R" + t.rank + "] " + t.localizedName());
		}
		options[absorbed.size()] = ModLang.t("Cancel", "ยกเลิก");

		GameScene.show(new WndScrollableOptions(
				new ItemSprite(ScrollOfMetamorphosis.this),
				Messages.titleCase(trueName()),
				ModLang.t(
						"Choose an absorbed Monster Essence to safely extract back into crystal form free of charge ("
								+ he.count() + "/" + he.maxSlots(hero) + " slots used).\n\n"
								+ "Consumes this Scroll of Metamorphosis.",
						"เลือกแกนมอนสเตอร์ที่ดูดซับแล้วเพื่อถอดคืนเป็นผลึกเข้ากระเป๋าฟรีโดยไม่เสียทอง (ใช้ไป "
								+ he.count() + "/" + he.maxSlots(hero) + " สล็อต)\n\n"
								+ "ใช้คัมภีร์แปรสภาพ 1 ใบ"),
				options
		) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= absorbed.size()) return;
				if (!anonymous && (quantity() <= 0 || !hero.belongings.contains(ScrollOfMetamorphosis.this))) return;

				EssenceType target = absorbed.get(index);
				if (!he.has(target)) return;

				if (he.purge(hero, target)) {
					if (!anonymous) {
						detach(hero.belongings.backpack);
					}
					MonsterEssence crystal = new MonsterEssence(target);
					crystal.identify();
					if (!crystal.collect(hero.belongings.backpack)) {
						Dungeon.level.drop(crystal, hero.pos).sprite.drop();
					}
					curUser = hero;
					readAnimation();
					Sample.INSTANCE.play(Assets.Sounds.READ);
					Sample.INSTANCE.play(Assets.Sounds.EVOKE);
					if (hero.sprite != null) {
						hero.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
					}
					GLog.p(ModLang.t(
							"Metamorphosis safely extracted [Rank " + target.rank + "] " + target.displayName
									+ " back into crystal form! (Slots: " + he.count() + "/" + he.maxSlots(hero) + ")",
							"คัมภีร์แปรสภาพถอดแกน [ระดับ " + target.rank + "] " + target.localizedName()
									+ " คืนเป็นผลึกเรียบร้อย! (สล็อต: " + he.count() + "/" + he.maxSlots(hero) + ")"));
				}
			}
		});
	}

	@Override
	public String desc() {
		if (!isKnown()) return super.desc();
		return ModLang.t(
				"This scroll reshapes the arcane and spiritual imprint bound to your soul.\n\n"
						+ "For the _Mage_, reading it _resets and refunds all spent Mage Skill Points_ so you can rebuild across your 3 magic branches.\n"
						+ "For _all other classes_, reading it lets you _safely extract 1 absorbed Monster Essence_ back into crystal form free of charge.",
				"คัมภีร์นี้สามารถแปรเปลี่ยนโครงสร้างพลังเวทและวิญญาณที่ผูกติดกับตัวคุณได้\n\n"
						+ "สำหรับ_จอมเวท_ จะ_รีเซ็ตและคืนแต้มสกิลเวทที่ใช้ไปทั้งหมด_ เพื่อให้คุณเลือกอัปสกิลทั้ง 3 สายใหม่ได้\n"
						+ "สำหรับ_อาชีพอื่นทั้งหมด_ จะช่วย_ถอดแกนมอนสเตอร์ที่ดูดซับแล้ว 1 ชิ้นคืนเป็นผลึกเอสเซนส์_ ได้ฟรีโดยไม่เสียทอง");
	}

	public static void onMetamorph( Talent oldTalent, Talent newTalent ){
		if (curItem instanceof ScrollOfMetamorphosis) {
			((ScrollOfMetamorphosis) curItem).readAnimation();
			Sample.INSTANCE.play(Assets.Sounds.READ);
		}
		curUser.sprite.emitter().start(Speck.factory(Speck.CHANGE), 0.2f, 10);
		Transmuting.show(curUser, oldTalent, newTalent);

		if (Dungeon.hero.hasTalent(newTalent)) {
			Talent.onTalentUpgraded(Dungeon.hero, newTalent);
		}
	}

	private void confirmCancelation( Window chooseWindow, boolean byID ) {
		GameScene.show( new WndOptions(new ItemSprite(this),
				Messages.titleCase(name()),
				byID ? Messages.get(InventoryScroll.class, "warning") : Messages.get(ScrollOfMetamorphosis.class, "cancel_warn"),
				Messages.get(InventoryScroll.class, "yes"),
				Messages.get(InventoryScroll.class, "no") ) {
			@Override
			protected void onSelect( int index ) {
				switch (index) {
					case 0:
						curUser.spendAndNext( TIME_TO_READ );
						identifiedByUse = false;
						chooseWindow.hide();
						break;
					case 1:
						//do nothing
						break;
				}
			}
			public void onBackPressed() {}
		} );
	}

	public static class WndMetamorphChoose extends Window {

		public static WndMetamorphChoose INSTANCE;

		public WndMetamorphChoose(){
			super();

			INSTANCE = this;

			float top = 0;

			IconTitle title = new IconTitle( new ItemSprite(new ScrollOfMetamorphosis()),
					ModLang.t("Metamorphosis", "การแปรสภาพ") );
			title.color( TITLE_COLOR );
			title.setRect(0, 0, 120, 0);
			add(title);

			top = title.bottom() + 4;

			RenderedTextBlock text = PixelScene.renderTextBlock(ModLang.t(
					"Old passive talents have been replaced by Mage Magic Branches and Monster Essences.\n\nRead a Scroll of Metamorphosis directly to reset Mage skill points or extract an absorbed Essence.",
					"ระบบพรสวรรค์เดิมถูกแทนที่ด้วยสายเวทของจอมเวทและแกนมอนสเตอร์แล้ว\n\nอ่านคัมภีร์แปรสภาพโดยตรงเพื่อรีเซ็ตแต้มสกิลเวทหรือถอดแกนที่ดูดซับแล้ว"), 6);
			text.maxWidth(120);
			text.setPos(0, top);
			add(text);

			resize(120, (int)text.bottom() + 2);
		}

		@Override
		public void hide() {
			super.hide();
			INSTANCE = null;
		}
	}

	public static class WndMetamorphReplace extends Window {

		public static WndMetamorphReplace INSTANCE;

		public Talent replacing;
		public int tier;
		LinkedHashMap<Talent, Integer> replaceOptions;

		//for window restoring
		public WndMetamorphReplace(){
			super();

			if (INSTANCE != null){
				replacing = INSTANCE.replacing;
				tier = INSTANCE.tier;
				replaceOptions = INSTANCE.replaceOptions;
				INSTANCE = this;
				setup(replacing, tier, replaceOptions);
			} else {
				hide();
			}
		}

		public WndMetamorphReplace(Talent replacing, int tier){
			super();

			if (!identifiedByUse && curItem instanceof ScrollOfMetamorphosis) {
				curItem.detach(curUser.belongings.backpack);
			}
			identifiedByUse = false;

			INSTANCE = this;

			this.replacing = replacing;
			this.tier = tier;

			LinkedHashMap<Talent, Integer> options = new LinkedHashMap<>();
			Set<Talent> curTalentsAtTier = Dungeon.hero.talents.get(tier-1).keySet();

			for (HeroClass cls : HeroClass.values()){

				ArrayList<LinkedHashMap<Talent, Integer>> clsTalents = new ArrayList<>();
				Talent.initClassTalents(cls, clsTalents);

				Set<Talent> clsTalentsAtTier = clsTalents.get(tier-1).keySet();
				boolean replacingIsInSet = false;
				for (Talent talent : clsTalentsAtTier.toArray(new Talent[0])){
					if (talent == replacing){
						replacingIsInSet = true;
						break;
					} else {
						if (curTalentsAtTier.contains(talent)){
							clsTalentsAtTier.remove(talent);
						}
					}
				}
				if (!replacingIsInSet && !clsTalentsAtTier.isEmpty()) {
					options.put(Random.element(clsTalentsAtTier), Dungeon.hero.pointsInTalent(replacing));
				}
			}

			replaceOptions = options;
			setup(replacing, tier, options);
		}

		private void setup(Talent replacing, int tier, LinkedHashMap<Talent, Integer> replaceOptions){
			float top = 0;

			IconTitle title = new IconTitle( curItem );
			title.color( TITLE_COLOR );
			title.setRect(0, 0, 120, 0);
			add(title);

			top = title.bottom() + 2;

			RenderedTextBlock text = PixelScene.renderTextBlock(Messages.get(ScrollOfMetamorphosis.class, "replace_desc"), 6);
			text.maxWidth(120);
			text.setPos(0, top);
			add(text);

			top = text.bottom() + 2;

			TalentsPane.TalentTierPane optionsPane = new TalentsPane.TalentTierPane(replaceOptions, tier, TalentButton.Mode.METAMORPH_REPLACE);
			add(optionsPane);
			optionsPane.title.text(" ");
			optionsPane.setPos(0, top);
			optionsPane.setSize(120, optionsPane.height());
			resize((int)optionsPane.width(), (int)optionsPane.bottom());

			resize(120, (int)optionsPane.bottom());
		}

		@Override
		public void hide() {
			super.hide();
			if (INSTANCE == this) {
				INSTANCE = null;
			}
		}

		@Override
		public void onBackPressed() {
			if (curItem instanceof ScrollOfMetamorphosis) {
				((ScrollOfMetamorphosis) curItem).confirmCancelation(this, false);
			} else {
				super.onBackPressed();
			}
		}
	}
}
