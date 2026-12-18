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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.QuickSlot;
import com.shatteredpixel.shatteredpixeldungeon.Rankings;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.EscapeCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesGrid;
import com.shatteredpixel.shatteredpixeldungeon.ui.BadgesList;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.MageSkillPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class WndRanking extends WndTabbed {
	
	private static final int WIDTH			= 115;
	private static final int HEIGHT			= 144;
	
	private static WndRanking INSTANCE;
	
	private String gameID;
	private Rankings.Record record;
	private ProgressionTab progressionTab;
	
	public WndRanking( final Rankings.Record rec ) {
		
		super();
		resize( WIDTH, HEIGHT );

		if (INSTANCE != null){
			INSTANCE.hide();
		}
		INSTANCE = this;

		this.gameID = rec.gameID;
		this.record = rec;

		try {
			Badges.loadGlobal();
			Rankings.INSTANCE.loadGameData( rec );
			createControls();
		} catch ( Exception e ) {
			Game.reportException( new RuntimeException("Rankings Display Failed!",e));
			Dungeon.hero = null;
			createControls();
		}
	}
	
	@Override
	public void destroy() {
		super.destroy();
		if (INSTANCE == this){
			INSTANCE = null;
		}
	}
	
	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		if (progressionTab != null) {
			progressionTab.layoutContent();
		}
	}

	private void createControls() {

		if (Dungeon.hero != null) {
			boolean isMage = Dungeon.hero.heroClass == HeroClass.MAGE;
			Image tab1Icon;
			if (isMage) {
				ItemSprite spellIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_SPELLBOOK);
				spellIcon.hardlight(0x44CCFF);
				spellIcon.glow(new ItemSprite.Glowing(0x44CCFF, 0.8f));
				tab1Icon = spellIcon;
			} else {
				ItemSprite essenceIcon = new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON);
				essenceIcon.glow(new ItemSprite.Glowing(0x9955FF, 0.8f));
				tab1Icon = essenceIcon;
			}

			progressionTab = new ProgressionTab();

			Image[] icons =
					{Icons.get(Icons.RANKINGS), tab1Icon, Icons.get(Icons.BACKPACK_LRG), Icons.get(Icons.BADGES), Icons.get(Icons.CHALLENGE_COLOR)};
			Group[] pages =
					{new StatsTab(), progressionTab, new ItemsTab(), new BadgesTab(), null};

			if (Dungeon.challenges != 0) pages[4] = new ChallengesTab();

			for (int i = 0; i < pages.length; i++) {

				if (pages[i] == null) {
					break;
				}

				add(pages[i]);

				Tab tab = new RankingTab(icons[i], pages[i]);
				add(tab);
			}

			layoutTabs();

			select(0);
		} else {
			StatsTab tab = new StatsTab();
			add(tab);

		}
	}

	private class RankingTab extends IconTab {
		
		private Group page;
		
		public RankingTab( Image icon, Group page ) {
			super( icon );
			this.page = page;
		}
		
		@Override
		protected void select( boolean value ) {
			super.select( value );
			if (page != null) {
				page.visible = page.active = selected;
			}
		}
	}
	
	private class StatsTab extends Group {

		private int GAP	= 4;
		
		public StatsTab() {
			super();
			
			String heroClass = record.heroClass.name();
			if (Dungeon.hero != null){
				heroClass = Dungeon.hero.className();
			}
			
			IconTitle title = new IconTitle();
			title.icon( HeroSprite.avatar( record.heroClass, record.armorTier ) );
			title.label( Messages.get(this, "title", record.herolevel, heroClass ).toUpperCase( Locale.ENGLISH ) );
			title.color(Window.TITLE_COLOR);
			title.setRect( 0, 0, WIDTH, 0 );
			add( title );

			if (Dungeon.hero != null && Dungeon.seed != -1){
				GAP--;
			}
			
			float pos = title.bottom() + 1;

			RenderedTextBlock date = PixelScene.renderTextBlock(record.date, 7);
			date.hardlight(0xCCCCCC);
			date.setPos(0, pos);
			add(date);

			RenderedTextBlock version = PixelScene.renderTextBlock(record.version, 7);
			version.hardlight(0xCCCCCC);
			version.setPos(WIDTH-version.width(), pos);
			add(version);

			pos = date.bottom()+5;

			NumberFormat num = NumberFormat.getInstance(Messages.locale());

			if (Dungeon.hero == null){
				pos = statSlot( this, Messages.get(this, "score"), num.format( record.score ), pos );
				pos += GAP;

				Image errorIcon = Icons.WARNING.get();
				errorIcon.y = pos;
				add(errorIcon);

				RenderedTextBlock errorText = PixelScene.renderTextBlock(Messages.get(WndRanking.class, "error"), 6);
				errorText.maxWidth((int)(WIDTH-errorIcon.width()-GAP));
				errorText.setPos(errorIcon.width()+GAP, pos + (errorIcon.height()-errorText.height())/2);
				add(errorText);

			} else {

				pos = statSlot(this, Messages.get(this, "score"), num.format(Statistics.totalScore), pos);

				IconButton scoreInfo = new IconButton(Icons.get(Icons.INFO)) {
					@Override
					protected void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndScoreBreakdown());
					}
				};
				scoreInfo.setSize(16, 16);
				scoreInfo.setPos(WIDTH - scoreInfo.width(), pos - 10 - GAP);
				add(scoreInfo);

				pos += GAP;

				int strBonus = Dungeon.hero.STR() - Dungeon.hero.STR;
				if (strBonus > 0)
					pos = statSlot(this, Messages.get(this, "str"), Dungeon.hero.STR + " + " + strBonus, pos);
				else if (strBonus < 0)
					pos = statSlot(this, Messages.get(this, "str"), Dungeon.hero.STR + " - " + -strBonus, pos);
				else
					pos = statSlot(this, Messages.get(this, "str"), Integer.toString(Dungeon.hero.STR), pos);
				pos = statSlot(this, Messages.get(this, "duration"), num.format((int) Statistics.duration), pos);
				if (Statistics.highestAscent == 0) {
					pos = statSlot(this, Messages.get(this, "depth"), num.format(Statistics.deepestFloor), pos);
				} else {
					pos = statSlot(this, Messages.get(this, "ascent"), num.format(Statistics.highestAscent), pos);
				}
				if (Dungeon.seed != -1) {
					if (Dungeon.daily) {
						if (Dungeon.dailyReplay) {
							pos = statSlot(this, Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_", pos);
						} else {
							pos = statSlot(this, Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_", pos);
						}
					} else if (!Dungeon.customSeedText.isEmpty()) {
						pos = statSlot(this, Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_", pos);
					} else {
						pos = statSlot(this, Messages.get(this, "seed"), DungeonSeed.convertToCode(Dungeon.seed), pos);
					}
				} else {
					pos += GAP + 5;
				}

				pos += GAP;

				pos = statSlot(this, Messages.get(this, "enemies"), num.format(Statistics.enemiesSlain), pos);
				pos = statSlot(this, Messages.get(this, "gold"), num.format(Statistics.goldCollected), pos);
				pos = statSlot(this, Messages.get(this, "food"), num.format(Statistics.foodEaten), pos);
				pos = statSlot(this, Messages.get(this, "alchemy"), num.format(Statistics.itemsCrafted), pos);
			}

			int buttontop = HEIGHT - 16;

			if (Dungeon.hero != null && Dungeon.seed != -1 && !Dungeon.daily &&
					(DeviceCompat.isDebug() || Badges.isUnlocked(Badges.Badge.VICTORY))){
				final Image icon = Icons.get(Icons.SEED);
				RedButton btnSeed = new RedButton(Messages.get(this, "copy_seed")){
					@Override
					protected void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().addToFront(new WndOptions(new Image(icon),
								Messages.get(WndRanking.StatsTab.this, "copy_seed"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_desc"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_copy"),
								Messages.get(WndRanking.StatsTab.this, "copy_seed_cancel")){
							@Override
							protected void onSelect(int index) {
								super.onSelect(index);
								if (index == 0){
									SPDSettings.customSeed(DungeonSeed.convertToCode(Dungeon.seed));
									icon.hardlight(1f, 1.5f, 0.67f);
								}
							}
						});
					}
				};
				if (DungeonSeed.convertFromText(SPDSettings.customSeed()) == Dungeon.seed){
					icon.hardlight(1f, 1.5f, 0.67f);
				}
				btnSeed.icon(icon);
				btnSeed.setRect(0, buttontop, 115, 16);
				add(btnSeed);
			}

		}
		
		private float statSlot( Group parent, String label, String value, float pos ) {

			int size = 7;
			RenderedTextBlock txt;
			do {
				txt = PixelScene.renderTextBlock( label, size );
				size--;
			} while (txt.width() >= WIDTH * 0.55f);
			txt.setPos(0, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			parent.add( txt );

			size = 7;
			do {
				txt = PixelScene.renderTextBlock( value, size );
				size--;
			} while (txt.width() >= WIDTH * 0.45f);
			txt.setPos(WIDTH * 0.55f, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			parent.add( txt );
			
			return pos + GAP + txt.height();
		}
	}

	private class ProgressionTab extends Group {

		private static final int GAP = 2;

		private Component paneComponent;
		private final ArrayList<RankingEssenceSlot> slots = new ArrayList<>();

		public ProgressionTab() {
			super();

			camera = WndRanking.this.camera;

			if (Dungeon.hero.heroClass == HeroClass.MAGE) {
				MageArcaneSkills skills = MageArcaneSkills.peek(Dungeon.hero);
				MageSkillPane p = skills != null
						? new MageSkillPane(MageSkillPane.Mode.INFO, skills, Dungeon.hero.lvl)
						: new MageSkillPane(MageSkillPane.Mode.INFO);
				add(p);
				p.setPos(0, 0);
				p.setSize(WIDTH, HEIGHT);
				p.setPos(0, 0);
				paneComponent = p;
				return;
			}

			HeroEssences he = HeroEssences.peek(Dungeon.hero);
			if (he != null && he.count() > 0) {
				ScrollPane scrollPane = new ScrollPane(new Component()) {
					@Override
					public void onClick(float x, float y) {
						for (int i = 0; i < slots.size(); i++) {
							if (slots.get(i).onClick(x, y)) {
								return;
							}
						}
					}
				};
				add(scrollPane);
				scrollPane.setRect(0, 0, WIDTH, HEIGHT);

				Component content = scrollPane.content();

				StringBuilder header = new StringBuilder();
				header.append(ModLang.t(
						"_Essences:_ " + he.count() + " / " + he.maxSlots(Dungeon.hero),
						"_แกนที่ดูดซับ:_ " + he.count() + " / " + he.maxSlots(Dungeon.hero)));
				header.append("\n");
				header.append(ModLang.t("Bonuses: ", "โบนัส: ")).append(he.totalStatsText()).append("\n");
				header.append(ModLang.t("Synergies: ", "คอมโบ: ")).append(he.activeSynergiesText());

				RenderedTextBlock summary = PixelScene.renderTextBlock(header.toString(), 6);
				summary.maxWidth(WIDTH - 2);
				summary.setPos(1, 1);
				content.add(summary);
				float pos = summary.bottom() + GAP + 2;

				for (EssenceType type : he.list()) {
					RankingEssenceSlot slot = new RankingEssenceSlot(type);
					slot.setRect(0, pos, WIDTH, Math.max(16, slot.height()));
					content.add(slot);
					slots.add(slot);
					pos += GAP + slot.height();
				}

				content.setSize(WIDTH, pos + 2);
				scrollPane.setSize(WIDTH, HEIGHT);
				paneComponent = scrollPane;
			} else {
				ItemSprite icon = new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON);
				icon.glow(new ItemSprite.Glowing(0x9955FF, 0.8f));
				icon.x = (WIDTH - icon.width()) / 2f;
				icon.y = 26;
				PixelScene.align(icon);
				add(icon);

				RenderedTextBlock title = PixelScene.renderTextBlock(
						ModLang.t("Monster Essences", "ระบบแกนมอนสเตอร์"), 8);
				title.hardlight(Window.TITLE_COLOR);
				title.setPos((WIDTH - title.width()) / 2f, icon.y + icon.height() + 6);
				PixelScene.align(title);
				add(title);

				RenderedTextBlock empty = PixelScene.renderTextBlock(
						ModLang.t("No essences absorbed in this run.", "ยังไม่ได้ดูดซับแกนในรอบนี้"), 6);
				empty.maxWidth(WIDTH - 8);
				empty.align(RenderedTextBlock.CENTER_ALIGN);
				empty.setPos((WIDTH - empty.width()) / 2f, title.bottom() + 6);
				PixelScene.align(empty);
				add(empty);
			}
		}

		public void layoutContent() {
			if (paneComponent != null) {
				paneComponent.setRect(0, 0, WIDTH, HEIGHT);
			}
		}

		private class RankingEssenceSlot extends Component {

			private final EssenceType type;
			ItemSprite icon;
			RenderedTextBlock txt;

			public RankingEssenceSlot(EssenceType type) {
				super();
				this.type = type;

				icon = new ItemSprite(type.spriteIcon);
				icon.glow(new ItemSprite.Glowing(type.rankColor(), 0.6f));
				add(icon);

				txt = PixelScene.renderTextBlock("[R" + type.rank + "] " + type.localizedName(), 7);
				txt.hardlight(type.rankColor());
				txt.maxWidth(WIDTH - 18);
				add(txt);

				height = Math.max(16, txt.height() + 2);
			}

			@Override
			protected void layout() {
				super.layout();
				icon.x = this.x + (16 - icon.width()) / 2f;
				icon.y = this.y + (height - icon.height()) / 2f;
				PixelScene.align(icon);
				txt.maxWidth((int)(width - 18));
				txt.setPos(16 + GAP, this.y + (height - txt.height()) / 2f);
				PixelScene.align(txt);
			}

			protected boolean onClick(float x, float y) {
				if (inside(x, y)) {
					Sample.INSTANCE.play(Assets.Sounds.CLICK);
					StringBuilder sb = new StringBuilder();
					sb.append(ModLang.t("Rank: _Rank ", "ระดับ: _ระดับ ")).append(type.rank).append("_\n");
					sb.append(ModLang.t("Source: ", "แหล่งดรอป: ")).append(type.localizedSource()).append("\n\n");
					sb.append(ModLang.t("_Stats:_ ", "_สเตตัส:_ ")).append(type.statSummary()).append("\n\n");
					sb.append(ModLang.t("_Passive - ", "_ติดตัว - ")).append(type.localizedPassiveName()).append(":_ ")
							.append(type.localizedPassiveDesc());
					if (type.hasActiveSkill()) {
						sb.append(ModLang.t("\n\n_Active - ", "\n\n_สกิลกดใช้ - ")).append(type.localizedActiveName())
								.append(" (CD ").append(type.activeCooldown).append("t):_ ")
								.append(type.localizedActiveDesc());
					}
					ItemSprite detailIcon = new ItemSprite(type.spriteIcon);
					detailIcon.glow(new ItemSprite.Glowing(type.rankColor(), 0.6f));
					ShatteredPixelDungeon.scene().addToFront(new WndScrollableMessage(
							detailIcon,
							ModLang.t("[Rank " + type.rank + "] ", "[ระดับ " + type.rank + "] ") + type.localizedName(),
							sb.toString().trim()
					));
					return true;
				}
				return false;
			}
		}
	}

	private class ItemsTab extends Group {
		
		private float pos;
		
		public ItemsTab() {
			super();
			
			Belongings stuff = Dungeon.hero.belongings;
			if (stuff.weapon != null) {
				addItem( stuff.weapon );
			}
			if (stuff.armor != null) {
				addItem( stuff.armor );
			}
			if (stuff.artifact != null) {
				addItem( stuff.artifact );
			}
			if (stuff.misc != null) {
				addItem( stuff.misc );
			}
			if (stuff.ring != null) {
				addItem( stuff.ring );
			}

			pos = 0;

			int slotsActive = 0;
			for (int i = 0; i < QuickSlot.SIZE; i++){
				if (Dungeon.quickslot.isNonePlaceholder(i)){
					slotsActive++;
				}
			}

			Trinket trinket = stuff.getItem(Trinket.class);
			if (trinket != null){
				slotsActive++;
			}

			float slotWidth = Math.min(28, ((WIDTH - slotsActive + 1) / (float)slotsActive));

			for (int i = -1; i < QuickSlot.SIZE; i++){
				Item item = null;
				if (i == -1){
					item = trinket;
				} else if (Dungeon.quickslot.isNonePlaceholder(i)) {
					item = Dungeon.quickslot.getItem(i);
				}
				if (item != null){
					QuickSlotButton slot = new QuickSlotButton(item);

					slot.setRect( pos, 120, slotWidth, 23 );
					PixelScene.align(slot);

					add(slot);

					pos += slotWidth + 1;

				}
			}

			EscapeCrystal crystal = Dungeon.hero.belongings.getItem(EscapeCrystal.class);
			if (crystal != null){
				IconButton vaultInv = new IconButton(new ItemSprite(ItemSpriteSheet.ESCAPE)){
					@Override
					protected void onClick() {
						Bundle items = crystal.storedItems;
						crystal.restoreHeroBelongings(Dungeon.hero, null);
						crystal.storedItems = items; //want to preserve this
						ShatteredPixelDungeon.scene().addToFront(new WndVaultItems());
					}
				};
				vaultInv.setRect(width-16, 2, 16, 16);
				add(vaultInv);
			}
		}
		
		private void addItem( Item item ) {
			ItemButton slot = new ItemButton( item );
			slot.setRect( 0, pos, width, ItemButton.HEIGHT );
			add( slot );
			
			pos += slot.height() + 1;
		}
	}

	private class WndVaultItems extends Window {

		public WndVaultItems(){
			resize(WIDTH, HEIGHT);

			add(new ItemsTab());
		}

	}
	
	private class BadgesTab extends Group {
		
		public BadgesTab() {
			super();
			
			camera = WndRanking.this.camera;

			Component badges;
			if (Badges.filterReplacedBadges(false).size() <= 8){
				badges = new BadgesList(false);
			} else {
				badges = new BadgesGrid(false);
			}
			add(badges);
			badges.setSize( WIDTH, HEIGHT );
		}
	}

	private class ChallengesTab extends Group{

		public ChallengesTab(){
			super();

			camera = WndRanking.this.camera;

			float pos = 0;

			for (int i=0; i < Challenges.NAME_IDS.length; i++) {

				final String challenge = Challenges.NAME_IDS[i];

				CheckBox cb = new CheckBox( Messages.titleCase(Messages.get(Challenges.class, challenge)) );
				cb.checked( (Dungeon.challenges & Challenges.MASKS[i]) != 0 );
				cb.active = false;

				if (i > 0) {
					pos += 1;
				}
				cb.setRect( 0, pos, WIDTH-16, 15 );

				add( cb );

				IconButton info = new IconButton(Icons.get(Icons.INFO)){
					@Override
					protected void onClick() {
						super.onClick();
						ShatteredPixelDungeon.scene().add(
								new WndMessage(Messages.get(Challenges.class, challenge+"_desc"))
						);
					}
				};
				info.setRect(cb.right(), pos, 16, 15);
				add(info);

				pos = cb.bottom();
			}
		}

	}

	private class ItemButton extends Button {
		
		public static final int HEIGHT	= 23;
		
		private Item item;
		
		private ItemSlot slot;
		private ColorBlock bg;
		private RenderedTextBlock name;
		
		public ItemButton( Item item ) {
			
			super();

			this.item = item;
			
			slot.item( item );
			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.3f;
				bg.ga = -0.15f;
				bg.ba = -0.15f;
			} else if (!item.isIdentified()) {
				if ((item instanceof EquipableItem || item instanceof Wand) && item.cursedKnown){
					bg.ba = +0.3f;
					bg.ra = -0.1f;
				} else {
					bg.ra = +0.35f;
					bg.ba = +0.35f;
				}
			}
		}
		
		@Override
		protected void createChildren() {
			
			bg = new ColorBlock( 28, HEIGHT, 0x9953564D );
			add( bg );
			
			slot = new ItemSlot();
			add( slot );
			
			name = PixelScene.renderTextBlock( 7 );
			add( name );
			
			super.createChildren();
		}
		
		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;
			
			slot.setRect( x, y, 28, HEIGHT );
			PixelScene.align(slot);
			
			name.maxWidth((int)(width - slot.width() - 2));
			name.text(Messages.titleCase(item.name()));
			name.setPos(
					slot.right()+2,
					y + (height - name.height()) / 2
			);
			PixelScene.align(name);
			
			super.layout();
		}
		
		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}
		
		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}
		
		@Override
		protected void onClick() {
			Game.scene().add( new WndInfoItem( item ) );
		}
	}

	private class QuickSlotButton extends ItemSlot{

		private Item item;
		private ColorBlock bg;

		QuickSlotButton(Item item){
			super(item);
			this.item = item;

			if (item.cursed && item.cursedKnown) {
				bg.ra = +0.2f;
				bg.ga = -0.1f;
			} else if (!item.isIdentified()) {
				bg.ra = 0.1f;
				bg.ba = 0.1f;
			}
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock( 1, 1, 0x9953564D );
			add( bg );

			super.createChildren();
		}

		@Override
		protected void layout() {
			bg.x = x;
			bg.y = y;

			bg.size( width(), height() );

			super.layout();
		}

		@Override
		protected void onPointerDown() {
			bg.brightness( 1.5f );
			Sample.INSTANCE.play( Assets.Sounds.CLICK, 0.7f, 0.7f, 1.2f );
		}

		protected void onPointerUp() {
			bg.brightness( 1.0f );
		}

		@Override
		protected void onClick() {
			Game.scene().add(new WndInfoItem(item));
		}
	}
}
