const assert = require('node:assert/strict');
const { buildAnswerModel } = require('./answer-core.js');

const items = [
  { id:'a', type:'note', title:'IP VM', text:'IP VM อยู่ที่ห้อง Server ชั้น 2' },
  { id:'b', type:'pdf', title:'คู่มือระบบ', text:'ตรวจสอบ service ก่อนเริ่มโปรแกรม', pageNumber:7 },
  { id:'c', type:'note', title:'เครื่องพิมพ์', text:'IP เครื่องพิมพ์ห้องยา 10.0.0.20' },
  { id:'d', type:'note', title:'สำรอง', text:'IP VM สำรองอยู่ศูนย์ข้อมูล' },
];

const found = buildAnswerModel(items, 'ipvm');
assert.equal(found.status, 'found');
assert.equal(found.matchType, 'exact');
assert.equal(found.sources[0].itemId, 'a');
assert.match(found.answer, /ห้อง Server ชั้น 2/);
assert.equal(found.sources.every(s => items.find(i => i.id === s.itemId).text.includes(s.snippet)), true);
assert.equal(found.suggestions.every(s => ['ดูรายละเอียด','ดูแหล่งข้อมูลทั้งหมด','ค้นคำใกล้เคียง'].includes(s)), true);
const excerpt=buildAnswerModel([{id:'x',type:'note',title:'ระบบ',text:'IP printer is 10.0.0.2\nip vm 10.1.1.1'}],'ipvm');
assert.equal(excerpt.answer,'ip vm 10.1.1.1');
const exactOnly=buildAnswerModel([{id:'exact2',type:'note',title:'Print',text:'print'},{id:'near',type:'note',title:'Printer',text:'printer'}],'print');
assert.deepEqual(exactOnly.sources.map(source=>source.itemId),['exact2']);
const nearbyOnly=buildAnswerModel([{id:'near',type:'note',title:'Printer',text:'printer'}],'print');
assert.equal(nearbyOnly.matchType,'nearby');assert.match(nearbyOnly.answer,/ใกล้เคียง/);

const many = buildAnswerModel([...items, {id:'e',type:'note',title:'IP VM 3',text:'IPVM จุดสาม'}], 'ip vm');
assert.equal(many.sources.length, 3);

const empty = buildAnswerModel(items, 'รหัสที่ไม่มีจริง');
assert.deepEqual(empty, {status:'empty',answer:'ไม่พบข้อมูลที่ตรงกัน',sources:[],suggestions:['ค้นคำใกล้เคียง']});
console.log('answer-core tests passed');
