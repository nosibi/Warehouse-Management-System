import { api } from './api.js';
import { useLoad } from './ui.jsx';

// 관리자: 전체 창고 / 창고 담당자: 권한이 부여된 창고. 응답에 status(ACTIVE/INACTIVE) 포함
export function useWarehouses(role) {
  const r = useLoad(
    () => api(role === 'ADMIN' ? '/api/v1/admin/warehouse/all' : '/api/v1/warehouse'),
    [role]
  );
  const list = Array.isArray(r.data) ? r.data : [];
  return {
    ...r, list,
    byId: Object.fromEntries(list.map((w) => [w.id, w])),
    inactive: list.filter((w) => w.status !== 'ACTIVE'),
  };
}
