import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth.jsx';
import Layout from './Layout.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Home from './pages/Home.jsx';
import Inventory from './pages/Inventory.jsx';
import Products from './pages/Products.jsx';
import Warehouses from './pages/Warehouses.jsx';
import Movements from './pages/Movements.jsx';
import History from './pages/History.jsx';
import Members from './pages/Members.jsx';
import Me from './pages/Me.jsx';

const A = 'ADMIN', M = 'WAREHOUSE_MANAGER';

function Guard({ roles, children }) {
  const { me, ready } = useAuth();
  if (!ready) return <p className="empty center">불러오는 중…</p>;
  if (!me) return <Navigate to="/signin" replace />;
  if (roles && !roles.includes(me.role)) return <Navigate to="/" replace />;
  return children;
}

export default function App() {
  return (
    <Routes>
      <Route path="/signin" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="inventory" element={<Guard roles={[A, M]}><Inventory /></Guard>} />
        <Route path="movements" element={<Guard roles={[A, M]}><Movements /></Guard>} />
        <Route path="history" element={<Guard roles={[A, M]}><History /></Guard>} />
        <Route path="products" element={<Guard roles={[A]}><Products /></Guard>} />
        <Route path="warehouses" element={<Guard roles={[A]}><Warehouses /></Guard>} />
        <Route path="members" element={<Guard roles={[A]}><Members /></Guard>} />
        <Route path="me" element={<Guard><Me /></Guard>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
