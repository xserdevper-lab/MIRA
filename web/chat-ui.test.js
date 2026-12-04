const assert=require('node:assert/strict');
const ui=require('./chat-ui.js');
class El{constructor(tag){this.tagName=tag;this.children=[];this.dataset={};this.attributes={};this.textContent='';this.className=''}append(...xs){this.children.push(...xs)}setAttribute(k,v){this.attributes[k]=v}}
const doc={createElement:tag=>new El(tag)};
const user=ui.renderMessage({role:'user',text:'<img onerror=alert(1)>',metadata:{}},doc);
assert.match(user.className,/user/);assert.equal(user.textContent,'<img onerror=alert(1)>');assert.equal(user.children.length,0);
const mira=ui.renderMessage({role:'mira',text:'ตอบค่ะ',metadata:{}},doc);assert.match(mira.className,/mira/);
const sources=ui.renderSources([{itemId:'n1',type:'note',title:'โน้ต',snippet:'ip vm'}],'ipvm',doc);
assert.equal(sources.children[0].dataset.itemId,'n1');
const suggestions=ui.renderSuggestions(['ดูรายละเอียด','ค้นคำใกล้เคียง'],doc);assert.equal(suggestions.children.length,2);assert.equal(suggestions.children[0].dataset.suggestion,'ดูรายละเอียด');
const typing=ui.createTyping(doc);assert.equal(typing.attributes['aria-label'],'MIRA กำลังค้นหา');assert.equal(typing.children.length,3);
assert.equal(ui.remainingTypingDelay(1000,1200,650),450);
assert.equal(ui.remainingTypingDelay(1000,1800,650),0);
console.log('chat-ui tests passed');
