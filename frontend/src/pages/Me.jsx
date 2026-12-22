import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import { Field, Notice, PageHead } from '../ui.jsx';
import { MEMBER_STATUS, ROLE, fmt } from '../labels.js';

export default function Me() {
  const { me, refresh, logout } = useAuth();
  const nav = useNavigate();
  const [f, setF] = useState({ name: '', password: '' });
  const [msg, setMsg] = useState({ kind: 'ok', text: '' });

  const save = async (e) => {
    e.preventDefault();
    // 비어 있는 항목은 보내지 않음 (서버는 null이면 수정 안 함, 공백 문자열은 거부)
    const body = Object.fromEntries(Object.entries(f).filter(([, v]) => v.trim() !== ''));
    if (!Object.keys(body).length) return;
    try {
      await api('/api/v1/members', { method: 'PUT', body });
      setF({ name: '', password: '' });
      await refresh();
      setMsg({ kind: 'ok', text: '정보를 수정했습니다.' });
    } catch (err) { setMsg({ kind: 'error', text: err.message }); }
  };

  const withdraw = async () => {
    if (!window.confirm('정말 탈퇴하시겠습니까? 계정은 사용할 수 없게 됩니다.')) return;
    try { await api('/api/v1/members', { method: 'DELETE' }); await logout(); nav('/signin', { replace: true }); }
    catch (err) { setMsg({ kind: 'error', text: err.message }); }
  };

  return (
    <>
      <PageHead title="내 정보" desc="계정 정보를 확인하고 수정합니다." />
      <dl className="facts">
        <dt>아이디</dt><dd>{me.loginId}</dd>
        <dt>이름</dt><dd>{me.name}</dd>
        <dt>등급</dt><dd>{ROLE[me.role]}</dd>
        <dt>상태</dt><dd>{MEMBER_STATUS[me.status]}</dd>
        <dt>가입일</dt><dd>{fmt(me.createdAt)}</dd>
      </dl>
      {me.role === 'USER' && <Notice kind="ok">창고 담당자 권한은 관리자가 부여합니다. 부여되면 입출고 메뉴를 사용할 수 있습니다.</Notice>}
      <form className="panel" onSubmit={save}>
        <h3>정보 수정</h3>
        <div className="row">
          <Field label="새 이름"><input value={f.name} onChange={(e) => setF({ ...f, name: e.target.value })} /></Field>
          <Field label="새 비밀번호"><input type="password" value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} /></Field>
          <button>저장</button>
        </div>
      </form>
      <Notice kind={msg.kind}>{msg.text}</Notice>
      <button className="danger" onClick={withdraw}>회원 탈퇴</button>
    </>
  );
}
