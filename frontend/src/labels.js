export const ROLE = { ADMIN: '관리자', WAREHOUSE_MANAGER: '창고 담당자', USER: '일반 사용자' };
export const MEMBER_STATUS = { APPROVED: '승인', PENDING: '승인 대기', WITHDRAWN: '탈퇴' };
export const MOVE_TYPE = { INBOUND: '입고', OUTBOUND: '출고' };
export const MOVE_STATUS = { PENDING: '처리 대기', COMPLETED: '처리 완료', CANCELLED: '취소' };
export const WH_STATUS = { ACTIVE: '운영', INACTIVE: '중단' };
export const INACTIVE_NOTICE = '운영이 중단된 창고입니다. 창고 담당자는 이 창고에서 입출고 등록·처리를 할 수 없습니다.';
export const fmt = (dt) => (dt ? String(dt).replace('T', ' ').slice(0, 16) : '-');
