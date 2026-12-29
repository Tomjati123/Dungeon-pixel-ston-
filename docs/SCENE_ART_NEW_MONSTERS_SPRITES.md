# รายงานทีมวาดพิกเซลอาร์ต (`scene-art-team`): เทมเพลตสไปรต์ใหม่ 5 ตัว — Dungeon Pixel Ston

## 1. บทสรุปจากทีม 4 คน
- **มิ้นท์ (Art Director):** ตรวจสอบภาพขยาย 6× เทียบสไตล์ SPD แล้ว ทั้ง 5 ตัวมี **Silhouette แยกจากมอนเดิมชัดเจน 100%** (เขี้ยวหมูป่า, ผ้าคลุมแดงโครงกระดูกมีเขา, ออร์คขวานคู่, อัศวินเถ้าถ่านหน้ากากถ่านแดง, เพชฌฆาตอเวจีฮู้ดม่วงถือเคียว) ผ่านการแก้ไขรอบ 2 เพื่อคมชัดของดวงตา เขี้ยว และกีบขาเรียบร้อย
- **บอส (Environment & Sprite Artist):** วาดใหม่ทั้งหมดลงชีต `RGBA 32-bit` แทนการย้อมสี (`hardlight`) เดิม ครบทุกเฟรมแอนิเมชัน (`idle`, `run`, `attack`, `die`)
- **อิง (Palette & Lighting Artist):** บังคับใช้ Colored Dark Outlines (ไม่มี `#000000` รอบนอก), Hue-shifted value ramp 4–5 เฉดต่อวัสดุ, แสงจากบน/บน-ซ้าย, และ Contrast ชัดแยกจากพื้นดันเจี้ยนทุกโซน
- **เจมส์ (Pixel Tech & Integration Lead):** ตรวจขนาดไฟล์และพิกัด `TextureFilm` ตรงตามชีตอ้างอิงทุกตัว ลงทะเบียนใน `Assets.Sprites` และเชื่อมเข้ากับ `NewMobSprites.java` เรียบร้อยแล้ว

## 2. ตาราง Palette (Hex) & พิกัดเฟรม

| ไฟล์สไปรต์ | ขนาดชีต / เฟรม | เฟรมแอนิเมชัน | โทนสีหลัก (Hex) | สีขอบ (Outline) |
| :--- | :--- | :--- | :--- | :--- |
| `sprites/mire_boar.png` | `256×64` / `16×15` | `idle 0..1`, `atk 2..5`, `run 6..10`, `die 11..14` | `#5C3F2B`, `#7D573B`, `#55703E`, `#EFE5C6`, `#FF5533` | `#241710` |
| `sprites/bone_stalker.png` | `256×32` / `12×15` | `idle 0..3`, `run 4..9`, `die 10..13`, `atk 14..16` | `#EFE7D6`, `#C8B99D`, `#B32E45`, `#7D1E31`, `#FF3B3B` | `#291018` |
| `sprites/orc_berserker.png` | `256×32` / `12×16` | `idle 0..1`, `atk 2..3`, `run 4..7`, `die 8..10` | `#62A84D`, `#427A34`, `#D63333`, `#FFEE44`, `#B6BDC9` | `#1A2B16` |
| `sprites/ash_knight.png` | `256×32` / `12×16` | `idle 0..1`, `atk 2..3`, `run 4..7`, `die 8..10` | `#4E515C`, `#767985`, `#FF6A21`, `#FFD24C`, `#9E2F1B` | `#1A191F` |
| `sprites/abyssal_executioner.png` | `256×16` / `15×14` | `idle 0..2`, `run 3..8`, `atk 9..11`, `leap 12`, `die 13..16` | `#5C2B99`, `#8A4AD6`, `#FF44EE`, `#D6E0F5`, `#8795B8` | `#1E0C33` |

## 3. เช็กลิสต์ตรวจลายเส้นและจุดเชื่อมโค้ด
- [x] พิกัดกริดตรงเป๊ะ ไม่ล้ำขอบช่อง (`NearestNeighbor`, ไร้ Anti-aliasing)
- [x] Colored Outlines + Top-left lighting + อ่านออกชัดเจนบนพื้นดันเจี้ยนสีเข้ม
- [x] ไม่ทับไฟล์แกนกลางของ SPD (สร้างไฟล์ใหม่ทั้งหมดใน `core/src/main/assets/sprites/`)
- [x] ลงทะเบียนใน `Assets.java` (`Assets.Sprites.MIRE_BOAR`, `BONE_STALKER`, `ORC_BERSERKER`, `ASH_KNIGHT`, `ABYSSAL_EXECUTIONER`)
- [x] อัปเดต `NewMobSprites.java` ชี้ไปที่ชีตใหม่ครบทั้ง 5 คลาส
