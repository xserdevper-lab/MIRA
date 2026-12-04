(function (root, factory) {
  const search = typeof module === 'object' && module.exports ? require('./search-core.js') : root.MiraSearch;
  const api = factory(search);
  if (typeof module === 'object' && module.exports) module.exports = api;
  root.MiraAnswer = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function (search) {
  const allowedSuggestions = ['ดูรายละเอียด','ดูแหล่งข้อมูลทั้งหมด','ค้นคำใกล้เคียง'];
  function matchingSnippet(item, query) {
    const lines = String(item.text || '').split(/\n+/).map(s => s.trim()).filter(Boolean);
    return lines.map((line,index)=>({line,index,exact:search.phraseMatch(line,query),score:search.searchScore(line,query)}))
      .filter(entry=>entry.score>0).sort((a,b)=>Number(b.exact)-Number(a.exact)||b.score-a.score||a.index-b.index)[0]?.line || lines[0] || '';
  }
  function buildAnswerModel(items, query) {
    const ranked = search.rankKnowledge(items, query);
    if (!ranked.length) return {status:'empty',answer:'ไม่พบข้อมูลที่ตรงกัน',sources:[],suggestions:['ค้นคำใกล้เคียง']};
    const selected = ranked.some(result=>result.matchType==='exact') ? ranked.filter(result=>result.matchType==='exact') : ranked;
    const sources = selected.slice(0,3).map(({item}) => ({
      itemId:item.id, type:item.type, title:item.title,
      snippet:matchingSnippet(item, query),
      ...(item.pageNumber == null ? {} : {pageNumber:item.pageNumber}),
    }));
    const suggestions = [allowedSuggestions[0]];
    if (selected.length > 1) suggestions.push(allowedSuggestions[1]);
    suggestions.push(allowedSuggestions[2]);
    const matchType=selected[0].matchType;const answer=matchType==='nearby'?`พบข้อมูลใกล้เคียง: ${sources[0].snippet}`:sources[0].snippet;
    return {status:'found',answer,sources,suggestions,matchType};
  }
  return { buildAnswerModel };
});
