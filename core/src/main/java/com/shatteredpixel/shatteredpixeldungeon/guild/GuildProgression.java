/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.guild;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FetidRat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnollTrickster;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GreatCrab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mimic;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Statue;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.YogFist;
import com.shatteredpixel.shatteredpixeldungeon.essence.EssenceType;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class GuildProgression {

	public enum ExplorerRank {
		F("F", "Rookie",         "มือใหม่",          0,    0.00f, 0.00f, 0,  0, 1.00f, 100,
				"Registered newcomer of Rafdonia.",
				"นักสำรวจหน้าใหม่แห่งเมืองราฟโดเนีย"),
		E("E", "Iron",           "ระดับเหล็ก",       50,   0.10f, 0.00f, 0,  0, 1.00f, 90,
				"10% Town discount; extra Healing Potion on Market restock.",
				"ส่วนลดในเมือง 10%, เพิ่มน้ำยาฟื้นฟูพลังชีวิตตอนรีสต็อกตลาด"),
		D("D", "Bronze",         "ระดับทองแดง",      130,  0.15f, 0.05f, 0,  0, 1.05f, 80,
				"15% Town discount, 1.05x Essence drops; unlocks Upgrade Scroll & XP Potion on restock.",
				"ส่วนลด 15%, ดรอป Essence ×1.05, ปลดล็อกคัมภีร์อัปเกรดและน้ำยา EXP ในตลาด"),
		C("C", "Silver",         "ระดับเงิน",        250,  0.15f, 0.10f, 0,  0, 1.10f, 60,
				"+10% Bounty gold, 1.10x Essence drops, 60g Auction reroll, earlier Mythic Auction lots.",
				"ทองภารกิจ +10%, ดรอป Essence ×1.10, รีเฟรชประมูล 60g, ปลดล็อกประมูล Mythic เร็วขึ้น"),
		B("B", "Gold",           "ระดับทองคำ",       420,  0.20f, 0.15f, 0,  0, 1.15f, 60,
				"20% Town discount, 1.15x Essence drops; unlocks Transmutation Scroll on restock.",
				"ส่วนลด 20%, ดรอป Essence ×1.15, ปลดล็อกคัมภีร์แปรสภาพในตลาด"),
		A("A", "Platinum",       "ระดับแพลทินัม",    650,  0.25f, 0.20f, 15, 0, 1.20f, 50,
				"25% Town discount, +15 Max HP, 1.20x Essence drops; unlocks Strength Potion on restock.",
				"ส่วนลด 25%, +15 Max HP, ดรอป Essence ×1.20, ปลดล็อกน้ำยาพละกำลังในตลาด"),
		S("S", "Grand Explorer", "มหาจอมสำรวจ",      1000, 0.30f, 0.25f, 25, 1, 1.25f, 40,
				"30% Town discount, +25 Max HP, +1 Numbered Item Attune slot, 1.25x Essence drops!",
				"ส่วนลด 30%, +25 Max HP, +1 สล็อต Attune นัมเบอร์ไอเทม, ดรอป Essence ×1.25!");

		public final String code;
		public final String title;
		public final String titleTh;
		public final int minRep;
		public final float townDiscount;
		public final float bountyGoldBonus;
		public final int bonusHT;
		public final int extraAttuneSlots;
		public final float essenceDropMult;
		public final int auctionRefreshCost;
		public final String perkSummary;
		public final String perkSummaryTh;

		ExplorerRank(
				String code, String title, String titleTh, int minRep,
				float townDiscount, float bountyGoldBonus,
				int bonusHT, int extraAttuneSlots, float essenceDropMult,
				int auctionRefreshCost, String perkSummary, String perkSummaryTh
		) {
			this.code = code;
			this.title = title;
			this.titleTh = titleTh;
			this.minRep = minRep;
			this.townDiscount = townDiscount;
			this.bountyGoldBonus = bountyGoldBonus;
			this.bonusHT = bonusHT;
			this.extraAttuneSlots = extraAttuneSlots;
			this.essenceDropMult = essenceDropMult;
			this.auctionRefreshCost = auctionRefreshCost;
			this.perkSummary = perkSummary;
			this.perkSummaryTh = perkSummaryTh;
		}

		public String displayTitle() {
			return ModLang.t(title, titleTh);
		}

		public String displayPerk() {
			return ModLang.t(perkSummary, perkSummaryTh);
		}

		public ExplorerRank next() {
			ExplorerRank[] vals = values();
			int nextIdx = ordinal() + 1;
			return nextIdx < vals.length ? vals[nextIdx] : null;
		}

		public static ExplorerRank forReputation(int rep) {
			ExplorerRank best = F;
			for (ExplorerRank r : values()) {
				if (rep >= r.minRep) {
					best = r;
				}
			}
			return best;
		}
	}

	public enum BountyType {
		SLAY_MOBS("Monster Extermination", "กวาดล้างมอนสเตอร์"),
		SLAY_ELITES("Elite & Champion Hunt", "ล่าแชมเปี้ยนและมอนสเตอร์ชั้นยอด"),
		CLEAR_RIFTS("Dimensional Rift Purge", "ชำระล้างรอยแยกมิติ"),
		DEFEAT_BOSS("Boss Subjugation", "ปราบบอสประจำเขต"),
		COLLECT_ESSENCES("Essence Harvest", "เก็บเกี่ยวผลึกเอสเซนส์"),
		DISCOVER_ANOMALIES("Anomaly Survey", "สำรวจจุดผิดปกติ"),
		BREAK_SECRETS("Secret Breach", "เปิดกำแพงและห้องลับ");

		public final String title;
		public final String titleTh;

		BountyType(String title, String titleTh) {
			this.title = title;
			this.titleTh = titleTh;
		}

		public String displayTitle() {
			return ModLang.t(title, titleTh);
		}
	}

	public static class BountyOffer {
		public final BountyType type;
		public final int target;
		public final int goldReward;
		public final int repReward;
		public final boolean bonusSupply;

		public BountyOffer(BountyType type, int target, int goldReward, int repReward, boolean bonusSupply) {
			this.type = type;
			this.target = target;
			this.goldReward = goldReward;
			this.repReward = repReward;
			this.bonusSupply = bonusSupply;
		}

		public String objectiveText() {
			switch (type) {
				case SLAY_MOBS:
					return ModLang.t("Slay " + target + " Labyrinth monsters", "สังหารมอนสเตอร์ในเขาวงกต " + target + " ตัว");
				case SLAY_ELITES:
					return ModLang.t("Slay " + target + " Champion(s), Mimic(s), Statue(s), or Mini-boss(es)", "สังหารแชมเปี้ยน/มิมิค/รูปปั้น/มินิบอส " + target + " ตัว");
				case CLEAR_RIFTS:
					return ModLang.t("Clear " + target + " Dimensional Rift(s)", "เคลียร์รอยแยกมิติ " + target + " แห่ง");
				case DEFEAT_BOSS:
					return ModLang.t("Defeat " + target + " District Boss(es)", "ปราบบอสประจำเขต " + target + " ตัว");
				case COLLECT_ESSENCES:
					return ModLang.t("Obtain " + target + " Monster Essence drop(s)", "ได้รับผลึกเอสเซนส์ดรอป " + target + " ชิ้น");
				case DISCOVER_ANOMALIES:
					return ModLang.t("Resolve " + target + " dungeon anomaly tile(s) (Blood-Toll / Vein Altar)", "แก้ไขจุดผิดปกติในดันเจี้ยน " + target + " จุด (ศิลาโลหิต / แท่นรากซ่อน)");
				case BREAK_SECRETS:
					return ModLang.t("Break open " + target + " cracked wall alcove(s)", "ทุบเปิดกำแพงแตกร้าว " + target + " จุด");
				default:
					return ModLang.t("Complete guild contract", "ทำภารกิจกิลด์ให้สำเร็จ");
			}
		}

		public String buttonLabel() {
			return type.displayTitle() + " (" + goldReward + "g, +" + repReward + " Rep)";
		}
	}

	private static int reputation = 0;
	private static int bountiesCompleted = 0;

	private static BountyType activeType = null;
	private static int activeTarget = 0;
	private static int activeProgress = 0;
	private static int activeGold = 0;
	private static int activeRep = 0;
	private static boolean activeBonusSupply = false;
	private static boolean activeNotified = false;

	private static final String KEY_REP = "guild_rep";
	private static final String KEY_DONE = "guild_bounties_done";
	private static final String KEY_B_TYPE = "guild_b_type";
	private static final String KEY_B_TARGET = "guild_b_target";
	private static final String KEY_B_PROG = "guild_b_prog";
	private static final String KEY_B_GOLD = "guild_b_gold";
	private static final String KEY_B_REP = "guild_b_rep";
	private static final String KEY_B_SUPPLY = "guild_b_supply";
	private static final String KEY_B_NOTIF = "guild_b_notif";

	private GuildProgression() {
	}

	public static void resetRun() {
		reputation = 0;
		bountiesCompleted = 0;
		clearActiveBounty();
	}

	public static void clearActiveBounty() {
		activeType = null;
		activeTarget = 0;
		activeProgress = 0;
		activeGold = 0;
		activeRep = 0;
		activeBonusSupply = false;
		activeNotified = false;
	}

	public static int reputation() {
		return reputation;
	}

	public static int bountiesCompleted() {
		return bountiesCompleted;
	}

	public static ExplorerRank rank() {
		return ExplorerRank.forReputation(reputation);
	}

	public static int discountedPrice(int basePrice) {
		float mult = 1f - rank().townDiscount;
		return Math.max(1, Math.round(basePrice * mult));
	}

	public static boolean hasActiveBounty() {
		return activeType != null && activeTarget > 0;
	}

	public static boolean isBountyComplete() {
		return hasActiveBounty() && activeProgress >= activeTarget;
	}

	public static String activeBountySummary() {
		if (!hasActiveBounty()) {
			return ModLang.t("None", "ไม่มี");
		}
		BountyOffer view = new BountyOffer(activeType, activeTarget, activeGold, activeRep, activeBonusSupply);
		String status = isBountyComplete()
				? ModLang.t("_[READY TO CLAIM]_", "_[รับรางวัลได้แล้ว]_")
				: "(" + activeProgress + "/" + activeTarget + ")";
		return view.objectiveText() + " " + status
				+ ModLang.t("\nReward: _" + activeGold + " Gold_, _+" + activeRep + " Rep_" + (activeBonusSupply ? " + Bonus Supply" : ""),
						"\nรางวัล: _" + activeGold + " ทอง_, _+" + activeRep + " ชื่อเสียง_" + (activeBonusSupply ? " + เสบียงโบนัส" : ""));
	}

	public static void acceptBounty(BountyOffer offer) {
		if (offer == null) return;
		activeType = offer.type;
		activeTarget = offer.target;
		activeProgress = 0;
		activeGold = offer.goldReward;
		activeRep = offer.repReward;
		activeBonusSupply = offer.bonusSupply;
		activeNotified = false;
	}

	public static ArrayList<BountyOffer> generateOffers() {
		ArrayList<BountyOffer> offers = new ArrayList<>();
		int depth = Math.max(1, Statistics.deepestFloor);
		int cycle = Math.max(1, Dungeon.labyrinthCycle);
		float rewardMult = (1f + rank().bountyGoldBonus) * Dungeon.cycleRewardModifier();

		// Offer 1: Monster Hunt
		int mobTarget = 8 + Math.min(10, depth / 2 + (cycle - 1) * 2);
		int mobGold = Math.round((85 + depth * 12) * rewardMult);
		int mobRep = 35 + Math.min(35, depth * 2 + (cycle - 1) * 10);
		offers.add(new BountyOffer(BountyType.SLAY_MOBS, mobTarget, mobGold, mobRep, false));

		// Offer 2: Elite Hunt, Essence Harvest, or Surveyor Bounty
		int offer2Roll = Random.Int(4);
		if (offer2Roll == 0) {
			int eliteTarget = depth >= 10 || cycle >= 2 ? 2 : 1;
			int eliteGold = Math.round((130 + depth * 16) * rewardMult);
			int eliteRep = 55 + Math.min(45, depth * 2 + (cycle - 1) * 10);
			offers.add(new BountyOffer(BountyType.SLAY_ELITES, eliteTarget, eliteGold, eliteRep, false));
		} else if (offer2Roll == 1) {
			int essTarget = depth >= 10 || cycle >= 2 ? 2 : 1;
			int essGold = Math.round((120 + depth * 14) * rewardMult);
			int essRep = 50 + Math.min(40, depth * 2 + (cycle - 1) * 10);
			offers.add(new BountyOffer(BountyType.COLLECT_ESSENCES, essTarget, essGold, essRep, false));
		} else if (offer2Roll == 2) {
			int anomTarget = depth >= 8 || cycle >= 2 ? 2 : 1;
			int anomGold = Math.round((115 + depth * 13) * rewardMult);
			int anomRep = 45 + Math.min(35, depth * 2 + (cycle - 1) * 8);
			offers.add(new BountyOffer(BountyType.DISCOVER_ANOMALIES, anomTarget, anomGold, anomRep, false));
		} else {
			int secretTarget = 1;
			int secretGold = Math.round((110 + depth * 12) * rewardMult);
			int secretRep = 40 + Math.min(35, depth * 2 + (cycle - 1) * 8);
			offers.add(new BountyOffer(BountyType.BREAK_SECRETS, secretTarget, secretGold, secretRep, false));
		}

		// Offer 3: High-stakes Rift Purge or Boss Subjugation
		if (Random.Int(2) == 0) {
			int riftGold = Math.round((170 + depth * 20) * rewardMult);
			int riftRep = 75 + Math.min(50, depth * 2 + (cycle - 1) * 15);
			offers.add(new BountyOffer(BountyType.CLEAR_RIFTS, 1, riftGold, riftRep, true));
		} else {
			int bossGold = Math.round((200 + depth * 22) * rewardMult);
			int bossRep = 90 + Math.min(60, depth * 2 + (cycle - 1) * 15);
			offers.add(new BountyOffer(BountyType.DEFEAT_BOSS, 1, bossGold, bossRep, true));
		}

		return offers;
	}

	public static boolean claimBounty(Hero hero) {
		if (!isBountyComplete() || hero == null) return false;

		int gold = activeGold;
		int rep = activeRep;
		boolean supply = activeBonusSupply;
		String title = activeType.displayTitle();

		clearActiveBounty();
		bountiesCompleted++;

		Dungeon.gold += gold;
		Statistics.goldCollected += gold;
		Sample.INSTANCE.play(Assets.Sounds.GOLD);

		String msg = ModLang.t(
				"Guild Bounty completed (" + title + ")! Received " + gold + " Gold and +" + rep + " Reputation.",
				"ส่งภารกิจกิลด์สำเร็จ (" + title + ")! ได้รับ " + gold + " ทอง และ +" + rep + " ชื่อเสียง");
		if (supply) {
			Item bonus = Random.Int(2) == 0
					? Generator.random(Generator.Category.POTION)
					: Generator.random(Generator.Category.SCROLL);
			if (bonus != null) {
				if (!bonus.doPickUp(hero)) {
					Dungeon.level.drop(bonus, hero.pos).sprite.drop();
				}
				msg += ModLang.t(" Bonus supply: " + bonus.name() + "!", " เสบียงโบนัส: " + bonus.name() + "!");
			}
		}
		GLog.p(msg);

		addReputation(rep);
		return true;
	}

	public static float difficultyRepMultiplier() {
		int ch = com.shatteredpixel.shatteredpixeldungeon.Dungeon.challenges;
		int nightmareMask = com.shatteredpixel.shatteredpixeldungeon.Challenges.CHAMPION_ENEMIES
				| com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES
				| com.shatteredpixel.shatteredpixeldungeon.Challenges.SWARM_INTELLIGENCE
				| com.shatteredpixel.shatteredpixeldungeon.Challenges.DARKNESS;
		int hardcoreMask = com.shatteredpixel.shatteredpixeldungeon.Challenges.CHAMPION_ENEMIES
				| com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES;
		if ((ch & nightmareMask) == nightmareMask) return 1.40f;
		if ((ch & hardcoreMask) == hardcoreMask) return 1.20f;
		return 1.00f;
	}

	public static void addReputation(int amount) {
		if (amount <= 0) return;
		amount = Math.max(1, Math.round(amount * difficultyRepMultiplier()));
		ExplorerRank before = rank();
		reputation += amount;
		ExplorerRank after = rank();
		if (after.ordinal() > before.ordinal()) {
			if (Dungeon.hero != null) {
				Dungeon.hero.updateHT(true);
			}
			Sample.INSTANCE.play(Assets.Sounds.BADGE);
			GLog.p(ModLang.t(
					"GUILD RANK PROMOTION! You reached Explorer Rank " + after.code + " (" + after.title + ")! " + after.perkSummary,
					"เลื่อนแรงก์กิลด์! คุณขึ้นเป็นนักสำรวจระดับ " + after.code + " (" + after.titleTh + ")! " + after.perkSummaryTh));
		}
	}

	private static void advanceBounty(BountyType type, int amount) {
		if (activeType != type || amount <= 0 || isBountyComplete()) return;
		activeProgress = Math.min(activeTarget, activeProgress + amount);
		if (activeProgress >= activeTarget && !activeNotified) {
			activeNotified = true;
			Sample.INSTANCE.play(Assets.Sounds.BADGE);
			GLog.p(ModLang.t(
					"GUILD BOUNTY COMPLETE: " + activeType.title + "! Return to the Guild Master in Rafdonia to claim your reward.",
					"ภารกิจกิลด์สำเร็จ: " + activeType.titleTh + "! กลับไปรับรางวัลกับหัวหน้ากิลด์ที่เมืองราฟโดเนีย"));
		}
	}

	public static void onMobKilled(Mob mob) {
		if (mob == null) return;
		advanceBounty(BountyType.SLAY_MOBS, 1);

		boolean isElite = mob.buff(ChampionEnemy.class) != null
				|| mob instanceof Mimic
				|| mob instanceof Statue
				|| mob instanceof FetidRat
				|| mob instanceof GreatCrab
				|| mob instanceof GnollTrickster
				|| mob instanceof YogFist;
		if (isElite) {
			advanceBounty(BountyType.SLAY_ELITES, 1);
		}

		if (EssenceType.isBoss(mob)) {
			advanceBounty(BountyType.DEFEAT_BOSS, 1);
			addReputation(25);
		}
	}

	public static void onRiftCleared() {
		advanceBounty(BountyType.CLEAR_RIFTS, 1);
		addReputation(15);
	}

	public static void onEssenceObtained() {
		advanceBounty(BountyType.COLLECT_ESSENCES, 1);
	}

	public static void onAnomalyResolved() {
		advanceBounty(BountyType.DISCOVER_ANOMALIES, 1);
		addReputation(15);
	}

	public static void onSecretBroken() {
		advanceBounty(BountyType.BREAK_SECRETS, 1);
		addReputation(10);
	}

	public static void onCycleAdvanced() {
		addReputation(20);
	}

	public static void storeInBundle(Bundle bundle) {
		bundle.put(KEY_REP, reputation);
		bundle.put(KEY_DONE, bountiesCompleted);
		if (activeType != null) {
			bundle.put(KEY_B_TYPE, activeType.name());
			bundle.put(KEY_B_TARGET, activeTarget);
			bundle.put(KEY_B_PROG, activeProgress);
			bundle.put(KEY_B_GOLD, activeGold);
			bundle.put(KEY_B_REP, activeRep);
			bundle.put(KEY_B_SUPPLY, activeBonusSupply);
			bundle.put(KEY_B_NOTIF, activeNotified);
		}
	}

	public static void restoreFromBundle(Bundle bundle) {
		resetRun();
		if (bundle == null) return;
		reputation = bundle.getInt(KEY_REP);
		bountiesCompleted = bundle.getInt(KEY_DONE);
		if (bundle.contains(KEY_B_TYPE)) {
			try {
				activeType = BountyType.valueOf(bundle.getString(KEY_B_TYPE));
				activeTarget = bundle.getInt(KEY_B_TARGET);
				activeProgress = bundle.getInt(KEY_B_PROG);
				activeGold = bundle.getInt(KEY_B_GOLD);
				activeRep = bundle.getInt(KEY_B_REP);
				activeBonusSupply = bundle.getBoolean(KEY_B_SUPPLY);
				activeNotified = bundle.getBoolean(KEY_B_NOTIF);
			} catch (IllegalArgumentException ignored) {
				clearActiveBounty();
			}
		}
	}
}
