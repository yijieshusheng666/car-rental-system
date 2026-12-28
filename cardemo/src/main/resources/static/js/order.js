import {
  $,
  init,
  query,
  link,
  api,
  esc,
  money,
  steps,
  statusPill,
  action,
  dialog,
  empty,
  toast,
} from './portal.js'
import { plans, rentalDays } from './rental.js'

const date = (value) => value.slice(0, 16).replace('T', ' ')
function card(o) {
  const days = rentalDays(date(o.startTime).replace(' ', 'T'), date(o.endTime).replace(' ', 'T'))
  const extra =
    o.status === 1
      ? '<button class="btn light small" data-do="cancel">退订</button>'
      : o.status === 3 && !o.reviewed
        ? '<button class="btn small" data-do="review">评价</button>'
        : ''
  return `<article class="panel order">
    <img src="${esc(o.imageUrl)}" alt="${esc(o.carName)}">
    <div>${statusPill(o.status)}<h3>${esc(o.carName)}</h3><p>订单号　ORD-${o.id}</p>
      <p>租期　${date(o.startTime)} 至 ${date(o.endTime)}（${days}天）</p><p>取还门店　${esc(o.storeName)}</p></div>
    <div><strong>${money(o.totalAmount, 2)}</strong><small>${o.status === 4 ? '已退订' : '租金总额'}</small>
      <div class="tools"><button class="btn light small" data-do="info">查看详情</button>${extra}</div></div>
    </article>`
}

async function load() {
  const orders = await api('order')
  $('count').textContent = `共 ${orders.length} 个订单`
  $('orders').innerHTML =
    orders.map(card).join('') ||
    empty('还没有订单，先选一辆喜欢的车吧', '<a class="btn" href="cars.html">去选车</a>')
  document.querySelectorAll('.order').forEach((node, i) => {
    const o = orders[i]
    node.onclick = (e) => {
      const task = e.target.dataset.do
      if (!task) return
      if (task === 'info') {
        dialog(
          '订单详情 · ORD-' + o.id,
          `<div class="prose"><h3>${esc(o.carName)}　${statusPill(o.status)}</h3>
          <p>${date(o.startTime)} 至 ${date(o.endTime)}</p><p>${esc(o.storeName)} · 同店取还</p>
          <p>${esc(o.contactName)} · ${esc(o.contactPhone)}</p><p>${plans[o.plan][0]} · ${esc(o.payment)}（模拟）</p>
          <p>备注　${esc(o.remark || '无')}</p><h3>订单金额　${money(o.totalAmount, 2)}</h3></div>`,
        )
        return
      }
      const cancel = task === 'cancel'
      const box = dialog(
        cancel ? '确认退订' : '用车评价',
        `<p>${esc(o.carName)} · ORD-${o.id}</p>
        <form id="confirm">${
          cancel
            ? `<p>将模拟全额退款 ${money(o.totalAmount, 2)}，退订后车辆会重新开放预订。</p>`
            : `<label>评分<select id="rating">${[5, 4, 3, 2, 1].map((n) => `<option value="${n}">${'★'.repeat(n)}</option>`).join('')}</select></label>
        <label>评价内容<textarea id="content" rows="4" maxlength="500" required></textarea></label>`
        }
        <button class="btn block" id="apply">${cancel ? '确认退订' : '提交评价'}</button></form>`,
      )
      $('confirm').onsubmit = (e) => {
        e.preventDefault()
        action($('apply'), async () => {
          if (cancel) await api('order/cancel/' + o.id, 'PUT')
          else
            await api('review', 'POST', {
              orderId: o.id,
              rating: Number($('rating').value),
              content: $('content').value.trim(),
            })
          box.close()
          toast(cancel ? '已退订' : '评价已提交')
          await load()
        })
      }
    }
  })
}
init(() => {
  if (query.car) return location.replace(link('booking', query))
  $('steps').innerHTML = steps(query.success ? 4 : 1)
  if (query.success) {
    history.replaceState(null, '', 'order.html')
    toast('预订成功，请按时前往门店取车')
  }
  return load()
})
