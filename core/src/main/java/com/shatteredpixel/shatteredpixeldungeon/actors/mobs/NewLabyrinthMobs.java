/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HardcoreSkillBuffs;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NewMobSprites;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * 5 new Labyrinth monsters (one per zone 1-5), each with distinct hardcore combat mechanics
 * and a signature droppable Essence (starting Unidentified under Hardcore Identification).
 */
public final class NewLabyrinthMobs {

	private NewLabyrinthMobs() {}

	// =========================================================================
	// ZONE 1 (Fl. 2-4): MIRE BOAR — Charging boar (stuns self if hitting wall)
	// =========================================================================
	public static class MireBoar extends Mob {

		{
			spriteClass = NewMobSprites.MireBoarSprite.class;
			HP = HT = 18;
			defenseSkill = 4;
			EXP = 3;
			maxLvl = 7;
		}

		private int chargeCd = 4;
		private static final String CHARGE_CD = "boar_charge_cd";

		@Override
		public String name() {
			return ModLang.t("Mire Boar", "หมูป่าหนองน้ำ");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A mud-crusted tusker that lurks in the lower sewers. It periodically charges straight forward—lure it into a wall to stun it!",
					"หมูป่าเขี้ยวโคลนที่ซุ่มอยู่ในท่อระบายน้ำชั้นล่าง มันจะพุ่งชนเป็นเส้นตรงเป็นระยะ หากล่อให้ชนกำแพงมันจะติดมึนงงเอง!");
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(3, 7);
		}

		@Override
		public int attackSkill(Char target) {
			return 11;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 2);
		}

		@Override
		protected boolean act() {
			if (chargeCd > 0) chargeCd--;
			return super.act();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (chargeCd <= 0 && enemy != null && enemy.isAlive() && Dungeon.level != null) {
				chargeCd = 6;
				Ballistica traj = new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT);
				int prevPos = enemy.pos;
				WandOfBlastWave.throwChar(enemy, traj, 1, false, true, this);
				if (enemy.pos == prevPos && !Dungeon.level.passable[traj.collisionPos]) {
					Buff.prolong(this, Vertigo.class, 2f);
					if (sprite != null) sprite.showStatus(CharSprite.WARNING, ModLang.t("STUNNED!", "มึน!"));
				}
				return Math.round(damage * 1.25f);
			}
			return damage;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(CHARGE_CD, chargeCd);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			chargeCd = bundle.getInt(CHARGE_CD);
		}
	}

	// =========================================================================
	// ZONE 2 (Fl. 6-9): BONE STALKER — Fast bleeder that explodes on death
	// =========================================================================
	public static class BoneStalker extends Mob {

		{
			spriteClass = NewMobSprites.BoneStalkerSprite.class;
			HP = HT = 34;
			defenseSkill = 11;
			baseSpeed = 1.25f;
			EXP = 6;
			maxLvl = 13;
			properties.add(Property.UNDEAD);
		}

		@Override
		public String name() {
			return ModLang.t("Bone Stalker", "นักล่าโครงกระดูก");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A crimson-stained skeleton assassin that moves swiftly, inflicts Bleeding and Cripple, and shatters into bone shards upon death.",
					"โครงกระดูกนักฆ่าเปื้อนเลือดที่เคลื่อนไหวรวดเร็ว โจมตีติดเลือดออกและขาพิการ และระเบิดเศษกระดูกใส่รอบข้างเมื่อตาย");
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(6, 13);
		}

		@Override
		public int attackSkill(Char target) {
			return 15;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 4);
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null && enemy.isAlive()) {
				if (Random.Float() < 0.45f) {
					Buff.affect(enemy, Bleeding.class).set(Math.max(2, damage / 2));
				}
				if (Random.Float() < 0.30f) {
					Buff.prolong(enemy, Cripple.class, 3f);
				}
			}
			return damage;
		}

		@Override
		public void die(Object cause) {
			super.die(cause);
			if (Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.isAlive()
					&& Dungeon.level.adjacent(pos, Dungeon.hero.pos)) {
				int burst = Math.max(3, Math.round(HT * 0.25f));
				CellEmitter.center(pos).burst(BlastParticle.FACTORY, 10);
				Sample.INSTANCE.play(Assets.Sounds.BONES);
				Dungeon.hero.damage(burst, this);
				if (Dungeon.hero.isAlive()) {
					GLog.w(ModLang.t(
							"The Bone Stalker shatters into sharp bone shards for " + burst + " damage!",
							"นักล่าโครงกระดูกระเบิดเศษกระดูกใส่คุณ " + burst + " ดาเมจ!"));
				}
			}
		}
	}

	// =========================================================================
	// ZONE 3 (Fl. 11-14): ORC BERSERKER — Hits harder when hurt + 1x Undying 2t
	// =========================================================================
	public static class OrcBerserker extends Mob {

		{
			spriteClass = NewMobSprites.OrcBerserkerSprite.class;
			HP = HT = 68;
			defenseSkill = 15;
			EXP = 9;
			maxLvl = 18;
		}

		private boolean usedUndying = false;
		private int undyingTurns = 0;

		private static final String USED_UNDYING = "orc_used_undying";
		private static final String UNDYING_TURNS = "orc_undying_turns";

		@Override
		public String name() {
			return ModLang.t("Orc Berserker", "ออร์คคลั่ง");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A ferocious cavern orc that grows deadlier as its HP drops. Once per fight below 30% HP, it enters an UNDYING frenzy for 2 turns!",
					"ออร์คจอมคลั่งแห่งถ้ำลึก ยิ่งบาดเจ็บยิ่งตีแรง หนึ่งครั้งต่อการต่อสู้เมื่อเลือดต่ำกว่า 30% มันจะเข้าสู่ภาวะ UNDYING ไม่ตาย 2 เทิร์น!");
		}

		@Override
		public int damageRoll() {
			int base = Random.NormalIntRange(11, 22);
			float missingRatio = 1f - (HP / (float) Math.max(1, HT));
			return Math.round(base * (1f + missingRatio * 0.45f));
		}

		@Override
		public int attackSkill(Char target) {
			return 22;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 6);
		}

		@Override
		protected boolean act() {
			if (undyingTurns > 0) {
				undyingTurns--;
				if (undyingTurns <= 0 && sprite instanceof NewMobSprites.OrcBerserkerSprite) {
					((NewMobSprites.OrcBerserkerSprite) sprite).setUndying(false);
				}
			}
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			if (!usedUndying && (HP - dmg) <= HT * 0.30f && HP > 0) {
				usedUndying = true;
				undyingTurns = 2;
				if (sprite instanceof NewMobSprites.OrcBerserkerSprite) {
					((NewMobSprites.OrcBerserkerSprite) sprite).setUndying(true);
				}
				if (sprite != null) {
					sprite.showStatus(CharSprite.WARNING, ModLang.t("UNDYING!", "คลั่งอมตะ!"));
				}
				GLog.w(ModLang.t(
						"The Orc Berserker refuses to fall! (UNDYING for 2 turns!)",
						"ออร์คคลั่งปฏิเสธความตาย! (ไม่ตาย 2 เทิร์น!)"));
			}
			if (undyingTurns > 0 && dmg >= HP) {
				HP = 1;
				if (sprite != null) sprite.showStatus(CharSprite.WARNING, "1 HP!");
				return;
			}
			super.damage(dmg, src);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(USED_UNDYING, usedUndying);
			bundle.put(UNDYING_TURNS, undyingTurns);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			usedUndying = bundle.getBoolean(USED_UNDYING);
			undyingTurns = bundle.getInt(UNDYING_TURNS);
			if (undyingTurns > 0 && sprite instanceof NewMobSprites.OrcBerserkerSprite) {
				((NewMobSprites.OrcBerserkerSprite) sprite).setUndying(true);
			}
		}
	}

	// =========================================================================
	// ZONE 4 (Fl. 16-19): ASH KNIGHT — Fire immune, Ash Aura (NO scroll burn!)
	// =========================================================================
	public static class AshKnight extends Mob {

		{
			spriteClass = NewMobSprites.AshKnightSprite.class;
			HP = HT = 105;
			defenseSkill = 20;
			EXP = 12;
			maxLvl = 23;
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class);
		}

		private int auraCounter = 0;
		private static final String AURA_COUNTER = "ash_aura_counter";

		@Override
		public String name() {
			return ModLang.t("Ash Knight", "อัศวินเถ้าถ่าน");
		}

		@Override
		public String description() {
			return ModLang.t(
					"An armored sentinel forged in volcanic soot. Immune to fire, blasts foes back, and ignites an Ash Aura every 5 turns (does not burn backpack scrolls).",
					"อัศวินเกราะหนักที่หลอมขึ้นจากเถ้าถ่านภูเขาไฟ ทนไฟ 100% ฟาดศัตรูกระเด็น และจุดออร่าเถ้าถ่านทุก 5 เทิร์น (ไม่เผาคัมภีร์ในกระเป๋า)");
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(18, 32);
		}

		@Override
		public int attackSkill(Char target) {
			return 28;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(2, 12);
		}

		@Override
		protected boolean act() {
			auraCounter++;
			if (auraCounter >= 5) {
				auraCounter = 0;
				if (sprite instanceof NewMobSprites.AshKnightSprite) {
					((NewMobSprites.AshKnightSprite) sprite).emitAshAura();
				}
				if (Dungeon.level != null && Dungeon.hero != null && Dungeon.hero.isAlive()
						&& Dungeon.level.adjacent(pos, Dungeon.hero.pos)) {
					HardcoreSkillBuffs.AshBurn.apply(Dungeon.hero, 2);
					CellEmitter.center(Dungeon.hero.pos).burst(FlameParticle.FACTORY, 6);
					GLog.w(ModLang.t(
							"The Ash Knight's cinder aura scorches you! (Ash Burn 2t)",
							"ออร่าเถ้าถ่านของอัศวินแผดเผาคุณ! (เผาไหม้เถ้าถ่าน 2 เทิร์น)"));
				}
			}
			return super.act();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null && enemy.isAlive()) {
				if (Random.Float() < 0.35f) {
					HardcoreSkillBuffs.AshBurn.apply(enemy, 2);
				}
				if (Random.Float() < 0.25f) {
					Ballistica traj = new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT);
					WandOfBlastWave.throwChar(enemy, traj, 1, false, true, this);
				}
			}
			return damage;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(AURA_COUNTER, auraCounter);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			auraCounter = bundle.getInt(AURA_COUNTER);
		}
	}

	// =========================================================================
	// ZONE 5 (Fl. 21-24): ABYSSAL EXECUTIONER — Slow, brutal, executes low HP
	// =========================================================================
	public static class AbyssalExecutioner extends Mob {

		{
			spriteClass = NewMobSprites.AbyssalExecutionerSprite.class;
			HP = HT = 145;
			defenseSkill = 23;
			baseSpeed = 0.80f;
			EXP = 16;
			maxLvl = 28;
			properties.add(Property.DEMONIC);
		}

		@Override
		public String name() {
			return ModLang.t("Abyssal Executioner", "เพชฌฆาตอเวจี");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A hulking demonic headsman. Slow to stride, but its colossal blade inflicts Vulnerable and delivers lethal Execution Strikes against wounded prey (<40% HP).",
					"เพชฌฆาตปีศาจร่างมหึมา เคลื่อนไหวช้าแต่คมดาบฟาดหนักพร้อมทำให้เปราะบาง และจะฟาดประหารแรงพิเศษใส่เหยื่อที่เลือดต่ำกว่า 40%");
		}

		@Override
		public int damageRoll() {
			return Random.NormalIntRange(26, 45);
		}

		@Override
		public int attackSkill(Char target) {
			return 35;
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(3, 14);
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null && enemy.isAlive()) {
				Buff.prolong(enemy, Vulnerable.class, 4f);
				if (enemy.HP <= enemy.HT * 0.40f) {
					damage = Math.round(damage * 1.35f);
					if (sprite != null) {
						sprite.showStatus(CharSprite.NEGATIVE, ModLang.t("EXECUTE!", "ประหาร!"));
					}
				}
			}
			return damage;
		}
	}
}
