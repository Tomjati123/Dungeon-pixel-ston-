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
import com.shatteredpixel.shatteredpixeldungeon.messages.ModLang;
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
		return ModLang.t("Soul Vessel", "ภาชนะวิญญาณ");
	}

	@Override
	public String info() {
		Hero hero = Dungeon.hero;
		HeroEssences he = HeroEssences.peek(hero);
		int used = he == null ? 0 : he.count();
		int max = he == null ? 1 : he.maxSlots(hero);
		int nextLvl = he == null ? 5 : he.nextSlotLevel(hero);
		String nextEn = nextLvl > 0 ? ", next at Lv." + nextLvl : "";
		String nextTh = nextLvl > 0 ? ", ถัดไปที่เลเวล " + nextLvl : "";
		String stats = he == null ? ModLang.t("No bonuses yet", "ยังไม่มีโบนัส") : he.totalStatsText();
		String syns = he == null ? ModLang.t("None", "ไม่มี") : he.activeSynergiesText();

		return ModLang.t(
				"An ancient vessel bound to every Labyrinth explorer's soul. It houses absorbed Monster Essences of any rank and channels their active skills.\n\n"
						+ "Slots: " + used + " / " + max + " (base 1 + Level/5 + bonuses" + nextEn + ")\n"
						+ "Total Bonuses: " + stats + "\n"
						+ "Active Synergies: " + syns + "\n\n"
						+ "Extract Essences intact at Rafdonia's Extraction Altar (500g) or with an Essence Extractor, or purify them at the Guild Hall (50g).",
				"ภาชนะโบราณที่ผูกติดกับวิญญาณของนักสำรวจเขาวงกตทุกคน ใช้กักเก็บแกนมอนสเตอร์ได้ไม่จำกัดแรงก์และปลดปล่อยสกิลของพวกมัน\n\n"
						+ "สล็อต: " + used + " / " + max + " (พื้นฐาน 1 + เลเวล÷5 + โบนัส" + nextTh + ")\n"
						+ "โบนัสรวม: " + stats + "\n"
						+ "คอมโบ Synergy ที่เปิดอยู่: " + syns + "\n\n"
						+ "ถอดแกนคืนเป็นผลึกได้ที่แท่นสกัดแกนในเมือง (500 ทอง) หรือใช้ผลึกสกัดแกนพกพา หรือลบออกที่กิลด์ (50 ทอง)");
	}

	@Override
	public String status() {
		Hero hero = Dungeon.hero;
		if (hero == null) return null;
		HeroEssences he = HeroEssences.peek(hero);
		int used = he == null ? 0 : he.count();
		int max = he == null ? 1 : he.maxSlots(hero);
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
			return ModLang.t("ESSENCES", "เอสเซนส์");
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
					int nextLvl = he.nextSlotLevel(hero);
					String slotNoteEn = nextLvl > 0 ? " (Next slot at Lv." + nextLvl + ")" : "";
					String slotNoteTh = nextLvl > 0 ? " (สล็อตถัดไปที่เลเวล " + nextLvl + ")" : "";
					GameScene.show(new WndScrollableOptions(
							new ItemSprite(SoulVessel.this),
							ModLang.t("Soul Vessel (0 / " + he.maxSlots(hero) + " Slots)", "ภาชนะวิญญาณ (0 / " + he.maxSlots(hero) + " สล็อต)"),
							ModLang.t(
									"You have not absorbed any Monster Essences yet." + slotNoteEn + "\n\n"
											+ "Slay monsters inside the Labyrinth to collect glowing Essence shards of any rank, then tap ABSORB to gain their permanent stats, active skills, and Essence Synergies!",
									"คุณยังไม่ได้ดูดซับแกนมอนสเตอร์ใดๆ" + slotNoteTh + "\n\n"
											+ "สังหารมอนสเตอร์ในเขาวงกตเพื่อเก็บผลึกแกนเรืองแสงได้ทุกแรงก์ แล้วกด 'ดูดซับ' เพื่อรับสเตตัสถาวร สกิลกดใช้ และคอมโบ Synergy!"),
							ModLang.t("Essence Codex (" + EssenceType.values().length + " Types)", "สารานุกรมแกนทั้งหมด (" + EssenceType.values().length + " ชนิด)"),
							ModLang.t("View Essence Synergy Codex (6 Sets)", "ดูคู่มือคอมโบ Synergy (6 ชุด)"),
							ModLang.t("Close", "ปิด")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								showEssenceCodex(he);
							} else if (index == 1) {
								showSynergyCodex(he);
							}
						}
					});
					return;
				}

				String header = ModLang.t("Slots: ", "สล็อต: ") + he.count() + " / " + he.maxSlots(hero)
						+ ModLang.t("\nBonuses: ", "\nโบนัสรวม: ") + he.totalStatsText()
						+ ModLang.t("\nSynergies: ", "\nคอมโบ Synergy: ") + he.activeSynergiesText();

				ArrayList<String> options = new ArrayList<>();
				for (EssenceType t : actives) {
					int cd = he.getCooldown(t);
					String tag = cd == 0
							? ModLang.t("[READY] ", "[พร้อมใช้] ")
							: "[CD " + cd + "t] ";
					options.add(tag + t.localizedActiveName());
				}
				options.add(ModLang.t("Inspect Absorbed Essences (" + all.size() + ")", "ดูแกนที่ดูดซับทั้งหมด (" + all.size() + ")"));
				options.add(ModLang.t("Essence Codex (" + EssenceType.values().length + " Types)", "สารานุกรมแกนทั้งหมด (" + EssenceType.values().length + " ชนิด)"));
				options.add(ModLang.t(
						"Essence Synergies (" + he.activeSynergies().size() + "/" + EssenceSynergy.values().length + ")",
						"คู่มือคอมโบ Synergy (" + he.activeSynergies().size() + "/" + EssenceSynergy.values().length + ")"));

				GameScene.show(new WndScrollableOptions(
						new ItemSprite(SoulVessel.this),
						ModLang.t("Soul Vessel", "ภาชนะวิญญาณ"),
						header,
						options.toArray(new String[0])
				) {
					@Override
					protected void onSelect(int index) {
						if (index < actives.size()) {
							he.castSkill(hero, actives.get(index));
						} else if (index == actives.size()) {
							showDetailedList(hero, he);
						} else if (index == actives.size() + 1) {
							showEssenceCodex(he);
						} else {
							showSynergyCodex(he);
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
		sb.append(ModLang.t("Slots: ", "สล็อต: ")).append(he.count()).append(" / ").append(he.maxSlots(hero)).append("\n");
		sb.append(ModLang.t("Total: ", "โบนัสรวม: ")).append(he.totalStatsText()).append("\n");
		sb.append(ModLang.t("Synergies: ", "คอมโบ Synergy: ")).append(he.activeSynergiesText()).append("\n\n");

		for (EssenceType t : he.list()) {
			sb.append(ModLang.t("_[Rank ", "_[ระดับ ")).append(t.rank).append("] ").append(t.localizedName()).append("_\n");
			sb.append(ModLang.t("Stats: ", "สเตตัส: ")).append(t.statSummary()).append("\n");
			sb.append(ModLang.t("Passive: ", "ติดตัว: ")).append(t.localizedPassiveName())
					.append(" - ").append(t.localizedPassiveDesc()).append("\n");
			if (t.hasActiveSkill()) {
				int cd = he.getCooldown(t);
				sb.append(ModLang.t("Active: ", "สกิลกดใช้: ")).append(t.localizedActiveName())
						.append(cd > 0 ? " (CD " + cd + "t)" : ModLang.t(" (READY)", " (พร้อมใช้)"))
						.append(" - ").append(t.localizedActiveDesc()).append("\n");
			}
			sb.append("\n");
		}

		GameScene.show(new WndScrollableMessage(
				new ItemSprite(this),
				ModLang.t("Absorbed Monster Essences", "เอสเซนส์มอนสเตอร์ที่ดูดซับแล้ว"),
				sb.toString().trim()
		));
	}

	public static void showEssenceDetail(HeroEssences he, EssenceType t) {
		if (t == null) return;
		boolean absorbed = he != null && he.has(t);
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t("Rank: _Rank ", "ระดับ: _ระดับ ")).append(t.rank).append("_");
		sb.append(absorbed
				? ModLang.t("  [ABSORBED]\n", "  [ดูดซับแล้ว]\n")
				: ModLang.t("  [Not Absorbed]\n", "  [ยังไม่ดูดซับ]\n"));
		sb.append(ModLang.t("Source: ", "แหล่งดรอป: ")).append(t.localizedSource()).append("\n");
		sb.append(ModLang.t("Sell Value: ", "ราคาขาย: ")).append(t.sellValue()).append(ModLang.t(" Gold\n\n", " ทอง\n\n"));
		sb.append(ModLang.t("_Stats:_ ", "_สเตตัส:_ ")).append(t.statSummary()).append("\n\n");
		sb.append(ModLang.t("_Passive - ", "_ติดตัว - ")).append(t.localizedPassiveName()).append(":_ ")
				.append(t.localizedPassiveDesc());
		if (t.hasActiveSkill()) {
			sb.append(ModLang.t("\n\n_Active - ", "\n\n_สกิลกดใช้ - ")).append(t.localizedActiveName())
					.append(" (CD ").append(t.activeCooldown).append("t)");
			if (absorbed) {
				int cd = he.getCooldown(t);
				sb.append(cd > 0 ? " [" + cd + "t]" : ModLang.t(" [READY]", " [พร้อมใช้]"));
			}
			sb.append(":_ ").append(t.localizedActiveDesc());
		}

		ItemSprite icon = new ItemSprite(t.spriteIcon);
		icon.glow(new ItemSprite.Glowing(t.rankColor(), 0.6f));
		GameScene.show(new WndScrollableMessage(
				icon,
				ModLang.t("[Rank " + t.rank + "] ", "[ระดับ " + t.rank + "] ") + t.localizedName(),
				sb.toString().trim()
		));
	}

	public static void showEssenceCodex(HeroEssences he) {
		int absorbedCount = he == null ? 0 : he.count();
		int total = EssenceType.values().length;
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"All _" + total + " Monster Essences_ in the Labyrinth (currently absorbed: _" + absorbedCount + "_).\n"
						+ "Slot cap = _1 + (Hero Level / 5)_ + bonuses, with no Rank restriction. Higher Ranks (Rank 5 -> 1) grant far greater power!\n\n",
				"แกนมอนสเตอร์ทั้งหมด _" + total + " ชนิด_ ในเขาวงกต (ดูดซับอยู่ตอนนี้: _" + absorbedCount + "_)\n"
						+ "จำนวนสล็อต = _1 + (เลเวล ÷ 5)_ + โบนัส ดูดซับได้ไม่จำกัดแรงก์ และแกนระดับสูง (ระดับ 5 -> 1) จะทรงพลังขึ้นอย่างมาก!\n\n"));

		for (EssenceType t : EssenceType.values()) {
			boolean has = he != null && he.has(t);
			sb.append(has ? ModLang.t("_[ABSORBED] ", "_[ดูดซับแล้ว] ") : "");
			sb.append(ModLang.t("[Rank " + t.rank + "] ", "[ระดับ " + t.rank + "] "))
					.append(t.localizedName()).append(has ? "_\n" : "\n");
			sb.append(ModLang.t("Stats: ", "สเตตัส: ")).append(t.statSummary()).append("\n");
			sb.append(ModLang.t("Passive: ", "ติดตัว: ")).append(t.localizedPassiveName())
					.append(" - ").append(t.localizedPassiveDesc()).append("\n");
			if (t.hasActiveSkill()) {
				sb.append(ModLang.t("Active: ", "สกิล: ")).append(t.localizedActiveName())
						.append(" (CD ").append(t.activeCooldown).append("t) - ")
						.append(t.localizedActiveDesc()).append("\n");
			}
			sb.append(ModLang.t("Drop: ", "ดรอปจาก: ")).append(t.localizedSource()).append("\n\n");
		}

		ItemSprite icon = new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON);
		icon.glow(new ItemSprite.Glowing(0x9955FF, 0.8f));
		GameScene.show(new WndScrollableMessage(
				icon,
				ModLang.t("Essence Codex (" + total + " Types)", "สารานุกรมแกนทั้งหมด (" + total + " ชนิด)"),
				sb.toString().trim()
		));
	}

	public static void showSynergyCodex(HeroEssences he) {
		StringBuilder sb = new StringBuilder();
		sb.append(ModLang.t(
				"Absorb any 2 Essences from the same family to awaken their permanent Synergy bonus!\n\n",
				"ดูดซับเอสเซนส์ตระกูลเดียวกันครบ 2 ชิ้นเพื่อปลุกโบนัสคอมโบ Synergy แบบถาวร!\n\n"));
		List<EssenceType> list = he == null ? java.util.Collections.emptyList() : he.list();
		for (EssenceSynergy syn : EssenceSynergy.values()) {
			int matched = syn.matchCount(list);
			boolean active = matched >= syn.requiredCount;
			sb.append(active ? ModLang.t("_[ACTIVE] ", "_[เปิดใช้งาน] ") : "[" + matched + "/" + syn.requiredCount + "] ")
					.append(syn.displayTitle()).append(active ? "_\n" : "\n");
			sb.append(ModLang.t("Bonus: ", "โบนัส: ")).append(syn.displayDesc()).append("\n");
			sb.append(ModLang.t("Members: ", "สมาชิก: ")).append(syn.memberNames()).append("\n\n");
		}
		ItemSprite icon = new ItemSprite(ItemSpriteSheet.ARTIFACT_BEACON);
		icon.glow(new ItemSprite.Glowing(0x9955FF, 0.8f));
		GameScene.show(new WndScrollableMessage(
				icon,
				ModLang.t("Essence Synergy Codex", "คู่มือคอมโบ Essence Synergy"),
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
