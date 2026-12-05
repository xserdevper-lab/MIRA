# MIRA iOS Liquid Glass Design

## Intent

ปรับเว็บต้นแบบ MIRA ให้รู้สึกเป็นแอป iOS ปัจจุบันบน iPhone โดยใช้ภาษาภาพแบบ Liquid Glass เฉพาะชั้นควบคุมและการนำทาง ส่วนเนื้อหายังคงเรียบ อ่านง่าย และทำงานเหมือนเดิม

## Goals

- ใช้ฟอนต์ระบบ iPhone ผ่าน `-apple-system`, `BlinkMacSystemFont` และ `system-ui` โดยข้อความหลักมีขนาด 17px
- ใช้สีระบบที่ตอบสนอง Light/Dark Mode และคงสีแดง MIRA เป็น tint สำหรับสถานะสำคัญ
- ทำ navigation bar, bottom navigation และ chat composer เป็นชั้นกระจกลอยแบบเบลอ โปร่ง และมีขอบไฮไลต์บาง
- ใช้ไอคอน SVG เส้นสม่ำเสมอ ปุ่มกดอย่างน้อย 44x44px และรองรับ safe area
- รองรับ `prefers-reduced-transparency`, `prefers-reduced-motion` และ `prefers-color-scheme`
- รักษาฟังก์ชันค้นหา PDF, OCR, โน้ตพร้อมรูป, แชต, ปักหมุด, สำรอง/กู้คืน และการเก็บข้อมูลในเครื่อง

## Non-goals

- ยังไม่สร้าง native iOS app หรือส่งขึ้น App Store
- ไม่วาดกรอบเครื่อง iPhone, Dynamic Island หรือ status bar ปลอมในตัวเว็บ
- ไม่ใช้ Liquid Glass กับการ์ดเนื้อหาทุกชิ้น เพราะจะลดลำดับชั้นและความอ่านง่าย
- ไม่เปลี่ยนโครงสร้างข้อมูลหรือพฤติกรรมการค้นหา

## Constraints

- ต้องทำงานเป็น PWA บน Safari/iPhone และเบราว์เซอร์ Chromium
- CSS ที่ไม่รองรับ `backdrop-filter` ต้องมีพื้นทึบอ่านง่ายเป็น fallback
- ต้องไม่บังคับความสูงหรือสัดส่วนเฉพาะรุ่น iPhone จนใช้บนหน้าจออื่นไม่ได้
- หน้าเว็บเลื่อนตามธรรมชาติ ไม่ล็อก `body` หรือบังคับ viewport; composer ใช้ sticky positioning ภายในโครงหน้า
- ภาษาไทยต้องไม่ถูกตัดเมื่อใช้ Dynamic Type หรือข้อความยาว

## Approaches

1. **Liquid Glass แบบปัจจุบัน — เลือกใช้:** กระจกเฉพาะ navigation/composer, เนื้อหาใช้สีระบบมาตรฐาน เหมือน iOS ปัจจุบันที่สุดและยังอ่านง่าย
2. **iOS แบบทึบคลาสสิก:** เสถียรและเรียบกว่า แต่ไม่ตรงกับคำขอ “iOS ปัจจุบัน” เท่าแนวที่เลือก
3. **เลียนหน้าจอ iPhone แบบภาพจำลอง:** ถูกตัดออก เพราะดูเป็น mockup และทำให้พื้นที่ใช้งานจริงแคบลง

## Visual System

- Font stack: `-apple-system, BlinkMacSystemFont, "SF Pro Text", "Helvetica Neue", system-ui, sans-serif`
- Light canvas: `#F2F2F7`; dark canvas: `#000000`
- Primary label: `#000000` / `#FFFFFF`; secondary label: system gray
- MIRA tint: `#FF0034`
- Glass: translucent system background + `backdrop-filter: saturate(180%) blur(22px)` + 1px highlight border
- Corner radii: 12–18px for content, capsule radius for composer and active navigation control
- Motion: 180–260ms ease, removed when Reduce Motion is enabled

## Screen Structure

- Top bar: หน้าแชตใช้ชื่อ MIRA กึ่งกลาง; หน้าหลักใช้ large title ชิดซ้าย; ปุ่มเมนูสามจุดอยู่ขวาในวงกลมกระจก
- Content: พื้น system grouped background; cards ใช้ secondary system background แบบทึบ
- Chat: bubble ผู้ใช้ใช้ MIRA tint, bubble คำตอบใช้ secondary system background; แหล่งข้อมูลและ action ใช้ปุ่ม capsule
- Composer: ลอยเหนือ safe area; ปุ่มเพิ่มโน้ตซ้าย ช่องข้อความกลาง ปุ่มส่งขวา ทั้งหมดอยู่ใน glass capsule เดียว
- Bottom navigation: ใช้ป้ายภาษาไทย “หน้าหลัก/แชต” และใช้เฉพาะการเปลี่ยนหน้า ไม่ใช้เป็นปุ่ม action
- Dialogs/drawer: เปลี่ยนเป็น iOS sheet มีมุมบนมน, grabber, พื้น material และเลื่อนภายในได้

## Accessibility and Fallbacks

- focus-visible ชัดเจน, contrast อ่านได้, touch target 44px
- Reduce Transparency เปลี่ยน glass เป็นพื้นทึบ
- Dark Mode เปลี่ยนสีระบบโดยไม่ทำให้ภาพและ PDF กลับสี
- คีย์บอร์ดเปิดแล้ว composer ยังอยู่เหนือคีย์บอร์ดโดยใช้ viewport variable เดิม แต่ไม่ล็อกเว็บกับขนาด iPhone รุ่นใดรุ่นหนึ่ง
- สี bubble ที่ผู้ใช้เลือกเองเปลี่ยนเฉพาะ bubble ไม่เปลี่ยนสีระบบ กระจก หรือข้อความ
- `<meta name="theme-color">` เปลี่ยนตาม Light/Dark Mode

## Acceptance

- บน iPhone หน้าตาดูเป็นระบบเดียวกับ iOS ปัจจุบัน ไม่ใช่ Android หรือเว็บเดสก์ท็อปย่อส่วน
- Light/Dark Mode, safe area, keyboard และการเลื่อนข้อความทำงานได้
- ฟังก์ชันเดิมและชุดทดสอบ JavaScript ทั้งหมดผ่าน
- GitHub Pages เผยแพร่สำเร็จ โดยยังถือเป็นเว็บต้นแบบจนผู้ใช้อนุมัติให้นำไปใช้จริง
- ตรวจบน iPhone จริงภายหลังสำหรับ blur, safe area, standalone PWA, keyboard และ Dynamic Type ก่อนนำไปใช้จริง
