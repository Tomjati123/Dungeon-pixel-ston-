/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.TownLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class TownReturnStone extends Item {

	public static final String AC_RETURN = "RETURN";

	{
		image = ItemSpriteSheet.RETURN_BEACON;
		stackable = true;
		defaultAction = AC_RETURN;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0xFFCC55, 0.7f);
	}

	@Override
	public String name() {
		return ModLang.t("Rafdonia Return Stone", "หินวาร์ปกลับราฟโดเนีย");
	}

	@Override
	public String info() {
		return ModLang.t(
				"A single-use recall stone attuned to the central Labyrinth Gate of Rafdonia. "
						+ "Crush it to instantly teleport back to Town from any unlocked floor of the Labyrinth.\n\n"
						+ "Cannot be used inside boss fights or Dimensional Rifts.",
				"หินวาร์ปใช้ครั้งเดียวที่เชื่อมโยงกับประตูเขาวงกตกลางเมืองราฟโดเนีย บีบให้แตกเพื่อวาร์ปกลับเมืองทันทีจากทุกชั้นที่ไม่ได้ล็อก\n\n"
						+ "ไม่สามารถใช้ระหว่างสู้บอสหรือภายในรอยแยกมิติได้");
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_RETURN);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_RETURN.equals(action)) {
			return ModLang.t("RETURN", "วาร์ปกลับเมือง");
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (AC_RETURN.equals(action)) {
			if (Dungeon.level instanceof TownLevel) {
				GLog.w(ModLang.t("You are already in Rafdonia Town!", "คุณอยู่ในเมืองราฟโดเนียอยู่แล้ว!"));
				return;
			}
			if (!Dungeon.interfloorTeleportAllowed()) {
				GLog.w(ModLang.t("Strong magic prevents you from warping out of here!", "พลังเวทอันเข้มข้นขวางไม่ให้คุณวาร์ปออกจากที่นี่ได้!"));
				return;
			}

			detach(hero.belongings.backpack);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p(ModLang.t(
					"The Return Stone shatters in golden light, pulling you back to Rafdonia!",
					"หินวาร์ปแตกสลายเป็นแสงสีทอง ดึงคุณกลับสู่เมืองราฟโดเนียทันที!"));

			Level.beforeTransition();
			InterlevelScene.mode = InterlevelScene.Mode.RETURN;
			InterlevelScene.returnDepth = 0;
			InterlevelScene.returnBranch = 0;
			InterlevelScene.returnPos = -1;
			Game.switchScene(InterlevelScene.class);
		}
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
		// Sold in Town Market at value * 5 = 60 Gold
		return 12;
	}
}
