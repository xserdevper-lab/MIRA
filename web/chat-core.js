(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraChat=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function createChatMessage(role,text,metadata={},now=Date.now()){
    if(!['user','mira'].includes(role))throw new Error('invalid role');
    const clean=String(text||'').trim();
    const finalText=role==='mira'&&!/ค่ะ\s*$/.test(clean)?`${clean} ค่ะ`:clean;
    return {id:`${now}-${role}-${Math.random().toString(36).slice(2,9)}`,role,text:finalText,metadata:{...metadata},createdAt:now};
  }
  function trimHistory(messages,limit=200){return [...messages].sort((a,b)=>a.createdAt-b.createdAt).slice(-limit)}
  return {createChatMessage,trimHistory};
});
