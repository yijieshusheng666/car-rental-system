import {
  $,
  api,
  init,
  categories,
  esc,
  icon,
  empty,
  query,
  money,
  page,
  name,
  photo,
  pager,
  link,
  options,
  unique,
} from './portal.js'
import { dates, reviews } from './rental.js'

const home = page === 'index'
const trip = Object.fromEntries(
  ['city', 'store', 'pickup', 'return'].filter((k) => query[k]).map((k) => [k, query[k]]),
)
function card(car) {
  const url = esc(link('detail', { car: car.id, ...trip }))
  const info = home
    ? `${car.seats}座 · ${esc(car.engine)} · ${esc(car.category)}`
    : `${icon('gear', 14)} ${esc(car.transmission)} · ${car.seats}座 · ${esc(car.engine)}`
  const rating = car.reviewCount
    ? home
      ? '★'.repeat(Math.round(car.rating))
      : `★ <strong>${Number(car.rating).toFixed(1)}</strong> (${car.reviewCount})`
    : '暂无评价'
  return `<a class="panel vehicle" href="${url}">${photo(car)}
    <div class="summary"><h3>${name(car)}</h3>${home ? '' : `<p>${esc(car.description || car.category)}</p>`}<p>${info}</p></div>
    <span class="stars" aria-label="${car.rating || '暂无'} 分">${rating}</span>
    <div class="price">${money(car.dailyPrice)}<small>/天</small></div><span class="btn small ${home ? 'light' : ''}">立即预订</span></a>`
}

function chips(node, labels, pick, active = 0) {
  node.innerHTML = labels
    .map((text, i) => `<button aria-pressed="${i === active}">${esc(text)}</button>`)
    .join('')
  Array.from(node.children).forEach((button, i) => {
    button.onclick = () => {
      node.querySelector('[aria-pressed=true]')?.setAttribute('aria-pressed', false)
      button.setAttribute('aria-pressed', true)
      pick(i)
    }
  })
}

async function landing(cars) {
  const stores = await api('store')
  $('city').innerHTML = options(unique(stores.map((s) => s.city)))
  const choose = () => {
    const choices = stores.filter((s) => s.city === $('city').value)
    $('store').innerHTML = options([['', '选择网点'], ...choices.map((s) => [s.id, s.name])])
  }
  $('city').onchange = choose
  choose()
  dates()
  $('quick').action = 'cars.html'
  $('grid').addEventListener('click', (e) => {
    const target = e.target.closest('a')
    if (!target) return
    const destination = new URL(target.href)
    for (const [key, value] of new FormData($('quick'))) destination.searchParams.set(key, value)
    target.href = destination.href
  })
  const render = (i) => {
    const featured = cars.filter((c) => !i || c.category === categories[i - 1]).slice(0, 3)
    $('grid').innerHTML = featured.map(card).join('') || empty('该车型暂时无车，请选择其他车型')
  }
  chips($('types'), ['全部', ...categories], render)
  render(0)
  $('perks').innerHTML = [
    ['car', '多种车型', '通勤、商务、家庭出游'],
    ['pin', '网点密集', '机场、车站及市区取车'],
    ['shield', '全程保障', '三种保障方案可选'],
    ['tag', '价格透明', '预订前查看费用明细'],
  ]
    .map(
      ([key, title, note]) => `<div>${icon(key, 28)}<div><b>${title}</b><small>${note}</small></div></div>`,
    )
    .join('')
  const recent = await api('review').catch(() => [])
  if (recent.length)
    $('feedback').innerHTML = `<h2>用户评价</h2><div class="grid">${reviews(recent.slice(0, 3))}</div>`
}

async function catalog(cars) {
  if (trip.city || trip.store || trip.pickup) {
    const stores = await api('store')
    const selected = stores.find((s) => String(s.id) === trip.store)
    $('trip').hidden = false
    $('trip').innerHTML =
      `<span>${esc(selected?.name || trip.city)}　${esc(trip.pickup?.replace('T', ' '))} ${trip.return ? '至 ' + esc(trip.return.replace('T', ' ')) : ''}</span><a href="index.html" class="gold">更改行程</a>`
  }
  const ranges = [100, 200, 300, 500, Infinity]
  const groups = [
    ['车型', 'category', categories],
    ['日租金', 'price', ['100元以下', '100–199元', '200–299元', '300–499元', '500元及以上']],
    ['座位数', 'seats', [2, 5, 7, 9]],
    ['变速箱', 'transmission', ['自动挡', '手动挡']],
    ['品牌', 'brand', unique(cars.map((c) => c.brand))],
  ]
  const selected = {}
  let term = ''
  function show(current = 1) {
    const list = cars.filter(
      (car) =>
        (!selected.price || ranges.findIndex((max) => car.dailyPrice < max) === selected.price - 1) &&
        groups.every(
          ([, key, values]) => key === 'price' || !selected[key] || car[key] === values[selected[key] - 1],
        ) &&
        (car.brand + car.model + car.category).replaceAll(' ', '').toLowerCase().includes(term),
    )
    const sort = $('sort').value
    if (sort === 'rating') list.sort((a, b) => b.rating - a.rating)
    else if (sort) list.sort((a, b) => sort * (a.dailyPrice - b.dailyPrice))
    $('count').textContent = `共找到 ${list.length} 辆可用车辆`
    $('grid').innerHTML =
      list
        .slice((current - 1) * 6, current * 6)
        .map(card)
        .join('') || empty('没有符合条件的车辆', '<button id="clear" class="btn light">清除条件</button>')
    if ($('clear')) $('clear').onclick = () => $('search').reset()
    pager($('pager'), list.length, current, (n) => {
      show(n)
      $('count').scrollIntoView({ block: 'center' })
    })
  }
  function build(type) {
    $('filters').innerHTML = groups
      .map(([label, key]) => `<div><span>${label}</span><div id="${key}" class="chips"></div></div>`)
      .join('')
    groups.forEach(([, key, values]) => {
      selected[key] =
        key === 'category' ? ['economy', 'suv', 'business', 'luxury', 'mpv'].indexOf(type) + 1 : 0
      const labels = key === 'seats' ? values.map((v) => v + '座') : values
      chips(
        $(key),
        [key === 'price' ? '不限' : '全部', ...labels],
        (i) => {
          selected[key] = i
          show()
        },
        selected[key],
      )
    })
  }
  build(query.type)
  $('search').onsubmit = (e) => {
    e.preventDefault()
    term = $('keyword').value.replaceAll(' ', '').toLowerCase()
    show()
  }
  $('sort').onchange = () => show()
  $('search').onreset = () => {
    term = ''
    $('sort').value = ''
    build()
    show()
  }
  show()
}

init(async () => {
  const range =
    trip.pickup && trip.return ? '?' + new URLSearchParams({ start: trip.pickup, end: trip.return }) : ''
  const cars = await api('car' + range)
  return home ? landing(cars) : catalog(cars)
})
