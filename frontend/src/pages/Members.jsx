import { useState } from 'react';
import { api } from '../api.js';
import { useAuth } from '../auth.jsx';
import { Empty, Field, Modal, Notice, PageHead, Pager, Tag, useLoad } from '../ui.jsx';
import { MEMBER_STATUS, ROLE, WH_STATUS, fmt } from '../labels.js';

const count = (m) => m.warehouseResponses?.length ?? 0;

export default function Members() {
  const { me } = useAuth();
  const [p, setP] = useState(0);
  const [detailId, setDetailId] = useState(null);
  const [msg, setMsg] = useState({ kind: 'error', text: '' });
  const list = useLoad(() => api('/api/v1/admin/members/findAll', { params: { page: p, size: 20, sort: 'id,desc' } }), [p]);
  const rows = list.data?.content || [];

  const approve = async (m) => {
    try { await api('/api/v1/admin/members/approval', { method: 'PATCH', params: { memberId: m.id } }); setMsg({ kind: 'ok', text: `${m.name}님의 가입을 승인했습니다.` }); list.reload(); }
    catch (err) { setMsg({ kind: 'error', text: `가입 승인 실패: ${err.message}` }); }
  };

  const changeRole = async (m, role) => {
    if (m.id === me.id) { setMsg({ kind: 'error', text: '본인의 등급은 변경할 수 없습니다.' }); return; }
    // 창고 권한이 남아 있는 담당자는 일반 사용자로 바로 바꿀 수 없음 → 안내 후 권한 박탈 창을 연다
    if (role === 'USER' && count(m) > 0) {
      setMsg({ kind: 'error', text: `${m.name}님은 ${count(m)}개 창고에 권한이 있어 일반 사용자로 바로 변경할 수 없습니다. 창고 권한을 먼저 박탈한 뒤 다시 변경해 주세요.` });
      setDetailId(m.id);
      return;
    }
    try {
      await api('/api/v1/admin/members/role', { method: 'PATCH', params: { memberId: m.id }, body: role });
      setMsg({ kind: 'ok', text: `${m.name}님의 등급을 ${ROLE[role]}(으)로 변경했습니다.` }); list.reload();
    } catch (err) {
      const hint = err.status === 403 && role === 'USER' ? ' 해당 사용자의 창고 권한을 먼저 박탈해 주세요.' : '';
      setMsg({ kind: 'error', text: `등급 변경 실패: ${err.message}${hint}` });
    }
  };

  return (
    <>
      <PageHead title="회원 관리" desc="이름을 누르면 담당 창고를 확인하고 창고 권한을 부여·박탈할 수 있습니다." />
      <Notice kind={msg.kind}>{msg.text || list.error}</Notice>
      {!list.loading && !rows.length && !list.error && <Empty />}
      {rows.length > 0 && (
        <table>
          <thead><tr><th>ID</th><th>아이디</th><th>이름</th><th>등급</th><th>담당 창고</th><th>상태</th><th>가입일</th><th /></tr></thead>
          <tbody>
            {rows.map((m) => (
              <tr key={m.id}>
                <td className="num">{m.id}</td><td>{m.loginId}</td>
                <td><button className="link" onClick={() => setDetailId(m.id)}>{m.name}</button></td>
                <td>
                  {m.role === 'ADMIN'
                    ? <span>{ROLE.ADMIN}{m.id === me.id && ' (본인)'}</span>
                    : (
                      <select value={m.role} disabled={m.status !== 'APPROVED'} aria-label={`${m.name} 등급`}
                        onChange={(e) => changeRole(m, e.target.value)}>
                        <option value="USER">{ROLE.USER}</option>
                        <option value="WAREHOUSE_MANAGER">{ROLE.WAREHOUSE_MANAGER}</option>
                      </select>
                    )}
                </td>
                <td>{m.role === 'WAREHOUSE_MANAGER' ? `${count(m)}곳` : '-'}</td>
                <td><Tag tone={m.status === 'APPROVED' ? 'in' : m.status === 'PENDING' ? 'wait' : 'idle'}>{MEMBER_STATUS[m.status]}</Tag></td>
                <td>{fmt(m.createdAt)}</td>
                <td className="actions">{m.status === 'PENDING' && <button onClick={() => approve(m)}>승인</button>}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <Pager page={list.data} onPage={setP} />
      {detailId && <MemberDialog memberId={detailId} onClose={() => setDetailId(null)} onChanged={list.reload} />}
    </>
  );
}

function MemberDialog({ memberId, onClose, onChanged }) {
  const m = useLoad(() => api('/api/v1/admin/members/find', { params: { memberId } }), [memberId]);
  const all = useLoad(() => api('/api/v1/admin/warehouse/all'), []);
  const [pick, setPick] = useState('');
  const [msg, setMsg] = useState({ kind: 'ok', text: '' });
  const member = m.data;
  const owned = member?.warehouseResponses || [];
  const ownedIds = new Set(owned.map((w) => w.id));
  const candidates = (all.data || []).filter((w) => !ownedIds.has(w.id));
  const picked = candidates.find((w) => String(w.id) === pick);
  const canGrant = member?.role === 'WAREHOUSE_MANAGER' && member?.status === 'APPROVED';

  const act = async (label, kind, warehouseId) => {
    try {
      await api(`/api/v1/admin/members/authority/${kind}`, { method: 'PATCH', params: { memberId, warehouseId } });
      setMsg({ kind: 'ok', text: `${label} 완료` }); setPick(''); m.reload(); onChanged();
    } catch (err) { setMsg({ kind: 'error', text: `${label} 실패: ${err.message}` }); }
  };

  return (
    <Modal title={member ? `${member.name} (${member.loginId})` : '회원 정보'} onClose={onClose}>
      <Notice>{m.error}</Notice>
      {member && (
        <>
          <dl className="facts">
            <dt>등급</dt><dd>{ROLE[member.role]}</dd>
            <dt>상태</dt><dd>{MEMBER_STATUS[member.status]}</dd>
            <dt>가입일</dt><dd>{fmt(member.createdAt)}</dd>
          </dl>
          <h4>권한이 있는 창고</h4>
          {owned.length === 0
            ? <p className="empty">{member.role === 'WAREHOUSE_MANAGER' ? '권한이 부여된 창고가 없습니다.' : '창고 담당자 등급에서만 창고 권한을 부여할 수 있습니다.'}</p>
            : (
              <table>
                <thead><tr><th>코드</th><th>창고명</th><th>주소</th><th>상태</th><th /></tr></thead>
                <tbody>{owned.map((w) => (
                  <tr key={w.id}>
                    <td>{w.code}</td><td>{w.name}</td><td>{w.address}</td>
                    <td><Tag tone={w.status === 'ACTIVE' ? 'in' : 'idle'}>{WH_STATUS[w.status]}</Tag></td>
                    <td className="actions"><button className="ghost warn" onClick={() => act('창고 권한 박탈', 'revoke', w.id)}>권한 박탈</button></td>
                  </tr>
                ))}</tbody>
              </table>
            )}
          {owned.length > 0 && (
            <Notice kind="warn">일반 사용자로 등급을 변경하려면 위 창고의 권한을 모두 박탈해야 합니다.</Notice>
          )}
          {canGrant && (
            <div className="row">
              <Field label="창고 권한 부여">
                <select value={pick} onChange={(e) => setPick(e.target.value)}>
                  <option value="">창고 선택</option>
                  {candidates.map((w) => <option key={w.id} value={w.id}>{w.name} [{w.code}]{w.status !== 'ACTIVE' ? ' (중단)' : ''}</option>)}
                </select>
              </Field>
              <button disabled={!pick} onClick={() => act('창고 권한 부여', 'grant', Number(pick))}>권한 부여</button>
            </div>
          )}
          {picked && picked.status !== 'ACTIVE' && (
            <Notice kind="warn">운영이 중단된 창고입니다. 권한은 부여할 수 있지만, 운영을 재개하기 전에는 담당자가 입출고 작업을 할 수 없습니다.</Notice>
          )}
          <Notice kind={msg.kind}>{msg.text}</Notice>
        </>
      )}
    </Modal>
  );
}
