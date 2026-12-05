const assert=require('node:assert/strict');
const ui=require('./chat-ui.js');
class El{constructor(tag){this.tagName=tag;this.children=[];this.dataset={};this.attributes={};this.textContent='';this.className=''}append(...xs){this.children.push(...xs)}setAttribute(k,v){this.attributes[k]=v}}
const doc={createElement:tag=>new El(tag)};
const user=ui.renderMessage({role:'user',text:'<img onerror=alert(1)>',metadata:{}},doc);
assert.match(user.className,/user/);assert.equal(user.textContent,'<img onerror=alert(1)>');assert.equal(user.children.length,0);
const mira=ui.renderMessage({role:'mira',text:'ตอบค่ะ',metadata:{}},doc);assert.match(mira.className,/mira/);
const sources=ui.renderSources([{itemId:'n1',type:'note',title:'โน้ต',snippet:'ip vm'}],'ipvm',doc);
assert.equal(sources.children[0].dataset.itemId,'n1');
assert.equal(sources.children[0].dataset.sourceTitle,'โน้ต');assert.equal(sources.children[0].dataset.sourceSnippet,'ip vm');
const suggestions=ui.renderSuggestions(['ดูรายละเอียด','ค้นคำใกล้เคียง'],doc);assert.equal(suggestions.children.length,2);assert.equal(suggestions.children[0].dataset.suggestion,'ดูรายละเอียด');
const typing=ui.createTyping(doc);assert.equal(typing.attributes['aria-label'],'MIRA กำลังค้นหา');assert.equal(typing.children.length,3);
assert.equal(ui.remainingTypingDelay(1000,1200,650),450);
assert.equal(ui.remainingTypingDelay(1000,1800,650),0);
const actions=ui.renderAnswerActions({sources:[{itemId:'n1'}]},doc);assert.deepEqual(actions.children.map(x=>x.dataset.action),['copy','pin','source']);
assert.equal(sources.children[0].tagName,'button');assert.equal(actions.children[0].tagName,'button');assert.match(typing.className,/typing/);
const noSource=ui.renderAnswerActions({sources:[]},doc);assert.deepEqual(noSource.children.map(x=>x.dataset.action),['copy','pin']);
const toast=ui.showToast('คัดลอกแล้วค่ะ',{...doc,body:{append(){}}});assert.equal(toast.attributes.role,'status');assert.equal(toast.attributes['aria-live'],'polite');
(async()=>{let copied='';assert.equal(await ui.copyText('คำตอบ',{clipboard:{writeText:async text=>{copied=text}}},doc),true);assert.equal(copied,'คำตอบ');let fallback=false;const area=new El('textarea');area.select=()=>{};area.remove=()=>{};const fallbackDoc={createElement:()=>area,body:{append(){}},execCommand:cmd=>{fallback=cmd==='copy';return true}};assert.equal(await ui.copyText('สำรอง',{clipboard:{writeText:async()=>{throw Error('denied')}}},fallbackDoc),true);assert.equal(fallback,true);console.log('chat-ui tests passed')})().catch(e=>{console.error(e);process.exit(1)});
