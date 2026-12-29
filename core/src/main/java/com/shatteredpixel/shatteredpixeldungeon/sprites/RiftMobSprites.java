/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.RiftMobs;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

/**
 * Custom themed sprites for Goblin Forest & Blood Citadel Dimensional Rifts.
 * Reuses base Shattered Pixel Dungeon sprite sheets with distinct tinting, scaling,
 * and safe zap callbacks so there are zero missing assets or cast errors.
 */
public final class RiftMobSprites {

	private RiftMobSprites() {}

	// =========================================================================
	// GOBLIN FOREST SPRITES
	// =========================================================================

	public static class GoblinRaiderSprite extends GnollSprite {
		public GoblinRaiderSprite() {
			super();
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x88DD66);
		}
	}

	public static class GoblinTrapperSprite extends GnollTricksterSprite {
		public GoblinTrapperSprite() {
			super();
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x66BB55);
		}
	}

	public static class GoblinShamanSprite extends MobSprite {
		public GoblinShamanSprite() {
			super();

			texture(Assets.Sprites.SHAMAN);
			TextureFilm frames = new TextureFilm(texture, 12, 15);
			int c = 42; // Purple shaman row

			idle = new Animation(2, true);
			idle.frames(frames, c + 0, c + 0, c + 0, c + 1, c + 0, c + 0, c + 1, c + 1);

			run = new Animation(12, true);
			run.frames(frames, c + 4, c + 5, c + 6, c + 7);

			attack = new Animation(12, false);
			attack.frames(frames, c + 2, c + 3, c + 0);

			zap = attack.clone();

			die = new Animation(12, false);
			die.frames(frames, c + 8, c + 9, c + 10);

			play(idle);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x77EE77);
		}

		@Override
		public void zap(int cell) {
			super.zap(cell);
			MagicMissile.boltFromChar(
					parent,
					MagicMissile.SHAMAN_PURPLE,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							if (ch instanceof RiftMobs.GoblinShaman) {
								((RiftMobs.GoblinShaman) ch).onZapComplete();
							}
						}
					}
			);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}
	}

	public static class GoblinWarchiefSprite extends BruteSprite {
		public GoblinWarchiefSprite() {
			super();
			scale.set(1.22f);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0x99DD55);
		}
	}

	// =========================================================================
	// BLOOD CITADEL SPRITES
	// =========================================================================

	public static class BloodBatSprite extends BatSprite {
		public BloodBatSprite() {
			super();
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0xFF4455);
		}
	}

	public static class VampireKnightSprite extends MonkSprite {
		public VampireKnightSprite() {
			super();
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0xEE4455);
		}
	}

	public static class CrimsonNobleSprite extends SuccubusSprite {
		public CrimsonNobleSprite() {
			super();
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0xFF5566);
		}
	}

	public static class BloodLordSprite extends MobSprite {
		public BloodLordSprite() {
			super();

			texture(Assets.Sprites.WARLOCK);
			TextureFilm frames = new TextureFilm(texture, 12, 15);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 0, 0, 1, 1);

			run = new Animation(15, true);
			run.frames(frames, 0, 2, 3, 4);

			attack = new Animation(12, false);
			attack.frames(frames, 0, 5, 6);

			zap = attack.clone();

			die = new Animation(15, false);
			die.frames(frames, 0, 7, 8, 8, 9, 10);

			scale.set(1.22f);
			play(idle);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			hardlight(0xFF3344);
		}

		@Override
		public void zap(int cell) {
			super.zap(cell);
			MagicMissile.boltFromChar(
					parent,
					MagicMissile.SHADOW,
					this,
					cell,
					new Callback() {
						@Override
						public void call() {
							if (ch instanceof RiftMobs.BloodLord) {
								((RiftMobs.BloodLord) ch).onZapComplete();
							}
						}
					}
			);
			Sample.INSTANCE.play(Assets.Sounds.ZAP);
		}

		@Override
		public void onComplete(Animation anim) {
			if (anim == zap) {
				idle();
			}
			super.onComplete(anim);
		}
	}

	// =========================================================================
	// AZURE, GOLDEN & SECRET DUNGEON MINI-BOSS SPRITES (Custom 256x32 RGBA)
	// =========================================================================

	public static class CrystalWardenSprite extends MobSprite {
		private Animation charge;
		private boolean charging = false;

		public CrystalWardenSprite() {
			super();
			texture(Assets.Sprites.CRYSTAL_WARDEN);
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(3, true);
			idle.frames(frames, 0, 0, 1, 1);

			run = new Animation(8, true);
			run.frames(frames, 6, 7, 8, 9);

			attack = new Animation(14, false);
			attack.frames(frames, 2, 3, 4, 5);

			charge = new Animation(6, true);
			charge.frames(frames, 13, 14);

			die = new Animation(10, false);
			die.frames(frames, 10, 11, 12);

			play(idle);
		}

		public void setCharging(boolean active) {
			charging = active;
			if (active) {
				play(charge);
			} else if (curAnim == charge) {
				play(idle);
			}
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (charging) {
				hardlight(0x88EEFF);
			}
		}
	}

	public static class GildedAutomatonSprite extends MobSprite {
		private Animation charge;
		private boolean charging = false;
		private boolean enraged = false;

		public GildedAutomatonSprite() {
			super();
			texture(Assets.Sprites.GILDED_AUTOMATON);
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 1, 1);

			run = new Animation(8, true);
			run.frames(frames, 6, 7, 8, 9);

			attack = new Animation(12, false);
			attack.frames(frames, 2, 3, 4, 5);

			charge = new Animation(6, true);
			charge.frames(frames, 13, 14);

			die = new Animation(10, false);
			die.frames(frames, 10, 11, 12);

			play(idle);
		}

		public void setCharging(boolean active) {
			charging = active;
			if (active) {
				play(charge);
			} else if (curAnim == charge) {
				play(idle);
			}
			resetColor();
		}

		public void setEnraged(boolean active) {
			enraged = active;
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (charging) {
				hardlight(0xFFE066);
			} else if (enraged) {
				hardlight(0xFF9944);
			}
		}
	}

	public static class VeinStalkerSprite extends MobSprite {
		private Animation charge;
		private boolean charging = false;

		public VeinStalkerSprite() {
			super();
			texture(Assets.Sprites.VEIN_STALKER);
			TextureFilm frames = new TextureFilm(texture, 16, 16);

			idle = new Animation(3, true);
			idle.frames(frames, 0, 0, 1, 1);

			run = new Animation(10, true);
			run.frames(frames, 6, 7, 8, 9);

			attack = new Animation(14, false);
			attack.frames(frames, 2, 3, 4, 5);

			charge = new Animation(6, true);
			charge.frames(frames, 13, 14);

			die = new Animation(10, false);
			die.frames(frames, 10, 11, 12);

			play(idle);
		}

		public void setCharging(boolean active) {
			charging = active;
			if (active) {
				play(charge);
			} else if (curAnim == charge) {
				play(idle);
			}
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (charging) {
				hardlight(0xE099FF);
			}
		}
	}
}
