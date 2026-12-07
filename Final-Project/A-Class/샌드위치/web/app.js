'use strict';
/*
 * 서브웨이 주문 웹 앱 화면.
 * 가격·규칙 판단은 서버(Java 도메인)가 하고, 이 파일은 선택을 모아 보내고 결과를 보여주기만 한다.
 */

const $app = document.getElementById('app');
const $modal = document.getElementById('modal');
const $toast = document.getElementById('toast');

const won = n => Number(n).toLocaleString('ko-KR') + '원';
const esc = s => String(s ?? '').replace(/[&<>"']/g,
  c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const stateClass = s => 's-' + String(s).replace(/\s/g, '');

const state = {
  session: null,
  menu: null,
  tab: 'menu',
  builder: null,
  cart: { items: [], total: 0 },
  me: null,
  orders: [],
  storeScope: 'active',
  tickets: [],
  checkout: { dining: 'DINE_IN', coupon: -1, points: 0, payment: 0 },
};

/* ---------------- 서버 통신 ---------------- */

async function api(path, params) {
  const options = {};
  if (params) {
    const body = new URLSearchParams();
    for (const [key, value] of Object.entries(params)) {
      if (Array.isArray(value)) value.forEach(v => body.append(key, v));
      else if (value !== undefined && value !== null) body.append(key, value);
    }
    options.method = 'POST';
    options.body = body;
  }
  const res = await fetch(path, options);
  const data = await res.json().catch(() => ({}));
  if (res.status === 401 && state.session) {
    state.session = null;
    render();
  }
  if (!res.ok) throw new Error(data.error || '요청에 실패했습니다.');
  return data;
}

let toastTimer;
function toast(message, isError = false) {
  $toast.textContent = message;
  $toast.className = 'toast show' + (isError ? ' error' : '');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { $toast.className = 'toast'; }, 2600);
}

/** 버튼 동작 실행: 실패하면 서버가 보낸 이유(도메인 예외 메시지)를 그대로 보여준다 */
async function run(fn) {
  try {
    await fn();
  } catch (e) {
    toast(e.message, true);
  }
}

/* ---------------- 화면 그리기 ---------------- */

function render() {
  if (!state.session) return renderLogin();
  if (state.session.role === 'staff') return renderStore();
  if (state.builder) return renderBuilder();
  return renderCustomer();
}

function topbar(title, { back = false } = {}) {
  const s = state.session;
  return `
    <header class="topbar">
      ${back ? '<button class="back" data-action="closeBuilder">← 메뉴</button>' : ''}
      <h1>${esc(title)}</h1>
      ${s ? `<span class="who">${esc(s.name)}<span class="badge-role">${esc(s.roleLabel)}</span></span>
             ${back ? '' : '<button class="logout" data-action="logout">로그아웃</button>'}` : ''}
    </header>`;
}

/* ----- 로그인 ----- */

function renderLogin() {
  $app.innerHTML = `
    <section class="hero">
      <h1>서브웨이 주문</h1>
      <p>나만의 샌드위치를 주문하고 준비 상태를 확인하세요</p>
    </section>
    <main class="content">
      <div class="section-title">테스트 계정으로 바로 시작</div>
      <div class="quick">
        <button data-action="quickLogin" data-id="lee"><b>이샌드</b>고객 · 5,000P</button>
        <button data-action="quickLogin" data-id="kim"><b>김서브</b>고객 · 0P</button>
        <button data-action="quickLogin" data-id="staff"><b>박매니저</b>매장 직원</button>
      </div>

      <div class="section-title">로그인</div>
      <div class="card">
        <div class="field"><input class="input" id="loginId" placeholder="아이디" autocomplete="username"></div>
        <button class="btn" data-action="login">로그인</button>
      </div>

      <div class="section-title">회원가입</div>
      <div class="card">
        <div class="field"><input class="input" id="signupId" placeholder="아이디 (영문·숫자 3~12자)"></div>
        <div class="field"><input class="input" id="signupName" placeholder="이름"></div>
        <button class="btn yellow" data-action="signup">가입하고 10% 쿠폰 받기</button>
      </div>

      <button class="btn ghost" data-action="guest">비회원으로 주문하기</button>
    </main>`;
}

async function afterLogin(session) {
  state.session = session;
  state.tab = 'menu';
  state.builder = null;
  state.checkout = { dining: 'DINE_IN', coupon: -1, points: 0, payment: 0 };
  if (session.role === 'staff') {
    await loadTickets();
  } else {
    state.cart = await api('/api/cart');
    render();
  }
  toast(`${session.name}님 환영합니다`);
}

/* ----- 고객: 탭 화면 ----- */

function renderCustomer() {
  const titles = { menu: '메뉴', cart: '장바구니', orders: '주문 현황', me: '내 정보' };
  const body = { menu: menuTab, cart: cartTab, orders: ordersTab, me: meTab }[state.tab]();
  const count = state.cart.items.length;
  $app.innerHTML = `
    ${topbar(titles[state.tab])}
    <main class="content">${body}</main>
    <nav class="tabbar">
      ${tabButton('menu', '🥪', '메뉴')}
      ${tabButton('cart', '🛒', '장바구니', count)}
      ${tabButton('orders', '🧾', '주문 현황')}
      ${tabButton('me', '👤', '내 정보')}
    </nav>`;
  if (state.tab === 'cart') updateCheckoutSummary();
}

function tabButton(tab, icon, label, count = 0) {
  return `<button class="${state.tab === tab ? 'active' : ''}" data-action="tab" data-tab="${tab}">
            <span class="ico">${icon}</span>${label}
            ${count ? `<span class="count">${count}</span>` : ''}
          </button>`;
}

function menuTab() {
  const m = state.menu;
  const sandwiches = m.sandwiches.map(s => `
    <div class="card tap" data-action="openBuilder" data-menu="${esc(s.name)}">
      <div class="row">
        <div class="grow">
          <div class="name">${esc(s.name)}</div>
          <div class="sub">${esc(s.fillings.join(', '))}</div>
        </div>
        <div class="price">${won(s.price15)}~</div>
      </div>
    </div>`).join('');
  const sides = m.sides.map(s => `
    <div class="card">
      <div class="row">
        <div class="grow"><div class="name">${esc(s.name)}</div><div class="sub">${esc(s.category)}</div></div>
        <div class="price">${won(s.price)}</div>
        <button class="btn small" data-action="addSide" data-name="${esc(s.name)}">담기</button>
      </div>
    </div>`).join('');
  return `
    <div class="section-title">샌드위치</div>
    <p class="hint">메뉴를 누르면 빵부터 소스까지 직접 고를 수 있어요. <span class="pick">썹픽</span>은 메뉴별 추천 조합이에요.</p>
    ${sandwiches}
    <div class="section-title">사이드 단품</div>
    ${sides}`;
}

function itemCard(item, removeIndex) {
  return `
    <div class="card">
      <div class="row">
        <div class="grow name">${esc(item.name)}</div>
        <div class="price">${won(item.price)}</div>
      </div>
      ${item.details.length ? `<ul class="details">${item.details.map(d => `<li>${esc(d)}</li>`).join('')}</ul>` : ''}
      ${removeIndex !== undefined
        ? `<div class="btn-row"><button class="btn small danger" data-action="removeItem" data-index="${removeIndex}">삭제</button></div>`
        : ''}
    </div>`;
}

function cartTab() {
  const cart = state.cart;
  if (!cart.items.length) {
    return `<div class="empty">장바구니가 비어 있어요<br><br>
              <button class="btn small" data-action="tab" data-tab="menu">메뉴 보러 가기</button></div>`;
  }
  const me = state.me;
  if (!me) return '<div class="empty">불러오는 중…</div>';
  const c = state.checkout;

  const couponOptions = me.coupons.map(cp =>
    `<option value="${cp.index}" ${cp.applicable ? '' : 'disabled'} ${c.coupon === cp.index ? 'selected' : ''}>
       ${esc(cp.name)}${cp.applicable ? ` (-${won(cp.discount)})` : ' (조건 미충족)'}
     </option>`).join('');

  const pointsField = me.member
    ? (me.canUsePoints
        ? `<div class="field"><label>포인트 사용 (보유 ${me.points.toLocaleString()}P)</label>
             <input class="input" id="points" type="number" inputmode="numeric" min="0" value="${c.points}"></div>`
        : `<p class="hint">포인트는 ${me.minUsablePoints.toLocaleString()}P 이상부터 사용할 수 있어요 (보유 ${me.points}P)</p>`)
    : '<p class="hint">비회원은 쿠폰·포인트 혜택이 없어요</p>';

  const payments = me.paymentMethods.map(p => `
    <button class="option wide ${c.payment === p.index ? 'selected' : ''}" data-action="setPayment" data-index="${p.index}">
      <span class="opt-name">${esc(p.name)}</span><span class="opt-sub">${esc(p.status)}</span>
    </button>`).join('');

  return `
    ${cart.items.map((item, i) => itemCard(item, i)).join('')}

    <div class="section-title">결제</div>
    <div class="card">
      <div class="field"><label>식사 방법</label>
        <div class="segmented">
          <button class="${c.dining === 'DINE_IN' ? 'on' : ''}" data-action="setDining" data-value="DINE_IN">매장식사</button>
          <button class="${c.dining === 'TAKE_OUT' ? 'on' : ''}" data-action="setDining" data-value="TAKE_OUT">포장</button>
        </div>
      </div>
      ${me.member ? `
        <div class="field"><label>쿠폰</label>
          <select class="select" id="coupon">
            <option value="-1">사용 안 함</option>${couponOptions}
          </select>
          ${me.coupons.length ? '' : '<p class="hint">사용할 수 있는 쿠폰이 없어요</p>'}
        </div>` : ''}
      ${pointsField}
      <div class="field"><label>결제 수단</label><div class="options">${payments}</div></div>
    </div>
    <div class="card" id="summary"></div>
    <button class="btn yellow" data-action="checkout">결제하기</button>`;
}

/** 결제 금액 미리보기 (실제 금액은 서버가 계산해서 영수증으로 돌려준다) */
function updateCheckoutSummary() {
  const box = document.getElementById('summary');
  if (!box || !state.me) return;
  const c = state.checkout;
  const total = state.cart.total;
  const coupon = state.me.coupons.find(cp => cp.index === c.coupon);
  const discount = coupon && coupon.applicable ? coupon.discount : 0;
  const points = Math.max(0, Math.min(c.points || 0, total - discount));
  box.innerHTML = `
    <div class="kv"><span>상품 합계</span><span>${won(total)}</span></div>
    <div class="kv"><span>쿠폰 할인</span><span>-${won(discount)}</span></div>
    <div class="kv"><span>포인트 사용</span><span>-${won(points)}</span></div>
    <div class="kv"><span><b>결제 예정 금액</b></span><span class="price">${won(total - discount - points)}</span></div>`;
}

function ordersTab() {
  if (!state.orders.length) return '<div class="empty">아직 주문 내역이 없어요</div>';
  return `
    <p class="hint">매장에서 제조를 시작하면 상태가 자동으로 바뀌어요.</p>
    ${state.orders.map(o => `
      <div class="card">
        <div class="row">
          <div class="grow"><div class="name">주문 #${o.id}</div><div class="sub">${esc(o.orderedAt)} · ${esc(o.diningOption)}</div></div>
          <span class="state ${stateClass(o.state)}">${esc(o.state)}</span>
        </div>
        <div class="sub" style="margin-top:8px">${esc(o.summary)}</div>
        <div class="row" style="margin-top:8px">
          <div class="grow price">${won(o.paid)}</div>
          ${o.state === '접수' ? `<button class="btn small danger" data-action="cancelOrder" data-id="${o.id}">주문 취소</button>` : ''}
        </div>
      </div>`).join('')}`;
}

function meTab() {
  const me = state.me;
  if (!me) return '<div class="empty">불러오는 중…</div>';
  const info = me.member ? `
      <div class="kv"><span>등급</span><span>${esc(me.grade)} (적립 ${me.earnPercent}%)</span></div>
      <div class="kv"><span>포인트</span><span>${me.points.toLocaleString()}P</span></div>
      <div class="kv"><span>누적 결제</span><span>${won(me.totalSpent)}</span></div>`
    : '<p class="hint">비회원은 포인트 적립과 쿠폰 혜택이 없어요. 회원가입하면 10% 할인 쿠폰을 드려요.</p>';
  const coupons = me.member
    ? (me.coupons.length ? me.coupons.map(c => `<div class="kv"><span>🎟</span><span>${esc(c.name)}</span></div>`).join('')
                         : '<p class="hint">사용할 수 있는 쿠폰이 없어요</p>')
    : '';
  const payments = me.paymentMethods.map(p => `
    <div class="card">
      <div class="row"><div class="grow"><div class="name">${esc(p.name)}</div><div class="sub">${esc(p.status)}</div></div></div>
      ${p.rechargeable ? `
        <div class="btn-row">
          <input class="input" id="charge-${p.index}" type="number" inputmode="numeric" min="1" max="${me.maxCharge}" placeholder="충전 금액">
          <button class="btn small" data-action="charge" data-index="${p.index}">충전</button>
        </div>` : ''}
    </div>`).join('');
  return `
    <div class="card">
      <div class="name">${esc(me.name)} <span class="badge-role">${esc(me.roleLabel)}</span></div>
      ${info}
    </div>
    ${me.member ? `<div class="section-title">보유 쿠폰</div><div class="card">${coupons}</div>` : ''}
    <div class="section-title">결제 수단</div>
    ${payments}`;
}

/* ----- 고객: 샌드위치 만들기 ----- */

function builderSteps() {
  return ['size', ...state.menu.steps.map(s => s.key), 'toast', 'set'];
}

function startBuilder(menuName) {
  const menu = state.menu.sandwiches.find(s => s.name === menuName);
  const picks = {};
  state.menu.steps.forEach(s => { picks[s.key] = []; });
  state.builder = { menu, step: 0, size: 'CM15', picks, toasted: true, set: '', drink: state.menu.drinks[0].name, side: '' };
  render();
  window.scrollTo(0, 0);
}

function builderPrice() {
  const b = state.builder;
  let price = b.size === 'CM15' ? b.menu.price15 : b.menu.price30;
  for (const step of state.menu.steps) {
    for (const name of b.picks[step.key]) {
      price += step.options.find(o => o.name === name).extraPrice;
    }
  }
  const set = state.menu.sets.find(s => s.key === b.set);
  const drink = state.menu.drinks.find(d => d.name === b.drink);
  return price + (set ? set.upcharge + (drink ? drink.setExtra : 0) : 0);
}

function renderBuilder() {
  const b = state.builder;
  const steps = builderSteps();
  const current = steps[b.step];
  const isLast = b.step === steps.length - 1;
  const ingredientStep = state.menu.steps.find(s => s.key === current);

  let title, body;
  if (current === 'size') {
    title = '크기';
    body = `<div class="options">
      ${optionButton('setSize', 'CM15', '15cm', won(b.menu.price15), b.size === 'CM15')}
      ${optionButton('setSize', 'CM30', '30cm', won(b.menu.price30), b.size === 'CM30')}
    </div>`;
  } else if (ingredientStep) {
    title = ingredientStep.label;
    body = ingredientBody(ingredientStep);
  } else if (current === 'toast') {
    title = '토스팅';
    body = `<div class="options">
      ${optionButton('setToast', 'true', '토스팅', '따뜻하게', b.toasted)}
      ${optionButton('setToast', 'false', '토스팅 안함', '', !b.toasted)}
    </div>`;
  } else {
    title = '세트';
    body = setBody();
  }

  const canNext = !(ingredientStep && ingredientStep.required && b.picks[current].length === 0)
               && !(current === 'set' && b.set && !b.side);

  $app.innerHTML = `
    ${topbar(b.menu.name, { back: true })}
    <main class="content">
      <div class="steps">${steps.map((_, i) => `<span class="${i <= b.step ? 'done' : ''}"></span>`).join('')}</div>
      <div class="step-head">
        <h2>${esc(title)}</h2>
        ${ingredientStep && b.menu.recommended[current].length
          ? '<button class="link" data-action="applyPick">썹픽으로 선택</button>' : ''}
      </div>
      ${body}
    </main>
    <div class="footer-bar">
      <div class="total"><span>${b.step + 1} / ${steps.length} 단계</span><b>${won(builderPrice())}</b></div>
      <div class="btn-row" style="margin-top:0">
        ${b.step > 0 ? '<button class="btn ghost" data-action="prevStep">이전</button>' : ''}
        ${isLast
          ? `<button class="btn yellow" data-action="addSandwich" ${canNext ? '' : 'disabled'}>장바구니 담기</button>`
          : `<button class="btn" data-action="nextStep" ${canNext ? '' : 'disabled'}>다음</button>`}
      </div>
    </div>`;
}

function optionButton(action, value, name, sub, selected, { disabled = false, wide = false, pick = false } = {}) {
  return `<button class="option ${selected ? 'selected' : ''} ${wide ? 'wide' : ''}"
            data-action="${action}" data-value="${esc(value)}" ${disabled ? 'disabled' : ''}>
            <span class="opt-name">${esc(name)}${pick ? '<span class="pick">썹픽</span>' : ''}</span>
            ${sub ? `<span class="opt-sub">${esc(sub)}</span>` : ''}
          </button>`;
}

function ingredientBody(step) {
  const b = state.builder;
  const chosen = b.picks[step.key];
  const recommended = b.menu.recommended[step.key];
  const full = step.maxCount > 1 && chosen.length >= step.maxCount;
  const rule = step.required ? `필수 · ${step.maxCount}개 선택`
                             : (step.maxCount === 1 ? '선택 · 1개까지' : `선택 · 최대 ${step.maxCount}개`);
  const options = step.options.map(o => optionButton('toggleIngredient', o.name, o.name,
      o.extraPrice ? `+${won(o.extraPrice)}` : '',
      chosen.includes(o.name),
      { disabled: full && !chosen.includes(o.name), pick: recommended.includes(o.name) })).join('');
  const none = !step.required
    ? optionButton('clearIngredient', '', step.maxCount === 1 ? '선택 안 함' : '모두 빼기', '', chosen.length === 0, { wide: true })
    : '';
  return `<p class="hint">${rule}${full ? ' — 최대 개수를 모두 골랐어요' : ''}</p><div class="options">${options}${none}</div>`;
}

function setBody() {
  const b = state.builder;
  const sets = state.menu.sets.map(s => optionButton('setSet', s.key, s.label, `+${won(s.upcharge)} · 16oz 음료 포함`, b.set === s.key)).join('');
  let extra = '';
  const set = state.menu.sets.find(s => s.key === b.set);
  if (set) {
    extra = `
      <div class="section-title">음료</div>
      <div class="options">${state.menu.drinks.map(d => optionButton('setDrink', d.name, d.name, d.setExtra ? `+${won(d.setExtra)}` : '', b.drink === d.name)).join('')}</div>
      <div class="section-title">${esc(set.label.replace(' 세트', ''))}</div>
      <div class="options">${set.sides.map(x => optionButton('setSide', x, x, '', b.side === x)).join('')}</div>`;
  }
  return `<div class="options">${optionButton('setSet', '', '단품', '세트 없이', !b.set)}${sets}</div>${extra}`;
}

async function addSandwich() {
  const b = state.builder;
  const params = { menu: b.menu.name, size: b.size, toasted: b.toasted, set: b.set };
  for (const key of Object.keys(b.picks)) params[key] = b.picks[key];
  if (b.set) { params.drink = b.drink; params.side = b.side; }
  state.cart = await api('/api/cart/sandwich', params);
  state.builder = null;
  state.tab = 'menu';
  render();
  toast('장바구니에 담았어요');
}

/* ----- 매장 ----- */

function renderStore() {
  const tickets = state.tickets.length ? state.tickets.map(ticketCard).join('')
    : `<div class="empty">${state.storeScope === 'active' ? '진행 중인 주문이 없어요' : '주문 내역이 없어요'}</div>`;
  $app.innerHTML = `
    ${topbar('매장 주문 관리')}
    <main class="content">
      <div class="segmented">
        <button class="${state.storeScope === 'active' ? 'on' : ''}" data-action="storeScope" data-value="active">진행 중</button>
        <button class="${state.storeScope === 'all' ? 'on' : ''}" data-action="storeScope" data-value="all">전체 내역</button>
      </div>
      <p class="hint">새 주문은 5초마다 자동으로 나타나요.</p>
      ${tickets}
    </main>`;
}

function ticketCard(t) {
  const items = t.items.map(lines => `
    <hr><div class="t-item">${lines.map(l => `<div>${esc(l)}</div>`).join('')}</div>`).join('');
  let button = '';
  if (t.state === '접수') button = `<button class="btn" data-action="startOrder" data-id="${t.id}">제조 시작</button>`;
  if (t.state === '제조 중') button = `<button class="btn yellow" data-action="completeOrder" data-id="${t.id}">완료 처리</button>`;
  return `
    <div class="card ticket">
      <div class="t-head">
        <span class="t-no">[ 주문번호 ${t.id} ]</span>
        <span class="state ${stateClass(t.state)}">${esc(t.state)}</span>
      </div>
      <div class="t-dining">(${esc(t.diningOption)})</div>
      <div class="sub">${esc(t.customer)} · ${esc(t.orderedAt)}</div>
      ${items}
      ${button ? `<div style="margin-top:10px">${button}</div>` : ''}
    </div>`;
}

async function loadTickets() {
  state.tickets = await api('/api/store/orders?scope=' + state.storeScope);
  render();
}

/* ----- 영수증 ----- */

function showReceipt(r) {
  $modal.innerHTML = `
    <div class="sheet">
      <h2>주문이 접수되었어요</h2>
      <p class="hint">주문번호 <b>#${r.id}</b> · ${esc(r.orderedAt)} · ${esc(r.diningOption)}</p>
      ${r.items.map(item => itemCard(item)).join('')}
      <div class="receipt-line"><span>상품 합계</span><span>${won(r.total)}</span></div>
      ${r.discount ? `<div class="receipt-line"><span>쿠폰 할인 (${esc(r.discountName)})</span><span>-${won(r.discount)}</span></div>` : ''}
      ${r.usedPoints ? `<div class="receipt-line"><span>포인트 사용</span><span>-${won(r.usedPoints)}</span></div>` : ''}
      <div class="receipt-line total"><span>결제 금액</span><span>${won(r.paid)}</span></div>
      <p class="hint">${esc(r.payment)} · 현재 상태: ${esc(r.state)}</p>
      <button class="btn" data-action="closeReceipt">주문 현황 보기</button>
    </div>`;
  $modal.hidden = false;
}

/* ---------------- 탭별 데이터 불러오기 ---------------- */

async function loadTab() {
  if (state.tab === 'cart' || state.tab === 'me') {
    [state.cart, state.me] = await Promise.all([api('/api/cart'), api('/api/me')]);
    if (state.me.paymentMethods.every(p => p.index !== state.checkout.payment)) state.checkout.payment = 0;
  }
  if (state.tab === 'orders') state.orders = await api('/api/orders');
  render();
}

/* ---------------- 버튼 동작 ---------------- */

const value = id => (document.getElementById(id)?.value ?? '').trim();

const actions = {
  quickLogin: el => login(el.dataset.id),
  login: () => login(value('loginId')),
  signup: async () => afterLogin(await api('/api/signup', { id: value('signupId'), name: value('signupName') })),
  guest: async () => afterLogin(await api('/api/guest', {})),
  logout: async () => {
    await api('/api/logout', {});
    state.session = null;
    render();
  },

  tab: el => { state.tab = el.dataset.tab; window.scrollTo(0, 0); return loadTab(); },
  addSide: async el => { state.cart = await api('/api/cart/side', { name: el.dataset.name }); render(); toast('장바구니에 담았어요'); },
  removeItem: async el => { state.cart = await api('/api/cart/remove', { index: el.dataset.index }); await loadTab(); },

  openBuilder: el => startBuilder(el.dataset.menu),
  closeBuilder: () => { state.builder = null; render(); },
  nextStep: () => { state.builder.step++; render(); window.scrollTo(0, 0); },
  prevStep: () => { state.builder.step--; render(); window.scrollTo(0, 0); },
  setSize: el => { state.builder.size = el.dataset.value; render(); },
  setToast: el => { state.builder.toasted = el.dataset.value === 'true'; render(); },
  toggleIngredient: el => {
    const b = state.builder;
    const key = builderSteps()[b.step];
    const step = state.menu.steps.find(s => s.key === key);
    const name = el.dataset.value;
    const chosen = b.picks[key];
    if (chosen.includes(name)) {
      if (!(step.required && step.maxCount === 1)) b.picks[key] = chosen.filter(n => n !== name);
    } else if (step.maxCount === 1) {
      b.picks[key] = [name];
    } else if (chosen.length < step.maxCount) {
      b.picks[key] = [...chosen, name];
    }
    render();
  },
  clearIngredient: () => { const b = state.builder; b.picks[builderSteps()[b.step]] = []; render(); },
  applyPick: () => {
    const b = state.builder;
    const key = builderSteps()[b.step];
    const step = state.menu.steps.find(s => s.key === key);
    b.picks[key] = b.menu.recommended[key].slice(0, step.maxCount);
    render();
  },
  setSet: el => {
    const b = state.builder;
    b.set = el.dataset.value;
    const set = state.menu.sets.find(s => s.key === b.set);
    b.side = set && set.sides.length === 1 ? set.sides[0] : '';
    render();
  },
  setDrink: el => { state.builder.drink = el.dataset.value; render(); },
  setSide: el => { state.builder.side = el.dataset.value; render(); },
  addSandwich: () => addSandwich(),

  setDining: el => { state.checkout.dining = el.dataset.value; render(); },
  setPayment: el => { state.checkout.payment = Number(el.dataset.index); render(); },
  checkout: async () => {
    const c = state.checkout;
    const receipt = await api('/api/checkout',
      { dining: c.dining, coupon: c.coupon, points: c.points || 0, payment: c.payment });
    state.checkout = { dining: 'DINE_IN', coupon: -1, points: 0, payment: c.payment };
    state.cart = { items: [], total: 0 };
    showReceipt(receipt);
  },
  closeReceipt: () => { $modal.hidden = true; state.tab = 'orders'; return loadTab(); },
  cancelOrder: async el => {
    if (!confirm(`주문 #${el.dataset.id}을(를) 취소할까요?`)) return;
    await api('/api/orders/cancel', { id: el.dataset.id });
    toast('주문을 취소했어요. 결제 금액·포인트·쿠폰이 돌아갑니다.');
    await loadTab();
  },
  charge: async el => {
    const amount = value('charge-' + el.dataset.index);
    state.me = await api('/api/charge', { payment: el.dataset.index, amount });
    render();
    toast('충전했어요');
  },

  storeScope: el => { state.storeScope = el.dataset.value; return loadTickets(); },
  startOrder: async el => {
    await api('/api/store/start', { id: el.dataset.id });
    toast(`주문 #${el.dataset.id} 제조를 시작했어요`);
    await loadTickets();
  },
  completeOrder: async el => {
    const r = await api('/api/store/complete', { id: el.dataset.id });
    toast(`주문 #${el.dataset.id} 완료` + (r.member ? ` · ${r.ticket.customer}님 ${r.earned}P 적립` : ''));
    await loadTickets();
  },
};

async function login(id) {
  if (!id) throw new Error('아이디를 입력해 주세요');
  await afterLogin(await api('/api/login', { id }));
}

document.addEventListener('click', e => {
  const el = e.target.closest('[data-action]');
  if (!el || el.disabled) return;
  const action = actions[el.dataset.action];
  if (action) run(() => action(el));
});

document.addEventListener('change', e => {
  if (e.target.id === 'coupon') {
    state.checkout.coupon = Number(e.target.value);
    updateCheckoutSummary();
  }
});

document.addEventListener('input', e => {
  if (e.target.id === 'points') {
    state.checkout.points = Math.max(0, parseInt(e.target.value || '0', 10) || 0);
    updateCheckoutSummary();
  }
});

document.addEventListener('keydown', e => {
  if (e.key === 'Enter' && e.target.id === 'loginId') run(() => actions.login());
});

/* 주문 현황·매장 화면은 5초마다 새로고침 (다른 기기에서 바뀐 상태 반영) */
setInterval(() => {
  if (document.hidden || !$modal.hidden || !state.session) return;
  if (state.session.role === 'staff') run(loadTickets);
  else if (state.tab === 'orders' && !state.builder) run(async () => { state.orders = await api('/api/orders'); render(); });
}, 5000);

/* ---------------- 시작 ---------------- */

(async function init() {
  try {
    const [menu, session] = await Promise.all([api('/api/menu'), api('/api/session')]);
    state.menu = menu;
    if (session.loggedIn) await afterLogin(session);
    else render();
  } catch (e) {
    $app.innerHTML = `<div class="empty">서버에 연결할 수 없어요.<br>WebMain이 실행 중인지 확인해 주세요.</div>`;
  }
})();
