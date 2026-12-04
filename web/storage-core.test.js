const assert=require('node:assert/strict');
const {waitForTransaction,oldestIdsToPrune}=require('./storage-core.js');
async function testCommit(){const tx={};const p=waitForTransaction(tx);let settled=false;p.then(()=>settled=true,()=>settled=true);tx.requestSucceeded=true;await Promise.resolve();assert.equal(settled,false);tx.oncomplete();await p;assert.equal(settled,true)}
async function testAbort(){const tx={error:new Error('quota')};const p=waitForTransaction(tx);tx.onabort();await assert.rejects(p,/quota/)}
(async()=>{await testCommit();await testAbort();const records=Array.from({length:203},(_,i)=>({id:String(i),createdAt:i}));assert.deepEqual(oldestIdsToPrune(records,200),['0','1','2']);console.log('storage-core tests passed')})().catch(e=>{console.error(e);process.exit(1)});
