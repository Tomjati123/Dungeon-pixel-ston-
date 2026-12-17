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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItem;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItemType;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.List;

public class TownGuildMaster extends NPC {

	{
		spriteClass = WandmakerSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	private static final int PURIFY_COST = 50;
	private static final int AUCTION_REFRESH_COST = 100;

	private boolean stipendGiven = false;
	private NumberedItemType auctionOffer = null;

	private static final String STIPEND_GIVEN = "stipend_given";
	private static final String AUCTION_OFFER = "auction_offer";

	@Override
	public String name() {
		return "Guild Master";
	}

	@Override
	public String description() {
		return "The seasoned director of the Rafdonia Explorers' Guild. He oversees every adventurer brave enough to step into the Labyrinth Gate, performs Essence Purification rituals, and brokers rare Numbered Items at the Guild Auction.";
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && sprite != null) {
			sprite.turnTo(pos, Dungeon.hero.pos);
		}
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		// Safe in town
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		sprite.turnTo(pos, Dungeon.hero.pos);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (!stipendGiven) {
					GameScene.show(new WndOptions(
							sprite(),
							name(),
							"Welcome to Rafdonia, explorer!\n\n"
									+ "At the heart of our city stands the Labyrinth Gate. "
									+ "Stock up at the Western Market, brew at the Eastern Workshop, or rest at the Southern Inn before descending.\n\n"
									+ "As a registered rookie, the Guild grants you a one-time stipend of 150 Gold.",
							"Accept 150 Gold",
							"Guild Auction (Numbered Items)",
							"Purify / Erase an Essence (" + PURIFY_COST + " Gold)",
							"Reshape Labyrinth (Cycle " + Dungeon.labyrinthCycle + ")",
							"Ask about the Labyrinth"
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0 && !stipendGiven) {
								stipendGiven = true;
								Dungeon.gold += 150;
								Statistics.goldCollected += 150;
								GLog.p("You received 150 Gold from the Explorers' Guild!");
							} else if (index == 1) {
								showAuctionMenu();
							} else if (index == 2) {
								showPurifyMenu();
							} else if (index == 3) {
								showReshapeConfirm();
							} else if (index == 4) {
								showGuide();
							}
						}
					});
				} else {
					GameScene.show(new WndOptions(
							sprite(),
							name(),
							"Welcome back! Currently on _Labyrinth Cycle " + Dungeon.labyrinthCycle + "_. Remember, you can climb back up from Floor 1 or crush a Return Stone to return safely to Rafdonia.",
							"Guild Auction (Numbered Items)",
							"Purify / Erase an Essence (" + PURIFY_COST + " Gold)",
							"Reshape Labyrinth (Cycle " + Dungeon.labyrinthCycle + " -> " + (Dungeon.labyrinthCycle + 1) + ")",
							"Labyrinth & Survival Guide",
							"Leave"
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								showAuctionMenu();
							} else if (index == 1) {
								showPurifyMenu();
							} else if (index == 2) {
								showReshapeConfirm();
							} else if (index == 3) {
								showGuide();
							}
						}
					});
				}
			}
		});
		return true;
	}

	private void ensureValidAuctionOffer(NumberedItemType exclude) {
		if (auctionOffer != null && !NumberedItemType.isSpawned(auctionOffer) && auctionOffer != exclude) {
			return;
		}
		int refDepth = Math.max(1, Statistics.deepestFloor);
		boolean allowMythic = refDepth >= 10;
		NumberedItemType picked = NumberedItemType.rollUnspawnedForDepth(refDepth, allowMythic);
		if (picked == exclude) {
			int maxTier = allowMythic ? 3 : (refDepth >= 6 ? 2 : 1);
			ArrayList<NumberedItemType> pool = NumberedItemType.unspawnedList(maxTier);
			pool.remove(exclude);
			if (!pool.isEmpty()) {
				picked = com.watabou.utils.Random.element(pool);
			}
		}
		auctionOffer = picked;
	}

	private void showAuctionMenu() {
		ensureValidAuctionOffer(null);

		if (auctionOffer == null) {
			GameScene.show(new WndTitledMessage(
					sprite(),
					"Rafdonia Guild Auction",
					"Every single Numbered Item in the realm has already been claimed on this expedition! The auction vault is completely empty."
			));
			return;
		}

		final NumberedItemType offer = auctionOffer;
		StringBuilder body = new StringBuilder();
		body.append("Featured Lot: _").append(offer.fullTitle()).append("_\n");
		body.append("Grade: ").append(offer.tierLabel()).append("\n");
		body.append("Price: _").append(offer.auctionPrice).append(" Gold_\n");
		body.append("(Remaining unclaimed worldwide: ").append(NumberedItemType.remainingCount()).append(" / ")
				.append(NumberedItemType.values().length).append(")\n\n");
		body.append("Effect: ").append(offer.effectDesc);
		if (offer.tradeoffDesc != null) {
			body.append("\nTrade-off: ").append(offer.tradeoffDesc);
		}
		if (offer.hasActiveSkill()) {
			body.append("\nActive - _").append(offer.activeName).append("_ (CD ")
					.append(offer.activeCooldown).append("t): ").append(offer.activeDesc);
		}

		boolean canRefresh = NumberedItemType.remainingCount() > 1;
		CurrencyIndicator.showGold = true;
		GameScene.show(new WndOptions(
				new ItemSprite(new NumberedItem(offer)),
				"Rafdonia Guild Auction",
				body.toString(),
				"Purchase (" + offer.auctionPrice + " Gold)",
				canRefresh ? "Request New Lot (" + AUCTION_REFRESH_COST + " Gold)" : "No Other Lots Available",
				"Leave"
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					if (Dungeon.gold < offer.auctionPrice) {
						GLog.w("You need " + offer.auctionPrice + " Gold to purchase " + offer.fullTitle() + ".");
						return;
					}
					if (NumberedItemType.isSpawned(offer)) {
						GLog.w("That Numbered Item has already been claimed!");
						auctionOffer = null;
						return;
					}
					Dungeon.gold -= offer.auctionPrice;
					NumberedItemType.markSpawned(offer);
					NumberedItem item = new NumberedItem(offer);
					if (!item.doPickUp(Dungeon.hero)) {
						Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
					}
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					Sample.INSTANCE.play(Assets.Sounds.BADGE);
					GLog.p("Purchased " + offer.fullTitle() + " from the Rafdonia Guild Auction! Open your bag to ATTUNE it.");
					auctionOffer = null;
				} else if (index == 1 && canRefresh) {
					if (Dungeon.gold < AUCTION_REFRESH_COST) {
						GLog.w("You need " + AUCTION_REFRESH_COST + " Gold to rotate the auction lot.");
						return;
					}
					Dungeon.gold -= AUCTION_REFRESH_COST;
					auctionOffer = null;
					ensureValidAuctionOffer(offer);
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					showAuctionMenu();
				}
			}

			@Override
			protected boolean enabled(int index) {
				if (index == 0) return Dungeon.gold >= offer.auctionPrice;
				if (index == 1) return canRefresh && Dungeon.gold >= AUCTION_REFRESH_COST;
				return true;
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	private void showPurifyMenu() {
		final HeroEssences he = HeroEssences.get(Dungeon.hero);
		final List<EssenceType> absorbed = he.list();
		if (absorbed.isEmpty()) {
			GameScene.show(new WndTitledMessage(
					sprite(),
					"Essence Purification",
					"Your Soul Vessel has no absorbed Essences to purify.\n\n"
							+ "Slay monsters inside the Labyrinth to obtain Essences, and open your Soul Vessel to inspect them or cast their active skills."
			));
			return;
		}

		String[] options = new String[absorbed.size() + 1];
		for (int i = 0; i < absorbed.size(); i++) {
			EssenceType t = absorbed.get(i);
			options[i] = "Erase [R" + t.rank + "] " + t.displayName + " (" + PURIFY_COST + "g)";
		}
		options[absorbed.size()] = "Cancel";

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndScrollableOptions(
				sprite(),
				"Essence Purification",
				"Select an absorbed Essence to purge from your Soul Vessel (" + he.count() + "/" + he.maxSlots(Dungeon.hero) + " slots used).\n\n"
						+ "Purifying frees up a slot so you can absorb higher-rank Essences from deeper floors.",
				options
		) {
			@Override
			protected void onSelect(int index) {
				if (index < absorbed.size()) {
					if (Dungeon.gold < PURIFY_COST) {
						GLog.w("You need " + PURIFY_COST + " Gold for Essence Purification.");
						return;
					}
					EssenceType target = absorbed.get(index);
					Dungeon.gold -= PURIFY_COST;
					he.purge(Dungeon.hero, target);
					Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.DISCOVER), 10);
					Sample.INSTANCE.play(Assets.Sounds.READ);
					GLog.w("Purified [Rank " + target.rank + "] " + target.displayName
							+ ". Soul Vessel slots: " + he.count() + "/" + he.maxSlots(Dungeon.hero) + ".");
				}
			}

			@Override
			protected boolean enabled(int index) {
				if (index < absorbed.size()) {
					return Dungeon.gold >= PURIFY_COST;
				}
				return true;
			}

			@Override
			public void hide() {
				super.hide();
				CurrencyIndicator.showGold = false;
			}
		});
	}

	private void showReshapeConfirm() {
		GameScene.show(new WndOptions(
				sprite(),
				"Advance Labyrinth Cycle?",
				"Like the turning of the moon, a new Labyrinth Cycle (Cycle " + (Dungeon.labyrinthCycle + 1) + ") will completely reshape Floors 1 to 26 and open brand-new Dimensional Rifts with fresh monsters, bosses, and loot!\n\n"
						+ "_Kept safely:_ Rafdonia Town, your Hero level, gear, Gold, Essences, Numbered Items, and items stored in Town.\n\n"
						+ "_WARNING:_ Any items still lying on the floor inside the Labyrinth (including unclaimed Numbered Items) will be lost forever, and per-run limited drops (Strength/Upgrade) do not reset!",
				"Begin Cycle " + (Dungeon.labyrinthCycle + 1),
				"Cancel"
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					Dungeon.resetLabyrinth();
					auctionOffer = null;
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
					GLog.p("The Labyrinth shifts! Cycle " + Dungeon.labyrinthCycle + " has begun—fresh floors, bosses, Dimensional Rifts, and a new Guild Auction lot await!");
				}
			}
		});
	}

	private void showGuide() {
		GameScene.show(new WndTitledMessage(
				sprite(),
				"Explorers' Guild Briefing",
				"- Center Plaza: Step onto the glowing Labyrinth Gate to descend into Floor 1. Stairs on Floor 1 bring you back here.\n\n"
						+ "- Monster Essences: Slain enemies can crystallize into Rank 9 to Rank 1 Essences (5% normal, 50% elite, 100% boss). Open your Soul Vessel from the quickslot to cast skills.\n\n"
						+ "- Numbered Items: One-of-a-kind relics (No. 0109 to No. 9104). Lower numbers are rarer and stronger! Attune up to 2 at once (3 at Level 15). Find them from bosses, elites, rare drops, or buy one at the Guild Auction.\n\n"
						+ "- West (Market): Buy supplies or sell duplicate Essences & relics.\n"
						+ "- East (Workshop): Brew at the Alchemy Pot or store items safely.\n"
						+ "- South (Inn): Recover full HP and soothe hunger."
		));
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STIPEND_GIVEN, stipendGiven);
		if (auctionOffer != null) {
			bundle.put(AUCTION_OFFER, auctionOffer.name());
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		stipendGiven = bundle.getBoolean(STIPEND_GIVEN);
		auctionOffer = null;
		if (bundle.contains(AUCTION_OFFER)) {
			try {
				auctionOffer = NumberedItemType.valueOf(bundle.getString(AUCTION_OFFER));
			} catch (IllegalArgumentException ignored) {
			}
		}
	}
}
