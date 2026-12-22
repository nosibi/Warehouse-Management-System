import { useState } from 'react';
import { api } from '../api.js';
import { Empty, Field, Notice, PageHead, Pager, useLoad } from '../ui.jsx';
import { fmt } from '../labels.js';

const BLANK = { sku: '', name: '', unit: '' };

export default function Products() {
  const [p, setP] = useState(0);
  const [form, setForm] = useState(null);
  const [msg, setMsg] = useState('');
  const list = useLoad(() => api('/api/v1/admin/products', { params: { page: p, size: 20, sort: 'id,desc' } }), [p]);

  const save = async (e) => {
    e.preventDefault();
    const { id, ...body } = form;
    try {
      await api(id ? `/api/v1/admin/products/${id}` : '/api/v1/admin/products', { method: id ? 'PUT' : 'POST', body });
      setForm(null); setMsg(''); list.reload();
    } catch (err) { setMsg(err.message); }
  };
  const remove = async (x) => {
    if (!window.confirm(`'${x.name}' 상품을 삭제할까요?`)) return;
    try { await api(`/api/v1/admin/products/${x.id}`, { method: 'DELETE' }); setForm(current => current?.id === x.id ? null : current); await list.reload(); }
    catch (err) { setMsg(err.message); }
  };
  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });
  const rows = list.data?.content || [];

  return (
    <>
      <PageHead title="상품 관리" desc="입출고 대상 상품을 등록하고 관리합니다."><button onClick={() => setForm({ ...BLANK })}>상품 등록</button></PageHead>
      {form && (
        <form className="panel" onSubmit={save}>
          <h3>{form.id ? `상품 #${form.id} 수정` : '새 상품'}</h3>
          <div className="row">
            <Field label="SKU(식별 코드)"><input value={form.sku} onChange={set('sku')} required /></Field>
            <Field label="상품명"><input value={form.name} onChange={set('name')} required /></Field>
            <Field label="단위"><input value={form.unit} onChange={set('unit')} placeholder="EA, BOX…" required /></Field>
            <button>저장</button>
            <button type="button" className="ghost" onClick={() => setForm(null)}>취소</button>
          </div>
        </form>
      )}
      <Notice>{msg || list.error}</Notice>
      {rows.some(x => !x.status) && <Notice>상품 목록 응답에 status가 없어 상품 상태를 확인할 수 없습니다.</Notice>}
      {!list.loading && !rows.length && !list.error && <Empty />}
      {rows.length > 0 && (
        <table>
          <thead><tr><th>ID</th><th>SKU</th><th>상품명</th><th>단위</th><th>등록일</th><th /></tr></thead>
          <tbody>
            {rows.map((x) => (
              <tr key={x.id} className={x.status === 'INACTIVE' ? 'deleted-product' : undefined}>
                <td className="num">{x.id}</td><td>{x.sku}</td><td>{x.name} {x.status === 'INACTIVE' && <small className="deleted-label">삭제된 상품</small>}</td><td>{x.unit}</td><td>{fmt(x.createdAt)}</td>
                <td className="actions">
                  <button disabled={x.status !== 'ACTIVE'} className="ghost" onClick={() => setForm({ id: x.id, sku: x.sku, name: x.name, unit: x.unit })}>수정</button>
                  <button disabled={x.status !== 'ACTIVE'} className="ghost warn" onClick={() => remove(x)}>삭제</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <Pager page={list.data} onPage={setP} />
    </>
  );
}
