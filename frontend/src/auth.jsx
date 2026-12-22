import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { api, login as apiLogin, logout as apiLogout, setUnauthorizedHandler } from './api.js';

const Ctx = createContext(null);
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  const [me, setMe] = useState(null);
  const [ready, setReady] = useState(false);

  // 세션 만료 등으로 401이 오면 로그인 상태를 해제 → 라우터 가드가 로그인 화면으로 보냄 (새로고침 불필요)
  useEffect(() => { setUnauthorizedHandler(() => setMe(null)); }, []);

  // GET /api/v1/members = 로그인한 본인 정보 (id, role, 담당 창고 등)
  const refresh = useCallback(async () => {
    try { const m = await api('/api/v1/members'); const member = m?.role ? m : null; setMe(member); return member; }
    catch { setMe(null); return null; }
    finally { setReady(true); }
  }, []);
  useEffect(() => { refresh(); }, [refresh]);

  const login = async (id, pw, remember) => {
    const authenticated = await apiLogin(id, pw, remember);
    if (!authenticated) return { ok: false, message: '아이디 또는 비밀번호가 올바르지 않거나, 관리자 승인 전인 계정입니다.' };
    const member = await refresh();
    return member ? { ok: true } : { ok: false, message: '인증 후 내 정보를 조회하지 못했습니다. 세션 쿠키와 서버 상태를 확인해 주세요.' };
  };
  const logout = async () => { await apiLogout(); setMe(null); };

  return <Ctx.Provider value={{ me, ready, login, logout, refresh }}>{children}</Ctx.Provider>;
}
