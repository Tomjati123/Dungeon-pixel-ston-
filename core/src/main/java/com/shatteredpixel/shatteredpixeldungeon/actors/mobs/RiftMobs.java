/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AscensionChallenge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RiftMobSprites;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Depth-scaled monsters native to iconic Surviving the Game as a Barbarian
 * Dimensional Rifts: Goblin Forest & Blood Citadel.
 *
 * Because either Rift realm can appear randomly on any dungeon floor (1-24),
 * each mob dynamically scales its HP, attack, defense, armor, and EXP to the
 * floor depth where the Rift spawned.
 */
public final class RiftMobs {

	private RiftMobs() {}

	public abstract static class RiftMob extends Mob {

		protected int scaledDepth = 2;

		private static final String SCALED_DEPTH = "rift_scaled_depth";

		protected float hpMult()  { return 1.0f; }
		protected float dmgMult() { return 1.0f; }
		protected float drMult()  { return 1.0f; }

		public void scaleToDepth(int depth) {
			scaledDepth = Math.max(1, Math.min(24, depth));
			int baseHT = 10 + scaledDepth * 4;
			HT = Math.max(8, Math.round(baseHT * hpMult()));
			HP = HT;
			defenseSkill = Math.max(3, 3 + Math.round(scaledDepth * 0.95f));
			EXP = Math.max(2, 2 + scaledDepth / 2);
			maxLvl = scaledDepth + 7;
		}

		@Override
		public int damageRoll() {
			int min = Math.max(1, Math.round((1 + scaledDepth) * dmgMult()));
			int max = Math.max(min + 2, Math.round((5 + scaledDepth * 1.4f) * dmgMult()));
			return Random.NormalIntRange(min, max);
		}

		@Override
		public int attackSkill(Char target) {
			return Math.max(8, 9 + Math.round(scaledDepth * 1.15f));
		}

		@Override
		public int drRoll() {
			int maxDr = Math.max(1, Math.round((1 + scaledDepth / 2f) * drMult()));
			return super.drRoll() + Random.NormalIntRange(0, maxDr);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SCALED_DEPTH, scaledDepth);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			if (bundle.contains(SCALED_DEPTH)) {
				scaledDepth = Math.max(1, Math.min(24, bundle.getInt(SCALED_DEPTH)));
				defenseSkill = Math.max(3, 3 + Math.round(scaledDepth * 0.95f));
				EXP = Math.max(2, 2 + scaledDepth / 2);
				maxLvl = scaledDepth + 7;
			}
		}
	}

	// =========================================================================
	// GOBLIN FOREST MOBS
	// =========================================================================

	public static class GoblinRaider extends RiftMob {

		{
			spriteClass = RiftMobSprites.GoblinRaiderSprite.class;
			baseSpeed = 1.15f;
			loot = Gold.class;
			lootChance = 0.6f;
		}

		@Override
		protected float hpMult() { return 0.85f; }

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			// Pack predator: +25% damage against wounded prey
			if (enemy != null && enemy.HP < enemy.HT / 2) {
				damage = Math.round(damage * 1.25f);
			}
			return damage;
		}

		@Override
		public String name() {
			return ModLang.t("Goblin Raider", "ก็อบลินนักปล้น");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A vicious forest goblin lurking in the tall grass of the Goblin Forest Rift. Strikes harder (+25%) against wounded explorers.",
					"ก็อบลินป่าจอมดุร้ายที่ซุ่มอยู่ในพงหญ้าสูงของมิติป่าก็อบลิน มันโจมตีแรงขึ้น (+25%) เมื่อเหยื่อบาดเจ็บหนัก");
		}
	}

	public static class GoblinTrapper extends RiftMob {

		{
			spriteClass = RiftMobSprites.GoblinTrapperSprite.class;
			loot = Gold.class;
			lootChance = 0.55f;
		}

		@Override
		protected float hpMult()  { return 0.80f; }

		@Override
		protected float dmgMult() { return 0.85f; }

		@Override
		protected boolean canAttack(Char enemy) {
			Ballistica attack = new Ballistica(pos, enemy.pos, Ballistica.PROJECTILE);
			return !Dungeon.level.adjacent(pos, enemy.pos)
					&& attack.collisionPos == enemy.pos
					&& Dungeon.level.distance(pos, enemy.pos) <= 5
					|| super.canAttack(enemy);
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null && Random.Float() < 0.35f) {
				Buff.affect(enemy, Poison.class).set(2 + scaledDepth / 4f);
			}
			return damage;
		}

		@Override
		public String name() {
			return ModLang.t("Goblin Trapper", "ก็อบลินนักวางกับดัก");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A cunning forest ambusher armed with poison-tipped blowdarts. Prefers sniping explorers from behind barricades and tall grass.",
					"นักซุ่มโจมตีเจ้าเล่ห์แห่งป่าก็อบลินที่ใช้ลูกดอกอาบพิษ คอยยิงสกัดนักสำรวจจากหลังรั้วไม้และพงหญ้าสูง");
		}
	}

	public static class GoblinShaman extends RiftMob {

		{
			spriteClass = RiftMobSprites.GoblinShamanSprite.class;
			loot = Gold.class;
			lootChance = 0.6f;
		}

		@Override
		protected float hpMult()  { return 0.85f; }

		@Override
		protected float dmgMult() { return 0.90f; }

		@Override
		protected boolean canAttack(Char enemy) {
			return super.canAttack(enemy)
					|| new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos;
		}

		@Override
		protected boolean doAttack(Char enemy) {
			if (Dungeon.level.adjacent(pos, enemy.pos)
					|| new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos != enemy.pos) {
				return super.doAttack(enemy);
			} else {
				if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
					sprite.zap(enemy.pos);
					return false;
				} else {
					zap();
					return true;
				}
			}
		}

		public static class ForestHexBolt {}

		private void zap() {
			spend(1f);
			Invisibility.dispel(this);
			Char enemy = this.enemy;
			if (enemy != null && hit(this, enemy, true)) {
				if (Random.Float() < 0.40f) {
					if (Random.Int(2) == 0) {
						Buff.prolong(enemy, Weakness.class, 4f);
					} else {
						Buff.prolong(enemy, Hex.class, 4f);
					}
					if (enemy == Dungeon.hero) {
						Sample.INSTANCE.play(Assets.Sounds.DEBUFF);
					}
				}

				int dmg = Math.round(damageRoll() * AscensionChallenge.statModifier(this));
				enemy.damage(dmg, new ForestHexBolt());

				if (!enemy.isAlive() && enemy == Dungeon.hero) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(ModLang.t(
							"You were slain by the Goblin Shaman's forest hex...",
							"คุณถูกคำสาปป่าของหมอผีก็อบลินสังหาร..."));
				}
			} else if (enemy != null && enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}

		public void onZapComplete() {
			zap();
			next();
		}

		@Override
		public String name() {
			return ModLang.t("Goblin Shaman", "หมอผีก็อบลิน");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A tribal witch-doctor of the Goblin Forest. Fires woodland hex bolts that inflict Weakness or Hex from afar.",
					"หมอผีประจำเผ่าในป่าก็อบลิน ยิงมนตร์คำสาปจากระยะไกลที่ทำให้ศัตรูอ่อนแรงหรือติดคำสาป");
		}
	}

	public static class GoblinWarchief extends RiftMob {

		private boolean enraged = false;
		private static final String ENRAGED = "enraged";

		{
			spriteClass = RiftMobSprites.GoblinWarchiefSprite.class;
			loot = Gold.class;
			lootChance = 1.0f;
			properties.add(Property.MINIBOSS);
		}

		@Override
		protected float hpMult()  { return 1.55f; }

		@Override
		protected float dmgMult() { return 1.15f; }

		@Override
		protected float drMult()  { return 1.25f; }

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!enraged && isAlive() && HP <= HT / 2) {
				enraged = true;
				Buff.affect(this, Adrenaline.class, 6f);
				Buff.affect(this, Barrier.class).setShield(Math.max(8, HT / 4));
				if (sprite != null && sprite.visible) {
					sprite.showStatus(CharSprite.WARNING, ModLang.t("WARCHIEF RAGE!", "ราชาคลั่ง!"));
					CellEmitter.center(pos).burst(FlameParticle.FACTORY, 10);
					Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				}
				GLog.w(ModLang.t(
						"The Goblin Warchief lets out a deafening roar and enters a berserk fury!",
						"ราชาก๊อบลินป่าเถื่อนคำรามกึกก้องและเข้าสู่สถานะคลั่ง!"));
			}
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(ENRAGED, enraged);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			enraged = bundle.getBoolean(ENRAGED);
		}

		@Override
		public String name() {
			return ModLang.t("Goblin Warchief", "ราชาก๊อบลินป่าเถื่อน");
		}

		@Override
		public String description() {
			return ModLang.t(
					"The hulking Rift Guardian of the Goblin Forest. Commands the woodland tribe and erupts into a shielded berserk rage at half health.",
					"ผู้พิทักษ์รอยแยกมิติร่างมหึมาแห่งป่าก็อบลิน ผู้นำฝูงที่คลุ้มคลั่งพร้อมเกราะพลังชีวิตเมื่อเลือดลดเหลือครึ่งหนึ่ง");
		}
	}

	// =========================================================================
	// BLOOD CITADEL MOBS
	// =========================================================================

	public static class BloodBat extends RiftMob {

		{
			spriteClass = RiftMobSprites.BloodBatSprite.class;
			baseSpeed = 1.45f;
			flying = true;
			loot = PotionOfHealing.class;
			lootChance = 0.15f;
		}

		@Override
		protected float hpMult()  { return 0.75f; }

		@Override
		protected float dmgMult() { return 0.90f; }

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			int heal = Math.min(Math.max(1, Math.round(damage * 0.35f)), HT - HP);
			if (heal > 0) {
				HP += heal;
				if (sprite != null && sprite.visible) {
					sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
			return damage;
		}

		@Override
		public void die(Object cause) {
			flying = false;
			super.die(cause);
		}

		@Override
		public String name() {
			return ModLang.t("Blood Bat", "ค้างคาวโลหิต");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A swift crimson familiar patrolling the Blood Citadel. Drains vitality from explorers with every bite.",
					"ค้างคาวสีเลือดความเร็วสูงที่ลาดตระเวนในปราสาทโลหิต ดูดกลืนพลังชีวิตของนักสำรวจทุกครั้งที่กัดโดน");
		}
	}

	public static class VampireKnight extends RiftMob {

		{
			spriteClass = RiftMobSprites.VampireKnightSprite.class;
			loot = Gold.class;
			lootChance = 0.65f;
			properties.add(Property.UNDEAD);
		}

		@Override
		protected float hpMult()  { return 1.15f; }

		@Override
		protected float dmgMult() { return 1.05f; }

		@Override
		protected float drMult()  { return 1.25f; }

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null) {
				if (enemy.buff(Bleeding.class) != null) {
					int heal = Math.min(Math.max(1, damage / 4), HT - HP);
					if (heal > 0) {
						HP += heal;
						if (sprite != null && sprite.visible) {
							sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
						}
					}
				}
				if (Random.Float() < 0.35f) {
					Buff.affect(enemy, Bleeding.class).set(Math.max(2f, damage * 0.35f));
				}
			}
			return damage;
		}

		@Override
		public String name() {
			return ModLang.t("Vampire Knight", "อัศวินแวมไพร์");
		}

		@Override
		public String description() {
			return ModLang.t(
					"An armored crimson retainer of the Blood Citadel. Inflicts Bleeding wounds and siphons health from bleeding foes.",
					"อัศวินเกราะโลหิตแห่งปราสาทแวมไพร์ สร้างบาดแผลเลือดไหลและดูดเลือดฟื้นฟูตัวเองจากศัตรูที่กำลังเสียเลือด");
		}
	}

	public static class CrimsonNoble extends RiftMob {

		{
			spriteClass = RiftMobSprites.CrimsonNobleSprite.class;
			loot = Gold.class;
			lootChance = 0.65f;
			properties.add(Property.DEMONIC);
		}

		@Override
		protected float hpMult()  { return 0.95f; }

		@Override
		protected float dmgMult() { return 0.95f; }

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy != null && Random.Float() < 0.25f && enemy.buff(Charm.class) == null) {
				Buff.affect(enemy, Charm.class, 2f).object = id();
				if (enemy.sprite != null) {
					enemy.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 3);
				}
			} else if (Random.Float() < 0.35f) {
				int shield = Math.max(3, damage / 2);
				Buff.affect(this, Barrier.class).incShield(shield);
			}
			return damage;
		}

		@Override
		public String name() {
			return ModLang.t("Crimson Noble", "ขุนนางโลหิต");
		}

		@Override
		public String description() {
			return ModLang.t(
					"An aristocratic vampire of the Blood Citadel who weaves blood barriers and briefly charms careless intruders.",
					"ขุนนางแวมไพร์แห่งปราสาทโลหิตที่สร้างเกราะเลือดป้องกันตัวและสะกดจิตผู้บุกรุกให้ชะงักชั่วขณะ");
		}
	}

	public static class BloodLord extends RiftMob {

		private boolean summonedBats = false;
		private static final String SUMMONED_BATS = "summoned_bats";

		{
			spriteClass = RiftMobSprites.BloodLordSprite.class;
			loot = PotionOfHealing.class;
			lootChance = 1.0f;
			properties.add(Property.UNDEAD);
			properties.add(Property.MINIBOSS);
		}

		@Override
		protected float hpMult()  { return 1.60f; }

		@Override
		protected float dmgMult() { return 1.15f; }

		@Override
		protected float drMult()  { return 1.25f; }

		@Override
		protected boolean canAttack(Char enemy) {
			return super.canAttack(enemy)
					|| (Dungeon.level.distance(pos, enemy.pos) <= 5
					&& new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos);
		}

		@Override
		protected boolean doAttack(Char enemy) {
			if (Dungeon.level.adjacent(pos, enemy.pos)
					|| new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos != enemy.pos) {
				return super.doAttack(enemy);
			} else {
				if (sprite != null && (sprite.visible || (enemy.sprite != null && enemy.sprite.visible))) {
					sprite.zap(enemy.pos);
					return false;
				} else {
					zap();
					return true;
				}
			}
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			int heal = Math.min(Math.max(2, Math.round(damage * 0.30f)), HT - HP);
			if (heal > 0) {
				HP += heal;
				if (sprite != null && sprite.visible) {
					sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
				}
			}
			return damage;
		}

		public static class BloodBolt {}

		private void zap() {
			spend(1f);
			Invisibility.dispel(this);
			Char enemy = this.enemy;
			if (enemy != null && hit(this, enemy, true)) {
				int dmg = Math.round(damageRoll() * 0.90f * AscensionChallenge.statModifier(this));
				enemy.damage(dmg, new BloodBolt());

				int heal = Math.min(Math.max(2, dmg / 3), HT - HP);
				if (heal > 0) {
					HP += heal;
					if (sprite != null && sprite.visible) {
						sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), FloatingText.HEALING);
					}
				}

				if (!enemy.isAlive() && enemy == Dungeon.hero) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(ModLang.t(
							"Your blood was drained by the Blood Citadel Lord...",
							"พลังชีวิตของคุณถูกจ้าวปราสาทโลหิตสูบจนเหือดแห้ง..."));
				}
			} else if (enemy != null && enemy.sprite != null) {
				enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
			}
		}

		public void onZapComplete() {
			zap();
			next();
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!summonedBats && isAlive() && HP <= HT / 2) {
				summonedBats = true;
				summonBloodFamiliar();
			}
		}

		private void summonBloodFamiliar() {
			ArrayList<Integer> open = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int cell = pos + n;
				if (cell >= 0 && cell < Dungeon.level.length()
						&& Dungeon.level.passable[cell]
						&& Actor.findChar(cell) == null) {
					open.add(cell);
				}
			}
			if (!open.isEmpty()) {
				BloodBat bat = new BloodBat();
				bat.scaleToDepth(scaledDepth);
				bat.pos = Random.element(open);
				bat.state = bat.HUNTING;
				GameScene.add(bat);
				if (Dungeon.level.heroFOV[bat.pos]) {
					CellEmitter.center(bat.pos).burst(ShadowParticle.UP, 8);
				}
				if (sprite != null && sprite.visible) {
					sprite.showStatus(CharSprite.WARNING, ModLang.t("BLOOD CALL!", "เรียกโลหิต!"));
					Sample.INSTANCE.play(Assets.Sounds.CURSED);
				}
				GLog.w(ModLang.t(
						"The Blood Citadel Lord summons a Blood Bat from the crimson mist!",
						"จ้าวปราสาทโลหิตอัญเชิญค้างคาวโลหิตออกมาจากหมอกสีเลือด!"));
			}
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SUMMONED_BATS, summonedBats);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			summonedBats = bundle.getBoolean(SUMMONED_BATS);
		}

		@Override
		public String name() {
			return ModLang.t("Blood Citadel Lord", "จ้าวปราสาทโลหิต");
		}

		@Override
		public String description() {
			return ModLang.t(
					"The ancient vampire lord ruling the Blood Citadel Rift. Drains life with both claws and crimson bolts, and summons a Blood Bat when wounded.",
					"จ้าวแวมไพร์โบราณผู้ปกครองมิติปราสาทโลหิต ดูดกลืนพลังชีวิตได้ทั้งระยะประชิดและเวทโลหิต พร้อมอัญเชิญค้างคาวโลหิตเมื่อบาดเจ็บ");
		}
	}

	// =========================================================================
	// AZURE CRYSTAL RIFT MINI-BOSS: CRYSTAL WARDEN
	// =========================================================================

	public static class CrystalWarden extends RiftMob {

		private int pulseCooldown = 2;
		private int chargeTarget = -1;

		private static final String PULSE_CD = "cw_pulse_cd";
		private static final String CHARGE_TARGET = "cw_charge_target";

		{
			spriteClass = RiftMobSprites.CrystalWardenSprite.class;
			loot = com.shatteredpixel.shatteredpixeldungeon.items.special.RiftEmber.class;
			lootChance = 0.65f;
			flying = true;
			properties.add(Property.MINIBOSS);
			properties.add(Property.INORGANIC);
		}

		@Override
		protected float hpMult()  { return 1.65f; }

		@Override
		protected float dmgMult() { return 1.12f; }

		@Override
		protected float drMult()  { return 1.30f; }

		@Override
		protected boolean act() {
			if (chargeTarget != -1) {
				releaseCrystalPulse();
				return true;
			}
			if (pulseCooldown > 0) pulseCooldown--;
			if (state == HUNTING && enemy != null && enemy.isAlive()
					&& pulseCooldown <= 0
					&& Dungeon.level.distance(pos, enemy.pos) <= 5
					&& new Ballistica(pos, enemy.pos, Ballistica.MAGIC_BOLT).collisionPos == enemy.pos) {
				beginCrystalCharge(enemy.pos);
				return true;
			}
			return super.act();
		}

		private void beginCrystalCharge(int target) {
			chargeTarget = target;
			pulseCooldown = 4;
			spend(1f);
			if (sprite instanceof RiftMobSprites.CrystalWardenSprite) {
				((RiftMobSprites.CrystalWardenSprite) sprite).setCharging(true);
			}
			if (sprite != null && sprite.visible) {
				sprite.showStatus(CharSprite.WARNING, ModLang.t("CHARGING!", "กำลังรวมผลึก!"));
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			}
			showCrystalTelegraph(target);
			GLog.w(ModLang.t(
					"The Crystal Warden locks onto your position and gathers freezing shards!",
					"ผู้คุมผลึกครามล็อกเป้าหมายและกำลังรวบรวมเศษผลึกเยือกแข็ง!"));
		}

		private void showCrystalTelegraph(int center) {
			if (center < 0 || center >= Dungeon.level.length()) return;
			int[] offsets = new int[]{0, -1, 1, -Dungeon.level.width(), Dungeon.level.width()};
			for (int off : offsets) {
				int c = center + off;
				if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(Speck.factory(Speck.LIGHT), 4);
				}
			}
		}

		public static class CrystalPulse {}

		private void releaseCrystalPulse() {
			int center = chargeTarget;
			chargeTarget = -1;
			spend(1f);
			if (sprite instanceof RiftMobSprites.CrystalWardenSprite) {
				((RiftMobSprites.CrystalWardenSprite) sprite).setCharging(false);
			}
			if (sprite != null && sprite.visible) {
				sprite.attack(center);
				Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			}

			int[] offsets = new int[]{0, -1, 1, -Dungeon.level.width(), Dungeon.level.width()};
			for (int off : offsets) {
				int c = center + off;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(Speck.factory(Speck.STAR), 6);
				}
				Char ch = Actor.findChar(c);
				if (ch != null && ch.alignment != this.alignment) {
					int dmg = Math.round(damageRoll() * 1.25f * AscensionChallenge.statModifier(this));
					ch.damage(dmg, new CrystalPulse());
					if (ch.isAlive()) {
						Buff.affect(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill.class, 2f);
					} else if (ch == Dungeon.hero) {
						Badges.validateDeathFromEnemyMagic();
						Dungeon.fail(this);
						GLog.n(ModLang.t(
								"Shattered by the Crystal Warden's pulse...",
								"ถูกคลื่นผลึกของผู้คุมผลึกครามบดขยี้..."));
					}
				}
			}
		}

		@Override
		public void die(Object cause) {
			if (sprite instanceof RiftMobSprites.CrystalWardenSprite) {
				((RiftMobSprites.CrystalWardenSprite) sprite).setCharging(false);
			}
			super.die(cause);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(PULSE_CD, pulseCooldown);
			bundle.put(CHARGE_TARGET, chargeTarget);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			pulseCooldown = bundle.getInt(PULSE_CD);
			chargeTarget = bundle.contains(CHARGE_TARGET) ? bundle.getInt(CHARGE_TARGET) : -1;
		}

		@Override
		public String name() {
			return ModLang.t("Crystal Warden", "ผู้คุมผลึกคราม");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A floating sentinel carved from living azure crystal. It pauses to lock onto a cross-shaped zone before unleashing a freezing pulse — step aside when it begins to glow.",
					"ผู้พิทักษ์ลอยฟ้าที่สลักจากผลึกครามมีชีวิต มันจะหยุดชาร์จเพื่อล็อกพื้นที่รูปกากบาทก่อนปล่อยคลื่นเยือกแข็ง — รีบหลบออกจากจุดเป้าหมายเมื่อมันเปล่งแสง");
		}
	}

	// =========================================================================
	// GOLDEN VAULT RIFT MINI-BOSS: GILDED AUTOMATON
	// =========================================================================

	public static class GildedAutomaton extends RiftMob {

		private int slamCooldown = 2;
		private int slamTarget = -1;
		private boolean enraged = false;

		private static final String SLAM_CD = "ga_slam_cd";
		private static final String SLAM_TARGET = "ga_slam_target";
		private static final String ENRAGED = "ga_enraged";

		{
			spriteClass = RiftMobSprites.GildedAutomatonSprite.class;
			loot = com.shatteredpixel.shatteredpixeldungeon.items.special.WhetstoneOfFury.class;
			lootChance = 0.50f;
			properties.add(Property.MINIBOSS);
			properties.add(Property.INORGANIC);
		}

		@Override
		protected float hpMult()  { return 1.85f; }

		@Override
		protected float dmgMult() { return enraged ? 1.38f : 1.15f; }

		@Override
		protected float drMult()  { return 1.50f; }

		@Override
		protected boolean act() {
			if (slamTarget != -1) {
				releaseVaultSlam();
				return true;
			}
			if (slamCooldown > 0) slamCooldown--;
			if (state == HUNTING && enemy != null && enemy.isAlive()
					&& slamCooldown <= 0
					&& Dungeon.level.distance(pos, enemy.pos) <= 2) {
				beginVaultSlam(enemy.pos);
				return true;
			}
			return super.act();
		}

		private void beginVaultSlam(int target) {
			slamTarget = target;
			slamCooldown = 4;
			spend(1f);
			if (sprite instanceof RiftMobSprites.GildedAutomatonSprite) {
				((RiftMobSprites.GildedAutomatonSprite) sprite).setCharging(true);
			}
			if (sprite != null && sprite.visible) {
				sprite.showStatus(CharSprite.WARNING, ModLang.t("WINDING UP!", "ง้างหมัดทุบ!"));
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
			}
			if (target >= 0 && target < Dungeon.level.length() && Dungeon.level.heroFOV[target]) {
				CellEmitter.get(target).burst(FlameParticle.FACTORY, 5);
			}
			GLog.w(ModLang.t(
					"The Gilded Automaton raises both heavy fists toward your footing!",
					"อสุรกลทองคำเงื้อกำปั้นหนักทั้งสองขึ้นเล็งมาที่พื้นใต้เท้าคุณ!"));
		}

		public static class VaultSlam {}

		private void releaseVaultSlam() {
			int center = slamTarget;
			slamTarget = -1;
			spend(1f);
			if (sprite instanceof RiftMobSprites.GildedAutomatonSprite) {
				((RiftMobSprites.GildedAutomatonSprite) sprite).setCharging(false);
			}
			if (sprite != null && sprite.visible) {
				sprite.attack(center);
				Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			}
			com.watabou.noosa.Camera.main.shake(3f, 0.25f);

			for (int n : PathFinder.NEIGHBOURS9) {
				int c = center + n;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				if (Dungeon.level.heroFOV[c]) {
					CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 5);
				}
				Char ch = Actor.findChar(c);
				if (ch != null && ch.alignment != this.alignment) {
					int dmg = Math.round(damageRoll() * 1.35f * AscensionChallenge.statModifier(this));
					ch.damage(dmg, new VaultSlam());
					if (ch.isAlive()) {
						Buff.affect(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, 1f);
					} else if (ch == Dungeon.hero) {
						Dungeon.fail(this);
						GLog.n(ModLang.t(
								"Crushed flat beneath the Gilded Automaton...",
								"ถูกอสุรกลทองคำทุบจนแหลกลาญ..."));
					}
				}
			}
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!enraged && isAlive() && HP <= Math.round(HT * 0.40f)) {
				enraged = true;
				Buff.affect(this, Barrier.class).setShield(Math.max(8, HT / 5));
				if (sprite instanceof RiftMobSprites.GildedAutomatonSprite) {
					((RiftMobSprites.GildedAutomatonSprite) sprite).setEnraged(true);
				}
				if (sprite != null && sprite.visible) {
					sprite.showStatus(CharSprite.NEGATIVE, ModLang.t("AVARICE!", "โลภคลั่ง!"));
					CellEmitter.center(pos).burst(Speck.factory(Speck.COIN), 10);
					Sample.INSTANCE.play(Assets.Sounds.GOLD);
				}
				GLog.w(ModLang.t(
						"The Gilded Automaton's ruby core overloads in greedy fury!",
						"แกนทับทิมของอสุรกลทองคำโอเวอร์โหลดด้วยความโลภคลั่ง!"));
			}
		}

		@Override
		public void die(Object cause) {
			if (sprite instanceof RiftMobSprites.GildedAutomatonSprite) {
				((RiftMobSprites.GildedAutomatonSprite) sprite).setCharging(false);
			}
			// Always drop bonus gold pile along with loot
			Dungeon.level.drop(new Gold(Random.IntRange(40, 80) + scaledDepth * 8), pos).sprite.drop();
			super.die(cause);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(SLAM_CD, slamCooldown);
			bundle.put(SLAM_TARGET, slamTarget);
			bundle.put(ENRAGED, enraged);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			slamCooldown = bundle.getInt(SLAM_CD);
			slamTarget = bundle.contains(SLAM_TARGET) ? bundle.getInt(SLAM_TARGET) : -1;
			enraged = bundle.getBoolean(ENRAGED);
		}

		@Override
		public String name() {
			return ModLang.t("Gilded Automaton", "อสุรกลทองคำ");
		}

		@Override
		public String description() {
			return ModLang.t(
					"An ancient treasure-vault construct plated in gilded armor. It winds up a crushing 3×3 slam that stuns anyone left standing in place, and surges with fury when damaged.",
					"โกเลมจักรกลโบราณผู้เฝ้าคลังทองคำ มันจะง้างหมัดทุบพื้น 3×3 เพื่อทำให้เป้าหมายมึนงง และจะคลั่งด้วยความโลภเมื่อพลังชีวิตลดต่ำ");
		}
	}

	// =========================================================================
	// SECRET DUNGEON (VEIN PORTAL) MINI-BOSS: VEIN STALKER
	// =========================================================================

	public static class VeinStalker extends RiftMob {

		private int blinkCooldown = 3;
		private int blinkTarget = -1;
		private boolean lowHpBlinkUsed = false;

		private static final String BLINK_CD = "vs_blink_cd";
		private static final String BLINK_TARGET = "vs_blink_target";
		private static final String LOW_HP_BLINK = "vs_low_hp_blink";

		{
			spriteClass = RiftMobSprites.VeinStalkerSprite.class;
			loot = com.shatteredpixel.shatteredpixeldungeon.items.special.RiftEmber.class;
			lootChance = 0.70f;
			properties.add(Property.MINIBOSS);
		}

		@Override
		protected float hpMult()  { return 1.45f; }

		@Override
		protected float dmgMult() { return 1.18f; }

		@Override
		protected float drMult()  { return 1.10f; }

		@Override
		protected boolean act() {
			if (blinkTarget != -1) {
				executeVoidBlink();
				return true;
			}
			if (blinkCooldown > 0) blinkCooldown--;
			boolean shouldBlink = state == HUNTING && enemy != null && enemy.isAlive()
					&& (blinkCooldown <= 0 || (!lowHpBlinkUsed && HP <= Math.round(HT * 0.70f)));
			if (shouldBlink) {
				int chosen = pickBlinkCell(enemy.pos);
				if (chosen != -1) {
					if (HP <= Math.round(HT * 0.70f)) lowHpBlinkUsed = true;
					beginVoidBlink(chosen);
					return true;
				}
			}
			return super.act();
		}

		private int pickBlinkCell(int around) {
			ArrayList<Integer> candidates = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = around + n;
				if (c >= 0 && c < Dungeon.level.length()
						&& c != pos
						&& Dungeon.level.passable[c]
						&& Actor.findChar(c) == null) {
					candidates.add(c);
				}
			}
			return candidates.isEmpty() ? -1 : Random.element(candidates);
		}

		private void beginVoidBlink(int targetCell) {
			blinkTarget = targetCell;
			blinkCooldown = 5;
			spend(1f);
			if (sprite instanceof RiftMobSprites.VeinStalkerSprite) {
				((RiftMobSprites.VeinStalkerSprite) sprite).setCharging(true);
			}
			if (sprite != null && sprite.visible) {
				sprite.showStatus(CharSprite.WARNING, ModLang.t("RIFT STIRRING...", "รอยแยกสั่นไหว..."));
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			}
			if (Dungeon.level.heroFOV[targetCell]) {
				CellEmitter.center(targetCell).burst(ShadowParticle.UP, 8);
			}
			GLog.w(ModLang.t(
					"Shadows tear open beside you — the Vein Stalker prepares to strike!",
					"เงามืดฉีกเปิดออกข้างตัวคุณ — ผู้เฝ้ารอยแยกกำลังเตรียมวาร์ปมาฟัน!"));
		}

		private void executeVoidBlink() {
			int dest = blinkTarget;
			blinkTarget = -1;
			spend(1f);
			if (sprite instanceof RiftMobSprites.VeinStalkerSprite) {
				((RiftMobSprites.VeinStalkerSprite) sprite).setCharging(false);
			}

			if (dest >= 0 && dest < Dungeon.level.length()
					&& Dungeon.level.passable[dest]
					&& Actor.findChar(dest) == null) {
				if (Dungeon.level.heroFOV[pos]) {
					CellEmitter.center(pos).burst(ShadowParticle.UP, 6);
				}
				pos = dest;
				if (sprite != null) {
					sprite.place(dest);
				}
				if (Dungeon.level.heroFOV[dest]) {
					CellEmitter.center(dest).burst(ShadowParticle.CURSE, 8);
					Sample.INSTANCE.play(Assets.Sounds.MELD);
				}
			}

			// Strike enemy if still adjacent after blink
			if (enemy != null && enemy.isAlive() && Dungeon.level.adjacent(pos, enemy.pos)) {
				if (sprite != null && sprite.visible) {
					sprite.attack(enemy.pos);
				}
				if (hit(this, enemy, true)) {
					int dmg = Math.round(damageRoll() * 1.15f * AscensionChallenge.statModifier(this));
					enemy.damage(dmg, this);
					if (enemy.isAlive()) {
						Buff.affect(enemy, Hex.class, 3f);
					} else if (enemy == Dungeon.hero) {
						Dungeon.fail(this);
						GLog.n(ModLang.t(
								"Claimed by the Vein Stalker in the hidden rift...",
								"ถูกผู้เฝ้ารอยแยกปลิดชีพในมิติลับ..."));
					}
				} else if (enemy.sprite != null) {
					enemy.sprite.showStatus(CharSprite.NEUTRAL, enemy.defenseVerb());
				}
			}
		}

		@Override
		public void die(Object cause) {
			if (sprite instanceof RiftMobSprites.VeinStalkerSprite) {
				((RiftMobSprites.VeinStalkerSprite) sprite).setCharging(false);
			}
			super.die(cause);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(BLINK_CD, blinkCooldown);
			bundle.put(BLINK_TARGET, blinkTarget);
			bundle.put(LOW_HP_BLINK, lowHpBlinkUsed);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			blinkCooldown = bundle.getInt(BLINK_CD);
			blinkTarget = bundle.contains(BLINK_TARGET) ? bundle.getInt(BLINK_TARGET) : -1;
			lowHpBlinkUsed = bundle.getBoolean(LOW_HP_BLINK);
		}

		@Override
		public String name() {
			return ModLang.t("Vein Stalker", "ผู้เฝ้ารอยแยก");
		}

		@Override
		public String description() {
			return ModLang.t(
					"A phantom hunter bound to hidden rift sanctuaries. Shadows ripple at the exact tile it plans to step through before delivering a hexing slash.",
					"นักล่าเงามิติที่ผูกมัดกับแท่นบูชาลับ รอยเงาจะสั่นไหวตรงจุดที่มันกำลังจะวาร์ปออกมาก่อนลงเคียวสาปใส่เป้าหมาย");
		}
	}
}
