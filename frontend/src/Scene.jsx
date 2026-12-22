// 창고에서 지게차가 작업하는 모습을 SVG로 그린 배경 일러스트 (사진 없음)
const INK = '#14283B', STEEL = '#2C5A7C', SAFETY = '#F28C1B', BOX = ['#C9A06A', '#B98C57', '#D4B07C', '#BF9660'];

function Rack({ x, y, w, h, tiers = 3, seed = 1 }) {
  const gap = h / tiers;
  const parts = [];
  for (let t = 0; t < tiers; t++) {
    const beamY = y + gap * (t + 1) - 8;
    let cx = x + 14, k = seed * 5 + t * 3;
    while (cx < x + w - 50) {
      const bw = 34 + ((k * 13) % 30), bh = 26 + ((k * 7) % 24), wrapped = k % 5 === 0;
      parts.push(
        <g key={`${t}-${cx}`}>
          <rect x={cx} y={beamY - bh} width={bw} height={bh} fill={wrapped ? '#E6ECF0' : BOX[k % 4]} />
          <rect x={cx + bw / 2 - 2} y={beamY - bh} width="4" height={bh} fill="rgba(255,255,255,.35)" />
        </g>
      );
      cx += bw + 8 + (k % 9); k += 1;
    }
    parts.push(<rect key={`b${t}`} x={x} y={beamY} width={w} height="8" fill={SAFETY} />);
  }
  return (
    <g>
      {parts}
      <rect x={x} y={y} width="8" height={h} fill={STEEL} />
      <rect x={x + w - 8} y={y} width="8" height={h} fill={STEEL} />
      <rect x={x} y={y} width={w} height="6" fill={STEEL} />
    </g>
  );
}

function Lamp({ x }) {
  return (
    <g>
      <line x1={x} y1="92" x2={x} y2="132" stroke="#8FA0AD" strokeWidth="3" />
      <path d={`M${x - 34} 150 L${x - 18} 132 H${x + 18} L${x + 34} 150 Z`} fill="#5C6E7C" />
      <ellipse cx={x} cy="152" rx="30" ry="5" fill="#FFF6D6" />
      <ellipse cx={x} cy="300" rx="120" ry="150" fill="url(#glow)" />
    </g>
  );
}

function Forklift() {
  return (
    <g>
      {/* 마스트와 포크 */}
      <rect x="42" y="40" width="12" height="266" fill="#3A4856" />
      <rect x="66" y="40" width="10" height="266" fill="#2E3A46" />
      <rect x="42" y="40" width="34" height="8" fill="#2E3A46" />
      <rect x="34" y="150" width="48" height="70" fill="#4B5A68" />
      <rect x="-124" y="207" width="164" height="9" rx="2" fill="#5B6975" />
      {/* 팔레트와 적재물 */}
      <rect x="-120" y="190" width="152" height="17" fill="#B88A55" />
      {[-84, -36, 12].map((gx) => <rect key={gx} x={gx} y="196" width="14" height="11" fill="#7C5A32" />)}
      <rect x="-114" y="130" width="68" height="60" fill="#D1A672" />
      <rect x="-82" y="130" width="4" height="60" fill="rgba(255,255,255,.4)" />
      <rect x="-44" y="140" width="72" height="50" fill="#C4945D" />
      <rect x="-10" y="140" width="4" height="50" fill="rgba(255,255,255,.4)" />
      <rect x="-100" y="84" width="56" height="46" fill="#D9B684" />
      <rect x="-74" y="84" width="4" height="46" fill="rgba(255,255,255,.4)" />
      {/* 차체 */}
      <path d="M96 270 L96 196 Q96 182 110 182 L206 182 L236 154 L322 154 Q340 154 340 172 L340 262 Q340 274 326 274 L150 274 Z" fill={SAFETY} />
      <rect x="96" y="252" width="244" height="12" fill="#D9780F" />
      <rect x="110" y="190" width="12" height="10" fill="#FFF3C2" />
      <text x="196" y="236" fontSize="22" fill="#fff" fontFamily="'Black Han Sans', sans-serif" letterSpacing="2">WMS</text>
      {/* 운전자 */}
      <rect x="236" y="100" width="10" height="52" fill="#1F2A34" />
      <rect x="196" y="138" width="46" height="14" rx="4" fill="#1F2A34" />
      <rect x="186" y="142" width="36" height="14" rx="6" fill="#2B3440" />
      <rect x="176" y="150" width="12" height="34" rx="4" fill="#2B3440" />
      <rect x="200" y="100" width="34" height="44" rx="9" fill="#1F3F5C" />
      <rect x="204" y="104" width="26" height="36" rx="5" fill="#D7E02B" opacity=".92" />
      <circle cx="216" cy="86" r="13" fill="#E9B995" />
      <path d="M201 84 A15 15 0 0 1 231 84 Z" fill="#F4F4F2" />
      <rect x="199" y="83" width="36" height="4" rx="2" fill="#F4F4F2" />
      <line x1="224" y1="114" x2="168" y2="130" stroke="#1F3F5C" strokeWidth="9" strokeLinecap="round" />
      <line x1="168" y1="130" x2="152" y2="176" stroke="#2A3642" strokeWidth="5" />
      <line x1="160" y1="116" x2="176" y2="138" stroke="#2A3642" strokeWidth="4" strokeLinecap="round" />
      {/* 헤드가드 */}
      <rect x="118" y="62" width="7" height="122" fill="#2A3642" />
      <rect x="262" y="62" width="7" height="92" fill="#2A3642" />
      <rect x="104" y="54" width="186" height="10" rx="3" fill="#2A3642" />
      {[0, 1, 2, 3, 4].map((i) => <rect key={i} x={116 + i * 34} y="64" width="4" height="8" fill="#2A3642" />)}
      <circle cx="240" cy="46" r="6" fill="#FFB020" />
      {/* 바퀴 */}
      <circle cx="95" cy="268" r="38" fill="#1F2A34" /><circle cx="95" cy="268" r="16" fill="#8795A1" /><circle cx="95" cy="268" r="5" fill="#1F2A34" />
      <circle cx="268" cy="278" r="28" fill="#1F2A34" /><circle cx="268" cy="278" r="12" fill="#8795A1" /><circle cx="268" cy="278" r="4" fill="#1F2A34" />
    </g>
  );
}

export default function Scene({ forkliftX = 640 }) {
  return (
    <svg className="scene" viewBox="0 0 1600 800" preserveAspectRatio="xMidYMax slice" aria-hidden="true" focusable="false">
      <defs>
        <linearGradient id="wall" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stopColor="#CFD9E0" /><stop offset="1" stopColor="#EEF2F5" /></linearGradient>
        <linearGradient id="floor" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stopColor="#C7CFD6" /><stop offset="1" stopColor="#DDE3E8" /></linearGradient>
        <radialGradient id="glow"><stop offset="0" stopColor="#FFF3C4" stopOpacity=".5" /><stop offset="1" stopColor="#FFF3C4" stopOpacity="0" /></radialGradient>
      </defs>
      <rect width="1600" height="800" fill="url(#wall)" />
      {/* 천장 트러스 */}
      <rect width="1600" height="92" fill="#B9C6D0" />
      <polyline points="0,92 100,20 200,92 300,20 400,92 500,20 600,92 700,20 800,92 900,20 1000,92 1100,20 1200,92 1300,20 1400,92 1500,20 1600,92" fill="none" stroke="#98A9B6" strokeWidth="5" />
      {[0, 1, 2, 3, 4, 5, 6, 7].map((i) => <rect key={i} x={40 + i * 200} y="108" width="130" height="34" fill="#F6FAFC" opacity=".75" />)}
      {[170, 560, 950, 1340].map((x) => <Lamp key={x} x={x} />)}
      {/* 선반 랙 */}
      <g opacity=".92">
        <Rack x={-20} y={290} w={560} h={360} seed={1} />
        <Rack x={580} y={310} w={440} h={340} seed={3} />
        <Rack x={1060} y={280} w={560} h={370} seed={5} />
      </g>
      {/* 바닥 */}
      <rect y="640" width="1600" height="160" fill="url(#floor)" />
      <rect y="736" width="1600" height="8" fill="#E8B923" />
      {Array.from({ length: 14 }, (_, i) => <rect key={i} x={i * 130 - 20} y="690" width="70" height="4" fill="#F4F6F8" opacity=".8" />)}
      <ellipse cx={forkliftX + 100} cy="728" rx="230" ry="16" fill="#14283B" opacity=".18" />
      <g transform={`translate(${forkliftX} 419)`}><g className="forklift"><Forklift /></g></g>
    </svg>
  );
}
