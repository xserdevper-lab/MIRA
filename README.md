# MIRA

MIRA คือผู้ช่วยความรู้ส่วนตัวแบบ PWA สำหรับมือถือ ใช้เก็บ PDF และโน้ตในอุปกรณ์ แล้วค้นคำตอบผ่านหน้าแชต เหมาะกับชื่อตารางฐานข้อมูล รหัสฟิลด์ ตำแหน่งเครื่องพิมพ์/IP และขั้นตอนแก้ปัญหา

เปิดใช้งานได้ที่ [MIRA Web App](https://xserdevper-lab.github.io/MIRA/) แล้วเลือก “เพิ่มลงในหน้าจอหลัก” จากเมนูเบราว์เซอร์

## ความสามารถ

- นำเข้า PDF text layer ด้วย PDF.js และ PDF สแกนด้วย OCR ไทย/อังกฤษจาก Tesseract.js
- ค้นหาแบบ local ทั้งภาษาไทยและรหัส โดยจับรูปแบบ `ip vm`, `ipvm` และ `ip-vm` เป็นข้อมูลเดียวกัน
- ไม่เดาคำตอบ: ถ้าไม่พบจะแจ้ง `ไม่พบข้อมูล`
- บันทึกโน้ตด้วยข้อความ เช่น `จำไว้ว่า วันนี้ตอนบ่ายมีประชุม`
- ตอบพร้อมการ์ดแหล่งข้อมูล ปุ่มคัดลอก/ปักหมุด/ดูต้นฉบับ และสถานะกำลังค้นหา
- เปิดดูรายการปักหมุดและคำถามล่าสุด 20 รายการจากเมนูสามจุด
- เก็บประวัติแชตข้ามการปิดหรือรีโหลดหน้า พร้อมเมนูล้างประวัติ
- เลือกสีบอลลูนของผู้ใช้และ MIRA จากชุดสีสำเร็จรูป
- เก็บ PDF โน้ต และประวัติแชตใน IndexedDB; เก็บสีใน localStorage
- สำรอง/กู้คืน PDF โน้ต และรายการปักหมุด โดยไม่รวมคำถามล่าสุด ประวัติแชต หรือสีบอลลูน
- ทำงานค้นหา local ได้โดยไม่ต้องมี API key

## ทดสอบเว็บ

```powershell
node web/search-core.test.js
node web/answer-core.test.js
node web/chat-core.test.js
node web/chat-ui.test.js
node web/theme-core.test.js
node web/backup-core.test.js
node web/app-smoke.test.js
```

## สร้าง APK

ต้องใช้ JDK 17 และ Android SDK จากนั้นรัน:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug
```

APK อยู่ที่ `app/build/outputs/apk/debug/app-debug.apk` หรือดาวน์โหลด artifact `MIRA-debug-apk-and-reports` จาก GitHub Actions

อ่าน [วิธีติดตั้ง](docs/INSTALL-TH.md), [ความเป็นส่วนตัว](docs/PRIVACY-TH.md) และ [การสำรองข้อมูล](docs/BACKUP-TH.md)
