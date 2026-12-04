(function (root, factory) {
  const api = factory();
  if (typeof module === 'object' && module.exports) module.exports = api;
  root.MiraSearch = api;
})(typeof globalThis !== 'undefined' ? globalThis : this, function () {
  function normalize(value) {
    return String(value || '').normalize('NFKC').toLocaleLowerCase('th').replace(/[^\p{L}\p{N}._:/-]+/gu, ' ').trim();
  }

  function compact(value) {
    return normalize(value).replace(/[^\p{L}\p{N}]+/gu, '');
  }

  function phraseMatch(text, query) {
    const wanted = compact(query);
    if (!wanted) return false;
    const words = normalize(text).split(' ').filter(Boolean).map(compact);
    for (let start = 0; start < words.length; start += 1) {
      let joined = '';
      for (let end = start; end < Math.min(words.length, start + 4); end += 1) {
        joined += words[end];
        if (joined === wanted) return true;
        if (joined.length > wanted.length) break;
      }
    }
    return false;
  }

  function searchScore(text, query) {
    const haystack = normalize(text);
    const joined = compact(text);
    const normalizedQuery = normalize(query);
    const joinedQuery = compact(query);
    if (!joinedQuery) return 0;
    let score = joined.includes(joinedQuery) ? 5 : 0;
    for (const term of normalizedQuery.split(' ').filter(term => term.length > 1)) {
      if (haystack.includes(term) || joined.includes(compact(term))) score += 1;
    }
    return score;
  }

  function matchesQuery(text, query) { return searchScore(text, query) > 0; }
  function rankKnowledge(items, query) {
    const queryTokens = normalize(query).split(' ').filter(Boolean);
    return items.map((item, index) => {
      const titleScore = searchScore(item.title, query);
      const bodyScore = searchScore(item.text, query);
      const exactBody = phraseMatch(item.text, query);
      const exactTitle = phraseMatch(item.title, query);
      const words = normalize(`${item.title} ${item.text}`).split(' ').filter(Boolean);
      const nearby = queryTokens.length > 0 && queryTokens.every(term => compact(term).length >= 3 && words.some(word => compact(word).startsWith(compact(term))));
      const matchType = exactBody || exactTitle ? 'exact' : nearby ? 'nearby' : null;
      const score = exactBody ? 10000 + bodyScore : exactTitle ? 8000 + titleScore : nearby ? bodyScore + titleScore * 3 : 0;
      return { item, score, index, matchType };
    }).filter(result => result.score > 0)
      .sort((a, b) => b.score - a.score || a.index - b.index);
  }
  return { normalize, compact, phraseMatch, searchScore, matchesQuery, rankKnowledge };
});
