/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TownShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.PointerArea;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.RectF;

import java.util.ArrayList;

/**
 * 4-column grid-style town shop window for Rafdonia Market (inspired by classic mobile PD grid UI).
 * Shows large tap-friendly item tiles with quantity & gold price tags, and opens an item detail
 * confirmation dialog on tap.
 */
public class WndTownShop extends Window {

	private static final int COLS = 4;
	private static final int SLOT_MARGIN = 1;
	private static final int CLOSE_HEIGHT = 18;
	private static final int NORMAL_BG = 0x9953564D;
	private static final int SPECIAL_BG = 0x996B526E;
	private static final int EMPTY_BG = 0x6640433C;

	private final TownShopkeeper merchant;

	public WndTownShop(final TownShopkeeper merchant) {
		super();
		this.merchant = merchant;
		merchant.ensureStockInitialized();
		merchant.syncRankStock();

		CurrencyIndicator.showGold = true;

		RectF safeInsets = PixelScene.getWindowSafeInsets();
		float safeW = PixelScene.uiCamera.width - safeInsets.left - safeInsets.right;
		float safeH = PixelScene.uiCamera.height - safeInsets.top - safeInsets.bottom;

		int slotSize = PixelScene.landscape() ? 28 : 30;
		int gridWidth = slotSize * COLS + SLOT_MARGIN * (COLS - 1);
		while (slotSize >= 22 && (gridWidth + chrome.marginHor()) > safeW - 6) {
			slotSize--;
			gridWidth = slotSize * COLS + SLOT_MARGIN * (COLS - 1);
		}
		final int width = gridWidth;

		// Centered purple/lavender header ("Select item to buy")
		RenderedTextBlock title = PixelScene.renderTextBlock(
				ModLang.t("Select item to buy", "เลือกสินค้าที่ต้องการซื้อ"), 8);
		title.hardlight(0xDD88FF);
		title.maxWidth(width);
		title.setPos((width - title.width()) / 2f, 1);
		PixelScene.align(title);
		add(title);

		GuildProgression.ExplorerRank rank = GuildProgression.rank();
		int discPct = Math.round(rank.townDiscount * 100f);
		String goldStr = ModLang.t(
				"(You have _" + Dungeon.gold + "g_" + (discPct > 0 ? ", -" + discPct + "%" : "") + ")",
				"(คุณมี _" + Dungeon.gold + "g_" + (discPct > 0 ? ", ลด " + discPct + "%" : "") + ")");
		RenderedTextBlock sub = PixelScene.renderTextBlock(goldStr, 6);
		sub.maxWidth(width);
		sub.setPos((width - sub.width()) / 2f, title.bottom() + 2);
		PixelScene.align(sub);
		add(sub);

		float gridTop = sub.bottom() + 4;
		final ArrayList<Item> stock = merchant.stock;

		if (stock.isEmpty()) {
			RenderedTextBlock emptyMsg = PixelScene.renderTextBlock(6);
			emptyMsg.text(ModLang.t(
					"All goods are sold out for this Cycle! Reshape the Labyrinth at the Explorers' Guild to restock.",
					"สินค้าหมดเกลี้ยงสำหรับรอบนี้แล้ว! ไปรีเซ็ตเขาวงกตที่กิลด์นักสำรวจเพื่อเติมสินค้าใหม่"), width);
			emptyMsg.setPos(0, gridTop + 4);
			add(emptyMsg);

			RedButton btnBack = new RedButton(ModLang.t("Back", "กลับ")) {
				@Override
				protected void onClick() {
					hide();
					merchant.openMainMenu();
				}
			};
			btnBack.setRect(0, emptyMsg.bottom() + 6, width, CLOSE_HEIGHT);
			add(btnBack);
			resize(width, (int) Math.ceil(btnBack.bottom()));
			return;
		}

		int rows = Math.max(4, (int) Math.ceil(stock.size() / (float) COLS));
		int totalCells = rows * COLS;
		float totalGridHeight = rows * slotSize + (rows - 1) * SLOT_MARGIN;

		float maxWinH = Math.max(110, safeH - (PixelScene.landscape() ? 16 : 56) - chrome.marginVer());
		float maxGridH = Math.max(slotSize * 2, maxWinH - gridTop - CLOSE_HEIGHT - 4);
		boolean needsScroll = totalGridHeight > maxGridH;
		float visibleGridH = needsScroll ? maxGridH : totalGridHeight;

		if (!needsScroll) {
			for (int idx = 0; idx < totalCells; idx++) {
				int r = idx / COLS;
				int c = idx % COLS;
				float sx = c * (slotSize + SLOT_MARGIN);
				float sy = gridTop + r * (slotSize + SLOT_MARGIN);
				Item item = idx < stock.size() ? stock.get(idx) : null;
				ShopGridSlot slot = new ShopGridSlot(item, slotSize, false);
				slot.setRect(sx, sy, slotSize, slotSize);
				add(slot);
			}
		} else {
			Component content = new Component();
			final ArrayList<ShopGridSlot> gridSlots = new ArrayList<>();
			for (int idx = 0; idx < totalCells; idx++) {
				int r = idx / COLS;
				int c = idx % COLS;
				float sx = c * (slotSize + SLOT_MARGIN);
				float sy = r * (slotSize + SLOT_MARGIN);
				Item item = idx < stock.size() ? stock.get(idx) : null;
				ShopGridSlot slot = new ShopGridSlot(item, slotSize, true);
				slot.setRect(sx, sy, slotSize, slotSize);
				content.add(slot);
				gridSlots.add(slot);
			}
			content.setSize(width, totalGridHeight);

			ScrollPane pane = new ScrollPane(content) {
				@Override
				public void onClick(float x, float y) {
					for (ShopGridSlot slot : gridSlots) {
						if (slot.item != null && slot.inside(x, y)) {
							Sample.INSTANCE.play(Assets.Sounds.CLICK);
							hide();
							openPurchaseConfirm(slot.item);
							return;
						}
					}
				}
			};
			add(pane);
			pane.setRect(0, gridTop, width, visibleGridH);
		}

		RedButton btnBack = new RedButton(ModLang.t("Back", "กลับ")) {
			@Override
			protected void onClick() {
				hide();
				merchant.openMainMenu();
			}
		};
		btnBack.setRect(0, gridTop + visibleGridH + 3, width, CLOSE_HEIGHT);
		add(btnBack);

		resize(width, (int) Math.ceil(btnBack.bottom()));
	}

	private static boolean isSpecialItem(Item item) {
		return item instanceof ScrollOfUpgrade
				|| item instanceof ScrollOfTransmutation
				|| item instanceof PotionOfStrength
				|| item instanceof PotionOfExperience
				|| item instanceof EssenceExtractor;
	}

	private static String displayName(Item item) {
		if (item instanceof Potion || item instanceof Scroll) {
			return Messages.titleCase(item.trueName());
		}
		return Messages.titleCase(item.name());
	}

	private static String displayInfo(Item item) {
		if (item instanceof Potion || item instanceof Scroll) {
			return Messages.get(item, "desc");
		}
		return item.info();
	}

	private void openPurchaseConfirm(final Item item) {
		final int price = merchant.priceFor(item);
		final boolean affordable = Dungeon.gold >= price;
		String itemTitle = displayName(item);
		String stockInfo = ModLang.t(
				"\n\nIn Stock: _" + item.quantity() + "_   |   Price: _" + price + " Gold_   |   Your Gold: _" + Dungeon.gold + "g_",
				"\n\nคงเหลือในร้าน: _" + item.quantity() + " ชิ้น_   |   ราคา: _" + price + " ทอง_   |   ทองของคุณ: _" + Dungeon.gold + "g_"
		);

		String buyLabel = affordable
				? ModLang.t("Buy 1 (" + price + " Gold)", "ซื้อ 1 ชิ้น (" + price + " ทอง)")
				: ModLang.t("Not Enough Gold (" + price + "g)", "ทองไม่พอ (" + price + "g)");

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndOptions(
				new ItemSprite(item),
				itemTitle,
				displayInfo(item) + stockInfo,
				buyLabel,
				ModLang.t("Back to Shop Grid", "กลับไปหน้าร้านค้า")
		) {
			@Override
			protected boolean enabled(int index) {
				if (index == 0) {
					return affordable && merchant.stock.contains(item) && item.quantity() > 0;
				}
				return true;
			}

			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					merchant.buyItem(item);
				}
				GameScene.show(new WndTownShop(merchant));
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	@Override
	public void hide() {
		super.hide();
		CurrencyIndicator.showGold = false;
	}

	private class ShopGridSlot extends Button {

		final Item item;
		private final boolean inScrollPane;
		private ColorBlock bg;
		private ItemSprite sprite;
		private BitmapText qtyText;
		private BitmapText priceText;

		public ShopGridSlot(Item item, int size, boolean inScrollPane) {
			super();
			this.item = item;
			this.inScrollPane = inScrollPane;
			if (inScrollPane && hotArea != null) {
				hotArea.active = false;
				hotArea.blockLevel = PointerArea.NEVER_BLOCK;
			}
			setupVisuals();
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			bg = new ColorBlock(1, 1, EMPTY_BG);
			add(bg);
		}

		private void setupVisuals() {
			if (item == null) {
				bg.color(EMPTY_BG);
				active = false;
				return;
			}
			bg.color(isSpecialItem(item) ? SPECIAL_BG : NORMAL_BG);

			sprite = new ItemSprite(item);
			add(sprite);

			if (item.quantity() > 1) {
				qtyText = new BitmapText(Integer.toString(item.quantity()), PixelScene.pixelFont);
				qtyText.hardlight(0xFFFFFF);
				qtyText.measure();
				add(qtyText);
			}

			int price = merchant.priceFor(item);
			boolean affordable = Dungeon.gold >= price;
			priceText = new BitmapText(price + "g", PixelScene.pixelFont);
			priceText.hardlight(affordable ? 0xFFFF44 : 0xFF6666);
			priceText.measure();
			add(priceText);
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size(width, height);

			if (sprite != null) {
				sprite.x = x + (width - sprite.width()) / 2f;
				sprite.y = y + (height - sprite.height()) / 2f - 1;
				PixelScene.align(sprite);
			}
			if (qtyText != null) {
				qtyText.x = x + 2;
				qtyText.y = y + 2;
				PixelScene.align(qtyText);
			}
			if (priceText != null) {
				priceText.x = x + width - priceText.width() - 1;
				priceText.y = y + height - priceText.height() - 1;
				PixelScene.align(priceText);
			}
		}

		@Override
		protected void onPointerDown() {
			if (item != null && !inScrollPane) {
				bg.brightness(1.3f);
				Sample.INSTANCE.play(Assets.Sounds.CLICK);
			}
		}

		@Override
		protected void onPointerUp() {
			if (item != null && !inScrollPane) {
				bg.resetColor();
			}
		}

		@Override
		protected void onClick() {
			if (item != null && !inScrollPane) {
				WndTownShop.this.hide();
				openPurchaseConfirm(item);
			}
		}
	}
}
