(function(root,factory){root.MiraStorage=factory()})(typeof globalThis!=='undefined'?globalThis:this,function(){
  const DB_NAME='mira-pwa';
  const dbp=new Promise((resolve,reject)=>{const r=indexedDB.open(DB_NAME,2);r.onupgradeneeded=()=>{const db=r.result;if(!db.objectStoreNames.contains('items'))db.createObjectStore('items',{keyPath:'id'});if(!db.objectStoreNames.contains('chat'))db.createObjectStore('chat',{keyPath:'id'})};r.onsuccess=()=>resolve(r.result);r.onerror=()=>reject(r.error)});
  async function getAll(store){const db=await dbp;return new Promise((resolve,reject)=>{const r=db.transaction(store).objectStore(store).getAll();r.onsuccess=()=>resolve(r.result);r.onerror=()=>reject(r.error)})}
  async function put(store,value){const db=await dbp;return new Promise((resolve,reject)=>{const r=db.transaction(store,'readwrite').objectStore(store).put(value);r.onsuccess=()=>resolve();r.onerror=()=>reject(r.error)})}
  async function clear(store){const db=await dbp;return new Promise((resolve,reject)=>{const r=db.transaction(store,'readwrite').objectStore(store).clear();r.onsuccess=()=>resolve();r.onerror=()=>reject(r.error)})}
  return {listItems:()=>getAll('items'),putItem:value=>put('items',value),listChat:async()=>MiraChat.trimHistory(await getAll('chat')),appendChat:value=>put('chat',value),clearChat:()=>clear('chat')};
});
