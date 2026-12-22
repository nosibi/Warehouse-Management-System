import { useState } from 'react';
import { api } from '../api.js';
import { Empty, Field, Notice, PageHead, Tag, useLoad } from '../ui.jsx';
import { WH_STATUS, fmt } from '../labels.js';

const BLANK = { code: '', name: '', address: '', status: 'ACTIVE' };

export default function Warehouses() {
  const [form, setForm] = useState(null);
  const [msg, setMsg] = useState('');
  const list = useLoad(() => api('/api/v1/admin/warehouse/all'), []);
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const save = async (e) => {
    e.preventDefault();
    try {
      if (form.id) {
        const { code, name, address, status } = form; // 수정 시 상태(운영/중단)도 함께 전송
        await api('/api/v1/admin/warehouse', { method: 'PUT', params: { warehouseId: form.id }, body: { code, name, address, status } });
      } else {
        await api('/api/v1/admin/warehouse', { method: 'POST', body: form });
      }
      setForm(null); setMsg(''); list.reload();
    } catch (err) { setMsg(err.message); }
  };
  const rows = list.data || [];

  return (
    <>
      <PageHead title="창고 관리" desc="창고 정보와 운영 상태를 관리합니다."><button onClick={() => setForm({ ...BLANK })}>창고 등록</button></PageHead>
      {form && (
        <form className="panel" onSubmit={save}>
          <h3>{form.id ? `창고 #${form.id} 수정` : '새 창고'}</h3>
          <div className="row">
            <Field label="식별 코드"><input value={form.code} onChange={set('code')} required /></Field>
            <Field label="창고명"><input value={form.name} onChange={set('name')} required /></Field>
            <Field label="주소"><input value={form.address} onChange={set('address')} required /></Field>
            <Field label="운영 상태">
              <select value={form.status} onChange={set('status')}>
                <option value="ACTIVE">운영</option><option value="INACTIVE">중단</option>
              </select>
            </Field>
            <button>저장</button>
            <button type="button" className="ghost" onClick={() => setForm(null)}>취소</button>
          </div>
          {form.status === 'INACTIVE' && (
            <Notice kind="warn">운영을 중단하면 이 창고의 담당자는 입출고 등록·처리를 할 수 없습니다. 재고 조회는 가능합니다.</Notice>
          )}
        </form>
      )}
      <Notice>{msg || list.error}</Notice>
      {!list.loading && !rows.length && !list.error && <Empty />}
      {rows.length > 0 && (
        <table>
          <thead><tr><th>ID</th><th>코드</th><th>창고명</th><th>주소</th><th>상태</th><th>등록일</th><th /></tr></thead>
          <tbody>
            {rows.map((x) => (
              <tr key={x.id}>
                <td className="num">{x.id}</td><td>{x.code}</td><td>{x.name}</td><td>{x.address}</td>
                <td><Tag tone={x.status === 'ACTIVE' ? 'in' : 'idle'}>{WH_STATUS[x.status]}</Tag></td>
                <td>{fmt(x.createdAt)}</td>
                <td className="actions"><button className="ghost" onClick={() => setForm({ ...x })}>수정</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}
