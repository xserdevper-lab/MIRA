(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraChatUi=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function renderMessage(record,doc=document){const el=doc.createElement('article');el.className=`message ${record.role}`;el.textContent=record.text;return el}
  function renderSources(cards,query,doc=document){const wrap=doc.createElement('div');wrap.className='source-list';cards.slice(0,3).forEach(card=>{const b=doc.createElement('button');b.className='source-card';b.dataset.itemId=card.itemId;b.dataset.query=query;const title=doc.createElement('strong');title.textContent=card.title;const snippet=doc.createElement('span');snippet.textContent=card.snippet;const meta=doc.createElement('small');meta.textContent=card.type==='pdf'?`PDF${card.pageNumber?` · หน้า ${card.pageNumber}`:''}`:'โน้ต';b.append(title,snippet,meta);wrap.append(b)});return wrap}
  function renderSuggestions(labels,doc=document){const wrap=doc.createElement('div');wrap.className='suggestions';labels.slice(0,3).forEach(label=>{const b=doc.createElement('button');b.className='suggestion-chip';b.dataset.suggestion=label;b.textContent=label;wrap.append(b)});return wrap}
  function createTyping(doc=document){const el=doc.createElement('div');el.className='message mira typing';el.setAttribute('aria-label','MIRA กำลังค้นหา');for(let i=0;i<3;i++){const dot=doc.createElement('i');el.append(dot)}return el}
  function showTyping(container,doc=document){const el=createTyping(doc);container.append(el);return el}
  function hideTyping(el){el?.remove?.()}
  function remainingTypingDelay(startedAt,now=Date.now(),minimum=650){return Math.max(0,minimum-(now-startedAt))}
  return {renderMessage,renderSources,renderSuggestions,createTyping,showTyping,hideTyping,remainingTypingDelay};
});
