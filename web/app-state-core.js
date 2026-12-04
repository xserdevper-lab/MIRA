(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraAppState=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function beginGeneration(state){state.generation=(state.generation||0)+1;return state.generation}
  function invalidateGeneration(state){state.generation=(state.generation||0)+1;return state.generation}
  function isCurrentGeneration(state,token){return state.generation===token}
  function isRecentQuestion(text,mode){return mode==='ask'&&!/^(?:จำไว้ว่า|บันทึกว่า|เก็บไว้ว่า)\s*/.test(String(text).trim())}
  return {beginGeneration,invalidateGeneration,isCurrentGeneration,isRecentQuestion};
});
