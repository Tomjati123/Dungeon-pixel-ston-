/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.watabou.noosa.TextureFilm;

/**
 * Custom hand-drawn pixel-art sprites for the 5 Labyrinth zone monsters.
 * Each sheet matches Shattered PD's exact frame grid and animation layout
 * (32-bit RGBA, colored outlines, top-left lighting, zero anti-aliasing).
 */
public final class NewMobSprites {

	private NewMobSprites() {}

	public static class MireBoarSprite extends MobSprite {
		public MireBoarSprite() {
			super();
			texture(Assets.Sprites.MIRE_BOAR);
			TextureFilm frames = new TextureFilm(texture, 16, 15);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1);

			run = new Animation(10, true);
			run.frames(frames, 6, 7, 8, 9, 10);

			attack = new Animation(15, false);
			attack.frames(frames, 2, 3, 4, 5, 0);

			die = new Animation(10, false);
			die.frames(frames, 11, 12, 13, 14);

			play(idle);
		}
	}

	public static class BoneStalkerSprite extends MobSprite {
		public BoneStalkerSprite() {
			super();
			texture(Assets.Sprites.BONE_STALKER);
			TextureFilm frames = new TextureFilm(texture, 12, 15);

			idle = new Animation(4, true);
			idle.frames(frames, 0, 0, 0, 1, 2, 3);

			run = new Animation(14, true);
			run.frames(frames, 4, 5, 6, 7, 8, 9);

			attack = new Animation(14, false);
			attack.frames(frames, 14, 15, 16);

			die = new Animation(12, false);
			die.frames(frames, 10, 11, 12, 13);

			play(idle);
		}
	}

	public static class OrcBerserkerSprite extends MobSprite {
		private boolean undyingGlow = false;

		public OrcBerserkerSprite() {
			super();
			texture(Assets.Sprites.ORC_BERSERKER);
			TextureFilm frames = new TextureFilm(texture, 12, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);

			run = new Animation(12, true);
			run.frames(frames, 4, 5, 6, 7);

			attack = new Animation(12, false);
			attack.frames(frames, 2, 3, 0);

			die = new Animation(12, false);
			die.frames(frames, 8, 9, 10);

			play(idle);
		}

		public void setUndying(boolean active) {
			undyingGlow = active;
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (undyingGlow) {
				hardlight(0xFF4422);
			}
		}
	}

	public static class AshKnightSprite extends MobSprite {
		public AshKnightSprite() {
			super();
			texture(Assets.Sprites.ASH_KNIGHT);
			TextureFilm frames = new TextureFilm(texture, 12, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);

			run = new Animation(11, true);
			run.frames(frames, 4, 5, 6, 7);

			attack = new Animation(12, false);
			attack.frames(frames, 2, 3, 0);

			die = new Animation(12, false);
			die.frames(frames, 8, 9, 10);

			play(idle);
		}

		public void emitAshAura() {
			emitter().burst(FlameParticle.FACTORY, 6);
		}
	}

	public static class AbyssalExecutionerSprite extends MobSprite {
		private Animation stab;
		private Animation prep;
		private Animation leap;

		public AbyssalExecutionerSprite() {
			super();
			texture(Assets.Sprites.ABYSSAL_EXECUTIONER);
			TextureFilm frames = new TextureFilm(texture, 15, 14);

			idle = new Animation(4, true);
			idle.frames(frames, 1, 0, 1, 2);

			run = new Animation(15, true);
			run.frames(frames, 3, 4, 5, 6, 7, 8);

			attack = new Animation(12, false);
			attack.frames(frames, 0, 9, 10, 9);

			stab = new Animation(12, false);
			stab.frames(frames, 0, 9, 11, 9);

			prep = new Animation(1, true);
			prep.frames(frames, 9);

			leap = new Animation(1, true);
			leap.frames(frames, 12);

			die = new Animation(12, false);
			die.frames(frames, 13, 14, 15, 16);

			play(idle);
		}

		@Override
		public void attack(int cell) {
			if (Math.random() < 0.5) {
				play(stab);
			} else {
				play(attack);
			}
			turnTo(ch.pos, cell);
		}
	}
}
