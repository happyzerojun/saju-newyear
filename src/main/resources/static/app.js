// 빌드 단계 없는 순수 JS. 서버 응답 문자열은 모두 textContent로 넣는다(HTML로 해석하지 않음).
const $ = (id) => document.getElementById(id);
let order = null;

async function api(path, opts = {}) {
  const res = await fetch(path, {
    ...opts,
    headers: { 'Content-Type': 'application/json', ...(opts.headers || {}) },
  });
  const text = await res.text();
  const body = text ? JSON.parse(text) : null;
  if (!res.ok) throw new Error((body && body.message) || '요청에 실패했습니다.');
  return body;
}

function showErr(el, msg) { el.textContent = msg; el.hidden = !msg; }

function birthBody() {
  const t = $('birthTime').value;
  return { birthDate: $('birthDate').value, birthTime: t || null };
}

$('birthForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  showErr($('birthErr'), '');
  try {
    const p = await api('/api/preview', { method: 'POST', body: JSON.stringify(birthBody()) });
    $('pvHead').textContent = `${p.animal}띠, 일간 오행은 '${p.dayMaster}'이에요.`;
    $('pvDay').textContent = p.dayMasterText;
    const bars = $('pvBars'); bars.replaceChildren();
    const max = Math.max(...Object.values(p.elements), 1);
    for (const [k, v] of Object.entries(p.elements)) {
      const row = document.createElement('div'); row.className = 'bar';
      const name = document.createElement('span'); name.textContent = k;
      const track = document.createElement('span'); const fill = document.createElement('i');
      fill.style.width = `${(v / max) * 100}%`; track.append(fill);
      const n = document.createElement('span'); n.textContent = v;
      row.append(name, track, n); bars.append(row);
    }
    $('pvYear').textContent = p.yearOverview + (p.hourKnown ? '' : ' (태어난 시각이 없어 여섯 글자로 봤어요.)');
    $('pvGood').textContent = `2027년에 재물 흐름이 좋은 달은 ${p.goodMonthCount}번 있어요. 어느 달인지는 전체 풀이에서 알려 드려요.`;
    $('preview').hidden = false; $('orderForm').hidden = false;
  } catch (err) { showErr($('birthErr'), err.message); }
});

$('orderForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  showErr($('orderErr'), '');
  try {
    order = await api('/api/orders', {
      method: 'POST',
      body: JSON.stringify({ ...birthBody(), consentPrivacy: $('consent').checked }),
    });
    $('payAmount').textContent = order.amount.toLocaleString('ko-KR') + '원';
    $('pay').hidden = false; $('orderBtn').disabled = true;
  } catch (err) { showErr($('orderErr'), err.message); }
});

async function pay(fail) {
  showErr($('payErr'), '');
  // 실제 PG라면 결제창이 돌려준 paymentKey가 온다. 목업은 한 번 만든 키를 재시도에도 그대로 쓴다.
  const key = (fail ? 'mock_fail_' : 'mock_') + crypto.randomUUID();
  try {
    await api(`/api/orders/${order.orderId}/payments/confirm`, {
      method: 'POST',
      headers: { 'X-Access-Token': order.accessToken },
      body: JSON.stringify({ paymentKey: key, amount: order.amount }),
    });
    location.href = '/report.html#' + order.accessToken;
  } catch (err) { showErr($('payErr'), err.message + (fail ? ' 다시 승인 버튼을 눌러 보세요.' : '')); }
}
$('payBtn').addEventListener('click', () => pay(false));
$('payFailBtn').addEventListener('click', () => pay(true));
