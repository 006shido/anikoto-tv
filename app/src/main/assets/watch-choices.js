(function () {
  var episodes = Array.from(document.querySelectorAll('#w-episodes a[data-num],#w-episodes .episodes a'));
  var servers = Array.from(document.querySelectorAll('#w-servers li[data-ep-id],#w-servers li[data-link-id]'));
  function label(node) {
    return node.textContent.trim().replace(/\s+/g, ' ').slice(0, 160);
  }
  return {
    episodes: episodes.map(function (episode) {
      var number = episode.getAttribute('data-num') || '';
      var title = episode.querySelector('.d-title, .ep-name');
      var name = title ? label(title) : '';
      return {
        number: number,
        slug: episode.getAttribute('data-slug') || '',
        id: episode.getAttribute('data-id') || episode.getAttribute('data-ep-id') || '',
        label: number ? 'Episode ' + number + (name && !/^Episode /i.test(name) ? ' • ' + name : '') : label(episode),
        active: episode.classList.contains('active'),
        filler: !!episode.closest('.filler, [data-filler="1"], [data-filler="true"]')
      };
    }),
    servers: servers.filter(function (server) {
      return !window.__tvPreviousServerRows || !window.__tvPreviousServerRows.includes(server);
    }).map(function (server) {
      var type = server.closest('.type[data-type]');
      return {
        id: server.getAttribute('data-ep-id') || server.getAttribute('data-id') || '',
        index: servers.indexOf(server),
        label: label(server),
        group: type ? type.getAttribute('data-type').toUpperCase() : 'OTHER'
      };
    })
  };
})()
