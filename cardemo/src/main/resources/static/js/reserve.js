import {
  $,
  api,
  init,
  esc,
  query,
  page,
  name,
  photo,
  money,
  options,
  link,
  steps,
  action,
  terms,
  dialog,
  empty,
} from './portal.js'
import { plans, payments, dates, estimate, specs, reviews } from './rental.js'

const checkout = page === 'booking'
function contact(user) {
  $('steps').innerHTML = steps(1)
  return `<div class="panel contact"><h2>联系人信息</h2>
    <label>取车人姓名<input form="rent" required maxlength="30" autocomplete="name" id="person" placeholder="请输入姓名"></label>
    <label>手机号<input form="rent" type="tel" id="phone" inputmode="tel" required pattern="1[3-9][0-9]{9}" maxlength="11" value="${esc(user.phone)}" placeholder="11 位手机号"></label>
    <label>备注（选填）<textarea id="remark" maxlength="250" rows="2" placeholder="如有其他取车需求，请在这里填写"></textarea></label>
    <small>驾驶证请在取车时向门店出示。演示时请使用虚构信息。</small>
    <h2>支付方式</h2><div class="choices">${payments.map((label, i) => `<label><input type="radio" name="pay" value="${label}" ${!i ? 'checked' : ''}> ${label}</label>`).join('')}</div>
    <p>仅模拟支付，不会扣款。<button class="gold" id="terms">租车须知与隐私说明</button></p></div>`
}

init(async (user) => {
  const key = query.car || 'corolla'
  if (!/^[a-z0-9-]+$/i.test(key)) throw Error('车型编号无效')
  const [car, stores] = await Promise.all([api('car/' + key), api('store')])
  const selected = query.store || stores.find((s) => s.city === query.city)?.id
  const plan = ['1', '2'].includes(query.plan) ? Number(query.plan) : 0
  const list = checkout ? [] : await api('review?carId=' + car.id)
  const rating = car.reviewCount
    ? `<span class="stars">${Number(car.rating).toFixed(1)} ${'★'.repeat(Math.round(car.rating))}</span> · ${car.reviewCount} 条评价`
    : '暂无评价'
  $('vehicle').innerHTML =
    `${photo({ ...car, imageUrl: car.carKey === 'corolla' ? 'image/corolla.webp' : car.imageUrl }, 'cover')}
    <p>${name(car)} · ${esc(car.color)}</p>${
      checkout
        ? contact(user)
        : `
    <div class="tags"><span>基本保险已含</span><span>同店取还</span><span>取车前免费退订</span><span>满 7 天租金 9 折</span></div>
    <h2>车辆配置 <small>SPECIFICATIONS</small></h2><div class="specs">${specs(car)}</div>
    <h2>用户评价（${car.reviewCount}）</h2><div class="reviews">${reviews(list) || empty('暂无用车评价')}</div>`
    }`
  if (checkout) $('terms').onclick = terms
  $('reserve').innerHTML = `<h2>${name(car)}</h2><p>${esc(car.description)}</p><small>${rating}</small>
    <div class="daily">${money(car.dailyPrice)}<small>/天</small></div>
    <p>${esc(car.category)}　|　${esc(car.transmission)}　|　${car.seats} 座　|　${esc(car.engine)}</p>
    <form id="rent">
      <label>取车门店<select id="store" required>${options(
        stores.map((s) => [s.id, s.name]),
        selected,
      )}</select></label>
      <small id="hours"></small>
      <div class="pair"><label>取车时间<input type="datetime-local" required id="pickup"></label>
      <label>还车时间<input type="datetime-local" required id="return"></label></div>
      <small id="availability" role="status"></small>
      <fieldset><legend>保险服务</legend>${plans
        .map(
          ([title, price, desc], i) =>
            `<label class="plan"><input type="radio" name="plan" value="${i}" ${plan === i ? 'checked' : ''}>
          <span>${title} ${price ? '(+' + money(price) + '/天)' : '（免费）'}<small>${desc}</small></span>
          <small>${['已含', '推荐', ''][i]}</small></label>`,
        )
        .join('')}</fieldset>
      <h3>费用明细</h3><div id="cost" aria-live="polite"></div>
      <button class="btn block" id="submit">${checkout ? '确认支付（模拟）' : '立即预订'}</button>
      <a class="btn light block" href="ai-assistant.html">联系客服</a></form>`
  dates(query)
  const form = $('rent')
  const calculate = () => {
    $('hours').textContent =
      '营业时间　' + stores.find((s) => s.id === Number($('store').value)).hours + '（北京时间）'
    return estimate(car, Number(form.elements.plan.value))
  }
  let checkId = 0
  async function check() {
    const token = ++checkId
    const total = calculate()
    const start = $('pickup').value,
      end = $('return').value
    const store = stores.find((s) => s.id === Number($('store').value))
    const [open, close] = store.hours.split(' - ')
    const note = $('availability')
    const button = $('submit')
    button.disabled = true
    if (!total || !$('pickup').validity.valid || !$('return').validity.valid) {
      note.textContent = '请核对取还车时间，取车时间应晚于现在'
      return
    }
    if ([start, end].some((time) => time.slice(11) < open || time.slice(11) > close)) {
      note.textContent = '请在门店营业时间内取还车'
      return
    }
    note.textContent = '正在查询余量…'
    try {
      const list = await api('car?' + new URLSearchParams({ start, end }))
      if (token !== checkId) return
      const available = list.some((c) => c.id === car.id)
      note.textContent = available ? '' : '该时段不可租，请更换时间或车辆'
      button.disabled = !available
    } catch (error) {
      if (token === checkId) note.textContent = error.message + '，请刷新重试'
    }
  }
  form.onchange = (e) => (e.target.name === 'plan' ? calculate() : check())
  await check()
  form.onsubmit = (event) => {
    event.preventDefault()
    const total = calculate()
    if (!total || $('submit').disabled) return
    const store = Number($('store').value),
      plan = Number(form.elements.plan.value)
    const pickup = $('pickup').value,
      end = $('return').value
    if (!checkout) {
      location.href = link('booking', { car: car.id, store, plan, pickup, return: end })
      return
    }
    const payment = document.querySelector('[name=pay]:checked').value
    $('steps').innerHTML = steps(2)
    const box = dialog(
      '确认模拟支付',
      `<p>${name(car)} · ${payment}</p><h2>${money(total, 2)}</h2>
      <p>本次为演示交易，不会产生实际扣款。</p><button class="btn block" id="pay">确认并预订</button>`,
    )
    box.onclose = () => {
      $('steps').innerHTML = steps(1)
    }
    $('pay').onclick = () =>
      action($('pay'), async () => {
        await api('order/create', 'POST', {
          carId: car.id,
          storeId: store,
          plan,
          startTime: pickup,
          endTime: end,
          payment,
          totalAmount: total,
          contactName: $('person').value.trim(),
          contactPhone: $('phone').value,
          remark: $('remark').value.trim(),
        })
        location.replace('order.html?success=1')
      })
  }
})
