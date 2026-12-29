# บันทึกการประชุมทีมออกแบบ 4 คน (6 รอบ): ชนิดของมอนสเตอร์ & ระบบแกน (Essences) — Dungeon Pixel Ston

> **รูปแบบ:** ประชุมทีม `game-design-council` จำนวน **6 รอบเต็ม**
> - **รอบที่ 1:** ผ่าตัดแผนที่ "ชนิดมอนสเตอร์ vs แกน" ในโค้ดจริง (มอนที่ใช้แกนซ้อนทับ & มอนที่ยังตกหล่น)
> - **รอบที่ 2:** จัดหมวดหมู่สายพันธุ์มอนสเตอร์ (Archetype / Taxonomy) & คัดเลือกตัวที่ควรมีแกนใหม่
> - **รอบที่ 3:** สมดุล Rank 9 → Rank 1, Pure Passive vs Active Skill & แก้ปัญหาสล็อตแข่งกันเอง
> - **รอบที่ 4:** ปรับสมดุล 7 ชุด Synergy & ไอเดีย **แกนกลายพันธุ์ (Variant / Elite Essence)**
> - **รอบที่ 5:** อัตราดรอป (Drop Rate), Hardcore Identification, เศรษฐกิจแกน & บทบาทของจอมเวท (Mage)
> - **รอบที่ 6:** กันความรก/Soft-lock, คำใบ้ทางสายตา (Visual Clue), UX และแผนพัฒนาแบบแบ่งเฟส
>
> **ผู้เข้าร่วม:**
> - **กานต์** (Game Designer) — ความสนุก อารมณ์การค้นพบ Risk–Reward และเอกลักษณ์เกม
> - **ต้น** (Level & System Designer) — โครงสร้างสายพันธุ์ อัตราดรอป สมดุลรางวัล และการเชื่อมต่อระบบ
> - **แพรว** (Technical Dev) — สถาปัตยกรรมโค้ดจริง (`EssenceType.java`, `EssenceSynergy.java`, `NewLabyrinthMobs.java`, `RiftMobs.java`)
> - **นัท** (Player Advocate / QA) — ความเข้าใจง่าย คำใบ้ทางสายตา ความยุติธรรม และการป้องกัน Soft-lock

---

## บริบทจริงของโปรเจกต์ (ก่อนเข้าประชุม)

ตรวจสอบจาก `EssenceType.java`, `EssenceSynergy.java`, `NewLabyrinthMobs.java`, `RiftMobs.java` แล้ว:
- **ปัจจุบันมี `34` แกน (`EssenceType`)** ตั้งแต่ Rank 9 (Sewers) ถึง Rank 1 (Yog-Dzewa) แบ่งเป็น:
  - **Pure Passive (6 ตัว):** `RAT`, `SNAKE`, `GNOLL`, `SLIME`, `BAT`, `SHAMAN`
  - **Passive + Active (28 ตัว):** ใช้ระบบ `SoulStrain` (`0–6`) และ `Combat-Only Cooldown`
- **มี `7` ชุด Synergy (`EssenceSynergy`):**
  - `TITAN_BLOODLINE` (6 ตัว), `SHADOW_STEP` (6 ตัว), `VENOM_LORD` (4 ตัว), `ARCANE_CONDUIT` (5 ตัว), `BLOOD_REAPER` (7 ตัว), `SOVEREIGN_DOMINION` (5 ตัว), `RIFT_CONQUEROR` (4 ตัว)
- **มอนสเตอร์ที่เพิ่งเพิ่มเข้ามา:**
  - `NewLabyrinthMobs` (5 ตัว): `MireBoar`, `BoneStalker`, `OrcBerserker`, `AshKnight`, `AbyssalExecutioner`
  - `RiftMobs` (8 ตัว): ป่าก็อบลิน (`GoblinRaider`, `GoblinTrapper`, `GoblinShaman`, `GoblinWarchief`) & ปราสาทโลหิต (`BloodBat`, `VampireKnight`, `CrimsonNoble`, `BloodLord`)
- **ปัญหาที่เจอในโค้ดจริง:**
  1. **มอนหลายตัวใช้แกน "ยืม/ซ้อนทับ" ตัวอื่น:** `DM200 → DM100`, `RipperDemon → BRUTE`, `Ghoul → NECROMANCER`, `Swarm → BAT`, `Wraith → NECROMANCER`, `Statue → GOLEM`, `Piranha → CRAB`, `YogFist → EVIL_EYE`, `GoblinRaider/Trapper → GNOLL`, `CrimsonNoble → SUCCUBUS`, `VampireKnight → NECROMANCER`, `BloodBat → BAT`
  2. **มอนบางตัวคืนค่า `null` (ไม่มีแกนดรอปเลย):** `Bee`, `DemonSpawner`, `RotHeart`, `RotLasher`, `CrystalGuardian`, `CrystalWisp`, `CrystalSpire`, `FungalCore`, `FungalSentry`, `FungalSpinner`, `GnollGuard`, `GnollGeomancer`, `GnollSapper`, `GnollExile`, `TormentedSpirit`
  3. **มอน Variant/Rare ยุบรวมเข้าแกนปกติ:** `Albino`, `CausticSlime`, `Bandit`, `ArmoredBrute`, `Senior`, `Acidic`, `SpectralNecromancer`, `GoldenMimic`, `CrystalMimic`, `EbonyMimic`, `PhantomPiranha`
  4. **อัตราดรอปใน `dropChanceFor()`:** มอนปกติ `5%`, Champion / Rift Boss / Quest Mini-boss / Mimic / Statue / YogFist `50%`, บอสหลัก `100%` — **แต่มอนใหม่ทั้ง 5 ตัว (`NewLabyrinthMobs`) ได้แค่ `5%` เหมือนมอนทั่วไป!**

---

## รอบที่ 1: ผ่าตัดแผนที่ "ชนิดมอนสเตอร์ vs แกน"

### ประเด็นที่ 1.1: ปัญหา "ฆ่ามอนคนละตัว แต่ได้แกนหน้าตาเดียวกัน"
- **กานต์:** ความรู้สึกที่เจ๋งที่สุดของเกมแนว *Surviving the Game as a Barbarian* คือ **"ล่าตัวประหลาด → ลุ้นแกนเฉพาะตัวของมัน!"** ตอนนี้ผู้เล่นอุตส่าห์สู้กับ `RipperDemon` ในชั้น 21+ แต่กลับได้แกน `Gnoll Brute` (Rank 6) หรือสู้กับ `Wraith` วิญญาณหลบหลีกสูงแต่ได้ `Necromancer` มันทำให้ความตื่นเต้นหายไปเยอะมาก!
- **ต้น:** จริงครับ! โดยเฉพาะจุดที่ "ข้ามแรงก์แบบน่าตกใจ":
  - `DM200` (ถ้ำลึก ชั้น 11–14) → ดรอป `DM100` (Rank 7)
  - `RipperDemon` (โถงปีศาจ ชั้น 21–24) → ดรอป `BRUTE` (Rank 6)
  - `YogFist` (มินิบอสไฟต์สุดท้าย!) → ดรอป `EVIL_EYE` (Rank 4)
  สามตัวนี้ **ควรมีแกนหรืออย่างน้อยไม่ควรดรอปแกนต่ำกว่าโซนตัวเอง** ครับ
- **แพรว:** ฝั่งโค้ดใน `EssenceType.fromMob()` มันเคยถูกเขียนไว้เป็น fallback เพื่อไม่ให้มอนตัวไหนได้ `null` แต่พอเรามี 34 แกนแล้ว บางตัวมันก็ยังตกค้างอยู่ใน fallback เก่า รวมถึง `NewLabyrinthMobs` ทั้ง 5 ตัวก็ลืมถูกเพิ่มเข้าเงื่อนไข `50%` (หรืออย่างน้อย `12–15%`) ใน `dropChanceFor()` ด้วย!
- **นัท:** ในมุมผู้เล่น นัทคิดว่าถ้าเรา **"เติมแกนเพิ่มแบบไม่มีลิมิต"** สุดท้ายจะกลายเป็นมี 60–70 แกนจนจำไม่ไหว สารานุกรม (`Essence Codex`) ยาวเหยียด และโอกาสออกแกนที่อยากได้จะเจือจางลงเรื่อยๆ! เราต้องแยกให้ชัดว่า **"ตัวไหนควรได้แกนใหม่จริงๆ"** และ **"ตัวไหนควรแค่ปรับ mapping / ให้โบนัสผลึกแทน"**

### ประเด็นที่ 1.2: มอนที่คืนค่า `null` ควรปล่อยไว้หรือจับคู่?
- **ต้น:** แบ่งเป็น 2 กลุ่มครับ:
  - **กลุ่มมอนซัมมอน/วัตถุ (Summon/Static):** `RotLasher`, `FungalSentry`, `CrystalSpire` — ปล่อยให้ `null` ได้ (หรือกันฟาร์มตาม `canDropModLoot` เพราะ `EXP == 0` อยู่แล้ว)
  - **กลุ่มมินิบอส/เควสต์โซนถ้ำ (Cave Quest):** `CrystalGuardian`, `GnollGeomancer`, `GnollGuard`, `GnollSapper`, `FungalCore`, `RotHeart`, `DemonSpawner` — ตัวพวกนี้เป็นมอนเด่น! อย่างน้อยควรมี mapping แกนที่ตรงธีม หรือเป็น **ตัวดรอปแกนระดับสูงของโซนนั้น**
- **แพรว:** ข้อควรระวังสำคัญ: พวก `RotHeart`, `DemonSpawner`, `Bee` ต้องเช็ก `EXP` และ `canDropModLoot()` เสมอ เพื่อไม่ให้เปิดช่องโหว่ฟาร์มแกนจากมอนที่เกิดซ้ำได้ครับ

---

## รอบที่ 2: จัดหมวดหมู่สายพันธุ์มอนสเตอร์ (Archetypes) & คัดเลือกแกนใหม่

### ประเด็นที่ 2.1: แบ่งมอนสเตอร์เป็น 6 ตระกูลใหญ่ (Monster Taxonomy)
- **กานต์:** ถ้าเราจะวางระบบให้ยั่งยืนและอ่านง่าย ขอจัดมอนสเตอร์ทั้งหมดในเกมเป็น **6 สายพันธุ์หลัก (Archetypes)** เพื่อให้ผู้เล่นมองมอนครั้งเดียวแล้ว *"เดาแนวโน้มของแกนได้"* แม้ยังไม่ Identify:
  1. **สัตว์ป่า / อสูรคลั่ง (Beast / Berserker):** `Rat`, `Snake`, `Crab`, `MireBoar`, `Gnoll`, `Brute`, `OrcBerserker`, `Piranha`, `Spider/Spinner`, `Scorpio`
  2. **อันเดด / วิญญาณ (Undead / Spectral):** `Skeleton`, `BoneStalker`, `Ghoul`, `Necromancer`, `Wraith`, `TormentedSpirit`, `Warlock`
  3. **จักรกล / ศิลา (Construct / Arcane-Mech):** `DM100`, `DM200`, `DM300`, `Golem`, `Statue`, `CrystalGuardian`, `CrystalWisp`
  4. **ปีศาจ / เวทมืด / โลหิต (Fiend / Blood / Void):** `Bat`, `BloodBat`, `VampireKnight`, `CrimsonNoble`, `BloodLord`, `Succubus`, `EvilEye`, `RipperDemon`, `AbyssalExecutioner`, `DemonSpawner`
  5. **นักรบ / เผ่าพันธุ์ / มนุษย์ (Humanoid / Tribal):** `Thief`, `Guard`, `Monk`, `GoblinRaider`, `GoblinTrapper`, `GoblinShaman`, `GoblinWarchief`, `AshKnight`, `Tengu`, `DwarfKing`
  6. **สไลม์ / พิษ / พืช / อเมซอน (Ooze / Venom / Flora):** `Slime`, `CausticSlime`, `Swarm`, `Goo`, `RotHeart`, `FungalCore`, `Yog`
- **ต้น:** ชอบการจัด 6 สายพันธุ์นี้มากครับ! มันช่วย **แมปกลับเข้าสู่ 7 Synergies ได้ทันที** โดยไม่ต้องเดาว่า *"ทำไมแกนนี้ถึงอยู่ในกลุ่มนี้"* และใช้แสดง **ไอคอน/แท็กสายพันธุ์** ใน `Essence Codex` ได้ด้วย!

### ประเด็นที่ 2.2: คัดเลือก "มอนชุดต่อไปที่ควรได้แกนใหม่จริงๆ" (ไม่ยัดมั่ว)
- **กานต์:** ถ้านัทเตือนไม่ให้แกนเฟ้อ งั้นคัดเอาเฉพาะ **ตัวที่โดดเด่นไม่ซ้ำใคร และเติมช่องโหว่ของโซน/Synergy** ขอเสนอแค่ **6 แกนใหม่ (จาก 34 → 40 แกน พอดีเลขสวย!)**:
  1. **`WRAITH` (Rank 7 — วิญญาณอาฆาต):** สายล่องหน/ทะลุเกราะ — *เติม `SHADOW_STEP`* (ให้โจร/สายหลบมีแกน Rank 7 ที่ไม่ซ้ำ `Thief`)
  2. **`DM200` (Rank 6 — จักรกลพิษ):** สายเกราะ+แก๊สพิษ — *เติม `VENOM_LORD`* (ที่ตอนนี้มีแค่ 4 ตัว!) และแก้ปัญหา DM200 ดรอป DM100
  3. **`PIRANHA` (Rank 6 — ปิรันย่านักล่า):** สายโบนัสในน้ำ + ล่าเลือดออก — *เติมความสนุกให้ชั้นที่มีห้องบ่อน้ำ* (ตอนนี้ปิรันย่าดรอปปู!)
  4. **`RIPPER_DEMON` (Rank 4 — ปีศาจกระชากวิญญาณ):** สายกระโดดฉีกเกราะ/เลือดออก — *เติมโซนชั้น 21–24* และแก้ปัญหา RipperDemon ดรอป `BRUTE`
  5. **`GHOUL` (Rank 5 — ผีดิบเกาะกลุ่ม):** สายตายแล้วฟื้นพลัง (Revive/Grit) — แก้ปัญหา Ghoul ดรอป `NECROMANCER`
  6. **`CRIMSON_NOBLE` หรือ `GOBLIN_TRAPPER` (Rank 5/7 — Rift):** แยกตัวตนให้มอน Rift ปราสาทโลหิต/ป่าก็อบลิน ไม่ให้ไปทับ `SUCCUBUS`/`GNOLL`
- **ต้น:** ขอโหวต **`DM200`**, **`RIPPER_DEMON`**, **`WRAITH`**, และ **`GHOUL`** เป็น **Tier A (ต้องมี!)** เพราะแก้จุดที่คนเห็นแล้วขัดใจสุดในเกม! ส่วน **`GOBLIN_TRAPPER`** เชื่อมกับดันเจี้ยนกับดัก (`TRAP_GAUNTLET`) ได้ดีมาก (เช่น Passive มองเห็นกับดักง่ายขึ้น!)
- **แพรว:** เห็นด้วยกับเลข **38–40 แกน** ครับ! เพิ่มทีละ 4–6 ตัวกำลังดี ไม่ทำลายสมดุลการสุ่มของ `randomForDepth()` และทำต่อยอดใน `EssenceType.java` + `EssenceSynergy.java` ได้เลยไม่ต้องรื้อโครงสร้าง
- **นัท:** เยี่ยมค่ะ! **ตัดทิ้ง** พวก `RotLasher`, `FungalSentry`, `CrystalSpire`, `Bee` (ไม่ทำแกนเพิ่ม) เพื่อไม่ให้คลังรก และเน้นย้ำว่า **`YogFist`** อย่างน้อยควรดรอปแกน `Rank 2–3` หรือ `EssenceExtractor` + ทองแทนการดรอป `EVIL_EYE` ธรรมดา!

---

## รอบที่ 3: สมดุล Rank 9 → Rank 1, Pure Passive vs Active Skill & ปัญหาสล็อตแข่งกันเอง

### ประเด็นที่ 3.1: แกนระดับต่ำ (Rank 9–8) มีที่ยืนในช่วงกลาง-ท้ายเกมไหม?
- **นัท:** ตอนนี้สล็อตแกนมี `1 + เลเวล ÷ 5` (Lv.30 = 7 ช่อง) พอผู้เล่นลงไปถึงชั้น 15+ แกน Rank 9 อย่าง `RAT`, `SNAKE`, `GNOLL` จะโดนถอดทิ้งหมดเพราะสเตตัสมันเล็กมาก แถมต้องจ่าย `500 ทอง` ที่แท่นสกัดแกนอีก!
- **กานต์:** ต้องยอมรับว่าในเกมแนว RPG **แกนเริ่มต้นควรถูกอัปเกรดออก** เป็นเรื่องปกติ — *แต่* มันต้องมีคุณค่า **2 ทาง**:
  1. **ตัวเปิดคอมโบ Synergy ราคาถูก:** เช่น `RAT`/`SNAKE` ช่วยเปิด `SHADOW_STEP` ตั้งแต่ต้นเกม แล้วค่อยเปลี่ยนเป็น `WRAITH`/`TENGU` ทีหลัง
  2. **Pure Passive ที่ "ไม่กิน SoulStrain":** ข้อดีลับๆ ของแกนที่ไม่มี Active (`RAT`, `SNAKE`, `GNOLL`, `SLIME`, `BAT`, `SHAMAN`) คือมัน **ฟรีสเตตัส + เอฟเฟกต์ติดตัว** โดยไม่ไปดัน `SoulStrain` เพิ่ม!
- **ต้น:** เสนอแนวคิดเพิ่มเติมให้แกน Rank 9–8 มีประโยชน์ตอนท้ายเกมแบบไม่พังสมดุล: **ถ้าระบบหลอม/ย่อยแกน (Essence Salvage)** ถูกเพิ่มในอนาคต (ไม่เพิ่มสกุลเงินใหม่! ย่อยเป็น **ทอง** หรือ **ชาร์จคืนแท่นสกัดแกนลดราคา**) ผู้เล่นจะไม่รู้สึกเสียดายเวลาเก็บแกนเล็กๆ!
- **แพรว:** ฝั่งโค้ดตอนนี้ทำแค่ **ปรับราคาสกัดคืนตามแรงก์ (`extractCostForRank`)** ใน `TownEssenceAltar.java` จะดีมากครับ! เช่น:
  - Rank 9–8: **`200 ทอง`** (ถอดเปลี่ยนช่วงต้นเกมได้ ไม่ต้องกัดฟันจ่าย 500!)
  - Rank 7–5: **`350 ทอง`**
  - Rank 4–1: **`500 ทอง`** (ราคาเดิม)
- **นัท:** กรี๊ดดด! แค่นี้ก็ช่วยให้ผู้เล่นกล้าลองจัดคอมโบแกนช่วงต้น-กลางเกมมากขึ้น 10 เท่าแล้วค่ะ! ไม่ติดแหง็กกับแกนแรกๆ จนจบเกม

### ประเด็นที่ 3.2: คุมสมดุล "Pure Passive vs Active Skill"
- **ต้น:** ตอนนี้เรามี 6 ตัวเป็น Pure Passive (`RAT`, `SNAKE`, `GNOLL`, `SLIME`, `BAT`, `SHAMAN`) ส่วนอีก 28 ตัวมี Active หมด — ข้อควรระวังคือถ้าเพิ่มแกนใหม่ 4–6 ตัว **อย่าให้ทุกตัวเป็น Active หมด** เพราะจะเกิดอาการ "สกิลล้นแถบ" และกดใช้ไม่ทันติด `SoulStrain`!
- **กานต์:** เห็นด้วย! ในกลุ่มแกนใหม่ที่เสนอมา:
  - **Pure Passive:** `PIRANHA` (นักล่าสายน้ำ), `GHOUL` (คืนชีพ/อึดตายยาก — แทบจะเป็น Passive สุดเท่ที่ไม่ต้องกด!)
  - **Active Skill:** `WRAITH` (*Phase Shift*: ทะลุศัตรู/หลบ), `DM200` (*Toxic Vent*: ปล่อยเมฆแก๊สพิษ 3×3), `RIPPER_DEMON` (*Frenzy Leap*: กระโดดใส่ศัตรู+เลือดออก), `GOBLIN_TRAPPER` (*Snare Trap*: วางกับดักตรึงขา)

---

## รอบที่ 4: ปรับสมดุล 7 ชุด Synergy & ไอเดียแกนกลายพันธุ์ (Variant Essence)

### ประเด็นที่ 4.1: ผ่าตัดความไม่สมดุลของจำนวนสมาชิกใน `EssenceSynergy.java`
- **ต้น:** ดูตัวเลขสมาชิกในโค้ดจริงตอนนี้:
  - `BLOOD_REAPER`: **7 ตัว** (หาง่ายมาก!)
  - `TITAN_BLOODLINE`: **6 ตัว**
  - `SHADOW_STEP`: **6 ตัว**
  - `ARCANE_CONDUIT`: **5 ตัว**
  - `SOVEREIGN_DOMINION`: **5 ตัว** (แต่เป็นบอสหลักล้วนๆ ทั้ง 5 ตัว)
  - `VENOM_LORD`: **4 ตัว** (หายาก!)
  - `RIFT_CONQUEROR`: **4 ตัว** (หายาก!)
- **กานต์:** การเพิ่มแกนใหม่เข้ามาจะช่วยบาลานซ์เลขพอดีเป๊ะเลย!
  - เติม `DM200` เข้า **`VENOM_LORD`** (`4 → 5`)
  - เติม `WRAITH` เข้า **`SHADOW_STEP`** (`6 → 7`) หรือตั้งโควตาให้ใกล้กัน
  - เติม `GHOUL` เข้า **`BLOOD_REAPER`** (หรือย้าย `GNOLL` จาก `BLOOD_REAPER` ออกไป เพื่อความตรงธีมอันเดด/โลหิต!)
  - เติม `RIPPER_DEMON` เข้า **`BLOOD_REAPER` / `RIFT_CONQUEROR`** (`4 → 5`)
  - เติม `GOBLIN_TRAPPER` เข้า **`RIFT_CONQUEROR`** (`4 → 5/6`) หรือ **`SHADOW_STEP`**
- **นัท:** จริงค่ะ! `GNOLL` ไปอยู่ใน `BLOOD_REAPER` ทั้งที่มันเป็นสัตว์ป่า/นักล่ามันแอบงงนิดๆ — แต่ถ้าจะย้ายต้องเช็กไม่ให้คนเล่นเซฟเก่าเสียคอมโบกะทันหัน หรือระบุในแพตช์โน้ตชัดเจน

### ประเด็นที่ 4.2: แกนกลายพันธุ์ / ผลึกพรีเมียม (`Variant / Refined Essence`)
- **กานต์:** ตอนนี้มอน Variant อย่าง **`Golden Mimic`, `Crystal Mimic`, `Ebony Mimic`, `Albino`, `Acidic`, `Phantom Piranha`, `Armored Brute`, `Senior`, `Spectral Necromancer`, `Champion`** ดรอปแกนหน้าตาเหมือนตัวธรรมดาเป๊ะเลย! ถ้าทำให้แกนพวกนี้มีโอกาส **"เจือปนประกาย (Refined / Elite)"** (เช่น `+20% สเตตัส Passive` หรือ `สีประกายพิเศษหลังระบุตัวตน`, ไม่ต้องสร้าง Enum ใหม่เพิ่มให้รก!) จะทำให้การเจอตัวแรร์ **ใจเต้นแรงขึ้นมาก!**
- **แพรว:** ออกแบบฝั่งโค้ดง่ายและสะอาดสุดๆ ครับ! ใน `MonsterEssence.java` แค่เพิ่ม `boolean eliteVariant` (บันทึกลง Bundle):
  - ตอนมอนตาย ถ้าเป็น `Champion` / `Albino` / `Acidic` / `GoldenMimic` / `CrystalMimic` / `EbonyMimic` / `ArmoredBrute` / `Senior` / `SpectralNecromancer` / `PhantomPiranha` มีโอกาส **30–50%** (หรือ 100% สำหรับ rare variant) ที่ผลึกจะติดสถานะ `eliteVariant = true`
  - **ภายใต้ Hardcore Identification:** ก่อนระบุตัวตนจะยังเห็นเป็น `"แกนมอนสเตอร์ปริศนา"` เหมือนเดิม แต่พอ Identify ปุ๊บจะขึ้นชื่อ **`★ เอสเซนส์... (ระดับยอดเยี่ยม)`** พร้อมโบนัสสเตตัส `+20%` (หรือ `-10%` Combat CD!)
  - **ข้อจำกัดกันโกง:** ไม่ซ้อนทับกับแกนชนิดเดียวกัน และ **ไม่เพิ่มสกุลเงินใหม่** ขายได้ราคาสูงขึ้น `+50%` (ดีสำหรับจอมเวทด้วย!)
- **ต้น:** ชอบไอเดียนี้มากครับ! มันเพิ่มมิติ "ล่าของเทพ" (Chase Loot) โดยไม่เพิ่มความยาวของ `Essence Codex` เลยแม้แต่บรรทัดเดียว!

---

## รอบที่ 5: อัตราดรอป, Hardcore Identification, เศรษฐกิจ & บทบาทของจอมเวท (Mage)

### ประเด็นที่ 5.1: แก้จุดอ่อนอัตราดรอปใน `EssenceType.dropChanceFor()`
- **แพรว:** ตรวจสอบล่าสุดเจอเรื่องใหญ่ 1 จุด:
  - มอนใหม่ทั้ง 5 ตัวใน `NewLabyrinthMobs` (`MireBoar`, `BoneStalker`, `OrcBerserker`, `AshKnight`, `AbyssalExecutioner`) **ดรอปแค่ `5%` เหมือนหนู/งูธรรมดา!** ผู้เล่นบางคนลงจนจบเกมอาจไม่เคยเห็นแกนใหม่พวกนี้เลยด้วยซ้ำ!
- **ต้น:** เสนอปรับตาราง `dropChanceFor()` ให้ยุติธรรมและน่าตื่นเต้นขึ้น:
  - มอนทั่วไป: `5%` → **`6%`** (เพิ่มนิดเดียวพอไม่ท่วม)
  - **`NewLabyrinthMobs` (5 ตัวประจำโซน):** `5%` → **`15%`** (ตัวแรร์ประจำชั้น ควรเห็นได้จริงใน 1 รอบเล่น!)
  - **Variant / Rare Mobs** (`Albino`, `Acidic`, `ArmoredBrute`, `Senior`, `Bandit`, `SpectralNecromancer`, `PhantomPiranha`): `5%` → **`35%`** (พร้อมลุ้น `eliteVariant`)
  - **Champion / Rift Boss / Mimic / Statue / Quest Mini-boss / YogFist:** คงไว้ที่ **`50%`** (แต่ `Golden/Crystal/Ebony Mimic` ดันเป็น **`75%`**)
  - **บอสหลัก (5 ตัว):** คงไว้ที่ **`100%`**
- **นัท:** ตัวเลขนี้ลงตัวมากค่ะ! ไม่เฟ้อจนต้องแบกผลึก 20 ชิ้น แต่ก็ไม่แรร์จนเล่น 3 รอบแล้วยังไม่เคยได้ลองใช้แกนใหม่

### ประเด็นที่ 5.2: เศรษฐกิจของแกนที่ยังไม่ Identify & ความคุ้มค่าของ "จอมเวท (Mage)"
- **นัท:** ตอนนี้จอมเวทดูดซับแกนไม่ได้ เก็บผลึกได้แค่ขาย (`40 ทอง` ถ้ายอมขายแบบไม่ประเมิน หรือต้องจ่าย `Scroll of Identify` เพื่อขายแพงขึ้น) — คำถามคือ **คุ้มไหมที่จอมเวทจะเสียคัมภีร์ระบุเพื่อขายแกน?**
- **กานต์:** ถ้าเป็นจอมเวท ควรให้ **`TownEssenceAltar` (แท่นสกัดแกน)** หรือ **`TownShopkeeper`** มีตัวเลือก **"ประเมินมูลค่าแกน (สำหรับขาย)"** หรือให้จอมเวท **ใช้ `Soul Energy` ของผลึกแกนเติมชาร์จคทา / ลดคูลดาวน์สกิลเวท 1 ครั้ง** ได้ไหม?
- **ต้น:** แยกให้ชัดครับเพื่อไม่ให้เสียเอกลักษณ์ *"จอมเวทห้ามดูดซับแกน"*:
  - **ทางเลือก A (ปลอดภัย & ไม่พังสมดุล):** จอมเวทสามารถ **สลายผลึกแกนเป็นชาร์จคทา (`Recharging`)** หรือ **ขายแบบไม่ระบุได้ราคาโบนัส +50% (`60 ทอง`)** เมื่อ Rank ลึกขึ้น (หรือขายที่แท่นสกัดแกน) — ทำให้ทุกผลึกที่จอมเวทดรอปมีความหมายทันที!
  - **ทางเลือก B:** ถ้าเป็น `eliteVariant` ที่จอมเวทดรอปมา ขายได้ **`120 ทอง`** แม้ยังไม่ Identify (หรือมีออร่าบอกให้รู้ว่าขายแพง)
- **แพรว:** เลือกทางเลือก **A (`ขายแกน` + `เติมชาร์จคทาฉุกเฉิน` จากผลึกแบบใช้แล้วหมดไป)** ปลอดภัยสุดครับ ไม่แตะระบบสล็อตแกนของจอมเวทเลย และเขียนเพิ่มไม่เกิน 20 บรรทัดใน `MonsterEssence.java`

---

## รอบที่ 6: ป้องกัน Soft-lock / ความรกของคลัง, Visual Clue & แผนพัฒนา

### ประเด็นที่ 6.1: กันความรกของคลัง (Inventory Bloat) & Hardcore Fairness
- **นัท:** ถ้าเราปรับอัตราดรอปของ `NewLabyrinthMobs` เป็น 15% และ `Variant` เป็น 35% บวกกับ `eliteVariant`:
  1. **กระเป๋าเต็ม:** ผลึกแกนดรอปตกพื้นได้อยู่แล้ว (ไม่หาย) แต่ต้องแน่ใจว่าไม่มีการบังคับยัดเข้ากระเป๋าจน `NullPointer` หรือทับช่องทางออก
  2. **เสี่ยงกลืนกินแกน `???`:** ระบบ `Soul Rejection` (`-15% Max HP` จนฆ่า 3 ตัว + `Weakness/Vulnerable 8t`) ยังโหดและยุติธรรมดี — **แต่ต้องมีหน้าต่างยืนยันก่อนเสมอ** และห้ามหัก HP จนตายคาที่ (`hp > drop` เหลืออย่างน้อย `1 HP`)
  3. **การถอดแกน:** ป้องกันผู้เล่นติดกับแกน Rank 9 ด้วยการ **ปรับราคาสกัดแกนตามแรงก์ (`200 / 350 / 500 ทอง`)** ที่แท่นสกัดแกน

### ประเด็นที่ 6.2: คำใบ้ทางสายตา (Visual Clue) บนมอนสเตอร์ & ผลึกแกน
- **กานต์:** ผู้เล่นควร **"เห็นแล้วรู้เรื่องทันทีโดยไม่ต้องเปิดคู่มือ"**:
  - บน **มอน `NewLabyrinthMobs` / `Variant`**: มีไอคอนสถานะหรือประกายอนุภาคเล็กๆ บอกว่าเป็น *มอนมีแกนหายาก*
  - ใน **`Essence Codex` (สารานุกรมแกน)**: เพิ่มตัวกรอง/ป้าย **6 สายพันธุ์มอนสเตอร์** และแยกสัญลักษณ์ **`[Passive ล้วน]` vs `[Active กดใช้]`** ชัดเจน
  - สำหรับ **ผลึก `eliteVariant`**: เมื่อ Identify แล้วมีขอบ/ดาว **`★`** สีทองหรือสีม่วงอำพันแยกจากผลึกปกติ

### ประเด็นที่ 6.3: แผนพัฒนาแบบแบ่งเฟส (Impact vs Effort)
- **แพรว:** สรุปแผนลงโค้ดเป็น 3 เฟสที่ไม่เสี่ยงพังเซฟเดิม:
  - **Phase 1 (Quick Win — ปรับสมดุลทันที, ความเสี่ยงต่ำมาก):**
    1. แก้อัตราดรอปใน `EssenceType.dropChanceFor()`: `NewLabyrinthMobs` (`5% → 15%`), `Variant/Rare` (`5% → 35%`), `Golden/Crystal/Ebony Mimic` (`50% → 75%`), มอนทั่วไป (`5% → 6%`)
    2. ปรับราคาสกัดแกนตามแรงก์ใน `TownEssenceAltar.java` (`Rank 9–8 = 200g`, `Rank 7–5 = 350g`, `Rank 4–1 = 500g`)
    3. เพิ่มตัวเลือกสำหรับ **จอมเวท (Mage)**: สลายผลึกแกนเพื่อเติมชาร์จคทา (ใช้แล้วหมด) หรือขายไม่ระบุราคาโบนัสตามความลึก
  - **Phase 2 (Depth — เติมแกนใหม่ 4–6 ตัวที่ขาดตัวตน & ปรับ Synergy):**
    1. เพิ่ม **4 แกนหลักที่ขัดใจสุดก่อน:** `WRAITH` (Active, Rank 7), `DM200` (Active, Rank 6), `GHOUL` (Pure Passive, Rank 5), `RIPPER_DEMON` (Active, Rank 4) — และเลือกเสริม `PIRANHA` (Pure Passive, Rank 6) / `GOBLIN_TRAPPER` (Active, Rank 7 — เชื่อมดันเจี้ยนกับดัก!)
    2. อัปเดต `EssenceType.fromMob()`, `randomForDepth()`, และ `EssenceSynergy.java` (ดัน `VENOM_LORD` และ `RIFT_CONQUEROR` จาก 4 → 5–6 ตัว)
    3. เพิ่มป้ายสายพันธุ์ 6 กลุ่ม & ป้าย `[Passive]/[Active]` ใน `Essence Codex`
  - **Phase 3 (Signature — ระบบแกนกลายพันธุ์ `eliteVariant`):**
    1. เพิ่มฟิลด์ `boolean eliteVariant` ใน `MonsterEssence.java` (เซฟลง Bundle, รองรับเซฟเก่าอัตโนมัติ)
    2. มอน `Champion` และ `Rare Variant` มีโอกาสดรอป **`★ แกนระดับยอดเยี่ยม`** (`+20%` โบนัสสเตตัส Passive หรือ `-10%` Combat CD, ขายได้แพงขึ้น `+50%`)
    3. เพิ่มประกาย/สัญลักษณ์ `★` ในหน้าต่างแกนและกระเป๋าหลัง Identify

---

## Executive Summary

### 1. ตารางสรุปฟีเจอร์ / เงื่อนไข / รางวัล

| หัวข้อ | ระบบ / ไฟล์หลัก | รายละเอียด / กติกา | ผลลัพธ์ต่อผู้เล่น |
| :--- | :--- | :--- | :--- |
| **ปรับอัตราดรอปตามระดับมอน** | `EssenceType.java` | มอนทั่วไป `6%`, `NewLabyrinthMobs` `15%`, Variant `35%`, Rare Mimic `75%`, Champion/Boss คงเดิม | เห็นแกนมอนใหม่และมอนหายากได้จริงใน 1 รอบเล่น |
| **ราคาสกัดแกนตามแรงก์** | `TownEssenceAltar.java` | Rank 9–8 = `200g`, Rank 7–5 = `350g`, Rank 4–1 = `500g` | กล้าลองจัดคอมโบแกนช่วงต้นเกม ไม่ติดแหง็ก |
| **แกนใหม่ 4–6 ตัว (รวม 38–40)** | `EssenceType.java` + `EssenceSynergy.java` | `WRAITH`, `DM200`, `GHOUL`, `RIPPER_DEMON` (+ `PIRANHA`, `GOBLIN_TRAPPER`) | แก้ปัญหา DM200/RipperDemon/Ghoul/Wraith ดรอปแกนซ้อนทับ & เติม `VENOM_LORD`/`RIFT_CONQUEROR` |
| **6 สายพันธุ์มอนสเตอร์** | `Essence Codex` (`SoulVessel.java`) | จัดหมวด Beast, Undead, Construct, Fiend/Blood, Humanoid, Ooze/Flora + ป้าย Passive/Active | อ่านง่าย เดาแนวโน้มแกนได้ทันที |
| **แกนกลายพันธุ์ (`eliteVariant`)** | `MonsterEssence.java` | มอน Champion/Rare Variant ดรอปแกน `★` (`+20%` สเตตัส Passive, ขายแพง `+50%`) | สร้าง Chase Loot โดยไม่ทำให้ Codex บวม |
| **ทางเลือกสำหรับจอมเวท (Mage)** | `MonsterEssence.java` | สลายผลึกแกนเป็นชาร์จคทา (ใช้แล้วหมด) หรือขายแบบไม่ระบุราคาดีขึ้น | จอมเวทไม่รู้สึกเสียเปล่าเวลาได้ผลึกแกน |

### 2. รายการตรวจสอบหลักการออกแบบ & ป้องกัน Soft-lock
- [x] **ไม่บล็อกทางหลัก:** การล่าแกนมอนหายาก/Variant และ `eliteVariant` เป็นรางวัลเสริมทั้งหมด
- [x] **มีคำใบ้ทางสายตา (Visual Clue):** ป้าย 6 สายพันธุ์, ป้าย Passive/Active, ดาว `★` สำหรับ `eliteVariant` (หลัง Identify)
- [x] **ยืนยันก่อนเสี่ยง:** หน้าต่างยืนยันก่อนกลืนกินแกนไม่ระบุตัวตน (`???`), `Soul Rejection` ไม่หัก HP จนตายคาที่
- [x] **ไม่เพิ่มสกุลเงินใหม่:** ใช้ทอง, ชาร์จคทา, `SoulStrain`, และระบบผลึกแกนเดิมทั้งหมด
- [x] **ป้องกัน Soft-lock / กันฟาร์ม:**
  - ไม่สร้างแกนให้มอนซัมมอน/วัตถุ (`RotLasher`, `FungalSentry`, `CrystalSpire`, `Bee`)
  - ผลึกแกนตกพื้นได้ปกติเมื่อกระเป๋าเต็ม
  - `eliteVariant` ใช้ค่า default `false` ในเซฟเก่า ไม่ทำลายไฟล์เซฟ

### 3. แผนพัฒนาแบบแบ่งเฟส (Impact vs Effort)

| เฟส | รายการ | Effort | Impact |
| :--- | :--- | :--- | :--- |
| **Phase 1 (Quick Win)** | ปรับ `dropChanceFor()` (`NewLabyrinthMobs 15%`, `Variant 35%`, `Rare Mimic 75%`), ราคาสกัดแกนตามแรงก์ (`200/350/500g`), และจอมเวทสลายแกนเติมชาร์จคทา | ต่ำ | สูงมาก |
| **Phase 2 (Depth)** | เพิ่ม 4–6 แกนใหม่ (`WRAITH`, `DM200`, `GHOUL`, `RIPPER_DEMON`, `PIRANHA`, `GOBLIN_TRAPPER`), บาลานซ์ `VENOM_LORD`/`RIFT_CONQUEROR`, ป้าย 6 สายพันธุ์ใน Codex | กลาง | สูงมาก |
| **Phase 3 (Signature)** | ระบบ `eliteVariant` (`★ แกนระดับยอดเยี่ยม` `+20%` Passive / ขาย `+50%`) พร้อมเอฟเฟกต์และแสดงผลหลัง Identify | กลาง | สูง |
