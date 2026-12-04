(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraStorageCore=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function waitForTransaction(tx){return new Promise((resolve,reject)=>{tx.oncomplete=()=>resolve();tx.onabort=tx.onerror=()=>reject(tx.error||new Error('transaction failed'))})}
  function oldestIdsToPrune(records,limit){return [...records].sort((a,b)=>a.createdAt-b.createdAt).slice(0,Math.max(0,records.length-limit)).map(record=>record.id)}
  return {waitForTransaction,oldestIdsToPrune};
});
