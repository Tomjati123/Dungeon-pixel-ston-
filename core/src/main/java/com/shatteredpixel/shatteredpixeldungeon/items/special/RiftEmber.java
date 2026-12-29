/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.special;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.SoulStrain;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class RiftEmber extends Item {

	public static final String AC_USE = "USE";

	{
		image = ItemSpriteSheet.RIFT_EMBER;
		stackable = true;
		defaultAction = AC_USE;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0xFF7722, 0.7f);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_USE)) {
			detach(hero.belongings.backpack);
			SoulStrain.reduce(hero, 2);
			int heal = Math.max(4, Math.round(hero.HT * 0.25f));
			int actual = Math.min(heal, hero.HT - hero.HP);
			if (actual > 0) {
				hero.HP += actual;
				if (hero.sprite != null) {
					hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(actual), FloatingText.HEALING);
				}
			}
			Buff.affect(hero, Haste.class, 4f);
			if (hero.sprite != null) {
				hero.sprite.emitter().burst(Speck.factory(Speck.RED_LIGHT), 8);
			}
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			GLog.p(ModLang.t(
					"The Rift Ember flares! Soul Strain -2, restored " + actual + " HP, and gained Haste!",
					"ถ่านเพลิงรอยแยกปะทุ! ลดภาระวิญญาณ -2 ฟื้นฟู " + actual + " HP และได้รับความเร็วชั่วคราว!"));
			hero.spendAndNext(1f);
			updateQuickslot();
		}
	}

	@Override
	public String name() {
		return ModLang.t("Rift Ember", "ถ่านเพลิงรอยแยก");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A warm shard of compressed rift energy. Using it calms your Soul Strain by 2, restores 25% Max HP, "
						+ "and grants Haste for 4 turns.",
				"เศษถ่านพลังงานจากรอยแยกที่อบอุ่น เมื่อกดใช้จะลดภาระวิญญาณ (Soul Strain) ลง 2 แต้ม "
						+ "ฟื้นฟู HP 25% ของ HP สูงสุด และเพิ่มความเร็ว 4 เทิร์น");
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 65 * quantity;
	}
}
