/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class MonsterEssence extends Item {

	public static final String AC_ABSORB = "ABSORB";

	public EssenceType essenceType = EssenceType.RAT;

	private static final String ESSENCE_TYPE = "essence_type";

	public MonsterEssence() {
		this(EssenceType.RAT);
	}

	public MonsterEssence(EssenceType type) {
		this.essenceType = type != null ? type : EssenceType.RAT;
		this.image = this.essenceType.spriteIcon;
		this.defaultAction = AC_ABSORB;
		this.stackable = false;
	}

	@Override
	public int image() {
		if (!isIdentified()) {
			return ItemSpriteSheet.SHARD;
		}
		return essenceType != null ? essenceType.spriteIcon : super.image();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (!isIdentified()) {
			return new ItemSprite.Glowing(0x9988BB, 0.75f);
		}
		return new ItemSprite.Glowing(essenceType.rankColor(), 0.6f);
	}

	@Override
	public String name() {
		if (!isIdentified()) {
			return ModLang.t("Unidentified Monster Essence", "แกนมอนสเตอร์ปริศนา");
		}
		return ModLang.t("[Rank " + essenceType.rank + "] ", "[ระดับ " + essenceType.rank + "] ") + essenceType.localizedName();
	}

	@Override
	public String info() {
		if (!isIdentified()) {
			StringBuilder sb = new StringBuilder();
			sb.append(ModLang.t(
					"An unappraised Monster Essence crystal pulsing with unstable soul energy. Its rank, stat bonuses, passive trait, and active skill remain hidden until identified with a _Scroll of Identify_ or a _Well of Awareness_.\n\n"
							+ "_High Risk:_ You may swallow it blind to discover what it is, or sell it unappraised in Rafdonia for a flat " + value() + " Gold.",
					"ผลึกแกนมอนสเตอร์ที่ยังไม่ผ่านการประเมิน เปล่งพลังงานวิญญาณอันลึกลับ ระดับ สเตตัส สกิลติดตัว และสกิลกดใช้จะถูกซ่อนไว้จนกว่าจะระบุด้วย _คัมภีร์ระบุไอเทม (Scroll of Identify)_ หรือ _บ่อน้ำแห่งการหยั่งรู้_\n\n"
							+ "_เสี่ยงดวง:_ คุณสามารถกลืนกินโดยไม่รู้ข้อมูลได้ทันที หรือขายแบบยังไม่ประเมินในเมืองราฟโดเนียในราคาคงที่ " + value() + " ทอง"));
			if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE) {
				sb.append(ModLang.t(
						"\n\n_Mage Restriction:_ Your arcane circuits reject Monster Essences. Sell it unappraised for " + value() + " Gold (identifying with a Scroll is usually only profitable for high-rank Essences).",
						"\n\n_ข้อจำกัดจอมเวท:_ วงจรเวทของคุณไม่สามารถดูดซับแกนมอนสเตอร์ได้ สามารถขายแบบยังไม่ประเมินเพื่อรับ " + value() + " ทองได้เลย (การซื้อคัมภีร์ระบุมาประเมินก่อนมักคุ้มเฉพาะแกนระดับสูง)"));
			}
			return sb.toString();
		}
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"A crystallized monster soul left behind in the Labyrinth. Swallow it to permanently bind its power into your Soul Vessel, or sell it to the Rafdonia Merchant.\n\n",
				"ผลึกวิญญาณมอนสเตอร์ที่หลงเหลืออยู่ในเขาวงกต กลืนกินเพื่อผนึกพลังเข้าสู่ภาชนะวิญญาณอย่างถาวร หรือนำไปขายให้พ่อค้าเมืองราฟโดเนีย\n\n"));
		sb.append(ModLang.t("Rank: ", "ระดับ: ")).append(essenceType.rank).append("\n");
		sb.append(ModLang.t("Stats: ", "สเตตัส: ")).append(essenceType.statSummary()).append("\n");
		sb.append(ModLang.t("Passive - ", "ติดตัว - ")).append(essenceType.localizedPassiveName())
				.append(": ").append(essenceType.localizedPassiveDesc());
		if (essenceType.hasActiveSkill()) {
			sb.append(ModLang.t("\nActive - ", "\nสกิลกดใช้ - ")).append(essenceType.localizedActiveName())
					.append(" (CD ").append(essenceType.activeCooldown).append("t): ")
					.append(essenceType.localizedActiveDesc());
		}
		if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.MAGE) {
			sb.append(ModLang.t(
					"\n\n_Mage Restriction:_ Your arcane circuits reject Monster Essences. Sell this crystal to the Rafdonia Merchant for " + value() + " Gold, and channel your Arcane Grimoire spells instead!",
					"\n\n_ข้อจำกัดจอมเวท:_ วงจรเวทของคุณต่อต้านแกนมอนสเตอร์ ไม่สามารถดูดซับได้ นำไปขายให้พ่อค้าเมืองราฟโดเนียเพื่อรับ " + value() + " ทอง และใช้สกิลจากคัมภีร์วงแหวนเวทแทน!"));
		}
		return sb.toString();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (HeroEssences.canAbsorbEssences(hero)) {
			actions.add(AC_ABSORB);
		}
		return actions;
	}

	@Override
	public String defaultAction() {
		if (Dungeon.hero != null && !HeroEssences.canAbsorbEssences(Dungeon.hero)) {
			return null;
		}
		return super.defaultAction();
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_ABSORB.equals(action)) {
			return ModLang.t("ABSORB", "ดูดซับ");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ABSORB.equals(action)) {
			if (!HeroEssences.canAbsorbEssences(hero)) {
				GLog.w(ModLang.t(
						"A Mage's arcane circuits cannot absorb Monster Essences! Sell it in Rafdonia Market and unlock Arcane Circle spells by leveling up.",
						"วงจรเวทของจอมเวทไม่สามารถดูดซับแกนมอนสเตอร์ได้! นำไปขายที่ตลาดเมืองราฟโดเนีย และอัปเลเวลเพื่อปลดล็อกคาถาวงแหวนเวทแทน"));
				return;
			}
			boolean wasIdentified = isIdentified();
			HeroEssences he = HeroEssences.get(hero);
			if (he.has(essenceType)) {
				if (!wasIdentified) {
					identify();
				}
				GLog.w(ModLang.t(
						"You have already absorbed " + essenceType.displayName + ". Sell duplicates in Rafdonia!",
						"คุณดูดซับ " + essenceType.localizedName() + " ไปแล้ว นำชิ้นซ้ำไปขายในเมืองราฟโดเนียได้!"));
				return;
			}
			if (he.count() >= he.maxSlots(hero)) {
				int nextLvl = he.nextSlotLevel(hero);
				String lvlHintEn = nextLvl > 0 ? "Reach Lv." + nextLvl + " for +1 slot, " : "";
				String lvlHintTh = nextLvl > 0 ? "อัปถึงเลเวล " + nextLvl + " เพื่อเพิ่มสล็อต, " : "";
				GLog.w(ModLang.t(
						"Your Soul Vessel is full (" + he.count() + "/" + he.maxSlots(hero)
								+ " slots)! " + lvlHintEn + "extract an Essence at the Rafdonia Extraction Altar (500g) or with an Essence Extractor, or purify it at the Guild Hall (50g).",
						"แกนที่ดูดซับเต็มแล้ว (" + he.count() + "/" + he.maxSlots(hero)
								+ " สล็อต)! " + lvlHintTh + "ถอดแกนคืนเป็นผลึกที่แท่นสกัดแกนในเมือง (500 ทอง) หรือใช้ผลึกสกัดแกนพกพา หรือลบออกที่กิลด์ (50 ทอง)"));
				return;
			}

			if (he.absorb(hero, essenceType)) {
				detach(hero.belongings.backpack);
				hero.spend(1f);
				hero.busy();
				hero.sprite.operate(hero.pos);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);

				String msg;
				if (!wasIdentified) {
					com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HardcoreSkillBuffs.SoulRejection.apply(hero);
					msg = ModLang.t(
							"You swallowed the mysterious crystal... It was [Rank " + essenceType.rank + "] " + essenceType.displayName + "! (" + essenceType.statSummary() + ") — SOUL REJECTION strikes (-15% Max HP until 3 kills, Weakness/Vulnerable 8t)!",
							"คุณเสี่ยงกลืนกินผลึกปริศนา... มันคือ [ระดับ " + essenceType.rank + "] " + essenceType.localizedName() + "! (" + essenceType.statSummary() + ") — ติดอาการต่อต้านวิญญาณ (-15% Max HP จนกว่าจะฆ่า 3 ตัว, อ่อนแอ/เปราะบาง 8t)!");
				} else {
					msg = ModLang.t(
							"Absorbed [Rank " + essenceType.rank + "] " + essenceType.displayName + "! (" + essenceType.statSummary() + ")",
							"ดูดซับ [ระดับ " + essenceType.rank + "] " + essenceType.localizedName() + " สำเร็จ! (" + essenceType.statSummary() + ")");
				}
				if (essenceType.hasActiveSkill()) {
					msg += ModLang.t(
							" Unlocked active skill: " + essenceType.activeName + "!",
							" ปลดล็อกสกิลกดใช้: " + essenceType.localizedActiveName() + "!");
				}
				GLog.p(msg);
			}
		}
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return isIdentified() ? essenceType.sellValue() : 40;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ESSENCE_TYPE, essenceType.name());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(ESSENCE_TYPE)) {
			try {
				essenceType = EssenceType.valueOf(bundle.getString(ESSENCE_TYPE));
			} catch (IllegalArgumentException e) {
				essenceType = EssenceType.RAT;
			}
		}
		image = essenceType.spriteIcon;
	}
}
