import { $, esc, money, icon } from './portal.js'

export const plans = [
  ['基本保险', 0, '基础车辆保障'],
  ['全面保障', 30, '增加车损和第三方责任保障'],
  ['尊享保障', 50, '含全面保障、意外保障与道路救援'],
]
export const payments = ['微信支付', '支付宝', '银行卡']
const DAY = 86400000
const local = (time) => new Date(time + 8 * 3600000).toISOString().slice(0, 16)
const utc = (time) => Date.parse(time + '+08:00')
export function dates(params = {}) {
  const start = $('pickup'),
    end = $('return')
  start.min = local(Date.now() + 60000)
  start.value = params.pickup || local(Date.now() + DAY).slice(0, 10) + 'T10:00'
  if (!start.value) start.value = local(Date.now() + DAY).slice(0, 10) + 'T10:00'
  end.value = params.return || local(utc(start.value) + 2 * DAY)
  function update() {
    if (!start.value) return
    end.min = local(utc(start.value) + 60000)
    end.max = local(utc(start.value) + 90 * DAY)
    if (end.value <= start.value) end.value = local(utc(start.value) + DAY)
  }
  update()
  start.addEventListener('change', update)
}

export function rentalDays(start, end) {
  return Math.ceil((utc(end) - utc(start)) / DAY)
}

export function estimate(car, plan) {
  const days = rentalDays($('pickup').value, $('return').value)
  if (!(days > 0 && days <= 90)) {
    $('cost').textContent = '请确认取还车时间，最长可租 90 天'
    return
  }
  const rent = Math.round(car.dailyPrice * 100) * days
  const discount = days >= 7 ? Math.round(rent / 10) : 0
  const insurance = plans[plan][1] * days
  const total = (rent - discount + (insurance + 20) * 100) / 100
  $('cost').innerHTML =
    `<div>车辆租金（${money(car.dailyPrice)} × ${days} 天）<b>${money(rent / 100)}</b></div>
    ${discount ? `<div class="gold">连续租满 7 天优惠<b>−${money(discount / 100)}</b></div>` : ''}
    <div>${plans[plan][0]}<b>${money(insurance)}</b></div><div>平台服务费<b>¥20</b></div>
    <div class="total">应付总额<strong>${money(total)}</strong></div>`
  return total
}
export function reviews(list) {
  return list
    .map(
      (r) => `<article class="panel review">
    <div class="row"><b>${esc(r.userName)} · ${esc(r.carName)}</b><span class="stars">${'★'.repeat(r.rating)}</span></div>
    <p>${esc(r.content)}</p><small>${esc(r.createTime.slice(0, 10))}</small></article>`,
    )
    .join('')
}

export function specs(car) {
  return [
    [car.engine, '动力系统', 'gauge'],
    [car.transmission, '变速箱', 'gear'],
    [car.seats + ' 座', '乘员数', 'users'],
    [car.category, '车辆类型', 'car'],
    [car.color, '车身颜色', 'tag'],
    ['同店取还', '取还方式', 'pin'],
    ['基本保险', '基础保障', 'shield'],
    ['按日计费', '计价方式', 'clock'],
  ]
    .map(
      ([value, label, key]) =>
        `<div class="panel">${icon(key, 23)}<div>${esc(value)}<small>${label}</small></div></div>`,
    )
    .join('')
}
