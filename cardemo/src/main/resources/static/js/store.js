import { $, api, init, esc, empty, unique, link } from './portal.js'
init(async () => {
  const stores = await api('store')
  const cities = unique(stores.map((s) => s.city))
  $('summary').textContent = `覆盖 ${cities.length} 个城市、${stores.length} 家门店，选择附近网点取还车`
  let city = '',
    term = '',
    limit = 3,
    list = [],
    zoom = 1
  const route = (s) =>
    `<a target="_blank" rel="noopener" class="btn light small" href="https://uri.amap.com/search?keyword=${encodeURIComponent(s.address)}">查看路线</a>`
  const choose = (s) =>
    `<a class="btn small" href="${esc(link('cars', { store: s.id, city: s.city }))}">立即选车</a>`
  function focus(s) {
    document
      .querySelectorAll('.store')
      .forEach((n) => n.classList.toggle('active', Number(n.dataset.id) === s.id))
    const points = list.slice(0, limit).filter((x) => x.city === s.city)
    const positions = [
      [52, 62],
      [75, 21],
      [30, 78],
    ]
    $('markers').innerHTML = points
      .map((item, i) => {
        const [x, y] = positions[i]
        const left = 50 + (x - 50) * zoom,
          top = 50 + (y - 50) * zoom
        return `<button class="marker" data-id="${item.id}" style="left:${left}%;top:${top}%">
        <b>${i + 1}</b>${esc(item.name)}</button>${
          item.id === s.id
            ? `<div class="panel pop ${top < 42 ? 'below' : ''}" style="left:clamp(128px,${left}%,100% - 128px);top:${top}%">
        <b>${esc(s.name)}</b><p>${esc(s.address)}</p><small>${esc(s.hours)} · ${esc(s.phone)}</small><div class="tools">${route(s)}${choose(s)}</div></div>`
            : ''
        }`
      })
      .join('')
    $('map').style.backgroundSize = 'auto ' + zoom * 100 + '%'
    $('markers')
      .querySelectorAll('button')
      .forEach((btn) => (btn.onclick = () => focus(points.find((x) => x.id === Number(btn.dataset.id)))))
    for (const dir of ['in', 'out']) {
      $(dir).disabled = dir === 'in' ? zoom >= 1.4 : zoom <= 1
      $(dir).onclick = () => {
        zoom = Number((zoom + (dir === 'in' ? 0.2 : -0.2)).toFixed(1))
        focus(s)
      }
    }
  }
  function render(more = false) {
    if (!more) limit = 3
    list = stores.filter((s) => (!city || city === s.city) && (s.city + s.name + s.address).includes(term))
    if ($('sort').value) list.sort((a, b) => a.name.localeCompare(b.name, 'zh-CN'))
    $('cities').innerHTML = ['', ...cities]
      .map((c) => `<button aria-pressed="${c === city}">${esc(c || '全部城市')}</button>`)
      .join('')
    $('count').textContent = `共找到 ${list.length} 家门店`
    $('stores').innerHTML =
      list
        .slice(0, limit)
        .map(
          (s) => `<article class="store panel" data-id="${s.id}">
      <h3>${esc(s.name)}</h3><p>${esc(s.address)}</p><p>营业时间　${esc(s.hours)}　　电话　${esc(s.phone)}</p>
      <div class="row"><div class="tags"><span>同店取还</span></div><div class="tools"><button class="btn light small">查看地图</button>${choose(s)}</div></div>
      </article>`,
        )
        .join('') || empty('未找到门店，请更换关键词或城市')
    $('more').hidden = limit >= list.length
    $('map').hidden = !list.length
    if (list.length) focus(list[0])
    document.querySelectorAll('.store').forEach(
      (n, i) =>
        (n.onclick = (e) => {
          if (e.target.closest('a')) return
          focus(list[i])
          if (e.target.closest('button')) $('map').scrollIntoView({ block: 'center', behavior: 'smooth' })
        }),
    )
  }
  $('cities').onclick = (e) => {
    if (!e.target.matches('button')) return
    city = e.target.textContent === '全部城市' ? '' : e.target.textContent
    term = $('term').value = ''
    render()
  }
  $('more').onclick = () => {
    limit += 3
    render(true)
  }
  $('sort').onchange = () => render()
  $('store-search').onsubmit = (e) => {
    e.preventDefault()
    term = $('term').value.trim()
    city = ''
    render()
  }
  render()
})
