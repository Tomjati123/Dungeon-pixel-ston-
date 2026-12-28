/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

/**
 * Collection of compact buffs introduced for Hardcore Player Skills.
 */
public final class HardcoreSkillBuffs {

	private HardcoreSkillBuffs() {}

	/** Prevents casting Essence or Mage active skills. */
	public static class Silenced extends FlavourBuff {
		{
			type = buffType.NEGATIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.VERTIGO;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.65f, 0.2f, 0.9f);
		}

		@Override
		public String name() {
			return ModLang.t("Silenced", "ถูกใบ้");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Your soul circuits are locked out. Cannot cast Essence or Arcane skills until this expires.",
					"วงจรวิญญาณถูกปิดผนึก ไม่สามารถใช้สกิลแกนหรือเวทมนตร์ได้ชั่วคราว");
		}
	}

	/** After Golem's Gigantification ends: -25% DMG and slowed for 4 turns. */
	public static class Exhausted extends FlavourBuff {
		{
			type = buffType.NEGATIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.WEAKNESS;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.55f, 0.45f, 0.35f);
		}

		@Override
		public String name() {
			return ModLang.t("Exhausted", "อ่อนล้าหนัก");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Recovering from immense physical strain. Movement speed reduced (-25%) and attacks deal reduced damage.",
					"กำลังฟื้นตัวจากการใช้พลังร่างกายเกินขีดจำกัด เดินช้าลง (-25%) และโจมตีเบาลง");
		}
	}

	/**
	 * Blood Oath (Succubus Essence active):
	 * +50% damage, immune to Charm/Paralysis for 5 turns.
	 * Each kill while active restores 15% Max HP (capped at HT).
	 */
	public static class BloodOath extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			immunities.add(Charm.class);
			immunities.add(Paralysis.class);
		}

		@Override
		public int icon() {
			return BuffIndicator.BERSERK;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.15f, 0.25f);
		}

		@Override
		public String name() {
			return ModLang.t("Blood Oath", "พันธสัญญาโลหิต");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Sacrificed HP for power: +50% damage and immunity to Charm & Paralysis. Slaying an enemy restores 15% Max HP!",
					"สังเวยเลือดแลกพลัง: ดาเมจ +50% และป้องกันเสน่ห์/อัมพาต สังหารศัตรูฟื้นคืน 15% Max HP!");
		}
	}

	/**
	 * Immolation Pact (Mage Pyromancy Tier 3):
	 * Burns the Mage's HP directly each turn for 4 turns WITHOUT burning scrolls in the backpack!
	 * Grants +60% Fire spell damage and 100% magic armor pierce while active.
	 * Stepping onto water extinguishes the flame AND ends the buff immediately.
	 */
	public static class ImmolationPact extends Buff {
		{
			type = buffType.POSITIVE;
		}

		private int turnsLeft = 4;
		private static final String TURNS_LEFT = "turns_left";

		public static void start(Hero hero, int turns) {
			if (hero == null) return;
			ImmolationPact p = Buff.affect(hero, ImmolationPact.class);
			p.turnsLeft = Math.max(p.turnsLeft, turns);
			BuffIndicator.refreshHero();
		}

		public static boolean isActive(Hero hero) {
			return hero != null && hero.buff(ImmolationPact.class) != null;
		}

		public void extinguish(boolean announce) {
			if (announce && target instanceof Hero) {
				GLog.w(ModLang.t(
						"Water extinguishes your Immolation Pact! The fire damage bonus fades.",
						"น้ำดับเปลวเพลิงพันธสัญญา! โบนัสเวทไฟ +60% หายไปทันที"));
			}
			detach();
		}

		@Override
		public boolean act() {
			if (!(target instanceof Hero) || !target.isAlive()) {
				detach();
				return true;
			}
			Hero hero = (Hero) target;
			if (Dungeon.level != null && hero.pos >= 0 && hero.pos < Dungeon.level.water.length
					&& Dungeon.level.water[hero.pos]) {
				extinguish(true);
				return true;
			}
			if (hero.buff(Frost.class) != null) {
				extinguish(true);
				return true;
			}

			int selfDmg = Math.max(2, Math.round(hero.HT * 0.05f));
			if (hero.HP > 1) {
				hero.HP = Math.max(1, hero.HP - selfDmg);
				if (hero.sprite != null) {
					hero.sprite.showStatus(CharSprite.NEGATIVE, "-" + selfDmg);
					CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 4);
				}
			}

			turnsLeft--;
			if (turnsLeft <= 0) {
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.FIRE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.45f, 0.1f);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(turnsLeft);
		}

		@Override
		public String name() {
			return ModLang.t("Immolation Pact", "พันธสัญญาเพลิงผลาญ");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Self-immolation (" + turnsLeft + "t): burns ~5% Max HP/turn (never burns backpack scrolls). "
							+ "Grants +60% Fire spell damage & ignores resistance. Extinguished by water or Frost.",
					"เผาผลาญร่างตนเอง (" + turnsLeft + " เทิร์น): เสีย ~5% Max HP/เทิร์น (ไม่เผาคัมภีร์ในกระเป๋า) "
							+ "แลกเวทไฟแรงขึ้น +60% และเจาะเกราะเวท 100% ดับลงทันทีเมื่อเดินลงน้ำหรือถูกแช่แข็ง");
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TURNS_LEFT, turnsLeft);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			turnsLeft = Math.max(1, bundle.getInt(TURNS_LEFT));
		}
	}

	/**
	 * Next Mage spell is cast instantaneously (0 turns). Granted by Forbidden Siphon.
	 */
	public static class InstantCast extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.RECHARGING;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.85f, 0.55f, 1f);
		}

		@Override
		public String name() {
			return ModLang.t("Instant Cast", "ร่ายพริบตา");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Your next Arcane Grimoire spell takes 0 turns to cast.",
					"สกิลเวทจากคัมภีร์ครั้งถัดไปไม่เสียเทิร์นในการร่าย");
		}
	}

	/**
	 * Soul Rejection penalty from swallowing an Unidentified Monster Essence blind.
	 * Lasts until the player kills 3 enemies (or wears off after 40 turns).
	 */
	public static class SoulRejection extends Buff {
		{
			type = buffType.NEGATIVE;
		}

		private int killsRemaining = 3;
		private static final String KILLS = "kills_remaining";

		public static void apply(Hero hero) {
			if (hero == null) return;
			SoulRejection sr = Buff.affect(hero, SoulRejection.class);
			sr.killsRemaining = 3;
			Buff.prolong(hero, Weakness.class, 8f);
			Buff.prolong(hero, Vulnerable.class, 8f);
			hero.updateHT(false);
			BuffIndicator.refreshHero();
		}

		public static void onKill(Hero hero) {
			if (hero == null) return;
			SoulRejection sr = hero.buff(SoulRejection.class);
			if (sr == null) return;
			sr.killsRemaining--;
			if (sr.killsRemaining <= 0) {
				sr.detach();
				hero.updateHT(false);
				GLog.p(ModLang.t(
						"Your body has adapted to the unappraised Essence! Soul Rejection fades.",
						"ร่างกายปรับตัวเข้ากับแกนปริศนาได้แล้ว! อาการต่อต้านวิญญาณหายไป"));
			}
			BuffIndicator.refreshHero();
		}

		@Override
		public void detach() {
			super.detach();
			if (target instanceof Hero) {
				((Hero) target).updateHT(false);
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.DEGRADE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.8f, 0.25f, 0.65f);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(killsRemaining);
		}

		@Override
		public String name() {
			return ModLang.t("Soul Rejection", "ต่อต้านวิญญาณ");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Swallowing an unidentified Essence destabilized your vessel (-15% Max HP). "
							+ "Slay " + killsRemaining + " more enemy/enemies to stabilize it.",
					"การเสี่ยงกลืนแกนปริศนาทำให้วิญญาณปั่นป่วน (Max HP ลดลง 15%) "
							+ "สังหารศัตรูอีก " + killsRemaining + " ตัวเพื่อให้ร่างกายปรับตัว");
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(KILLS, killsRemaining);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			killsRemaining = Math.max(1, bundle.getInt(KILLS));
		}
	}

	/**
	 * Iron Counter (Monk Essence active, 2t):
	 * Reduces first incoming melee hit by 70% & counters with a crit,
	 * but takes +25% damage from ranged/magic attacks while active.
	 */
	public static class IronCounter extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.ARMOR;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.95f, 0.85f, 0.35f);
		}

		@Override
		public String name() {
			return ModLang.t("Iron Counter", "ตั้งรับสวนกลับ");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Next melee hit taken is reduced by 70% and countered with a heavy strike. Take +25% damage from ranged/magic attacks.",
					"ลดดาเมจประชิดครั้งถัดไป 70% พร้อมสวนกลับอย่างรุนแรง แต่รับดาเมจเวท/ระยะไกลแรงขึ้น +25%");
		}
	}

	/**
	 * Last Stand (Orc Berserker Essence active, 2t):
	 * HP cannot drop below 1 and attacks deal +40% damage.
	 * When it expires, applies Exhausted (4t) and Bleeding (4t)!
	 */
	public static class LastStand extends FlavourBuff {
		{
			type = buffType.POSITIVE;
		}

		@Override
		public void detach() {
			boolean hadTarget = target instanceof Hero && target.isAlive();
			super.detach();
			if (hadTarget) {
				Hero hero = (Hero) target;
				Buff.prolong(hero, Exhausted.class, 4f);
				Buff.affect(hero, Bleeding.class).set(Math.max(4, hero.HT / 12));
				GLog.w(ModLang.t(
						"Last Stand fades! Exhaustion and heavy bleeding overtake you!",
						"ยืนหยัดครั้งสุดท้ายหมดเวลา! ร่างกายอ่อนล้าหนักและเลือดไหลไม่หยุด!"));
			}
		}

		@Override
		public int icon() {
			return BuffIndicator.FURY;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.15f, 0.15f);
		}

		@Override
		public String name() {
			return ModLang.t("Last Stand", "ยืนหยัดครั้งสุดท้าย");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Cannot die (HP floor 1) and +40% DMG! When this ends, you suffer Exhausted and Bleeding (4t).",
					"ไม่ตาย (เลือดไม่ต่ำกว่า 1) และตีแรงขึ้น +40%! เมื่อหมดเวลาจะติดอ่อนล้าหนักและเลือดออก 4 เทิร์น");
		}
	}

	/**
	 * Soul Siphon Mark (Warlock Essence active):
	 * When the marked enemy dies, reduce all other Essence Combat CDs by 4!
	 */
	public static class SoulSiphonMark extends FlavourBuff {
		{
			type = buffType.NEGATIVE;
		}

		@Override
		public int icon() {
			return BuffIndicator.MARK;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.75f, 0.35f, 1f);
		}

		@Override
		public String name() {
			return ModLang.t("Soul Siphon", "ตราสูบวิญญาณ");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Slaying this enemy before the mark fades reduces all Essence Combat CDs by 4.",
					"หากสังหารศัตรูนี้ก่อนตราหายไป จะลดคูลดาวน์แกนทั้งหมดลง 4 จังหวะสู้");
		}
	}

	/**
	 * Safe cinder burn that damages HP directly WITHOUT burning scrolls in backpack.
	 * Used by Ash Knight monster and Ash Knight Essence's Ashen Cleave.
	 */
	public static class AshBurn extends Buff {
		{
			type = buffType.NEGATIVE;
		}

		private int turnsLeft = 2;
		private static final String TURNS_LEFT = "ash_turns";

		public static void apply(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch, int turns) {
			if (ch == null || !ch.isAlive()) return;
			AshBurn b = Buff.affect(ch, AshBurn.class);
			b.turnsLeft = Math.max(b.turnsLeft, turns);
		}

		@Override
		public boolean act() {
			if (target == null || !target.isAlive()) {
				detach();
				return true;
			}
			if (Dungeon.level != null && target.pos >= 0 && target.pos < Dungeon.level.water.length
					&& Dungeon.level.water[target.pos]) {
				detach();
				return true;
			}
			int dmg = Math.max(2, Math.round(target.HT * 0.04f));
			if (target instanceof Hero) {
				target.HP = Math.max(1, target.HP - dmg);
				if (target.sprite != null) target.sprite.showStatus(CharSprite.NEGATIVE, "-" + dmg);
			} else {
				target.damage(dmg, this);
			}
			turnsLeft--;
			if (turnsLeft <= 0) {
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.FIRE;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.85f, 0.35f, 0.15f);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(turnsLeft);
		}

		@Override
		public String name() {
			return ModLang.t("Ash Burn", "เผาไหม้เถ้าถ่าน");
		}

		@Override
		public String desc() {
			return ModLang.t(
					"Cinders sear your flesh (" + turnsLeft + "t) without burning scrolls. Extinguished by water.",
					"เถ้าถ่านร้อนแผดเผาเนื้อหนัง (" + turnsLeft + " เทิร์น) โดยไม่เผาคัมภีร์ในกระเป๋า ดับลงเมื่อเดินลงน้ำ");
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TURNS_LEFT, turnsLeft);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			turnsLeft = Math.max(1, bundle.getInt(TURNS_LEFT));
		}
	}
}
