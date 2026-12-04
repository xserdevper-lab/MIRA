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
  return { normalize, compact, searchScore, matchesQuery };
});
