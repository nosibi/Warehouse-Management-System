import { useEffect } from 'react';
import { useAuth } from '../auth.jsx';
import Scene from '../Scene.jsx';
import { ROLE } from '../labels.js';

const FLOW = [
  { number: '01', title: '상품을 등록하고', text: '관리할 상품의 이름과 SKU를 등록해 재고 관리의 기준을 만듭니다.', mark: 'SKU' },
  { number: '02', title: '창고별 재고를 확인하고', text: '창고와 상품을 기준으로 현재 수량을 한 화면에서 확인합니다.', mark: 'QTY' },
  { number: '03', title: '입출고를 기록합니다', text: '요청을 등록하고 처리하면 재고에 반영되며, 완료 이력으로 남습니다.', mark: 'IN / OUT' },
];

function SectionLabel({ children }) {
  return <p className="home-eyebrow"><span />{children}</p>;
}

function FlowIcon({ mark }) {
  return <span className="flow-mark" aria-hidden="true">{mark}</span>;
}

export default function Home() {
  const { me } = useAuth();

  useEffect(() => {
    const items = document.querySelectorAll('.scroll-reveal');
    if (!('IntersectionObserver' in window)) {
      items.forEach((item) => item.classList.add('is-visible'));
      return undefined;
    }
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible');
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.15 });
    items.forEach((item) => observer.observe(item));
    return () => observer.disconnect();
  }, []);

  return (
    <div className="home-page">
      <section className="home-hero" aria-labelledby="home-title">
        <Scene forkliftX={920} />
        <div className="home-hero-shade" />
        <div className="home-hero-content">
          <SectionLabel>WAREHOUSE MANAGEMENT SYSTEM</SectionLabel>
          <h1 id="home-title">창고의 흐름을<br /><em>한곳에서.</em></h1>
          <p className="home-hero-lead">상품, 재고, 입출고 기록을 연결해<br className="desktop-break" /> 창고 운영을 더 분명하게 관리합니다.</p>
          {me && <p className="home-welcome">{me.name}님, {ROLE[me.role]} 계정으로 로그인했습니다.</p>}
        </div>
        <a className="scroll-cue" href="#wms-intro" aria-label="WMS 소개로 스크롤">
          <span className="scroll-cue-line" />
          <span>SCROLL TO EXPLORE</span>
        </a>
      </section>

      <section className="home-section intro-section scroll-reveal" id="wms-intro">
        <div className="intro-copy">
          <SectionLabel>ONE CONNECTED WORKFLOW</SectionLabel>
          <h2>입고부터 출고까지,<br />재고의 흐름을 기록합니다.</h2>
          <p>WMS는 창고에 어떤 상품이 있고, 수량이 어떻게 바뀌었는지 관리하는 시스템입니다. 이 화면에서는 상품과 창고 정보를 바탕으로 현재 재고를 확인하고, 입출고 요청과 처리 이력을 이어서 관리할 수 있습니다.</p>
        </div>
        <div className="intro-side" aria-label="재고 관리 흐름 요약">
          <div className="flow-line"><span className="flow-dot" /><span className="flow-line-fill" /><span className="flow-dot orange" /></div>
          <div className="flow-side-row"><span>INBOUND</span><strong>입고 처리</strong><small>재고 증가</small></div>
          <div className="flow-side-row"><span>OUTBOUND</span><strong>출고 처리</strong><small>재고 감소</small></div>
          <div className="inventory-chip"><span>현재 재고</span><b>입출고 처리 결과 반영</b><span className="chip-check">✓</span></div>
        </div>
      </section>

      <section className="home-section workflow-section scroll-reveal">
        <div className="section-heading">
          <SectionLabel>HOW IT WORKS</SectionLabel>
          <h2>업무는 이어지고,<br className="mobile-break" /> 기록은 쌓입니다.</h2>
          <p>세 가지 핵심 정보가 연결되어 창고의 재고 변화를 설명합니다.</p>
        </div>
        <div className="flow-cards">
          {FLOW.map((item) => (
            <article className="flow-card" key={item.number}>
              <div className="flow-card-top"><span>{item.number}</span><FlowIcon mark={item.mark} /></div>
              <h3>{item.title}</h3>
              <p>{item.text}</p>
            </article>
          ))}
        </div>
      </section>

      <section className="home-section movement-section scroll-reveal">
        <div className="movement-copy">
          <SectionLabel>TRACE EVERY MOVEMENT</SectionLabel>
          <h2>수량만 보는 게 아니라,<br />변경 이력까지 확인합니다.</h2>
          <p>입출고 요청은 처리 전 상태로 등록되고, 담당자가 처리하면 재고에 반영됩니다. 완료 시각과 작업자, 상품별 변동 수량이 이력에 남아 재고가 바뀐 이유를 확인할 수 있습니다.</p>
        </div>
        <div className="movement-board" aria-label="입출고 이력 예시">
          <div className="board-top"><span>STOCK MOVEMENT</span><span className="board-live"><i /> 운영 흐름</span></div>
          <div className="board-row"><span className="board-icon inbound">↓</span><span><b>입고 처리</b><small>상품 재고에 수량 반영</small></span><strong className="quantity-plus">+ 수량</strong></div>
          <div className="board-row"><span className="board-icon outbound">↑</span><span><b>출고 처리</b><small>재고 차감 및 처리 기록</small></span><strong className="quantity-minus">− 수량</strong></div>
          <div className="board-foot"><span>창고 · 상품 · 작업자</span><span>완료 이력으로 보관</span></div>
        </div>
      </section>

      <section className="home-section access-section scroll-reveal">
        <div className="access-heading">
          <SectionLabel>WORKSPACE ACCESS</SectionLabel>
          <h2>맡은 역할에 맞는<br />창고 업무를 제공합니다.</h2>
          <p>계정 역할과 창고 권한에 따라 사용할 수 있는 메뉴가 달라집니다. 실제 기능은 상단 메뉴에서 이동해 사용하세요.</p>
        </div>
        <div className="role-list">
          <div className="role-row"><span className="role-index">01</span><div><b>관리자</b><p>상품·창고·회원 관리와 전체 재고 및 이력 조회</p></div><span className="role-arrow">↗</span></div>
          <div className="role-row"><span className="role-index">02</span><div><b>창고 담당자</b><p>담당 창고의 재고 확인, 입출고 처리와 이력 조회</p></div><span className="role-arrow">↗</span></div>
          <div className="role-row"><span className="role-index">03</span><div><b>사용자</b><p>내 계정 정보를 확인하고 관리</p></div><span className="role-arrow">↗</span></div>
        </div>
      </section>

      <footer className="home-footer"><b>WMS</b><span>창고의 현재와 변화를 연결합니다.</span><a href="#home-title">맨 위로 ↑</a></footer>
    </div>
  );
}
