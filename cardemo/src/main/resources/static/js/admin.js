import {
  $,
  api,
  init,
  action,
  dialog,
  esc,
  icon,
  money,
  name,
  statusPill,
  pager,
  options,
  categories,
  toast,
} from './portal.js'

const tabs = { stats: '工作台', orders: '订单管理', cars: '车辆管理', reviews: '评论管理' }
let tab = 'stats',
  data = [],
  filtered = [],
  current = 1
const colors = ['#42413e', '#a08359', '#9cad9f', '#d5d0c7']
const carStatus = ['可租赁', '已租出', '维护中']
const change = (task, text) => `<button class="btn light small" data-task="${task}">${text}</button>`
const orderCols = ['订单 ID', '用户 ID', '车辆', '租赁时间', '金额', '状态']
function orderRow(o) {
  return [
    'ORD-' + o.id,
    'UID-' + o.userId,
    esc(o.carName),
    o.startTime.slice(0, 10) + ' 至 ' + o.endTime.slice(0, 10),
    money(o.totalAmount, 2),
    statusPill(o.status),
  ]
}
const table = {
  stats: [orderCols.concat('下单时间'), (o) => [...orderRow(o), esc(o.createTime.replace('T', ' '))]],
  orders: [
    orderCols.concat('门店', '操作'),
    (o) => [
      ...orderRow(o),
      esc(o.storeName),
      o.status === 1
        ? change('pickup', '确认取车') + change('cancel', '退订')
        : o.status === 2
          ? change('finish', '确认还车')
          : '—',
    ],
  ],
  cars: [
    ['车辆', '车牌号', '类型', '颜色', '日租金', '状态', '操作'],
    (c) => [
      name(c),
      esc(c.plateNumber),
      esc(c.category),
      esc(c.color),
      money(c.dailyPrice),
      carStatus[c.status],
      change('edit', '编辑') + change('delete', '删除'),
    ],
  ],
  reviews: [
    ['订单 ID', '用户', '车辆', '评分', '评价内容', '时间', '操作'],
    (r) => [
      'ORD-' + r.orderId,
      esc(r.userName),
      esc(r.carName),
      r.rating + ' 分',
      esc(r.content),
      esc(r.createTime.replace('T', ' ')),
      change('delete', '删除'),
    ],
  ],
}

function dashboard(s) {
  const metrics = [
    ['总订单数', s.totalOrders, `待取车 ${s.pendingOrders}　已完成 ${s.completedOrders}`],
    ['总营收', money(s.totalRevenue), '已完成订单合计'],
    ['车辆总数', s.totalCars, `在租 ${s.rentedCars}　空闲 ${s.availableCars}`],
    ['用户总数', s.totalUsers, `累计评价 ${s.totalReviews} 条`],
  ]
  const states = [
    ['待取车', s.pendingOrders],
    ['已取车', s.activeOrders],
    ['已完成', s.completedOrders],
    ['已取消', s.cancelledOrders],
  ]
  const percent = (n, total) => (total ? ((100 * n) / total).toFixed(1) + '%' : '0%')
  let sum = 0
  const ring = states.map(([, count], i) => {
    const start = sum
    sum += count
    return `${colors[i]} ${percent(start, s.totalOrders)} ${percent(sum, s.totalOrders)}`
  })
  const fleet = [s.availableCars, s.rentedCars, s.totalCars - s.availableCars - s.rentedCars]
  return `<div class="metrics">${metrics
    .map(
      ([label, value, note]) => `<div class="panel">
      ${label}<strong>${value}</strong><span>${note}</span></div>`,
    )
    .join('')}</div>
    <div class="charts">
      <section class="panel"><h3>订单状态分布</h3><small>各阶段订单占比</small>
      <div class="chart"><div class="donut" aria-hidden="true" style="background:${s.totalOrders ? 'conic-gradient(' + ring.join(',') + ')' : '#eee'}"></div>
      <div>${states.map(([label, n], i) => `<div class="row"><i style="background:${colors[i]}"></i>${label}<b>${n}</b>${percent(n, s.totalOrders)}</div>`).join('')}</div></div></section>
      <section class="panel"><h3>车辆状态</h3><small>当前车辆租赁与维护情况</small>
        ${fleet
          .map(
            (n, i) => `<div class="row">${carStatus[i]}<b>${n} 辆</b>${percent(n, s.totalCars)}</div>
          <div class="track"><div style="background:${colors[[2, 0, 1][i]]};width:${percent(n, s.totalCars)}"></div></div>`,
          )
          .join('')}</section>
    </div>`
}

function render(n = 1) {
  current = n
  const size = tab === 'stats' ? 5 : 10,
    offset = (n - 1) * size
  const [cols, row] = table[tab]
  $('cols').innerHTML = '<tr>' + cols.map((h) => `<th>${h}</th>`).join('') + '</tr>'
  $('rows').innerHTML =
    filtered
      .slice(offset, offset + size)
      .map(
        (item) =>
          `<tr data-id="${item.id}">${row(item)
            .map((cell) => `<td>${cell}</td>`)
            .join('')}</tr>`,
      )
      .join('') || `<tr><td colspan="${cols.length}" class="no-data">暂无记录</td></tr>`
  $('records').textContent = filtered.length
    ? `${offset + 1}–${Math.min(offset + size, filtered.length)} 条 / 共 ${filtered.length} 条`
    : '共 0 条'
  pager($('pager'), filtered.length, current, render, size)
}

let sequence = 0
async function load(key, keep = false) {
  const token = ++sequence
  const stats = key === 'stats'
  const main = document.querySelector('main')
  main.inert = true
  main.setAttribute('aria-busy', 'true')
  if ($('find')) $('find').disabled = true
  const [list, s] = await Promise.all([
    api('admin/' + (stats ? 'orders' : key)),
    stats ? api('admin/stats') : null,
  ]).finally(() => {
    if (token !== sequence) return
    main.inert = false
    main.removeAttribute('aria-busy')
    if ($('find')) $('find').disabled = false
  })
  if (token !== sequence) return
  tab = key
  data = list
  document
    .querySelectorAll('nav button')
    .forEach((b) => b.setAttribute('aria-pressed', b.dataset.key === key))
  $('title').textContent = tabs[key]
  $('report').innerHTML = stats ? dashboard(s) : ''
  $('toolbar').innerHTML = stats
    ? `<small>${new Date().toLocaleDateString()} · 更新于 ${new Date().toLocaleTimeString()}</small>`
    : key === 'cars'
      ? '<button class="btn" id="add">新增车辆</button>'
      : ''
  $('toolbar').insertAdjacentHTML('beforeend', '<button class="btn light" id="export">数据导出</button>')
  $('export').onclick = exportRows
  if ($('add')) $('add').onclick = () => edit()
  const term = keep ? $('find')?.value : ''
  $('table-head').innerHTML = stats
    ? '<h3>最近订单</h3><button class="btn light small" id="all">查看全部</button>'
    : '<h3>' +
      tabs[key] +
      '</h3><input type="search" placeholder="搜索当前列表" aria-label="搜索当前列表" id="find">'
  if (stats) $('all').onclick = () => (location.hash = 'orders')
  else {
    $('find').value = term || ''
    $('find').oninput = () => filter(1)
  }
  filter(keep ? current : 1)
}

function filter(n) {
  const term = $('find')?.value.trim().toLowerCase() || ''
  filtered = term
    ? data.filter((item) => {
        const visible = table[tab][1](item).slice(0, tab === 'stats' ? undefined : -1)
        return visible
          .join(' ')
          .replace(/<[^>]+>/g, '')
          .toLowerCase()
          .includes(esc(term))
      })
    : data
  render(Math.min(n, Math.ceil(filtered.length / 10)) || 1)
}

function exportRows() {
  const [headers, row] = table[tab]
  const text = document.createElement('div')
  function csv(cell) {
    text.innerHTML = String(cell)
    const safe = text.textContent.replace(/^[\s]*[=+@-]/, "'$&").replaceAll('"', '""')
    return '"' + safe + '"'
  }
  const rows = [headers, ...filtered.map(row)].map((r) =>
    r
      .slice(0, tab === 'stats' ? r.length : -1)
      .map(csv)
      .join(','),
  )
  const a = document.createElement('a')
  a.download = tabs[tab] + '.csv'
  a.href = URL.createObjectURL(new Blob(['\ufeff' + rows.join('\r\n')], { type: 'text/csv;charset=utf-8' }))
  a.click()
  setTimeout(() => URL.revokeObjectURL(a.href), 1000)
}

function edit(car = {}) {
  const fields = {
    brand: '品牌',
    model: '型号',
    plateNumber: '车牌号',
    color: '颜色',
    engine: '动力系统',
    dailyPrice: '日租金',
    description: '车辆简介',
    imageUrl: '图片路径（选填）',
  }
  const box = dialog(
    car.id ? '编辑车辆' : '新增车辆',
    `<form id="car-form"><div class="pair">
    ${Object.entries(fields)
      .map(
        ([
          key,
          title,
        ]) => `<label>${title}<input name="${key}" value="${esc(car[key])}" ${key === 'imageUrl' ? 'placeholder="image/cars/车型.webp"' : 'required'}
      ${key === 'dailyPrice' ? 'type="number" step="0.01" min="0.01" max="99999"' : ''}></label>`,
      )
      .join('')}
    <label>车型<select name="category">${options(categories, car.category)}</select></label>
    <label>座位数<select name="seats">${options([2, 5, 7, 9], car.seats || 5)}</select></label>
    <label>变速箱<select name="transmission">${options(['自动挡', '手动挡'], car.transmission)}</select></label>
    <label>车辆状态<select name="status" ${car.status === 1 ? 'disabled' : ''}>${options(
      car.status === 1
        ? [[1, '已租出']]
        : [
            [0, '可租赁'],
            [2, '维护中'],
          ],
      car.status,
    )}</select></label>
    </div><button class="btn block" id="save">保存</button></form>`,
  )
  $('car-form').onsubmit = (e) => {
    e.preventDefault()
    const payload = Object.fromEntries(new FormData(e.target))
    if (car.status === 1) payload.status = 1
    action($('save'), async () => {
      await api('admin/car' + (car.id ? '/' + car.id : ''), car.id ? 'PUT' : 'POST', payload)
      box.close()
      await load('cars', true)
    })
  }
}

init(async (user) => {
  $('header').innerHTML = `<div class="wide wrap row">
    <a class="brand" href="admin.html">CAR 易租车 <small class="pill s1">商家后台</small></a>
    <nav>${Object.entries(tabs)
      .map(([key, label]) => `<button data-key="${key}">${label}</button>`)
      .join('')}</nav>
    <div class="tools"><a href="profile.html">${icon('user')} ${esc(user.username)}</a><a class="btn light small" href="index.html">返回前台</a></div></div>`
  document.querySelector('nav').onclick = (e) => {
    if (e.target.dataset.key) location.hash = e.target.dataset.key
  }
  $('rows').onclick = (e) => {
    const task = e.target.dataset.task
    if (!task) return
    const item = data.find((x) => x.id === Number(e.target.closest('tr').dataset.id))
    if (task === 'edit') return edit(item)
    const status = { pickup: 2, finish: 3, cancel: 4 }[task]
    const key = tab
    const box = dialog(
      e.target.textContent,
      `<p>确认对编号 ${item.id} 执行“${e.target.textContent}”操作？</p>
      <button class="btn block" id="apply">确认</button>`,
    )
    $('apply').onclick = () =>
      action($('apply'), async () => {
        if (status) await api('admin/order/' + item.id + '/status?status=' + status, 'PUT')
        else await api('admin/' + (key === 'cars' ? 'car' : 'review') + '/' + item.id, 'DELETE')
        box.close()
        await load(key, true)
      })
  }
  const refresh = () => load(Object.hasOwn(tabs, location.hash.slice(1)) ? location.hash.slice(1) : 'stats')
  window.onhashchange = () => refresh().catch((e) => toast(e.message))
  await refresh()
})
