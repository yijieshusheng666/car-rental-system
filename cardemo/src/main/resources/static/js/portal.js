import { icon } from './icons.js'
export { icon }
export const $ = (id) => document.getElementById(id)
export const query = Object.fromEntries(new URLSearchParams(location.search))
export const page = document.body.dataset.page
export const esc = (value) =>
  String(value ?? '').replace(
    /[&<>"']/g,
    (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c],
  )
export const money = (n, digits = 0) =>
  '¥' +
  Number(n).toLocaleString('zh-CN', {
    minimumFractionDigits: digits,
    maximumFractionDigits: 2,
  })
export const link = (path, params) => path + '.html?' + new URLSearchParams(params)
export const categories = ['经济型', 'SUV', '商务型', '豪华型', 'MPV']
export const statuses = ['', '待取车', '已取车', '已完成', '已取消']
export const statusPill = (status) => `<span class="pill s${status}">${statuses[status]}</span>`
export const name = (car) => esc(car.brand + ' ' + car.model)
export const photo = (car, cls = '') =>
  `<img class="${cls}" alt="${name(car)}" src="${esc(car.imageUrl || 'image/car-economy.svg')}">`
export const unique = (items) => Array.from(new Set(items))
export const empty = (msg, actions = '') => `<div class="empty">${esc(msg)}${actions}</div>`
export const options = (list, value) =>
  list
    .map((item) => {
      const [id, label] = Array.isArray(item) ? item : [item, item]
      return `<option value="${esc(id)}" ${String(id) === String(value) ? 'selected' : ''}>${esc(label)}</option>`
    })
    .join('')

let timer
export function toast(message) {
  if ($('dialog').open) {
    let error = $('modal-error')
    if (!error) {
      error = document.createElement('p')
      error.id = 'modal-error'
      error.setAttribute('role', 'alert')
      $('dialog').append(error)
    }
    error.textContent = message
    return
  }
  clearTimeout(timer)
  $('notice').textContent = message
  $('notice').hidden = false
  timer = setTimeout(() => ($('notice').hidden = true), 3600)
}

export function dialog(title, body) {
  const box = $('dialog')
  box.innerHTML = `<div class="row"><h2 id="dialog-title">${esc(title)}</h2>
    <button type="button" aria-label="关闭" id="close">${icon('x')}</button></div>${body}`
  $('close').onclick = () => box.close()
  if (!box.open) box.showModal()
  return box
}

export function action(button, task) {
  if (button.disabled) return
  button.disabled = true
  Promise.resolve()
    .then(task)
    .catch((error) => toast(error.message))
    .finally(() => {
      button.disabled = false
    })
}

export async function api(path, method = 'GET', data) {
  const response = await fetch('/api/' + path, {
    method,
    headers: { 'Content-Type': 'application/json', 'X-Requested-With': 'Yizuche' },
    body: JSON.stringify(data),
    signal: AbortSignal.timeout(20000),
  }).catch(() => {
    throw Error('连接超时或网络异常，请稍后重试')
  })
  const result = await response.json().catch(() => ({}))
  if (response.status === 401 && page !== 'login') login()
  if (!response.ok || result.code !== 200) throw Error(result.message || '服务暂时不可用，请稍后重试')
  return result.data
}

export function login() {
  location.replace(link('login', { next: location.pathname + location.search }))
}

const brand = `<a class="brand" href="index.html">${icon('brand', 26)} CAR 易租车</a>`
const nav = {
  index: '首页',
  cars: '全部车型',
  store: '门店查询',
  'ai-assistant': 'AI 助手',
  order: '我的订单',
}
function navigation(user) {
  const active = ['detail', 'booking'].includes(page) ? 'cars' : page
  const links = Object.entries(nav)
    .map(
      ([path, label]) =>
        `<a href="${path}.html" ${path === active ? 'aria-current="page"' : ''}>${label}</a>`,
    )
    .join('')
  $('header').innerHTML = `<div class="wrap row">${brand}<nav>${links}</nav><div class="tools">
    <a href="tel:4006166666" class="hotline">400-616-6666</a>
    ${user?.admin ? '<a href="admin.html">商家后台</a>' : '<button id="help">租车须知</button>'}
    ${
      user
        ? `<a class="btn light small" href="profile.html">${icon('user', 15)}我的账户</a>`
        : '<a class="btn small" href="login.html">登录 / 注册</a>'
    }</div></div>`
  if ($('help')) $('help').onclick = terms
  if (page !== 'ai-assistant')
    $('footer').innerHTML = `<div class="wrap row"><span>© ${new Date().getFullYear()} CAR 易租车</span>
    <a href="store.html">服务网点</a><a href="ai-assistant.html">在线咨询</a><a href="tel:4006166666">400-616-6666</a></div>`
}

export function terms() {
  dialog(
    '租车须知与隐私说明',
    `<div class="prose"><h3>取还车</h3><p>请在所选门店营业时间内取还车辆，取车时需出示有效驾驶证和身份证件。所有时间均为北京时间。</p>
    <h3>费用与退订</h3><p>每 24 小时计一天，不足一天按一天计费。每单另收 20 元服务费，保险按天计算。取车前可在「我的订单」免费退订。</p>
    <h3>演示与隐私</h3><p>本系统仅用于教学。支付、保险、退款均为模拟。账号、联系信息和订单保存在项目数据库，供订单履约与管理使用。请使用虚构的测试信息。请勿在 AI 咨询中输入个人信息。</p></div>`,
  )
}

export function steps(current) {
  return `<ol class="steps">${['选择车辆', '填写订单', '支付订单', '完成预订']
    .map(
      (label, i) =>
        `<li class="${i <= current ? 'done' : ''}"><span>${i < current ? icon('check', 14) : i + 1}</span>${label}</li>`,
    )
    .join('')}</ol>`
}

export function pager(node, total, current, change, size = 6) {
  const count = Math.ceil(total / size)
  node.innerHTML =
    count <= 1
      ? ''
      : Array.from({ length: count + 2 }, (_, i) => {
          const n = i === 0 ? current - 1 : i > count ? current + 1 : i
          const label = i === 0 ? '上一页' : i > count ? '下一页' : i
          return `<button data-num="${n}" ${n < 1 || n > count ? 'disabled' : ''}
      ${current === i ? 'aria-current="page"' : ''}>${label}</button>`
        }).join('')
  node.onclick = (e) => {
    const n = e.target.dataset.num
    if (n) change(Number(n))
  }
}

export async function init(render) {
  const main = document.querySelector('main')
  main.inert = true
  main.setAttribute('aria-busy', 'true')
  const delay = setTimeout(() => {
    $('notice').hidden = false
    $('notice').textContent = '正在加载…'
  }, 350)
  try {
    const session = await api('user/session')
    const user = session.user
    if (!user && ['booking', 'profile', 'order', 'admin'].includes(page)) return login()
    if (!['admin', 'login'].includes(page)) navigation(user)
    if (page === 'admin' && !user.admin) throw Error('需要管理员权限才能访问商家后台')
    await render(user, session.demo)
  } catch (error) {
    document.querySelector('main').innerHTML = empty(
      error.message,
      '<button class="btn light" id="retry">重新加载</button><a class="gold" href="index.html">返回首页</a>',
    )
    $('retry').onclick = () => location.reload()
  } finally {
    clearTimeout(delay)
    if ($('notice').textContent === '正在加载…') $('notice').hidden = true
    main.inert = false
    main.removeAttribute('aria-busy')
  }
}
