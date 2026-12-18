/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

public class WndScrollableMessage extends Window {

	private static final int WIDTH_P = 120;
	private static final int WIDTH_L = 180;
	private static final int GAP = 2;

	public WndScrollableMessage(Image icon, String title, String message) {
		super();

		RectF safeInsets = PixelScene.getWindowSafeInsets();
		int safeW = (int)(PixelScene.uiCamera.width - safeInsets.left - safeInsets.right) - chrome.marginHor() - 6;
		int safeH = (int)(PixelScene.uiCamera.height - safeInsets.top - safeInsets.bottom) - chrome.marginVer() - 10;

		int width = Math.min(PixelScene.landscape() ? WIDTH_L : WIDTH_P, Math.max(104, safeW));

		IconTitle titlebar = new IconTitle(icon, title);
		titlebar.setRect(0, 0, width, 0);
		add(titlebar);

		float bodyTop = titlebar.bottom() + 2 * GAP;
		int maxWindowHeight = Math.max(96, safeH);
		float availableHeight = Math.max(60, maxWindowHeight - bodyTop - 2);

		RenderedTextBlock text = PixelScene.renderTextBlock(6);
		text.text(message, width - 4);

		if (text.height() <= availableHeight) {
			text.setPos(0, bodyTop);
			add(text);
			resize(width, (int) Math.ceil(text.bottom()) + 2);
		} else {
			int finalHeight = (int) Math.ceil(bodyTop + availableHeight) + 2;
			resize(width, finalHeight);

			Component content = new Component();
			text.setPos(0, 0);
			content.add(text);
			content.setSize(width, text.bottom() + 2);

			ScrollPane pane = new ScrollPane(content);
			add(pane);
			pane.setRect(0, bodyTop, width, availableHeight);
		}
	}
}
