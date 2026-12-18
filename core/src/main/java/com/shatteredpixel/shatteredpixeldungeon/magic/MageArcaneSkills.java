/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.magic;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

/**
 * Mage-exclusive Arcane Circle progression system (inspired by Surviving the Game as a Barbarian).
 * Mages cannot absorb Monster Essences because their arcane circuits reject monster souls;
 * instead, they unlock 7 increasingly powerful Arcane Circle spells as they level up,
 * along with passive Circle Resonance stat bonuses and cooldown reduction on kills.
 */
public class MageArcaneSkills extends Buff {

	{
		revivePersists = true;
	}

	public enum Spell {
		ARCANE_BOLT(
				1, 1, 12,
				"Arcane Bolt", "ศรเวททะลวง",
				"Fires a piercing mana bolt at the nearest visible foe for magic damage (6+2×Lv to 12+3×Lv) and inflicts Vulnerable (3t).",
				"ยิงศรเวทพุ่งใส่ศัตรูที่ใกล้ที่สุดในระยะมองเห็น ทำดาเมจเวท (6+2×Lv ถึง 12+3×Lv) และติดสถานะเปราะบาง 3 เทิร์น"
		),
		MANA_BARRIER(
				2, 4, 28,
				"Mana Barrier", "เกราะมานาบริสุทธิ์",
				"Conjures an arcane Barrier (10+3×Lv), grants Bless (5t), and restores +1 charge to all wands & staff.",
				"สร้างโล่มานา (10+3×Lv), รับบัฟอวยพร 5 เทิร์น และฟื้นชาร์จไม้คทาทุกชิ้น +1 ชาร์จ"
		),
		FROST_NOVA(
				3, 8, 35,
				"Frost Nova", "พายุเยือกแข็ง",
				"Unleashes a freezing shockwave within 3 tiles, dealing magic damage (10+2×Lv to 18+3×Lv) and inflicting Frost/Chill.",
				"ระเบิดคลื่นน้ำแข็งรอบตัวรัศมี 3 ช่อง ทำดาเมจเวท (10+2×Lv ถึง 18+3×Lv) พร้อมแช่แข็งและหน่วงศัตรูรอบข้าง"
		),
		PHASE_BLINK(
				4, 12, 30,
				"Phase Blink", "วาร์ปมิติพริบตา",
				"Choose a visible tile within 6 tiles to teleport instantly, gaining Invisibility (3t) and Haste (3t).",
				"เลือกช่องที่มองเห็นได้ในระยะ 6 ช่องเพื่อวาร์ปข้ามมิติทันที พร้อมรับสถานะล่องหน 3 เทิร์น และเร่งความเร็ว 3 เทิร์น"
		),
		CHAIN_LIGHTNING(
				5, 16, 40,
				"Chain Lightning", "อัสนีบาตต่อเนื่อง",
				"Strikes up to 4 visible enemies with arcing lightning (18+3×Lv to 30+4×Lv) with a chance to Paralyze (2t).",
				"ฟาดสายฟ้าต่อเนื่องใส่ศัตรูในระยะมองเห็นสูงสุด 4 ตัว (18+3×Lv ถึง 30+4×Lv) พร้อมโอกาสสตั๊น 2 เทิร์น"
		),
		ARCANE_OVERCHARGE(
				6, 20, 55,
				"Arcane Overcharge", "โอเวอร์ชาร์จมานา",
				"Surges your arcane circuits: restores +3 charges to all wands & staff, and grants Recharging (10t), Adrenaline (8t), and Mind Vision (10t).",
				"เร่งพลังวงจรเวทเต็มพิกัด: ฟื้นชาร์จไม้คทาทุกชิ้น +3 ชาร์จ พร้อมรับบัฟรีชาร์จ 10 เทิร์น, อะดรีนาลีน 8 เทิร์น และมองทะลุ 10 เทิร์น"
		),
		METEOR_CATACLYSM(
				7, 25, 75,
				"Meteor Cataclysm", "อุกกาบาตทำลายล้าง",
				"Supreme Tower magic! Rains blazing meteors on all visible foes (35+4×Lv to 55+6×Lv), inflicting Burning & Vulnerable, while shielding you (25+3×Lv).",
				"มหาเวทระดับสูงสุดแห่งหอคอย! ถล่มอุกกาบาตใส่ศัตรูทุกตัวในระยะมองเห็น (35+4×Lv ถึง 55+6×Lv) ติดไฟและเปราะบาง พร้อมสร้างโล่มานา (25+3×Lv)"
		);

		public final int circle;
		public final int unlockLevel;
		public final int cooldown;
		public final String nameEn;
		public final String nameTh;
		public final String descEn;
		public final String descTh;

		Spell(int circle, int unlockLevel, int cooldown,
			  String nameEn, String nameTh, String descEn, String descTh) {
			this.circle = circle;
			this.unlockLevel = unlockLevel;
			this.cooldown = cooldown;
			this.nameEn = nameEn;
			this.nameTh = nameTh;
			this.descEn = descEn;
			this.descTh = descTh;
		}

		public String localizedName() {
			return ModLang.t(nameEn, nameTh);
		}

		public String localizedDesc() {
			return ModLang.t(descEn, descTh);
		}

		public String circleTag() {
			return ModLang.t("Circle " + circle, "วงแหวนที่ " + circle);
		}

		public boolean isUnlocked(Hero hero) {
			return hero != null && hero.heroClass == HeroClass.MAGE && hero.lvl >= unlockLevel;
		}
	}

	private final HashMap<Spell, Integer> cooldowns = new HashMap<>();

	private static final String CD_KEYS = "mage_cd_keys";
	private static final String CD_VALS = "mage_cd_vals";

	public static MageArcaneSkills get(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return null;
		MageArcaneSkills skills = hero.buff(MageArcaneSkills.class);
		if (skills == null) {
			skills = Buff.affect(hero, MageArcaneSkills.class);
		}
		return skills;
	}

	public static MageArcaneSkills peek(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return null;
		return hero.buff(MageArcaneSkills.class);
	}

	public static int unlockedCount(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return 0;
		int count = 0;
		for (Spell s : Spell.values()) {
			if (s.isUnlocked(hero)) count++;
		}
		return count;
	}

	public static Spell nextLockedSpell(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return null;
		for (Spell s : Spell.values()) {
			if (!s.isUnlocked(hero)) return s;
		}
		return null;
	}

	public static ArrayList<Spell> unlockedSpells(Hero hero) {
		ArrayList<Spell> list = new ArrayList<>();
		if (hero == null || hero.heroClass != HeroClass.MAGE) return list;
		for (Spell s : Spell.values()) {
			if (s.isUnlocked(hero)) list.add(s);
		}
		return list;
	}

	// Passive Circle Resonance bonuses (compensating for inability to absorb Monster Essences)
	public static int bonusHT(Hero hero)  { return unlockedCount(hero) * 5; }
	public static int bonusDEF(Hero hero) { return unlockedCount(hero); }
	public static int bonusACC(Hero hero) { return unlockedCount(hero) * 2; }
	public static int bonusEVA(Hero hero) { return unlockedCount(hero); }

	public static String passiveSummary(Hero hero) {
		int c = unlockedCount(hero);
		if (c <= 0) return ModLang.t("None", "ไม่มี");
		return "+" + (c * 5) + " Max HP, +" + c + " DEF, +" + (c * 2) + " ACC, +" + c + " EVA";
	}

	public int getCooldown(Spell spell) {
		Integer cd = cooldowns.get(spell);
		return cd == null ? 0 : cd;
	}

	public void setCooldown(Spell spell, int turns) {
		if (turns <= 0) {
			cooldowns.remove(spell);
		} else {
			cooldowns.put(spell, turns);
		}
	}

	public void tickCooldowns(int amount) {
		if (cooldowns.isEmpty() || amount <= 0) return;
		ArrayList<Spell> finished = new ArrayList<>();
		for (Map.Entry<Spell, Integer> e : cooldowns.entrySet()) {
			int next = e.getValue() - amount;
			if (next <= 0) {
				finished.add(e.getKey());
			} else {
				e.setValue(next);
			}
		}
		for (Spell s : finished) {
			cooldowns.remove(s);
		}
	}

	public static void onEnemyKill(Hero hero) {
		MageArcaneSkills skills = peek(hero);
		if (skills != null) {
			skills.tickCooldowns(1);
		}
	}

	public static void onLevelUp(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return;
		get(hero); // Ensure buff is attached
		for (Spell s : Spell.values()) {
			if (s.unlockLevel == hero.lvl) {
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				if (hero.sprite != null) {
					hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				}
				GLog.p(ModLang.t(
						"ARCANE CIRCLE AWAKENED! Unlocked [" + s.circleTag() + "] " + s.nameEn + " in your Arcane Grimoire!",
						"ปลุกวงแหวนเวทสำเร็จ! ปลดล็อก [" + s.circleTag() + "] " + s.nameTh + " ในคัมภีร์วงแหวนเวทแล้ว!"));
			}
		}
		MageGrimoire grimoire = hero.belongings.getItem(MageGrimoire.class);
		if (grimoire != null) {
			grimoire.updateQuickslot();
		}
	}

	@Override
	public boolean act() {
		tickCooldowns(1);
		spend(TICK);
		return true;
	}

	public boolean cast(final Hero hero, final Spell spell) {
		if (hero == null || spell == null || !spell.isUnlocked(hero)) {
			return false;
		}
		int cd = getCooldown(spell);
		if (cd > 0) {
			GLog.w(ModLang.t(
					spell.nameEn + " is still recharging (" + cd + " turns left).",
					spell.nameTh + " กำลังฟื้นฟูพลังเวท (เหลืออีก " + cd + " เทิร์น)"));
			return false;
		}

		switch (spell) {
			case ARCANE_BOLT:
				return castArcaneBolt(hero);
			case MANA_BARRIER:
				return castManaBarrier(hero);
			case FROST_NOVA:
				return castFrostNova(hero);
			case PHASE_BLINK:
				beginPhaseBlink(hero);
				return true;
			case CHAIN_LIGHTNING:
				return castChainLightning(hero);
			case ARCANE_OVERCHARGE:
				return castArcaneOvercharge(hero);
			case METEOR_CATACLYSM:
				return castMeteorCataclysm(hero);
			default:
				return false;
		}
	}

	private ArrayList<Mob> visibleEnemiesSorted(final Hero hero) {
		ArrayList<Mob> targets = new ArrayList<>();
		if (Dungeon.level == null) return targets;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]) {
				targets.add(m);
			}
		}
		Collections.sort(targets, new Comparator<Mob>() {
			@Override
			public int compare(Mob a, Mob b) {
				return Integer.compare(Dungeon.level.distance(hero.pos, a.pos), Dungeon.level.distance(hero.pos, b.pos));
			}
		});
		return targets;
	}

	private void rechargeAllWands(Hero hero, float charges) {
		for (Wand.Charger c : hero.buffs(Wand.Charger.class)) {
			c.gainCharge(charges);
		}
		ScrollOfRecharging.charge(hero);
	}

	private boolean castArcaneBolt(Hero hero) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemy to strike with Arcane Bolt.", "ไม่มีศัตรูในระยะมองเห็นสำหรับศรเวททะลวง"));
			return false;
		}
		final Mob target = foes.get(0);
		final int dmg = Random.NormalIntRange(6 + 2 * hero.lvl, 12 + 3 * hero.lvl);

		hero.sprite.zap(target.pos);
		MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, target.pos, new Callback() {
			@Override
			public void call() {
				if (target.isAlive()) {
					target.damage(dmg, hero);
					if (target.isAlive()) {
						Buff.prolong(target, Vulnerable.class, 3f);
					}
				}
			}
		});
		Sample.INSTANCE.play(Assets.Sounds.ZAP);
		setCooldown(Spell.ARCANE_BOLT, Spell.ARCANE_BOLT.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"Arcane Bolt pierces " + target.name() + " for " + dmg + " magic damage!",
				"ศรเวททะลวงพุ่งใส่ " + target.name() + " ทำดาเมจเวท " + dmg + " หน่วย!"));
		return true;
	}

	private boolean castManaBarrier(Hero hero) {
		int shield = 10 + 3 * hero.lvl;
		Buff.affect(hero, Barrier.class).setShield(shield);
		Buff.prolong(hero, Bless.class, 5f);
		rechargeAllWands(hero, 1f);

		hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 10);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		setCooldown(Spell.MANA_BARRIER, Spell.MANA_BARRIER.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"Mana Barrier surrounds you (+" + shield + " Shield, Bless 5t, +1 Wand Charge)!",
				"เกราะมานาบริสุทธิ์ห่อหุ้มร่าง (+โล่ " + shield + ", อวยพร 5 เทิร์น, +1 ชาร์จคทา)!"));
		return true;
	}

	private boolean castFrostNova(Hero hero) {
		int hit = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.heroFOV[m.pos]
					&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
				int dmg = Random.NormalIntRange(10 + 2 * hero.lvl, 18 + 3 * hero.lvl);
				m.damage(dmg, hero);
				if (m.isAlive()) {
					Buff.affect(m, Frost.class, 4f);
					Buff.prolong(m, Chill.class, 6f);
				}
				CellEmitter.center(m.pos).burst(SnowParticle.FACTORY, 8);
				hit++;
			}
		}
		if (hit == 0) {
			GLog.w(ModLang.t("No enemies within 3 tiles for Frost Nova.", "ไม่มีศัตรูภายในรัศมี 3 ช่องสำหรับพายุเยือกแข็ง"));
			return false;
		}
		CellEmitter.center(hero.pos).burst(SnowParticle.FACTORY, 14);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		setCooldown(Spell.FROST_NOVA, Spell.FROST_NOVA.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"Frost Nova freezes " + hit + " nearby foe(s)!",
				"พายุเยือกแข็งแช่แข็งศัตรูรอบตัว " + hit + " ตัว!"));
		return true;
	}

	private void beginPhaseBlink(final Hero hero) {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || target == hero.pos) return;
				if (!Dungeon.level.heroFOV[target] || Dungeon.level.distance(hero.pos, target) > 6) {
					GLog.w(ModLang.t("Choose a visible tile within 6 tiles.", "กรุณาเลือกช่องที่มองเห็นได้ภายในระยะ 6 ช่อง"));
					return;
				}
				Ballistica route = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
				int dest = route.collisionPos;
				if (dest != target && Actor.findChar(dest) != null) {
					dest = route.path.size() > 1 ? route.path.get(route.path.size() - 2) : hero.pos;
				}
				if (dest == hero.pos || !Dungeon.level.passable[dest] || Actor.findChar(dest) != null) {
					GLog.w(ModLang.t("Cannot blink to that tile.", "ไม่สามารถวาร์ปไปยังช่องนั้นได้"));
					return;
				}

				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.LIGHT), 8);
				ScrollOfTeleportation.appear(hero, dest);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();

				Buff.prolong(hero, Invisibility.class, 3f);
				Buff.prolong(hero, Haste.class, 3f);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				setCooldown(Spell.PHASE_BLINK, Spell.PHASE_BLINK.cooldown);
				hero.spendAndNext(1f);
				GLog.p(ModLang.t(
						"Phase Blink! You vanish through space (Invisibility & Haste 3t).",
						"วาร์ปมิติพริบตา! คุณเคลื่อนย้ายข้ามมิติพร้อมล่องหนและเร่งความเร็ว 3 เทิร์น"));
			}

			@Override
			public String prompt() {
				return ModLang.t("Choose a destination within 6 tiles for Phase Blink", "เลือกช่องปลายทางภายในระยะ 6 ช่องสำหรับวาร์ปมิติ");
			}
		});
	}

	private boolean castChainLightning(Hero hero) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemies for Chain Lightning.", "ไม่มีศัตรูในระยะมองเห็นสำหรับอัสนีบาตต่อเนื่อง"));
			return false;
		}
		int maxTargets = Math.min(4, foes.size());
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		int prevPos = hero.pos;

		for (int i = 0; i < maxTargets; i++) {
			Mob m = foes.get(i);
			arcs.add(new Lightning.Arc(prevPos, m.pos));
			prevPos = m.pos;

			int dmg = Random.NormalIntRange(18 + 3 * hero.lvl, 30 + 4 * hero.lvl);
			m.damage(dmg, hero);
			if (m.isAlive() && Random.Float() < 0.45f) {
				Buff.prolong(m, Paralysis.class, 2f);
			}
			CellEmitter.center(m.pos).burst(SparkParticle.FACTORY, 6);
		}
		hero.sprite.parent.add(new Lightning(arcs, null));
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		setCooldown(Spell.CHAIN_LIGHTNING, Spell.CHAIN_LIGHTNING.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"Chain Lightning arcs across " + maxTargets + " foe(s)!",
				"อัสนีบาตต่อเนื่องฟาดใส่ศัตรู " + maxTargets + " ตัว!"));
		return true;
	}

	private boolean castArcaneOvercharge(Hero hero) {
		rechargeAllWands(hero, 3f);
		Buff.prolong(hero, Recharging.class, 10f);
		Buff.prolong(hero, Adrenaline.class, 8f);
		Buff.prolong(hero, MindVision.class, 10f);

		hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 14);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		setCooldown(Spell.ARCANE_OVERCHARGE, Spell.ARCANE_OVERCHARGE.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"Arcane Overcharge! All wands +3 charges, Recharging, Adrenaline & Mind Vision!",
				"โอเวอร์ชาร์จมานา! ไม้คทาทุกชิ้น +3 ชาร์จ พร้อมบัฟรีชาร์จ, อะดรีนาลีน และมองทะลุ!"));
		return true;
	}

	private boolean castMeteorCataclysm(Hero hero) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemies for Meteor Cataclysm.", "ไม่มีศัตรูในระยะมองเห็นสำหรับอุกกาบาตทำลายล้าง"));
			return false;
		}
		for (Mob m : foes) {
			int dmg = Random.NormalIntRange(35 + 4 * hero.lvl, 55 + 6 * hero.lvl);
			m.damage(dmg, hero);
			if (m.isAlive()) {
				Buff.affect(m, Burning.class).reignite(m);
				Buff.prolong(m, Vulnerable.class, 6f);
			}
			CellEmitter.center(m.pos).burst(BlastParticle.FACTORY, 10);
			CellEmitter.center(m.pos).burst(FlameParticle.FACTORY, 8);
		}
		int shield = 25 + 3 * hero.lvl;
		Buff.affect(hero, Barrier.class).setShield(shield);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		setCooldown(Spell.METEOR_CATACLYSM, Spell.METEOR_CATACLYSM.cooldown);
		hero.spendAndNext(1f);
		GLog.p(ModLang.t(
				"METEOR CATACLYSM! " + foes.size() + " foe(s) incinerated (+" + shield + " Shield)!",
				"อุกกาบาตทำลายล้าง! ถล่มศัตรู " + foes.size() + " ตัวจนราบคาบ (+โล่ " + shield + ")!"));
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		ArrayList<String> keys = new ArrayList<>();
		int[] vals = new int[cooldowns.size()];
		int idx = 0;
		for (Map.Entry<Spell, Integer> e : cooldowns.entrySet()) {
			keys.add(e.getKey().name());
			vals[idx++] = e.getValue();
		}
		bundle.put(CD_KEYS, keys.toArray(new String[0]));
		bundle.put(CD_VALS, vals);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		cooldowns.clear();
		if (bundle.contains(CD_KEYS) && bundle.contains(CD_VALS)) {
			String[] keys = bundle.getStringArray(CD_KEYS);
			int[] vals = bundle.getIntArray(CD_VALS);
			if (keys != null && vals != null) {
				int len = Math.min(keys.length, vals.length);
				for (int i = 0; i < len; i++) {
					try {
						cooldowns.put(Spell.valueOf(keys[i]), vals[i]);
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
		}
	}
}
