/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items.special;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class WhetstoneOfFury extends Item {

	public static final String AC_USE = "USE";

	{
		image = ItemSpriteSheet.WHETSTONE_OF_FURY;
		stackable = true;
		defaultAction = AC_USE;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0xEE3344, 0.8f);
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
			Buff.affect(hero, Adrenaline.class, 12f);
			if (hero.sprite != null) {
				hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			}
			Sample.INSTANCE.play(Assets.Sounds.EVOKE);
			GLog.p(ModLang.t(
					"You hone your weapon with the Whetstone of Fury! Adrenaline surges for 12 turns.",
					"ลับคมอาวุธด้วยหินลับคมคลั่ง! อะดรีนาลีนพุ่งพล่านเป็นเวลา 12 เทิร์น"));
			hero.spendAndNext(1f);
			updateQuickslot();
		}
	}

	@Override
	public String name() {
		return ModLang.t("Whetstone of Fury", "หินลับคมคลั่ง");
	}

	@Override
	public String desc() {
		return ModLang.t(
				"A blood-crimson honing stone from the northern forge. Using it awakens ferocious Adrenaline "
						+ "for 12 turns, boosting your combat tempo before fierce battles.",
				"หินลับคมสีแดงฉานจากโรงตีเหล็กทางเหนือ เมื่อกดใช้จะปลุกพลัง Adrenaline นาน 12 เทิร์น "
						+ "ช่วยเร่งจังหวะการโจมตีก่อนเปิดศึกบอส");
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
		return 60 * quantity;
	}
}
