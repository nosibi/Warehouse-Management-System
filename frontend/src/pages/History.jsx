import { useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import { useWarehouses } from '../hooks.js';
import { Empty, Field, Notice, PageHead, Tag } from '../ui.jsx';
import { MOVE_TYPE, MOVE_STATUS, fmt } from '../labels.js';

export default function History() {
  const { me } = useAuth();
  const wh = useWarehouses(me.role);
  const [wid, setWid] = useState('');
  const [rows, setRows] = useState(null);
  const [msg, setMsg] = useState('');
  const sel = wid ? wh.byId[wid] : null;

  const load = async (e) => {
    e.preventDefault(); setMsg('');
    try { setRows(await api(`/api/v1/stock-movement/history/${wid}`)); }
    catch (err) { setRows(null); setMsg(err.message); }
  };

  return (
    <>
      <PageHead title="입출고 이력" desc="창고를 선택하면 입출고 요청별 처리 상태와 품목을 확인할 수 있습니다." />
      <form className="panel" onSubmit={load}>
        <div className="row">
          <Field label="창고">
            <select value={wid} onChange={(e) => { setWid(e.target.value); setRows(null); }} required>
              <option value="">창고 선택</option>
              {wh.list.map((w) => <option key={w.id} value={w.id}>{w.name} [{w.code}]{w.status !== 'ACTIVE' ? ' (운영 중단)' : ''}</option>)}
            </select>
          </Field>
          <button>조회</button>
        </div>
        {sel && sel.status !== 'ACTIVE' && <Notice kind="warn">운영이 중단된 창고입니다. 이력 조회는 가능하지만 입출고 작업은 할 수 없습니다.</Notice>}
      </form>
      <Notice>{msg || wh.error}</Notice>
      {rows && (!rows.length ? <Empty>이력이 없습니다.</Empty> : (
        <table>
          <thead><tr><th>요청 ID</th><th>상태</th><th>등록 일시</th><th>완료 일시</th><th>상품</th><th>구분</th><th className="num">수량</th><th>작업자</th></tr></thead>
          <tbody>
            {rows.map((h, i) => (
              <tr key={i} className={h.movementType === 'INBOUND' ? 'edge-in' : 'edge-out'}>
                <td>{h.stockMovementId ?? h.id ?? '미제공'}</td>
                <td><Tag tone={(h.stockMovementStatus ?? h.status) === 'COMPLETED' ? 'in' : 'idle'}>{MOVE_STATUS[h.stockMovementStatus ?? h.status] ?? '상태 미제공'}</Tag></td>
                <td>{fmt(h.enrolledAt)}</td><td>{fmt(h.completedAt)}</td><td>{h.productName}</td><td>{MOVE_TYPE[h.movementType]}</td>
                <td className="num">{h.quantity.toLocaleString()}</td><td>{h.memberName}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ))}
    </>
  );
}
