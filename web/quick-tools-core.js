(function(root,factory){const search=typeof module==='object'&&module.exports?require('./search-core.js'):root.MiraSearch;const api=factory(search);if(typeof module==='object'&&module.exports)module.exports=api;root.MiraQuickTools=api})(typeof globalThis!=='undefined'?globalThis:this,function(search){
  function upsertRecent(records,query,createdAt,limit=20){const key=search.compact(query);return [{id:key,query,normalizedQuery:key,createdAt},...records.filter(record=>record.normalizedQuery!==key&&search.compact(record.query)!==key)].sort((a,b)=>b.createdAt-a.createdAt).slice(0,limit)}
  function oldestIdsToPrune(records,limit){return [...records].sort((a,b)=>a.createdAt-b.createdAt).slice(0,Math.max(0,records.length-limit)).map(record=>record.id)}
  return {upsertRecent,oldestIdsToPrune};
});
