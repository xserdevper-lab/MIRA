(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraTheme=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  const CHAT_PRESETS={user:['#E9E9EC','#202124','#315EFB','#13A463','#7C4DFF','#FFB000'],mira:['#FF0034','#202124','#315EFB','#13A463','#7C4DFF','#F06D35']};
  const DEFAULT_THEME={user:'#E9E9EC',mira:'#FF0034'};const KEY='mira-chat-theme';
  function readableTextColor(hex){const rgb=[1,3,5].map(i=>parseInt(hex.slice(i,i+2),16)/255).map(v=>v<=.04045?v/12.92:((v+.055)/1.055)**2.4);const luminance=.2126*rgb[0]+.7152*rgb[1]+.0722*rgb[2];return (luminance+.05)/.05 >= 1.05/(luminance+.05)?'#000000':'#FFFFFF'}
  function valid(t){return t&&CHAT_PRESETS.user.includes(t.user)&&CHAT_PRESETS.mira.includes(t.mira)}
  function loadTheme(storage){try{const parsed=JSON.parse(storage.getItem(KEY));return valid(parsed)?parsed:{...DEFAULT_THEME}}catch{return {...DEFAULT_THEME}}}
  function saveTheme(storage,theme){if(!valid(theme))throw new Error('invalid theme');storage.setItem(KEY,JSON.stringify(theme))}
  function applyTheme(root,theme){root.style.setProperty('--user-bubble',theme.user);root.style.setProperty('--user-text',readableTextColor(theme.user));root.style.setProperty('--mira-bubble',theme.mira);root.style.setProperty('--mira-text',readableTextColor(theme.mira))}
  return {CHAT_PRESETS,DEFAULT_THEME,readableTextColor,loadTheme,saveTheme,applyTheme};
});
