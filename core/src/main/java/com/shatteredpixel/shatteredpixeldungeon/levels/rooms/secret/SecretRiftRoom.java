/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.DungeonAnomaly;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

/**
 * Hidden Vein Portal (Pocket Sanctuary) secret room.
 * Offers a choice between two linked pedestals:
 * - Risk Altar: Essence / Arcane gear + Numbered Item chance, spawns 1 Guardian.
 * - Safe Altar: Heal + Food + Potion/Scroll safely.
 * Choosing one seals the other.
 */
public class SecretRiftRoom extends SecretRoom {

	@Override
	public int minWidth() {
		return Math.max(super.minWidth(), 7);
	}

	@Override
	public int minHeight() {
		return Math.max(super.minHeight(), 7);
	}

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY_SP);

		Point c = center();
		Point riskPt;
		Point safePt;
		if (width() >= height()) {
			riskPt = new Point(Math.max(left + 1, c.x - 1), c.y);
			safePt = new Point(Math.min(right - 1, c.x + 1), c.y);
		} else {
			riskPt = new Point(c.x, Math.max(top + 1, c.y - 1));
			safePt = new Point(c.x, Math.min(bottom - 1, c.y + 1));
		}

		Painter.set(level, riskPt, Terrain.PEDESTAL);
		Painter.set(level, safePt, Terrain.PEDESTAL);

		int riskCell = level.pointToCell(riskPt);
		int safeCell = level.pointToCell(safePt);
		level.setAnomaly(riskCell, DungeonAnomaly.TYPE_VEIN_RISK, 0, safeCell);
		level.setAnomaly(safeCell, DungeonAnomaly.TYPE_VEIN_SAFE, 0, riskCell);

		entrance().set(Door.Type.HIDDEN);
	}
}
