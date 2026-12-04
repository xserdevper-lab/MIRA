const assert = require('node:assert/strict');
const { matchesQuery } = require('./search-core.js');

assert.equal(matchesQuery('IP VM ของห้องยา', 'ipvm'), true);
assert.equal(matchesQuery('เครื่องชื่อ ip-vm-01', 'ip vm 01'), true);
assert.equal(matchesQuery('unit price ราคาขาย', 'unitprice'), true);
assert.equal(matchesQuery('income รหัสหมวด', 'unitprice'), false);
console.log('search-core tests passed');
