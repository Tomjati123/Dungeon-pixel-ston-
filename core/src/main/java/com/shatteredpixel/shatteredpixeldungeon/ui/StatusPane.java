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
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.effects.CircleArc;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndKeyBindings;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Camera;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.ColorMath;
import com.watabou.utils.GameMath;

public class StatusPane extends Component {

	private NinePatch bg;
	private Image avatar;
	private Button heroInfo;
	public static float talentBlink;
	private float warning;

	public static final float FLASH_RATE = (float)(Math.PI*1.5f); //1.5 blinks per second

	private int lastTier = 0;

	private Image shieldHP;
	private Image hp;
	private Image Dot; //a visual darkening over HP and shield that shows total incoming DOT
	private BitmapText hpText;
	private Button heroInfoOnBar;

	private Image exp;
	private BitmapText expText;

	private int lastLvl = -1;

	private BitmapText level;

	private BuffIndicator buffs;
	private Compass compass;

	private BusyIndicator busy;
	private CircleArc counter;

	private boolean large;
	private boolean remixedMobile;

	// Remixed-style full-width mobile top bar visuals
	private ColorBlock remixedBarBg;
	private ColorBlock remixedBarTopLine;
	private ColorBlock remixedBarBotLine;
	private ColorBlock remixedBarBotShadow;
	private PointerArea remixedBarBlocker;
	private NinePatch remixedAvatarFrame;
	private ColorBlock remixedAvatarInner;
	private NinePatch remixedLvlFrame;
	private ColorBlock remixedLvlInner;

	private ColorBlock remixedHpBorder;
	private ColorBlock remixedHpBg;
	private ColorBlock remixedShieldFill;
	private ColorBlock remixedHpFill;
	private ColorBlock remixedHpHi;
	private ColorBlock remixedDotFill;
	private BitmapText hpTextShadow;

	private ColorBlock remixedExpBorder;
	private ColorBlock remixedExpBg;
	private ColorBlock remixedExpFill;
	private ColorBlock remixedExpHi;
	private BitmapText expTextShadow;

	private float remixedHpBarW = 50f;
	private float remixedExpBarW = 47f;

	//potentially extends the hero portrait space to avoid some cutouts
	public static float heroPaneExtraWidth = 0;
	private NinePatch heroPaneCutout;
	//potentially shrinks and/or repositions the hp bar to avoid some cutouts
	public static int hpBarMaxWidth = 50;
	private Image hpCutout;
	//potentially adjusts the row(s) of the the buff indicator to avoid some cutouts
	public static float[] buffBarRowMaxWidths;
	public static float[] buffBarRowAdjusts;

	public StatusPane( boolean large ){
		super();

		String asset = Assets.Interfaces.STATUS;

		this.large = large;
		this.remixedMobile = !large && SPDSettings.mobileMode();

		if (remixedMobile) {
			remixedBarBg = new ColorBlock(1, 1, 0xF0181A17);
			add(remixedBarBg);
			remixedBarTopLine = new ColorBlock(1, 1, 0xFF8C9284);
			add(remixedBarTopLine);
			remixedBarBotLine = new ColorBlock(1, 1, 0xFF6B7064);
			add(remixedBarBotLine);
			remixedBarBotShadow = new ColorBlock(1, 1, 0xFF0E100E);
			add(remixedBarBotShadow);
			remixedBarBlocker = new PointerArea(0, 0, 1, 1);
			add(remixedBarBlocker);

			remixedAvatarFrame = Chrome.get(Chrome.Type.GREY_BUTTON);
			add(remixedAvatarFrame);
			remixedAvatarInner = new ColorBlock(1, 1, 0xFF33372F);
			add(remixedAvatarInner);

			remixedHpBorder = new ColorBlock(1, 1, 0xFF0D0E0D);
			add(remixedHpBorder);
			remixedHpBg = new ColorBlock(1, 1, 0xFF2B1515);
			add(remixedHpBg);
			remixedShieldFill = new ColorBlock(1, 1, 0xFF55A8EE);
			add(remixedShieldFill);
			remixedHpFill = new ColorBlock(1, 1, 0xFFD93636);
			add(remixedHpFill);
			remixedHpHi = new ColorBlock(1, 1, 0xFFFF7272);
			add(remixedHpHi);
			remixedDotFill = new ColorBlock(1, 1, 0x66000000);
			add(remixedDotFill);

			remixedExpBorder = new ColorBlock(1, 1, 0xFF0D0E0D);
			add(remixedExpBorder);
			remixedExpBg = new ColorBlock(1, 1, 0xFF142233);
			add(remixedExpBg);
			remixedExpFill = new ColorBlock(1, 1, 0xFF3385D6);
			add(remixedExpFill);
			remixedExpHi = new ColorBlock(1, 1, 0xFF70BAFF);
			add(remixedExpHi);
		}

		if (large)  bg = new NinePatch( asset, 0, 64, 41, 39, 33, 0, 4, 0 );
		else        bg = new NinePatch( asset, 0,  0, 82, 38, 32, 0, 5, 0 );
		bg.visible = !remixedMobile;
		add( bg );

		heroPaneCutout = new NinePatch(asset, 0, 0, 5, 36, 4, 0, 0, 0);
		heroPaneCutout.visible = false;
		add(heroPaneCutout);

		hpCutout = new Image(asset, 90, 0, 12, 9);
		hpCutout.visible = false;
		add(hpCutout);

		heroInfo = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				if (remixedMobile && remixedAvatarFrame != null) {
					remixedAvatarFrame.brightness(1.25f);
				} else {
					bg.brightness(1.2f);
					heroPaneCutout.brightness(1.2f);
				}
			}

			@Override
			protected void onPointerUp() {
				if (remixedMobile && remixedAvatarFrame != null) {
					remixedAvatarFrame.resetColor();
				} else {
					bg.resetColor();
					heroPaneCutout.resetColor();
				}
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
			
			@Override
			public GameAction keyAction() {
				return SPDAction.HERO_INFO;
			}

			@Override
			protected String hoverText() {
				return Messages.titleCase(Messages.get(WndKeyBindings.class, "hero_info"));
			}
		};
		add(heroInfo);

		avatar = HeroSprite.avatar( Dungeon.hero );
		add( avatar );

		talentBlink = 0;

		compass = new Compass( Statistics.amuletObtained ? Dungeon.level.entrance() : Dungeon.level.exit() );
		add( compass );

		if (large)  shieldHP = new Image(asset, 0, 112, 128, 9);
		else        shieldHP = new Image(asset, 0, 44, 50, 4);
		shieldHP.visible = !remixedMobile;
		add(shieldHP);

		if (large)  hp = new Image(asset, 0, 103, 128, 9);
		else        hp = new Image(asset, 0, 40, 50, 4);
		hp.visible = !remixedMobile;
		add( hp );

		if (large)  Dot = new Image(asset, 0, 103, 128, 9);
		else        Dot = new Image(asset, 0, 40, 50, 4);
		Dot.hardlight(0, 0, 0);
		Dot.alpha(0.25f);
		Dot.visible = !remixedMobile;
		add( Dot );

		if (remixedMobile) {
			hpTextShadow = new BitmapText(PixelScene.pixelFont);
			hpTextShadow.hardlight(0x101010);
			add(hpTextShadow);
		}

		hpText = new BitmapText(PixelScene.pixelFont);
		hpText.alpha(remixedMobile ? 1f : 0.6f);
		add(hpText);

		heroInfoOnBar = new Button(){
			@Override
			protected void onPointerDown() {
				Sample.INSTANCE.play( Assets.Sounds.CLICK );
				if (remixedMobile && remixedAvatarFrame != null) {
					remixedAvatarFrame.brightness(1.25f);
				} else {
					bg.brightness(1.2f);
					heroPaneCutout.brightness(1.2f);
				}
			}

			@Override
			protected void onPointerUp() {
				if (remixedMobile && remixedAvatarFrame != null) {
					remixedAvatarFrame.resetColor();
				} else {
					bg.resetColor();
					heroPaneCutout.resetColor();
				}
			}

			@Override
			protected void onClick () {
				Camera.main.panTo( Dungeon.hero.sprite.center(), 5f );
				GameScene.show( new WndHero() );
			}
		};
		add(heroInfoOnBar);

		if (large)  exp = new Image(asset, 0, 121, 128, 7);
		else        exp = new Image(asset, 0, 48, 17, 4);
		exp.visible = !remixedMobile;
		add( exp );

		if (remixedMobile) {
			expTextShadow = new BitmapText(PixelScene.pixelFont);
			expTextShadow.hardlight(0x101010);
			add(expTextShadow);
		}

		expText = new BitmapText(PixelScene.pixelFont);
		expText.hardlight( remixedMobile ? 0xFFFFFF : 0xFFFFAA );
		expText.alpha(remixedMobile ? 1f : 0.6f);
		add(expText);

		if (remixedMobile) {
			remixedLvlFrame = Chrome.get(Chrome.Type.GREY_BUTTON);
			add(remixedLvlFrame);
			remixedLvlInner = new ColorBlock(1, 1, 0xFF282C25);
			add(remixedLvlInner);
		}

		level = new BitmapText( PixelScene.pixelFont);
		level.hardlight( 0xFFFFAA );
		add( level );

		buffs = new BuffIndicator( Dungeon.hero, large );
		add( buffs );

		busy = new BusyIndicator();
		add( busy );

		counter = new CircleArc(18, 4.25f);
		counter.color( 0x808080, true );
		counter.show(this, busy.center(), 0f);
	}

	@Override
	protected void layout() {

		if (remixedMobile) {
			height = 31;

			// Full-width dark top bar strip spanning across the screen
			float barStripH = 19f;
			remixedBarBg.x = x;
			remixedBarBg.y = y;
			remixedBarBg.size(width, barStripH);

			remixedBarTopLine.x = x;
			remixedBarTopLine.y = y;
			remixedBarTopLine.size(width, 1);

			remixedBarBotLine.x = x;
			remixedBarBotLine.y = y + barStripH - 1;
			remixedBarBotLine.size(width, 1);

			remixedBarBotShadow.x = x;
			remixedBarBotShadow.y = y + barStripH;
			remixedBarBotShadow.size(width, 1);

			remixedBarBlocker.x = x;
			remixedBarBlocker.y = y;
			remixedBarBlocker.width = width;
			remixedBarBlocker.height = barStripH;

			// Left Hero Portrait Box (28x28)
			float avatarBoxSize = 28f;
			remixedAvatarFrame.x = x;
			remixedAvatarFrame.y = y;
			remixedAvatarFrame.size(avatarBoxSize, avatarBoxSize);

			remixedAvatarInner.x = x + 3;
			remixedAvatarInner.y = y + 3;
			remixedAvatarInner.size(avatarBoxSize - 6, avatarBoxSize - 6);

			avatar.x = x + (avatarBoxSize - avatar.width) / 2f;
			avatar.y = y + (avatarBoxSize - avatar.height) / 2f;
			PixelScene.align(avatar);

			compass.x = avatar.x + avatar.width / 2f - compass.origin.x;
			compass.y = avatar.y + avatar.height / 2f - compass.origin.y;
			PixelScene.align(compass);

			heroInfo.setRect(x, y, avatarBoxSize, avatarBoxSize);

			// Level badge overlapping bottom-right of Hero Portrait Box
			remixedLvlFrame.x = x + 19;
			remixedLvlFrame.y = y + 19;
			remixedLvlFrame.size(12, 12);

			remixedLvlInner.x = x + 21;
			remixedLvlInner.y = y + 21;
			remixedLvlInner.size(8, 8);

			// Wide HP (Red) & EXP (Blue) bars beside Hero Portrait
			float barX = x + avatarBoxSize + 1;
			float reservedRight = MenuPane.MOBILE_WIDTH + 34f; // Menu stack + Depth & Key counters
			remixedHpBarW = Math.max(42f, Math.min(76f, width - avatarBoxSize - reservedRight - 4f));
			remixedExpBarW = Math.max(38f, remixedHpBarW - 3f);

			float hpY = y + 2;
			remixedHpBorder.x = barX;
			remixedHpBorder.y = hpY;
			remixedHpBorder.size(remixedHpBarW + 2, 8);

			remixedHpBg.x = barX + 1;
			remixedHpBg.y = hpY + 1;
			remixedHpBg.size(remixedHpBarW, 6);

			remixedShieldFill.x = barX + 1;
			remixedShieldFill.y = hpY + 1;
			remixedShieldFill.size(remixedHpBarW, 6);

			remixedHpFill.x = barX + 1;
			remixedHpFill.y = hpY + 1;
			remixedHpFill.size(remixedHpBarW, 6);

			remixedHpHi.x = barX + 1;
			remixedHpHi.y = hpY + 1;
			remixedHpHi.size(remixedHpBarW, 1);

			remixedDotFill.x = barX + 1;
			remixedDotFill.y = hpY + 1;
			remixedDotFill.size(0, 6);

			hpText.scale.set(PixelScene.align(0.75f));
			hpText.x = barX + 3;
			hpText.y = hpY + 1.5f;
			PixelScene.align(hpText);

			hpTextShadow.scale.set(hpText.scale.x);
			hpTextShadow.x = hpText.x + 0.5f;
			hpTextShadow.y = hpText.y + 0.5f;

			float expY = y + 10;
			remixedExpBorder.x = barX;
			remixedExpBorder.y = expY;
			remixedExpBorder.size(remixedExpBarW + 2, 7);

			remixedExpBg.x = barX + 1;
			remixedExpBg.y = expY + 1;
			remixedExpBg.size(remixedExpBarW, 5);

			remixedExpFill.x = barX + 1;
			remixedExpFill.y = expY + 1;
			remixedExpFill.size(remixedExpBarW, 5);

			remixedExpHi.x = barX + 1;
			remixedExpHi.y = expY + 1;
			remixedExpHi.size(remixedExpBarW, 1);

			expText.scale.set(PixelScene.align(0.67f));
			expText.x = barX + 3;
			expText.y = expY + 1.2f;
			PixelScene.align(expText);

			expTextShadow.scale.set(expText.scale.x);
			expTextShadow.x = expText.x + 0.5f;
			expTextShadow.y = expText.y + 0.5f;

			heroInfoOnBar.setRect(barX, y, remixedHpBarW + 2, barStripH);

			if (buffBarRowMaxWidths != null){
				buffs.rowWidthLimits = buffBarRowMaxWidths;
			}
			if (buffBarRowAdjusts != null){
				buffs.rowHeightAdjusts = buffBarRowAdjusts;
			}
			buffs.setRect(x + 33, y + 21, Math.max(55, width - 54), 16);

			busy.x = x + 2;
			busy.y = y + 30;
			counter.point(busy.center());
			return;
		}

		height = large ? 39 : 38;

		float heroPaneWidth = 30 + heroPaneExtraWidth;

		bg.x = x + heroPaneExtraWidth;
		bg.y = y;
		if (large)  bg.size( 160, bg.height ); //HP bars must be 128px wide atm
		else        bg.size(hpBarMaxWidth+32, bg.height ); //default max right is 50px health bar + 32

		avatar.x = bg.x - avatar.width / 2f + 15;
		avatar.y = bg.y - avatar.height / 2f + 16;
		PixelScene.align(avatar);

		heroInfo.setRect( x, y, heroPaneWidth, large ? 40 : 36 );

		compass.x = avatar.x + avatar.width / 2f - compass.origin.x;
		compass.y = avatar.y + avatar.height / 2f - compass.origin.y;
		PixelScene.align(compass);

		if (large) {
			exp.x = x + 30;
			exp.y = y + 30;

			hp.x = shieldHP.x = Dot.x = x + 30;
			hp.y = shieldHP.y = Dot.y = y + 19;

			hpText.x = hp.x + (128 - hpText.width())/2f;
			hpText.y = hp.y + 1;
			PixelScene.align(hpText);

			expText.x = exp.x + (128 - expText.width())/2f;
			expText.y = exp.y;
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y + 19, 130, 20);

			//little extra for 14th buff
			buffs.setRect(x + 31, y, 142, 16);

			busy.x = x + bg.width + 1;
			busy.y = y + bg.height - 9;
		} else {
			exp.x = x+2;
			exp.y = y+30;

			if (heroPaneExtraWidth > 0){
				heroPaneCutout.visible = true;
				heroPaneCutout.x = x;
				heroPaneCutout.y = y;
				heroPaneCutout.size(heroPaneExtraWidth+4, heroPaneCutout.height);
			}

			float hpleft = x + heroPaneWidth;
			if (hpBarMaxWidth < 82){
				//the class variable assumes the left of the bar can't move, but we can inset it 9px
				int hpWidth = (int)hpBarMaxWidth;
				if (hpWidth <= 41){
					hpleft -= 9;
					hpWidth += 9;
					hpCutout.visible = true;
					hpCutout.x = hpleft - 2;
					hpCutout.y = y;
				}
				hp.frame(50-hpWidth, 40, 50, 4);
				shieldHP.frame(50-hpWidth, 44, 50, 4);
			}

			hp.x = shieldHP.x = Dot.x = hpleft;
			hp.y = shieldHP.y = Dot.y = y + 2;

			hpText.scale.set(PixelScene.align(0.5f));
			hpText.x = hp.x + 1;
			hpText.y = hp.y + (hp.height - (hpText.baseLine()+hpText.scale.y))/2f;
			hpText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(hpText);

			expText.scale.set(PixelScene.align(0.5f));
			expText.x = exp.x + 1;
			expText.y = exp.y + (exp.height - (expText.baseLine()+expText.scale.y))/2f;
			expText.y -= 0.001f; //prefer to be slightly higher
			PixelScene.align(expText);

			heroInfoOnBar.setRect(heroInfo.right(), y, 50, 9);

			if (buffBarRowMaxWidths != null){
				buffs.rowWidthLimits = buffBarRowMaxWidths;
			}
			if (buffBarRowAdjusts != null){
				buffs.rowHeightAdjusts = buffBarRowAdjusts;
			}
			buffs.setRect( x + heroPaneWidth + 1, y + 8, 55, 16 );

			busy.x = x + 1;
			busy.y = y + 37;
		}

		counter.point(busy.center());
	}
	
	private static final int[] warningColors = new int[]{0x660000, 0xCC0000, 0x660000};

	private int oldHP = 0;
	private int oldShield = 0;
	private int oldMax = 0;

	@Override
	public void update() {
		super.update();
		
		int health = Dungeon.hero.HP;
		int shield = Dungeon.hero.shielding();
		int incomingDOT = Dungeon.hero.incomingDOT();
		int max = Dungeon.hero.HT;

		if (!Dungeon.hero.isAlive()) {
			avatar.tint(0x000000, 0.5f);
		} else if ((health/(float)max) < 0.334f) {
			warning += Game.elapsed * 5f *(0.4f - (health/(float)max));
			warning %= 1f;
			avatar.tint(ColorMath.interpolate(warning, warningColors), 0.5f );
		} else if (talentBlink > 0.33f){ //stops early so it doesn't end in the middle of a blink
			talentBlink -= Game.elapsed;
			avatar.tint(1, 1, 0, (float)Math.abs(Math.cos(talentBlink*FLASH_RATE))/2f);
		} else {
			avatar.resetColor();
		}

		float healthPercent = health/(float)max;
		float shieldPercent = shield/(float)max;
		float DOTPercent    = incomingDOT/(float)max;

		if (healthPercent + shieldPercent > 1f){
			float excess = healthPercent + shieldPercent;
			healthPercent /= excess;
			shieldPercent /= excess;
			DOTPercent    /= excess;
		}

		if (remixedMobile) {
			float hpW = Math.max(0, remixedHpBarW * healthPercent);
			float shieldW = Math.max(0, remixedHpBarW * (healthPercent + shieldPercent));
			float dotW = Math.max(0, remixedHpBarW * Math.min(DOTPercent, healthPercent + shieldPercent));

			remixedShieldFill.size(shieldW, 6);
			remixedHpFill.size(hpW, 6);
			remixedHpHi.size(hpW, 1);
			remixedDotFill.size(dotW, 6);
			remixedDotFill.x = remixedShieldFill.x + shieldW - dotW;

			if (oldHP != health || oldShield != shield || oldMax != max){
				String txt = shield <= 0 ? (health + "/" + max) : (health + "+" + shield + "/" + max);
				hpText.text(txt);
				hpText.measure();
				hpTextShadow.text(txt);
				hpTextShadow.measure();
				oldHP = health;
				oldShield = shield;
				oldMax = max;
			}

			float expPct = GameMath.gate(0f, Dungeon.hero.exp / (float)Math.max(1, Dungeon.hero.maxExp()), 1f);
			float expW = remixedExpBarW * expPct;
			remixedExpFill.size(expW, 5);
			remixedExpHi.size(expW, 1);

			String expStr = Dungeon.hero.exp + "/" + Dungeon.hero.maxExp();
			expText.text(expStr);
			expText.measure();
			expTextShadow.text(expStr);
			expTextShadow.measure();
		} else {
			hp.scale.x = healthPercent;
			shieldHP.scale.x = healthPercent + shieldPercent;
			Dot.scale.x = Math.min(DOTPercent, shieldHP.scale.x);
			Dot.x = shieldHP.x + shieldHP.width() - Dot.width();

			if (oldHP != health || oldShield != shield || oldMax != max){
				if (shield <= 0) {
					hpText.text(health + "/" + max);
				} else {
					hpText.text(health + "+" + shield + "/" + max);
				}
				oldHP = health;
				oldShield = shield;
				oldMax = max;
			}

			if (large) {
				exp.scale.x = (128 / exp.width) * Dungeon.hero.exp / Dungeon.hero.maxExp();

				hpText.measure();
				hpText.x = hp.x + (128 - hpText.width())/2f;

				expText.text(Dungeon.hero.exp + "/" + Dungeon.hero.maxExp());
				expText.measure();
				expText.x = hp.x + (128 - expText.width())/2f;

			} else {
				exp.scale.x = ((17 + heroPaneExtraWidth) / exp.width) * Dungeon.hero.exp / Dungeon.hero.maxExp();
				expText.text(Dungeon.hero.exp + "/" + Dungeon.hero.maxExp());
			}
		}

		if (Dungeon.hero.lvl != lastLvl) {

			if (lastLvl != -1) {
				showStarParticles();
			}

			lastLvl = Dungeon.hero.lvl;

			if (remixedMobile) {
				level.text( Integer.toString( lastLvl ) );
				level.scale.set(PixelScene.align(lastLvl >= 10 ? 0.85f : 1.0f));
				level.measure();
				level.x = x + 25f - level.width() / 2f;
				level.y = y + 25f - level.baseLine() / 2f;
			} else if (large){
				level.text( "lv. " + lastLvl );
				level.measure();
				level.x = x + (30f - level.width()) / 2f;
				level.y = y + 33f - level.baseLine() / 2f;
			} else {
				level.text( Integer.toString( lastLvl ) );
				level.measure();
				level.x = x + heroPaneExtraWidth + 25.5f - level.width() / 2f;
				level.y = y + 31.0f - level.baseLine() / 2f;
			}
			PixelScene.align(level);
		}

		int tier = Dungeon.hero.tier();
		if (tier != lastTier) {
			lastTier = tier;
			avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
		}

		counter.setSweep((1f - Actor.now()%1f)%1f);
	}

	public void updateAvatar(){
		avatar.copy( HeroSprite.avatar( Dungeon.hero ) );
	}

	public void alpha( float value ){
		value = GameMath.gate(0, value, 1f);
		bg.alpha(value);
		heroPaneCutout.alpha(value);
		hpCutout.alpha(value);
		avatar.alpha(value);
		shieldHP.alpha(value);
		hp.alpha(value);
		hpText.alpha((remixedMobile ? 1f : 0.6f)*value);
		if (hpTextShadow != null) hpTextShadow.alpha(value);
		exp.alpha(value);
		if (expText != null) expText.alpha((remixedMobile ? 1f : 0.6f)*value);
		if (expTextShadow != null) expTextShadow.alpha(value);
		if (remixedBarBg != null) {
			remixedBarBg.alpha(0.94f * value);
			remixedBarTopLine.alpha(value);
			remixedBarBotLine.alpha(value);
			remixedBarBotShadow.alpha(value);
			remixedAvatarFrame.alpha(value);
			remixedAvatarInner.alpha(value);
			remixedLvlFrame.alpha(value);
			remixedLvlInner.alpha(value);
			remixedHpBorder.alpha(value);
			remixedHpBg.alpha(value);
			remixedShieldFill.alpha(value);
			remixedHpFill.alpha(value);
			remixedHpHi.alpha(value);
			remixedDotFill.alpha(0.4f * value);
			remixedExpBorder.alpha(value);
			remixedExpBg.alpha(value);
			remixedExpFill.alpha(value);
			remixedExpHi.alpha(value);
		}
		level.alpha(value);
		compass.alpha(value);
		busy.alpha(value);
		counter.alpha(value);
	}

	public void showStarParticles(){
		Emitter emitter = (Emitter)recycle( Emitter.class );
		emitter.revive();
		emitter.pos( avatar.center() );
		emitter.burst( Speck.factory( Speck.STAR ), 12 );
	}

}
