/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;

public class WndScrollableOptions extends Window {

	protected static final int WIDTH_P = 120;
	protected static final int WIDTH_L = 144;
	protected static final int MARGIN = 2;
	protected static final int BUTTON_HEIGHT = 18;

	public WndScrollableOptions(Image icon, String title, String message, String... options) {
		super();

		RectF safeInsets = PixelScene.getWindowSafeInsets();
		int safeW = (int)(PixelScene.uiCamera.width - safeInsets.left - safeInsets.right) - chrome.marginHor() - 6;
		int safeH = (int)(PixelScene.uiCamera.height - safeInsets.top - safeInsets.bottom) - chrome.marginVer() - 10;

		int width = Math.min(PixelScene.landscape() ? WIDTH_L : WIDTH_P, Math.max(104, safeW));

		float pos = 0;
		if (title != null) {
			IconTitle tfTitle = new IconTitle(icon, title);
			tfTitle.setRect(0, pos, width, 0);
			add(tfTitle);
			pos = tfTitle.bottom() + 2 * MARGIN;
		}

		RenderedTextBlock tfMessage = PixelScene.renderTextBlock(6);
		tfMessage.text(message, width);
		tfMessage.setPos(0, pos);
		add(tfMessage);

		float listTop = tfMessage.bottom() + 2 * MARGIN;
		float buttonsHeight = options.length > 0 ? options.length * (BUTTON_HEIGHT + MARGIN) - MARGIN : 0;
		int maxWindowHeight = Math.max(96, safeH);
		float availableHeight = Math.max(BUTTON_HEIGHT * 2, maxWindowHeight - listTop);

		if (buttonsHeight <= availableHeight) {
			float curY = listTop;
			for (int i = 0; i < options.length; i++) {
				final int index = i;
				RedButton btn = new RedButton(options[i]) {
					@Override
					protected void onClick() {
						hide();
						onSelect(index);
					}
				};
				btn.multiline = true;
				btn.setRect(0, curY, width, BUTTON_HEIGHT);
				btn.enable(enabled(i));
				add(btn);
				curY += BUTTON_HEIGHT + MARGIN;
			}
			resize(width, (int) Math.ceil(listTop + buttonsHeight));
		} else {
			int finalHeight = (int) Math.ceil(listTop + availableHeight);
			resize(width, finalHeight);

			Component content = new Component();
			final ArrayList<RedButton> buttons = new ArrayList<>();
			final boolean[] enabledFlags = new boolean[options.length];
			float curY = 0;
			for (int i = 0; i < options.length; i++) {
				enabledFlags[i] = enabled(i);
				RedButton btn = new RedButton(options[i]) {
					@Override
					protected void createChildren() {
						super.createChildren();
						hotArea.active = false;
						hotArea.blockLevel = com.watabou.noosa.PointerArea.NEVER_BLOCK;
					}
				};
				btn.multiline = true;
				btn.setRect(0, curY, width - 4, BUTTON_HEIGHT);
				btn.enable(enabledFlags[i]);
				content.add(btn);
				buttons.add(btn);
				curY += BUTTON_HEIGHT + MARGIN;
			}
			content.setSize(width, Math.max(0, curY - MARGIN));

			ScrollPane pane = new ScrollPane(content) {
				@Override
				public void onClick(float x, float y) {
					for (int i = 0; i < buttons.size(); i++) {
						RedButton btn = buttons.get(i);
						if (enabledFlags[i] && btn.inside(x, y)) {
							Sample.INSTANCE.play(Assets.Sounds.CLICK);
							hide();
							onSelect(i);
							return;
						}
					}
				}
			};
			add(pane);
			pane.setRect(0, listTop, width, availableHeight);
		}
	}

	protected boolean enabled(int index) {
		return true;
	}

	protected void onSelect(int index) {
	}
}
