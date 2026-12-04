const assert=require('node:assert/strict');
const viewport=require('./viewport-core.js');
assert.equal(viewport.viewportHeight({innerHeight:900,visualViewport:{height:540}}),540);
assert.equal(viewport.viewportHeight({innerHeight:900}),900);
const listeners={};const vv={height:500,addEventListener:(name,fn)=>listeners[`vv:${name}`]=fn,removeEventListener:()=>{}};const win={innerHeight:800,visualViewport:vv,addEventListener:(name,fn)=>listeners[`win:${name}`]=fn,removeEventListener:()=>{}};let value='';const root={style:{setProperty:(name,next)=>{assert.equal(name,'--app-height');value=next}}};const stop=viewport.bindViewportHeight(win,root);assert.equal(value,'500px');vv.height=420;listeners['vv:resize']();assert.equal(value,'420px');win.visualViewport=null;listeners['win:resize']();assert.equal(value,'800px');assert.equal(typeof stop,'function');
console.log('viewport-core tests passed');
