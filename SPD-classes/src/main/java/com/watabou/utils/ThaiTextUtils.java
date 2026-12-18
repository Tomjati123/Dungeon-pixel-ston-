/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.watabou.utils;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ThaiTextUtils {

	private static final Pattern THAI_PATTERN = Pattern.compile("\\p{InThai}");
	private static final Locale THAI_LOCALE = new Locale("th", "TH");

	private ThaiTextUtils() {
	}

	public static boolean containsThai(String text) {
		return text != null && !text.isEmpty() && THAI_PATTERN.matcher(text).find();
	}

	public static String[] splitThaiTokens(String[] baseTokens) {
		if (baseTokens == null || baseTokens.length == 0) return baseTokens;
		ArrayList<String> out = new ArrayList<>(baseTokens.length * 2);
		BreakIterator it = BreakIterator.getLineInstance(THAI_LOCALE);
		for (String tok : baseTokens) {
			if (tok == null || tok.isEmpty()) continue;
			if (!containsThai(tok)) {
				out.add(tok);
				continue;
			}
			it.setText(tok);
			int start = it.first();
			for (int end = it.next(); end != BreakIterator.DONE; start = end, end = it.next()) {
				String piece = tok.substring(start, end);
				if (!piece.isEmpty()) {
					out.add(piece);
				}
			}
		}
		return out.toArray(new String[0]);
	}
}
