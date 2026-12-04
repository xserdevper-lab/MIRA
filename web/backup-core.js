(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraBackup=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function validItem(item){return item&&['note','pdf'].includes(item.type)&&typeof item.id==='string'&&typeof item.title==='string'&&typeof item.text==='string'&&Number.isFinite(item.createdAt)}
  function createKnowledgeBackup(items){return {version:2,items:items.filter(validItem).map(item=>({...item}))}}
  function validateKnowledgeBackup(payload){if(!payload||![1,2].includes(payload.version))throw new Error('unsupported version');if(!Array.isArray(payload.items)||!payload.items.every(validItem))throw new Error('invalid backup');return {version:payload.version,items:payload.items.map(item=>({...item}))}}
  return {createKnowledgeBackup,validateKnowledgeBackup};
});
