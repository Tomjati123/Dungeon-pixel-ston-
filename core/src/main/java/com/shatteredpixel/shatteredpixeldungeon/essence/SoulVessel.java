/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 */

package com.shatteredpixel.shatteredpixeldungeon.essence;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableMessage;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndScrollableOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

import java.util.ArrayList;
import java.util.List;

public class SoulVessel extends Item {

	public static final String AC_OPEN = "ESSENCES";

	{
		image = ItemSpriteSheet.ARTIFACT_BEACON;
		unique = true;
		bones = false;
		defaultAction = AC_OPEN;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0x9955FF, 0.8f);
	}

	@Override
	public String name() {
		return "Soul Vessel";
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		HeroEssences he = HeroEssences.peek(hero);
		int used = he == null ? 0 : he.count();
		int max = he == null ? 2 : he.maxSlots(hero);
		String stats = he == null ? "No bonuses yet" : he.totalStatsText();

		return "An ancient vessel bound to every Labyrinth explorer's soul. It houses absorbed Monster Essences and channels their active skills.\n\n"
				+ "Slots: " + used + " / " + max + " (gain +1 slot every 4 levels, max 9)\n"
				+ "Total Bonuses: " + stats + "\n\n"
				+ "Use this vessel to cast Active Essence Skills or inspect your absorbed Essences. Visit the Guild Master in Rafdonia to purify unwanted Essences.";
	}

	@Override
	public String status() {
		Hero hero = Dungeon.hero;
		if (hero == null) return null;
		HeroEssences he = HeroEssences.peek(hero);
		int used = he == null ? 0 : he.count();
		int max = he == null ? 2 : he.maxSlots(hero);
		return used + "/" + max;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		actions.add(AC_OPEN);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (AC_OPEN.equals(action)) {
			return "ESSENCES";
		}
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (AC_OPEN.equals(action)) {
			openEssenceMenu(hero);
		}
	}

	private void openEssenceMenu(final Hero hero) {
		final HeroEssences he = HeroEssences.get(hero);
		final List<EssenceType> all = he.list();
		final ArrayList<EssenceType> actives = new ArrayList<>();
		for (EssenceType t : all) {
			if (t.hasActiveSkill()) {
				actives.add(t);
			}
		}

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (all.isEmpty()) {
					GameScene.show(new WndTitledMessage(
							new ItemSprite(SoulVessel.this),
							"Soul Vessel (0 / " + he.maxSlots(hero) + " Slots)",
							"You have not absorbed any Monster Essences yet.\n\n"
									+ "Slay monsters inside the Labyrinth to collect glowing Essence shards, then tap ABSORB to gain their permanent stats and skills!"
					));
					return;
				}

				String header = "Slots: " + he.count() + " / " + he.maxSlots(hero)
						+ "\nBonuses: " + he.totalStatsText();

				ArrayList<String> options = new ArrayList<>();
				for (EssenceType t : actives) {
					int cd = he.getCooldown(t);
					String tag = cd == 0 ? "[READY] " : "[CD " + cd + "t] ";
					options.add(tag + t.activeName);
				}
				options.add("Inspect All Absorbed Essences (" + all.size() + ")");

				GameScene.show(new WndScrollableOptions(
						new ItemSprite(SoulVessel.this),
						"Soul Vessel",
						header,
						options.toArray(new String[0])
				) {
					@Override
					protected void onSelect(int index) {
						if (index < actives.size()) {
							he.castSkill(hero, actives.get(index));
						} else {
							showDetailedList(hero, he);
						}
					}

					@Override
					protected boolean enabled(int index) {
						if (index < actives.size()) {
							return he.getCooldown(actives.get(index)) == 0;
						}
						return true;
					}
				});
			}
		});
	}

	private void showDetailedList(Hero hero, HeroEssences he) {
		StringBuilder sb = new StringBuilder();
		sb.append("Slots: ").append(he.count()).append(" / ").append(he.maxSlots(hero)).append("\n");
		sb.append("Total: ").append(he.totalStatsText()).append("\n\n");

		for (EssenceType t : he.list()) {
			sb.append("_[Rank ").append(t.rank).append("] ").append(t.displayName).append("_\n");
			sb.append("Stats: ").append(t.statSummary()).append("\n");
			sb.append("Passive: ").append(t.passiveName).append(" - ").append(t.passiveDesc).append("\n");
			if (t.hasActiveSkill()) {
				int cd = he.getCooldown(t);
				sb.append("Active: ").append(t.activeName)
						.append(cd > 0 ? " (CD " + cd + "t)" : " (READY)")
						.append(" - ").append(t.activeDesc).append("\n");
			}
			sb.append("\n");
		}

		GameScene.show(new WndScrollableMessage(
				new ItemSprite(this),
				"Absorbed Monster Essences",
				sb.toString().trim()
		));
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
		return 0;
	}
}
