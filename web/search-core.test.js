const assert = require('node:assert/strict');
const { matchesQuery, rankKnowledge } = require('./search-core.js');

assert.equal(matchesQuery('IP VM ของห้องยา', 'ipvm'), true);
assert.equal(matchesQuery('เครื่องชื่อ ip-vm-01', 'ip vm 01'), true);
assert.equal(matchesQuery('unit price ราคาขาย', 'unitprice'), true);
assert.equal(matchesQuery('income รหัสหมวด', 'unitprice'), false);
const ranked = rankKnowledge([
  {id:'token',title:'ระบบ',text:'ip และ vm อยู่คนละบรรทัด'},
  {id:'phrase',title:'IP VM',text:'ตำแหน่งหลัก'},
], 'ipvm');
assert.equal(ranked[0].item.id, 'phrase');
const exactFirst=rankKnowledge([{id:'partial',title:'IP VM overview',text:'IP printer 10.0.0.2 VM host'},{id:'exact',title:'ระบบ',text:'ip vm 10.1.1.1'}],'ip vm');
assert.equal(exactFirst[0].item.id,'exact');
assert.equal(exactFirst[0].matchType,'exact');
const nearby=rankKnowledge([{id:'printer',title:'เครื่องพิมพ์',text:'printer ห้องยา'}],'print');
assert.equal(nearby[0].matchType,'nearby');
assert.equal(rankKnowledge([{id:'phone',title:'ระบบ',text:'iphone'}],'i').length,0);
assert.equal(rankKnowledge([{id:'phone',title:'ระบบ',text:'iphone'}],'ip').length,0);
const longExact=rankKnowledge([{id:'long',title:'โน้ต',text:'หนึ่ง สอง สาม สี่ ห้า'}],'หนึ่ง สอง สาม สี่ ห้า');
assert.equal(longExact[0].matchType,'exact');
assert.notEqual(require('./search-core.js').compact('ปู'),require('./search-core.js').compact('ปู่'));
console.log('search-core tests passed');
