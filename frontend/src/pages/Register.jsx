import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import Scene from '../Scene.jsx';
import { Field, Notice } from '../ui.jsx';

export default function Register() {
  const [f, setF] = useState({ loginId: '', password: '', name: '' });
  const [msg, setMsg] = useState({ kind: 'error', text: '' });
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    try {
      await api('/api/v1/members/enroll', { method: 'POST', body: f });
      setMsg({ kind: 'ok', text: '등록 요청이 접수되었습니다. 관리자가 승인하면 로그인할 수 있습니다.' });
      setF({ loginId: '', password: '', name: '' });
    } catch (err) {
      setMsg({ kind: 'error', text: err.status === 409 ? '이미 사용 중인 아이디입니다.' : err.message });
    }
  };

  return (
    <div className="stage">
      <Scene />
      <div className="stage-in">
        <section className="copy">
          <h1><span className="wm">WMS</span><span className="sub">창고 관리 시스템</span></h1>
          <p>계정을 등록하면 관리자 승인 후 사용할 수 있습니다.</p>
        </section>
        <form className="signin" onSubmit={submit}>
          <h2>계정 등록 요청</h2>
          <Field label="이름"><input value={f.name} onChange={set('name')} required /></Field>
          <Field label="아이디"><input value={f.loginId} onChange={set('loginId')} required /></Field>
          <Field label="비밀번호"><input type="password" value={f.password} onChange={set('password')} required /></Field>
          <Notice kind={msg.kind}>{msg.text}</Notice>
          <button>등록 요청</button>
          <p className="alt"><Link to="/signin">로그인으로 돌아가기</Link></p>
        </form>
      </div>
    </div>
  );
}
