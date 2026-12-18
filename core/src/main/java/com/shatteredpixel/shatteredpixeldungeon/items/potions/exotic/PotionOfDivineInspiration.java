/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.StatusPane;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndHero;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class PotionOfDivineInspiration extends ExoticPotion {
	
	{
		icon = ItemSpriteSheet.Icons.POTION_DIVINE;

		talentFactor = 2f;
	}

	@Override
	public void apply(Hero hero) {
		identify();

		GameScene.showlevelUpStars();
		Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.3f, 0.7f, 1.2f);
		Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.6f, 0.7f, 1.2f);
		if (hero.sprite != null) {
			new Flare(6, 32).color(0xFFFF00, true).show(hero.sprite, 2f);
		}

		if (hero.heroClass == HeroClass.MAGE) {
			MageArcaneSkills skills = MageArcaneSkills.get(hero);
			if (skills != null) {
				skills.addBonusPoints(hero, 2);
			}
			StatusPane.talentBlink = 10f;
			WndHero.lastIdx = 1;
			GLog.p(ModLang.t(
					"Divine inspiration surges through your mind! Gained +2 permanent bonus Mage skill points!",
					"แรงบันดาลใจจากทวยเทพหลั่งไหลเข้าสู่จิตใจ! ได้รับแต้มสกิลเวทโบนัส +2 แต้มถาวร!"));
		} else {
			HeroEssences he = HeroEssences.get(hero);
			if (he != null && he.addBonusSlot(hero)) {
				StatusPane.talentBlink = 10f;
				WndHero.lastIdx = 1;
				GLog.p(ModLang.t(
						"Divine inspiration expands your Soul Vessel! Permanently awakened +1 Essence Slot (" + he.maxSlots(hero) + " total)!",
						"แรงบันดาลใจจากทวยเทพขยายภาชนะวิญญาณของคุณ! ปลดล็อกสล็อตแกนโบนัสถาวร +1 ช่อง (รวม " + he.maxSlots(hero) + " ช่อง)!"));
			} else {
				int shield = Math.max(25, hero.HT / 2);
				Buff.affect(hero, Barrier.class).incShield(shield);
				Buff.prolong(hero, Bless.class, 25f);
				Buff.prolong(hero, Haste.class, 15f);
				GLog.p(ModLang.t(
						"Your Soul Vessel is already at peak resonance! The divine power shields you (+" + shield + " Barrier) and grants Bless & Haste instead!",
						"ภาชนะวิญญาณของคุณถึงขีดสุดแล้ว! พลังศักดิ์สิทธิ์จึงแปรเปลี่ยนเป็นโล่ป้องกัน (+" + shield + ") พร้อมบัฟอวยพรและเร่งความเร็วแทน!"));
			}
		}
	}

	@Override
	public String desc() {
		if (!isKnown()) return super.desc();
		return ModLang.t(
				"This radiant elixir channels divine inspiration directly into your soul.\n\n"
						+ "For the _Mage_, drinking it grants _+2 permanent bonus Mage Skill Points_.\n"
						+ "For _all other classes_, drinking it permanently awakens _+1 bonus Essence Slot_ (up to +2 bonus slots total). If already at peak resonance, it grants a powerful Barrier, Bless, and Haste instead.",
				"น้ำยาศักดิ์สิทธิ์ที่ถ่ายทอดแรงบันดาลใจจากทวยเทพเข้าสู่จิตวิญญาณของคุณ\n\n"
						+ "สำหรับ_จอมเวท_ จะได้รับ_แต้มสกิลเวทโบนัส +2 แต้มถาวร_\n"
						+ "สำหรับ_อาชีพอื่นทั้งหมด_ จะปลดล็อก_สล็อตแกนโบนัส +1 ช่องถาวร_ (สูงสุด +2 ช่อง) หากขยายเต็มขีดจำกัดแล้วจะมอบโล่ป้องกัน บัฟอวยพร และเร่งความเร็วอย่างมหาศาลแทน");
	}

	public static class DivineInspirationTracker extends Buff {

		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}

		private boolean[] boostedTiers = new boolean[5];

		private static final String BOOSTED_TIERS = "boosted_tiers";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(BOOSTED_TIERS, boostedTiers);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			boostedTiers = bundle.getBooleanArray(BOOSTED_TIERS);
		}

		public void setBoosted( int tier ){
			boostedTiers[tier] = true;
		}

		public boolean isBoosted( int tier ){
			return boostedTiers[tier];
		}

	}
	
}
