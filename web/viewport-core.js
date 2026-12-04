(function(root,factory){const api=factory();if(typeof module==='object'&&module.exports)module.exports=api;root.MiraViewport=api})(typeof globalThis!=='undefined'?globalThis:this,function(){
  function viewportHeight(windowLike){return Math.round(windowLike.visualViewport?.height||windowLike.innerHeight||0)}
  function bindViewportHeight(windowLike,root){const update=()=>root.style.setProperty('--app-height',`${viewportHeight(windowLike)}px`);const visualViewport=windowLike.visualViewport;visualViewport?.addEventListener('resize',update);windowLike.addEventListener?.('resize',update);update();return()=>{visualViewport?.removeEventListener('resize',update);windowLike.removeEventListener?.('resize',update)}}
  return {viewportHeight,bindViewportHeight};
});
