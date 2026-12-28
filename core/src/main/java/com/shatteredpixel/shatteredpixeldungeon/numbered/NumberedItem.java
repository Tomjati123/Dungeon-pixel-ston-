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
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barkskin;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.essence.HeroEssences;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class NumberedItem extends Item {

	public static final String AC_ATTUNE = "ATTUNE";
	public static final String AC_UNATTUNE = "UNATTUNE";
	public static final String AC_USE = "USE";

	public NumberedItemType relicType = NumberedItemType.NO_9104_SPYGLASS;
	public boolean attuned = false;
	public int cooldown = 0;
	public int cheatDeathCooldown = 0;
	public int passiveCounter = 0;

	private static final String RELIC_TYPE = "relic_type";
	private static final String ATTUNED = "attuned";
	private static final String COOLDOWN = "cooldown";
	private static final String CHEAT_CD = "cheat_death_cd";
	private static final String PASSIVE_COUNTER = "passive_counter";

	public NumberedItem() {
		this(NumberedItemType.NO_9104_SPYGLASS);
	}

	public NumberedItem(NumberedItemType type) {
		this.relicType = type != null ? type : NumberedItemType.NO_9104_SPYGLASS;
		this.image = this.relicType.spriteIcon;
		this.stackable = false;
		this.bones = false;
		refreshDefaultAction();
	}

	public void refreshDefaultAction() {
		if (attuned && relicType.hasActiveSkill()) {
			defaultAction = AC_USE;
		} else if (!attuned) {
			defaultAction = AC_ATTUNE;
		} else {
			defaultAction = null;
		}
	}

	@Override
	public int image() {
		return relicType != null ? relicType.spriteIcon : super.image();
	}

	@Override
	public ItemSprite.Glowing glowing() {
		if (!isIdentified()) {
			return new ItemSprite.Glowing(0xBBBB99, attuned ? 0.4f : 0.85f);
		}
		return new ItemSprite.Glowing(relicType.glowColor, attuned ? 0.35f : 0.85f);
	}

	@Override
	public String name() {
		if (!isIdentified()) {
			return ModLang.t("Unidentified Numbered Relic", "รีลิกหมายเลขปริศนา") + (attuned ? " [ON]" : "");
		}
		return relicType.fullTitle() + (attuned ? " [ON]" : "");
	}

	@Override
	public String status() {
		if (attuned) {
			if (relicType.hasActiveSkill() && cooldown > 0) {
				return Integer.toString(cooldown);
			}
			if (isIdentified() && relicType == NumberedItemType.NO_0109_DEATHLESS_CROWN && cheatDeathCooldown > 0) {
				return "CD";
			}
			return "ON";
		}
		return isIdentified() ? relicType.shortTag() : "???";
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		int used = hero != null ? HeroNumberedItems.attunedCount(hero) : 0;
		int max = hero != null ? HeroNumberedItems.maxAttuned(hero) : 2;

		if (!isIdentified()) {
			StringBuilder sb = new StringBuilder();
			sb.append(ModLang.t(
					"An unappraised Numbered Relic from the Labyrinth. Its serial number, grade, powers, and hidden trade-offs are unknown until identified with a _Scroll of Identify_ or a _Well of Awareness_.\n\n",
					"รีลิกหมายเลขจากเขาวงกตที่ยังไม่ผ่านการประเมิน หมายเลข ระดับ ความสามารถ และผลข้างเคียงที่ซ่อนอยู่จะไม่ถูกเปิดเผยจนกว่าจะระบุด้วย _คัมภีร์ระบุไอเทม (Scroll of Identify)_ หรือ _บ่อน้ำแห่งการหยั่งรู้_\n\n"));
			sb.append(ModLang.t("Status: ", "สถานะ: "))
					.append(attuned
							? ModLang.t("_ATTUNED (Active - Unknown Effects)_", "_เชื่อมพลังแล้ว (กำลังทำงาน - ไม่ทราบผล)_")
							: ModLang.t("Unattuned (Inactive)", "ยังไม่เชื่อมพลัง"))
					.append(ModLang.t("  [Slots: ", "  [สล็อต: ")).append(used).append("/").append(max).append("]\n\n");
			sb.append(ModLang.t(
					"_High Risk:_ You may attune and test this relic blind, though dangerous trade-offs may take effect immediately. Unappraised relics sell for only " + value() + " Gold.",
					"_เสี่ยงดวง:_ คุณสามารถเชื่อมพลังเพื่อทดลองใช้งานโดยไม่ระบุได้ แต่ผลข้างเคียงอันตรายอาจทำงานทันที รีลิกที่ยังไม่ระบุขายได้เพียง " + value() + " ทอง"));
			if (attuned && relicType.hasActiveSkill() && cooldown > 0) {
				sb.append(ModLang.t("\n\n(Unknown active skill recharging: " + cooldown + " turns)", "\n\n(สกิลปริศนากำลังคูลดาวน์: " + cooldown + " เทิร์น)"));
			}
			return sb.toString();
		}

		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"A one-of-a-kind Numbered Relic stamped _" + relicType.code() + "_. Only one of each number can ever appear in a single expedition!\n\n",
				"รีลิกหมายเลขหนึ่งเดียวที่มีตราประทับ _" + relicType.code() + "_ แต่ละหมายเลขจะปรากฏได้เพียงชิ้นเดียวต่อการเล่นหนึ่งรอบ!\n\n"));
		sb.append(ModLang.t("Grade: ", "ระดับ: ")).append(relicType.tierLabel()).append("\n");
		sb.append(ModLang.t("Status: ", "สถานะ: "))
				.append(attuned
						? ModLang.t("_ATTUNED (Active)_", "_เชื่อมพลังแล้ว (ทำงาน)_")
						: ModLang.t("Unattuned (Inactive)", "ยังไม่เชื่อมพลัง"))
				.append(ModLang.t("  [Slots: ", "  [สล็อต: ")).append(used).append("/").append(max).append("]\n\n");
		sb.append(ModLang.t("Effect: ", "ความสามารถ: ")).append(relicType.localizedEffect());
		if (relicType.tradeoffDesc != null) {
			sb.append(ModLang.t("\nTrade-off: ", "\nผลข้างเคียง: ")).append(relicType.localizedTradeoff());
		}
		if (relicType.hasActiveSkill()) {
			sb.append(ModLang.t("\n\nActive - _", "\n\nสกิลกดใช้ - _")).append(relicType.localizedActiveName())
					.append("_ (CD ").append(relicType.activeCooldown).append("t): ").append(relicType.localizedActiveDesc());
			if (cooldown > 0) {
				sb.append(ModLang.t("\n(Cooldown remaining: " + cooldown + " turns)", "\n(คูลดาวน์คงเหลือ: " + cooldown + " เทิร์น)"));
			}
		}
		if (relicType == NumberedItemType.NO_0109_DEATHLESS_CROWN && cheatDeathCooldown > 0) {
			sb.append(ModLang.t(
					"\n\n(Deathless Ward recharging: " + cheatDeathCooldown + " turns)",
					"\n\n(เกราะอมตะกำลังชาร์จใหม่: " + cheatDeathCooldown + " เทิร์น)"));
		}
		sb.append(ModLang.t(
				"\n\n_(You can currently attune up to " + max + " Numbered Items: 2 base, 3 at Level 15, +1 at Explorer Rank S. Unattune before dropping or selling.)_",
				"\n\n_(เชื่อมพลังพร้อมกันได้สูงสุด " + max + " ชิ้น: พื้นฐาน 2, เลเวล 15 เป็น 3, แรงก์ S +1 ต้องถอดเชื่อมพลังก่อนทิ้งหรือขาย)_"));
		return sb.toString();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (attuned) {
			if (relicType.hasActiveSkill()) {
				actions.add(AC_USE);
			}
			actions.add(AC_UNATTUNE);
			actions.remove(AC_DROP);
			actions.remove(AC_THROW);
		} else {
			actions.add(AC_ATTUNE);
		}
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_ATTUNE.equals(action)) return ModLang.t("ATTUNE", "เชื่อมพลัง");
		if (AC_UNATTUNE.equals(action)) return ModLang.t("UNATTUNE", "ถอดเชื่อมพลัง");
		if (AC_USE.equals(action)) return isIdentified() ? ModLang.t("USE", "ใช้สกิล") : ModLang.t("USE ???", "ใช้สกิล ???");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_ATTUNE.equals(action)) {
			if (attuned) return;
			int max = HeroNumberedItems.maxAttuned(hero);
			int cur = HeroNumberedItems.attunedCount(hero);
			if (cur >= max) {
				GLog.w(ModLang.t(
						"You can only attune " + max + " Numbered Items at once (" + cur + "/" + max + ")! Unattune one first, or reach Level 15 for a 3rd slot.",
						"เชื่อมพลังนัมเบอร์ไอเทมพร้อมกันได้สูงสุด " + max + " ชิ้น (" + cur + "/" + max + ")! ถอดชิ้นเก่าก่อน หรืออัปเลเวล 15 / แรงก์ S เพื่อเพิ่มสล็อต"));
				return;
			}
			attuned = true;
			refreshDefaultAction();
			hero.updateHT(false);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			updateQuickslot();
			String display = isIdentified() ? relicType.fullTitle() : ModLang.t("Unidentified Numbered Relic", "รีลิกหมายเลขปริศนา");
			if (!isIdentified() && relicType.tradeoffDesc != null) {
				Buff.prolong(hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo.class, 3f);
				Buff.prolong(hero, Weakness.class, 3f);
				GLog.w(ModLang.t(
						"Backlash! Attuning an unappraised relic with a hidden trade-off leaves you reeling (Vertigo/Weakness 3t)!",
						"พลังตีกลับ! การเชื่อมพลังรีลิกปริศนาที่มีผลข้างเคียงทำให้คุณมึนงงและอ่อนแอ 3 เทิร์น!"));
			}
			GLog.p(ModLang.t(
					"Attuned " + display + "! (" + (cur + 1) + "/" + max + " slots)",
					"เชื่อมพลัง " + display + " แล้ว! (" + (cur + 1) + "/" + max + " สล็อต)"));
			hero.spendAndNext(Actor.TICK);
		} else if (AC_UNATTUNE.equals(action)) {
			if (!attuned) return;
			String display = isIdentified() ? relicType.fullTitle() : ModLang.t("Unidentified Numbered Relic", "รีลิกหมายเลขปริศนา");
			if (relicType.extraEssenceSlots > 0) {
				HeroEssences he = HeroEssences.peek(hero);
				int newMax = he != null ? he.maxSlots(hero) - relicType.extraEssenceSlots : 0;
				if (he != null && he.count() > newMax) {
					GLog.w(ModLang.t(
							"Cannot unattune " + display + " while holding "
									+ he.count() + "/" + newMax + " Essences! Purify an Essence in Rafdonia first.",
							"ไม่สามารถถอด " + display + " ได้ขณะถือเอสเซนส์เกินโควตา ("
									+ he.count() + "/" + newMax + ") กรุณาชำระล้างเอสเซนส์ในเมืองราฟโดเนียก่อน"));
					return;
				}
			}
			attuned = false;
			refreshDefaultAction();
			hero.updateHT(false);
			Sample.INSTANCE.play(Assets.Sounds.READ);
			updateQuickslot();
			GLog.i(ModLang.t("Unattuned " + display + ".", "ถอดเชื่อมพลัง " + display + " แล้ว"));
			hero.spendAndNext(Actor.TICK);
		} else if (AC_USE.equals(action)) {
			if (!attuned) {
				String display = isIdentified() ? relicType.fullTitle() : ModLang.t("Unidentified Numbered Relic", "รีลิกหมายเลขปริศนา");
				GLog.w(ModLang.t(
						"You must ATTUNE " + display + " before using its active ability!",
						"ต้องกดเชื่อมพลัง " + display + " ก่อนจึงจะใช้สกิลได้!"));
				return;
			}
			castActive(hero);
		}
	}

	private void castActive(Hero hero) {
		if (!relicType.hasActiveSkill()) return;
		if (cooldown > 0) {
			String skillLabel = isIdentified()
					? ModLang.t(relicType.activeName, relicType.localizedActiveName())
					: ModLang.t("Unknown relic skill", "สกิลรีลิกปริศนา");
			GLog.w(ModLang.t(
					skillLabel + " is recharging (" + cooldown + " turns left).",
					skillLabel + " กำลังคูลดาวน์ (เหลืออีก " + cooldown + " เทิร์น)"));
			return;
		}

		int lvl = hero.lvl;
		switch (relicType) {
			case NO_9104_SPYGLASS:
				Buff.prolong(hero, MindVision.class, 6f);
				Dungeon.observe();
				Sample.INSTANCE.play(Assets.Sounds.SCAN);
				GLog.p(ModLang.t(
						relicType.code() + " Scan Perimeter! All enemies on this floor are revealed!",
						relicType.code() + " สแกนพื้นที่! เผยตำแหน่งศัตรูทั้งหมดในชั้นนี้แล้ว!"));
				break;

			case NO_4880_BLOOD_VIAL: {
				int cost = Math.max(1, Math.round(hero.HP * 0.15f));
				if (hero.HP <= cost) {
					GLog.w(ModLang.t("Your health is too low to trigger Blood Surge!", "พลังชีวิตของคุณต่ำเกินกว่าจะใช้โลหิตพลุ่งพล่าน!"));
					return;
				}
				hero.HP -= cost;
				int shield = Math.max(8, Math.round(hero.HT * 0.30f));
				Buff.affect(hero, Barrier.class).incShield(shield);
				Buff.prolong(hero, Adrenaline.class, 6f);
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
				Sample.INSTANCE.play(Assets.Sounds.DRINK);
				GLog.p(ModLang.t(
						relicType.code() + " Blood Surge! Sacrificed " + cost + " HP for +" + shield + " Barrier & Adrenaline!",
						relicType.code() + " โลหิตพลุ่งพล่าน! สังเวย " + cost + " HP แลกโล่ป้องกัน +" + shield + " และอะดรีนาลีน!"));
				break;
			}

			case NO_2904_AEGIS_STONE:
				Barkskin.conditionallyAppend(hero, 6 + lvl / 2, 2);
				Buff.affect(hero, Barrier.class).incShield(16 + lvl);
				Buff.prolong(hero, Roots.class, 2f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.ROCK), 10);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
				GLog.p(ModLang.t(
						relicType.code() + " Fortress Stance! You brace into an immovable wall!",
						relicType.code() + " ท่าปราการเหล็ก! คุณตั้งมั่นดุจกำแพงที่ไม่อาจสั่นคลอน!"));
				break;

			case NO_1842_ABYSS_EYE:
				Buff.prolong(hero, MindVision.class, 10f);
				Buff.prolong(hero, Awareness.class, 10f);
				Dungeon.observe();
				Sample.INSTANCE.play(Assets.Sounds.SCAN);
				GLog.p(ModLang.t(
						relicType.code() + " Abyssal Sight! Foes, traps, and secrets lay bare before you!",
						relicType.code() + " เนตรห้วงเหว! เผยศัตรู กับดัก และความลับทั้งหมดตรงหน้าคุณ!"));
				break;

			case NO_0912_CHRONOS_SUNDIAL:
				Buff.prolong(hero, Haste.class, 8f);
				Buff.prolong(hero, Invisibility.class, 4f);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 10);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				GLog.p(ModLang.t(
						relicType.code() + " Time Warp! Time bends around you!",
						relicType.code() + " บิดเบือนกาลเวลา! ห้วงเวลารอบตัวคุณแปรเปลี่ยน!"));
				break;

			case NO_0648_CALAMITY_CENSER:
				Sample.INSTANCE.play(Assets.Sounds.CURSED);
				CellEmitter.center(hero.pos).burst(ShadowParticle.CURSE, 14);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
						m.damage(Random.NormalIntRange(18 + lvl, 24 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.prolong(m, Vulnerable.class, 8f);
							Buff.prolong(m, Weakness.class, 8f);
						}
					}
				}
				GLog.p(ModLang.t(
						relicType.code() + " Calamity Burst! Ruinous smoke engulfs every foe in sight!",
						relicType.code() + " ระเบิดมหาวิบัติ! ควันแห่งหายนะปกคลุมศัตรูทุกตัวในสายตา!"));
				break;

			case NO_0377_TITAN_GAUNTLET:
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 16);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.distance(hero.pos, m.pos) <= 2) {
						m.damage(Random.NormalIntRange(15 + lvl, 22 + 2 * lvl), hero);
						if (m.isAlive()) {
							Buff.prolong(m, Paralysis.class, 3f);
						}
					}
				}
				GLog.p(ModLang.t(
						relicType.code() + " Earthshaker Slam! Shockwaves shatter and stun nearby foes!",
						relicType.code() + " ทุบปฐพีสั่นสะเทือน! คลื่นกระแทกบดขยี้และทำให้ศัตรูใกล้เคียงติดอัมพาต!"));
				break;

			default:
				return;
		}

		cooldown = relicType.activeCooldown;
		updateQuickslot();
		hero.spendAndNext(Actor.TICK);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public int value() {
		return isIdentified() ? relicType.sellPrice : 50;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RELIC_TYPE, relicType.name());
		bundle.put(ATTUNED, attuned);
		bundle.put(COOLDOWN, cooldown);
		bundle.put(CHEAT_CD, cheatDeathCooldown);
		bundle.put(PASSIVE_COUNTER, passiveCounter);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(RELIC_TYPE)) {
			try {
				relicType = NumberedItemType.valueOf(bundle.getString(RELIC_TYPE));
			} catch (IllegalArgumentException e) {
				relicType = NumberedItemType.NO_9104_SPYGLASS;
			}
		}
		attuned = bundle.getBoolean(ATTUNED);
		cooldown = bundle.getInt(COOLDOWN);
		cheatDeathCooldown = bundle.getInt(CHEAT_CD);
		passiveCounter = bundle.getInt(PASSIVE_COUNTER);
		image = relicType.spriteIcon;
		refreshDefaultAction();
	}
}
