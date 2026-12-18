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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.essence.SoulVessel;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageGrimoire;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.TalentsPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import com.watabou.input.KeyBindings;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Gizmo;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;
import java.util.Locale;

public class WndHero extends WndTabbed {
	
	private static final int WIDTH		= 120;
	private static final int HEIGHT		= 120;
	
	private StatsTab stats;
	private TalentsTab talents;
	private BuffsTab buffs;
	private EssencesTab essences;

	public static int lastIdx = 0;

	public WndHero() {
		
		super();
		
		resize( WIDTH, HEIGHT );
		
		stats = new StatsTab();
		add( stats );

		talents = new TalentsTab();
		add(talents);
		talents.setRect(0, 0, WIDTH, HEIGHT);

		buffs = new BuffsTab();
		add( buffs );
		buffs.setRect(0, 0, WIDTH, HEIGHT);
		buffs.setupList();

		essences = new EssencesTab();
		add( essences );
		essences.setRect(0, 0, WIDTH, HEIGHT);
		essences.setupList();
		
		add( new IconTab( Icons.get(Icons.RANKINGS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) {
					lastIdx = 0;
					if (!stats.visible) {
						stats.initialize();
					}
				}
				stats.visible = stats.active = selected;
			}
		} );
		add( new IconTab( Icons.get(Icons.TALENT) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 1;
				if (selected) StatusPane.talentBlink = 0;
				talents.visible = talents.active = selected;
			}
		} );
		add( new IconTab( Icons.get(Icons.BUFFS) ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 2;
				buffs.visible = buffs.active = selected;
			}
		} );
		boolean isMage = Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE;
		ItemSprite essenceTabIcon = new ItemSprite( isMage ? ItemSpriteSheet.ARTIFACT_SPELLBOOK : ItemSpriteSheet.ARTIFACT_BEACON );
		essenceTabIcon.glow( new ItemSprite.Glowing( isMage ? 0x44CCFF : 0x9955FF, 0.8f ) );
		add( new IconTab( essenceTabIcon ) {
			protected void select( boolean value ) {
				super.select( value );
				if (selected) lastIdx = 3;
				essences.visible = essences.active = selected;
			}
		} );

		layoutTabs();

		talents.setRect(0, 0, WIDTH, HEIGHT);
		talents.pane.scrollTo(0, talents.pane.content().height() - talents.pane.height());
		talents.layout();

		select( lastIdx );
	}

	@Override
	public boolean onSignal(KeyEvent event) {
		if (event.pressed && KeyBindings.getActionForKey( event ) == SPDAction.HERO_INFO) {
			onBackPressed();
			return true;
		} else {
			return super.onSignal(event);
		}
	}

	@Override
	public void offset(int xOffset, int yOffset) {
		super.offset(xOffset, yOffset);
		talents.layout();
		buffs.layout();
		essences.layout();
	}

	private class StatsTab extends Group {
		
		private static final int GAP = 6;
		
		private float pos;
		
		public StatsTab() {
			initialize();
		}

		public void initialize(){

			for (Gizmo g : members){
				if (g != null) g.destroy();
			}
			clear();
			
			Hero hero = Dungeon.hero;

			IconTitle title = new IconTitle();
			title.icon( HeroSprite.avatar(hero) );
			if (hero.name().equals(hero.className()))
				title.label( Messages.get(this, "title", hero.lvl, hero.className() ).toUpperCase( Locale.ENGLISH ) );
			else
				title.label((hero.name() + "\n" + Messages.get(this, "title", hero.lvl, hero.className())).toUpperCase(Locale.ENGLISH));
			title.color(Window.TITLE_COLOR);
			title.setRect( 0, 0, WIDTH-16, 0 );
			add(title);

			IconButton infoButton = new IconButton(Icons.get(Icons.INFO)){
				@Override
				protected void onClick() {
					super.onClick();
					if (ShatteredPixelDungeon.scene() instanceof GameScene){
						GameScene.show(new WndHeroInfo(hero.heroClass));
					} else {
						ShatteredPixelDungeon.scene().addToFront(new WndHeroInfo(hero.heroClass));
					}
				}

				@Override
				protected String hoverText() {
					return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
				}

			};
			infoButton.setRect(title.right(), 0, 16, 16);
			add(infoButton);

			pos = title.bottom() + 2*GAP;

			int strBonus = hero.STR() - hero.STR;
			if (strBonus > 0)           statSlot( Messages.get(this, "str"), hero.STR + " + " + strBonus );
			else if (strBonus < 0)      statSlot( Messages.get(this, "str"), hero.STR + " - " + -strBonus );
			else                        statSlot( Messages.get(this, "str"), hero.STR() );
			if (hero.shielding() > 0)   statSlot( Messages.get(this, "health"), hero.HP + "+" + hero.shielding() + "/" + hero.HT );
			else                        statSlot( Messages.get(this, "health"), (hero.HP) + "/" + hero.HT );
			statSlot( Messages.get(this, "exp"), hero.exp + "/" + hero.maxExp() );

			pos += GAP;

			statSlot( Messages.get(this, "gold"), Statistics.goldCollected );
			statSlot( Messages.get(this, "depth"), Statistics.deepestFloor );
			if (Dungeon.daily){
				if (!Dungeon.dailyReplay) {
					statSlot(Messages.get(this, "daily_for"), "_" + Dungeon.customSeedText + "_");
				} else {
					statSlot(Messages.get(this, "replay_for"), "_" + Dungeon.customSeedText + "_");
				}
			} else if (!Dungeon.customSeedText.isEmpty()){
				statSlot( Messages.get(this, "custom_seed"), "_" + Dungeon.customSeedText + "_" );
			} else {
				statSlot( Messages.get(this, "dungeon_seed"), DungeonSeed.convertToCode(Dungeon.seed) );
			}

			pos += GAP;
		}

		private void statSlot( String label, String value ) {

			int size = 8;
			RenderedTextBlock txt;
			do {
				txt = PixelScene.renderTextBlock( label, size );
				size--;
			} while (txt.width() >= WIDTH * 0.55f);
			txt.setPos(0, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			add( txt );

			size = 8;
			do {
				txt = PixelScene.renderTextBlock( value, size );
				size--;
			} while (txt.width() >= WIDTH * 0.45f);
			txt.setPos(WIDTH * 0.55f, pos + (6 - txt.height())/2);
			PixelScene.align(txt);
			add( txt );
			
			pos += GAP + txt.height();
		}
		
		private void statSlot( String label, int value ) {
			statSlot( label, Integer.toString( value ) );
		}
		
		public float height() {
			return pos;
		}
	}

	public class TalentsTab extends Component {

		TalentsPane pane;

		@Override
		protected void createChildren() {
			super.createChildren();
			pane = new TalentsPane(TalentButton.Mode.UPGRADE);
			add(pane);
		}

		@Override
		protected void layout() {
			super.layout();
			pane.setRect(x, y, width, height);
		}

	}
	
	private class BuffsTab extends Component {
		
		private static final int GAP = 2;
		
		private float pos;
		private ScrollPane buffList;
		private ArrayList<BuffSlot> slots = new ArrayList<>();

		@Override
		protected void createChildren() {

			super.createChildren();

			buffList = new ScrollPane( new Component() ){
				@Override
				public void onClick( float x, float y ) {
					int size = slots.size();
					for (int i=0; i < size; i++) {
						if (slots.get( i ).onClick( x, y )) {
							break;
						}
					}
				}
			};
			add(buffList);
		}
		
		@Override
		protected void layout() {
			super.layout();
			buffList.setRect(0, 0, width, height);
		}
		
		private void setupList() {
			Component content = buffList.content();
			for (Buff buff : Dungeon.hero.buffs()) {
				if (buff.icon() != BuffIndicator.NONE) {
					BuffSlot slot = new BuffSlot(buff);
					slot.setRect(0, pos, WIDTH, slot.icon.height());
					content.add(slot);
					slots.add(slot);
					pos += GAP + slot.height();
				}
			}
			content.setSize(buffList.width(), pos);
			buffList.setSize(buffList.width(), buffList.height());
		}

		private class BuffSlot extends Component {

			private Buff buff;

			Image icon;
			RenderedTextBlock txt;

			public BuffSlot( Buff buff ){
				super();
				this.buff = buff;

				icon = new BuffIcon(buff, true);
				icon.y = this.y;
				add( icon );

				txt = PixelScene.renderTextBlock( Messages.titleCase(buff.name()), 8 );
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
				add( txt );

			}

			@Override
			protected void layout() {
				super.layout();
				icon.y = this.y;
				txt.maxWidth((int)(width - icon.width()));
				txt.setPos(
						icon.width + GAP,
						this.y + (icon.height - txt.height()) / 2
				);
				PixelScene.align(txt);
			}
			
			protected boolean onClick ( float x, float y ) {
				if (inside( x, y )) {
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					GameScene.show(new WndInfoBuff(buff));
					return true;
				} else {
					return false;
				}
			}
		}
	}

	private class EssencesTab extends Component {

		private static final int GAP = 2;
		private static final int BTN_HEIGHT = 16;

		private float pos;
		private ScrollPane essenceList;
		private ArrayList<EssenceSlot> slots = new ArrayList<>();
		private ArrayList<MageSpellSlot> mageSlots = new ArrayList<>();
		private RedButton btnCodex;
		private RedButton btnSynergies;

		@Override
		protected void createChildren() {
			super.createChildren();

			essenceList = new ScrollPane( new Component() ) {
				@Override
				public void onClick( float x, float y ) {
					for (int i = 0; i < slots.size(); i++) {
						if (slots.get( i ).onClick( x, y )) {
							return;
						}
					}
					for (int i = 0; i < mageSlots.size(); i++) {
						if (mageSlots.get( i ).onClick( x, y )) {
							return;
						}
					}
				}
			};
			add( essenceList );

			final boolean isMage = Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE;

			btnCodex = new RedButton(
					isMage ? ModLang.t( "7 Circles", "7 วงแหวน" ) : ModLang.t( "Codex (26)", "สารานุกรม (26)" ), 6 ) {
				@Override
				protected void onClick() {
					if (isMage) {
						MageGrimoire.showSpellCodex( Dungeon.hero );
					} else {
						SoulVessel.showEssenceCodex( HeroEssences.get( Dungeon.hero ) );
					}
				}
			};
			add( btnCodex );

			btnSynergies = new RedButton(
					isMage ? ModLang.t( "Essences", "สารานุกรมแกน" ) : ModLang.t( "Synergies", "คอมโบ (6)" ), 6 ) {
				@Override
				protected void onClick() {
					if (isMage) {
						SoulVessel.showEssenceCodex( HeroEssences.get( Dungeon.hero ) );
					} else {
						SoulVessel.showSynergyCodex( HeroEssences.get( Dungeon.hero ) );
					}
				}
			};
			add( btnSynergies );
		}

		@Override
		protected void layout() {
			super.layout();
			float listH = Math.max( 20, height - BTN_HEIGHT - GAP );
			essenceList.setRect( 0, 0, width, listH );
			float halfW = (width - GAP) / 2f;
			btnCodex.setRect( 0, listH + GAP, halfW, BTN_HEIGHT );
			btnSynergies.setRect( halfW + GAP, listH + GAP, width - halfW - GAP, BTN_HEIGHT );
		}

		private void setupList() {
			Component content = essenceList.content();
			Hero hero = Dungeon.hero;

			if (hero != null && hero.heroClass == HeroClass.MAGE) {
				setupMageSpells( content, hero );
				return;
			}

			HeroEssences he = HeroEssences.get( hero );

			int used = he.count();
			int max = he.maxSlots( hero );
			int nextLvl = he.nextSlotLevel( hero );

			StringBuilder header = new StringBuilder();
			header.append( ModLang.t( "_Essence Slots:_ " + used + " / " + max, "_สล็อตแกน:_ " + used + " / " + max ) );
			if (nextLvl > 0) {
				header.append( ModLang.t( " (Lv." + nextLvl + " +1)", " (Lv." + nextLvl + " +1)" ) );
			}
			header.append( "\n" );
			header.append( ModLang.t( "Bonuses: ", "โบนัส: " ) ).append( he.totalStatsText() ).append( "\n" );
			header.append( ModLang.t( "Synergies: ", "คอมโบ: " ) ).append( he.activeSynergiesText() );

			RenderedTextBlock summary = PixelScene.renderTextBlock( header.toString(), 6 );
			summary.maxWidth( WIDTH - 2 );
			summary.setPos( 1, 1 );
			content.add( summary );
			pos = summary.bottom() + GAP + 2;

			if (he.list().isEmpty()) {
				RenderedTextBlock empty = PixelScene.renderTextBlock(
						ModLang.t(
								"No Essences absorbed yet.\n\nSlay Labyrinth monsters to drop Essence crystals of any rank, then ABSORB them!\n\nTap 'Codex (26)' below to view all 26 Essences.",
								"ยังไม่ได้ดูดซับแกนใดๆ\n\nสังหารมอนสเตอร์ในเขาวงกตเพื่อหาผลึกแกน (ดูดซับได้ทุกแรงก์) แล้วกดดูดซับ!\n\nกด 'สารานุกรม (26)' ด้านล่างเพื่อดูแกนทั้งหมด 26 ชนิด"
						), 6 );
				empty.maxWidth( WIDTH - 2 );
				empty.setPos( 1, pos );
				content.add( empty );
				pos = empty.bottom() + GAP;
			} else {
				for (EssenceType type : he.list()) {
					EssenceSlot slot = new EssenceSlot( he, type );
					slot.setRect( 0, pos, WIDTH, Math.max( 16, slot.height() ) );
					content.add( slot );
					slots.add( slot );
					pos += GAP + slot.height();
				}
			}

			content.setSize( essenceList.width(), pos );
			essenceList.setSize( essenceList.width(), essenceList.height() );
		}

		private void setupMageSpells( Component content, Hero hero ) {
			MageArcaneSkills skills = MageArcaneSkills.get( hero );
			int unlocked = MageArcaneSkills.unlockedCount( hero );
			int total = MageArcaneSkills.Spell.values().length;

			StringBuilder header = new StringBuilder();
			header.append( ModLang.t(
					"_Arcane Circles:_ " + unlocked + " / " + total + " _(No Essences)_",
					"_วงแหวนเวท:_ " + unlocked + " / " + total + " _(ดูดซับแกนไม่ได้)_" ) );
			header.append( "\n" );
			header.append( ModLang.t( "Passive: ", "ติดตัว: " ) ).append( MageArcaneSkills.passiveSummary( hero ) );

			RenderedTextBlock summary = PixelScene.renderTextBlock( header.toString(), 6 );
			summary.maxWidth( WIDTH - 2 );
			summary.setPos( 1, 1 );
			content.add( summary );
			pos = summary.bottom() + GAP + 2;

			for (MageArcaneSkills.Spell spell : MageArcaneSkills.Spell.values()) {
				MageSpellSlot slot = new MageSpellSlot( hero, skills, spell );
				slot.setRect( 0, pos, WIDTH, Math.max( 16, slot.height() ) );
				content.add( slot );
				mageSlots.add( slot );
				pos += GAP + slot.height();
			}

			content.setSize( essenceList.width(), pos );
			essenceList.setSize( essenceList.width(), essenceList.height() );
		}

		private class MageSpellSlot extends Component {

			private final Hero hero;
			private final MageArcaneSkills.Spell spell;

			ItemSprite icon;
			RenderedTextBlock txt;

			public MageSpellSlot( Hero hero, MageArcaneSkills skills, MageArcaneSkills.Spell spell ) {
				super();
				this.hero = hero;
				this.spell = spell;

				boolean unlocked = spell.isUnlocked( hero );
				int cd = skills != null ? skills.getCooldown( spell ) : 0;

				icon = new ItemSprite( ItemSpriteSheet.ARTIFACT_SPELLBOOK );
				if (unlocked) {
					icon.glow( new ItemSprite.Glowing( cd == 0 ? 0x44CCFF : 0x667799, 0.7f ) );
				} else {
					icon.alpha( 0.45f );
				}
				icon.y = this.y;
				add( icon );

				String tag;
				int color;
				if (!unlocked) {
					tag = "[Lv." + spell.unlockLevel + "] ";
					color = 0x888888;
				} else if (cd > 0) {
					tag = "[CD " + cd + "t] ";
					color = 0xAACCEE;
				} else {
					tag = "[C" + spell.circle + "] ";
					color = 0x66EEFF;
				}

				txt = PixelScene.renderTextBlock( tag + spell.localizedName(), 7 );
				txt.hardlight( color );
				txt.maxWidth( (int) (WIDTH - 18) );
				txt.setPos(
						16 + GAP,
						this.y + Math.max( 0, (16 - txt.height()) / 2f )
				);
				PixelScene.align( txt );
				add( txt );

				height = Math.max( 16, txt.height() + 2 );
			}

			@Override
			protected void layout() {
				super.layout();
				icon.x = this.x + (16 - icon.width()) / 2f;
				icon.y = this.y + (height - icon.height()) / 2f;
				PixelScene.align( icon );
				txt.maxWidth( (int) (width - 18) );
				txt.setPos(
						16 + GAP,
						this.y + (height - txt.height()) / 2f
				);
				PixelScene.align( txt );
			}

			protected boolean onClick( float x, float y ) {
				if (inside( x, y )) {
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					MageGrimoire.showSpellDetail( hero, spell );
					return true;
				}
				return false;
			}
		}

		private class EssenceSlot extends Component {

			private final HeroEssences he;
			private final EssenceType type;

			ItemSprite icon;
			RenderedTextBlock txt;

			public EssenceSlot( HeroEssences he, EssenceType type ) {
				super();
				this.he = he;
				this.type = type;

				icon = new ItemSprite( type.spriteIcon );
				icon.glow( new ItemSprite.Glowing( type.rankColor(), 0.6f ) );
				icon.y = this.y;
				add( icon );

				String label = "[R" + type.rank + "] " + type.localizedName();
				txt = PixelScene.renderTextBlock( label, 7 );
				txt.hardlight( type.rankColor() );
				txt.maxWidth( (int) (WIDTH - 18) );
				txt.setPos(
						16 + GAP,
						this.y + Math.max( 0, (16 - txt.height()) / 2f )
				);
				PixelScene.align( txt );
				add( txt );

				height = Math.max( 16, txt.height() + 2 );
			}

			@Override
			protected void layout() {
				super.layout();
				icon.x = this.x + (16 - icon.width()) / 2f;
				icon.y = this.y + (height - icon.height()) / 2f;
				PixelScene.align( icon );
				txt.maxWidth( (int) (width - 18) );
				txt.setPos(
						16 + GAP,
						this.y + (height - txt.height()) / 2f
				);
				PixelScene.align( txt );
			}

			protected boolean onClick( float x, float y ) {
				if (inside( x, y )) {
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
					SoulVessel.showEssenceDetail( he, type );
					return true;
				}
				return false;
			}
		}
	}
}
