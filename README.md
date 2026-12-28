# Dungeon-pixel-ston-

ม็อด **Shattered Pixel Dungeon** (`v4.0.4`) ที่ได้แรงบันดาลใจจากการ์ตูน/นิยายเรื่อง **เอาชีวิตรอดฉบับคนเถื่อน (*Surviving the Game as a Barbarian*)** เพิ่มเมืองศูนย์กลาง คลาส **Barbarian** ระบบดูดซับ **Monster Essence** ระบบ **Numbered Items** และ **Dimensional Rifts** พร้อมระบบวนรอบเขาวงกต

- **ภาษา / เฟรมเวิร์ก:** Java 11 · libGDX `1.14.2` · Gradle `9.9.4` (รองรับ Desktop / Android APK พร้อม **โหมดมือถือ (Mobile Mode)** / iOS)
- **ภาษาในเกม:** รองรับ **ภาษาไทย 100% ทั้งเกม** เป็นค่าเริ่มต้น (พร้อมฟอนต์ไทย `Sarabun` และระบบตัดคำไทยอัตโนมัติ — สลับภาษาไทย/อังกฤษได้ตลอดเวลาใน Settings)
- **Repository:** https://github.com/Tomjati123/Dungeon-pixel-ston-

---

## สารบัญฟีเจอร์ทั้งหมด

1. [เฟส 1: เมืองเริ่มต้น Rafdonia (Town Hub)](#เฟส-1-เมืองเริ่มต้น-rafdonia-town-hub)
2. [เฟส 2: ระบบเอสเซนส์ (Monster Essences)](#เฟส-2-ระบบเอสเซนส์-monster-essences)
3. [คลาสใหม่: Barbarian](#คลาสใหม่-barbarian)
4. [เฟส 3: ระบบนัมเบอร์ไอเทม (Numbered Items)](#เฟส-3-ระบบนัมเบอร์ไอเทม-numbered-items)
5. [เฟส 4: ระบบเขาวงกต & รอยแยกมิติ (Dimensional Rifts)](#เฟส-4-ระบบเขาวงกต--รอยแยกมิติ-dimensional-rifts)
6. [เฟส 5: Cycle Scaling, Essence Synergies & Explorers' Guild Progression](#เฟส-5-cycle-scaling-essence-synergies--explorers-guild-progression)
7. [วิธีคอมไพล์และรันตัวเกม (Desktop)](#วิธีคอมไพล์และรันตัวเกม-desktop)
8. [โครงสร้างไฟล์หลักที่เพิ่มเข้ามา](#โครงสร้างไฟล์หลักที่เพิ่มเข้ามา)
9. [เครดิตและสัญญาอนุญาต](#เครดิตและสัญญาอนุญาต)

---

## เฟส 1: เมืองเริ่มต้น Rafdonia (Town Hub — เมืองกลางแจ้ง)

เมื่อกด **New Game** ผู้เล่นจะเริ่มต้นที่เมือง **Rafdonia** (`depth = 0`, แสดงป้ายชั้นเป็น **`T`**) ขนาด `31×31` ในบรรยากาศ **เมืองกลางแจ้งสว่างเต็มแผนที่** (พื้นหญ้าเขียวขจี ถนนหินกรวดกลางแจ้ง ลำคลองสีฟ้าพร้อมสะพานไม้ สวนสาธารณะ ลานฝึกคนเถื่อน และละอองแสงแดด) ปลอดภัย 100% — ไม่มีมอนสเตอร์เกิดและค่าความหิวไม่ลดขณะอยู่ในเมือง

- **ใจกลางเมือง — จัตุรัสกลางเมือง & Labyrinth Gate:** ประตูทางเข้าเขาวงกตเปล่งแสงสีม่วงกลางลานจัตุรัส เหยียบเพื่อลงไป **ชั้น 1** และสามารถเดินกลับขึ้นบันไดจากชั้น 1 เพื่อกลับมาที่เมืองได้ตลอดเวลา *(หากถือ Amulet of Yendor กลับมาจะมีตัวเลือกว่าจะกลับเมืองหรือขึ้นชนะเกม)*
- **ทิศเหนือ — วิหารกิลด์นักสำรวจ (`TownGuildMaster`):**
  - รับเงินตั้งตัวมือใหม่ **`+150 Gold`** (ครั้งเดียว)
  - รับภารกิจ **Guild Bounty Board** และเลื่อน **Explorer Rank F → S**
  - เปิด **Guild Auction** ซื้อ/สุ่มล็อต **Numbered Items**
  - ลบ/ชำระล้าง **Essence** เพื่อเปิดสล็อต (`50 Gold`)
  - สั่ง **Reshape Labyrinth** เพื่อขึ้น **Labyrinth Cycle** ใหม่
- **ทิศตะวันตก — ตลาดกลางแจ้งราฟโดเนีย (`TownShopkeeper` + `WndTownShop`):**
  - ซุ้มตลาดกลางแจ้ง (ไม่มีของวางเกลื่อนพื้นเหมือนร้านในดันเจี้ยน) — **คุยกับพ่อค้าเพื่อเลือก "ซื้อสินค้า" หรือ "ขายของจากกระเป๋า"** (พร้อมเมนูซื้อคืนสินค้าที่เพิ่งขาย)
  - กด **ซื้อสินค้า** จะเด้งหน้าต่างรายการสินค้าแบบเลื่อนดูได้ (`WndTownShop`) แสดงไอคอน ชื่อสินค้า จำนวนคงเหลือ ราคาหลังหักส่วนลดแรงก์ และรายละเอียดก่อนยืนยันซื้อ (`Potion of Healing`, `Small Ration`, `Town Return Stone`, `Scroll of Identify / Remove Curse / Magic Mapping`, `Torch`, `Stone of Augmentation`, `Ankh`, `Essence Extractor` + สินค้าพิเศษตามแรงก์ E/D/B/A)
  - รับซื้อไอเทมที่ขนกลับมาจากเขาวงกต (ป้องกันการขาย Numbered Item ที่กำลัง Attune)
- **ทิศตะวันออก — โรงแปรธาตุ ลานฝากของ & แท่นสกัดแกน (`TownEssenceAltar`):**
  - มีหม้อปรุงยา (`Alchemy Pot`) ใช้งานได้จริง และลานวางเก็บของไว้ในเมืองแบบถาวร
  - **แท่นสกัดแกน (`Essence Extraction Altar`):** จ่าย **`500 Gold`** ต่อครั้งเพื่อถอดแกนที่ดูดซับแล้วกลับคืนเป็นผลึกเข้ากระเป๋าอย่างสมบูรณ์ (พร้อมขาย **ผลึกสกัดแกนพกพา** `550 Gold` และเปิดดู **สารานุกรมแกน 34 ชนิด** ได้)
- **ทิศใต้ — โรงเตี๊ยม "ที่พักคนเถื่อน" (`TownInnkeeper`):**
  - พักผ่อนฟื้น HP เต็ม ล้างสถานะผิดปกติ และอิ่มท้อง (**ฟรีครั้งแรก** / ครั้งต่อไป **`25 Gold`**)
  - ซื้อ `Rafdonia Return Stone` ได้ตลอดเวลา (`60 Gold`)

---

## เฟส 2: ระบบเอสเซนส์ (Monster Essences)

ศัตรูที่ถูกสังหารมีโอกาสตกผลึกเป็น **Monster Essence** เปล่งแสงตามสีระดับ (ขายพ่อค้าในเมืองได้ `40–600 Gold` ตาม Rank) หรือกด **`ABSORB`** เพื่อดูดซับสเตตัสและสกิลเข้าตัวแบบถาวร (ไม่สามารถกินชนิดซ้ำได้)

- **อัตราดรอป:**
  - มอนสเตอร์ธรรมดา: **`5%`**
  - แชมเปี้ยน / มินิบอส / Mimic / Statue: **`50%`**
  - บอสหลักประจำเขต (5 ตัว): **`100%`**
- **จำนวนสล็อตแกน (ไม่จำกัดแรงก์ & ไม่จำกัดจำนวนดรอป):**
  - สล็อตพื้นฐาน = **`1 + (เลเวล ÷ 5)`** *(Lv.1–4 = 1, Lv.5–9 = 2, Lv.10–14 = 3, ..., Lv.30 = 7)* บวกเพิ่มได้อีก `+1` จาก **Sovereign's Dominion Synergy** และ `+1` จาก **`No. 0109`** — ดูดซับแกนได้ทุกแรงก์โดยไม่มีเงื่อนไขแรงก์นักสำรวจ และแกนระดับสูง (**Rank 6 → Rank 1**) มีพลังสเตตัส/สกิลที่แข็งแกร่งขึ้นอย่างมาก
- **การถอดแกนคืนเป็นผลึก (Extraction):**
  - **จุดถอดแกนในเมือง (`TownEssenceAltar`):** อยู่ในโรงแปรธาตุทิศตะวันออก ใช้ **`500 Gold`** ต่อครั้งในการถอดแกนคืนเป็นผลึกเข้ากระเป๋า *(ต่างจากหัวหน้ากิลด์ที่ลบแกนทิ้งถาวรในราคา `50 Gold`)*
  - **ไอเทมถอดแกนพกพา (`EssenceExtractor` / ผลึกสกัดแกน):** ใช้งานได้ทุกที่แม้กลางเขาวงกต หาซื้อได้ที่ตลาดราฟโดเนียและแท่นสกัดแกน หรือดรอปโบนัส `35%` จากบอสหลักและหีบ North Vault ใน Rift
- **หน้าต่างดูแกน & สารานุกรม (Essence Viewer & Codex):**
  - เพิ่มแท็บที่ 4 (**แท็บแกน / Essences**) ในหน้าต่างสถานะฮีโร่ (`WndHero` มุมซ้ายบน) แสดงสล็อต โบนัสรวม คอมโบ และแตะดูรายละเอียดแกนแต่ละชิ้นได้ทันที
  - มี **สารานุกรมแกนทั้งหมด 26 ชนิด (`Essence Codex`)** เปิดดูได้จากทั้ง `WndHero`, `Soul Vessel` และแท่นสกัดแกน แสดงสเตตัส สกิล แหล่งดรอป และสถานะการดูดซับครบถ้วน
- **Soul Vessel (ภาชนะวิญญาณ):** ติดตัวผู้เล่นทุกคลาสใน Quickslot (แจกให้เซฟเดิมอัตโนมัติ) ใช้กดใช้ **Active Essence Skills**, ดูสรุปแกนที่ดูดซับ และเปิดคู่มือ Synergy / สารานุกรมแกน
- **ระบบ Hardcore Identification (ไม่ระบุตัวตนเริ่มต้น):** แกนมอนสเตอร์ทั้ง 34 ชนิด นัมเบอร์ไอเทม และอุปกรณ์ทุกชนิด **เริ่มต้นแบบไม่ระบุตัวตน** ต้องใช้ `Scroll of Identify` หรือ `Well of Awareness` เพื่อระบุ (สามารถเสี่ยงกลืน/เชื่อมพลังแบบไม่รู้ผลได้ โดยแกนปริศนาเสี่ยงติด **`Soul Rejection`** `-15% Max HP` จนฆ่าครบ 3 ตัว)
- **ระบบ Hardcore Skills:** คูลดาวน์สกิลแกนและเวทจอมเวทลด **เฉพาะตอนสู้จริง (`Combat-Only CD`: ตี -1 / โดนตี -1 / ฆ่า -2, ลงชั้นใหม่ -35%, กลับเมือง Rafdonia -100%)** พร้อมเกจ **`Soul Strain (0–6)`** ป้องกันการสแปมสกิล
- **จำนวนทั้งหมด:** **34 ชนิด** แบ่งเป็น **9 ระดับ (Rank 9 → Rank 1)** พร้อม **7 ชุด Synergy** (รวมชุด **`RIFT_CONQUEROR`**) และ **5 มอนสเตอร์ใหม่ประจำโซน 1–5** (`MireBoar`, `BoneStalker`, `OrcBerserker`, `AshKnight`, `AbyssalExecutioner`)

| Rank | รายชื่อ Essence | สกิลกดใช้ (Active Skill) |
| :---: | :--- | :--- |
| **9** | Rat, Sewer Snake, Gnoll Scout | Quick Step *(Snake)* |
| **8** | Sewer Crab, Caustic Slime, Crazy Thief | Carapace Guard *(Crab)*, Shadow Dash *(Thief)* |
| **7** | Skeleton, DM-100 Automaton, Necromancer, Prison Guard | Bone Shatter *(Skeleton)*, Iron Chains *(Guard)* |
| **6** | Vampire Bat, **Gnoll Brute**, Gnoll Shaman, Cave Spinner | **Behel-la! Warcry** *(Brute)* |
| **5** | Elemental, Dwarf Monk, Dwarf Warlock, **Dwarf Golem** | Elemental Nova *(Elemental)*, **Gigantification** *(Golem)* |
| **4** | Succubus, Evil Eye, Scorpio | Abyssal Blink *(Succubus)*, Disintegration Ray *(Evil Eye)* |
| **3** | Primordial Goo, Tengu Assassin | Caustic Surge *(Goo)*, Smoke Veil *(Tengu)* |
| **2** | DM-300 Titan, Dwarf King | Supercharge *(DM-300)*, Royal Decree *(Dwarf King)* |
| **1** | Yog-Dzewa Sovereign | Cataclysm *(Yog)* |

---

## คลาสใหม่: Barbarian

เพิ่มเป็น **คลาสที่ 7** (ปลดล็อกให้เลือกเล่นได้ทันที) พร้อมสไปรต์ใหม่ (`sprites/barbarian.png`) และภาพพื้นหลัง (`splashes/barbarian.jpg`) ขนาดตัวละครใหญ่กว่าคลาสอื่น **`1.12x`** และขยายใหญ่ขึ้นจริงเป็น **`1.35x`** ระหว่างใช้ **Gigantification**

- **ค่าสเตตัสเริ่มต้น:** **`30 Max HP`** (`+7 HP` ต่อเลเวล), **`11 STR`**
- **Passive:** โจมตีระยะประชิดแรงขึ้น **`+20%`** เมื่อ HP เหลือไม่เกิน **`60%`**
- **รู้จักไอเทมอัตโนมัติ:** `Scroll of Identify`, `Potion of Strength`, `Scroll of Rage`
- **อาวุธเริ่มต้น:** **Tribal Cleaver** (`BarbarianAxe`, Tier 1, ดาเมจ `2+lvl` ถึง `11+2*lvl`) และ `Throwing Stone ×3`
- **ไอเทมประจำตัว — Warhorn of Karui (`BarbarianTotem`):** อยู่ใน Quickslot 0 เริ่มชาร์จ Fury เต็ม `100%` (รีชาร์จ `+2.5%` ทุกเทิร์น และ `+8%` เมื่อโดนตีหรือฆ่าศัตรู)
  - **`Behel-la! Warcry` (`50%` Fury):** รับ `Adrenaline` + `Bless` (6 เทิร์น), `Barrier` (`6 + lvl`) และทำให้ศัตรูรอบตัวติด `Terror` (3 เทิร์น)
  - **`Gigantification` (`100%` Fury):** ขยายร่าง 10 เทิร์น รับดาเมจประชิด **`+30%`**, `Barrier` (`15 + 2*lvl`), `Barkskin`, `Bless` และ `Adrenaline`
- **สายพัฒนา:** คลาสย่อย `Berserker` / `Gladiator` · สกิลเกราะ `Heroic Leap` / `Shockwave` / `Endure`

---

## ระบบจอมเวท: คัมภีร์วงแหวนเวท (Mage Arcane Circles — แลกกับการดูดซับแกนไม่ได้)

ตามกฎของโลก *เอาชีวิตรอดฉบับคนเถื่อน* วงจรเวทมนตร์ของ **จอมเวท (`Mage`)** ต่อต้านวิญญาณมอนสเตอร์ จึง **ไม่สามารถดูดซับ `Monster Essence` ได้** *(แต่ยังเก็บผลึกแกนไปขายทำเงินที่ตลาดราฟโดเนียได้ตามปกติ)* แลกกับการได้รับ **คัมภีร์วงแหวนเวท (`MageGrimoire`)** แทน `Soul Vessel` ที่ปลดล็อกคาถาทรงพลัง **7 วงแหวนตามเลเวล** อัตโนมัติ พร้อมโบนัสติดตัว **Circle Resonance** (`+5 Max HP, +1 DEF, +2 ACC, +1 EVA` ต่อวงแหวนที่ปลดล็อก และลดคูลดาวน์สกิล `1` เทิร์นทุกครั้งที่สังหารศัตรู)

| เลเวลปลดล็อก | วงแหวน | ชื่อคาถา | คูลดาวน์ | ความสามารถ |
| :---: | :---: | :--- | :---: | :--- |
| **Lv. 1** | วงแหวนที่ 1 | **ศรเวททะลวง (`Arcane Bolt`)** | `12t` | ยิงศรเวทใส่ศัตรูที่ใกล้ที่สุด (`6+2×Lv` ถึง `12+3×Lv`) + ติด `Vulnerable` 3 เทิร์น |
| **Lv. 4** | วงแหวนที่ 2 | **เกราะมานาบริสุทธิ์ (`Mana Barrier`)** | `28t` | สร้างโล่ `Barrier` (`10+3×Lv`) + `Bless` 5 เทิร์น + ฟื้นชาร์จไม้คทาทุกชิ้น `+1` |
| **Lv. 8** | วงแหวนที่ 3 | **พายุเยือกแข็ง (`Frost Nova`)** | `35t` | ระเบิดน้ำแข็งรอบตัวรัศมี 3 ช่อง (`10+2×Lv` ถึง `18+3×Lv`) + แช่แข็ง (`Frost/Chill`) |
| **Lv. 12** | วงแหวนที่ 4 | **วาร์ปมิติพริบตา (`Phase Blink`)** | `30t` | เลือกช่องที่มองเห็นได้ภายใน 6 ช่องเพื่อวาร์ปทันที + `Invisibility` & `Haste` 3 เทิร์น |
| **Lv. 16** | วงแหวนที่ 5 | **อัสนีบาตต่อเนื่อง (`Chain Lightning`)** | `40t` | ฟาดสายฟ้าใส่ศัตรูในระยะมองเห็นสูงสุด 4 ตัว (`18+3×Lv` ถึง `30+4×Lv`) + โอกาสสตั๊น |
| **Lv. 20** | วงแหวนที่ 6 | **โอเวอร์ชาร์จมานา (`Arcane Overcharge`)** | `55t` | ฟื้นชาร์จไม้คทาทุกชิ้น `+3` + `Recharging` 10t + `Adrenaline` 8t + `Mind Vision` 10t |
| **Lv. 25** | วงแหวนที่ 7 | **อุกกาบาตทำลายล้าง (`Meteor Cataclysm`)** | `75t` | ถล่มศัตรูทุกตัวในระยะมองเห็น (`35+4×Lv` ถึง `55+6×Lv`), ติดไฟ & เปราะบาง + โล่ `Barrier` (`25+3×Lv`) |

---

## เฟส 3: ระบบนัมเบอร์ไอเทม (Numbered Items)

รีลิกหมายเลข **12 ชิ้น** ที่ **ออกได้เพียงชิ้นเดียวต่อรอบการเล่น** (ยิ่งเลขน้อยยิ่งหายากและทรงพลัง) กด **`ATTUNE`** เพื่อเปิดใช้งานพร้อมกันได้สูงสุด **2 ชิ้น** (และ **3 ชิ้น** เมื่อถึงเลเวล 15+) สามารถลากใส่ Quickslot เพื่อกดใช้สกิลได้

- **อัตราดรอป:** `Yog-Dzewa` **`100%`** · `Dwarf King` **`50%`** · `Goo / Tengu / DM-300` **`35%`** · แชมเปี้ยน / Mimic / Statue / มินิบอส **`10%`** · มอนสเตอร์ธรรมดา **`0.8%`**
- **ตลาดประมูลกิลด์ (Guild Auction):** ซื้อได้จาก Guild Master ในเมือง Rafdonia หรือจ่าย **`100 Gold`** เพื่อสุ่มเปลี่ยนรายการประมูล

| หมายเลข | ชื่อไอเทม | เกรด | ความสามารถหลัก / สกิลกดใช้ | ผลข้างเคียง | ราคาประมูล |
| :---: | :--- | :---: | :--- | :--- | :---: |
| `No. 9104` | Scavenger's Spyglass | Standard | ทองโบนัสต่อการฆ่า (`3 + 3×EXP`), อัตราดรอป Essence `×1.5` · *Scan Perimeter* (`Mind Vision`) | ไม่มี | `380g` |
| `No. 8421` | Ironclad Dice | Standard | `+3 DEF, +3 ACC`, โอกาส 25% ตีแรง `+40%` | โอกาส 10% ตีเบา `-20%` | `360g` |
| `No. 7730` | Salted Ration Flask | Standard | `+10 Max HP`, ฟื้น `+1 HP` อัตโนมัติทุก 25 เทิร์น | `-1 EVA` | `420g` |
| `No. 6512` | Mimic's Fang | Standard | `+4 ATK, +10% DMG`, ฆ่ามอนฮีล `2 HP` + `10g` | โดนตีแรงขึ้น `+10%` | `460g` |
| `No. 4880` | Crimson Blood Vial | High-Grade | `+15 Max HP`, ดูดเลือด `12%` · *Blood Surge* (Barrier + `Adrenaline`) | สกิลเสีย HP ปัจจุบัน `15%` | `680g` |
| `No. 3715` | Berserker's Skull | High-Grade | `+5 ATK`, ตีแรงขึ้นสูงสุด **`+50%`** ตามเลือดที่หายไป | `-3 DEF` | `740g` |
| `No. 2904` | Aegis Stone | High-Grade | `+20 Max HP, +6 DEF`, ลดดาเมจที่รับ **`-15%`** · *Fortress Stance* | เดินช้าลง `-10%` | `820g` |
| `No. 1842` | Eye of the Abyss | High-Grade | `+6 ACC, +6 EVA`, อัตราดรอป Essence **`×2`** · *Abyssal Sight* | `-10 Max HP` | `880g` |
| `No. 0912` | Chronos Sundial | Mythic | วิ่งเร็ว `+20%, +5 EVA`, เร่งคูลดาวน์ Essence · *Time Warp* | `-2 DEF` | `1,250g` |
| `No. 0648` | Censer of Calamity | Mythic | `+8 ATK, +15% DMG`, โอกาส 30% ติดดีบัฟสุ่ม · *Calamity Burst* | โอกาส 10% โดนตีแรงขึ้น `+20%` | `1,350g` |
| `No. 0377` | Titan's War Gauntlet | Mythic | **`+2 STR`**, `+30 Max HP, +6 ATK, +4 DEF` · *Earthshaker Slam* (สตั๊น) | เดินช้าลง `-8%` | `1,450g` |
| `No. 0109` | Sovereign's Deathless Crown | Mythic | `+25 Max HP, +5 ATK, +5 DEF`, **`+1` สล็อต Essence**, **กันตาย 1 ครั้งทุก 200 เทิร์น** | ไม่มี | `1,650g` |

---

## เฟส 4: ระบบเขาวงกต & รอยแยกมิติ (Dimensional Rifts)

- **การเกิดรอยแยก (`branch = 2`, ป้ายชั้น `R` สีม่วง):** การันตีเกิด **100% ที่ชั้น 2** และสุ่ม **`30%`** ในชั้นปกติ 1–24 (ไม่ทับห้องบอสหรือเควส `branch = 1`) มีหน้าต่างยืนยันก่อนวาร์ป และสามารถเดินออกทาง **Return Rift ทิศใต้** กลับสู่ชั้นเดิมได้ตลอดเวลา
- **4 ธีมมิติแบบสุ่ม (รวมมิติต้นฉบับจากการ์ตูน!):** *(ชั้น 2 การันตีสุ่มระหว่างป่าก็อบลิน/ปราสาทโลหิต และชั้นอื่นสุ่มทั้ง 4 ธีม โดยปรับสเตตัสมอนสเตอร์ตามความลึกชั้นอัตโนมัติ)*
  - **ป่าก็อบลิน (Goblin Forest):** แผนที่ป่าพงหญ้าสูง รั้วไม้ ลำธาร และกับดัก — เผชิญหน้า *ก็อบลินนักปล้น / นักวางกับดัก / หมอผีก็อบลิน* และบอสผู้พิทักษ์ **ราชาก๊อบลินป่าเถื่อน (Goblin Warchief)** หีบคลังการันตีแกนสายก็อบลิน (`Gnoll/Shaman/Brute`) + อุปกรณ์ตีบวก + เสบียงอาหาร + โอกาส Numbered Item `45%`
  - **ปราสาทโลหิต (Blood Citadel):** แผนที่ปราสาทกอธิก บ่อโลหิต และห้องสมุดใต้ดิน — เผชิญหน้า *ค้างคาวโลหิต / อัศวินแวมไพร์ / ขุนนางโลหิต* และบอสผู้พิทักษ์ **จ้าวปราสาทโลหิต (Blood Citadel Lord)** หีบคลังการันตีแกนสายโลหิต (`Bat/Necromancer/Succubus`) + `Potion of Healing` + `Scroll of Upgrade` + โอกาส Numbered Item `55%`
  - **Azure Crystal Rift (รอยแยกผลึกคราม):** ลานประลองลอยฟ้าผลึกคราม การันตี `Monster Essence` ในหีบคลังเพิ่มเป็น **2 ชิ้น**
  - **Golden Vault Rift (รอยแยกคลังทองคำ):** ลานประลองทองคำ ทองในหีบคลัง **`×2`** และโอกาสได้ **Numbered Item** ในหีบพุ่งเป็น **`65%`**
- **โบนัสดรอปภายใน Rift:**
  - **Essence:** **`×3`** (มอนปกติ `15%`, แชมเปี้ยน/Rift Guardian **`100%`**)
  - **Numbered Item:** **`×5`** (มอนปกติ `4%`, แชมเปี้ยน **`35%`**) + หีบ **North Vault Chest** (`40%–65%`)
  - เคลียร์ศัตรูครบทุกตัวในมิติจะได้รับ **โบนัสทอง** (`100 + depth × 20`)
- **Rafdonia Return Stone (`60 Gold`):** ซื้อได้ที่ตลาดและโรงเตี๊ยม กดใช้เพื่อวาร์ปกลับประตูกลางเมืองทันทีจากทุกชั้นที่ไม่ได้ล็อก (ใช้ในห้องบอสหรือใน Rift ไม่ได้)
- **Labyrinth Cycle:** คุยกับ Guild Master เพื่อรีเซ็ตชั้น 1–26 และ Rift ทั้งหมดใหม่ พร้อมสุ่มล็อตประมูล **Numbered Item** และรีสต็อกตลาดเมือง Rafdonia ใหม่ — โดยคงเมือง Rafdonia, เลเวล, อุปกรณ์, ทอง, Essence, Numbered Item, แรงก์กิลด์ และของที่วางเก็บในเมืองครบถ้วน

---

## เฟส 5: Cycle Scaling, Essence Synergies & Explorers' Guild Progression

### 1. ระบบปรับความยากและรางวัลตามรอบ (`Labyrinth Cycle 2+`)
- **ความยากศัตรู:** สเตตัสมอนสเตอร์และบอสเพิ่มขึ้น **`+25%` ต่อรอบ** (สูงสุด `300%`) และศัตรูในดันเจี้ยนปกติมีโอกาสเกิดเป็น **Champion** สม่ำเสมอแม้ไม่ได้เปิด Challenge
- **รางวัล & Rift:** ทองจากรางวัล/โบนัสสังหาร/Rift เพิ่มขึ้น **`+30%` ต่อรอบ** (สูงสุด `350%`), หีบ North Vault ใน Rift รอบ 2+ แถมอุปกรณ์ตีบวก (`+1` ถึง `+3`) และตลาดเมือง **Rafdonia Market รีสต็อกสินค้าใหม่ทุกรอบ** (รวมสินค้าพิเศษที่ปลดล็อกตามแรงก์นักสำรวจ)

### 2. ระบบคอมโบเอสเซนส์ (`Essence Synergies`)
ดูดซับ Essence ตระกูลเดียวกันครบ **2 ชิ้น** เพื่อปลุกโบนัสถาวรอัตโนมัติ (ดูรายการและความคืบหน้าทั้งหมดได้ใน **Soul Vessel -> Essence Synergy Codex**):

| ชุด Synergy | สมาชิกในตระกูล (ครบ 2 ชิ้น) | โบนัสที่ได้รับ |
| :--- | :--- | :--- |
| **Titan Bloodline** | Crab, Guard, Brute, Golem | `+20 Max HP, +3 DEF`, `Gigantification` นานขึ้น `+5` เทิร์น, ตีแรงขึ้น `+40%` และกัน `Paralysis` |
| **Shadow Step** | Rat, Snake, Thief, Monk, Tengu | `+10% SPD, +4 EVA`, โจมตีจากสถานะล่องหนแรงขึ้น **`+35%`** |
| **Venom Lord** | Slime, Spinner, Scorpio, Goo | `+4 ATK`, โจมตีศัตรูที่ติด `Poison` หรือ `Ooze` แรงขึ้น **`+25%`** |
| **Arcane Conduit** | DM-100, Shaman, Elemental, Warlock, Evil Eye | สกิลกดใช้ของ Essence แรงขึ้น **`+25%`** และคูลดาวน์ไวขึ้น `25%` |
| **Blood Reaper** | Gnoll, Skeleton, Necromancer, Bat, Succubus | `+15 Max HP, +4 ATK`, สังหารศัตรูฟื้น `+4 HP` และรับ `+4 Barrier` |
| **Sovereign's Dominion** | Goo, Tengu, DM-300, Dwarf King, Yog | **`+1` สล็อต Essence**, โจมตีแรงขึ้น `+10%`, ลดดาเมจที่รับ `-10%` |

### 3. กระดานภารกิจกิลด์ & แรงก์นักสำรวจ (`Guild Bounty Board & Explorer Rank F → S`)
- **รับภารกิจจาก `TownGuildMaster`:** เลือกได้จาก 5 ประเภท (*Monster Extermination, Elite & Champion Hunt, Dimensional Rift Purge, Boss Subjugation, Essence Harvest*) รับรางวัลเป็น **Gold + Guild Reputation** (และไอเทมเสริมสำหรับเควส Rift/Boss) รวมถึงได้ชื่อเสียงอัตโนมัติจากการเคลียร์ Rift (`+15`), ปราบบอส (`+25`) และขึ้น Cycle (`+20`)
- **สิทธิประโยชน์ตามแรงก์ (`F → S`):**
  - **Rank E (`50` Rep):** ส่วนลดในเมือง `10%`, เพิ่ม `Potion of Healing` ตอนรีสต็อกตลาด
  - **Rank D (`130` Rep):** ส่วนลด `15%`, อัตราดรอป Essence `×1.05`, ปลดล็อก `Scroll of Upgrade` และ `Potion of Experience` ในตลาด
  - **Rank C (`250` Rep):** ทองภารกิจ `+10%`, รีเฟรชประมูลเหลือ `60g`, ปลดล็อกประมูล Mythic ตั้งแต่ชั้น 6+
  - **Rank B (`420` Rep):** ส่วนลด `20%`, อัตราดรอป Essence `×1.15`, ปลดล็อก `Scroll of Transmutation` ในตลาด
  - **Rank A (`650` Rep):** ส่วนลด `25%`, **`+15 Max HP`**, ปลดล็อก `Potion of Strength` ในตลาด
  - **Rank S (`1,000` Rep):** ส่วนลด `30%`, **`+25 Max HP`**, อัตราดรอป Essence `×1.25`, **`+1` สล็อต Attune Numbered Item** (รวมสูงสุด 4 ชิ้นที่เลเวล 15+)!

---

## วิธีคอมไพล์และรันตัวเกม (Desktop)

ต้องติดตั้ง **JDK 21** (แนะนำ [Eclipse Adoptium Temurin 21](https://adoptium.net/))

```bash
# รันโหมด Debug
./gradlew desktop:debug

# แพ็กเป็นไฟล์ JAR (ผลลัพธ์อยู่ที่ desktop/build/libs/)
./gradlew desktop:release
```

สำหรับ **Windows (PowerShell)** หากพบปัญหา `Permission denied: getsockopt` ให้กำหนดตัวเลือก IPv4 ก่อนรัน:

```powershell
$env:GRADLE_OPTS = "-Djava.net.preferIPv4Stack=true"
.\gradlew.bat desktop:release
java -Djava.net.preferIPv4Stack=true -jar desktop\build\libs\desktop-4.0.4.jar
```

ดูคู่มือการคอมไพล์เพิ่มเติม (Desktop / Android / iOS) ได้ในโฟลเดอร์ [`docs/`](docs/getting-started.md)

---

## โครงสร้างไฟล์หลักที่เพิ่มเข้ามา

| โฟลเดอร์ / ไฟล์ | หน้าที่ |
| :--- | :--- |
| `core/.../levels/TownLevel.java` | แผนที่เมืองกลางแจ้ง Rafdonia (แสงกลางวันเต็มแผนที่, ลำคลอง/สะพานไม้, สวนสาธารณะ, ซุ้มตลาด, จัตุรัสประตูเขาวงกต) |
| `core/.../assets/environment/tiles_town.png`, `water_town.png` | เท็กซ์เจอร์เมืองกลางแจ้ง (สนามหญ้า, ถนนหินกรวด, พื้นไม้/สะพาน, น้ำสีฟ้าใส) |
| `core/.../windows/WndTownShop.java` | หน้าต่างรายการซื้อสินค้าของพ่อค้าตลาดเมืองราฟโดเนีย (เลื่อนดู/ดูคำอธิบาย/ซื้อได้ต่อเนื่อง) |
| `core/.../levels/RiftLevel.java` | แผนที่รอยแยกมิติแบบสุ่ม 4 ธีม (ป่าก็อบลิน, ปราสาทโลหิต, ผลึกคราม, คลังทองคำ) และหีบ North Vault |
| `core/.../actors/mobs/RiftMobs.java` | มอนสเตอร์และบอสผู้พิทักษ์ประจำมิติป่าก็อบลินและปราสาทโลหิต (สเกลพลังตามความลึกชั้น) |
| `core/.../sprites/RiftMobSprites.java` | สไปรต์เฉพาะของมอนสเตอร์ในมิติป่าก็อบลินและปราสาทโลหิต |
| `core/.../actors/mobs/npcs/TownGuildMaster.java` | NPC กิลด์ (เงินตั้งตัว, ประมูล, ลบ Essence, รีเซ็ต Cycle) |
| `core/.../actors/mobs/npcs/TownShopkeeper.java` | NPC พ่อค้าประจำตลาด Rafdonia |
| `core/.../actors/mobs/npcs/TownInnkeeper.java` | NPC โรงเตี๊ยม (พักฟื้น + ขาย Return Stone) |
| `core/.../actors/mobs/npcs/TownEssenceAltar.java` | แท่นสกัดแกนในโรงแปรธาตุ (ถอดแกน 500g, ขายผลึกสกัด, สารานุกรมแกน) |
| `core/.../essence/` | `EssenceType`, `EssenceSynergy`, `HeroEssences`, `MonsterEssence`, `EssenceExtractor`, `SoulVessel` |
| `core/.../magic/` | `MageArcaneSkills`, `MageGrimoire` (ระบบ 7 วงแหวนเวทปลดล็อกตามเลเวลของจอมเวท แลกกับการดูดซับแกนไม่ได้) |
| `core/.../guild/` | `GuildProgression` (Explorer Rank F–S และระบบ Guild Bounty Board) |
| `core/.../numbered/` | `NumberedItemType`, `NumberedItem`, `HeroNumberedItems` |
| `core/.../windows/WndScrollable*` | หน้าต่างเลือกเมนูและข้อความแบบเลื่อนได้ (`WndScrollableOptions`, `WndScrollableMessage`) |
| `core/.../assets/fonts/thai_font.ttf` | ฟอนต์ภาษาไทย Open Source (`Sarabun Regular`) + ตัวตัดคำ `ThaiTextUtils` |
| `core/.../assets/messages/*/*_th.properties` | ไฟล์แปลภาษาไทยครบทั้ง 9 หมวด (~5,001 คีย์) + `ModLang` สำหรับข้อความม็อดทั้งหมด |
| `core/.../items/BarbarianTotem.java` | Warhorn of Karui (`Behel-la! Warcry` & `Gigantification`) |
| `core/.../items/weapon/melee/BarbarianAxe.java` | อาวุธเริ่มต้น `Tribal Cleaver` ของคลาส Barbarian |
| `core/.../items/TownReturnStone.java` | หินวาร์ปกลับเมือง `Rafdonia Return Stone` |
| `core/src/main/assets/sprites/barbarian.png` | สไปรต์คลาส Barbarian |
| `core/src/main/assets/splashes/barbarian.jpg` | ภาพพื้นหลังหน้าเลือกตัวละคร Barbarian |

---

## เครดิตและสัญญาอนุญาต

- พัฒนาต่อยอดจากซอร์สโค้ดของ **[Shattered Pixel Dungeon](https://github.com/00-Evan/shattered-pixel-dungeon)** โดย Evan Debenham ซึ่งมีพื้นฐานจาก **[Pixel Dungeon](https://github.com/00-Evan/pixel-dungeon-gradle)** โดย Watabou
- เผยแพร่ภายใต้สัญญาอนุญาต **GNU General Public License v3.0 (GPL-3.0)** — ดูรายละเอียดใน [LICENSE.txt](LICENSE.txt)
- โปรเจคนี้เป็นม็อดอิสระและไม่ได้มีส่วนเกี่ยวข้องกับผู้พัฒนาต้นฉบับ
