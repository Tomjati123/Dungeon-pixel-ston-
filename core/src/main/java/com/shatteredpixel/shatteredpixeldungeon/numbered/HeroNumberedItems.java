/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.numbered;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.guild.GuildProgression;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public final class HeroNumberedItems {

	private HeroNumberedItems() {
	}

	public static int maxAttuned(Hero hero) {
		int base = (hero != null && hero.lvl >= 15) ? 3 : 2;
		return base + GuildProgression.rank().extraAttuneSlots;
	}

	public static ArrayList<NumberedItem> attunedList(Hero hero) {
		ArrayList<NumberedItem> result = new ArrayList<>();
		if (hero == null || hero.belongings == null) return result;
		for (Item item : hero.belongings.backpack) {
			if (item instanceof NumberedItem && ((NumberedItem) item).attuned) {
				result.add((NumberedItem) item);
			}
		}
		return result;
	}

	public static int attunedCount(Hero hero) {
		return attunedList(hero).size();
	}

	public static NumberedItem findAttuned(Hero hero, NumberedItemType type) {
		if (hero == null || hero.belongings == null) return null;
		for (Item item : hero.belongings.backpack) {
			if (item instanceof NumberedItem) {
				NumberedItem ni = (NumberedItem) item;
				if (ni.attuned && ni.relicType == type) {
					return ni;
				}
			}
		}
		return null;
	}

	public static boolean has(Hero hero, NumberedItemType type) {
		return findAttuned(hero, type) != null;
	}

	// ===== PER-TURN TICK =====

	public static void tick(Hero hero) {
		if (hero == null || !hero.isAlive() || hero.belongings == null) return;

		NumberedItem attunedFlask = null;
		boolean hasSundial = false;
		boolean anyChanged = false;

		for (Item item : hero.belongings.backpack) {
			if (item instanceof NumberedItem) {
				NumberedItem ni = (NumberedItem) item;
				if (!ni.attuned) continue;

				if (ni.cooldown > 0) {
					ni.cooldown--;
					anyChanged = true;
				}
				if (ni.cheatDeathCooldown > 0) {
					ni.cheatDeathCooldown--;
					anyChanged = true;
				}
				if (ni.relicType == NumberedItemType.NO_7730_SALT_FLASK) attunedFlask = ni;
				if (ni.relicType == NumberedItemType.NO_0912_CHRONOS_SUNDIAL) hasSundial = true;
			}
		}

		if (anyChanged) {
			Item.updateQuickslot();
		}

		if (attunedFlask != null && hero.HP < hero.HT) {
			attunedFlask.passiveCounter++;
			if (attunedFlask.passiveCounter >= 25) {
				attunedFlask.passiveCounter = 0;
				hero.HP = Math.min(hero.HT, hero.HP + 1);
			}
		}

		if (hasSundial && Random.Float() < 0.25f) {
			HeroEssences he = HeroEssences.peek(hero);
			if (he != null) {
				he.tickCooldownsOnce();
			}
		}
	}

	// ===== STAT AGGREGATION =====

	public static int bonusHT(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.hpMod;
		return sum;
	}

	public static int bonusSTR(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.strMod;
		return sum;
	}

	public static int bonusATK(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.atkMod;
		return sum;
	}

	public static int bonusDEF(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.defMod;
		return sum;
	}

	public static int bonusACC(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.accMod;
		return sum;
	}

	public static int bonusEVA(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.evaMod;
		return sum;
	}

	public static float speedMultiplier(Hero hero) {
		float bonus = 0f;
		for (NumberedItem ni : attunedList(hero)) bonus += ni.relicType.speedMod;
		return Math.max(0.5f, 1f + bonus);
	}

	public static int extraEssenceSlots(Hero hero) {
		int sum = 0;
		for (NumberedItem ni : attunedList(hero)) sum += ni.relicType.extraEssenceSlots;
		return sum;
	}

	public static float essenceDropMultiplier(Hero hero) {
		float mult = 1f;
		if (has(hero, NumberedItemType.NO_9104_SPYGLASS)) mult *= 1.5f;
		if (has(hero, NumberedItemType.NO_1842_ABYSS_EYE)) mult *= 2.0f;
		return mult;
	}

	// ===== COMBAT HOOKS =====

	public static int modifyDamageRoll(Hero hero, int dmg) {
		return modifyDamageRoll(hero, dmg, true);
	}

	public static int modifyDamageRoll(Hero hero, int dmg, boolean isMelee) {
		dmg += bonusATK(hero);

		if (isMelee && has(hero, NumberedItemType.NO_6512_MIMIC_FANG)) {
			dmg = Math.round(dmg * 1.10f);
		}
		if (isMelee && has(hero, NumberedItemType.NO_0648_CALAMITY_CENSER)) {
			dmg = Math.round(dmg * 1.15f);
		}
		if (isMelee && has(hero, NumberedItemType.NO_3715_BERSERKER_SKULL) && hero.HT > 0) {
			float missingRatio = Math.max(0f, Math.min(1f, (hero.HT - hero.HP) / (float) hero.HT));
			dmg = Math.round(dmg * (1f + 0.50f * missingRatio));
		}
		if (has(hero, NumberedItemType.NO_8421_IRON_DICE)) {
			float roll = Random.Float();
			if (roll < 0.25f) {
				dmg = Math.round(dmg * 1.40f);
			} else if (roll < 0.35f) {
				dmg = Math.round(dmg * 0.80f);
			}
		}

		return dmg;
	}

	public static int onAttackProc(Hero hero, Char enemy, int damage) {
		return onAttackProc(hero, enemy, damage, true);
	}

	public static int onAttackProc(Hero hero, Char enemy, int damage, boolean isMelee) {
		if (enemy == null || !enemy.isAlive()) return damage;

		if (isMelee && has(hero, NumberedItemType.NO_4880_BLOOD_VIAL) && damage > 0 && hero.HP < hero.HT) {
			int heal = Math.max(1, Math.round(damage * 0.12f));
			hero.HP = Math.min(hero.HT, hero.HP + heal);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, "+" + heal);
		}

		if (enemy.isAlive() && has(hero, NumberedItemType.NO_0648_CALAMITY_CENSER) && Random.Float() < 0.30f) {
			switch (Random.Int(5)) {
				case 0: Buff.affect(enemy, Burning.class).reignite(enemy); break;
				case 1: Buff.affect(enemy, Poison.class).set(5f); break;
				case 2: Buff.prolong(enemy, Chill.class, 5f); break;
				case 3: Buff.affect(enemy, Ooze.class).set(Ooze.DURATION); break;
				default: Buff.prolong(enemy, Weakness.class, 6f); break;
			}
		}

		return damage;
	}

	public static int modifyIncomingDamage(Hero hero, int dmg, Object src) {
		if (dmg <= 0 || src instanceof Hunger) return dmg;

		float mult = 1f;
		if (has(hero, NumberedItemType.NO_2904_AEGIS_STONE)) mult *= 0.85f;
		if (has(hero, NumberedItemType.NO_6512_MIMIC_FANG)) mult *= 1.10f;
		if (has(hero, NumberedItemType.NO_0648_CALAMITY_CENSER) && Random.Float() < 0.10f) {
			mult *= 1.20f;
		}
		dmg = Math.max(1, Math.round(dmg * mult));

		// No. 0109 Sovereign's Deathless Crown cheat-death ward
		int effectivePool = hero.HP + hero.shielding();
		if (dmg >= effectivePool) {
			NumberedItem crown = findAttuned(hero, NumberedItemType.NO_0109_DEATHLESS_CROWN);
			if (crown != null && crown.cheatDeathCooldown <= 0) {
				crown.cheatDeathCooldown = 200;
				PotionOfHealing.cure(hero);
				hero.HP = Math.max(1, Math.round(hero.HT * 0.25f));
				int shield = 20 + hero.lvl;
				Buff.affect(hero, Barrier.class).incShield(shield);
				if (hero.sprite != null) {
					CellEmitter.center(hero.pos).burst(Speck.factory(Speck.LIGHT), 16);
					hero.sprite.showStatus(CharSprite.POSITIVE, ModLang.t("DEATHLESS!", "อมตะ!"));
				}
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				Item.updateQuickslot();
				GLog.p(ModLang.t(
						"No. 0109 Sovereign's Deathless Crown defied death! Restored to 25% HP with +" + shield + " Barrier (200t cooldown).",
						"No. 0109 มงกุฎอมตะแห่งจอมราชันฝ่าความตาย! ฟื้นพลังชีวิต 25% พร้อมโล่ป้องกัน +" + shield + " (คูลดาวน์ 200 เทิร์น)"));
				return 0;
			}
		}

		return dmg;
	}

	public static void onEnemyKill(Hero hero, Mob mob) {
		if (hero == null || !hero.isAlive()) return;

		float rewardMult = Dungeon.cycleRewardModifier();
		if (has(hero, NumberedItemType.NO_9104_SPYGLASS)) {
			int bonus = Math.round(Math.max(3, (mob.EXP + 1) * 3) * rewardMult);
			Dungeon.gold += bonus;
			Statistics.goldCollected += bonus;
		}

		if (has(hero, NumberedItemType.NO_6512_MIMIC_FANG)) {
			if (hero.HP < hero.HT) {
				hero.HP = Math.min(hero.HT, hero.HP + 2);
			}
			int fangGold = Math.round(10 * rewardMult);
			Dungeon.gold += fangGold;
			Statistics.goldCollected += fangGold;
		}
	}
}
