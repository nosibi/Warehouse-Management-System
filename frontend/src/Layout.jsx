import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from './auth.jsx';
import { ROLE } from './labels.js';

export const NAV = [
  { to: '/', label: '홈', end: true, roles: ['ADMIN', 'WAREHOUSE_MANAGER', 'USER'] },
  { to: '/inventory', label: '재고 현황', roles: ['ADMIN', 'WAREHOUSE_MANAGER'] },
  { to: '/movements', label: '입출고', roles: ['ADMIN', 'WAREHOUSE_MANAGER'] },
  { to: '/history', label: '입출고 이력', roles: ['ADMIN', 'WAREHOUSE_MANAGER'] },
  { to: '/products', label: '상품 관리', roles: ['ADMIN'] },
  { to: '/warehouses', label: '창고 관리', roles: ['ADMIN'] },
  { to: '/members', label: '회원 관리', roles: ['ADMIN'] },
  { to: '/me', label: '내 정보', roles: ['ADMIN', 'WAREHOUSE_MANAGER', 'USER'] },
];

export default function Layout() {
  const { me, logout } = useAuth();
  const nav = useNavigate();
  const location = useLocation();
  const out = async () => { await logout(); nav('/signin', { replace: true }); };
  return (
    <>
      <header className="topbar">
        <div className="topbar-in">
          <NavLink to="/" className="logo"><b>WMS</b><span>창고 관리 시스템</span></NavLink>
          <nav aria-label="주 메뉴">
            {NAV.filter((n) => me ? n.roles.includes(me.role) : n.to !== '/members').map((n) => (
              <NavLink key={n.to} to={n.to} end={n.end}>{n.label}</NavLink>
            ))}
          </nav>
          <div className="who">
            {me ? <><span><strong>{me.name}</strong> {ROLE[me.role]}</span>
            <button className="ghost light" onClick={out}>로그아웃</button></> : <NavLink to="/signin">로그인</NavLink>}
          </div>
        </div>
      </header>
      <main className={location.pathname === '/' ? 'container container-home' : 'container'}><Outlet /></main>
    </>
  );
}
