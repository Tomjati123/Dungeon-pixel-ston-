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

package com.shatteredpixel.shatteredpixeldungeon.ui;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RiftLevel;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndChallenges;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndGame;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndStory;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.DeviceCompat;

public class MenuPane extends Component {

	private Image bg;

	private Image depthIcon;
	private BitmapText depthText;
	private Button depthButton;

	private Image challengeIcon;
	private BitmapText challengeText;
	private Button challengeButton;

	private JournalButton btnJournal;
	private MenuButton btnMenu;

	private Toolbar.PickedUpItem pickedUp;

	private BitmapText version;
	private NinePatch versionOverflowBG;

	private DangerIndicator danger;

	// Remixed mobile top-bar extras (Key count + icon next to depth)
	private boolean remixedMobile;
	private BitmapText mobileKeyCount;
	private Image mobileKeyIcon;
	private Button mobileKeyButton;

	public static final int WIDTH = 31;
	public static final int MOBILE_WIDTH = 18;

	@Override
	protected void createChildren() {
		super.createChildren();

		remixedMobile = SPDSettings.mobileMode() && SPDSettings.interfaceSize() == 0;

		bg = new Image(Assets.Interfaces.MENU, 1, 0, 31, 21);
		bg.visible = !remixedMobile;
		add(bg);

		versionOverflowBG = new NinePatch(bg.texture, 1, 22, 6, 8, 3, 0, 2, 0);
		versionOverflowBG.visible = !remixedMobile;
		add(versionOverflowBG);

		version = new BitmapText( "v" + Game.version , PixelScene.pixelFont);
		version.hardlight( remixedMobile ? 0x999999 : 0xCACFC2 );
		add(version);

		depthIcon = Icons.get(Dungeon.level.feeling);
		add(depthIcon);

		String depthLabel = Dungeon.branch == RiftLevel.BRANCH ? "R" : (Dungeon.depth == 0 ? "T" : Integer.toString( Dungeon.depth ));
		depthText = new BitmapText( depthLabel, PixelScene.pixelFont);
		depthText.hardlight( Dungeon.branch == RiftLevel.BRANCH ? 0xCC66FF : (remixedMobile ? 0xFFFFFF : 0xCACFC2) );
		depthText.measure();
		add( depthText );

		depthButton = new Button(){
			@Override
			protected String hoverText() {
				if (Dungeon.level.feeling != Level.Feeling.NONE){
					return Dungeon.level.feeling.desc();
				} else {
					return null;
				}
			}

			@Override
			protected void onClick() {
				super.onClick();

				if (Dungeon.level.feeling == Level.Feeling.NONE){
					GameScene.show(new WndJournal());
				} else {
					GameScene.show(new WndTitledMessage(Icons.getLarge(Dungeon.level.feeling),
							Messages.titleCase(Dungeon.level.feeling.title()),
							Dungeon.level.feeling.desc()));
				}
			}
		};
		add(depthButton);

		if (remixedMobile) {
			mobileKeyCount = new BitmapText("0", PixelScene.pixelFont);
			mobileKeyCount.hardlight(0xFFFFFF);
			mobileKeyCount.measure();
			add(mobileKeyCount);

			mobileKeyIcon = new ItemSprite(ItemSpriteSheet.IRON_KEY);
			mobileKeyIcon.scale.set(0.7f);
			add(mobileKeyIcon);

			mobileKeyButton = new Button() {
				@Override
				protected void onClick() {
					super.onClick();
					GameScene.show(new WndJournal());
				}
			};
			add(mobileKeyButton);
		}

		if (Challenges.activeChallenges() > 0){
			challengeIcon = Icons.get(Icons.CHAL_COUNT);
			add(challengeIcon);

			challengeText = new BitmapText( Integer.toString( Challenges.activeChallenges() ), PixelScene.pixelFont);
			challengeText.hardlight( 0xCACFC2 );
			challengeText.measure();
			add( challengeText );

			challengeButton = new Button(){
				@Override
				protected void onClick() {
					GameScene.show(new WndChallenges(Dungeon.challenges, false));
				}

				@Override
				protected String hoverText() {
					return Messages.get(WndChallenges.class, "title");
				}
			};
			add(challengeButton);
		}

		btnJournal = new JournalButton(remixedMobile);
		add( btnJournal );

		btnMenu = new MenuButton(remixedMobile);
		add( btnMenu );

		if (remixedMobile) {
			updateKeys();
		}

		danger = new DangerIndicator();
		add( danger );

		add( pickedUp = new Toolbar.PickedUpItem());
	}

	@Override
	protected void layout() {
		super.layout();

		if (remixedMobile) {
			// Stacked red Menu & Journal buttons on far right (Remixed Dungeon mobile style)
			btnMenu.setRect(x, y, MOBILE_WIDTH, 15);
			btnJournal.setRect(x, y + 15, MOBILE_WIDTH, 15);

			// Tiny version label cleanly tucked right below the right button stack
			version.scale.set(PixelScene.align(0.5f));
			version.measure();
			version.x = x + MOBILE_WIDTH - version.width() - 1;
			version.y = btnJournal.bottom() + 1;
			PixelScene.align(version);
			versionOverflowBG.visible = false;

			// Key counter + icon sitting cleanly to the left of btnMenu inside the top bar
			float rightEdge = x - 2;
			mobileKeyIcon.x = rightEdge - mobileKeyIcon.width();
			mobileKeyIcon.y = y + (18 - mobileKeyIcon.height()) / 2f;
			PixelScene.align(mobileKeyIcon);

			mobileKeyCount.scale.set(PixelScene.align(0.85f));
			mobileKeyCount.measure();
			mobileKeyCount.x = mobileKeyIcon.x - mobileKeyCount.width() - 1;
			mobileKeyCount.y = y + (18 - mobileKeyCount.height()) / 2f + 0.5f;
			PixelScene.align(mobileKeyCount);

			mobileKeyButton.setRect(mobileKeyCount.x - 1, y, rightEdge - mobileKeyCount.x + 2, 18);

			// Floor depth + stairs icon immediately to the left of keys inside the top bar
			float depthRight = mobileKeyCount.x - 3;
			depthIcon.x = depthRight - depthIcon.width();
			depthIcon.y = y + (18 - depthIcon.height()) / 2f;
			PixelScene.align(depthIcon);

			depthText.scale.set(PixelScene.align(0.85f));
			depthText.measure();
			depthText.x = depthIcon.x - depthText.width() - 1;
			depthText.y = y + (18 - depthText.height()) / 2f + 0.5f;
			PixelScene.align(depthText);

			depthButton.setRect(depthText.x - 1, y, depthRight - depthText.x + 2, 18);

			if (challengeIcon != null) {
				challengeIcon.x = x - 12;
				challengeIcon.y = y + 20;
				PixelScene.align(challengeIcon);

				challengeText.scale.set(PixelScene.align(0.67f));
				challengeText.x = challengeIcon.x + (challengeIcon.width() - challengeText.width()) / 2f;
				challengeText.y = challengeIcon.y + challengeIcon.height();
				PixelScene.align(challengeText);

				challengeButton.setRect(challengeIcon.x - 1, challengeIcon.y - 1, challengeIcon.width() + 2, challengeIcon.height() + challengeText.height() + 2);
			}

			danger.setPos(x + MOBILE_WIDTH - danger.width(), version.y + version.height() + 2);
			danger.setSize(camera.width - danger.width(), danger.height());
			return;
		}

		bg.x = x;
		bg.y = y;

		version.scale.set(PixelScene.align(0.5f));
		version.measure();

		float rightMargin = DeviceCompat.isDesktop() ? 1 : 8;
		if (DeviceCompat.isDebug()) rightMargin = 1; //don't care about hiding 'indev'
		float overFlow = version.width()-(bg.width()-4-rightMargin);
		if (overFlow >= 1){
			version.x = x + 2 - overFlow;
			versionOverflowBG.size(overFlow+3, 8);
			versionOverflowBG.x = version.x-3;
			versionOverflowBG.y = y;
		} else {
			version.x = x + 3;
			versionOverflowBG.visible = false;
		}
		version.y = y + 3 - (version.baseLine()*version.scale.y)/2f;
		version.y -= .001f;
		PixelScene.align(version);

		btnMenu.setPos( x + WIDTH - btnMenu.width(), y );

		btnJournal.setPos( btnMenu.left() - btnJournal.width() + 2, y );

		depthIcon.x = btnJournal.left() - 7 + (7 - depthIcon.width())/2f - 0.1f;
		depthIcon.y = y+8;
		PixelScene.align(depthIcon);

		depthText.scale.set(PixelScene.align(0.67f));
		depthText.x = depthIcon.x + (depthIcon.width() - depthText.width())/2f;
		depthText.y = depthIcon.y + depthIcon.height();
		PixelScene.align(depthText);

		depthButton.setRect(depthIcon.x, depthIcon.y, depthIcon.width(), depthIcon.height() + depthText.height());

		if (challengeIcon != null){
			challengeIcon.x = btnJournal.left() - 14 + (7 - challengeIcon.width())/2f - 0.1f;
			challengeIcon.y = depthIcon.y;
			PixelScene.align(challengeIcon);

			challengeText.scale.set(PixelScene.align(0.67f));
			challengeText.x = challengeIcon.x + (challengeIcon.width() - challengeText.width())/2f;
			challengeText.y = challengeIcon.y + challengeIcon.height();
			PixelScene.align(challengeText);

			challengeButton.setRect(challengeIcon.x, challengeIcon.y, challengeIcon.width(), challengeIcon.height() + challengeText.height());
		}

		danger.setPos( x + WIDTH - danger.width(), y + bg.height + 1 );
		danger.setSize( camera.width - danger.width(), danger.height());
	}

	public void pickup(Item item, int cell) {
		pickedUp.reset( item,
				cell,
				btnJournal.centerX(),
				btnJournal.centerY());
	}

	public void flashForPage( Document doc, String page ){
		btnJournal.flashingDoc = doc;
		btnJournal.flashingPage = page;
	}

	public void updateKeys(){
		btnJournal.updateKeyDisplay();
		if (remixedMobile && mobileKeyCount != null) {
			int count = btnJournal.keyCount();
			mobileKeyCount.text(Integer.toString(count));
			mobileKeyCount.measure();
			if (mobileKeyIcon != null) {
				mobileKeyCount.x = mobileKeyIcon.x - mobileKeyCount.width() - 1;
				PixelScene.align(mobileKeyCount);
			}
		}
	}

	private static class JournalButton extends Button {

		private Image bg;
		private NinePatch mobileBg;
		private Image journalIcon;
		private KeyDisplay keyIcon;
		private boolean remixed;

		private Document flashingDoc = null;
		private String flashingPage = null;

		public JournalButton(boolean remixed) {
			super();
			this.remixed = remixed;
			if (remixed) {
				bg.visible = false;
				mobileBg = Chrome.get(Chrome.Type.RED_BUTTON);
				addToBack(mobileBg);
				width = MOBILE_WIDTH;
				height = 15;
			} else {
				width = bg.width + 4;
				height = bg.height + 10;
			}
		}

		public int keyCount() {
			return keyIcon != null ? keyIcon.keyCount() : 0;
		}

		@Override
		public GameAction keyAction() {
			return SPDAction.JOURNAL;
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			bg = new Image( Assets.Interfaces.MENU_BTN, 2, 2, 13, 11 );
			add( bg );

			journalIcon = new Image( Assets.Interfaces.MENU_BTN, 31, 0, 11, 6);
			add( journalIcon );

			keyIcon = new KeyDisplay();
			add(keyIcon);
			updateKeyDisplay();
		}

		@Override
		protected void layout() {
			super.layout();

			if (remixed && mobileBg != null) {
				mobileBg.x = x;
				mobileBg.y = y;
				mobileBg.size(width, height);

				journalIcon.x = x + (width - journalIcon.width()) / 2f;
				journalIcon.y = y + (height - journalIcon.height()) / 2f;
				PixelScene.align(journalIcon);

				keyIcon.visible = false;
				journalIcon.visible = true;
				return;
			}

			bg.x = x + 2;
			bg.y = y + 8;

			journalIcon.x = bg.x + (bg.width() - journalIcon.width())/2f;
			journalIcon.y = bg.y + (bg.height() - journalIcon.height())/2f;
			PixelScene.align(journalIcon);

			keyIcon.x = bg.x + 1;
			keyIcon.y = bg.y + 1;
			keyIcon.width = bg.width - 2;
			keyIcon.height = bg.height - 2;
			PixelScene.align(keyIcon);
		}

		private float time;

		@Override
		public void update() {
			super.update();

			if (flashingPage != null){
				journalIcon.am = (float)Math.abs(Math.cos( StatusPane.FLASH_RATE * (time += Game.elapsed) ));
				keyIcon.am = journalIcon.am;
				if (remixed && mobileBg != null) {
					mobileBg.brightness(0.5f + journalIcon.am);
				} else {
					bg.brightness(0.5f + journalIcon.am);
				}
				if (time >= Math.PI/StatusPane.FLASH_RATE) {
					time = 0;
				}
			}
		}

		public void updateKeyDisplay() {
			keyIcon.updateKeys();
			if (remixed) {
				keyIcon.visible = false;
				journalIcon.visible = true;
				if (mobileBg != null) mobileBg.resetColor();
				return;
			}
			keyIcon.visible = keyIcon.keyCount() > 0;
			journalIcon.visible = !keyIcon.visible;
			if (keyIcon.keyCount() > 0) {
				bg.brightness(.8f - (Math.min(6, keyIcon.keyCount()) / 20f));
			} else {
				bg.resetColor();
			}
		}

		@Override
		protected void onPointerDown() {
			if (remixed && mobileBg != null) {
				mobileBg.brightness( 1.5f );
			} else {
				bg.brightness( 1.5f );
			}
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			if (remixed && mobileBg != null) {
				mobileBg.resetColor();
				return;
			}
			if (keyIcon.keyCount() > 0) {
				bg.brightness(.8f - (Math.min(6, keyIcon.keyCount()) / 20f));
			} else {
				bg.resetColor();
			}
		}

		@Override
		protected void onClick() {
			time = 0;
			keyIcon.am = journalIcon.am = 1;
			if (flashingPage != null){
				if (flashingDoc == Document.ALCHEMY_GUIDE){
					WndJournal.last_index = 2;
					GameScene.show( new WndJournal() );
				} else if (flashingDoc.pageNames().contains(flashingPage)){
					if (flashingDoc == Document.ADVENTURERS_GUIDE){
						WndJournal.last_index = 1;
					} else if (flashingDoc.isLoreDoc()){
						WndJournal.last_index = 3;
						WndJournal.CatalogTab.currentItemIdx = 3;
					}
					GameScene.show( new WndStory( flashingDoc.pageSprite(flashingPage),
							flashingDoc.pageTitle(flashingPage),
							flashingDoc.pageBody(flashingPage) ){
						@Override
						public void hide() {
							super.hide();
							if (SPDSettings.intro()){
								GameScene.endIntro();
							}
						}
					});
					flashingDoc.readPage(flashingPage);
				} else {
					GameScene.show( new WndJournal() );
				}
				flashingPage = null;
			} else {
				GameScene.show( new WndJournal() );
			}
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "journal"));
		}
	}

	private static class MenuButton extends Button {

		private Image image;
		private NinePatch mobileBg;
		private com.watabou.noosa.ColorBlock bar1, bar2, bar3;
		private boolean remixed;

		public MenuButton(boolean remixed) {
			super();
			this.remixed = remixed;
			if (remixed) {
				image.visible = false;
				mobileBg = Chrome.get(Chrome.Type.RED_BUTTON);
				addToBack(mobileBg);
				bar1 = new com.watabou.noosa.ColorBlock(9, 1.5f, 0xFFFFFFFF);
				bar2 = new com.watabou.noosa.ColorBlock(9, 1.5f, 0xFFFFFFFF);
				bar3 = new com.watabou.noosa.ColorBlock(9, 1.5f, 0xFFFFFFFF);
				add(bar1);
				add(bar2);
				add(bar3);
				width = MOBILE_WIDTH;
				height = 15;
			} else {
				width = image.width + 4;
				height = image.height + 10;
			}
		}

		@Override
		protected void createChildren() {
			super.createChildren();

			image = new Image( Assets.Interfaces.MENU_BTN, 17, 2, 12, 11 );
			add( image );
		}

		@Override
		protected void layout() {
			super.layout();

			if (remixed && mobileBg != null) {
				mobileBg.x = x;
				mobileBg.y = y;
				mobileBg.size(width, height);

				float bx = x + (width - 9f) / 2f;
				float cy = y + height / 2f;
				bar1.x = bar2.x = bar3.x = bx;
				bar1.y = cy - 3.5f;
				bar2.y = cy - 0.75f;
				bar3.y = cy + 2f;
				return;
			}

			image.x = x + 2;
			image.y = y + 8;
		}

		@Override
		protected void onPointerDown() {
			if (remixed && mobileBg != null) {
				mobileBg.brightness( 1.5f );
			} else {
				image.brightness( 1.5f );
			}
			Sample.INSTANCE.play( Assets.Sounds.CLICK );
		}

		@Override
		protected void onPointerUp() {
			if (remixed && mobileBg != null) {
				mobileBg.resetColor();
			} else {
				image.resetColor();
			}
		}

		@Override
		protected void onClick() {
			GameScene.show( new WndGame() );
		}

		@Override
		public GameAction keyAction() {
			return GameAction.BACK;
		}

		@Override
		protected String hoverText() {
			return Messages.titleCase(Messages.get(WndKeyBindings.class, "menu"));
		}
	}
}
