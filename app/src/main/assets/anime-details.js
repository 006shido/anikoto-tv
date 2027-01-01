(function () {
  var title = document.querySelector('h1');
  if (!title) return null;

  var labels = ['Type', 'Premiered', 'Aired', 'Status', 'Genres', 'MAL',
    'Duration', 'Episodes', 'Studios', 'Producers'];
  var fields = {};
  function clean(value) {
    return value.replace(/&nbsp;?/gi, ' ').replace(/\s+/g, ' ').trim();
  }

  // Read the site's labeled rows without depending on their order or column.
  document.querySelectorAll('.bmeta .meta > div, .bmeta dt').forEach(function (row) {
    var text = clean(row.textContent);
    if (!text || text.length > 400) return;
    var match = /^([a-z]+)\s*:\s*(.*)$/i.exec(text);
    if (!match || !labels.includes(match[1])) return;
    var value = match[2];
    if (row.tagName === 'DT' && row.nextElementSibling &&
        row.nextElementSibling.tagName === 'DD') value = clean(row.nextElementSibling.textContent);
    if (value && !labels.some(function (label) { return value.includes(label + ':'); })) {
      fields[match[1]] = value;
    }
  });

  var summary = '';
  for (var section = title.parentElement; section && section !== document.body; section = section.parentElement) {
    var description = section.querySelector('.synopsis .content, .description, .synopsis, [itemprop=description]');
    if (description) summary = clean(description.textContent).replace(/\s*\[(?:more|less)\]\s*$/i, '');
    if (summary) break;
  }
  if (!summary) {
    var meta = document.querySelector('meta[property="og:description"]');
    if (meta) summary = clean(meta.content);
  }
  var ordered = {};
  labels.forEach(function (label) { if (fields[label]) ordered[label] = fields[label]; });

  var player = document.getElementById('player');
  var background = player && /^url\(["']?(.*?)["']?\)$/.exec(player.style.backgroundImage);
  var backdrop = '';
  if (background) {
    try { backdrop = new URL(background[1], document.baseURI).href; } catch (error) {}
  }
  var poster = document.querySelector('.binfo .poster img, img[itemprop=image]');
  var preview = document.querySelector('meta[property="og:image"]');
  return {
    summary: summary,
    fields: ordered,
    backdrop: backdrop,
    poster: poster ? poster.src : preview ? preview.content : ''
  };
})()
