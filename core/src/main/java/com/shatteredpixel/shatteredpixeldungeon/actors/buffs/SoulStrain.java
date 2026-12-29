/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * Hardcore Skill Overheat / Soul Strain gauge (0..6).
 * Decays by 1 point every 3 turns.
 * - 0..3: Normal
 * - 4..5: Strained (next skill HP/Hunger cost x1.5)
 * - 6+: Backlash! Deals 15% Max HP TRUE damage (can kill!), Silences skills for 5 turns, resets gauge.
 */
public class SoulStrain extends Buff {

	public static final int MAX_STRAIN = 6;
	public static final int STRAINED_THRESHOLD = 4;
	public static final int DECAY_INTERVAL = 3;
	public static final int SILENCE_DURATION = 5;

	{
		type = buffType.NEGATIVE;
		revivePersists = false;
	}

	private int strain = 0;
	private int decayTimer = 0;

	private static final String STRAIN = "strain";
	private static final String DECAY_TIMER = "decay_timer";

	public static SoulStrain get(Hero hero) {
		if (hero == null) return null;
		SoulStrain s = hero.buff(SoulStrain.class);
		if (s == null) {
			s = Buff.affect(hero, SoulStrain.class);
		}
		return s;
	}

	public static SoulStrain peek(Hero hero) {
		return hero == null ? null : hero.buff(SoulStrain.class);
	}

	public static int current(Hero hero) {
		SoulStrain s = peek(hero);
		return s == null ? 0 : s.strain;
	}

	public static float costMultiplier(Hero hero) {
		return current(hero) >= STRAINED_THRESHOLD ? 1.5f : 1.0f;
	}

	public static boolean isSilenced(Hero hero) {
		return hero != null && hero.buff(HardcoreSkillBuffs.Silenced.class) != null;
	}

	public static boolean checkCanCast(Hero hero) {
		if (hero == null || !hero.isAlive()) return false;
		if (isSilenced(hero)) {
			HardcoreSkillBuffs.Silenced sil = hero.buff(HardcoreSkillBuffs.Silenced.class);
			int left = sil != null ? (int) Math.ceil(sil.cooldown()) : 1;
			GLog.n(ModLang.t(
					"SILENCED! You cannot cast Essence or Arcane skills for " + left + " more turn(s)!",
					"ถูกใบ้! ไม่สามารถใช้สกิลแกนหรือเวทได้อีก " + left + " เทิร์น!"));
			return false;
		}
		return true;
	}

	/**
	 * Adds strain points after a skill cast. Triggers Backlash if strain reaches 6+.
	 * Backlash IS allowed to kill the player.
	 */
	public static void addStrain(Hero hero, int points) {
		if (hero == null || !hero.isAlive() || points <= 0) return;
		SoulStrain s = get(hero);
		s.strain += points;
		s.decayTimer = 0;

		if (s.strain >= MAX_STRAIN) {
			s.strain = 0;
			int dmg = Math.max(1, Math.round(hero.HT * 0.15f));
			if (hero.sprite != null) {
				hero.sprite.showStatus(CharSprite.NEGATIVE, ModLang.t("BACKLASH!", "พลังตีกลับ!"));
				hero.sprite.emitter().burst(Speck.factory(Speck.RED_LIGHT), 12);
			}
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			GLog.n(ModLang.t(
					"SOUL STRAIN BACKLASH! Overloading your skills tears through your body for " + dmg + " damage and Silences you for 5 turns!",
					"พลังตีกลับ (BACKLASH)! การฝืนใช้สกิลต่อเนื่องฉีกร่างคุณ " + dmg + " ดาเมจ และติดใบ้ 5 เทิร์น!"));
			Buff.prolong(hero, HardcoreSkillBuffs.Silenced.class, SILENCE_DURATION);
			hero.damage(dmg, s);
			BuffIndicator.refreshHero();
			return;
		}

		if (s.strain >= STRAINED_THRESHOLD) {
			GLog.w(ModLang.t(
					"Soul Strain [" + s.strain + "/" + MAX_STRAIN + "] STRAINED! Next skill costs 1.5× HP/Hunger. Reach 6 for Backlash!",
					"ภาระวิญญาณ [" + s.strain + "/" + MAX_STRAIN + "] เครียดจัด! สกิลถัดไปจ่ายต้นทุน 1.5× หากถึง 6 จะเกิด Backlash!"));
		}
		BuffIndicator.refreshHero();
	}

	public static void reduce(Hero hero, int amount) {
		if (hero == null || amount <= 0) return;
		SoulStrain s = peek(hero);
		if (s == null || s.strain <= 0) return;
		s.strain = Math.max(0, s.strain - amount);
		if (s.strain <= 0) {
			s.detach();
		}
		BuffIndicator.refreshHero();
	}

	@Override
	public boolean act() {
		if (strain > 0) {
			decayTimer++;
			if (decayTimer >= DECAY_INTERVAL) {
				decayTimer = 0;
				strain--;
				BuffIndicator.refreshHero();
				if (strain <= 0) {
					detach();
					return true;
				}
			}
		} else {
			detach();
			return true;
		}
		spend(TICK);
		return true;
	}

	@Override
	public int icon() {
		return strain > 0 ? BuffIndicator.HEX : BuffIndicator.NONE;
	}

	@Override
	public void tintIcon(Image icon) {
		if (strain >= STRAINED_THRESHOLD) {
			icon.hardlight(1f, 0.25f, 0.25f);
		} else {
			icon.hardlight(0.85f, 0.55f, 1f);
		}
	}

	@Override
	public String iconTextDisplay() {
		return strain + "/" + MAX_STRAIN;
	}

	@Override
	public String name() {
		return strain >= STRAINED_THRESHOLD
				? ModLang.t("Soul Strain (STRAINED)", "ภาระวิญญาณ (เครียดจัด)")
				: ModLang.t("Soul Strain", "ภาระวิญญาณ");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Current Strain: " + strain + "/" + MAX_STRAIN + " (decays 1 every 3 turns).\n"
						+ "At 4–5: Skill HP & Hunger costs increase by 1.5×.\n"
						+ "At 6+: BACKLASH deals 15% Max HP damage (lethal!) and Silences skills for 5 turns.",
				"ภาระวิญญาณปัจจุบัน: " + strain + "/" + MAX_STRAIN + " (ลด 1 แต้มทุก 3 เทิร์น)\n"
						+ "ระดับ 4–5: ต้นทุน HP และความหิวของสกิลเพิ่มเป็น 1.5×\n"
						+ "ระดับ 6+: พลังตีกลับ (BACKLASH) ทำดาเมจ 15% Max HP (ตายได้จริง!) และใบ้สกิล 5 เทิร์น");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(STRAIN, strain);
		bundle.put(DECAY_TIMER, decayTimer);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		strain = Math.max(0, bundle.getInt(STRAIN));
		decayTimer = Math.max(0, bundle.getInt(DECAY_TIMER));
	}
}
