/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.BlobImmunity;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceExtractor;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Ankh;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.TownReturnStone;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTownShop;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

/**
 * Outdoor market merchant in Rafdonia.
 * Instead of scattering items across the floor like a dungeon shop, explorers
 * speak with the merchant to choose Buy (opening WndTownShop), Sell, or Buyback.
 */
public class TownShopkeeper extends Shopkeeper {

	private int warnCooldown = 0;

	public ArrayList<Item> stock = new ArrayList<>();
	private boolean stockInitialized = false;
	private int rankUnlockedMask = 0;

	private static final String STOCK = "town_shop_stock";
	private static final String STOCK_INIT = "town_shop_init";
	private static final String RANK_MASK = "town_shop_rank_mask";

	@Override
	protected boolean act() {
		if (warnCooldown > 0) {
			warnCooldown--;
		}
		return super.act();
	}

	@Override
	public String name() {
		return ModLang.t("Rafdonia Merchant", "พ่อค้าเมืองราฟโดเนีย");
	}

	@Override
	public String description() {
		return ModLang.t(
				"A sharp-eyed outdoor market merchant supplying Labyrinth explorers with potions, rations, scrolls, and survival gear. Speak with him to browse his goods or sell dungeon loot.",
				"พ่อค้าตลาดกลางแจ้งตาคมผู้จำหน่ายน้ำยา เสบียง คัมภีร์ และอุปกรณ์เอาชีวิตรอดให้เหล่านักสำรวจเขาวงกต คุยกับเขาเพื่อเลือกซื้อสินค้าหรือขายของที่ขนกลับมาจากเขาวงกต");
	}

	public void ensureStockInitialized() {
		if (!stockInitialized) {
			restockInventory();
		}
	}

	public void restockInventory() {
		stock.clear();
		stockInitialized = true;
		rankUnlockedMask = 0;

		addStock(new PotionOfHealing(), 2);
		addStock(new SmallRation(), 3);
		addStock(new TownReturnStone(), 2);
		addStock(new ScrollOfIdentify(), 3);
		addStock(new ScrollOfRemoveCurse(), 1);
		addStock(new ScrollOfMagicMapping(), 1);
		addStock(new Torch(), 2);
		addStock(new StoneOfAugmentation(), 1);
		addStock(new Ankh(), 1);
		addStock(new EssenceExtractor(), 1);

		syncRankStock();
	}

	public void syncRankStock() {
		GuildProgression.ExplorerRank rank = GuildProgression.rank();
		if (rank.ordinal() >= GuildProgression.ExplorerRank.E.ordinal() && (rankUnlockedMask & 1) == 0) {
			rankUnlockedMask |= 1;
			addStock(new PotionOfHealing(), 1);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.D.ordinal() && (rankUnlockedMask & 2) == 0) {
			rankUnlockedMask |= 2;
			addStock(new PotionOfExperience(), 1);
			addStock(new ScrollOfUpgrade(), 1);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.B.ordinal() && (rankUnlockedMask & 4) == 0) {
			rankUnlockedMask |= 4;
			addStock(new ScrollOfTransmutation(), 1);
		}
		if (rank.ordinal() >= GuildProgression.ExplorerRank.A.ordinal() && (rankUnlockedMask & 8) == 0) {
			rankUnlockedMask |= 8;
			addStock(new PotionOfStrength(), 1);
		}
	}

	private void addStock(Item item, int qty) {
		if (item == null || qty <= 0) return;
		for (Item existing : stock) {
			if (existing.getClass() == item.getClass() && existing.level() == item.level()) {
				existing.quantity(existing.quantity() + qty);
				return;
			}
		}
		item.quantity(qty);
		stock.add(item);
	}

	public int priceFor(Item item) {
		if (item == null) return 0;
		// Compute unit price cleanly even when stock holds quantity > 1
		int savedQty = item.quantity();
		item.quantity(1);
		int price = Shopkeeper.sellPrice(item);
		item.quantity(savedQty);
		return Math.max(1, price);
	}

	public boolean buyItem(Item stockedItem) {
		if (stockedItem == null || !stock.contains(stockedItem) || stockedItem.quantity() <= 0) {
			return false;
		}
		int price = priceFor(stockedItem);
		if (Dungeon.gold < price) {
			GLog.w(ModLang.t("You don't have enough gold!", "คุณมีทองไม่พอ!"));
			return false;
		}

		Item bought = Reflection.newInstance(stockedItem.getClass());
		if (bought == null) {
			return false;
		}
		bought.quantity(1);
		bought.identify(false);

		Dungeon.gold -= price;
		Sample.INSTANCE.play(Assets.Sounds.GOLD);

		if (stockedItem.quantity() > 1) {
			stockedItem.quantity(stockedItem.quantity() - 1);
		} else {
			stock.remove(stockedItem);
		}

		if (!bought.doPickUp(Dungeon.hero)) {
			Dungeon.level.drop(bought, Dungeon.hero.pos).sprite.drop();
		}

		GLog.p(ModLang.t(
				"Purchased " + Messages.titleCase(bought.name()) + " for " + price + " Gold.",
				"ซื้อ " + Messages.titleCase(bought.name()) + " ในราคา " + price + " ทองเรียบร้อยแล้ว"));
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		if (sprite != null) {
			sprite.turnTo(pos, Dungeon.hero.pos);
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				openMainMenu();
			}
		});
		return true;
	}

	public void openMainMenu() {
		ensureStockInitialized();
		syncRankStock();

		GuildProgression.ExplorerRank rank = GuildProgression.rank();
		int discPct = Math.round(rank.townDiscount * 100f);
		String greetingEn = "Welcome to Rafdonia's Open-Air Market! What can I help you with today?\n\n"
				+ "Gold: _" + Dungeon.gold + "g_"
				+ (discPct > 0 ? "  (Explorer Rank " + rank.code + ": -" + discPct + "% discount)" : "");
		String greetingTh = "ยินดีต้อนรับสู่ตลาดกลางแจ้งเมืองราฟโดเนีย! วันนี้ต้องการซื้อเสบียงหรือขายของดีล่ะ?\n\n"
				+ "ทองที่มี: _" + Dungeon.gold + "g_"
				+ (discPct > 0 ? "  (ส่วนลดแรงก์ " + rank.code + ": -" + discPct + "%)" : "");

		final boolean hasBuyback = !buybackItems.isEmpty();
		ArrayList<String> opts = new ArrayList<>();
		opts.add(ModLang.t("Buy Goods (" + stock.size() + " items)", "ซื้อสินค้า (" + stock.size() + " รายการ)"));
		opts.add(ModLang.t("Sell Loot", "ขายของจากกระเป๋า"));
		if (hasBuyback) {
			opts.add(ModLang.t("Buyback Sold Items (" + buybackItems.size() + ")", "ซื้อคืนสินค้าที่เพิ่งขาย (" + buybackItems.size() + ")"));
		}
		opts.add(ModLang.t("Talk", "พูดคุย"));
		opts.add(ModLang.t("Leave", "ออก"));

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndOptions(
				sprite(),
				name(),
				ModLang.t(greetingEn, greetingTh),
				opts.toArray(new String[0])
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					GameScene.show(new WndTownShop(TownShopkeeper.this));
				} else if (index == 1) {
					sell();
				} else if (hasBuyback && index == 2) {
					openBuybackMenu();
				} else if ((!hasBuyback && index == 2) || (hasBuyback && index == 3)) {
					GameScene.show(new WndTitledMessage(sprite(), name(), chatText()));
				}
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	private void openBuybackMenu() {
		if (buybackItems.isEmpty()) {
			openMainMenu();
			return;
		}
		int maxLen = PixelScene.landscape() ? 32 : 26;
		String[] options = new String[buybackItems.size() + 1];
		for (int i = 0; i < buybackItems.size(); i++) {
			Item item = buybackItems.get(i);
			String label = Messages.titleCase(item.title()) + " (" + item.value() + "g)";
			if (label.length() > maxLen) {
				label = label.substring(0, maxLen - 3) + "...";
			}
			options[i] = label;
		}
		options[buybackItems.size()] = ModLang.t("Back", "กลับ");

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndOptions(
				sprite(),
				ModLang.t("Buyback Items", "ซื้อคืนสินค้าที่ขายไป"),
				ModLang.t("Select an item you recently sold to buy it back at the exact same price.",
						"เลือกสินค้าที่เพิ่งขายไปเพื่อซื้อกลับคืนในราคาเดิม"),
				options
		) {
			@Override
			protected boolean enabled(int index) {
				if (index < buybackItems.size()) {
					return Dungeon.gold >= buybackItems.get(index).value();
				}
				return true;
			}

			@Override
			protected boolean hasIcon(int index) {
				return index < buybackItems.size();
			}

			@Override
			protected Image getIcon(int index) {
				if (index < buybackItems.size()) {
					return new ItemSprite(buybackItems.get(index));
				}
				return null;
			}

			@Override
			protected void onSelect(int index) {
				if (index < buybackItems.size()) {
					Item returned = buybackItems.remove(index);
					Dungeon.gold -= returned.value();
					Statistics.goldCollected -= returned.value();
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					if (returned instanceof MissileWeapon && returned.isUpgradable()) {
						Buff.affect(Dungeon.hero, MissileWeapon.UpgradedSetTracker.class)
								.levelThresholds.put(((MissileWeapon) returned).setID, returned.level());
					}
					if (!returned.doPickUp(Dungeon.hero)) {
						Dungeon.level.drop(returned, Dungeon.hero.pos).sprite.drop();
					}
					GLog.i(ModLang.t("Bought back " + Messages.titleCase(returned.title()) + ".",
							"ซื้อคืน " + Messages.titleCase(returned.title()) + " เรียบร้อยแล้ว"));
					openBuybackMenu();
				} else {
					openMainMenu();
				}
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	@Override
	public void processHarm() {
		if (!Dungeon.level.heroFOV[pos]) {
			return;
		}
		if (warnCooldown <= 0) {
			warnCooldown = 5;
			yell(ModLang.t("Hey! No brawling in Rafdonia's market!", "เฮ้ย! ห้ามทะเลาะวิวาทในตลาดราฟโดเนียนะ!"));
		}

		// Cleanse harmful gas/fire around the market stall without fleeing
		Actor.add(new Actor() {
			{
				actPriority = VFX_PRIO;
			}

			@Override
			protected boolean act() {
				ArrayList<Blob> blobs = new ArrayList<>();
				for (Class c : new BlobImmunity().immunities()) {
					Blob b = Dungeon.level.blobs.get(c);
					if (b != null && b.volume > 0) {
						blobs.add(b);
					}
				}
				if (!blobs.isEmpty()) {
					PathFinder.buildDistanceMap(pos, BArray.not(Dungeon.level.solid, null), 4);
					for (int i = 0; i < Dungeon.level.length(); i++) {
						if (PathFinder.distance[i] < Integer.MAX_VALUE) {
							boolean affected = false;
							for (Blob blob : blobs) {
								if (blob.cur[i] > 0) {
									blob.clear(i);
									affected = true;
								}
							}
							if (affected && Dungeon.level.heroFOV[i]) {
								CellEmitter.get(i).burst(Speck.factory(Speck.DISCOVER), 2);
							}
						}
					}
				}
				Actor.remove(this);
				return true;
			}
		});
	}

	@Override
	public String chatText() {
		return ModLang.t(
				"Every coin spent on potions and rations is a coin that keeps you breathing in the Labyrinth.\n\n"
						+ "Just talk to me anytime to browse my catalog or sell spare loot you haul back from the depths!",
				"ทุกเหรียญที่จ่ายไปกับน้ำยาและเสบียงคือเหรียญที่ช่วยให้คุณรอดกลับมาหายใจจากเขาวงกตได้\n\n"
						+ "แวะมาคุยกับข้าได้ตลอดเลย จะเลือกซื้อเสบียงจากรายการหรือขายของที่ขนกลับมาก็ยินดีต้อนรับ!");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STOCK_INIT, stockInitialized);
		bundle.put(RANK_MASK, rankUnlockedMask);
		bundle.put(STOCK, stock);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stockInitialized = bundle.getBoolean(STOCK_INIT);
		rankUnlockedMask = bundle.getInt(RANK_MASK);
		stock.clear();
		if (bundle.contains(STOCK)) {
			for (Bundlable b : bundle.getCollection(STOCK)) {
				if (b instanceof Item) {
					stock.add((Item) b);
				}
			}
		}
	}
}
