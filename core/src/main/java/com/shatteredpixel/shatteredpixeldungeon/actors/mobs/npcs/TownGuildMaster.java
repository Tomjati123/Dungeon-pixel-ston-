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
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItem;
import com.shatteredpixel.shatteredpixeldungeon.numbered.NumberedItemType;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WandmakerSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableMessage;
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
	private static final int BOUNTY_REROLL_COST = 30;

	private boolean stipendGiven = false;
	private NumberedItemType auctionOffer = null;
	private ArrayList<GuildProgression.BountyOffer> cachedBounties = null;

	private static final String STIPEND_GIVEN = "stipend_given";
	private static final String AUCTION_OFFER = "auction_offer";

	@Override
	public String name() {
		return ModLang.t("Guild Master", "หัวหน้ากิลด์นักสำรวจ");
	}

	@Override
	public String description() {
		return ModLang.t(
				"The seasoned director of the Rafdonia Explorers' Guild. He oversees every adventurer brave enough to step into the Labyrinth Gate, performs Essence Purification rituals, and brokers rare Numbered Items at the Guild Auction.",
				"ผู้อำนวยการผู้คร่ำหวอดแห่งกิลด์นักสำรวจราฟโดเนีย คอยดูแลนักผจญภัยที่กล้าก้าวเข้าประตูเขาวงกต มอบภารกิจกิลด์ ทำพิธีชำระล้างเอสเซนส์ และจัดการประมูลนัมเบอร์ไอเทมหายาก");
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
				final int purifyCost = GuildProgression.discountedPrice(PURIFY_COST);
				GuildProgression.ExplorerRank rank = GuildProgression.rank();
				String bountyBtn = GuildProgression.isBountyComplete()
						? ModLang.t("Guild Bounty Board [CLAIM REWARD!]", "กระดานภารกิจกิลด์ [รับรางวัล!]")
						: ModLang.t("Guild Bounty Board & Rank (" + rank.code + ")", "กระดานภารกิจและแรงก์ (" + rank.code + ")");

				if (!stipendGiven) {
					GameScene.show(new WndScrollableOptions(
							sprite(),
							name() + ModLang.t(" (Rank " + rank.code + ")", " (แรงก์ " + rank.code + ")"),
							ModLang.t(
									"Welcome to Rafdonia, explorer!\n\n"
											+ "At the heart of our city stands the Labyrinth Gate. "
											+ "Stock up at the Western Market, brew at the Eastern Workshop, or rest at the Southern Inn before descending.\n\n"
											+ "As a registered rookie, the Guild grants you a one-time stipend of 150 Gold.",
									"ยินดีต้อนรับสู่เมืองราฟโดเนีย นักสำรวจ!\n\n"
											+ "ใจกลางเมืองคือประตูเขาวงกต แวะซื้อเสบียงที่ตลาดทิศตะวันตก ปรุงยาที่โรงแปรธาตุทิศตะวันออก หรือพักผ่อนที่โรงเตี๊ยมทิศใต้ก่อนออกเดินทางได้\n\n"
											+ "ในฐานะนักสำรวจมือใหม่ กิลด์ขอมอบเงินตั้งตัวให้ 150 ทอง (รับได้ครั้งเดียว)"),
							ModLang.t("Accept 150 Gold", "รับเงินตั้งตัว 150 ทอง"),
							bountyBtn,
							ModLang.t("Guild Auction (Numbered Items)", "ตลาดประมูลกิลด์ (นัมเบอร์ไอเทม)"),
							ModLang.t("Purify / Erase an Essence (" + purifyCost + " Gold)", "ชำระล้าง / ลบเอสเซนส์ (" + purifyCost + " ทอง)"),
							ModLang.t("Reshape Labyrinth (Cycle " + Dungeon.labyrinthCycle + ")", "รีเซ็ตเขาวงกต (รอบ " + Dungeon.labyrinthCycle + ")"),
							ModLang.t("Ask about the Labyrinth", "สอบถามเกี่ยวกับเขาวงกต")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0 && !stipendGiven) {
								stipendGiven = true;
								Dungeon.gold += 150;
								Statistics.goldCollected += 150;
								GLog.p(ModLang.t(
										"You received 150 Gold from the Explorers' Guild!",
										"คุณได้รับเงินตั้งตัว 150 ทองจากกิลด์นักสำรวจ!"));
							} else if (index == 1) {
								showBountyMenu();
							} else if (index == 2) {
								showAuctionMenu();
							} else if (index == 3) {
								showPurifyMenu();
							} else if (index == 4) {
								showReshapeConfirm();
							} else if (index == 5) {
								showGuide();
							}
						}
					});
				} else {
					String header = ModLang.t(
							"Welcome back, _Rank " + rank.code + " (" + rank.title + ")_! "
									+ "Cycle _" + Dungeon.labyrinthCycle + "_ "
									+ "(Foes " + Math.round(Dungeon.cycleStatModifier() * 100) + "%, Rewards "
									+ Math.round(Dungeon.cycleRewardModifier() * 100) + "%).",
							"ยินดีต้อนรับกลับ _แรงก์ " + rank.code + " (" + rank.titleTh + ")_! "
									+ "เขาวงกตรอบ _" + Dungeon.labyrinthCycle + "_ "
									+ "(ศัตรู " + Math.round(Dungeon.cycleStatModifier() * 100) + "%, รางวัล "
									+ Math.round(Dungeon.cycleRewardModifier() * 100) + "%)");
					if (GuildProgression.hasActiveBounty()) {
						header += ModLang.t("\n\nActive Contract: ", "\n\nภารกิจที่รับไว้: ") + GuildProgression.activeBountySummary();
					}
					GameScene.show(new WndScrollableOptions(
							sprite(),
							name(),
							header,
							bountyBtn,
							ModLang.t("Guild Auction (Numbered Items)", "ตลาดประมูลกิลด์ (นัมเบอร์ไอเทม)"),
							ModLang.t("Purify / Erase an Essence (" + purifyCost + " Gold)", "ชำระล้าง / ลบเอสเซนส์ (" + purifyCost + " ทอง)"),
							ModLang.t(
									"Reshape Labyrinth (Cycle " + Dungeon.labyrinthCycle + " -> " + (Dungeon.labyrinthCycle + 1) + ")",
									"รีเซ็ตเขาวงกต (รอบ " + Dungeon.labyrinthCycle + " -> " + (Dungeon.labyrinthCycle + 1) + ")"),
							ModLang.t("Labyrinth & Survival Guide", "คู่มือเอาชีวิตรอดในเขาวงกต"),
							ModLang.t("Leave", "ออก")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								showBountyMenu();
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
				}
			}
		});
		return true;
	}

	private void showBountyMenu() {
		GuildProgression.ExplorerRank rank = GuildProgression.rank();
		GuildProgression.ExplorerRank next = rank.next();
		StringBuilder header = new StringBuilder();
		header.append(ModLang.t("Explorer Rank: _", "แรงก์นักสำรวจ: _"))
				.append(rank.code).append(" (").append(rank.displayTitle()).append(")_\n");
		header.append(ModLang.t("Reputation: _", "ชื่อเสียงกิลด์: _")).append(GuildProgression.reputation()).append("_");
		if (next != null) {
			header.append(" / ").append(next.minRep)
					.append(ModLang.t(" (next: Rank " + next.code + ")", " (ถัดไป: แรงก์ " + next.code + ")"));
		} else {
			header.append(ModLang.t(" (MAX RANK)", " (แรงก์สูงสุด)"));
		}
		header.append(ModLang.t("  |  Bounties Done: ", "  |  สำเร็จแล้ว: ")).append(GuildProgression.bountiesCompleted()).append("\n");
		header.append(ModLang.t("Perk: ", "สิทธิพิเศษ: ")).append(rank.displayPerk()).append("\n\n");

		if (GuildProgression.isBountyComplete()) {
			header.append(ModLang.t("Active Contract:\n", "ภารกิจที่รับไว้:\n")).append(GuildProgression.activeBountySummary());
			GameScene.show(new WndScrollableOptions(
					sprite(),
					ModLang.t("Explorers' Guild Bounty Board", "กระดานภารกิจกิลด์นักสำรวจ"),
					header.toString(),
					ModLang.t("Claim Bounty Reward!", "รับรางวัลภารกิจ!"),
					ModLang.t("View All Rank Perks (F -> S)", "ดูสิทธิพิเศษทุกแรงก์ (F -> S)"),
					ModLang.t("Leave", "ออก")
			) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						if (GuildProgression.claimBounty(Dungeon.hero)) {
							cachedBounties = null;
							showBountyMenu();
						}
					} else if (index == 1) {
						showRankPerks();
					}
				}
			});
			return;
		}

		if (GuildProgression.hasActiveBounty()) {
			header.append(ModLang.t("Active Contract:\n", "ภารกิจที่รับไว้:\n")).append(GuildProgression.activeBountySummary());
			GameScene.show(new WndScrollableOptions(
					sprite(),
					ModLang.t("Explorers' Guild Bounty Board", "กระดานภารกิจกิลด์นักสำรวจ"),
					header.toString(),
					ModLang.t("View All Rank Perks (F -> S)", "ดูสิทธิพิเศษทุกแรงก์ (F -> S)"),
					ModLang.t("Abandon Current Contract", "ยกเลิกภารกิจปัจจุบัน"),
					ModLang.t("Leave", "ออก")
			) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) {
						showRankPerks();
					} else if (index == 1) {
						GuildProgression.clearActiveBounty();
						cachedBounties = null;
						GLog.w(ModLang.t("Abandoned your active Guild Bounty.", "ยกเลิกภารกิจกิลด์ปัจจุบันแล้ว"));
						showBountyMenu();
					}
				}
			});
			return;
		}

		if (cachedBounties == null || cachedBounties.isEmpty()) {
			cachedBounties = GuildProgression.generateOffers();
		}
		final ArrayList<GuildProgression.BountyOffer> offers = cachedBounties;
		header.append(ModLang.t(
				"Choose a Guild Contract to undertake on your next expedition:\n",
				"เลือกภารกิจกิลด์เพื่อนำไปทำในการสำรวจรอบถัดไป:\n"));
		for (int i = 0; i < offers.size(); i++) {
			GuildProgression.BountyOffer o = offers.get(i);
			header.append("\n").append(i + 1).append(". _").append(o.type.displayTitle()).append("_: ")
					.append(o.objectiveText())
					.append(" -> ").append(o.goldReward).append("g, +").append(o.repReward).append(" Rep")
					.append(o.bonusSupply ? ModLang.t(" + Supply", " + เสบียง") : "");
		}

		final int rerollCost = GuildProgression.discountedPrice(BOUNTY_REROLL_COST);
		ArrayList<String> buttons = new ArrayList<>();
		for (GuildProgression.BountyOffer o : offers) {
			buttons.add(ModLang.t("Accept: ", "รับ: ") + o.buttonLabel());
		}
		buttons.add(ModLang.t("Refresh Board (" + rerollCost + " Gold)", "สุ่มภารกิจใหม่ (" + rerollCost + " ทอง)"));
		buttons.add(ModLang.t("View All Rank Perks (F -> S)", "ดูสิทธิพิเศษทุกแรงก์ (F -> S)"));
		buttons.add(ModLang.t("Leave", "ออก"));

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndScrollableOptions(
				sprite(),
				ModLang.t("Explorers' Guild Bounty Board", "กระดานภารกิจกิลด์นักสำรวจ"),
				header.toString(),
				buttons.toArray(new String[0])
		) {
			@Override
			protected void onSelect(int index) {
				if (index < offers.size()) {
					GuildProgression.BountyOffer chosen = offers.get(index);
					GuildProgression.acceptBounty(chosen);
					cachedBounties = null;
					Sample.INSTANCE.play(Assets.Sounds.READ);
					GLog.p(ModLang.t("Accepted Guild Contract: ", "รับภารกิจกิลด์แล้ว: ") + chosen.objectiveText() + "!");
				} else if (index == offers.size()) {
					if (Dungeon.gold < rerollCost) {
						GLog.w(ModLang.t(
								"You need " + rerollCost + " Gold to refresh the bounty board.",
								"คุณต้องใช้ " + rerollCost + " ทองเพื่อสุ่มภารกิจใหม่"));
						return;
					}
					Dungeon.gold -= rerollCost;
					cachedBounties = GuildProgression.generateOffers();
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					showBountyMenu();
				} else if (index == offers.size() + 1) {
					showRankPerks();
				}
			}

			@Override
			protected boolean enabled(int index) {
				if (index == offers.size()) {
					return Dungeon.gold >= rerollCost;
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

	private void showRankPerks() {
		GuildProgression.ExplorerRank cur = GuildProgression.rank();
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"Earn Reputation by completing Guild Bounties, clearing Dimensional Rifts (+15), slaying Bosses (+25), and advancing Labyrinth Cycles (+20).\n\n",
				"สะสมชื่อเสียงกิลด์ได้จากการทำภารกิจกิลด์ เคลียร์รอยแยกมิติ (+15) ปราบบอส (+25) และขึ้นรอบเขาวงกตใหม่ (+20)\n\n"));
		for (GuildProgression.ExplorerRank r : GuildProgression.ExplorerRank.values()) {
			boolean reached = cur.ordinal() >= r.ordinal();
			sb.append(reached ? ModLang.t("_[UNLOCKED] ", "_[ปลดล็อกแล้ว] ") : "[")
					.append(ModLang.t("Rank ", "แรงก์ ")).append(r.code).append(" - ").append(r.displayTitle())
					.append(" (").append(r.minRep).append(" Rep)")
					.append(reached ? "_\n" : "]\n");
			sb.append(r.displayPerk()).append("\n\n");
		}
		GameScene.show(new WndScrollableMessage(
				sprite(),
				ModLang.t("Explorer Rank Perks", "สิทธิพิเศษแรงก์นักสำรวจ"),
				sb.toString().trim()
		));
	}

	private void ensureValidAuctionOffer(NumberedItemType exclude) {
		if (auctionOffer != null && !NumberedItemType.isSpawned(auctionOffer) && auctionOffer != exclude) {
			return;
		}
		int refDepth = Math.max(1, Statistics.deepestFloor);
		boolean allowMythic = refDepth >= 10
				|| (GuildProgression.rank().ordinal() >= GuildProgression.ExplorerRank.C.ordinal() && refDepth >= 6);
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
					ModLang.t("Rafdonia Guild Auction", "ตลาดประมูลกิลด์ราฟโดเนีย"),
					ModLang.t(
							"Every single Numbered Item in the realm has already been claimed on this expedition! The auction vault is completely empty.",
							"นัมเบอร์ไอเทมทุกชิ้นในดินแดนถูกครอบครองไปหมดแล้วในรอบการเล่นนี้! คลังประมูลว่างเปล่าแล้ว")
			));
			return;
		}

		final NumberedItemType offer = auctionOffer;
		final int refreshCost = GuildProgression.rank().auctionRefreshCost;
		StringBuilder body = new StringBuilder();
		body.append(ModLang.t("Featured Lot: _", "สินค้าประมูลรอบนี้: _")).append(offer.fullTitle()).append("_\n");
		body.append(ModLang.t("Grade: ", "ระดับ: ")).append(offer.tierLabel()).append("\n");
		body.append(ModLang.t("Price: _", "ราคา: _")).append(offer.auctionPrice).append(ModLang.t(" Gold_\n", " ทอง_\n"));
		body.append(ModLang.t("(Remaining unclaimed worldwide: ", "(คงเหลือที่ยังไม่ออกในโลกนี้: "))
				.append(NumberedItemType.remainingCount()).append(" / ")
				.append(NumberedItemType.values().length).append(")\n\n");
		body.append(ModLang.t("Effect: ", "ความสามารถ: ")).append(offer.localizedEffect());
		if (offer.tradeoffDesc != null) {
			body.append(ModLang.t("\nTrade-off: ", "\nผลข้างเคียง: ")).append(offer.localizedTradeoff());
		}
		if (offer.hasActiveSkill()) {
			body.append(ModLang.t("\nActive - _", "\nสกิลกดใช้ - _")).append(offer.localizedActiveName())
					.append(" (CD ").append(offer.activeCooldown).append("t)_: ").append(offer.localizedActiveDesc());
		}

		boolean canRefresh = NumberedItemType.remainingCount() > 1;
		CurrencyIndicator.showGold = true;
		GameScene.show(new WndOptions(
				new ItemSprite(new NumberedItem(offer)),
				ModLang.t("Rafdonia Guild Auction", "ตลาดประมูลกิลด์ราฟโดเนีย"),
				body.toString(),
				ModLang.t("Purchase (" + offer.auctionPrice + " Gold)", "ซื้อ (" + offer.auctionPrice + " ทอง)"),
				canRefresh
						? ModLang.t("Request New Lot (" + refreshCost + " Gold)", "สุ่มล็อตประมูลใหม่ (" + refreshCost + " ทอง)")
						: ModLang.t("No Other Lots Available", "ไม่มีล็อตอื่นเหลือแล้ว"),
				ModLang.t("Leave", "ออก")
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					if (Dungeon.gold < offer.auctionPrice) {
						GLog.w(ModLang.t(
								"You need " + offer.auctionPrice + " Gold to purchase " + offer.fullTitle() + ".",
								"คุณต้องใช้ " + offer.auctionPrice + " ทองเพื่อซื้อ " + offer.fullTitle()));
						return;
					}
					if (NumberedItemType.isSpawned(offer)) {
						GLog.w(ModLang.t("That Numbered Item has already been claimed!", "นัมเบอร์ไอเทมชิ้นนั้นถูกครอบครองไปแล้ว!"));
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
					GLog.p(ModLang.t(
							"Purchased " + offer.fullTitle() + " from the Rafdonia Guild Auction! Open your bag to ATTUNE it.",
							"ซื้อ " + offer.fullTitle() + " จากตลาดประมูลกิลด์แล้ว! เปิดกระเป๋าเพื่อกดเชื่อมพลังใช้งาน"));
					auctionOffer = null;
				} else if (index == 1 && canRefresh) {
					if (Dungeon.gold < refreshCost) {
						GLog.w(ModLang.t(
								"You need " + refreshCost + " Gold to rotate the auction lot.",
								"คุณต้องใช้ " + refreshCost + " ทองเพื่อสุ่มล็อตประมูลใหม่"));
						return;
					}
					Dungeon.gold -= refreshCost;
					auctionOffer = null;
					ensureValidAuctionOffer(offer);
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
					showAuctionMenu();
				}
			}

			@Override
			protected boolean enabled(int index) {
				if (index == 0) return Dungeon.gold >= offer.auctionPrice;
				if (index == 1) return canRefresh && Dungeon.gold >= refreshCost;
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
		if (!HeroEssences.canAbsorbEssences(Dungeon.hero)) {
			GameScene.show(new WndMessage(ModLang.t(
					"Mages cannot absorb Monster Essences because their arcane circuits reject monster souls, so there is nothing to purify.\n\n"
							+ "Instead, channel your Arcane Grimoire to learn and cast Mage spells across 3 magic branches!",
					"จอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้เนื่องจากวงจรเวทปฏิเสธวิญญาณมอนสเตอร์ จึงไม่มีแกนให้ชำระล้าง\n\n"
							+ "จงใช้คัมภีร์วงแหวนเวทเพื่อเรียนรู้และร่ายเวทมนตร์ทั้ง 3 สายแทน!")));
			return;
		}
		final HeroEssences he = HeroEssences.get(Dungeon.hero);
		final List<EssenceType> absorbed = he.list();
		if (absorbed.isEmpty()) {
			GameScene.show(new WndTitledMessage(
					sprite(),
					ModLang.t("Essence Purification", "พิธีชำระล้างเอสเซนส์"),
					ModLang.t(
							"Your Soul Vessel has no absorbed Essences to purify.\n\n"
									+ "Slay monsters inside the Labyrinth to obtain Essences, and open your Soul Vessel to inspect them or cast their active skills.",
							"ภาชนะวิญญาณของคุณยังไม่มีเอสเซนส์ให้ชำระล้าง\n\n"
									+ "สังหารมอนสเตอร์ในเขาวงกตเพื่อรับเอสเซนส์ แล้วเปิดภาชนะวิญญาณเพื่อดูข้อมูลหรือกดใช้สกิล")
			));
			return;
		}

		final int purifyCost = GuildProgression.discountedPrice(PURIFY_COST);
		String[] options = new String[absorbed.size() + 1];
		for (int i = 0; i < absorbed.size(); i++) {
			EssenceType t = absorbed.get(i);
			options[i] = ModLang.t(
					"Erase [R" + t.rank + "] " + t.displayName + " (" + purifyCost + "g)",
					"ลบ [R" + t.rank + "] " + t.localizedName() + " (" + purifyCost + "g)");
		}
		options[absorbed.size()] = ModLang.t("Cancel", "ยกเลิก");

		CurrencyIndicator.showGold = true;
		GameScene.show(new WndScrollableOptions(
				sprite(),
				ModLang.t("Essence Purification", "พิธีชำระล้างเอสเซนส์"),
				ModLang.t(
						"Select an absorbed Essence to _permanently erase_ from your Soul Vessel (" + he.count() + "/" + he.maxSlots(Dungeon.hero) + " slots used).\n\n"
								+ "Purifying destroys the Essence cheaply. To _keep the Essence as a crystal item_, visit the Essence Extraction Altar in the Eastern Workshop (500g) or use a portable Essence Extractor.",
						"เลือกเอสเซนส์ที่ต้องการ_ลบออกถาวร_จากภาชนะวิญญาณ (ใช้ไป " + he.count() + "/" + he.maxSlots(Dungeon.hero) + " สล็อต)\n\n"
								+ "การชำระล้างราคาถูกแต่จะทำลายแกนทิ้ง หากต้องการ_ถอดแกนคืนเป็นผลึกเก็บไว้ใช้ต่อ_ ให้ไปที่แท่นสกัดแกนในโรงแปรธาตุทิศตะวันออก (500 ทอง) หรือใช้ผลึกสกัดแกนพกพา"),
				options
		) {
			@Override
			protected void onSelect(int index) {
				if (index < absorbed.size()) {
					if (Dungeon.gold < purifyCost) {
						GLog.w(ModLang.t(
								"You need " + purifyCost + " Gold for Essence Purification.",
								"คุณต้องใช้ " + purifyCost + " ทองสำหรับพิธีชำระล้างเอสเซนส์"));
						return;
					}
					EssenceType target = absorbed.get(index);
					Dungeon.gold -= purifyCost;
					he.purge(Dungeon.hero, target);
					Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.DISCOVER), 10);
					Sample.INSTANCE.play(Assets.Sounds.READ);
					GLog.w(ModLang.t(
							"Purified [Rank " + target.rank + "] " + target.displayName
									+ ". Soul Vessel slots: " + he.count() + "/" + he.maxSlots(Dungeon.hero) + ".",
							"ชำระล้าง [ระดับ " + target.rank + "] " + target.localizedName()
									+ " แล้ว (สล็อตภาชนะวิญญาณ: " + he.count() + "/" + he.maxSlots(Dungeon.hero) + ")"));
				}
			}

			@Override
			protected boolean enabled(int index) {
				if (index < absorbed.size()) {
					return Dungeon.gold >= purifyCost;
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
		int nextCycle = Dungeon.labyrinthCycle + 1;
		int nextStatPct = Math.round(Math.min(3.0f, 1f + 0.25f * (nextCycle - 1)) * 100);
		int nextRewardPct = Math.round(Math.min(3.5f, 1f + 0.30f * (nextCycle - 1)) * 100);
		GameScene.show(new WndOptions(
				sprite(),
				ModLang.t("Advance Labyrinth Cycle?", "ขึ้นรอบเขาวงกตใหม่?"),
				ModLang.t(
						"Like the turning of the moon, _Labyrinth Cycle " + nextCycle + "_ will reshape Floors 1 to 26, open brand-new Dimensional Rifts, and _restock the Rafdonia Market_!\n\n"
								+ "_Cycle " + nextCycle + " Scaling:_\n"
								+ "_-_ Enemies: _" + nextStatPct + "% stats_ + frequent Champions\n"
								+ "_-_ Rewards: _" + nextRewardPct + "% Gold_ + upgraded Rift Vault gear\n"
								+ "_-_ Guild Reputation: _+20 Rep_ & fresh Market stock (including Rank-unlocked items)\n\n"
								+ "_Kept safely:_ Rafdonia Town, Hero level, gear, Gold, Essences, Numbered Items, Guild Rank, and items stored in Town.\n\n"
								+ "_WARNING:_ Any items still lying on the floor inside the Labyrinth (including unclaimed Numbered Items) will be lost forever, and per-run limited drops (Strength/Upgrade) do not reset!",
						"ดั่งจันทราที่เปลี่ยนรอบ _เขาวงกตรอบ " + nextCycle + "_ จะสร้างชั้น 1–26 และรอยแยกมิติขึ้นใหม่ทั้งหมด พร้อม_รีสต็อกตลาดเมืองราฟโดเนีย_!\n\n"
								+ "_การปรับระดับรอบ " + nextCycle + ":_\n"
								+ "_-_ ศัตรู: _สเตตัส " + nextStatPct + "%_ + แชมเปี้ยนเกิดถี่ขึ้น\n"
								+ "_-_ รางวัล: _ทอง " + nextRewardPct + "%_ + แถมอุปกรณ์ตีบวกในหีบ Rift\n"
								+ "_-_ กิลด์: _+20 ชื่อเสียง_ & เติมสินค้าตลาดใหม่ (รวมของปลดล็อกตามแรงก์)\n\n"
								+ "_สิ่งที่จะอยู่ครบ:_ เมืองราฟโดเนีย, เลเวล, อุปกรณ์, ทอง, เอสเซนส์, นัมเบอร์ไอเทม, แรงก์กิลด์ และของที่วางเก็บในเมือง\n\n"
								+ "_คำเตือน:_ ไอเทมที่ตกค้างบนพื้นในเขาวงกต (รวมนัมเบอร์ไอเทมที่ยังไม่เก็บ) จะหายถาวร และไอเทมจำกัดต่อรอบ (น้ำยา STR/คัมภีร์อัปเกรด) จะไม่รีเซ็ต!"),
				ModLang.t("Begin Cycle " + nextCycle, "เริ่มเขาวงกตรอบ " + nextCycle),
				ModLang.t("Cancel", "ยกเลิก")
		) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) {
					Dungeon.resetLabyrinth();
					auctionOffer = null;
					cachedBounties = null;
					Sample.INSTANCE.play(Assets.Sounds.ROCKS);
					Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
					GLog.p(ModLang.t(
							"The Labyrinth shifts! Cycle " + Dungeon.labyrinthCycle + " has begun—empowered foes, richer Rifts, restocked Market, and a new Guild Auction lot await!",
							"เขาวงกตแปรเปลี่ยนแล้ว! รอบที่ " + Dungeon.labyrinthCycle + " เริ่มต้นขึ้น — ศัตรูแกร่งขึ้น, รอยแยกมิติคุ้มค่าขึ้น, ตลาดรีสต็อกใหม่ และล็อตประมูลกิลด์ใหม่รอคุณอยู่!"));
				}
			}
		});
	}

	private void showGuide() {
		GameScene.show(new WndScrollableMessage(
				sprite(),
				ModLang.t("Explorers' Guild Briefing", "คู่มือกิลด์นักสำรวจ"),
				ModLang.t(
						"- Center Plaza: Step onto the glowing Labyrinth Gate to descend into Floor 1. Stairs on Floor 1 bring you back here.\n\n"
								+ "- Monster Essences & Synergies: Slain enemies can crystallize into Rank 9 to Rank 1 Essences (5% normal, 50% elite, 100% boss). You can absorb any Rank, with slots equal to 1 + (Level / 5) plus bonuses. Absorb 2 from the same family to awaken Essence Synergies!\n\n"
								+ "- Essence Extraction: Visit the glowing Extraction Altar in the Eastern Workshop (500 Gold) or use a portable Essence Extractor to remove an absorbed Essence intact as a crystal item.\n\n"
								+ "- Numbered Items: One-of-a-kind relics (No. 0109 to No. 9104). Lower numbers are rarer and stronger! Attune up to 2 at once (3 at Level 15, +1 at Explorer Rank S).\n\n"
								+ "- Guild Bounties: Accept contracts here to raise your Explorer Rank (F -> S) for Town discounts, rare Market stock, and permanent bonuses.\n\n"
								+ "- West (Market): Buy supplies & Essence Extractors, or sell duplicate Essences & relics.\n"
								+ "- East (Workshop): Brew at the Alchemy Pot, extract Essences at the Altar (500g), or store items safely.\n"
								+ "- South (Inn): Recover full HP and soothe hunger.",
						"- ลานกลางเมือง: เหยียบประตูเขาวงกตเรืองแสงเพื่อลงชั้น 1 และเดินขึ้นบันไดจากชั้น 1 กลับมาเมืองได้ตลอด\n\n"
								+ "- เอสเซนส์ & คอมโบ Synergy: ศัตรูมีโอกาสดรอปผลึกเอสเซนส์ระดับ 9 ถึง 1 (ปกติ 5%, แชมเปี้ยน/มินิบอส 50%, บอส 100%) ดูดซับได้ไม่จำกัดแรงก์ โดยมีจำนวนสล็อต = 1 + (เลเวล ÷ 5) บวกโบนัส สะสมครบ 2 ชิ้นในตระกูลเดียวกันเพื่อปลุกโบนัส Synergy!\n\n"
								+ "- การถอดแกน: แวะแท่นสกัดแกนเรืองแสงในโรงแปรธาตุทิศตะวันออก (500 ทอง) หรือใช้ผลึกสกัดแกนพกพา เพื่อถอดแกนที่ดูดซับคืนเป็นผลึกเก็บไว้ใช้งานต่อ\n\n"
								+ "- นัมเบอร์ไอเทม: รีลิกมีเพียงชิ้นเดียวต่อรอบ (No. 0109 ถึง No. 9104) ยิ่งเลขน้อยยิ่งหายากและทรงพลัง เชื่อมพลังพร้อมกันได้ 2 ชิ้น (3 ชิ้นที่เลเวล 15, +1 ที่แรงก์ S)\n\n"
								+ "- กระดานภารกิจกิลด์: รับเควสเพื่อเลื่อนแรงก์นักสำรวจ (F -> S) ปลดล็อกส่วนลดในเมือง สินค้าตลาดพิเศษ และโบนัสถาวร\n\n"
								+ "- ทิศตะวันตก (ตลาด): ซื้อเสบียง/ผลึกสกัดแกน และขายของ/เอสเซนส์ซ้ำ\n"
								+ "- ทิศตะวันออก (โรงแปรธาตุ): ปรุงยา ถอดแกนที่แท่นสกัดแกน (500 ทอง) และวางเก็บของถาวร\n"
								+ "- ทิศใต้ (โรงเตี๊ยม): พักฟื้นเลือดเต็ม ล้างสถานะ และอิ่มท้อง")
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
