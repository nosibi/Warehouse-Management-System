import { useState } from 'react';
import { api, allRows } from '../api.js';
import { useAuth } from '../auth.jsx';
import { useWarehouses } from '../hooks.js';
import { Empty, Field, Notice, PageHead, Pager, Tag, useLoad } from '../ui.jsx';
import { fmt } from '../labels.js';

export default function Inventory() {
  const { me } = useAuth();
  const admin = me.role === 'ADMIN';
  const [p, setP] = useState(0);
  const wh = useWarehouses(me.role);

  const base = admin ? '/api/v1/admin/inventory' : '/api/v1/inventory';
  const [wid, setWid] = useState('');
  const [pid, setPid] = useState('');
  const [query, setQuery] = useState({ warehouseId: '', productId: '' });
  const inv = useLoad(async () => {
    if (query.productId) {
      const row = await api(base, { params: query });
      return { content: [row], totalPages: 1 };
    }
    if (query.warehouseId) {
      const inventory = await allRows(base + '/list');
      const local = warehouseRows(inventory, wh.byId[query.warehouseId], wh.list);
      return { content: local, totalPages: 1 };
    }
    return api(base + '/list', { params: { page: p, size: 20, sort: 'id,desc' } });
  }, [base, query, p]);
  const rows = inv.data?.content || [];
  const stopped = new Set(wh.inactive.map((w) => w.name));

  return (
    <>
      <PageHead title="재고 현황" desc={admin ? '모든 창고의 재고입니다.' : '권한이 부여된 창고의 재고입니다.'} />
      {wh.inactive.length > 0 && (
        <Notice kind="warn">운영이 중단된 창고({wh.inactive.map((w) => w.name).join(', ')})는 재고 조회만 가능하며, 입출고 작업은 할 수 없습니다.</Notice>
      )}
      <form className="panel" onSubmit={(event) => {
        event.preventDefault();
        setP(0);
        setQuery({ warehouseId: wid, productId: pid });
      }}>
        <div className="row">
          <Field label="창고">
            <select value={wid} onChange={(event) => { setWid(event.target.value); setPid(''); }}>
              <option value="">전체 창고</option>
              {wh.list.map(w => <option key={w.id} value={w.id}>{w.name} ({w.id})</option>)}
            </select>
          </Field>
          <WarehouseProducts key={wid} warehouse={wh.byId[wid]} warehouses={wh.list} base={base}
            admin={admin} value={pid} onChange={setPid} />
          <button>조회</button>
        </div>
      </form>
      <Notice>{wh.error}</Notice>
      <Notice>{inv.error}</Notice>
      {!inv.loading && !rows.length && !inv.error && <Empty />}
      {rows.length > 0 && (
        <table>
          <thead><tr><th>창고</th><th>상품</th><th className="num">수량</th><th>최종 갱신</th></tr></thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.id}>
                <td>{r.warehouseName} {stopped.has(r.warehouseName) && <Tag tone="idle">중단</Tag>}</td>
                <td>{r.productName}</td>
                <td className={`num ${r.quantity === 0 ? 'zero' : ''}`}>{r.quantity.toLocaleString()}</td>
                <td>{fmt(r.updatedAt || r.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <Pager page={inv.data} onPage={setP} />
    </>
  );
}

function warehouseRows(inventory, warehouse, warehouses) {
    const sameName = warehouses.filter(w => w.name === warehouse.name);
    return inventory.filter(row => {
      if (row.warehouseId != null) return String(row.warehouseId) === String(warehouse.id);
      if (row.warehouseName !== warehouse.name) return false;
      if (sameName.length > 1) throw new Error('동명 창고를 구분하려면 재고 응답에 warehouseId가 필요합니다.');
      return true;
    });
}

function WarehouseProducts({ warehouse, warehouses, base, admin, value, onChange }) {
  const options = useLoad(async () => {
    if (!warehouse) return [];
    const inventory = await allRows(base + '/list');
    const local = warehouseRows(inventory, warehouse, warehouses);
    const catalog = local.some(row => row.productId == null)
      ? await allRows(admin ? '/api/v1/admin/products' : '/api/v1/products') : [];
    const products = new Map();
    for (const row of local) {
      let id = row.productId;
      if (id == null) {
        const matches = catalog.filter(product => product.name === row.productName);
        if (matches.length !== 1) throw new Error('상품을 식별하려면 재고 응답에 productId가 필요합니다.');
        id = matches[0].id;
      }
      products.set(id, row.productName);
    }
    return Array.from(products);
  }, [warehouse?.id, base]);
  return <Field label="상품">
    <select disabled={!warehouse || options.loading || !options.data?.length} value={value}
      onChange={event => onChange(event.target.value)}>
      <option value="">{!warehouse ? '창고를 먼저 선택하세요' : options.loading ? '불러오는 중…' :
        options.data?.length ? '전체 상품' : '조회 가능한 상품 없음'}</option>
      {options.data?.map(([id, name]) => <option key={id} value={id}>{name} ({id})</option>)}
    </select>
    <Notice>{options.error}</Notice>
  </Field>;
}
