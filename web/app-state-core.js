(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraAppState=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function beginGeneration(state){state.generation=(state.generation||0)+1;return state.generation}
  function invalidateGeneration(state){state.generation=(state.generation||0)+1;return state.generation}
  function isCurrentGeneration(state,token){return state.generation===token}
  function captureGeneration(state){return state.generation||0}
  function modeForReplay(){return 'ask'}
  function pinIdForRecord(recordId){return `pin:${recordId}`}
  function describeSources(sources,items){return sources.map(source=>{const item=items.find(entry=>entry.id===source.itemId);return {title:item?.title||source.title,available:Boolean(item),text:item?.text||`ต้นฉบับไม่อยู่แล้ว\n\nสำเนาที่บันทึกไว้: ${source.snippet}`}})}
  function isRecentQuestion(text,mode){return mode==='ask'&&!/^(?:จำไว้ว่า|บันทึกว่า|เก็บไว้ว่า)\s*/.test(String(text).trim())}
  return {beginGeneration,invalidateGeneration,isCurrentGeneration,captureGeneration,modeForReplay,pinIdForRecord,describeSources,isRecentQuestion};
});
