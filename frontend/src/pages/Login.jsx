import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../auth.jsx';
import Scene from '../Scene.jsx';
import { Field, Notice } from '../ui.jsx';

export default function Login() {
  const { me, login } = useAuth();
  const [f, setF] = useState({ id: '', pw: '', remember: false });
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  if (me) return <Navigate to="/" replace />;

  const submit = async (e) => {
    e.preventDefault();
    setErr(''); setBusy(true);
    try {
      const r = await login(f.id, f.pw, f.remember);
      if (!r.ok) {
        setErr(r.message);
        return;
      }
    } catch (err) {
      setErr(err instanceof TypeError ? '서버에 연결할 수 없습니다. Spring 서버와 Vite 실행 상태를 확인해 주세요.' : err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="stage">
      <Scene />
      <div className="stage-in">
        <section className="copy">
          <h1><span className="wm">WMS</span><span className="sub">창고 관리 시스템</span></h1>
          <p>재고 현황과 입출고 작업을 한 곳에서 관리합니다.</p>
        </section>
        <form className="signin" onSubmit={submit}>
          <h2>로그인</h2>
          <Field label="아이디"><input autoFocus value={f.id} onChange={(e) => setF({ ...f, id: e.target.value })} required /></Field>
          <Field label="비밀번호"><input type="password" value={f.pw} onChange={(e) => setF({ ...f, pw: e.target.value })} required /></Field>
          <label className="check"><input type="checkbox" checked={f.remember} onChange={(e) => setF({ ...f, remember: e.target.checked })} /> 로그인 유지</label>
          <Notice>{err}</Notice>
          <button disabled={busy}>{busy ? '로그인 중…' : '로그인'}</button>
          <p className="alt">계정이 없으신가요? <Link to="/register">계정 등록 요청</Link></p>
        </form>
      </div>
    </div>
  );
}
