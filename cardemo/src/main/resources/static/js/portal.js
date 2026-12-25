/* ==========================================================================
   易租车 · 门户公共脚本
   统一注入：顶部导航 / 页脚 / 右下角悬浮客服；提供线性图标与 Toast
   ========================================================================== */
(function () {
  'use strict';

  /* ---------- 极简单色线性图标（1.8px 线宽） ---------- */
  var ICONS = {
    phone: '<path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.12.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.58 2.81.7A2 2 0 0 1 22 16.92z"/>',
    headset: '<path d="M3 18v-6a9 9 0 0 1 18 0v6"/><path d="M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z"/>',
    search: '<circle cx="11" cy="11" r="8"/><path d="m21 21-4.35-4.35"/>',
    pin: '<path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>',
    calendar: '<rect x="3" y="4" width="18" height="18" rx="2"/><path d="M16 2v4M8 2v4M3 10h18"/>',
    clock: '<circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/>',
    user: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
    users: '<path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>',
    star: '<polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>',
    check: '<path d="M20 6 9 17l-5-5"/>',
    checkCircle: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><path d="m22 4-10 10.01-3-3"/>',
    chevronDown: '<path d="m6 9 6 6 6-6"/>',
    chevronRight: '<path d="m9 18 6-6-6-6"/>',
    arrowRight: '<path d="M5 12h14M13 5l7 7-7 7"/>',
    car: '<path d="M3 16v-3l2-5h14l2 5v3"/><path d="M3 16h18"/><circle cx="7" cy="17" r="2"/><circle cx="17" cy="17" r="2"/><path d="M5 12h14"/>',
    shield: '<path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>',
    card: '<rect x="2" y="5" width="20" height="14" rx="2"/><path d="M2 10h20"/>',
    tag: '<path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><circle cx="7" cy="7" r="1.5"/>',
    filter: '<path d="M22 3H2l8 9.46V19l4 2v-8.54L22 3z"/>',
    lock: '<rect x="3" y="11" width="18" height="11" rx="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/>',
    logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><path d="m16 17 5-5-5-5"/><path d="M21 12H9"/>',
    edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/>',
    trash: '<path d="M3 6h18"/><path d="M8 6V4h8v2"/><path d="M19 6l-1 14H6L5 6"/>',
    plus: '<path d="M12 5v14M5 12h14"/>',
    x: '<path d="M18 6 6 18M6 6l12 12"/>',
    menu: '<path d="M3 12h18M3 6h18M3 18h18"/>',
    refresh: '<path d="M21 12a9 9 0 1 1-3-6.7"/><path d="M21 3v6h-6"/>',
    file: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6"/><path d="M8 13h8M8 17h8"/>',
    zap: '<polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>',
    map: '<polygon points="1 6 1 22 8 18 16 22 23 18 23 2 16 6 8 2 1 6"/><path d="M8 2v16M16 6v16"/>',
    grid: '<rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/>',
    message: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>',
    send: '<path d="M22 2 11 13"/><path d="M22 2 15 22l-4-9-9-4 20-7z"/>',
    info: '<circle cx="12" cy="12" r="10"/><path d="M12 16v-4M12 8h.01"/>',
    alert: '<path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><path d="M12 9v4M12 17h.01"/>',
    gauge: '<path d="M12 14 16 10"/><path d="M3.34 19a10 10 0 1 1 17.32 0"/>',
    wallet: '<path d="M20 12V8H6a2 2 0 0 1-2-2c0-1.1.9-2 2-2h12v4"/><path d="M4 6v12a2 2 0 0 0 2 2h14v-4"/><path d="M18 12a2 2 0 0 0 0 4h4v-4z"/>',
    thumbsUp: '<path d="M14 9V5a3 3 0 0 0-3-3l-4 9v11h11.28a2 2 0 0 0 2-1.7l1.38-9a2 2 0 0 0-2-2.3zM7 22H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3"/>',
    key: '<circle cx="7.5" cy="15.5" r="5.5"/><path d="m21 2-9.6 9.6"/><path d="m15.5 7.5 3 3L22 7l-3-3"/>',
    box: '<path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><path d="m3.3 7 8.7 5 8.7-5M12 22V12"/>'
  };

  function icon(name, size) {
    var s = size || 18;
    return '<svg class="ico" width="' + s + '" height="' + s + '" viewBox="0 0 24 24" fill="none" ' +
      'stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
      (ICONS[name] || '') + '</svg>';
  }

  /* ---------- 导航配置 ---------- */
  var NAV = [
    { key: 'index', href: 'index.html', label: '首页' },
    { key: 'cars', href: 'cars.html', label: '全部车型' },
    { key: 'store', href: 'store.html', label: '门店查询' },
    { key: 'ai', href: 'ai-assistant.html', label: 'AI 助手' },
    { key: 'order', href: 'order.html', label: '我的订单' }
  ];

  function currentUser() {
    try { return JSON.parse(localStorage.getItem('carCurrentUser') || 'null'); }
    catch (e) { return null; }
  }

  function buildNav(activeKey) {
    var user = currentUser();
    var menu = NAV.map(function (item) {
      var cls = item.key === activeKey ? ' class="active"' : '';
      return '<a href="' + item.href + '"' + cls + '>' + item.label + '</a>';
    }).join('');

    var account = user
      ? '<a class="nav-user" href="profile.html" title="个人中心">' +
          '<img src="image/卡通头像.png" alt="">' +
          '<span>' + escapeHtml(user.username || '我的') + '</span>' +
        '</a>'
      : '<a class="nav-btn" href="login.html">登录 / 注册</a>';

    return '' +
      '<header class="site-nav">' +
        '<div class="nav-inner">' +
          '<a class="brand" href="index.html">' +
            '<span class="brand-mark">CAR</span>' +
            '<span class="brand-name">易租车</span>' +
          '</a>' +
          '<nav class="nav-menu">' + menu + '</nav>' +
          '<div class="nav-right">' +
            account +
            '<span class="hotline">' + icon('phone', 14) + '400-616-6666</span>' +
            '<a class="nav-lang" href="javascript:void(0)" data-lang>English</a>' +
          '</div>' +
        '</div>' +
      '</header>';
  }

  function buildFooter() {
    return '' +
      '<footer class="site-footer">' +
        '<div class="footer-grid">' +
          '<div class="footer-brand">' +
            '<a class="brand" href="index.html">' +
              '<span class="brand-mark">CAR</span>' +
              '<span class="brand-name">易租车</span>' +
            '</a>' +
            '<p>覆盖全国 200+ 城市、1000+ 门店，提供经济型到豪华型的全系车型，透明计价，全程保障。</p>' +
          '</div>' +
          '<div><h4>租车服务</h4>' +
            '<a href="cars.html">全部车型</a>' +
            '<a href="store.html">门店查询</a>' +
            '<a href="ai-assistant.html">AI 选车助手</a>' +
            '<a href="order.html">我的订单</a>' +
          '</div>' +
          '<div><h4>用户中心</h4>' +
            '<a href="login.html">登录 / 注册</a>' +
            '<a href="profile.html">个人中心</a>' +
            '<a href="admin.html">商家后台</a>' +
          '</div>' +
          '<div><h4>联系我们</h4>' +
            '<a href="javascript:void(0)">客服热线 400-616-6666</a>' +
            '<a href="javascript:void(0)">服务时间 08:00 - 22:00</a>' +
            '<a href="javascript:void(0)">商务合作 bd@yizuche.com</a>' +
          '</div>' +
        '</div>' +
        '<div class="footer-bottom">' +
          '<span>© 2026 易租车 · 租车系统演示项目</span>' +
          '<span>价格透明 · 全程保障 · 随时取还</span>' +
        '</div>' +
      '</footer>';
  }

  function buildFloat() {
    return '' +
      '<div class="cs-float">' +
        '<div class="cs-panel" id="csPanel">' +
          '<h5>在线客服</h5>' +
          '<p>工作日 08:00 - 22:00 为您服务</p>' +
          '<div class="cs-num">400-616-6666</div>' +
          '<a class="btn btn-yellow btn-block btn-sm" href="ai-assistant.html">咨询 AI 助手</a>' +
        '</div>' +
        '<button class="cs-btn" id="csBtn" type="button" aria-label="在线客服">' + icon('headset', 24) + '</button>' +
      '</div>';
  }

  function escapeHtml(str) {
    return String(str).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }

  /* ---------- Toast ---------- */
  function toast(message, type) {
    var wrap = document.querySelector('.toast-wrap');
    if (!wrap) {
      wrap = document.createElement('div');
      wrap.className = 'toast-wrap';
      document.body.appendChild(wrap);
    }
    var el = document.createElement('div');
    var kind = type === 'error' ? 'err' : (type === 'info' ? 'info' : 'ok');
    el.className = 'toast ' + kind;
    el.innerHTML = icon(kind === 'err' ? 'alert' : (kind === 'info' ? 'info' : 'checkCircle'), 16) +
      '<span>' + escapeHtml(message) + '</span>';
    wrap.appendChild(el);
    setTimeout(function () {
      el.style.opacity = '0';
      el.style.transition = 'opacity .25s';
      setTimeout(function () { el.remove(); }, 260);
    }, 2400);
  }

  /* ---------- 初始化 ---------- */
  // 导航在 body 刚开始解析时插入，避免首屏闪烁；页脚与悬浮客服等文档解析完成后再插入
  function initNav() {
    var active = document.body.getAttribute('data-nav') || '';
    if (!document.body.hasAttribute('data-no-nav') && !document.querySelector('.site-nav')) {
      document.body.insertAdjacentHTML('afterbegin', buildNav(active));
    }

    var lang = document.querySelector('[data-lang]');
    if (lang) {
      lang.addEventListener('click', function () {
        toast('当前仅提供简体中文版本', 'info');
      });
    }
  }

  function initTail() {
    // 聊天页、后台页等全屏应用不需要页脚
    if (!document.body.hasAttribute('data-no-footer') && !document.querySelector('.site-footer')) {
      document.body.insertAdjacentHTML('beforeend', buildFooter());
    }
    if (!document.querySelector('.cs-float')) {
      document.body.insertAdjacentHTML('beforeend', buildFloat());
    }

    var csBtn = document.getElementById('csBtn');
    var csPanel = document.getElementById('csPanel');
    if (csBtn && csPanel) {
      csBtn.addEventListener('click', function (e) {
        e.stopPropagation();
        csPanel.classList.toggle('show');
      });
      document.addEventListener('click', function (e) {
        if (!csPanel.contains(e.target)) csPanel.classList.remove('show');
      });
    }
  }

  window.Portal = {
    icon: icon,
    toast: toast,
    currentUser: currentUser,
    escapeHtml: escapeHtml
  };

  if (document.body) {
    initNav();
    if (document.readyState === 'loading') {
      document.addEventListener('DOMContentLoaded', initTail);
    } else {
      initTail();
    }
  } else {
    document.addEventListener('DOMContentLoaded', function () {
      initNav();
      initTail();
    });
  }
})();
