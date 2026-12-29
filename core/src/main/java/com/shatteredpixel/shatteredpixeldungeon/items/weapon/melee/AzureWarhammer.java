/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Recharging;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.magic.MageArcaneSkills;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class AzureWarhammer extends MeleeWeapon {

	{
		image = ItemSpriteSheet.AZURE_WARHAMMER;
		hitSound = Assets.Sounds.HIT_CRUSH;
		hitSoundPitch = 1.05f;

		tier = 4;
		ACC = 1.1f;
	}

	@Override
	public int max(int lvl) {
		return 4 * (tier + 1) + lvl * (tier + 1);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		ItemSprite.Glowing ench = super.glowing();
		return ench != null ? ench : new ItemSprite.Glowing(0x33AAFF, 0.9f);
	}

	@Override
	public String name() {
		return ModLang.t("Azure Warhammer", "ค้อนผลึกอาซูร์");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A resonant crystal hammer drawn from the Azure Rift. Each strike has a 25% chance to surge with "
						+ "arcane energy, recharging wands and reducing Mage spell cooldowns by 1 turn.",
				"ค้อนผลึกเวทมนตร์จากรอยแยกอาซูร์ ทุกการโจมตีมีโอกาส 25% ปล่อยคลื่นอาร์เคน "
						+ "ฟื้นฟูชาร์จคทาและลดคูลดาวน์สกิลเวทของจอมเวทลง 1 เทิร์น");
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker instanceof Hero && Random.Int(4) == 0) {
			Hero hero = (Hero) attacker;
			Buff.affect(hero, Recharging.class, 2f);
			if (hero.heroClass == HeroClass.MAGE) {
				MageArcaneSkills skills = MageArcaneSkills.get(hero);
				if (skills != null) {
					skills.reduceCooldowns(1);
				}
			}
			if (hero.sprite != null) {
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return ModLang.t("Choose an enemy to crush", "เลือกศัตรูที่จะทุบกระแทก");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(6 + buffedLvl());
		Sword.cleaveAbility(hero, target, 1, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 6 + buffedLvl() : 6;
		return ModLang.t(
				"Smash with an arcane shockwave dealing +" + augment.damageFactor(dmgBoost) + " bonus damage.",
				"ทุบกระแทกด้วยคลื่นผลึกเวท สร้างดาเมจเสริม +" + augment.damageFactor(dmgBoost));
	}
}
