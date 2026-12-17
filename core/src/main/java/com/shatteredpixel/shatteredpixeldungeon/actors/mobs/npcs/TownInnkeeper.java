/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.TownReturnStone;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BlacksmithSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.CurrencyIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class TownInnkeeper extends NPC {

	{
		spriteClass = BlacksmithSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	private static final int REST_COST = 25;
	private static final int RETURN_STONE_COST = 60;
	private boolean freeRestUsed = false;
	private static final String FREE_REST_USED = "free_rest_used";

	@Override
	public String name() {
		return "Innkeeper";
	}

	@Override
	public String description() {
		return "The hearty keeper of the Barbarian's Rest tavern. A warm meal and a sturdy bunk here can mend almost any wound.";
	}

	@Override
	protected boolean act() {
		if (Dungeon.hero != null && sprite != null) {
			sprite.turnTo(pos, Dungeon.hero.pos);
		}
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		// Safe in town
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		sprite.turnTo(pos, Dungeon.hero.pos);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				int cost = freeRestUsed ? REST_COST : 0;
				String restLabel = cost == 0
						? "Rest & Feast (Free First Stay)"
						: "Rest & Feast (" + cost + " Gold)";

				CurrencyIndicator.showGold = true;
				GameScene.show(new WndOptions(
						sprite(),
						name(),
						"Welcome to the Barbarian's Rest! Looking beat up from the Labyrinth? "
								+ "Take a bed and a hot stew to recover your full health, cleanse afflictions, and fill your stomach.",
						restLabel,
						"Buy Return Stone (" + RETURN_STONE_COST + " Gold)",
						"Hear Tavern Rumors",
						"Leave"
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							if (Dungeon.gold < cost) {
								GLog.w("You don't have enough gold for a room.");
								return;
							}
							if (cost > 0) {
								Dungeon.gold -= cost;
							} else {
								freeRestUsed = true;
							}

							Dungeon.hero.HP = Dungeon.hero.HT;
							PotionOfHealing.cure(Dungeon.hero);
							Hunger hunger = Dungeon.hero.buff(Hunger.class);
							if (hunger != null) {
								hunger.satisfy(Hunger.STARVING);
							}
							Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 8);
							Sample.INSTANCE.play(Assets.Sounds.DRINK);
							GLog.p("You rest soundly at the inn. Your health and vigor are fully restored!");
						} else if (index == 1) {
							if (Dungeon.gold < RETURN_STONE_COST) {
								GLog.w("You need " + RETURN_STONE_COST + " Gold for a Rafdonia Return Stone.");
								return;
							}
							Dungeon.gold -= RETURN_STONE_COST;
							TownReturnStone stone = new TownReturnStone();
							if (!stone.doPickUp(Dungeon.hero)) {
								Dungeon.level.drop(stone, Dungeon.hero.pos).sprite.drop();
							}
							Sample.INSTANCE.play(Assets.Sounds.GOLD);
							GLog.p("Purchased a Rafdonia Return Stone! Crush it inside the Labyrinth to warp back to Town.");
						} else if (index == 2) {
							GameScene.show(new WndTitledMessage(
									sprite(),
									"Tavern Rumors",
									"\"Heard the veterans talking last night? Some monsters deep inside the Labyrinth leave behind glowing Essences—swallow one and you inherit their strength.\n\n"
											+ "And if you ever spot a tearing violet Rift inside a floor... think twice before stepping in. Great treasure—maybe even a Numbered Item—awaits, if you survive.\""
							));
						}
					}

					@Override
					protected boolean enabled(int index) {
						if (index == 0) {
							return Dungeon.gold >= cost;
						} else if (index == 1) {
							return Dungeon.gold >= RETURN_STONE_COST;
						}
						return super.enabled(index);
					}

					@Override
					public void hide() {
						super.hide();
						CurrencyIndicator.showGold = false;
					}
				});
			}
		});
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FREE_REST_USED, freeRestUsed);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		freeRestUsed = bundle.getBoolean(FREE_REST_USED);
	}
}
