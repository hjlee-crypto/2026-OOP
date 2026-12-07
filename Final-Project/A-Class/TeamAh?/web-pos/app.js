let state = null;
let toastTimer;
const $ = (selector) => document.querySelector(selector);
const modal = $('#modal');
const form = $('#modalForm');
const content = $('#modalContent');
const won = (value) => new Intl.NumberFormat('ko-KR').format(Number(value || 0)) + '원';

async function api(path, data) {
  const response = await fetch('/api' + path, {
    method: data ? 'POST' : 'GET',
    headers: data ? { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' } : {},
    body: data ? new URLSearchParams(data) : undefined
  });
  const result = await response.json();
  if (!response.ok || result.ok === false) throw new Error(result.error || '요청을 처리하지 못했습니다.');
  return result;
}

function toast(message) {
  const el = $('#toast');
  el.textContent = message;
  el.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => el.classList.remove('show'), 2500);
}

async function refresh() {
  try { state = await api('/state'); render(); }
  catch (error) { toast(error.message); }
}

function render() {
  if (!state) return;
  $('#itemCount').textContent = state.count;
  $('#subtotal').textContent = won(state.subtotal);
  $('#discount').textContent = '−' + won(state.discount);
  $('#total').innerHTML = `${won(state.total).replace('원', '')}<span>원</span>`;
  $('#paymentHint').textContent = state.count ? `${state.count}개 상품 · 결제 준비 완료` : '상품을 담아주세요';
  $('#discountPolicy').textContent = state.discountEnabled ? '할인 대상 상품 10% 할인' : '할인 없음';
  $('#discountStatus').textContent = state.discountEnabled ? '해제하기' : '적용하기';
  $('#cashBtn').disabled = $('#cardBtn').disabled = !state.count;
  renderProducts();
  renderCart();
}

function renderProducts() {
  $('#productIntro').textContent = `Java에 등록된 상품 ${state.products.length}종 · 상품을 누르거나 바코드를 입력하세요.`;
  $('#products').innerHTML = state.products.map((product) => {
    const badges = [product.restricted ? '성인 확인 필요' : '일반 상품', product.discountable ? '할인 가능' : '할인 불가'];
    return `<button class="product-card" data-code="${escapeHtml(product.barcode)}" ${product.stock < 1 ? 'disabled' : ''}>
      <span class="product-top"><span class="product-emoji">${product.restricted ? '🔞' : '🛒'}</span><span class="product-code">${escapeHtml(product.barcode)}</span></span>
      <span class="product-name">${escapeHtml(product.name)}</span>
      <span class="product-price">${won(product.price)}</span>
      <span class="product-stock">재고 ${product.stock}개</span>
      <span class="product-badges">${badges.map((badge) => `<i>${badge}</i>`).join('')}</span>
    </button>`;
  }).join('');
  $('#products').querySelectorAll('.product-card').forEach((button) => {
    button.onclick = () => action('/scan', { barcode: button.dataset.code });
  });
}

function renderCart() {
  $('#empty').style.display = state.items.length ? 'none' : 'flex';
  $('#cart').style.display = state.items.length ? 'block' : 'none';
  $('#cart').innerHTML = state.items.map((item) => `<div class="cart-row">
    <div><div class="cart-name">${escapeHtml(item.name)}${item.restricted ? ' <span class="age-chip">성인 확인</span>' : ''}</div><div class="cart-meta">${won(item.unitPrice)} · 바코드 ${escapeHtml(item.barcode)}</div><button class="remove-item" data-code="${escapeHtml(item.barcode)}">상품 제거</button></div>
    <div class="qty-control"><b>${item.quantity}</b></div><div class="row-total">${won(item.lineTotal)}</div>
  </div>`).join('');
  $('#cart').querySelectorAll('.remove-item').forEach((button) => {
    button.onclick = () => action('/remove', { barcode: button.dataset.code });
  });
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[char]);
}

async function action(path, data) {
  try {
    const result = await api(path, data);
    if (result.state) { state = result.state; render(); }
    return result;
  } catch (error) { toast(error.message); throw error; }
}

function modalHtml(title, description, fields, submitLabel = '확인') {
  content.innerHTML = `<h3>${title}</h3><p>${description}</p>${fields}<button class="modal-submit" type="submit">${submitLabel}</button>`;
  form.onsubmit = null;
  modal.showModal();
}

function adultField() {
  return state.items.some((item) => item.restricted)
    ? '<label class="check-row"><input type="checkbox" name="adultConfirmed" value="true" required><span>성인 확인을 완료했습니다.</span></label>'
    : '';
}

function showReceipt(text, change) {
  content.innerHTML = `<h3>결제가 완료됐어요</h3>${change === undefined ? '' : `<p>거스름돈 ${won(change)}</p>`}<pre class="receipt">${escapeHtml(text)}</pre>
    <div class="receipt-actions"><button class="modal-submit" type="button" id="printReceipt">영수증 인쇄</button><button class="modal-submit secondary" type="button" id="closeReceipt">닫기</button></div>`;
  modal.showModal();
  $('#printReceipt').onclick = () => window.print();
  $('#closeReceipt').onclick = () => modal.close();
}

function showProductLookup(product) {
  const restriction = product.restricted ? '성인 확인이 필요한 상품' : '일반 판매 상품';
  const discount = product.discountable ? '10% 할인 대상' : '할인 대상 아님';
  content.innerHTML = `<h3>상품 조회</h3><p>${escapeHtml(product.barcode)} · ${restriction}</p><div class="lookup-card"><strong>${escapeHtml(product.name)}</strong><b>${won(product.price)}</b><span>재고 ${product.stock}개 · ${discount}</span></div><button class="modal-submit" type="button" id="closeLookup">닫기</button>`;
  modal.showModal();
  $('#closeLookup').onclick = () => modal.close();
}

function showHistory() {
  if (!state.sales.length) {
    content.innerHTML = '<h3>판매 내역</h3><p>판매 내역이 없습니다.</p><button class="modal-submit" type="button" id="closeHistory">확인</button>';
  } else {
    const rows = [...state.sales].reverse().map((sale) => `<div class="sale-row"><div><strong>거래 ${sale.index + 1} · ${escapeHtml(sale.saleTime)}</strong><span>${escapeHtml(sale.itemDetails).replaceAll('\n', ' · ')}</span></div><b>${won(sale.finalAmount)}</b><button data-index="${sale.index}" class="reprint-button">영수증 재출력</button></div>`).join('');
    content.innerHTML = `<h3>판매 내역</h3><p>Java POS에 저장된 판매 기록 ${state.sales.length}건</p><div class="sale-list">${rows}</div><button class="modal-submit" type="button" id="closeHistory">닫기</button>`;
  }
  modal.showModal();
  $('#closeHistory').onclick = () => modal.close();
  content.querySelectorAll('[data-index]').forEach((button) => {
    button.onclick = async () => {
      try { const result = await api('/receipt', { index: button.dataset.index }); showReceipt(result.receipt); }
      catch (error) { toast(error.message); }
    };
  });
}

$('#scanBtn').onclick = submitBarcode;
$('#lookupBtn').onclick = lookupBarcode;
$('#barcode').addEventListener('keydown', (event) => {
  if (event.key === 'Enter') { event.preventDefault(); submitBarcode(); }
});
async function lookupBarcode() {
  const barcode = $('#barcode').value.trim();
  if (!barcode) return;
  try { const result = await api('/lookup', { barcode }); showProductLookup(result.product); }
  catch (error) { toast(error.message); }
}
function submitBarcode() {
  const input = $('#barcode');
  const barcode = input.value.trim();
  if (!barcode) return;
  input.value = '';
  action('/scan', { barcode }).finally(() => input.focus());
}

$('#clearBtn').onclick = async () => {
  if (confirm('장바구니를 비우고 할인 정책을 초기화할까요?')) await action('/clear', {});
};
$('#discountBtn').onclick = () => action('/discount', { enabled: String(!state.discountEnabled) });
$('#cashBtn').onclick = () => {
  if (!state.count) return;
  modalHtml('현금 결제', `결제 금액 ${won(state.total)} · 받은 현금을 입력하세요.`, `<label>받은 현금</label><input name="received" type="number" min="0" value="${state.total}" required>${adultField()}`, '결제 완료');
  form.onsubmit = async (event) => {
    event.preventDefault();
    try { const result = await action('/pay/cash', Object.fromEntries(new FormData(form))); modal.close(); showReceipt(result.receipt, result.change); }
    catch (_) {}
  };
};
$('#cardBtn').onclick = () => {
  if (!state.count) return;
  modalHtml('카드 결제', `결제 금액 ${won(state.total)} · 테스트 카드번호 1001, 1002, 1003 중 입력하세요.`, `<label>카드 번호</label><input name="cardNumber" inputmode="numeric" value="1001" required>${adultField()}`, '카드 승인');
  form.onsubmit = async (event) => {
    event.preventDefault();
    try { const result = await action('/pay/card', Object.fromEntries(new FormData(form))); modal.close(); showReceipt(result.receipt); }
    catch (_) {}
  };
};
$('#historyBtn').onclick = showHistory;
$('#salesBtn').onclick = () => {
  content.innerHTML = `<h3>전체 매출 조회</h3><p>판매 건수 ${state.sales.length}건</p><div class="sales-total">${won(state.totalSales)}</div><button class="modal-submit" type="button" id="closeSales">확인</button>`;
  modal.showModal();
  $('#closeSales').onclick = () => modal.close();
};
$('#modal').addEventListener('click', (event) => { if (event.target === modal) modal.close(); });
$('.modal-close').onclick = () => modal.close();
$('#clock').textContent = new Intl.DateTimeFormat('ko-KR', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date());
setInterval(() => { $('#clock').textContent = new Intl.DateTimeFormat('ko-KR', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date()); }, 30000);
refresh();
