import { $, init, api, action, toast } from './portal.js'
init((user) => {
  $('username').textContent = user.username
  $('phone').textContent = user.phone || '管理员'
  $('out').onclick = () =>
    action($('out'), async () => {
      await api('user/logout', 'POST')
      location.replace('index.html')
    })
  $('password').onsubmit = (e) => {
    e.preventDefault()
    if ($('next').value !== $('repeat').value) return toast('两次输入的密码不一致')
    action($('save'), async () => {
      await api('user/password', 'PUT', { currentPassword: $('old').value, newPassword: $('next').value })
      location.replace('login.html')
    })
  }
})
