// 백엔드 호출 공통 모듈. 세션 쿠키(JSESSIONID) + CSRF 헤더 처리.
// 창고 담당자용 상품 목록 API 경로 (백엔드에서 다른 경로로 만들었다면 여기만 바꾸면 됨)
export const MANAGER_PRODUCTS = '/api/v1/products';

export class ApiError extends Error {
  constructor(status, message) { super(message); this.status = status; }
}

const FALLBACK = {
  401: '로그인이 필요합니다.', 403: '접근 권한이 없습니다.', 404: '대상을 찾을 수 없습니다.',
  409: '요청을 처리할 수 없는 상태입니다.', 500: '서버 처리 중 오류가 발생했습니다.',
};
// 모든 요청은 브라우저 캐시를 쓰지 않는다 (로그인/로그아웃 직후 이전 응답이 재사용되는 문제 방지)
const BASE = { credentials: 'include', cache: 'no-store', redirect: 'manual' };

let onUnauthorized = () => {};
export const setUnauthorizedHandler = (fn) => { onUnauthorized = fn; };

const csrfToken = () => {
  const c = document.cookie.split('; ').find((v) => v.startsWith('XSRF-TOKEN='));
  return c ? decodeURIComponent(c.split('=')[1]) : null;
};
// 최초 화면의 세션 조회와 같은 GET으로 Spring의 CSRF 필터를 통과한다.
// 익명 세션에서는 302 또는 401이 정상이며 쿠키는 해당 응답에서 설정될 수 있다.
async function csrfHeaders() {
  if (!csrfToken()) {
    const response = await fetch('/api/v1/members', BASE);
    if (!response.ok && response.type !== 'opaqueredirect' && response.status !== 401) {
      throw new ApiError(response.status, '보안 토큰을 요청하지 못했습니다. 백엔드 연결을 확인해 주세요.');
    }
  }
  const token = csrfToken();
  if (!token) throw new ApiError(403, '내 정보 조회 후에도 XSRF-TOKEN 쿠키가 없습니다. 개발자 도구에서 GET /api/v1/members 응답의 Set-Cookie를 확인해 주세요.');
  return { 'X-XSRF-TOKEN': token };
}

export async function api(path, { method = 'GET', body, params } = {}) {
  const qs = params
    ? '?' + new URLSearchParams(Object.entries(params).filter(([, v]) => v !== '' && v != null))
    : '';
  const headers = {};
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  if (method !== 'GET') Object.assign(headers, await csrfHeaders());
  const res = await fetch(path + qs, {
    ...BASE, method, headers, body: body !== undefined ? JSON.stringify(body) : undefined,
  });
  // 인증되지 않은 API 요청은 Spring이 React 로그인 화면(/signin)으로 redirect한다.
  if (res.status === 401 || res.type === 'opaqueredirect') {
    onUnauthorized();
    throw new ApiError(401, FALLBACK[401]);
  }
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }
  if (!res.ok) throw new ApiError(res.status, data?.message || FALLBACK[res.status] || '요청에 실패했습니다.');
  return data;
}

export async function login(username, password, remember) {
  const headers = await csrfHeaders();
  const form = new URLSearchParams({ username, password });
  if (remember) form.set('remember', 'on');
  const res = await fetch('/login', { ...BASE, method: 'POST', headers, body: form });
  if (res.status === 401) return false;
  if (res.status === 403) throw new ApiError(403, '보안 토큰 확인에 실패했습니다. 페이지를 새로고침한 뒤 다시 로그인해 주세요.');
  if (res.status !== 204) throw new ApiError(res.status, '로그인 응답을 확인할 수 없습니다. 백엔드 실행 상태와 로그인 설정을 확인해 주세요.');
  return true;
}

export async function logout() {
  const res = await fetch('/logout', { ...BASE, method: 'POST', headers: await csrfHeaders() });
  if (res.status !== 204) throw new ApiError(res.status, '로그아웃 요청에 실패했습니다.');
}

export async function allRows(path) {
  const rows = [];
  for (let page = 0; ; page++) {
    const result = await api(path, { params: { page, size: 100, sort: 'id,asc' } });
    if (Array.isArray(result)) return result;
    if (!Array.isArray(result?.content)) throw new Error('목록 응답 형식을 확인해 주세요.');
    rows.push(...result.content);
    if (page + 1 >= result.totalPages || result.last || !result.content.length) return rows;
    if (!Number.isInteger(result.totalPages)) throw new Error('페이지 정보를 확인해 주세요.');
  }
}
