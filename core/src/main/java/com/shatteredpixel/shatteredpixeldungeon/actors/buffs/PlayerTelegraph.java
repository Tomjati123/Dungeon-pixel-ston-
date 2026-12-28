/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * 1-turn channeled Player Telegraph for Mage Tier 4 Ultimate spells.
 * Displays purple/blue TargetedCell highlights on the target area for fair two-way combat:
 * enemies can walk out of the zone, and if the Mage takes >20% Max HP damage while channeling,
 * the spell is interrupted and triggers Mana Burn (12% Max HP damage).
 */
public class PlayerTelegraph extends Buff {

	{
		type = buffType.POSITIVE;
		actPriority = HERO_PRIO + 1;
	}

	private MageArcaneSkills.Spell spell;
	private int rank = 1;
	private int centerPos = -1;
	private int radius = 2;
	private int dmgTaken = 0;
	private int[] targetCells = new int[0];

	private static final String SPELL = "spell";
	private static final String RANK = "rank";
	private static final String CENTER = "center";
	private static final String RADIUS = "radius";
	private static final String DMG_TAKEN = "dmg_taken";
	private static final String CELLS = "cells";

	public static void startChannel(Hero hero, MageArcaneSkills.Spell spell, int rank, int centerPos, int radius) {
		if (hero == null || spell == null || Dungeon.level == null) return;
		PlayerTelegraph pt = Buff.affect(hero, PlayerTelegraph.class);
		pt.spell = spell;
		pt.rank = rank;
		pt.centerPos = centerPos;
		pt.radius = radius;
		pt.dmgTaken = 0;

		ArrayList<Integer> list = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = centerPos % w;
		int cy = centerPos / w;
		for (int dy = -radius; dy <= radius; dy++) {
			for (int dx = -radius; dx <= radius; dx++) {
				int nx = cx + dx;
				int ny = cy + dy;
				if (nx < 0 || ny < 0 || nx >= w || ny >= Dungeon.level.height()) continue;
				int cell = ny * w + nx;
				if (Dungeon.level.passable[cell] || Dungeon.level.water[cell] || Dungeon.level.avoid[cell]) {
					list.add(cell);
				}
			}
		}
		pt.targetCells = new int[list.size()];
		int color = 0xAA66FF;
		if (spell == MageArcaneSkills.Spell.METEOR_CATACLYSM) color = 0xFF7722;
		else if (spell == MageArcaneSkills.Spell.TEMPEST_MAELSTROM) color = 0x44CCFF;

		for (int i = 0; i < list.size(); i++) {
			int cell = list.get(i);
			pt.targetCells[i] = cell;
			if (hero.sprite != null && hero.sprite.parent != null) {
				TargetedCell tc = new TargetedCell();
				tc.reset(cell, Actor.now() + 1f);
				tc.hardlight(color);
				hero.sprite.parent.addToBack(tc);
			}
		}

		if (hero.sprite != null) {
			hero.sprite.showStatus(CharSprite.WARNING, ModLang.t("CHANNELING!", "กำลังร่าย!"));
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		GLog.w(ModLang.t(
				"Channeling " + spell.name() + "! Hold for 1 turn—taking >20% Max HP cancels it with Mana Burn!",
				"กำลังร่าย " + spell.title() + "! รอ 1 เทิร์น หากโดนตีเกิน 20% Max HP เวทจะล่มและโดนมานาเผาไหม้!"));
		BuffIndicator.refreshHero();
	}

	public static void onHeroDamaged(Hero hero, int damage) {
		if (hero == null || damage <= 0) return;
		PlayerTelegraph pt = hero.buff(PlayerTelegraph.class);
		if (pt == null) return;
		pt.dmgTaken += damage;
		int threshold = Math.max(1, Math.round(hero.HT * 0.20f));
		if (pt.dmgTaken >= threshold) {
			int burn = Math.max(1, Math.round(hero.HT * 0.12f));
			pt.detach();
			if (hero.sprite != null) {
				hero.sprite.showStatus(CharSprite.NEGATIVE, ModLang.t("MANA BURN!", "มานาเผา!"));
			}
			Sample.INSTANCE.play(Assets.Sounds.DEGRADE);
			GLog.n(ModLang.t(
					"Your channeled spell was INTERRUPTED! Mana Burn deals " + burn + " damage!",
					"การร่ายมหาเวทถูกขัดจังหวะ! มานาเผาไหม้ทำดาเมจ " + burn + " หน่วย!"));
			hero.damage(burn, pt);
			BuffIndicator.refreshHero();
		}
	}

	@Override
	public boolean act() {
		if (!(target instanceof Hero) || !target.isAlive() || spell == null) {
			detach();
			return true;
		}
		Hero hero = (Hero) target;
		MageArcaneSkills.Spell s = spell;
		int r = rank;
		int[] cells = targetCells != null ? targetCells.clone() : new int[0];
		detach();

		// Visual burst across targeted area
		for (int c : cells) {
			if (c >= 0 && c < Dungeon.level.length() && Dungeon.level.heroFOV[c]) {
				if (s == MageArcaneSkills.Spell.METEOR_CATACLYSM) {
					CellEmitter.center(c).burst(FlameParticle.FACTORY, 6);
				} else if (s == MageArcaneSkills.Spell.TEMPEST_MAELSTROM) {
					CellEmitter.center(c).burst(SnowParticle.FACTORY, 6);
				} else {
					CellEmitter.center(c).burst(SparkParticle.FACTORY, 6);
				}
			}
		}

		MageArcaneSkills.executeChanneledUltimate(hero, s, r, cells);
		return true;
	}

	@Override
	public int icon() {
		return BuffIndicator.PREPARATION;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.7f, 0.4f, 1f);
	}

	@Override
	public String name() {
		return ModLang.t("Channeling Ultimate", "กำลังร่ายมหาเวท");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"Channeling a Tier 4 spell. It detonates on your next turn. Taking 20% Max HP damage interrupts it with Mana Burn!",
				"กำลังชาร์จมหาเวทขั้น 4 จะระเบิดในเทิร์นถัดไป หากโดนดาเมจรวม 20% Max HP เวทจะล่มและโดนมานาเผาไหม้!");
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (spell != null) bundle.put(SPELL, spell.name());
		bundle.put(RANK, rank);
		bundle.put(CENTER, centerPos);
		bundle.put(RADIUS, radius);
		bundle.put(DMG_TAKEN, dmgTaken);
		bundle.put(CELLS, targetCells);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(SPELL)) {
			try {
				spell = MageArcaneSkills.Spell.valueOf(bundle.getString(SPELL));
			} catch (IllegalArgumentException ignored) {
				spell = null;
			}
		}
		rank = Math.max(1, bundle.getInt(RANK));
		centerPos = bundle.getInt(CENTER);
		radius = bundle.getInt(RADIUS);
		dmgTaken = bundle.getInt(DMG_TAKEN);
		targetCells = bundle.contains(CELLS) ? bundle.getIntArray(CELLS) : new int[0];
	}
}
