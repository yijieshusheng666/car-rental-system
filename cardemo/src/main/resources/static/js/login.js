import { $, init, api, action, icon, query, terms } from './portal.js'

init((user, demo) => {
  $('features').innerHTML = [
    ['car', '多款车型，任意选择'],
    ['shield', '全程保障，安心无忧'],
    ['tag', '价格透明，费用清晰'],
  ]
    .map(([key, text]) => `<li>${icon(key)} ${text}</li>`)
    .join('')
  $('terms').onclick = terms
  const modes = demo ? ['验证码登录', '密码登录'] : ['密码登录', '账号注册']
  const phone = `<label>手机号码<input type="tel" id="phone" autocomplete="tel" required pattern="1[3-9][0-9]{9}" maxlength="11" placeholder="请输入手机号码"></label>`
  function show(mode) {
    const register = mode === '账号注册',
      sms = mode === '验证码登录'
    $('title').textContent = register ? mode : '账号登录'
    $('methods').innerHTML = modes
      .map((text) => `<button aria-pressed="${mode === text}">${text}</button>`)
      .join('')
    $('methods').onclick = (e) => {
      if (e.target.matches('button')) show(e.target.textContent)
    }
    $('error').textContent = ''
    $('fields').innerHTML = sms
      ? `${phone}<label for="code">验证码</label><div class="code">
      <input id="code" required inputmode="numeric" autocomplete="one-time-code" pattern="[0-9]{6}" maxlength="6" placeholder="请输入 6 位验证码">
      <button type="button" class="gold" id="send">获取验证码</button></div><small id="hint">仅供演示账号 13800000000 使用</small>`
      : `<label>${register ? '用户名' : '账号'}<input id="account" required maxlength="32" autocomplete="username"
        placeholder="${register ? '2–24 位中文、字母、数字或下划线' : '用户名或手机号'}"></label>${register ? phone : ''}
       <label>密码<input type="password" autocomplete="${register ? 'new-password' : 'current-password'}" required minlength="8" maxlength="64" id="password" placeholder="请输入至少 8 位密码"></label>`
    if (sms) {
      $('phone').value = '13800000000'
      $('send').onclick = () =>
        action($('send'), async () => {
          const code = await api('user/code', 'POST', { phone: $('phone').value })
          $('hint').textContent = '演示验证码 ' + code + '，5 分钟内有效'
        })
    }
    $('submit').textContent = register ? '注册并登录' : '登录'
    $('switch').innerHTML = register
      ? '已有账号？<button type="button" class="gold">去登录</button>'
      : '还没有账号？<button type="button" class="gold">立即注册</button>'
    $('switch').querySelector('button').onclick = () => show(register ? '密码登录' : '账号注册')
    $('login').onsubmit = (e) => {
      e.preventDefault()
      action($('submit'), async () => {
        const data = sms
          ? { phone: $('phone').value, code: $('code').value }
          : { account: $('account').value.trim(), password: $('password').value, phone: $('phone')?.value }
        try {
          const logged = await api('user/' + (register ? 'register' : 'login'), 'POST', data)
          const target = new URL(query.next || (logged.admin ? 'admin.html' : 'index.html'), location.origin)
          location.replace(
            target.origin === location.origin && target.protocol === location.protocol
              ? target.href
              : 'index.html',
          )
        } catch (error) {
          $('error').textContent = error.message
        }
      })
    }
  }
  show(modes[0])
})
