import { useCallback, useEffect, useState } from 'react';

// 비동기 조회 훅
export function useLoad(fn, deps = []) {
  const [state, setState] = useState({ data: null, error: null, loading: true });
  const run = useCallback(async () => {
    setState((s) => ({ ...s, loading: true, error: null }));
    try { setState({ data: await fn(), error: null, loading: false }); }
    catch (e) { setState({ data: null, error: e.message, loading: false }); }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);
  useEffect(() => { run(); }, [run]);
  return { ...state, reload: run };
}

export const Notice = ({ kind = 'error', children }) =>
  children ? <p className={`notice ${kind}`} role={kind === 'error' ? 'alert' : 'status'}>{children}</p> : null;

export const Field = ({ label, children }) => (
  <label className="field"><span>{label}</span>{children}</label>
);

export const Tag = ({ tone = '', children }) => <span className={`tag ${tone}`}>{children}</span>;
export const Empty = ({ children = '데이터가 없습니다.' }) => <p className="empty">{children}</p>;

export const PageHead = ({ title, desc, children }) => (
  <div className="pagehead">
    <div><h2>{title}</h2>{desc && <p>{desc}</p>}</div>
    {children}
  </div>
);

export function Pager({ page, onPage }) {
  if (!page || page.totalPages <= 1) return null;
  return (
    <div className="pager">
      <button className="ghost" disabled={page.number === 0} onClick={() => onPage(page.number - 1)}>이전</button>
      <span>{page.number + 1} / {page.totalPages}</span>
      <button className="ghost" disabled={page.number + 1 >= page.totalPages} onClick={() => onPage(page.number + 1)}>다음</button>
    </div>
  );
}

export function Modal({ title, onClose, children }) {
  useEffect(() => {
    const onKey = (e) => e.key === 'Escape' && onClose();
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [onClose]);
  return (
    <div className="overlay" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div className="dialog" role="dialog" aria-modal="true" aria-label={title}>
        <header><h3>{title}</h3><button className="ghost" onClick={onClose}>닫기</button></header>
        {children}
      </div>
    </div>
  );
}
