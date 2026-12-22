import { useState } from 'react';
import { allRows, api } from '../api.js';
import { useAuth } from '../auth.jsx';
import { useWarehouses } from '../hooks.js';
import { Empty, Field, Notice, PageHead, Tag, useLoad } from '../ui.jsx';
import { INACTIVE_NOTICE, MOVE_STATUS, MOVE_TYPE, fmt } from '../labels.js';

export default function Movements() {
  const { me } = useAuth();
  const wh = useWarehouses(me.role);
  const [recent, setRecent] = useState([]);
  const admin = me.role === 'ADMIN';
  const manager = me.role === 'WAREHOUSE_MANAGER';
  const stopped = wh.inactive.map((w) => w.name);

  return (
    <>
      <PageHead title="입출고" desc={manager ? "권한이 부여된 창고의 처리 대기 요청을 조회하고 처리합니다." : "모든 창고의 입출고 요청을 등록하고 처리 대기 요청을 조회하거나 취소합니다."} />
      {manager && stopped.length > 0 && (
        <Notice kind="warn">운영이 중단된 창고({stopped.join(', ')})에서는 입출고 처리를 할 수 없습니다.</Notice>
      )}
      <Notice>{wh.error}</Notice>
      {admin && <Register wh={wh} onDone={(r) => setRecent([r])} />}
      <Process admin={admin} manager={manager} wh={wh} recent={recent} setRecent={setRecent} />
    </>
  );
}

function Register({ wh, onDone }) {
  const blank = { warehouseId: '', movementType: 'INBOUND', items: [{ productId: '', quantity: 1 }] };
  const [f, setF] = useState(blank);
  const [msg, setMsg] = useState({ kind: 'ok', text: '' });
  const products = useLoad(() => allRows('/api/v1/admin/products'), []);
  const plist = (products.data || []).filter(product => product?.status === 'ACTIVE');
  const byId = f.warehouseId ? wh.byId[f.warehouseId] : null;
  const setItem = (i, k, v) => setF({ ...f, items: f.items.map((it, j) => (j === i ? { ...it, [k]: v } : it)) });

  const submit = async (e) => {
    e.preventDefault();
    try {
      const r = await api('/api/v1/stock-movement', {
        method: 'POST',
        body: {
          warehouseId: Number(f.warehouseId), movementType: f.movementType,
          stockMovementRequestItems: f.items.map((it) => ({ productId: Number(it.productId), quantity: Number(it.quantity) })),
        },
      });
      onDone({ ...r, items: f.items.map(item => ({
        productName: plist.find(p => String(p.id) === item.productId)?.name ?? `상품 #${item.productId}`,
        quantity: Number(item.quantity),
      })) });
      setMsg({ kind: 'ok', text: `요청 #${r.id}이(가) 등록되었습니다. 창고 담당자가 처리하면 재고에 반영됩니다.` });
      setF(blank);
    } catch (err) { setMsg({ kind: 'error', text: err.message }); }
  };

  return (
    <form className={`panel move ${f.movementType === 'INBOUND' ? 'in' : 'out'}`} onSubmit={submit}>
      <h3>입출고 요청 등록</h3>
      <div className="row">
        <Field label="창고">
          <select value={f.warehouseId} onChange={(e) => setF({ ...f, warehouseId: e.target.value })} required>
            <option value="">창고 선택</option>
            {wh.list.map((w) => (
              <option key={w.id} value={w.id} disabled={w.status !== 'ACTIVE'}>{w.name}{w.status !== 'ACTIVE' ? ' (운영 중단)' : ''}</option>
            ))}
          </select>
        </Field>
        <Field label="구분">
          <select value={f.movementType} onChange={(e) => setF({ ...f, movementType: e.target.value })}>
            <option value="INBOUND">입고</option><option value="OUTBOUND">출고</option>
          </select>
        </Field>
      </div>
      {!wh.loading && !wh.list.length && <Notice kind="warn">등록된 창고가 없습니다.</Notice>}
      {byId && byId.status !== 'ACTIVE' && <Notice>{INACTIVE_NOTICE}</Notice>}
      <Notice>{products.error}</Notice>
      {products.data?.some(product => !product?.status) && <Notice>상품 목록 응답에 status가 없어 해당 상품을 선택할 수 없습니다.</Notice>}
      {f.items.map((it, i) => (
        <div className="row" key={i}>
          <Field label="상품">
              <select value={it.productId} onChange={(e) => setItem(i, 'productId', e.target.value)} required>
                <option value="">상품 선택</option>
                {plist.map((p) => <option key={p.id} value={p.id}>{p.name} ({p.sku})</option>)}
              </select>
          </Field>
          <Field label="수량"><input type="number" min="1" value={it.quantity} onChange={(e) => setItem(i, 'quantity', e.target.value)} required /></Field>
          {f.items.length > 1 && <button type="button" className="ghost warn" onClick={() => setF({ ...f, items: f.items.filter((_, j) => j !== i) })}>품목 삭제</button>}
        </div>
      ))}
      <div className="row">
        <button type="button" className="ghost" onClick={() => setF({ ...f, items: [...f.items, { productId: '', quantity: 1 }] })}>품목 추가</button>
        <button disabled={!plist.length || !!byId && byId.status !== 'ACTIVE'}>요청 등록</button>
      </div>
      <Notice kind={msg.kind}>{msg.text}</Notice>
    </form>
  );
}

function Process({ admin, manager, wh, recent, setRecent }) {
  const [id, setId] = useState('');
  const [msg, setMsg] = useState('');
  const remove = (id) => setRecent(rows => rows.filter(row => row.id !== id));
  const visible = recent.filter(row => row.stockMovementStatus === 'PENDING' && (!manager || wh.byId[row.warehouseId]));

  const [busy, setBusy] = useState(false);
  const lookup = async (e) => {
    e.preventDefault(); setMsg(''); setBusy(true);
    try {
      const requests = id ? [await api(`/api/v1/stock-movement/${id}`)]
        : admin ? await allRows('/api/v1/stock-movement') : [];
      const pending = requests.filter(r => r.stockMovementStatus === 'PENDING');
      const byId = new Map(pending.map(r => [r.id, { ...r, items: [] }]));
      const warehouseIds = manager && !id ? wh.list.map(w => w.id)
        : [...new Set(pending.map(r => r.warehouseId))];
      const histories = await Promise.all(warehouseIds.map(wid =>
        api(`/api/v1/stock-movement/history/${wid}`)));
      histories.forEach((history, index) => {
        for (const item of history) {
          if (item.stockMovementStatus !== 'PENDING') continue;
          const key = item.stockMovementId;
          if (manager && !id && !byId.has(key)) {
            byId.set(key, { id: key, warehouseId: warehouseIds[index],
              stockMovementStatus: item.stockMovementStatus, movementType: item.movementType, items: [] });
          }
          const request = byId.get(key);
          if (request) {
            request.enrolledAt ??= item.enrolledAt;
            request.items.push(item);
          }
        }
      });
      setRecent([...byId.values()].filter(r => r.items.length));
    }
    catch (err) { setRecent([]); setMsg(err.message); }
    finally { setBusy(false); }
  };
  const process = async (r) => {
    setMsg('');
    try { await api('/api/v1/stock-movement/process', { method: 'PUT', params: { stockMovementId: r.id } }); remove(r.id); }
    catch (err) { setMsg(err.message); }
  };
  const cancel = async (r) => {
    setMsg('');
    try {
      await api('/api/v1/stock-movement/cancel', { method: 'PUT', params: { stockMovementId: r.id } });
      remove(r.id);
      setMsg(`요청 #${r.id}을 취소했습니다.`);
    } catch (err) { setMsg(err.message); }
  };

  return (
    <section className="panel">
      <h3>처리 대기 요청</h3>
      <form className="row" onSubmit={lookup}>
        <Field label="요청 ID로 불러오기"><input type="number" min="1" value={id} onChange={(e) => setId(e.target.value)} placeholder="비우면 전체 조회" /></Field>
        <button disabled={busy || (manager && (wh.loading || !!wh.error))} className="ghost">조회</button>
      </form>
      <Notice>{msg}</Notice>
      {!visible.length ? <Empty>표시할 처리 대기 요청이 없습니다.</Empty> : (
        <table>
          <thead><tr><th>요청</th><th>창고</th><th>구분</th><th>상태</th><th>상품 · 수량</th><th>등록</th><th /></tr></thead>
          <tbody>
            {visible.map((r) => {
              const w = wh.byId[r.warehouseId];
              const stopped = w && w.status !== 'ACTIVE';
              return (
                <tr key={r.id} className={r.movementType === 'INBOUND' ? 'edge-in' : 'edge-out'}>
                  <td className="num">#{r.id}</td>
                  <td>{w ? w.name : `#${r.warehouseId}`} {stopped && <Tag tone="idle">운영 중단</Tag>}</td>
                  <td>{MOVE_TYPE[r.movementType]}</td>
                  <td><Tag tone={r.stockMovementStatus === 'COMPLETED' ? 'in' : r.stockMovementStatus === 'PENDING' ? 'wait' : 'idle'}>{MOVE_STATUS[r.stockMovementStatus]}</Tag></td>
                  <td>{r.items.map((item, i) => <div key={i}>{item.productName} · {item.quantity.toLocaleString()}</div>)}</td>
                  <td>{fmt(r.enrolledAt ?? r.createdAt)}</td>
                  <td className="actions">
                    {manager && (
                        <button type="button" disabled={stopped} title={stopped ? INACTIVE_NOTICE : ''} onClick={() => process(r)}>처리</button>
                    )}
                    {admin && (
                        <button type="button" className="ghost warn" onClick={() => cancel(r)}>취소</button>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      )}
    </section>
  );
}
