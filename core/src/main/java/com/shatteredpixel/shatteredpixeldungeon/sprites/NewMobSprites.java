/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;

/**
 * Distinct tinted & scaled sprites for the 5 new Labyrinth zone monsters,
 * reusing Shattered PD base sprite sheets for zero missing asset risk.
 */
public final class NewMobSprites {

	private NewMobSprites() {}

	public static class MireBoarSprite extends RatSprite {
		public MireBoarSprite() {
			super();
			scale.set(1.25f);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x6E482B);
		}
	}

	public static class BoneStalkerSprite extends SkeletonSprite {
		public BoneStalkerSprite() {
			super();
			scale.set(1.05f);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0xBB3344);
		}
	}

	public static class OrcBerserkerSprite extends BruteSprite {
		private boolean undyingGlow = false;

		public OrcBerserkerSprite() {
			super();
			scale.set(1.15f);
			resetColor();
		}

		public void setUndying(boolean active) {
			undyingGlow = active;
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (undyingGlow) {
				hardlight(0xFF2200);
			} else {
				hardlight(0x44AA44);
			}
		}
	}

	public static class AshKnightSprite extends StatueSprite {
		public AshKnightSprite() {
			super();
			resetColor();
		}

		public void emitAshAura() {
			emitter().burst(FlameParticle.FACTORY, 6);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x555555);
		}
	}

	public static class AbyssalExecutionerSprite extends RipperSprite {
		public AbyssalExecutionerSprite() {
			super();
			scale.set(1.20f);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x7722AA);
		}
	}
}
