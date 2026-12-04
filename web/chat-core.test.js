const assert = require('node:assert/strict');
const { createChatMessage, trimHistory } = require('./chat-core.js');

assert.throws(() => createChatMessage('system','x',{},1), /role/);
const user = createChatMessage('user','ถาม',{},100);
assert.equal(user.text,'ถาม');
const mira = createChatMessage('mira','คำตอบ',{sourceIds:['a'],suggestions:['ดูรายละเอียด']},101);
assert.equal(mira.text,'คำตอบ ค่ะ');
assert.deepEqual(mira.metadata.sourceIds,['a']);
assert.equal(createChatMessage('mira','เรียบร้อยค่ะ',{},102).text,'เรียบร้อยค่ะ');
const records = Array.from({length:205},(_,i)=>createChatMessage('user',String(i),{},i));
const trimmed = trimHistory(records,200);
assert.equal(trimmed.length,200);
assert.equal(trimmed[0].text,'5');
assert.equal(trimmed[199].text,'204');
console.log('chat-core tests passed');
