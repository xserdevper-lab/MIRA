const assert=require('node:assert/strict');const fs=require('node:fs');
const html=fs.readFileSync(__dirname+'/index.html','utf8');const css=fs.readFileSync(__dirname+'/composer.css','utf8');const sw=fs.readFileSync(__dirname+'/sw.js','utf8');
for(const script of ['search-core.js','answer-core.js','chat-core.js','storage-core.js','quick-tools-core.js','app-state-core.js','viewport-core.js','storage.js','chat-ui.js','theme-core.js','backup-core.js','app.js']){assert.match(html,new RegExp(`<script src="${script.replace('.','\\.')}"`));assert.match(sw,new RegExp(script.replace('.','\\.')))}
assert.doesNotMatch(css,/\.composer\s*\{[^}]*position\s*:\s*fixed/s);assert.match(css,/html,\s*body\s*\{[^}]*overflow\s*:\s*hidden/s);assert.match(css,/\.app-shell\s*\{[^}]*overflow\s*:\s*hidden/s);assert.match(css,/\.messages\s*\{[^}]*overflow-y\s*:\s*auto/s);
for(const label of ['เปิดเมนูและการตั้งค่า','เพิ่มโน้ต','ส่งข้อความ'])assert.match(html,new RegExp(`aria-label="${label}"`));
for(const id of ['pinsDialog','pinsList','recentDialog','recentList','pinCount'])assert.match(html,new RegExp(`id="${id}"`));
assert.match(html,/manifest\.webmanifest/);console.log('app smoke tests passed');
