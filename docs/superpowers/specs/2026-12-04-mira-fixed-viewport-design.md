# MIRA Fixed Viewport Design

## Intent

ทำให้ MIRA รู้สึกเหมือนแอปแชตบน iPhone: ตัวหน้าไม่เลื่อน หัวแอปและช่องพิมพ์อยู่กับที่ และเลื่อนได้เฉพาะข้อความตรงกลาง

## Selected approach

เลือกกรอบแอปเต็ม viewport แบบสามแถว `header / messages / composer` แทนการล็อกทุกส่วน เพราะคำตอบยาวยังต้องอ่านย้อนหลังได้

## Behavior

- `html`, `body` และ `.app-shell` สูงเท่าพื้นที่แสดงผลและไม่เลื่อน
- `.messages` เป็นพื้นที่เดียวที่ `overflow-y: auto` พร้อมรักษา momentum scrolling บน iOS
- หัวแอปไม่ขยับเมื่อเลื่อนข้อความ
- composer อยู่แถวล่าง ไม่ใช้ `position: fixed` และเคารพ `env(safe-area-inset-bottom)`
- เมื่อคีย์บอร์ด iPhone เปิด ใช้ visual viewport เพื่อย่อความสูงของกรอบแอป ไม่ให้ composer ถูกคีย์บอร์ดบัง
- dialog และ drawer ยังเลื่อนเนื้อหาภายในได้ตามเดิม
- ไม่เปลี่ยนสี รูปแบบบอลลูน หรือข้อมูลที่จัดเก็บ

## Approaches considered

1. **Three-row fixed viewport — selected.** ให้เฉพาะแชตเลื่อน ใช้งานเหมือนแอปจริงและรองรับคำตอบยาว
2. **Disable all scrolling.** ง่ายกว่าแต่จะตัดคำตอบยาว จึงไม่เลือก

## Verification

- smoke test ยืนยันหน้าและ app shell ไม่เลื่อน แต่ messages เลื่อนได้
- viewport helper test ยืนยันใช้ `visualViewport.height` เมื่อมี และ fallback เป็น `innerHeight`
- ตรวจว่า composer ไม่ใช้ fixed positioning
- ตรวจบนหน้า HTTPS; การทดสอบคีย์บอร์ดจริงบน iPhoneให้ผู้ใช้ยืนยันหลังเผยแพร่
