const assert=require('node:assert/strict');
const state=require('./app-state-core.js');
const s={generation:0};const token=state.beginGeneration(s);assert.equal(state.isCurrentGeneration(s,token),true);state.invalidateGeneration(s);assert.equal(state.isCurrentGeneration(s,token),false);
assert.equal(state.isRecentQuestion('ถาม ip vm','ask'),true);
assert.equal(state.isRecentQuestion('จำไว้ว่า ip vm','ask'),false);
assert.equal(state.isRecentQuestion('ถาม ip vm','save'),false);
console.log('app-state-core tests passed');
