(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraBackup=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function validItem(item){return item&&['note','pdf'].includes(item.type)&&typeof item.id==='string'&&typeof item.title==='string'&&typeof item.text==='string'&&Number.isFinite(item.createdAt)}
  function validSource(source){return source&&typeof source.itemId==='string'&&typeof source.title==='string'&&typeof source.snippet==='string'&&['note','pdf'].includes(source.type)}
  function validPin(pin){return pin&&typeof pin.id==='string'&&typeof pin.answer==='string'&&typeof pin.query==='string'&&Array.isArray(pin.sources)&&pin.sources.every(validSource)&&Number.isFinite(pin.createdAt)}
  function createKnowledgeBackup(items,pins=[]){return {version:3,items:items.filter(validItem).map(item=>({...item})),pins:pins.filter(validPin).map(pin=>({...pin,sources:pin.sources.map(source=>({...source}))}))}}
  function validateKnowledgeBackup(payload){if(!payload||![1,2,3].includes(payload.version))throw new Error('unsupported version');if(!Array.isArray(payload.items)||!payload.items.every(validItem))throw new Error('invalid backup');const pins=payload.version===3?payload.pins:[];if(!Array.isArray(pins)||!pins.every(validPin))throw new Error('invalid backup');return {version:payload.version,items:payload.items.map(item=>({...item})),pins:pins.map(pin=>({...pin,sources:pin.sources.map(source=>({...source}))}))}}
  return {createKnowledgeBackup,validateKnowledgeBackup};
});
