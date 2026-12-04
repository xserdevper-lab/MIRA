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
console.log('search-core tests passed');
