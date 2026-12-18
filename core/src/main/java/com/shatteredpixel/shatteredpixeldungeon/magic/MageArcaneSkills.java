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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FireImbue;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Stamina;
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
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;

/**
 * Mage-exclusive 3-Branch Learnable & Upgradeable Active Skill System.
 * Mages cannot absorb Monster Essences; instead, their talent tree is replaced
 * by 12 active skills split across 3 branches (Pyromancy, Cryo-Storm, Arcane & Void)
 * and 4 tiers (unlocking at Lv.1, Lv.6, Lv.12, Lv.18), each upgradeable from Rank 1 to Rank 3.
 */
public class MageArcaneSkills extends Buff {

	{
		revivePersists = true;
	}

	public static final int[] TIER_UNLOCK_LEVELS = {0, 1, 6, 12, 18};
	public static final int MAX_RANK = 3;

	public enum Branch {
		PYROMANCY(
				"Pyromancy", "สายเพลิง",
				"Fire", "เพลิง",
				"Explosive fire spells, wide burns, knockback, and phoenix regeneration.",
				"เวทไฟระเบิดพลังสูง เผาผลาญเป็นวงกว้าง ผลักกระเด็น และฟื้นฟูด้วยเปลวเพลิงฟีนิกซ์",
				0xFF6633
		),
		CRYO_STORM(
				"Cryo-Storm", "สายน้ำแข็ง-อัสนี",
				"Cryo", "เหมันต์",
				"Freezing control, chilling spears, chain lightning, and tempest storms.",
				"เวทควบคุมน้ำแข็ง แช่แข็งศัตรู ฟาดสายฟ้าต่อเนื่อง และพายุเหมันต์อัสนี",
				0x44CCFF
		),
		ARCANE_VOID(
				"Arcane & Void", "สายอาร์เคน-มิติ",
				"Arcane", "อาร์เคน",
				"Pure mana bolts, wand recharging, spatial blinking, and arcane overcharge.",
				"ศรเวทเจาะเกราะ ฟื้นชาร์จไม้คทา วาร์ปข้ามมิติ และโอเวอร์ชาร์จพลังเวท",
				0xCC77FF
		);

		private final String titleEn;
		private final String titleTh;
		private final String shortEn;
		private final String shortTh;
		private final String descEn;
		private final String descTh;
		private final int color;

		Branch(String titleEn, String titleTh,
			   String shortEn, String shortTh,
			   String descEn, String descTh,
			   int color) {
			this.titleEn = titleEn;
			this.titleTh = titleTh;
			this.shortEn = shortEn;
			this.shortTh = shortTh;
			this.descEn = descEn;
			this.descTh = descTh;
			this.color = color;
		}

		public String title() {
			return ModLang.t(titleEn, titleTh);
		}

		public String shortTitle() {
			return ModLang.t(shortEn, shortTh);
		}

		public String desc() {
			return ModLang.t(descEn, descTh);
		}

		public int color() {
			return color;
		}
	}

	public enum Spell {
		// Branch 1: PYROMANCY
		FIREBOLT(
				Branch.PYROMANCY, 1, ItemSpriteSheet.WAND_FIREBOLT,
				new int[]{10, 8, 6},
				"Firebolt", "ศรเพลิงพิโรธ",
				"Fires a targeted piercing fire bolt that inflicts Burning.",
				"ยิงศรเพลิงไปยังเป้าหมายที่เลือก ทำดาเมจเวทและเผาไหม้ศัตรู",
				new String[]{
						"Lv.1: (7+2×Lv–13+3×Lv) fire dmg + Burning, CD 10t",
						"Lv.2: (10+2×Lv–18+3×Lv) dmg + 50% splash burn to adjacent foes, CD 8t",
						"Lv.3: (14+3×Lv–24+4×Lv) dmg + 75% splash burn to adjacent foes, CD 6t"
				},
				new String[]{
						"Lv.1: ดาเมจไฟ (7+2×Lv–13+3×Lv) + เผาไหม้, CD 10t",
						"Lv.2: ดาเมจ (10+2×Lv–18+3×Lv) + ระเบิดไฟ 50% ใส่ศัตรูรอบเป้าหมาย, CD 8t",
						"Lv.3: ดาเมจ (14+3×Lv–24+4×Lv) + ระเบิดไฟ 75% ใส่ศัตรูรอบเป้าหมาย, CD 6t"
				}
		),
		FLAME_WAVE(
				Branch.PYROMANCY, 2, ItemSpriteSheet.BREW_INFERNAL,
				new int[]{22, 18, 15},
				"Flame Wave", "คลื่นอัคคี",
				"Unleashes a ring of fire hitting all visible enemies within 3 tiles.",
				"ปลดปล่อยวงแหวนเพลิงโจมตีศัตรูที่มองเห็นทั้งหมดภายในรัศมี 3 ช่อง",
				new String[]{
						"Lv.1: (12+2×Lv–20+3×Lv) fire dmg + Burning, CD 22t",
						"Lv.2: (16+3×Lv–26+4×Lv) dmg + Burning + Knockback 1 tile, CD 18t",
						"Lv.3: (22+3×Lv–34+5×Lv) dmg + Burning + Knockback + Cripple (4t), CD 15t"
				},
				new String[]{
						"Lv.1: ดาเมจไฟ (12+2×Lv–20+3×Lv) + เผาไหม้, CD 22t",
						"Lv.2: ดาเมจ (16+3×Lv–26+4×Lv) + เผาไหม้ + ผลักกระเด็น 1 ช่อง, CD 18t",
						"Lv.3: ดาเมจ (22+3×Lv–34+5×Lv) + เผาไหม้ + ผลักกระเด็น + ขาพิการ 4 เทิร์น, CD 15t"
				}
		),
		PHOENIX_WARD(
				Branch.PYROMANCY, 3, ItemSpriteSheet.ELIXIR_DRAGON,
				new int[]{35, 30, 25},
				"Phoenix Ward", "เกราะฟีนิกซ์",
				"Wraps you in phoenix flames: grants Barrier, Fire Imbue, healing, and cleanses Burning/Chill/Poison.",
				"ห่อหุ้มร่างด้วยเปลวเพลิงฟีนิกซ์: สร้างโล่มานา เคลือบไฟ ฟื้นฟูเลือด และล้างสถานะเผาไหม้/หนาว/พิษ",
				new String[]{
						"Lv.1: Shield (14+3×Lv), Fire Imbue 6t, Heal 10% Max HP, Cleanse, CD 35t",
						"Lv.2: Shield (20+4×Lv), Fire Imbue 9t, Heal 18% Max HP, Cleanse, CD 30t",
						"Lv.3: Shield (28+5×Lv), Fire Imbue 12t, Heal 26% Max HP, Cleanse, CD 25t"
				},
				new String[]{
						"Lv.1: โล่ (14+3×Lv), เคลือบไฟ 6t, ฮีล 10% Max HP, ล้างดีบัฟ, CD 35t",
						"Lv.2: โล่ (20+4×Lv), เคลือบไฟ 9t, ฮีล 18% Max HP, ล้างดีบัฟ, CD 30t",
						"Lv.3: โล่ (28+5×Lv), เคลือบไฟ 12t, ฮีล 26% Max HP, ล้างดีบัฟ, CD 25t"
				}
		),
		METEOR_CATACLYSM(
				Branch.PYROMANCY, 4, ItemSpriteSheet.FIRE_BOMB,
				new int[]{60, 50, 40},
				"Meteor Cataclysm", "อุกกาบาตทำลายล้าง",
				"Ultimate Pyromancy! Calls blazing meteors onto all visible enemies and grants you a fire Barrier.",
				"มหาเวทสายเพลิง! ถล่มอุกกาบาตใส่ศัตรูทุกตัวในระยะมองเห็น พร้อมสร้างโล่เพลิงป้องกันตัว",
				new String[]{
						"Lv.1: (30+3×Lv–48+5×Lv) dmg + Burning + Vulnerable 4t + Shield (20+2×Lv), CD 60t",
						"Lv.2: (40+4×Lv–64+6×Lv) dmg + Burning + Vulnerable 6t + Shield (28+3×Lv), CD 50t",
						"Lv.3: (52+5×Lv–82+7×Lv) dmg + Burning + Vulnerable 8t + Shield (38+4×Lv), CD 40t"
				},
				new String[]{
						"Lv.1: ดาเมจ (30+3×Lv–48+5×Lv) + เผาไหม้ + เปราะบาง 4t + โล่ (20+2×Lv), CD 60t",
						"Lv.2: ดาเมจ (40+4×Lv–64+6×Lv) + เผาไหม้ + เปราะบาง 6t + โล่ (28+3×Lv), CD 50t",
						"Lv.3: ดาเมจ (52+5×Lv–82+7×Lv) + เผาไหม้ + เปราะบาง 8t + โล่ (38+4×Lv), CD 40t"
				}
		),

		// Branch 2: CRYO_STORM
		FROST_SHARD(
				Branch.CRYO_STORM, 1, ItemSpriteSheet.WAND_FROST,
				new int[]{10, 8, 6},
				"Frost Shard", "หอกน้ำแข็ง",
				"Hurls a targeted icy spear that Chills the foe—and Freezes if already Chilled or at Lv.3.",
				"ขว้างหอกน้ำแข็งใส่เป้าหมายที่เลือก ทำให้ติดหนาวเหน็บ และแช่แข็งทันทีหากเป้าหมายหนาวอยู่แล้วหรืออัปถึง Lv.3",
				new String[]{
						"Lv.1: (6+2×Lv–12+3×Lv) cold dmg + Chill 4t (Freeze 3t if Chilled), CD 10t",
						"Lv.2: (9+2×Lv–17+3×Lv) cold dmg + Chill 6t (Freeze 3t if Chilled), CD 8t",
						"Lv.3: (13+3×Lv–23+4×Lv) cold dmg + Guaranteed Freeze 3t & Chill 8t, CD 6t"
				},
				new String[]{
						"Lv.1: ดาเมจน้ำแข็ง (6+2×Lv–12+3×Lv) + หนาว 4t (แช่แข็ง 3t ถ้าหนาวอยู่), CD 10t",
						"Lv.2: ดาเมจน้ำแข็ง (9+2×Lv–17+3×Lv) + หนาว 6t (แช่แข็ง 3t ถ้าหนาวอยู่), CD 8t",
						"Lv.3: ดาเมจน้ำแข็ง (13+3×Lv–23+4×Lv) + แช่แข็ง 3t ทันที + หนาว 8t, CD 6t"
				}
		),
		FROST_NOVA(
				Branch.CRYO_STORM, 2, ItemSpriteSheet.FROST_BOMB,
				new int[]{28, 24, 20},
				"Frost Nova", "พายุเยือกแข็ง",
				"Detonates an icy shockwave within 3 tiles, damaging, Freezing, and Chilling nearby enemies.",
				"ระเบิดคลื่นเยือกแข็งรอบตัวรัศมี 3 ช่อง ทำดาเมจ แช่แข็ง และหน่วงความเร็วศัตรูรอบข้าง",
				new String[]{
						"Lv.1: (10+2×Lv–18+3×Lv) cold dmg + Frost 3t + Chill 5t, CD 28t",
						"Lv.2: (14+3×Lv–24+4×Lv) cold dmg + Frost 4t + Chill 7t, CD 24t",
						"Lv.3: (19+3×Lv–32+5×Lv) cold dmg + Frost 5t + Chill 9t, CD 20t"
				},
				new String[]{
						"Lv.1: ดาเมจน้ำแข็ง (10+2×Lv–18+3×Lv) + แช่แข็ง 3t + หนาว 5t, CD 28t",
						"Lv.2: ดาเมจน้ำแข็ง (14+3×Lv–24+4×Lv) + แช่แข็ง 4t + หนาว 7t, CD 24t",
						"Lv.3: ดาเมจน้ำแข็ง (19+3×Lv–32+5×Lv) + แช่แข็ง 5t + หนาว 9t, CD 20t"
				}
		),
		CHAIN_LIGHTNING(
				Branch.CRYO_STORM, 3, ItemSpriteSheet.WAND_LIGHTNING,
				new int[]{32, 27, 22},
				"Chain Lightning", "อัสนีบาตต่อเนื่อง",
				"Arcs high-voltage lightning across the nearest visible enemies with a chance to Paralyze.",
				"ฟาดสายฟ้าแรงสูงชิ่งต่อเนื่องใส่ศัตรูที่ใกล้ที่สุดในระยะมองเห็น พร้อมโอกาสทำให้เป็นอัมพาต",
				new String[]{
						"Lv.1: Up to 3 foes, (16+3×Lv–28+4×Lv) dmg, 35% Paralyze 2t, CD 32t",
						"Lv.2: Up to 4 foes, (22+3×Lv–36+5×Lv) dmg, 45% Paralyze 2t, CD 27t",
						"Lv.3: Up to 5 foes, (28+4×Lv–46+6×Lv) dmg, 60% Paralyze 3t, CD 22t"
				},
				new String[]{
						"Lv.1: สูงสุด 3 ตัว, ดาเมจ (16+3×Lv–28+4×Lv), โอกาสสตั๊น 35% (2t), CD 32t",
						"Lv.2: สูงสุด 4 ตัว, ดาเมจ (22+3×Lv–36+5×Lv), โอกาสสตั๊น 45% (2t), CD 27t",
						"Lv.3: สูงสุด 5 ตัว, ดาเมจ (28+4×Lv–46+6×Lv), โอกาสสตั๊น 60% (3t), CD 22t"
				}
		),
		TEMPEST_MAELSTROM(
				Branch.CRYO_STORM, 4, ItemSpriteSheet.BREW_SHOCKING,
				new int[]{58, 48, 38},
				"Tempest Maelstrom", "มหาพายุเหมันต์อัสนี",
				"Ultimate Cryo-Storm! Blasts all visible foes with blizzard-lightning, Freezing & Paralyzing them while surging your speed.",
				"มหาเวทสายน้ำแข็ง-อัสนี! เรียกพายุหิมะและสายฟ้าฟาดศัตรูทุกตัวในระยะมองเห็น แช่แข็งและสตั๊น พร้อมเร่งความเร็วให้จอมเวท",
				new String[]{
						"Lv.1: (26+3×Lv–42+5×Lv) dmg, Frost 3t, Paralyze 2t; Haste 4t & Stamina 6t, CD 58t",
						"Lv.2: (34+4×Lv–56+6×Lv) dmg, Frost 4t, Paralyze 3t; Haste 6t & Stamina 8t, CD 48t",
						"Lv.3: (44+5×Lv–72+7×Lv) dmg, Frost 5t, Paralyze 3t; Haste 8t & Stamina 10t, CD 38t"
				},
				new String[]{
						"Lv.1: ดาเมจ (26+3×Lv–42+5×Lv), แช่แข็ง 3t, สตั๊น 2t; เร่งเร็ว 4t & สตามิน่า 6t, CD 58t",
						"Lv.2: ดาเมจ (34+4×Lv–56+6×Lv), แช่แข็ง 4t, สตั๊น 3t; เร่งเร็ว 6t & สตามิน่า 8t, CD 48t",
						"Lv.3: ดาเมจ (44+5×Lv–72+7×Lv), แช่แข็ง 5t, สตั๊น 3t; เร่งเร็ว 8t & สตามิน่า 10t, CD 38t"
				}
		),

		// Branch 3: ARCANE_VOID
		ARCANE_BOLT(
				Branch.ARCANE_VOID, 1, ItemSpriteSheet.WAND_MAGIC_MISSILE,
				new int[]{10, 8, 6},
				"Arcane Bolt", "ศรเวททะลวง",
				"Fires a targeted pure-mana bolt dealing armor-piercing damage, inflicting Vulnerable, and recharging all wands.",
				"ยิงศรมานาบริสุทธิ์เจาะเกราะใส่เป้าหมายที่เลือก ทำให้เปราะบาง และฟื้นชาร์จไม้คทาทุกชิ้น",
				new String[]{
						"Lv.1: (6+2×Lv–12+3×Lv) dmg + Vulnerable 3t + 0.5 wand charge, CD 10t",
						"Lv.2: (9+2×Lv–17+3×Lv) dmg + Vulnerable 4t + 1.0 wand charge, CD 8t",
						"Lv.3: (13+3×Lv–23+4×Lv) dmg + Vulnerable 5t + 1.5 wand charges, CD 6t"
				},
				new String[]{
						"Lv.1: ดาเมจเวท (6+2×Lv–12+3×Lv) + เปราะบาง 3t + ฟื้นคทา 0.5 ชาร์จ, CD 10t",
						"Lv.2: ดาเมจเวท (9+2×Lv–17+3×Lv) + เปราะบาง 4t + ฟื้นคทา 1.0 ชาร์จ, CD 8t",
						"Lv.3: ดาเมจเวท (13+3×Lv–23+4×Lv) + เปราะบาง 5t + ฟื้นคทา 1.5 ชาร์จ, CD 6t"
				}
		),
		MANA_BARRIER(
				Branch.ARCANE_VOID, 2, ItemSpriteSheet.ELIXIR_ARCANE,
				new int[]{26, 22, 18},
				"Mana Barrier", "เกราะมานาบริสุทธิ์",
				"Conjures a strong arcane Barrier, grants Bless, and recharges all wands & staff.",
				"สร้างโล่มานาสุดแกร่ง รับบัฟอวยพร และฟื้นฟูชาร์จให้ไม้คทาทุกชิ้นทันที",
				new String[]{
						"Lv.1: Shield (12+3×Lv), Bless 5t, +1 charge to all wands, CD 26t",
						"Lv.2: Shield (18+4×Lv), Bless 7t, +2 charges to all wands, CD 22t",
						"Lv.3: Shield (26+5×Lv), Bless 9t, +3 charges to all wands, CD 18t"
				},
				new String[]{
						"Lv.1: โล่มานา (12+3×Lv), อวยพร 5t, +1 ชาร์จไม้คทาทุกชิ้น, CD 26t",
						"Lv.2: โล่มานา (18+4×Lv), อวยพร 7t, +2 ชาร์จไม้คทาทุกชิ้น, CD 22t",
						"Lv.3: โล่มานา (26+5×Lv), อวยพร 9t, +3 ชาร์จไม้คทาทุกชิ้น, CD 18t"
				}
		),
		PHASE_BLINK(
				Branch.ARCANE_VOID, 3, ItemSpriteSheet.PHASE_SHIFT,
				new int[]{26, 21, 16},
				"Phase Blink", "วาร์ปมิติพริบตา",
				"Teleports instantaneously to a chosen visible tile, granting Invisibility and Haste.",
				"วาร์ปข้ามมิติไปยังช่องที่มองเห็นได้ตามที่เลือกทันที พร้อมรับสถานะล่องหนและเร่งความเร็ว",
				new String[]{
						"Lv.1: Blink up to 5 tiles, Invisibility 3t & Haste 3t, CD 26t",
						"Lv.2: Blink up to 6 tiles, Invisibility 4t & Haste 4t, CD 21t",
						"Lv.3: Blink up to 8 tiles, Invisibility 5t & Haste 5t, CD 16t"
				},
				new String[]{
						"Lv.1: วาร์ปไกล 5 ช่อง, ล่องหน 3t & เร่งความเร็ว 3t, CD 26t",
						"Lv.2: วาร์ปไกล 6 ช่อง, ล่องหน 4t & เร่งความเร็ว 4t, CD 21t",
						"Lv.3: วาร์ปไกล 8 ช่อง, ล่องหน 5t & เร่งความเร็ว 5t, CD 16t"
				}
		),
		ARCANE_OVERCHARGE(
				Branch.ARCANE_VOID, 4, ItemSpriteSheet.WILD_ENERGY,
				new int[]{52, 44, 36},
				"Arcane Overcharge", "โอเวอร์ชาร์จมานา",
				"Ultimate Arcane surge! Emits an arcane pulse within 4 tiles, hugely recharges all wands, and grants Recharging, Adrenaline & Mind Vision.",
				"มหาเวทสายอาร์เคน! ระเบิดคลื่นเวทในรัศมี 4 ช่อง ฟื้นชาร์จไม้คทาทุกชิ้นมหาศาล พร้อมบัฟรีชาร์จ อะดรีนาลีน และมองทะลุ",
				new String[]{
						"Lv.1: Pulse (18+2×Lv–30+3×Lv) & Vulnerable 5t, +3 wand charges, Recharging 10t, Adrenaline 8t, Mind Vision 10t, CD 52t",
						"Lv.2: Pulse (24+3×Lv–40+4×Lv) & Vulnerable 5t, +4 wand charges, Recharging 13t, Adrenaline 10t, Mind Vision 14t, CD 44t",
						"Lv.3: Pulse (32+4×Lv–52+5×Lv) & Vulnerable 5t, +5 wand charges, Recharging 16t, Adrenaline 12t, Mind Vision 18t, CD 36t"
				},
				new String[]{
						"Lv.1: คลื่นเวท (18+2×Lv–30+3×Lv) + เปราะบาง 5t, +3 ชาร์จคทา, รีชาร์จ 10t, อะดรีนาลีน 8t, มองทะลุ 10t, CD 52t",
						"Lv.2: คลื่นเวท (24+3×Lv–40+4×Lv) + เปราะบาง 5t, +4 ชาร์จคทา, รีชาร์จ 13t, อะดรีนาลีน 10t, มองทะลุ 14t, CD 44t",
						"Lv.3: คลื่นเวท (32+4×Lv–52+5×Lv) + เปราะบาง 5t, +5 ชาร์จคทา, รีชาร์จ 16t, อะดรีนาลีน 12t, มองทะลุ 18t, CD 36t"
				}
		);

		public final Branch branch;
		public final int tier;
		public final int icon;
		private final int[] cooldowns;
		public final String nameEn;
		public final String nameTh;
		private final String baseDescEn;
		private final String baseDescTh;
		private final String[] rankDescsEn;
		private final String[] rankDescsTh;

		Spell(Branch branch, int tier, int icon, int[] cooldowns,
			  String nameEn, String nameTh,
			  String baseDescEn, String baseDescTh,
			  String[] rankDescsEn, String[] rankDescsTh) {
			this.branch = branch;
			this.tier = tier;
			this.icon = icon;
			this.cooldowns = cooldowns;
			this.nameEn = nameEn;
			this.nameTh = nameTh;
			this.baseDescEn = baseDescEn;
			this.baseDescTh = baseDescTh;
			this.rankDescsEn = rankDescsEn;
			this.rankDescsTh = rankDescsTh;
		}

		public Branch branch() {
			return branch;
		}

		public int tier() {
			return tier;
		}

		public int unlockLevel() {
			return TIER_UNLOCK_LEVELS[tier];
		}

		public String title() {
			return ModLang.t(nameEn, nameTh);
		}

		public String localizedName() {
			return title();
		}

		public int cooldownForRank(int rank) {
			int idx = Math.max(0, Math.min(MAX_RANK - 1, (rank <= 0 ? 1 : rank) - 1));
			return cooldowns[idx];
		}

		public String shortRankDesc(int rank) {
			int idx = Math.max(0, Math.min(MAX_RANK - 1, (rank <= 0 ? 1 : rank) - 1));
			return ModLang.t(rankDescsEn[idx], rankDescsTh[idx]);
		}

		public String desc(int rank) {
			StringBuilder sb = new StringBuilder();
			sb.append(ModLang.t(baseDescEn, baseDescTh)).append("\n\n");
			for (int r = 1; r <= MAX_RANK; r++) {
				String line = ModLang.t(rankDescsEn[r - 1], rankDescsTh[r - 1]);
				if (rank == r) {
					sb.append("_▸ ").append(line).append("_");
				} else if (rank <= 0 && r == 1) {
					sb.append("_").append(line).append("_");
				} else {
					sb.append(line);
				}
				if (r < MAX_RANK) sb.append("\n");
			}
			return sb.toString();
		}

		public static Spell[] spellsForTier(int tier) {
			Spell[] result = new Spell[3];
			for (Spell s : values()) {
				if (s.tier == tier) {
					result[s.branch.ordinal()] = s;
				}
			}
			return result;
		}

		public static Spell[] spellsForBranch(Branch branch) {
			Spell[] result = new Spell[4];
			for (Spell s : values()) {
				if (s.branch == branch && s.tier >= 1 && s.tier <= 4) {
					result[s.tier - 1] = s;
				}
			}
			return result;
		}
	}

	private final EnumMap<Spell, Integer> ranks = new EnumMap<>(Spell.class);
	private final EnumMap<Spell, Integer> cooldowns = new EnumMap<>(Spell.class);
	private int bonusPoints = 0;

	private static final String RANK_PREFIX = "rank_";
	private static final String CD_PREFIX = "cd_";
	private static final String BONUS_POINTS = "bonus_points";
	// Legacy save keys (read-only fallback)
	private static final String LEGACY_CD_KEYS = "mage_cd_keys";
	private static final String LEGACY_CD_VALS = "mage_cd_vals";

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

	public int getRank(Spell spell) {
		if (spell == null) return 0;
		Integer r = ranks.get(spell);
		return r == null ? 0 : Math.max(0, Math.min(MAX_RANK, r));
	}

	public boolean isLearned(Spell spell) {
		return getRank(spell) > 0;
	}

	public boolean isTierUnlocked(Hero hero, int tier) {
		return hero != null && tier >= 1 && tier < TIER_UNLOCK_LEVELS.length && hero.lvl >= TIER_UNLOCK_LEVELS[tier];
	}

	public int totalPointsEarned(Hero hero) {
		return hero == null ? 0 : Math.max(1, hero.lvl) + bonusPoints;
	}

	public int totalPointsSpent() {
		int total = 0;
		for (Spell s : Spell.values()) {
			total += getRank(s);
		}
		return total;
	}

	public int availablePoints(Hero hero) {
		return Math.max(0, totalPointsEarned(hero) - totalPointsSpent());
	}

	public static int availableSkillPoints(Hero hero) {
		if (hero == null || hero.heroClass != HeroClass.MAGE) return 0;
		MageArcaneSkills skills = get(hero);
		return skills == null ? 0 : skills.availablePoints(hero);
	}

	public boolean canUpgrade(Hero hero, Spell spell) {
		if (hero == null || spell == null || hero.heroClass != HeroClass.MAGE) return false;
		if (!isTierUnlocked(hero, spell.tier())) return false;
		if (getRank(spell) >= MAX_RANK) return false;
		return availablePoints(hero) > 0;
	}

	public boolean upgradeSpell(Hero hero, Spell spell) {
		if (!canUpgrade(hero, spell)) return false;

		int newRank = getRank(spell) + 1;
		ranks.put(spell, newRank);

		hero.updateHT(true);
		updateGrimoireQuickslot(hero);

		Sample.INSTANCE.play(Assets.Sounds.LEVELUP, 0.7f, 1.2f);
		if (hero.sprite != null) {
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
		}

		if (newRank == 1) {
			GLog.p(ModLang.t(
					"Learned [" + spell.branch().shortTitle() + "] " + spell.nameEn + " (Lv.1)! Use it from your Arcane Grimoire or Skill Tree.",
					"เรียนรู้สกิล [" + spell.branch().shortTitle() + "] " + spell.nameTh + " (Lv.1) แล้ว! กดใช้ได้จากคัมภีร์เวทหรือหน้าต่างสกิล"));
		} else {
			GLog.p(ModLang.t(
					"Upgraded " + spell.nameEn + " to Lv." + newRank + "!",
					"อัปเกรดสกิล " + spell.nameTh + " เป็น Lv." + newRank + " สำเร็จ!"));
		}
		return true;
	}

	public void addBonusPoints(Hero hero, int amount) {
		if (amount <= 0) return;
		bonusPoints += amount;
		updateGrimoireQuickslot(hero);
	}

	public int resetAllSkills(Hero hero) {
		int refunded = totalPointsSpent();
		ranks.clear();
		cooldowns.clear();
		if (hero != null) {
			hero.updateHT(false);
			updateGrimoireQuickslot(hero);
		}
		return refunded;
	}

	public int learnedCount() {
		int count = 0;
		for (Spell s : Spell.values()) {
			if (isLearned(s)) count++;
		}
		return count;
	}

	public int readyCount() {
		int count = 0;
		for (Spell s : Spell.values()) {
			if (isReady(s)) count++;
		}
		return count;
	}

	public ArrayList<Spell> learnedSpells() {
		ArrayList<Spell> list = new ArrayList<>();
		for (Spell s : Spell.values()) {
			if (isLearned(s)) list.add(s);
		}
		return list;
	}

	public int cooldown(Spell spell) {
		if (spell == null) return 0;
		Integer cd = cooldowns.get(spell);
		return cd == null ? 0 : Math.max(0, cd);
	}

	public int getCooldown(Spell spell) {
		return cooldown(spell);
	}

	public boolean isReady(Spell spell) {
		return isLearned(spell) && cooldown(spell) <= 0;
	}

	public void setCooldown(Spell spell, int turns) {
		if (spell == null) return;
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
		if (!finished.isEmpty() && target instanceof Hero) {
			updateGrimoireQuickslot((Hero) target);
		}
	}

	// Passive Arcane Mastery scaling (compensating for inability to absorb Monster Essences)
	public int bonusHT()  { return totalPointsSpent() * 2; }
	public int bonusDEF() { return totalPointsSpent() / 3; }
	public int bonusACC() { return totalPointsSpent(); }
	public int bonusEVA() { return totalPointsSpent() / 4; }

	public static int bonusHT(Hero hero) {
		MageArcaneSkills s = peek(hero);
		return s == null ? 0 : s.bonusHT();
	}

	public static int bonusDEF(Hero hero) {
		MageArcaneSkills s = peek(hero);
		return s == null ? 0 : s.bonusDEF();
	}

	public static int bonusACC(Hero hero) {
		MageArcaneSkills s = peek(hero);
		return s == null ? 0 : s.bonusACC();
	}

	public static int bonusEVA(Hero hero) {
		MageArcaneSkills s = peek(hero);
		return s == null ? 0 : s.bonusEVA();
	}

	public String passiveSummary() {
		int spent = totalPointsSpent();
		if (spent <= 0) {
			return ModLang.t("+0 HP, +0 DEF, +0 ACC, +0 EVA", "+0 HP, +0 DEF, +0 ACC, +0 EVA");
		}
		return "+" + bonusHT() + " HP, +" + bonusDEF() + " DEF, +" + bonusACC() + " ACC, +" + bonusEVA() + " EVA";
	}

	public static String passiveSummary(Hero hero) {
		MageArcaneSkills s = peek(hero);
		return s == null ? "+0 HP, +0 DEF, +0 ACC, +0 EVA" : s.passiveSummary();
	}

	private static void updateGrimoireQuickslot(Hero hero) {
		if (hero == null || hero.belongings == null) return;
		MageGrimoire grimoire = hero.belongings.getItem(MageGrimoire.class);
		if (grimoire != null) {
			grimoire.updateQuickslot();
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
		MageArcaneSkills skills = get(hero);
		int avail = skills != null ? skills.availablePoints(hero) : 0;

		GLog.p(ModLang.t(
				"+1 Mage Skill Point! (" + avail + " available — open Hero Info to learn/upgrade 3-Branch Skills)",
				"+1 แต้มสกิลเวท! (คงเหลือ " + avail + " แต้ม — เปิดหน้าต่างตัวละครเพื่อเรียน/อัปเกรดสกิล 3 สาย)"));

		for (int tier = 2; tier < TIER_UNLOCK_LEVELS.length; tier++) {
			if (hero.lvl == TIER_UNLOCK_LEVELS[tier]) {
				Sample.INSTANCE.play(Assets.Sounds.EVOKE);
				if (hero.sprite != null) {
					hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
				}
				GLog.p(ModLang.t(
						"TIER " + tier + " MAGE SKILLS UNLOCKED across all 3 branches!",
						"ปลดล็อกสกิลจอมเวท ขั้น " + tier + " ครบทั้ง 3 สายแล้ว!"));
				break;
			}
		}

		updateGrimoireQuickslot(hero);
	}

	@Override
	public boolean act() {
		tickCooldowns(1);
		spend(TICK);
		return true;
	}

	public boolean cast(final Hero hero, final Spell spell) {
		if (hero == null || spell == null || hero.heroClass != HeroClass.MAGE) {
			return false;
		}
		int rank = getRank(spell);
		if (rank <= 0) {
			GLog.w(ModLang.t(
					"You have not learned " + spell.nameEn + " yet.",
					"คุณยังไม่ได้เรียนรู้สกิล " + spell.nameTh));
			return false;
		}
		int cd = cooldown(spell);
		if (cd > 0) {
			GLog.w(ModLang.t(
					spell.nameEn + " is still recharging (" + cd + " turns left).",
					spell.nameTh + " กำลังติดคูลดาวน์ (เหลืออีก " + cd + " เทิร์น)"));
			return false;
		}

		switch (spell) {
			// Branch 1: PYROMANCY
			case FIREBOLT:
				beginFirebolt(hero);
				return true;
			case FLAME_WAVE:
				return castFlameWave(hero, rank);
			case PHOENIX_WARD:
				return castPhoenixWard(hero, rank);
			case METEOR_CATACLYSM:
				return castMeteorCataclysm(hero, rank);

			// Branch 2: CRYO_STORM
			case FROST_SHARD:
				beginFrostShard(hero);
				return true;
			case FROST_NOVA:
				return castFrostNova(hero, rank);
			case CHAIN_LIGHTNING:
				return castChainLightning(hero, rank);
			case TEMPEST_MAELSTROM:
				return castTempestMaelstrom(hero, rank);

			// Branch 3: ARCANE_VOID
			case ARCANE_BOLT:
				beginArcaneBolt(hero);
				return true;
			case MANA_BARRIER:
				return castManaBarrier(hero, rank);
			case PHASE_BLINK:
				beginPhaseBlink(hero);
				return true;
			case ARCANE_OVERCHARGE:
				return castArcaneOvercharge(hero, rank);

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

	private void finishCast(Hero hero, Spell spell, int rank) {
		setCooldown(spell, spell.cooldownForRank(rank));
		updateGrimoireQuickslot(hero);
		hero.spendAndNext(1f);
	}

	private void fireBoltVisual(Hero hero, int missileType, int targetPos, Callback onImpact) {
		if (hero.sprite != null && hero.sprite.parent != null) {
			hero.sprite.zap(targetPos);
			MagicMissile.boltFromChar(hero.sprite.parent, missileType, hero.sprite, targetPos, onImpact);
		} else if (onImpact != null) {
			onImpact.call();
		}
	}

	// =========================================================================
	// BRANCH 1: PYROMANCY
	// =========================================================================

	private void beginFirebolt(final Hero hero) {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || target == hero.pos || Dungeon.level == null
						|| target < 0 || target >= Dungeon.level.length()
						|| !isReady(Spell.FIREBOLT)) return;
				final int rank = getRank(Spell.FIREBOLT);
				Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
				final int impactPos = bolt.collisionPos;
				final Char ch = Actor.findChar(impactPos);
				if (ch == null || ch == hero || ch.alignment == Char.Alignment.ALLY) {
					GLog.w(ModLang.t("No enemy in Firebolt's path.", "ไม่มีศัตรูในทิศทางของศรเพลิงพิโรธ"));
					return;
				}

				final int minDmg = rank == 1 ? (7 + 2 * hero.lvl) : (rank == 2 ? (10 + 2 * hero.lvl) : (14 + 3 * hero.lvl));
				final int maxDmg = rank == 1 ? (13 + 3 * hero.lvl) : (rank == 2 ? (18 + 3 * hero.lvl) : (24 + 4 * hero.lvl));
				final int dmg = Random.NormalIntRange(minDmg, maxDmg);
				final float splashMult = rank == 2 ? 0.50f : (rank >= 3 ? 0.75f : 0f);

				hero.busy();
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				fireBoltVisual(hero, MagicMissile.FIRE, impactPos, new Callback() {
					@Override
					public void call() {
						if (ch.isAlive()) {
							ch.damage(dmg, hero);
							if (ch.isAlive()) {
								Buff.affect(ch, Burning.class).reignite(ch);
							}
						}
						CellEmitter.center(impactPos).burst(FlameParticle.FACTORY, 8);
						Sample.INSTANCE.play(Assets.Sounds.BURNING);

						if (splashMult > 0f && Dungeon.level != null) {
							int splashDmg = Math.max(1, Math.round(dmg * splashMult));
							for (int n : PathFinder.NEIGHBOURS8) {
								int adj = impactPos + n;
								if (adj < 0 || adj >= Dungeon.level.length()) continue;
								Char side = Actor.findChar(adj);
								if (side != null && side != hero && side.isAlive() && side.alignment == Char.Alignment.ENEMY) {
									side.damage(splashDmg, hero);
									if (side.isAlive()) {
										Buff.affect(side, Burning.class).reignite(side);
									}
									CellEmitter.center(adj).burst(FlameParticle.FACTORY, 5);
								}
							}
						}

						GLog.p(ModLang.t(
								"Firebolt sears " + ch.name() + " for " + dmg + " fire damage!",
								"ศรเพลิงพิโรธเผาผลาญ " + ch.name() + " ทำดาเมจไฟ " + dmg + " หน่วย!"));
						finishCast(hero, Spell.FIREBOLT, rank);
					}
				});
			}

			@Override
			public String prompt() {
				return ModLang.t("Choose a target for Firebolt", "เลือกเป้าหมายสำหรับศรเพลิงพิโรธ");
			}
		});
	}

	private boolean castFlameWave(Hero hero, int rank) {
		if (Dungeon.level == null) return false;
		int minDmg = rank == 1 ? (12 + 2 * hero.lvl) : (rank == 2 ? (16 + 3 * hero.lvl) : (22 + 3 * hero.lvl));
		int maxDmg = rank == 1 ? (20 + 3 * hero.lvl) : (rank == 2 ? (26 + 4 * hero.lvl) : (34 + 5 * hero.lvl));

		int hit = 0;
		int w = Dungeon.level.width();
		int h = Dungeon.level.height();
		int hx = hero.pos % w;
		int hy = hero.pos / w;

		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (!m.isAlive()) continue;
			if (m.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.heroFOV[m.pos]
					&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
				int dmg = Random.NormalIntRange(minDmg, maxDmg);
				m.damage(dmg, hero);
				if (m.isAlive()) {
					Buff.affect(m, Burning.class).reignite(m);
					if (rank >= 3) {
						Buff.prolong(m, Cripple.class, 4f);
					}
					if (rank >= 2) {
						int mx = m.pos % w;
						int my = m.pos / w;
						int dx = Integer.compare(mx, hx);
						int dy = Integer.compare(my, hy);
						int tx = Math.max(0, Math.min(w - 1, mx + dx));
						int ty = Math.max(0, Math.min(h - 1, my + dy));
						int pushTarget = ty * w + tx;
						if (pushTarget != m.pos) {
							Ballistica trajectory = new Ballistica(m.pos, pushTarget, Ballistica.MAGIC_BOLT);
							WandOfBlastWave.throwChar(m, trajectory, 1, false, true, hero);
						}
					}
				}
				CellEmitter.center(m.pos).burst(FlameParticle.FACTORY, 8);
				hit++;
			}
		}
		if (hit == 0) {
			GLog.w(ModLang.t("No enemies within 3 tiles for Flame Wave.", "ไม่มีศัตรูภายในรัศมี 3 ช่องสำหรับคลื่นอัคคี"));
			return false;
		}
		CellEmitter.center(hero.pos).burst(BlastParticle.FACTORY, 10);
		CellEmitter.center(hero.pos).burst(FlameParticle.FACTORY, 14);
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		finishCast(hero, Spell.FLAME_WAVE, rank);
		GLog.p(ModLang.t(
				"Flame Wave engulfs " + hit + " nearby foe(s)!",
				"คลื่นอัคคีแผดเผาศัตรูรอบตัว " + hit + " ตัว!"));
		return true;
	}

	private boolean castPhoenixWard(Hero hero, int rank) {
		int shield = rank == 1 ? (14 + 3 * hero.lvl) : (rank == 2 ? (20 + 4 * hero.lvl) : (28 + 5 * hero.lvl));
		float imbueDur = rank == 1 ? 6f : (rank == 2 ? 9f : 12f);
		float healPct = rank == 1 ? 0.10f : (rank == 2 ? 0.18f : 0.26f);

		Buff.detach(hero, Burning.class);
		Buff.detach(hero, Chill.class);
		Buff.detach(hero, Frost.class);
		Buff.detach(hero, Poison.class);

		Buff.affect(hero, Barrier.class).setShield(shield);
		Buff.affect(hero, FireImbue.class).set(imbueDur);

		int healAmt = Math.max(1, Math.round(hero.HT * healPct));
		int actualHeal = Math.min(healAmt, hero.HT - hero.HP);
		hero.HP = Math.min(hero.HT, hero.HP + healAmt);

		if (hero.sprite != null) {
			if (actualHeal > 0) {
				hero.sprite.showStatus(CharSprite.POSITIVE, "+" + actualHeal);
			}
			hero.sprite.emitter().burst(FlameParticle.FACTORY, 12);
			hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING);
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		finishCast(hero, Spell.PHOENIX_WARD, rank);
		GLog.p(ModLang.t(
				"Phoenix Ward! +" + shield + " Shield, +" + actualHeal + " HP, Fire Imbue (" + (int) imbueDur + "t) & debuffs cleansed!",
				"เกราะฟีนิกซ์! +โล่ " + shield + ", ฟื้นเลือด +" + actualHeal + ", เคลือบไฟ " + (int) imbueDur + " เทิร์น และล้างดีบัฟ!"));
		return true;
	}

	private boolean castMeteorCataclysm(Hero hero, int rank) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemies for Meteor Cataclysm.", "ไม่มีศัตรูในระยะมองเห็นสำหรับอุกกาบาตทำลายล้าง"));
			return false;
		}
		int minDmg = rank == 1 ? (30 + 3 * hero.lvl) : (rank == 2 ? (40 + 4 * hero.lvl) : (52 + 5 * hero.lvl));
		int maxDmg = rank == 1 ? (48 + 5 * hero.lvl) : (rank == 2 ? (64 + 6 * hero.lvl) : (82 + 7 * hero.lvl));
		float vulnDur = rank == 1 ? 4f : (rank == 2 ? 6f : 8f);
		int shield = rank == 1 ? (20 + 2 * hero.lvl) : (rank == 2 ? (28 + 3 * hero.lvl) : (38 + 4 * hero.lvl));

		int hit = 0;
		for (Mob m : foes) {
			if (!m.isAlive()) continue;
			int dmg = Random.NormalIntRange(minDmg, maxDmg);
			m.damage(dmg, hero);
			if (m.isAlive()) {
				Buff.affect(m, Burning.class).reignite(m);
				Buff.prolong(m, Vulnerable.class, vulnDur);
			}
			CellEmitter.center(m.pos).burst(BlastParticle.FACTORY, 10);
			CellEmitter.center(m.pos).burst(FlameParticle.FACTORY, 8);
			hit++;
		}
		Buff.affect(hero, Barrier.class).setShield(shield);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		finishCast(hero, Spell.METEOR_CATACLYSM, rank);
		GLog.p(ModLang.t(
				"METEOR CATACLYSM! " + hit + " foe(s) incinerated (+" + shield + " Shield)!",
				"อุกกาบาตทำลายล้าง! ถล่มศัตรู " + hit + " ตัวจนราบคาบ (+โล่ " + shield + ")!"));
		return true;
	}

	// =========================================================================
	// BRANCH 2: CRYO_STORM
	// =========================================================================

	private void beginFrostShard(final Hero hero) {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || target == hero.pos || Dungeon.level == null
						|| target < 0 || target >= Dungeon.level.length()
						|| !isReady(Spell.FROST_SHARD)) return;
				final int rank = getRank(Spell.FROST_SHARD);
				Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
				final int impactPos = bolt.collisionPos;
				final Char ch = Actor.findChar(impactPos);
				if (ch == null || ch == hero || ch.alignment == Char.Alignment.ALLY) {
					GLog.w(ModLang.t("No enemy in Frost Shard's path.", "ไม่มีศัตรูในทิศทางของหอกน้ำแข็ง"));
					return;
				}

				final int minDmg = rank == 1 ? (6 + 2 * hero.lvl) : (rank == 2 ? (9 + 2 * hero.lvl) : (13 + 3 * hero.lvl));
				final int maxDmg = rank == 1 ? (12 + 3 * hero.lvl) : (rank == 2 ? (17 + 3 * hero.lvl) : (23 + 4 * hero.lvl));
				final int dmg = Random.NormalIntRange(minDmg, maxDmg);
				final float chillDur = rank == 1 ? 4f : (rank == 2 ? 6f : 8f);
				final boolean shouldFreeze = rank >= 3 || ch.buff(Chill.class) != null;

				hero.busy();
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				fireBoltVisual(hero, MagicMissile.FROST, impactPos, new Callback() {
					@Override
					public void call() {
						if (ch.isAlive()) {
							ch.damage(dmg, hero);
							if (ch.isAlive()) {
								if (shouldFreeze) {
									Buff.affect(ch, Frost.class, 3f);
								}
								if (ch.buff(Frost.class) == null) {
									Buff.prolong(ch, Chill.class, chillDur);
								}
							}
						}
						CellEmitter.center(impactPos).burst(SnowParticle.FACTORY, 10);
						if (shouldFreeze) {
							Sample.INSTANCE.play(Assets.Sounds.SHATTER);
						}
						GLog.p(ModLang.t(
								"Frost Shard strikes " + ch.name() + " for " + dmg + " cold damage" + (shouldFreeze ? " and FREEZES it!" : "!"),
								"หอกน้ำแข็งแทงใส่ " + ch.name() + " ทำดาเมจน้ำแข็ง " + dmg + " หน่วย" + (shouldFreeze ? " พร้อมแช่แข็ง!" : "!")));
						finishCast(hero, Spell.FROST_SHARD, rank);
					}
				});
			}

			@Override
			public String prompt() {
				return ModLang.t("Choose a target for Frost Shard", "เลือกเป้าหมายสำหรับหอกน้ำแข็ง");
			}
		});
	}

	private boolean castFrostNova(Hero hero, int rank) {
		if (Dungeon.level == null) return false;
		int minDmg = rank == 1 ? (10 + 2 * hero.lvl) : (rank == 2 ? (14 + 3 * hero.lvl) : (19 + 3 * hero.lvl));
		int maxDmg = rank == 1 ? (18 + 3 * hero.lvl) : (rank == 2 ? (24 + 4 * hero.lvl) : (32 + 5 * hero.lvl));
		float frostDur = rank == 1 ? 3f : (rank == 2 ? 4f : 5f);
		float chillDur = rank == 1 ? 5f : (rank == 2 ? 7f : 9f);

		int hit = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (!m.isAlive()) continue;
			if (m.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.heroFOV[m.pos]
					&& Dungeon.level.distance(hero.pos, m.pos) <= 3) {
				int dmg = Random.NormalIntRange(minDmg, maxDmg);
				m.damage(dmg, hero);
				if (m.isAlive()) {
					Buff.affect(m, Frost.class, frostDur);
					if (m.buff(Frost.class) == null) {
						Buff.prolong(m, Chill.class, chillDur);
					}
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
		finishCast(hero, Spell.FROST_NOVA, rank);
		GLog.p(ModLang.t(
				"Frost Nova freezes " + hit + " nearby foe(s)!",
				"พายุเยือกแข็งแช่แข็งศัตรูรอบตัว " + hit + " ตัว!"));
		return true;
	}

	private boolean castChainLightning(Hero hero, int rank) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemies for Chain Lightning.", "ไม่มีศัตรูในระยะมองเห็นสำหรับอัสนีบาตต่อเนื่อง"));
			return false;
		}
		int maxTargets = rank == 1 ? 3 : (rank == 2 ? 4 : 5);
		int minDmg = rank == 1 ? (16 + 3 * hero.lvl) : (rank == 2 ? (22 + 3 * hero.lvl) : (28 + 4 * hero.lvl));
		int maxDmg = rank == 1 ? (28 + 4 * hero.lvl) : (rank == 2 ? (36 + 5 * hero.lvl) : (46 + 6 * hero.lvl));
		float paraChance = rank == 1 ? 0.35f : (rank == 2 ? 0.45f : 0.60f);
		float paraDur = rank >= 3 ? 3f : 2f;

		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		int prevPos = hero.pos;
		int hit = 0;

		for (int i = 0; i < foes.size() && hit < maxTargets; i++) {
			Mob m = foes.get(i);
			if (!m.isAlive()) continue;
			arcs.add(new Lightning.Arc(prevPos, m.pos));
			prevPos = m.pos;

			int dmg = Random.NormalIntRange(minDmg, maxDmg);
			m.damage(dmg, hero);
			if (m.isAlive() && Random.Float() < paraChance) {
				Buff.prolong(m, Paralysis.class, paraDur);
			}
			CellEmitter.center(m.pos).burst(SparkParticle.FACTORY, 6);
			hit++;
		}
		if (hero.sprite != null && hero.sprite.parent != null && !arcs.isEmpty()) {
			hero.sprite.parent.add(new Lightning(arcs, null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		finishCast(hero, Spell.CHAIN_LIGHTNING, rank);
		GLog.p(ModLang.t(
				"Chain Lightning arcs across " + hit + " foe(s)!",
				"อัสนีบาตต่อเนื่องฟาดใส่ศัตรู " + hit + " ตัว!"));
		return true;
	}

	private boolean castTempestMaelstrom(Hero hero, int rank) {
		ArrayList<Mob> foes = visibleEnemiesSorted(hero);
		if (foes.isEmpty()) {
			GLog.w(ModLang.t("No visible enemies for Tempest Maelstrom.", "ไม่มีศัตรูในระยะมองเห็นสำหรับมหาพายุเหมันต์อัสนี"));
			return false;
		}
		int minDmg = rank == 1 ? (26 + 3 * hero.lvl) : (rank == 2 ? (34 + 4 * hero.lvl) : (44 + 5 * hero.lvl));
		int maxDmg = rank == 1 ? (42 + 5 * hero.lvl) : (rank == 2 ? (56 + 6 * hero.lvl) : (72 + 7 * hero.lvl));
		float frostDur = rank == 1 ? 3f : (rank == 2 ? 4f : 5f);
		float paraDur = rank == 1 ? 2f : 3f;
		float hasteDur = rank == 1 ? 4f : (rank == 2 ? 6f : 8f);
		float staminaDur = rank == 1 ? 6f : (rank == 2 ? 8f : 10f);

		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		int hit = 0;
		for (Mob m : foes) {
			if (!m.isAlive()) continue;
			arcs.add(new Lightning.Arc(hero.pos, m.pos));
			int dmg = Random.NormalIntRange(minDmg, maxDmg);
			m.damage(dmg, hero);
			if (m.isAlive()) {
				Buff.affect(m, Frost.class, frostDur);
				Buff.prolong(m, Paralysis.class, paraDur);
			}
			CellEmitter.center(m.pos).burst(SnowParticle.FACTORY, 8);
			CellEmitter.center(m.pos).burst(SparkParticle.FACTORY, 6);
			hit++;
		}
		if (hero.sprite != null && hero.sprite.parent != null && !arcs.isEmpty()) {
			hero.sprite.parent.add(new Lightning(arcs, null));
		}
		Buff.prolong(hero, Haste.class, hasteDur);
		Buff.prolong(hero, Stamina.class, staminaDur);

		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		Sample.INSTANCE.play(Assets.Sounds.SHATTER);
		finishCast(hero, Spell.TEMPEST_MAELSTROM, rank);
		GLog.p(ModLang.t(
				"TEMPEST MAELSTROM! " + hit + " foe(s) shattered & shocked (Haste " + (int) hasteDur + "t, Stamina " + (int) staminaDur + "t)!",
				"มหาพายุเหมันต์อัสนี! พายุน้ำแข็งและสายฟ้าถล่มศัตรู " + hit + " ตัว (เร่งเร็ว " + (int) hasteDur + "t, สตามิน่า " + (int) staminaDur + "t)!"));
		return true;
	}

	// =========================================================================
	// BRANCH 3: ARCANE_VOID
	// =========================================================================

	private void beginArcaneBolt(final Hero hero) {
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || target == hero.pos || Dungeon.level == null
						|| target < 0 || target >= Dungeon.level.length()
						|| !isReady(Spell.ARCANE_BOLT)) return;
				final int rank = getRank(Spell.ARCANE_BOLT);
				Ballistica bolt = new Ballistica(hero.pos, target, Ballistica.MAGIC_BOLT);
				final int impactPos = bolt.collisionPos;
				final Char ch = Actor.findChar(impactPos);
				if (ch == null || ch == hero || ch.alignment == Char.Alignment.ALLY) {
					GLog.w(ModLang.t("No enemy in Arcane Bolt's path.", "ไม่มีศัตรูในทิศทางของศรเวททะลวง"));
					return;
				}

				final int minDmg = rank == 1 ? (6 + 2 * hero.lvl) : (rank == 2 ? (9 + 2 * hero.lvl) : (13 + 3 * hero.lvl));
				final int maxDmg = rank == 1 ? (12 + 3 * hero.lvl) : (rank == 2 ? (17 + 3 * hero.lvl) : (23 + 4 * hero.lvl));
				final int dmg = Random.NormalIntRange(minDmg, maxDmg);
				final float vulnDur = rank == 1 ? 3f : (rank == 2 ? 4f : 5f);
				final float rechargeAmt = rank == 1 ? 0.5f : (rank == 2 ? 1.0f : 1.5f);

				hero.busy();
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				fireBoltVisual(hero, MagicMissile.MAGIC_MISSILE, impactPos, new Callback() {
					@Override
					public void call() {
						if (ch.isAlive()) {
							ch.damage(dmg, hero);
							if (ch.isAlive()) {
								Buff.prolong(ch, Vulnerable.class, vulnDur);
							}
						}
						rechargeAllWands(hero, rechargeAmt);
						GLog.p(ModLang.t(
								"Arcane Bolt pierces " + ch.name() + " for " + dmg + " magic damage (+" + rechargeAmt + " wand charge)!",
								"ศรเวททะลวงเจาะเกราะ " + ch.name() + " ทำดาเมจเวท " + dmg + " หน่วย (ฟื้นคทา +" + rechargeAmt + " ชาร์จ)!"));
						finishCast(hero, Spell.ARCANE_BOLT, rank);
					}
				});
			}

			@Override
			public String prompt() {
				return ModLang.t("Choose a target for Arcane Bolt", "เลือกเป้าหมายสำหรับศรเวททะลวง");
			}
		});
	}

	private boolean castManaBarrier(Hero hero, int rank) {
		int shield = rank == 1 ? (12 + 3 * hero.lvl) : (rank == 2 ? (18 + 4 * hero.lvl) : (26 + 5 * hero.lvl));
		float blessDur = rank == 1 ? 5f : (rank == 2 ? 7f : 9f);
		float charges = rank;

		Buff.affect(hero, Barrier.class).setShield(shield);
		Buff.prolong(hero, Bless.class, blessDur);
		rechargeAllWands(hero, charges);

		if (hero.sprite != null) {
			hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 10);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		finishCast(hero, Spell.MANA_BARRIER, rank);
		GLog.p(ModLang.t(
				"Mana Barrier surrounds you (+" + shield + " Shield, Bless " + (int) blessDur + "t, +" + (int) charges + " Wand Charge)!",
				"เกราะมานาบริสุทธิ์ห่อหุ้มร่าง (+โล่ " + shield + ", อวยพร " + (int) blessDur + " เทิร์น, +" + (int) charges + " ชาร์จคทา)!"));
		return true;
	}

	private void beginPhaseBlink(final Hero hero) {
		final int rank = getRank(Spell.PHASE_BLINK);
		final int maxRange = rank == 1 ? 5 : (rank == 2 ? 6 : 8);

		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer target) {
				if (target == null || target == hero.pos || !isReady(Spell.PHASE_BLINK)) return;
				int curRank = getRank(Spell.PHASE_BLINK);
				int curRange = curRank == 1 ? 5 : (curRank == 2 ? 6 : 8);
				if (Dungeon.level == null
						|| target < 0 || target >= Dungeon.level.length()
						|| !Dungeon.level.heroFOV[target]
						|| Dungeon.level.distance(hero.pos, target) > curRange) {
					GLog.w(ModLang.t(
							"Choose a visible tile within " + curRange + " tiles.",
							"กรุณาเลือกช่องที่มองเห็นได้ภายในระยะ " + curRange + " ช่อง"));
					return;
				}
				Ballistica route = new Ballistica(hero.pos, target, Ballistica.STOP_SOLID | Ballistica.STOP_TARGET);
				int dest = route.collisionPos;
				if (dest != target && Actor.findChar(dest) != null) {
					dest = route.dist > 1 ? route.path.get(route.dist - 1) : hero.pos;
				}
				if (dest == hero.pos || !Dungeon.level.passable[dest] || Actor.findChar(dest) != null) {
					GLog.w(ModLang.t("Cannot blink to that tile.", "ไม่สามารถวาร์ปไปยังช่องนั้นได้"));
					return;
				}

				float buffDur = curRank == 1 ? 3f : (curRank == 2 ? 4f : 5f);
				CellEmitter.center(hero.pos).burst(Speck.factory(Speck.LIGHT), 8);
				ScrollOfTeleportation.appear(hero, dest);
				Dungeon.level.occupyCell(hero);
				Dungeon.observe();
				GameScene.updateFog();

				Buff.prolong(hero, Invisibility.class, buffDur);
				Buff.prolong(hero, Haste.class, buffDur);
				Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
				finishCast(hero, Spell.PHASE_BLINK, curRank);
				GLog.p(ModLang.t(
						"Phase Blink! You vanish through space (Invisibility & Haste " + (int) buffDur + "t).",
						"วาร์ปมิติพริบตา! คุณเคลื่อนย้ายข้ามมิติพร้อมล่องหนและเร่งความเร็ว " + (int) buffDur + " เทิร์น"));
			}

			@Override
			public String prompt() {
				return ModLang.t(
						"Choose a destination within " + maxRange + " tiles for Phase Blink",
						"เลือกช่องปลายทางภายในระยะ " + maxRange + " ช่องสำหรับวาร์ปมิติ");
			}
		});
	}

	private boolean castArcaneOvercharge(Hero hero, int rank) {
		int minDmg = rank == 1 ? (18 + 2 * hero.lvl) : (rank == 2 ? (24 + 3 * hero.lvl) : (32 + 4 * hero.lvl));
		int maxDmg = rank == 1 ? (30 + 3 * hero.lvl) : (rank == 2 ? (40 + 4 * hero.lvl) : (52 + 5 * hero.lvl));
		float charges = rank == 1 ? 3f : (rank == 2 ? 4f : 5f);
		float rechargeDur = rank == 1 ? 10f : (rank == 2 ? 13f : 16f);
		float adrenDur = rank == 1 ? 8f : (rank == 2 ? 10f : 12f);
		float mindDur = rank == 1 ? 10f : (rank == 2 ? 14f : 18f);

		int pulsed = 0;
		if (Dungeon.level != null) {
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (!m.isAlive()) continue;
				if (m.alignment == Char.Alignment.ENEMY
						&& Dungeon.level.heroFOV[m.pos]
						&& Dungeon.level.distance(hero.pos, m.pos) <= 4) {
					int dmg = Random.NormalIntRange(minDmg, maxDmg);
					m.damage(dmg, hero);
					if (m.isAlive()) {
						Buff.prolong(m, Vulnerable.class, 5f);
					}
					CellEmitter.center(m.pos).burst(BlastParticle.FACTORY, 6);
					pulsed++;
				}
			}
		}

		rechargeAllWands(hero, charges);
		Buff.prolong(hero, Recharging.class, rechargeDur);
		Buff.prolong(hero, Adrenaline.class, adrenDur);
		Buff.prolong(hero, MindVision.class, mindDur);

		if (hero.sprite != null) {
			hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 16);
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		finishCast(hero, Spell.ARCANE_OVERCHARGE, rank);

		if (pulsed > 0) {
			GLog.p(ModLang.t(
					"Arcane Overcharge! Pulsed " + pulsed + " foe(s), +" + (int) charges + " wand charges, Recharging, Adrenaline & Mind Vision!",
					"โอเวอร์ชาร์จมานา! ระเบิดคลื่นเวทใส่ศัตรู " + pulsed + " ตัว, +" + (int) charges + " ชาร์จคทา, รีชาร์จ, อะดรีนาลีน และมองทะลุ!"));
		} else {
			GLog.p(ModLang.t(
					"Arcane Overcharge! All wands +" + (int) charges + " charges, Recharging, Adrenaline & Mind Vision!",
					"โอเวอร์ชาร์จมานา! ไม้คทาทุกชิ้น +" + (int) charges + " ชาร์จ พร้อมบัฟรีชาร์จ, อะดรีนาลีน และมองทะลุ!"));
		}
		return true;
	}

	// =========================================================================
	// PERSISTENCE
	// =========================================================================

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BONUS_POINTS, bonusPoints);
		for (Spell s : Spell.values()) {
			int r = getRank(s);
			if (r > 0) {
				bundle.put(RANK_PREFIX + s.name(), r);
			}
			int cd = cooldown(s);
			if (cd > 0) {
				bundle.put(CD_PREFIX + s.name(), cd);
			}
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		ranks.clear();
		cooldowns.clear();
		bonusPoints = bundle.contains(BONUS_POINTS) ? Math.max(0, bundle.getInt(BONUS_POINTS)) : 0;

		for (Spell s : Spell.values()) {
			String rk = RANK_PREFIX + s.name();
			if (bundle.contains(rk)) {
				int r = Math.max(0, Math.min(MAX_RANK, bundle.getInt(rk)));
				if (r > 0) {
					ranks.put(s, r);
				}
			}
			String ck = CD_PREFIX + s.name();
			if (bundle.contains(ck)) {
				int cd = Math.max(0, bundle.getInt(ck));
				if (cd > 0) {
					cooldowns.put(s, cd);
				}
			}
		}

		// Safely migrate/ignore any legacy save cooldown arrays without crashing
		if (bundle.contains(LEGACY_CD_KEYS) && bundle.contains(LEGACY_CD_VALS)) {
			String[] keys = bundle.getStringArray(LEGACY_CD_KEYS);
			int[] vals = bundle.getIntArray(LEGACY_CD_VALS);
			if (keys != null && vals != null) {
				int len = Math.min(keys.length, vals.length);
				for (int i = 0; i < len; i++) {
					try {
						Spell s = Spell.valueOf(keys[i]);
						if (!cooldowns.containsKey(s) && vals[i] > 0 && isLearned(s)) {
							cooldowns.put(s, vals[i]);
						}
					} catch (IllegalArgumentException ignored) {
					}
				}
			}
		}
	}
}
