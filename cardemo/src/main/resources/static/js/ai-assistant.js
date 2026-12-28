import { $, init, api, action, icon, esc, name, photo, money } from './portal.js'

init(async () => {
  const questions = [
    '我想租一辆经济型轿车',
    '多日用车怎么选套餐更划算？',
    '三种保险保障有什么区别？',
    '如何修改或退订订单？',
  ]
  $('prompts').innerHTML = questions
    .map((q) => `<button class="row panel">${q}${icon('arrowRight')}</button>`)
    .join('')
  $('send').innerHTML = icon('send', 16) + '发送'
  $('mode').textContent = '请勿输入个人隐私信息，价格以订单为准'
  const messages = $('messages')
  function send(text) {
    if (!text || $('send').disabled) return
    action($('send'), async () => {
      $('message').value = ''
      messages.insertAdjacentHTML(
        'beforeend',
        `<p class="question">${esc(text)}</p><article class="answer">${icon('brand', 28)}<div>正在查询…</div></article>`,
      )
      const target = messages.lastElementChild.lastElementChild
      target.scrollIntoView({ block: 'nearest' })
      try {
        const response = await api('ai/chat', 'POST', { message: text })
        const c = response.car
        target.innerHTML = `<div>${esc(response.text)}</div>${
          c
            ? `<a class="panel suggest" href="detail.html?car=${c.id}">
          ${photo(c)}<div><h3>${name(c)}</h3><small>${c.seats}座 | ${esc(c.engine)} | ${esc(c.category)} | ${esc(c.transmission)}</small>
          <b class="gold">${money(c.dailyPrice)}/天</b></div><span class="btn light small">查看详情</span></a>`
            : ''
        }`
        $('mode').textContent = 'CAR 易租车　·　' + response.mode + '　·　价格以订单为准'
      } catch (error) {
        target.textContent = error.message
        $('message').value = text
      }
      window.scrollTo({ top: document.body.scrollHeight, behavior: 'smooth' })
      $('message').focus()
    })
  }
  $('chat').onsubmit = (e) => {
    e.preventDefault()
    send($('message').value.trim())
  }
  $('message').onkeydown = (e) => {
    if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
      e.preventDefault()
      $('chat').requestSubmit()
    }
  }
  $('prompts')
    .querySelectorAll('button')
    .forEach((b, i) => (b.onclick = () => send(questions[i])))
})
