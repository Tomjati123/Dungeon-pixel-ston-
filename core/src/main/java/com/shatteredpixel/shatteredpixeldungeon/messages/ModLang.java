/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.messages;

public final class ModLang {

	private ModLang() {
	}

	public static boolean isThai() {
		return Messages.lang() == Languages.THAI;
	}

	public static String t(String en, String th) {
		return isThai() ? th : en;
	}
}
