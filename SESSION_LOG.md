# บันทึกงานประจำเซสชัน (Session Log) — Dungeon-pixel-ston-

- **โปรเจกต์:** `Dungeon-pixel-ston-` (Shattered Pixel Dungeon `v4.0.4` Mod — *Surviving the Game as a Barbarian*)
- **Repository:** https://github.com/Tomjati123/Dungeon-pixel-ston- (Branch: `main`)
- **อัปเดตล่าสุด:** 2026-12-18 (Commit `a9b918a81`)
- **สถานะบิลด์:** `desktop/build/libs/desktop-4.0.4.jar` & `Dungeon-Pixel-Ston-v4.0.4.apk` (`BUILD SUCCESSFUL`, ผ่าน `zipalign` 16KB + `apksigner verify` v1/v2/v3)

---

## 1. ตรวจสอบไฟล์เกมและแก้บั๊กทั้งหมด (Commit `f91406496`)

- แยกตัวตนแอปและไฟล์เซฟออกจาก Shattered Pixel Dungeon ต้นฉบับ (`appName = 'Dungeon Pixel Ston'`, `appPackageName = 'com.dungeonpixelston.game'`, ชี้ระบบอัปเดตไปที่ `Tomjati123/Dungeon-pixel-ston-`)
- แก้ช่องโหว่ฮีลไม่จำกัดของ Numbered Items (`updateHT(false)` ตอน Attune), แก้สล็อตเกินเมื่อถอด `No. 0109 Sovereign's Deathless Crown`, ป้องกัน Thief ขโมย Numbered Items
- แก้สกิล `Elemental Nova` (ไม่ให้ Chill ไปล้าง Burning), ป้องกัน AoE ใส่ดีบัฟมอนสเตอร์ที่ตายแล้ว, เซฟค่า `flaskTurnCounter`, คูลดาวน์เดินเฉพาะเมื่อ Attune
- ป้องกันฟาร์มจากมอน 0-EXP (`EssenceType.canDropModLoot`), แก้ seed wrap ของ `resetLabyrinth` + `Notes.clearLabyrinthNotes()`, แก้เพื่อนร่วมทีมใน Rift ชั้น 16–20, แก้สแปมข้อความเตือนของ `TownShopkeeper`
- เพิ่มป้าย `"R"` สำหรับ Rift ใน `StartScene`, เชื่อมฮุกคลาส `Barbarian` ครบถ้วน และสร้างหน้าต่างเลื่อนได้ `WndScrollableOptions` / `WndScrollableMessage`

---

## 2. เฟส 5: Cycle Scaling, Essence Synergies & Guild Progression (Commit `4433fbf69`)

- **Labyrinth Cycle 2+ Scaling:**
  - ศัตรูและบอสแกร่งขึ้น `+25%/รอบ` (สูงสุด `300%`) และแชมเปี้ยนเกิดถี่ขึ้นในดันเจี้ยนปกติ
  - รางวัลทองเพิ่มขึ้น `+30%/รอบ` (สูงสุด `350%`), หีบ Rift แถมอุปกรณ์ตีบวก `+1..+3`
  - ตลาดเมือง (`TownLevel.restockMarket()`) รีสต็อกสินค้าใหม่ทุกรอบพร้อมสินค้าพิเศษตามแรงก์นักสำรวจ
- **Essence Synergies (6 ชุด):**
  - เพิ่ม `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/essence/EssenceSynergy.java`
  - ดูดซับแกนตระกูลเดียวกันครบ 2 ชิ้นปลุกโบนัสถาวร (*Titan Bloodline, Shadow Step, Venom Lord, Arcane Conduit, Blood Reaper, Sovereign's Dominion*)
- **Guild Bounty Board & Explorer Rank (F → S):**
  - เพิ่ม `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/guild/GuildProgression.java` และเชื่อมกับ `TownGuildMaster`
  - สะสมชื่อเสียงกิลด์เพื่อปลดล็อกส่วนลดในเมือง อัตราดรอป สินค้าตลาดพิเศษ โบนัส Max HP และ `+1` สล็อต Attune Numbered Item ที่แรงก์ S

---

## 3. แปลภาษาไทย 100% ทั้งเกม (Commit `4433fbf69`)

- ฝังฟอนต์ภาษาไทยโอเพนซอร์ส `Sarabun Regular` (`core/src/main/assets/fonts/thai_font.ttf`) + ระบบตัดคำภาษาไทยอัตโนมัติ (`SPD-classes/src/main/java/com/watabou/utils/ThaiTextUtils.java`)
- เพิ่ม `Languages.THAI` เป็นค่าเริ่มต้น (สลับไทย/อังกฤษได้ใน Settings) และสร้างตัวช่วยสองภาษา `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/messages/ModLang.java`
- แปลข้อความม็อดทั้งหมดและไฟล์ภาษาหลักครบทั้ง 9 หมวด (`*_th.properties`, 5,001/5,001 คีย์, ตรวจสอบ format specifier `Errors: 0`)

---

## 4. ระบบจำกัดสล็อตแกน, บัฟแกนระดับสูง, จุดถอดแกน & หน้าต่างดูแกน (Commit `4433fbf69`)

- **จำกัดสล็อตแกนตามเลเวล (`1 + เลเวล ÷ 5`):**
  - แก้ไขสูตรใน `HeroEssences.java` (`Lv.1–4 = 1`, `Lv.5–9 = 2`, ..., `Lv.30 = 7` + โบนัสจาก Synergy / No. 0109)
  - ไม่จำกัดแรงก์ของแกนที่ดูดซับ และไม่จำกัดจำนวนดรอปต่อชนิด
- **บัฟแกนระดับสูง (Rank 6 → Rank 1):**
  - ปรับเพิ่มสเตตัส Passive และ Active Skill ใน `EssenceType.java` และ `HeroEssences.java` ให้แกนระดับสูง (โดยเฉพาะ Rank 5–1 และแกนบอส 5 ตัว) แข็งแกร่งขึ้นอย่างชัดเจน
- **จุดถอดแกนในเมือง (`500 Gold`) & ไอเทมถอดแกนพกพา:**
  - `TownEssenceAltar.java` (แท่นสกัดแกนในโรงแปรธาตุทิศตะวันออกของ `TownLevel.java`, รองรับเซฟเดิมอัตโนมัติ): จ่าย **`500 ทอง`** ต่อครั้งเพื่อถอดแกนคืนเป็นผลึกเข้ากระเป๋า (ต่างจากหัวหน้ากิลด์ที่ลบแกนทิ้งถาวร 50 ทอง), ซื้อผลึกสกัดแกนพกพา (`550 ทอง`), และเปิดสารานุกรมแกนได้
  - `EssenceExtractor.java` (ผลึกสกัดแกนพกพา): ใช้ถอดแกนคืนเป็นผลึกได้ทุกที่ วางขายในตลาดราฟโดเนีย & แท่นสกัดแกน และมีโอกาสดรอปโบนัส `35%` จากบอสหลัก (`Mob.java`) และหีบ North Vault ใน Rift (`RiftLevel.java`)
- **หน้าต่างดูแกน & สารานุกรมแกน 26 ชนิด:**
  - เพิ่มแท็บที่ 4 (**Essences / แกน**) ใน `WndHero.java` แสดงสล็อต โบนัสรวม คอมโบ และแตะดูรายละเอียดแกนที่ดูดซับอยู่ได้ทันที
  - เพิ่ม **สารานุกรมแกน 26 ชนิด (`Essence Codex`)** ใน `SoulVessel.java` เปิดดูได้จากทั้ง `WndHero`, `Soul Vessel` และแท่นสกัดแกน แสดงสเตตัส สกิล แหล่งดรอป และสถานะการดูดซับ พร้อมอัปเดต `README.md`

---

## 5. มิติรอยแยกแบบสุ่มธีมต้นฉบับ: ป่าก็อบลิน & ปราสาทโลหิต (Commit `a9b918a81`)

- **ขยาย `RiftLevel.java` เป็น 4 มิติแบบสุ่ม:** ชั้น 2 การันตีสุ่มระหว่าง **ป่าก็อบลิน (`GOBLIN_FOREST`)** หรือ **ปราสาทโลหิต (`BLOOD_CITADEL`)**; ชั้นอื่น ๆ (1, 3–24) สุ่มทั้ง 4 ธีม (`Goblin Forest 30%`, `Blood Citadel 30%`, `Azure Crystal 20%`, `Golden Vault 20%`) พร้อมแปลงเซฟเก่า `CRIMSON -> BLOOD_CITADEL` อัตโนมัติ
- **แผนที่และรางวัลเฉพาะธีม:**
  - **ป่าก็อบลิน:** แผนที่ป่าพงหญ้าสูง ลำธาร รั้วไม้ กองไฟ และกับดัก (`GrippingTrap` / `PoisonDartTrap`); หีบคลังการันตีแกนสายก็อบลิน + อุปกรณ์ตีบวก + เสบียง + โอกาส Numbered Item `45%`
  - **ปราสาทโลหิต:** แผนที่ปราสาทกอธิก พรมแดง บ่อโลหิต ห้องสมุดใต้ดิน; หีบคลังการันตีแกนสายโลหิต + `Potion of Healing` + `Scroll of Upgrade` + โอกาส Numbered Item `55%`
- **มอนสเตอร์และบอสผู้พิทักษ์สเกลตามความลึกชั้น (`RiftMobs.java` + `RiftMobSprites.java`):**
  - *ป่าก็อบลิน:* `GoblinRaider`, `GoblinTrapper`, `GoblinShaman`, และบอส `GoblinWarchief`
  - *ปราสาทโลหิต:* `BloodBat`, `VampireKnight`, `CrimsonNoble`, และบอส `BloodLord` (อัญเชิญ `BloodBat` ที่ HP 50%)
  - เชื่อมต่อระบบดรอป Essence ใน `EssenceType.java` และอัปเดตข้อความยืนยัน/แจ้งเตือนใน `Level.java` และ `Dungeon.java`

---

## 6. เมืองกลางแจ้ง Rafdonia & ระบบพ่อค้าเมนูซื้อ/ขายแบบตารางกริด (Commit `a9b918a81`)

- **วางผังเมือง Rafdonia ใหม่ให้เป็นเมืองกลางแจ้ง (`TownLevel.java` + `tiles_town.png` + `water_town.png`):**
  - สร้างเท็กซ์เจอร์เมืองกลางแจ้งใหม่ (สนามหญ้าเขียว, ถนนหินกรวดโทนอุ่น, พื้นไม้/สะพานไม้โอ๊ค, น้ำในลำคลองสีฟ้าใส) ลงทะเบียนใน `Assets.java`
  - แสงสว่างกลางวันเต็มเมือง (เปิด FOV ทั่วเมือง ไม่มีเงามืดแบบดันเจี้ยน), ดนตรีแนวเมืองกลางแจ้ง, ละอองแสงแดด, ลำคลองพร้อมสะพานไม้, สวนสาธารณะ, ลานฝึกคนเถื่อน และอาคารเปิดโล่งรอบจัตุรัสประตูเขาวงกต
- **พ่อค้าตลาดราฟโดเนีย (`TownShopkeeper.java` + `WndTownShop.java`):**
  - เลิกวางสินค้าเกลื่อนพื้น (เก็บกวาด `FOR_SALE` เก่าจากเซฟเดิมอัตโนมัติ) เปลี่ยนเป็นคุยกับพ่อค้าเพื่อเลือก **ซื้อสินค้า / ขายของจากกระเป๋า / ซื้อคืนสินค้าที่เพิ่งขาย**
  - หน้าต่างซื้อสินค้า `WndTownShop` แบบ **ตารางกริด 4 คอลัมน์** แสดงไอคอน จำนวนคงเหลือ ราคามุมขวาล่าง และแตะดูรายละเอียดเต็มก่อนยืนยันซื้อ

---

## 7. ระบบจอมเวท: 7 วงแหวนเวทปลดล็อกตามเลเวล แลกกับการดูดซับแกนไม่ได้ (Commit `a9b918a81`)

- **เพิ่ม `MageArcaneSkills.java` & `MageGrimoire.java`:** จอมเวทได้รับ **คัมภีร์วงแหวนเวท (`Arcane Grimoire`)** ใน Quickslot แทน `SoulVessel` ปลดล็อกคาถาอัตโนมัติตามเลเวลครบ 7 วงแหวน (`Lv.1 Arcane Bolt`, `Lv.4 Mana Barrier`, `Lv.8 Frost Nova`, `Lv.12 Phase Blink`, `Lv.16 Chain Lightning`, `Lv.20 Arcane Overcharge`, `Lv.25 Meteor Cataclysm`)
- **โบนัสติดตัว (`Circle Resonance`):** `+5 Max HP, +1 DEF, +2 ACC, +1 EVA` ต่อวงแหวนที่ปลดล็อก และลดคูลดาวน์คาถา `1` เทิร์นเมื่อสังหารศัตรู (เชื่อมใน `Hero.java` & `Mob.java`)
- **ข้อจำกัดห้ามดูดซับแกน:** บล็อกใน `HeroEssences.java`, `MonsterEssence.java`, `TownEssenceAltar.java` (ขายผลึกแกนทำเงินได้ปกติ) และเปลี่ยนแท็บที่ 4 ของ `WndHero.java` เป็นแท็บวงแหวนเวทสำหรับจอมเวท

---

## 8. บิลด์ Android APK, โหมดมือถือ (Mobile Mode) & แก้ปัญหาภาษาไทยโดด (Commit `a9b918a81`)

- **ติดตั้ง Android SDK ท้องถิ่น (`.android-sdk/`, API 37 + Build Tools 36/37) และเซ็น Release APK:**
  - สร้างไฟล์ `Dungeon-Pixel-Ston-v4.0.4.apk` (~29.7 MB) ผ่าน `zipalign -c -P 16 4` และ `apksigner verify` (v1/v2/v3) พร้อมกัน `.android-sdk/`, `.jdk/`, `*.apk`, `*.apk.idsig`, `*.keystore` ใน `.gitignore`
- **โหมดมือถือ (`SPDSettings.mobileMode()` + `mobileSafeMargin()`):**
  - เปิดอัตโนมัติบน Android (สลับเปิด/ปิดได้ใน `WndSettings` และ `WndGame` พร้อมสไลเดอร์ปรับระยะหลบขอบจอ `0–3`)
  - แก้ `AndroidPlatformSupport.java` รองรับ `WindowInsets.Type.systemBars() | displayCutout()` & `WindowInsetsController` บน Android 11–16 และย้าย `updateSystemUI()` หลัง `initialize()` ใน `AndroidLauncher.java` (แก้บั๊กเด้งตอนเปิดแอป)
  - ปรับเลย์เอาต์มือถือใน `TitleScene`, `HeroSelectScene`, `GameScene`, `PixelScene`
  - **หน้าจอมือถือ 3 แบบตามรูปตัวอย่าง:** กระเป๋าเป้ 4 คอลัมน์ช่องใหญ่ (`WndBag.java`), ร้านค้ากริด 4 คอลัมน์ (`WndTownShop.java`), แถบเล่นมือถือ 2 ชั้น (`Toolbar.java`: แถวบน รอ/สำรวจ + คัมภีร์หรือภาชนะวิญญาณ/กระเป๋า, แถวล่าง Quickslot ใหญ่ 5 ช่อง `[1..5]`)
- **แก้ข้อความภาษาไทยโดดขึ้นลง/ตัดบรรทัดผิดพลาด:**
  - `RenderedText.java`: ใช้ `font.getCapHeight()` คงที่แทน `glyphs.height` เพื่อไม่ให้คำที่มีสระบน/วรรณยุกต์โดดขึ้นลง
  - `RenderedTextBlock.java`: รองรับ `Languages.THAI` ในการตัดบรรทัดทีละคำ และเปิด `renderOverlapping` สำหรับภาษาไทย
  - `AndroidPlatformSupport.java` & `DesktopPlatformSupport.java`: ใช้ฟอนต์ `Sarabun` ชุดเดียวกันทั้งไทย+อังกฤษ+ตัวเลขเมื่อเปิดภาษาไทย

---

## 9. ปลดล็อกทุกตัวละคร, แทนที่ระบบสกิลเดิมด้วยระบบแกน และผังสกิลกดใช้ 3 สายของจอมเวท

### 9.1 ปลดล็อกตัวละครทุกคลาสทันทีตั้งแต่เริ่มเกม
- **`HeroClass.java`:** ปรับ `isUnlocked()` ให้คืนค่า `true` ทุกคลาส (ทั้ง 7 คลาส: นักรบ, จอมเวท, โจร, นักล่า, นักดวล, นักบวช, คนเถื่อน) เล่นได้ทันทีทั้งบิลด์ Debug และ Release
- **`actors.properties` / `actors_th.properties`:** อัปเดตคำอธิบายคลาสจอมเวท นักบวช และข้อความสถานะปลดล็อกทั้งภาษาไทยและอังกฤษให้ตรงกับระบบใหม่

### 9.2 ถอดระบบ Talent แบบอัปเกรดเดิม และย้ายระบบแกน (Essence) มาแทนที่
- **`Hero.java` & `GameScene.java`:**
  - ปิดระบบแต้มพรสวรรค์เดิมทั้งหมด (`talentPointsAvailable()` คืน `0`, `upgradeTalent()` เป็น no-op)
  - ปรับแจ้งเตือนเมื่ออัปเลเวล: สายทั่วไปจะแจ้งเตือน + กระพริบไปที่แท็บแกนเมื่อปลดล็อกสล็อตแกนใหม่ (`Lv.5, 10, 15, 20, 25, 30`) ส่วนจอมเวทจะแจ้งเตือนเมื่อได้รับแต้มสกิลเวทใหม่หรือปลดล็อกขั้นใหม่
  - แก้บั๊ก `Hero.drRoll()` ที่เคยผูก `relicDef < 0` ผิดเงื่อนไขกับ `mageDef`
- **`WndHero.java` (เหลือ 3 แท็บ):** ถอดแท็บ Talent เดิมออกแล้วย้าย **แท็บแกน (Essences)** สำหรับสายทั่วไป และ **แท็บผังสกิลเวท 3 สาย** สำหรับจอมเวทมาไว้แทนที่ในแท็บที่ 2 (index `1`) พร้อมป้องกัน `lastIdx` เกินขอบเขตสำหรับเซฟเดิม
- **`WndHeroInfo.java` & `WndRanking.java`:** แทนที่หน้าพรีวิวและหน้าประวัติรอบเล่นจาก Talent เดิมเป็น **ระบบแกนมอนสเตอร์** (สายทั่วไป) และ **ผังสกิลเวท 3 สาย** (จอมเวท)
- **ปรับไอเทมที่เคยผูกกับ Talent เดิมให้รองรับระบบใหม่:**
  - `PotionOfDivineInspiration.java` + `HeroEssences.java`: จอมเวทได้รับ `+2 แต้มสกิลเวท`; สายทั่วไปได้รับ `+1 สล็อตแกนถาวร` (สูงสุด `+2` ช่อง, หากเต็มแล้วจะได้รับโล่ Barrier + Bless + Haste แทน)
  - `ScrollOfMetamorphosis.java`: จอมเวทใช้ **รีเซ็ตคืนแต้มสกิลเวททั้ง 3 สาย** เพื่อจัดสายใหม่; สายทั่วไปใช้ **สกัดแกนที่ดูดซับอยู่ 1 ชิ้นคืนเป็นผลึกฟรี**
  - `TownGuildMaster.java` & `TownEssenceAltar.java`: ปรับบทสนทนาจอมเวทให้สอดคล้องกับข้อจำกัดห้ามดูดซับแกนและระบบสกิลเวท 3 สายใหม่

### 9.3 ระบบจอมเวทใหม่: ผังสกิลกดใช้ 3 สาย × 4 ขั้น (รวม 12 สกิลกดใช้, อัปได้ Lv.1–3)
- จอมเวทยังคง **ไม่สามารถดูดซับแกนมอนสเตอร์ได้** แต่เปลี่ยนจากการปลดล็อก 7 วงแหวนอัตโนมัติ มาเป็น **ผังอัปเกรดสกิลกดใช้ 3 สาย** ใช้แต้มสกิลคล้ายระบบ Talent เดิม (เริ่ม Lv.1 มี 1 แต้ม + รับเพิ่ม 1 แต้มทุกเลเวลอัป, ปลดล็อกขั้น 1/2/3/4 ที่เลเวล `1 / 6 / 12 / 18`, อัปเกรดได้สูงสุด `Lv.3` ต่อสกิลเพื่อเพิ่มพลังและลดคูลดาวน์, พร้อมโบนัสติดตัว *Arcane Mastery* ตามแต้มที่อัปและลดคูลดาวน์ `-1 เทิร์น` เมื่อสังหารศัตรู)

| ขั้น (เลเวลปลดล็อก) | 🔥 สายเพลิง (`Pyromancy`) | ❄️ สายน้ำแข็ง-อัสนี (`Cryo-Storm`) | ✨ สายอาร์เคน-มิติ (`Arcane & Void`) |
| :--- | :--- | :--- | :--- |
| **ขั้น 1 (Lv.1)** | **ศรเพลิง (`Firebolt`)** — ยิงศรไฟติดเผาไหม้ (Lv.2+ ระเบิดรอบข้าง) | **หอกน้ำแข็ง (`Frost Shard`)** — ยิงหอกน้ำแข็งติด Chill (แช่แข็งที่ Lv.3 หรือเป้าหมายติด Chill) | **ศรเวททะลวง (`Arcane Bolt`)** — ยิงทะลุเกราะติด Vulnerable + ฟื้นชาร์จคทา |
| **ขั้น 2 (Lv.6)** | **คลื่นเพลิงผลาญ (`Flame Wave`)** — ไฟรอบตัว 3 ช่อง + ผลักกระเด็น (Lv.2+) / Cripple (Lv.3) | **พายุเยือกแข็ง (`Frost Nova`)** — แช่แข็งและหน่วงศัตรูรอบตัว 3 ช่อง | **เกราะมานาบริสุทธิ์ (`Mana Barrier`)** — สร้างโล่ Barrier + Bless + เติมชาร์จคทาทุกอัน |
| **ขั้น 3 (Lv.12)** | **เกราะวิหคเพลิง (`Phoenix Ward`)** — โล่ + เคลือบไฟ + ฮีล + ล้างดีบัฟ | **อัสนีบาตต่อเนื่อง (`Chain Lightning`)** — สายฟ้าชิ่ง 3/4/5 เป้าหมาย + โอกาสอัมพาต | **วาร์ปมิติพริบตา (`Phase Blink`)** — วาร์ประยะ 5/6/8 ช่อง + ล่องหน + เร่งความเร็ว |
| **ขั้น 4 (Lv.18)** | **อุกกาบาตทำลายล้าง (`Meteor Cataclysm`)** — โจมตีศัตรูที่เห็นทั้งหมด + เผา + Vulnerable + โล่ | **มหาพายุเหมันต์อัสนี (`Tempest Maelstrom`)** — พายุน้ำแข็งสายฟ้าทั้งฉาก + เร่งความเร็วตนเอง | **โอเวอร์ชาร์จมิติ (`Arcane Overcharge`)** — คลื่นอาร์เคนรอบตัว + เติมชาร์จคทา + Recharging/Adrenaline/MindVision |

- **ไฟล์ใหม่ & ไฟล์หลัก:** `MageArcaneSkills.java`, `MageGrimoire.java`, `ui/MageSkillPane.java`, `windows/WndMageSkill.java`
- **การตรวจ QA และแก้บั๊กก่อนบิลด์ (6 จุด):**
  - แก้จังหวะ `hero.busy()` และย้าย `finishCast()` เข้า callback `onImpact` ในเวทยิงเป้าหมาย (`Firebolt`, `Frost Shard`, `Arcane Bolt`)
  - แก้ `Phase Blink` ให้ใช้ `route.dist - 1` แทน `route.path.size() - 2` พร้อมเช็กขอบเขตแมป
  - เพิ่มเช็ก `m.isAlive()` ในลูปดาเมจ AoE ทุกสกิลเพื่อกันตีมอนสเตอร์ที่ตายจากเอฟเฟกต์ลูกโซ่
  - แก้การลากเลื่อนใน `MageSkillPane` ไม่ให้ลั่นเปิดหน้าต่างสกิล (`ScrollPane.onClick`)
  - แก้ปุ่มร่ายเวทใน `WndHero` ให้ซ่อนหน้าต่างก่อนเปิดเมนูเล็งเป้า และแก้ `ScrollOfMetamorphosis` ใช้ `collect()` แทน `doPickUp()` เพื่อไม่ให้เสีย 2 เทิร์น

---

## สรุป Commits & การตรวจสอบ

| รายการ | รายละเอียด |
| :--- | :--- |
| Commit 1 | `f91406496` — ตรวจสอบไฟล์เกมและแก้บั๊กทั้งหมด |
| Commit 2 | `4433fbf69` — เฟส 5, แปลภาษาไทย 100%, ระบบสล็อตแกน `1 + เลเวล÷5`, บัฟแกนระดับสูง, แท่นสกัดแกน `500g`, ผลึกสกัดแกนพกพา, แท็บแกน `WndHero` และสารานุกรมแกน 26 ชนิด |
| Commit 3 | `a9b918a81` — มิติสุ่มป่าก็อบลิน/ปราสาทโลหิต, เมืองกลางแจ้ง Rafdonia, พ่อค้ากริด 4 คอลัมน์, จอมเวท 7 วงแหวนเวท (ห้ามดูดซับแกน), โหมดมือถือ 2 แถว + กระเป๋า 4 คอลัมน์ + แก้ข้อความภาษาไทยโดด |
| Commit 4 | ปลดล็อกตัวละครทุกคลาสทันที, ถอดระบบ Talent เดิมและย้ายระบบแกนมาแทนที่, ผังสกิลกดใช้ 3 สาย (12 สกิล Lv.1–3) สำหรับจอมเวท, ปรับไอเทม/UI/แปลภาษา และสรุปงานใน `SESSION_LOG.md` |
| Desktop Build | `.\gradlew.bat desktop:release --no-daemon` — ผ่าน (`BUILD SUCCESSFUL`) |
| Android Compile | `.\gradlew.bat android:compileReleaseJavaWithJavac --no-daemon` — ผ่าน (`BUILD SUCCESSFUL`) |
