'use strict';

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
const repo = 'https://github.com/CoolFreeze23/head-in-a-jar';
const version = '0.8.6';
const releases = repo + '/releases/tag/v' + version;
const asset = repo + '/releases/download/v' + version + '/head-in-a-jar-' + version + '.jar';
const profile = asset.replace(/\.jar$/, '.mrpack');
const topics = new Map(catalog.topics.map(item => [item.id, item]));
const groups = catalog.departments;
const media = catalog.media;
const allKeys = Object.keys(media);
const groupOf = id => groups.findIndex(group => group.ids.includes(id));
const bulletins = [
  {version, day:29, title:{en:'Paid Training',pt:'Treinamento Remunerado'}},
  {version:'0.8.5', day:13, title:{en:'Orientation Day',pt:'Dia de Integração'}},
  {version:'0.8.4', day:6, title:{en:'The Copper Workforce',pt:'A Força de Trabalho de Cobre'}},
  {version:'0.8.3', day:5, title:{en:'The Company Airship',pt:'O Dirigível da Empresa'}}
];
const isRecent = item => bulletins.some(b => b.version === item.version);
const sheet = $('#sheet');
const viewer = $('#viewer');
const prefersStill = matchMedia('(prefers-reduced-motion: reduce)');
let lang = navigator.language;
try { lang = localStorage.getItem('headinajar-lang') || lang; } catch {}
lang = (new URLSearchParams(location.search).get('lang') || lang).toLowerCase().startsWith('pt') ? 'pt' : 'en';
const say = (en, pt) => lang === 'pt' ? pt : en;
const esc = text => String(text ?? '').replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
const read = x => typeof x === 'string' ? x : x?.[lang] || x?.en || '';
const t = x => esc(read(x));
const pad = i => String(i).padStart(2, '0');
const words = s => String(s).toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'');
const manual = () => repo + '/tree/main/docs/handbook/' + say('en','pt-BR');
const symbols = {
  download:'<path d="M12 3v12m-5-5 5 5 5-5M4 15v5h16v-5"/>',
  play:'<path d="M6 3.7 20 12 6 20.3z" fill="currentColor" stroke="none"/>',
  expand:'<path d="M4 9V4h5m6 0h5v5m0 6v5h-5m-6 0H4v-5"/>',
  globe:'<circle cx="12" cy="12" r="9.5"/><ellipse cx="12" cy="12" rx="4.1" ry="9.5"/><path d="M3 12h18"/>',
  down:'<path d="m6 9 6 6 6-6"/>',
  arrow:'<path d="M3 12h17m-7-7 7 7-7 7"/>',
  right:'<path d="m9 6 6 6-6 6"/>',
  left:'<path d="m15 6-6 6 6 6"/>',
  up:'<path d="M12 21V4m-7 7 7-7 7 7"/>',
  link:'<path d="M6 18 18 6M6 6h12v12"/>',
  close:'<path d="M5 5l14 14M19 5 5 19"/>',
  menu:'<path d="M3 6h18M3 12h18M3 18h18"/>',
  search:'<circle cx="10" cy="10" r="7"/><path d="m15.2 15.2 5.9 5.9"/>',
  plus:'<path d="M5 12h14m-7-7v14"/>',
  speaker:'<path d="M11 4 5 9H2v6h3l6 5zM15 8q4 4 0 8m3-11q7 7 0 14"/>',
  memo:'<path d="M3 8h5l11-5v15L8 13H3zM6 13l2 7h4l-2-6m12-6v5M8 8v5"/>',
  photo:'<rect x="3" y="4" width="18" height="16" rx="1"/><circle cx="8" cy="9" r="1"/><path d="m4 18 5-5 3 3 4-5 5 6"/>',
  git:'<path stroke="none" fill="currentColor" d="M12 .7a11.6 11.6 0 0 0-3.67 22.61c.58.1.8-.25.8-.56v-2.19c-3.22.7-3.9-1.36-3.9-1.36-.53-1.34-1.29-1.7-1.29-1.7-1.05-.72.08-.71.08-.71 1.17.08 1.78 1.2 1.78 1.2 1.04 1.77 2.71 1.26 3.37.96.11-.75.41-1.26.74-1.55-2.58-.29-5.29-1.29-5.29-5.73 0-1.27.46-2.31 1.2-3.12-.12-.3-.52-1.48.12-3.08 0 0 .98-.31 3.2 1.19a11.1 11.1 0 0 1 5.82 0c2.22-1.5 3.19-1.19 3.19-1.19.65 1.6.24 2.78.12 3.08a4.5 4.5 0 0 1 1.2 3.12c0 4.45-2.72 5.43-5.31 5.72.42.36.79 1.06.79 2.15v3.21c0 .31.21.67.8.56A11.6 11.6 0 0 0 12 .7Z"/>'
};
function icon(key, size = 20) {
  return `<svg aria-hidden="true" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${symbols[key]}</svg>`;
}
const brand = () => `<a class="brand" href="#top"><img src="m/mark.svg" width="34" height="37" alt="">Noggin &amp; Sons<sup>™</sup></a>`;
const label = text => `<span class="eyebrow"><i aria-hidden="true"></i>${text}</span>`;
const action = () => `<a class="btn primary" href="#download">${icon('download',21)}${say('Download mod','Baixar mod')}</a>`;
const latest = () => t(bulletins[0].title);
const colTitle = (n) => say('Dept.','Depto.')+' '+pad(n+1);

// Start and length in milliseconds. Each slice is an original Head in a Jar effect.
const cueBank={
  switch:[[128,135]],
  knock:[[359,320],[775,315],[1186,319]],
  tink:[[1601,288],[1985,296]],
  fit:[[2377,346],[2819,343]],
  wheels_down:[[3258,708]],
  wheels_up:[[4062,470]],
  tip_over:[[4628,566]],
  sit_up:[[5290,554]],
  goggles:[[5940,176]],
  disconnect:[[6212,361]],
  lift:[[6669,407],[7172,456]],
  throw:[[7724,550],[8370,550]],
  land:[[9016,300],[9412,303]],
  recall:[[9811,512]],
  dock:[[10419,160]],
  fire:[[10675,490],[11261,490],[11847,490]],
  crack:[[12433,210],[12739,210]],
  repair:[[13045,340],[13481,340]],
  hire:[[13917,312]],
  release:[[14325,411]],
  badge:[[14832,410]],
  sample:[[15338,220]],
  spin:[[15654,750]],
  settle:[[16500,390]],
  read:[[16986,270]],
  splice:[[17352,870]],
  accept:[[18318,350]],
  sort:[[18764,500]],
  toss:[[19360,297]],
  open:[[19753,304]],
  shut:[[20153,350],[20599,350]],
  reject:[[21045,344]],
  wind:[[21485,1200]],
  unfurl:[[22781,437]],
  book:[[23314,140]],
  freight:[[23550,540]],
  winch:[[24186,310]],
  brake:[[24592,594]],
  latch:[[25282,440]],
  unlatch:[[25818,450]],
  turn:[[26364,250],[26710,250]],
  page:[[27056,136]],
  tick:[[27288,150]],
  stamp:[[27534,320]],
  back:[[27950,280]]
};

// One choice for the workshop, the field and the footage player. No Web Audio
// graph or sample download until sound is opted into. Silent loops stay silent.
const siteSound=(()=>{
  const key='headinajar-sound';
  let enabled=false,stamp=0,context,output,loading,bank;
  try{enabled=localStorage.getItem(key)==='on';}catch{}
  const playing=new Map(),lastVariant={};
  function control(){
    return `<button type="button" class="site-sound" data-site-sound aria-pressed="${enabled}"
      aria-label="${say('Site sound','Som do site')}" title="${title()}">
      <svg aria-hidden="true" viewBox="0 0 24 24" width="21" height="21" fill="currentColor">
        <path d="M2 9h4L13 3v18l-7-6H2z"/>
        <g fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="square">
          <path class="site-mute" d="m16.5 9.5 5 5m0-5-5 5"/>
          <path class="site-wave" d="M16 9q3 3 0 6m3-9q6 6 0 12"/>
        </g>
      </svg><span>${say('Sound','Som')}</span></button>`;
  }
  const title=()=>enabled?say('Mute site','Silenciar site'):say('Enable sound','Ativar som');
  function prepare(){
    if(!enabled||document.hidden)return;
    const Engine=window.AudioContext||window.webkitAudioContext;
    if(!Engine)return;
    try{
      if(!context){
        context=new Engine({latencyHint:'interactive'});
        output=context.createDynamicsCompressor();
        output.threshold.value=-6;output.knee.value=5;output.ratio.value=10;
        output.attack.value=.003;output.release.value=.09;
        output.connect(context.destination);
      }
      if(context.state!=='running')context.resume().catch(()=>{});
      if(!loading&&!bank){
        loading=fetch('m/sound/field-kit.mp3?v=audio8')
          .then(r=>{if(!r.ok)throw new Error(r.status);return r.arrayBuffer();})
          .then(data=>context.decodeAudioData(data))
          .then(buffer=>{bank=buffer;})
          .catch(()=>{loading=null;});
      }
    }catch{/* Video and input remain usable on browsers without Web Audio. */}
  }
  function stop(id){
    const job=playing.get(id);
    if(!job)return;
    playing.delete(id);
    const now=context.currentTime;
    job.gain.gain.setTargetAtTime(0,now,.004);
    for(const node of job.nodes)node.stop(now+.024);
  }
  function quiet(){
    stamp++;
    for(const id of playing.keys())stop(id);
  }
  // Each independent action owns its delayed cues. Changing a route mid-sort,
  // muting, or changing tools also cancels notes that haven't started yet.
  async function mix(id,steps,pan=0){
    if(!enabled||document.hidden)return;
    prepare();
    if(!context||!output||(!loading&&!bank))return;
    stop(id);
    const gain=context.createGain();
    const job={gain,nodes:new Set()};
    playing.set(id,job);
    if(!bank)await loading;
    if(playing.get(id)!==job)return;
    if(!bank||!enabled||document.hidden){playing.delete(id);return;}
    let out=gain;
    if(pan&&context.createStereoPanner){
      out=context.createStereoPanner();
      out.pan.value=Math.min(.5,Math.max(-.5,pan));
      gain.connect(out);
    }
    out.connect(output);
    function clean(){
      if(job.nodes.size)return;
      gain.disconnect();if(gain!==out)out.disconnect();
      if(playing.get(id)===job)playing.delete(id);
    }
    const base=context.currentTime;
    for(const [name,delay=0,level=1] of steps){
      const takes=cueBank[name];
      if(!takes)continue;
      // Cycle real takes without repeating the previous one.
      const i=lastVariant[name]=((lastVariant[name]??-1)+1)%takes.length;
      const [offset,length]=takes[i];
      const node=context.createBufferSource(),trim=context.createGain();
      node.buffer=bank;
      trim.gain.value=level;
      node.connect(trim);trim.connect(gain);
      job.nodes.add(node);
      node.onended=()=>{node.disconnect();trim.disconnect();job.nodes.delete(node);clean();};
      node.start(base+delay/1000,offset/1000,length/1000);
    }
    clean();
  }
  function set(on,persist=true){
    enabled=on;
    if(on)stamp++;
    if(persist)try{localStorage.setItem(key,on?'on':'off');}catch{}
    const button=$('[data-site-sound]');
    if(button){
      button.setAttribute('aria-pressed',String(on));
      button.title=title();
    }
    if(!enabled)quiet();
    for(const v of $$('video.field-move,video[data-site-film]')){
      if(v.muted===enabled)v.muted=!enabled;
    }
  }
  // The browser's built-in speaker in a modal is another way to change
  // the same preference, including while the header is behind the dialog.
  document.addEventListener('volumechange',e=>{
    const v=e.target;
    if(!v.matches?.('video[data-site-film]')||!v.isConnected)return;
    if(!v.closest(viewer.open?'#viewer':'#sheet[open]'))return;
    if(v.muted===enabled)set(!v.muted);
  },true);
  window.addEventListener('storage',e=>{if(e.key===key)set(e.newValue==='on',false);});
  document.addEventListener('visibilitychange',()=>{if(document.hidden)quiet();});
  window.addEventListener('pagehide',quiet);
  // Unlock on the actual input, before any async image decode for a desk.
  function warm(){
    if(enabled&&(!bank||context?.state!=='running'))prepare();
  }
  document.addEventListener('pointerdown',warm,{capture:true,passive:true});
  document.addEventListener('keydown',warm,true);
  document.addEventListener('click',e=>{
    if(!e.target.closest('[data-site-sound]'))return;
    set(!enabled);
    if(enabled)mix('switch',[['switch']]);
  });
  return {get stamp(){return stamp;},get on(){return enabled;},control,mix,stop,quiet};
})();
function playEffect(key,id='bench',level=1){
  siteSound.mix(id,[[key,0,level]]);
}
function deskSound(i,d,back){
  const cues=[
    back?[['release'],['tink',650]]:[['hire'],['badge',530+25*d.hire],['tink',650]],
    [
      [['sample'],['tink',410]],
      [['spin'],['settle',500]],
      [['read'],['tick',210,.7],['tick',325,.65],['tick',443,.7],['accept',575,.75]],
      [['splice'],['accept',620]]
    ][d.step-1],
    d.bin===2?[['sort'],['toss',295],['reject',810],['shut',1300,.65]]:
      [['sort'],['toss',295],['open',365],['tink',d.bin?995:910],['shut',d.bin?1270:1185]],
    back?[['unlatch'],['wind',60,.6],['latch',910,.65]]:[
      [['wind'],['unfurl',70]],
      [['book'],['wind',60],['latch',785,.8]],
      [['freight'],['winch',300],['wind',90,.8]],
      [['wind',0,.75],['brake',165],['latch',1010]]
    ][d.flight]
  ][i];
  if(cues)siteSound.mix('desk'+i,cues);
}
// Only purposeful navigation gets a quiet paper or key sound. Decorative
// movement, scrolling, typing, initial rendering and hover previews stay silent.
document.addEventListener('click',e=>{
  const el=e.target.closest('button,a');
  if(!el||el.disabled||viewer.open)return;
  if(el.matches('[data-day],[data-memo],[data-page],[data-jump],.cover-fit,#nav a[href^="#"],.brand[href="#top"]'))
    playEffect('page','paper');
  else if(el.matches('.lang,.hamburger,.lab-motion,[data-clear],[data-still],[data-dismiss]'))
    playEffect('tick','paper');
});
document.addEventListener('change',e=>{if(e.target.id==='reel')playEffect('page','paper');});

// The masthead and handbook cover share the same registration line and paper stock.
function coverHeader(){
  const links=[
    ['top',say('Overview','Início')], ['departments',say('Departments','Departamentos')],
    ['first-week',say('First week','Primeira semana')], ['footage',say('Footage','Galeria')],
    ['updates',say('What’s new','Novidades')]
  ];
  return `<a class="skip" href="#main">${say('Skip to content','Pular para o conteúdo')}</a>
    <div class="wrap bar office-bar">
      <a class="brand office-brand" href="#top">
        <svg viewBox="0 0 32 36" width="34" height="38" fill="currentColor" aria-hidden="true">
          <path fill-rule="evenodd" d="M4 0h24v6h-2v2h4v3h2v22h-3v3H3v-3H0V11h2V8h4V6H4zm3 2v2h18V2zm2 4v2h14V6zM5 10v3H3v18h2v2h22v-2h2V13h-2v-3z"/>
          <path fill-rule="evenodd" d="M6 16h20v14H6zm6 3v2h-2v4h2v2h8v-2h2v-4h-2v-2zm1 2h2v2h-2zm4 0h2v2h-2zM7 12h16v2H7z"/>
        </svg>Noggin &amp; Sons
      </a>
      <nav id="nav" aria-label="${say('Main navigation','Navegação principal')}">
        ${links.map(([id,title])=>`<a href="#${id}">${title}</a>`).join('')}
        <a class="mobile-download" href="#download">${say('Download','Baixar')}</a>
        <a class="mobile-repo" href="${repo}">GitHub ${icon('link',15)}</a>
      </nav>
      <div class="tools">
        ${siteSound.control()}
        <button type="button" class="lab-motion" aria-label="${say('Pause animations','Pausar animações')}">
          <svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" fill="currentColor"><path d="M3 2h3v12H3zm7 0h3v12h-3z"/></svg>
        </button>
        <div class="languages">
          <button class="lang" aria-label="${say('Language, English','Idioma, português')}" aria-controls="langs" aria-expanded="false">${say('EN','PT')}${icon('down',14)}</button>
          <div id="langs" hidden><button data-lang="en" lang="en" aria-pressed="${lang==='en'}">English</button><button lang="pt-BR" data-lang="pt" aria-pressed="${lang==='pt'}">Português (BR)</button></div>
        </div>
        <a class="office-download" href="#download">${say('Download','Baixar')} ${icon('download',19)}</a>
        <button class="hamburger" aria-label="Menu" aria-controls="nav" aria-expanded="false">${icon('menu',24)}</button>
      </div>
    </div>`;
}

function coverHero(){
  return `<section class="intro handbook" id="top" aria-labelledby="handbook-title">
    <div class="cover-page">
      <div class="cover-print">
        <div class="cover-kicker">${say('Employee handbook','Manual do funcionário')} <span>/</span> Minecraft 1.21.1 · NeoForge</div>
        <h1 id="handbook-title"><span>Head in</span> <span>a Jar<i aria-hidden="true"></i></span></h1>
        <p class="cover-claim">${say('Lose your head. Keep your job.','Perca a cabeça. Mantenha o emprego.')}</p>
      </div>
      <div class="cover-buttons">
        <a href="#download" class="cover-download">${say('Download mod','Baixar mod')}</a>
        <button class="cover-watch" data-play="operation"><span>${icon('play',26)}</span>${say('Watch gameplay','Ver em ação')}</button>
      </div>
      <div class="cover-product">
        <div class="cover-rays"></div><div class="cover-shadow"></div>
        <div class="cover-jar"><img src="m/bench/cover.webp?v=alpine3" width="1200" height="1200" fetchpriority="high" alt="${say('A player&rsquo;s head floating in a Life Support Jar','A cabeça de um jogador flutuando num pote de suporte vital')}">
          <canvas aria-hidden="true" data-loop="cover"></canvas>${paneControl(true)}
        </div>
        <a class="cover-fit" href="#workbench">
          <span>${say('Workbench','Bancada')} ${icon('arrow',19)}</span>
        </a>
        <span class="cover-stamp">${say('Approved','Aprovado')}</span>
        <a class="cover-guide" href="#jars-and-gear">
          <svg viewBox="0 0 100 105" aria-hidden="true" fill="none">
            <path d="M6 98 72 5h28" stroke="currentColor" stroke-width="2.5"/>
            <circle cx="6" cy="98" r="6" fill="currentColor" stroke="#fff2da" stroke-width="2"/>
          </svg>
          <span>${say('Life support jar','Pote de suporte vital')}</span>
        </a>
      </div>
    </div>
    <nav class="cover-strip" aria-label="${say('Jump to a department','Ir para um departamento')}">
      <div>${tour.map(({icon,tab},i)=>`<button data-jump="${i}"><img src="m/bench/ico-${icon==='hard_hat'?'staff_lanyard':icon}.webp" width="80" height="80" alt=""><span>${say(...tab)}</span></button>`).join('')}</div>
    </nav>
  </section>`;
}

// Equipment demonstrations. Each position is a separate, verified example.
const benchItems=[
  {id:'wheels',icon:'wheels',name:['Wheels','Rodinhas'],clip:'wheels',
   desc:['Half walking speed. Twice the paperwork.','Metade da velocidade. O dobro da papelada.'],
   watch:['Watch it roll','Ver em movimento'],action:['Fit wheels','Instalar rodinhas'],undo:['Lift the jar','Erguer o pote'],
   result:['Press Drive to roll. Four wheels, no knees.','Use a tecla das rodinhas pra andar. Quatro rodas, zero joelhos.']},
  {id:'telekinesis',icon:'telekinesis',name:['Telekinesis','Telecinese'],clip:'telekinesis',
   desc:['Use Ability to grab a block. Attack returns it. At speed.','Use Habilidade para pegar um bloco. Ataque devolve. Com força.'],
   watch:['Watch the throw','Ver o arremesso'],action:['Throw block','Arremessar bloco'],undo:['Recall block','Trazer de volta'],
   result:['The block has been transferred. The wall was not notified.','O bloco foi transferido. A parede não foi avisada.']},
  {id:'laser',icon:'lacrimal_laser',name:['Lacrimal Laser','Laser Lacrimal'],clip:'laser',
   desc:['Press Secondary to fire twin beams of tears.','Use a ação secundária para disparar dois feixes de lágrimas.'],
   watch:['Watch it fire','Ver os disparos'],action:['Fire laser','Disparar laser'],
   result:['Two hearts per shot. A perfectly healthy way to vent.','Dois corações por disparo. É bom pôr tudo pra fora.']},
  {id:'goggles',icon:'relay_goggles',name:['Relay Goggles','Óculos Retransmissores'],clip:'head_in_the_clouds',
   desc:['The chair fits these for you. Your head gets the view from your body.','A cadeira coloca os óculos em você. Sua cabeça vê o que o corpo vê.'],
   watch:['Watch the signal dip','Ver o sinal cair'],action:['Check range','Ver alcance'],undo:['Close readout','Fechar visor'],
   result:['Mk I reaches 48 blocks. Mk II reaches 160. Mk III reaches 640.','Mk I alcança 48 blocos. Mk II, 160. Mk III, 640.']},
  {id:'bare',icon:'life_support_jar',name:['No wheels','Sem rodinhas'],clip:'roll',
   desc:['Press Drive anyway. We admire your initiative.','Aperte a tecla das rodinhas mesmo assim. Admiramos a iniciativa.'],
   watch:['Watch it tip','Ver o tombo'],action:['Tip the jar','Tombar o pote'],undo:['Set upright','Pôr de pé'],
   result:['You can still roll. Allow extra time for hills.','Ainda dá para rolar. Saia mais cedo se tiver ladeira.']}
];
let benchIndex=0,benchOn=false;
const tipStrip=new Image();
const benchEffects={
  wheels:['wheels_up','wheels_down'],telekinesis:['recall','throw'],
  goggles:['disconnect','goggles'],bare:['sit_up','tip_over']
};
function benchPicture(key){return 'm/bench/'+key+'.webp'+(key.startsWith('ico-')||key.startsWith('loop-')?'':'?v=alpine3');}
function workbench(){
  return `<section id="workbench" aria-labelledby="bench-title">
    <div class="bench-shell">
      <div class="bench-heading"><div class="bench-dept">${colTitle(0)} <i>/</i> ${t(groups[0].name)}</div>
        <h2 id="bench-title">${say('Pick your <br>upgrades.','Escolha suas <br>melhorias.')}</h2>
        <p>${say('Try one at a time. Legs sold separately.','Teste um por vez. Pernas vendidas à parte.')}</p>
      </div>
      <div class="bench-specimen">
        <div class="bench-lift">
          <div class="contact"></div>
          <div class="bench-glow"></div>
          <div class="bench-machine">
            <div class="bench-tank">
              ${['bare','rest','wheels','goggles'].map(id=>`<img class="render-${id}" src="${benchPicture(id)}" alt="" width="1200" height="1200" loading="lazy" decoding="async">`).join('')}
              <canvas data-loop="wheels"></canvas>
              <canvas data-loop="bare"></canvas>
              <canvas data-loop="goggles"></canvas>${paneControl()}
              <span class="arc"></span>
              <span class="bench-fluid">${[0,1,2,3,4,5,6,7].map(i=>`<i style="--i:${i}"></i>`).join('')}</span>
              <div class="turn-strip"></div>
              <div class="link-rings"></div>
            </div>
            <div class="rails"></div>
            <div class="bench-wheels"><img src="${benchPicture('trolley')}" alt="" width="1200" height="1200" loading="lazy"><canvas data-loop="trolley"></canvas></div>
          </div>
          <button type="button" class="fit-part" aria-controls="fit-info"><span>${icon('plus',23)}</span><i></i><b></b></button>
        </div>
      </div>
      <div class="bench-options">
        <div class="slots" role="group" aria-label="${say('Try equipment','Experimentar equipamentos')}">
          ${benchItems.map(({icon,name},i)=>`<button type="button" draggable="true" data-slot="${i}" aria-label="${say(...name)}" aria-controls="fit-info" title="${say(...name)}">
            <img draggable="false" alt="" width="88" height="88" loading="lazy" src="${benchPicture('ico-'+icon)}"></button>`).join('')}
        </div>
        <div id="fit-info" aria-live="polite" aria-atomic="true"></div>
        <div class="bench-links"><button type="button" data-demo></button>
          <a class="module-guide" href="#jar-modules"></a>
        </div>
      </div>
      <div class="bench-pager">
        <button data-cycle="-1" aria-label="${say('Previous sample','Amostra anterior')}">${icon('arrow',25)}</button>
        <span></span>
        <button data-cycle="1" aria-label="${say('Next sample','Próxima amostra')}">${icon('arrow',25)}</button>
      </div>
    </div>
  </section>`;
}
function fitBench(index,on=false,focus=false,userInput=true){
  benchIndex=(index+benchItems.length)%benchItems.length;
  benchOn=on;
  const eq=benchItems[benchIndex], root=$('#workbench');
  const same=root.dataset.gear===eq.id;
  const tip=userInput&&same&&tipStrip.naturalWidth>0&&eq.id==='bare'&&on!==root.classList.contains('attached')&&motionEnabled();
  root.classList.remove('turning');
  if(tip){
    void root.offsetWidth;
    root.classList.add('turning');
  }
  if(userInput){
    if(!same&&!on)playEffect('fit');
    else if(eq.id!=='laser')playEffect(benchEffects[eq.id][+on]);
  }
  if(eq.id==='bare'&&motionEnabled()&&!tipStrip.src)tipStrip.src=benchPicture('tip');
  root.dataset.gear=eq.id;
  root.classList.toggle('attached',on);
  root.classList.toggle('seating',userInput&&motionEnabled()&&eq.id==='wheels'&&on);
  for(const b of $$('[data-slot]',root))b.setAttribute('aria-pressed',Number(b.dataset.slot)===benchIndex);
  const pin=$('.fit-part',root);
  $('b',pin).textContent=say(...(on&&eq.undo?eq.undo:eq.action));
  if(eq.id==='laser'){
    // A trigger is an action, not a latched switch.
    pin.removeAttribute('aria-pressed');
    root.classList.remove('attached');
    benchOn=false;
  }else pin.setAttribute('aria-pressed',String(on));
  $('#fit-info',root).innerHTML=`<h3>${say(...eq.name)}</h3><p>${say(...(on?eq.result:eq.desc))}</p>`;
  $('[data-demo]',root).innerHTML=icon('play',21)+say(...eq.watch);
  const guide=$('.module-guide',root), gear=['goggles','bare'].includes(eq.id);
  guide.href=gear?'#jars-and-gear':'#jar-modules';
  guide.innerHTML=(gear?say('Jar guide','Guia de potes'):say('Module guide','Guia de módulos'))+icon('link',16);
  $('.bench-pager span',root).textContent=pad(benchIndex+1)+' / '+pad(benchItems.length);
  if(eq.id==='telekinesis')armTele(on,userInput);else resetTele();
  refreshIdle();
  if(eq.id==='laser')armLaser(userInput&&on);else resetLaser();
  updateGlass();
  if(focus)$('[data-slot][aria-pressed=true]',root).focus({preventScroll:true});
}
document.addEventListener('click',event=>{
  if(event.target.closest('.bench-machine')){
    if(!skipBenchTap&&!event.target.closest('.glass-hit')&&benchItems[benchIndex].id!=='laser')fitBench(benchIndex,!benchOn);
    return;
  }
  const b=event.target.closest('#workbench button');
  if(!b)return;
  if(b.dataset.slot!=null){
    const n=Number(b.dataset.slot);
    fitBench(n,n===benchIndex?!benchOn:false);
  }
  if(b.matches('.fit-part'))fitBench(benchIndex,!benchOn);
  if(b.dataset.cycle)fitBench(benchIndex+Number(b.dataset.cycle));
  if(b.matches('[data-demo]')){
    viewerTrigger='#workbench [data-demo]';
    watch(benchItems.map(eq=>eq.clip),benchIndex);
  }
});
document.addEventListener('keydown',e=>{
  if(!e.target.matches('[data-slot]')||e.altKey||e.metaKey||e.ctrlKey)return;
  const index={ArrowLeft:benchIndex-1,ArrowRight:benchIndex+1,Home:0,End:benchItems.length-1}[e.key];
  if(index==null)return;
  e.preventDefault();fitBench(index,false,true);
});

// Drag a part onto the jar on desktop, or swipe the jar to browse on touch.
let draggedSlot=null,swipeStart=null,skipBenchTap=false;
document.addEventListener('dragstart',e=>{
  const b=e.target.closest('[data-slot]');
  if(!b)return;
  draggedSlot=Number(b.dataset.slot);
  e.dataTransfer.effectAllowed='copy';
  e.dataTransfer.setData('application/x-jar-slot',String(draggedSlot));
  $('#workbench').classList.add('choosing');
});
function stopFitting(){
  draggedSlot=null;
  $('#workbench')?.classList.remove('choosing');
}
document.addEventListener('dragend',stopFitting);
document.addEventListener('dragover',e=>{
  if(draggedSlot===null||!e.target.closest('.bench-specimen'))return;
  e.preventDefault();
  e.dataTransfer.dropEffect='copy';
});
document.addEventListener('drop',e=>{
  if(draggedSlot===null||!e.target.closest('.bench-specimen'))return;
  e.preventDefault();
  fitBench(draggedSlot,draggedSlot===0);
  stopFitting();
});
document.addEventListener('pointerdown',e=>{
  skipBenchTap=false;
  swipeStart=e.isPrimary&&e.pointerType!=='mouse'&&e.target.closest('.bench-machine')&&!e.target.closest('.glass-hit')?e:null;
});
document.addEventListener('pointercancel',()=>{swipeStart=null;});
document.addEventListener('pointerup',e=>{
  if(e.pointerId!==swipeStart?.pointerId)return;
  const dx=e.clientX-swipeStart.clientX,dy=e.clientY-swipeStart.clientY;
  swipeStart=null;
  if(Math.abs(dx)<Math.max(42,Math.abs(dy)*1.35))return;
  skipBenchTap=true;
  fitBench(benchIndex-Math.sign(dx));
});
document.addEventListener('animationend',e=>{
  if(e.animationName==='seat')e.target.closest('#workbench')?.classList.remove('seating');
  if(e.animationName==='bench-turn')e.target.closest('#workbench')?.classList.remove('turning');
});

let freeze=false;
try{freeze=localStorage.getItem('headinajar-motion')==='off';}catch{}
function applyMotion(){
  const off=freeze||prefersStill.matches;
  document.documentElement.classList.toggle('motion-off',off);
  observeIdle();
  observeFieldMotion();
  observeOfficeMotion();
  monitorGlass();
  if(off)$('#workbench')?.classList.remove('turning','seating');
  const btn=$('.lab-motion');
  if(!btn)return;
  btn.hidden=prefersStill.matches;
  btn.title=freeze?say('Play animations','Ativar animações'):say('Pause animations','Pausar animações');
  btn.setAttribute('aria-label',btn.title);
  btn.innerHTML=freeze?icon('play',18):'<svg aria-hidden="true" width="16" height="16" viewBox="0 0 16 16" fill="currentColor"><path d="M3 2h3v12H3zm7 0h3v12h-3z"/></svg>';
}
prefersStill.addEventListener('change',applyMotion);
document.addEventListener('click',e=>{
  if(e.target.closest('.lab-motion')){
    freeze=!freeze;
    try{localStorage.setItem('headinajar-motion',freeze?'off':'on');}catch{}
    applyMotion();
  }
  const b=e.target.closest('[data-jump]');
  if(!b)return;
  const n=Number(b.dataset.jump);
  if($('#filter').value){$('#filter').value='';directory();}
  selectDepartment(n);
  const id=['workbench','mecha',...offices.map(o=>o.id)][n]||'departments';
  if(location.hash!=='#'+id)history.pushState(null,'','#'+id);
  routedURL=location.href;
  const section=$('#'+id);
  section.scrollIntoView({behavior:motionEnabled()?'smooth':'instant'});
  const landing=n===0?'[data-slot][aria-pressed=true]':n===1?'[data-field-watch]':'.annex-desk [data-operate]';
  $(landing,section)?.focus({preventScroll:true});
});

// Blender renders the moving regions only. Keep the full-resolution still
// behind each one, including while sheets decode or motion is paused.
const idlePlates=new Map();
let idleObserver;
function stopIdle(){
  idleObserver?.disconnect();
  for(const plate of idlePlates.values())clearInterval(plate.clock);
  idlePlates.clear();
  for(const el of $$('canvas[data-loop]'))el.classList.remove('rolling');
}
function refreshIdle(){
  if(document.hidden||!motionEnabled()||navigator.connection?.saveData)return stopIdle();
  for(const [el,plate] of idlePlates){
    const stored=el.dataset.loop==='trolley'&&el.closest('.attached');
    const visible=!stored&&plate.visible&&!viewer.open&&!sheet.open&&getComputedStyle(el).display!=='none';
    if(!visible){
      clearInterval(plate.clock);
      plate.clock=null;
      continue;
    }
    if(!plate.image){
      const image=plate.image=new Image();
      image.decoding='async';
      image.onload=()=>{if(el.isConnected&&idlePlates.get(el)===plate)refreshIdle();};
      image.src=benchPicture('loop-'+el.dataset.loop);
    }
    const image=plate.image;
    if(plate.clock||!image.naturalWidth)continue;
    const w=el.width=image.naturalWidth/4,h=el.height=image.naturalHeight/4;
    const ctx=el.getContext('2d');
    if(!ctx)continue;
    ctx.globalCompositeOperation='copy';
    // The return trip omits the two end frames so the loop never stalls.
    function draw(){
      const i=15-Math.abs(15-plate.frame);
      ctx.drawImage(image,(i%4)*w,Math.floor(i/4)*h,w,h,0,0,w,h);
      plate.frame=(plate.frame+1)%30;
    }
    draw();
    el.classList.add('rolling');
    plate.clock=setInterval(draw,el.dataset.loop==='cover'?118:100);
  }
}
function observeIdle(){
  stopIdle();
  if(!motionEnabled()||!window.IntersectionObserver||navigator.connection?.saveData)return;
  idleObserver=new IntersectionObserver(entries=>{
    for(const entry of entries){
      const plate=idlePlates.get(entry.target);
      if(plate)plate.visible=entry.isIntersecting;
    }
    refreshIdle();
  });
  for(const el of $$('canvas[data-loop]')){
    idlePlates.set(el,{frame:7});
    idleObserver.observe(el);
  }
}
document.addEventListener('visibilitychange',()=>document.hidden?stopIdle():observeIdle());
window.addEventListener('pagehide',stopIdle);
window.addEventListener('pageshow',e=>{if(e.persisted)observeIdle();});
for(const dialog of [viewer,sheet])new MutationObserver(refreshIdle).observe(dialog,{attributes:true,attributeFilter:['open']});

// The field test uses the same frame order and movies as the Mecha handbook.
const fieldFrames=catalog.frames;
let fieldIndex=fieldFrames.findIndex(frame=>frame.id==='colossus');

// Hand-cut sign lettering. Keeping the translated headline in the DOM
// preserves text search and accessible names at every responsive width.
function fieldSign(frame){
  const shape={
    T:[78,'M0 0H78V25H53V100H25V25H0Z'],
    A:[87,'M0 100V84L25 0H62L87 84V100H58L54 80H33L29 100ZM37 59H50L44 29H43Z'],
    a:[74,'M1 45V37L16 22H59L74 37V100H48V92L40 100H14L0 86V64L14 50H47V46L43 42H31L28 45ZM27 71V77L31 81H42L47 76V67H31Z'],
    k:[79,'M0 0H28V51L48 22H78L52 59L79 100H47L28 68V100H0Z'],
    e:[76,'M0 38L16 22H60L76 38V68H28V75L33 80H44L48 76V74H76V84L60 100H16L0 84ZM28 52H48V46L43 41H33L28 46Z'],
    t:[54,'M9 6H37V22H54V44H37V73L42 78H54V100H23L9 86V44H0V22H9Z'],
    h:[76,'M0 0H28V30L36 22H60L76 38V100H48V50L43 45H34L28 51V100H0Z'],
    c:[74,'M0 38L16 22H58L74 38V55H46V49L42 45H32L28 49V73L32 77H42L46 73V67H74V84L58 100H16L0 84Z'],
    o:[76,'M0 38L16 22H60L76 38V84L60 100H16L0 84ZM28 49V73L33 78H43L48 73V49L43 44H33Z'],
    n:[76,'M0 22H28V30L36 22H60L76 38V100H48V50L43 45H34L28 51V100H0Z'],
    r:[54,'M0 22H28V34L40 22H54V49H36L28 57V100H0Z'],
    l:[28,'M0 0H28V100H0Z'],
    s:[73,'M1 36L15 22H58L72 36V46H45V44L42 41H31L28 44V47L31 50H59L73 64V86L59 100H14L0 86V76H27V78L30 81H42L45 78V74L42 71H15L1 57Z'],
    u:[76,'M0 22H28V72L33 77H42L48 71V22H76V100H48V92L40 100H16L0 84Z'],
    m:[114,'M0 22H27V30L35 22H51L59 30L67 22H99L114 37V100H87V50L82 45H75L70 50V100H44V50L39 45H32L27 50V100H0Z'],
    H:[85,'M0 0H29V37H56V0H85V100H56V62H29V100H0Z'],
    B:[85,'M0 0H66L82 16V39L72 49L85 61V83L68 100H0ZM29 22V39H50L54 35V26L50 22ZM29 60V78H52L56 74V64L52 60Z'],
    C:[84,'M0 18L18 0H66L84 18V40H55V30L50 25H34L29 30V70L34 75H50L55 70V60H84V82L66 100H18L0 82Z'],
    E:[77,'M0 0H77V24H29V38H70V61H29V76H77V100H0Z'],
    K:[89,'M0 0H29V37L55 0H88L53 46L89 100H54L29 60V100H0Z'],
    P:[82,'M0 0H65L82 17V54L65 71H29V100H0ZM29 24V47H49L54 42V29L49 24Z'],
    Q:[88,'M0 18L18 0H68L86 18V80L79 87L91 99L74 116L58 100H18L0 82ZM29 30V70L34 75H52L57 70V30L52 25H34Z'],
    R:[86,'M0 0H66L82 16V49L69 62L86 100H54L40 68H29V100H0ZM29 24V45H49L54 40V29L49 24Z'],
    S:[82,'M0 17L17 0H64L81 17V32H53V27L49 23H32L28 27V34L32 38H65L82 55V83L65 100H17L0 83V67H28V73L32 77H50L54 73V65L50 61H17L0 44Z'],
    W:[126,'M0 0H29L37 63L49 0H78L89 63L97 0H126L105 100H74L63 47L52 100H21Z'],
    b:[76,'M0 0H28V30L36 22H60L76 38V84L60 100H36L28 92V100H0ZM28 50V72L33 77H43L48 72V50L43 45H33Z'],
    d:[76,'M0 38L16 22H40L48 30V0H76V100H48V92L40 100H16L0 84ZM28 50V72L33 77H43L48 72V50L43 45H33Z'],
    i:[28,'M0 0H28V17H0ZM0 22H28V100H0Z'],
    j:[39,'M11 0H39V17H11ZM11 22H39V108L25 122H0V100H7L11 96Z'],
    p:[76,'M0 22H28V30L36 22H60L76 38V84L60 100H36L28 92V122H0ZM28 50V72L33 77H43L48 72V50L43 45H33Z'],
    v:[80,'M0 22H28L40 73L52 22H80L57 100H23Z'],
    w:[113,'M0 22H27L34 67L43 22H70L79 67L86 22H113L94 100H65L56 61L48 100H19Z'],
    x:[80,'M0 22H31L40 41L49 22H80L56 59L80 100H49L40 79L31 100H0L24 60Z'],
    '.':[26,'M0 74H26V100H0Z'],
    ' ':[25,'']
  };
  const rows=frame.id==='colossus'?say(['Take the','controls.'],['Assuma o','controle.']):
    frame.id==='wheelhouse'&&lang==='pt'?['Casa sobre','Rodas.']:[read(frame.name)+'.'];
  const height=100+(rows.length-1)*110+(/[pjQ]/.test(rows.at(-1))?22:0);
  if(rows.some(row=>[...row].some(c=>!shape[c])))return t(frame.name)+'.';
  let width=0;
  const sign=rows.map((row,i)=>{
    let x=0;
    const letters=[...row].map(letter=>{
      const [size,path]=shape[letter];
      const start=x;
      x+=size+5;
      return path?`<path transform="translate(${start} ${i*110})" d="${path}"/>`:'';
    });
    width=Math.max(width,x-5);
    return {art:letters.join(''),width:x-5};
  });
  return `<span>${rows.join(' ')}</span><svg viewBox="0 0 ${width} ${height}" aria-hidden="true" fill="currentColor" fill-rule="evenodd">${sign.map(line=>`<g style="--offset:${(width-line.width)*.5}px">${line.art}</g>`).join('')}</svg>`;
}

function fieldHeading(frame){
  const copy={
    colossus:['One jar. Eight ways to stomp.','Um pote. Oito jeitos de pisar fundo.'],
    hopper:['Leap up to nine blocks. Mind the ceiling.','Salte até nove blocos. Cuidado com o teto.'],
    bulwark:['Lift a cow. File a flight plan.','Erga uma vaca. Registre o plano de voo.'],
    executive:['The company jingle. At your command.','O jingle da empresa ao toque de um botão.'],
    wheelhouse:['Two passengers. No legs. Right of way.','Dois passageiros. Zero pernas. Preferência na via.'],
    skitter:['Climb walls. Swing to work.','Escale paredes. Vá ao trabalho se balançando.'],
    kite:['Fly a sheep to work. Window seat included.','Leve uma ovelha nas garras. Janela garantida.'],
    chimera:['Borrow a gene. Return it in sixty seconds.','Pegue um gene emprestado. Devolva em um minuto.']
  };
  const watchLabel=frame.id==='colossus'?say('Watch the Colossus','Ver o Colosso'):say('Watch in action','Ver em ação');
  return `<div class="field-copy">
    <span class="field-kicker">02 / 06 <b>${t(groups[1].name)}</b></span>
    <div>
      <h2 id="field-title">${fieldSign(frame)}</h2>
      <p>${say(...copy[frame.id])}</p>
    </div>
    <div class="field-actions">
      <button data-field-watch>${icon('play',22)}${watchLabel}</button>
      <a href="#mecha-frames">${say('See all frames','Ver os 8 modelos')} ${icon('link',19)}</a>
    </div>
  </div>`;
}

function fieldSource(frame){
  return 'm/bench/valley'+(frame.id==='colossus'?'':'-'+frame.id)+'.webp';
}
// Click the illustrated chassis to test its Drive ability. The separate
// gameplay button keeps the actual, narrated game footage available.
const fieldAbilities={
  colossus:['Enter Siege','Ativar Cerco'],
  executive:['Premium Jingle','Jingle premium'],
  hopper:['Pogo Protocol','Protocolo Pogo'],
  wheelhouse:['Rush Hour','Hora do Rush'],
  bulwark:['Toss the cow','Lançar a vaca'],
  skitter:['Fire dragline','Disparar linha'],
  kite:['Lift the sheep','Erguer a ovelha'],
  chimera:['Graft a gene','Enxertar gene']
};
const fieldPlayLabel=frame=>read(frame.name)+' · '+say(...fieldAbilities[frame.id]);
function fieldBadge(frame){
  return `<span class="field-trigger" aria-hidden="true">
    <svg viewBox="0 0 20 20" fill="currentColor" width="20" height="20">
      <path d="M6 2h3v8h1V7h2v3h1V8h2v3h1V9h2v6h-2v3H7v-2H5v-2H3v-3h2v1h1z"/>
      <path d="M2 1h2v2H2zm-2 4h4v2H0zm11-2h2V1h-2z"/>
    </svg><span>${esc(say(...fieldAbilities[frame.id]))}</span>
  </span>`;
}
let fieldAction;
function clearAbility(){
  const take=fieldAction;
  fieldAction=null;
  if(!take)return;
  clearTimeout(take.timer);
  if(take.video){
    const v=take.video;
    v.onplaying=v.onerror=v.onended=null;
    v.pause();
    v.removeAttribute('src');
    v.load();
    v.remove();
  }
  take.still?.remove();
  delete take.section.dataset.ability;
}
function playAbility(){
  const section=$('#mecha');
  const target=$('.field-photo',section);
  if(target.disabled||document.hidden||viewer.open||sheet.open)return;
  const id=section.dataset.frame;
  if(fieldAction){
    // A repeat tap rewinds only the existing take, never a second decoder.
    const v=fieldAction.video;
    if(v&&v.currentTime>.28&&!v.seeking&&!v.ended)v.currentTime=0;
    return;
  }
  const take=fieldAction={section};
  const current=()=>take===fieldAction&&section.isConnected&&section.dataset.frame===id;
  const file='m/bench/move-'+id;
  const stage=$('.field-landscape',section);
  section.dataset.ability='loading';
  function finish(){
    if(!current())return;
    clearAbility();
    observeFieldMotion();
  }
  async function peak(){
    if(!current()||take.still)return;
    clearTimeout(take.timer);
    if(take.video){
      const v=take.video;
      take.video=null;
      v.onplaying=v.onerror=v.onended=null;
      v.pause();v.removeAttribute('src');v.load();v.remove();
    }
    const pose=take.still=new Image();
    pose.className='field-peak';
    pose.alt='';
    pose.src=file+'.webp';
    take.timer=setTimeout(finish,6000);
    try{await pose.decode();}catch{return finish();}
    if(!current())return;
    clearTimeout(take.timer);
    stopFieldLoop();
    stage.append(pose);
    section.dataset.ability='still';
    playEffect('latch','chassis');
    take.timer=setTimeout(finish,1500);
  }
  if(!fieldCanMove())return peak();
  const v=take.video=document.createElement('video');
  v.className='field-move';
  v.playsInline=true;
  v.muted=v.defaultMuted=!siteSound.on;
  v.disablePictureInPicture=true;
  v.onended=finish;
  v.onerror=peak;
  v.onplaying=()=>{
    if(!current()||take.video!==v)return;
    clearTimeout(take.timer);
    section.dataset.ability='playing';
    stopFieldLoop();
    take.timer=setTimeout(finish,7000);
  };
  stage.append(v);
  take.timer=setTimeout(peak,7000);
  v.src=file+'.mp4';
  v.play().catch(peak);
}

// A still always backs the idle loop. Let rapid tab changes settle before
// opening a decoder, and release it whenever the art is out of view.
let fieldObserver,fieldTimer,fieldVideo;
function stopFieldLoop(){
  clearTimeout(fieldTimer);
  const video=fieldVideo;
  if(!video)return;
  fieldVideo=null;
  video.onplaying=video.onpause=video.onerror=null;
  video.pause();
  video.removeAttribute('src');
  video.load();
  video.remove();
}
function fieldCanMove(){
  return motionEnabled()&&!navigator.connection?.saveData&&!document.hidden&&!viewer.open&&!sheet.open;
}
function playFieldLoop(image,id){
  if(!image.isConnected||!fieldCanMove()||fieldAction)return;
  const video=fieldVideo=document.createElement('video');
  video.className='field-idle';
  video.muted=video.defaultMuted=video.loop=video.playsInline=true;
  video.disablePictureInPicture=true;
  const reveal=()=>{
    if(video===fieldVideo&&!video.paused&&video.readyState>=2)video.classList.add('playing');
  };
  const failed=()=>{if(video===fieldVideo)stopFieldLoop();};
  video.onpause=video.onerror=failed;
  video.onplaying=()=>{
    if(video.requestVideoFrameCallback)video.requestVideoFrameCallback(reveal);
    else video.addEventListener('timeupdate',reveal,{once:true});
  };
  image.after(video);
  video.src='m/bench/idle-'+id+'.mp4';
  video.play().catch(failed);
}
function stopFieldMotion(){
  clearAbility();
  fieldObserver?.disconnect();
  fieldObserver=null;
  stopFieldLoop();
}
function observeFieldMotion(){
  stopFieldMotion();
  if(!window.IntersectionObserver||!fieldCanMove())return;
  const image=$('#field-panel:not([aria-busy=true]) .field-sky:not(.field-still)');
  if(!image?.naturalWidth)return;
  const id=fieldFrames[fieldIndex].id;
  const observer=fieldObserver=new IntersectionObserver(entries=>{
    if(observer!==fieldObserver)return;
    stopFieldLoop();
    if(entries.at(-1).intersectionRatio<.05){clearAbility();return;}
    if(!fieldAction)fieldTimer=setTimeout(()=>playFieldLoop(image,id),260);
  },{threshold:.05});
  observer.observe(image);
}
document.addEventListener('load',e=>{
  if(e.target.matches?.('.field-sky')&&e.target.isConnected)observeFieldMotion();
},true);
document.addEventListener('visibilitychange',observeFieldMotion);
window.addEventListener('pagehide',stopFieldMotion);
window.addEventListener('pageshow',e=>{if(e.persisted)observeFieldMotion();});
navigator.connection?.addEventListener?.('change',()=>{
  if(navigator.connection.saveData||!fieldObserver)observeFieldMotion();
});
const fieldDialogs=new MutationObserver(observeFieldMotion);
for(const dialog of [viewer,sheet])fieldDialogs.observe(dialog,{attributes:true,attributeFilter:['open']});

// Keep one plate visible. Only the latest selection can replace it, after
// decoding. An interrupted load falls back to the matching gameplay still.
let fieldRequest;
function fieldLoad(section,frame){
  const panel=$('#field-panel',section), target=$('.field-photo',section);
  const current=$('.field-sky',section);
  const src=fieldSource(frame);
  clearTimeout(fieldRequest);
  fieldRequest=null;
  const busy=current.getAttribute('src')!==src;
  target.setAttribute('aria-label',fieldPlayLabel(frame));
  target.innerHTML=fieldBadge(frame);
  target.disabled=busy;
  panel.setAttribute('aria-busy',String(busy));
  observeFieldMotion();
  if(!busy)return;
  const request=fieldRequest=setTimeout(async()=>{
    const image=new Image(2480,1350);
    image.className='field-sky';
    image.alt='';
    image.src=src;
    try{await image.decode();}
    catch{
      if(request!==fieldRequest||!section.isConnected)return;
      image.classList.add('field-still');
      image.src=poster(frame.media);
      try{await image.decode();}catch{image.hidden=true;}
    }
    if(request!==fieldRequest||!section.isConnected)return;
    current.replaceWith(image);
    target.disabled=false;
    panel.setAttribute('aria-busy','false');
    observeFieldMotion();
  },55);
}
document.addEventListener('error',e=>{
  const image=e.target;
  if(!image.matches?.('.field-sky')||!image.isConnected)return;
  if(image.classList.contains('field-still'))image.hidden=true;
  else{
    image.classList.add('field-still');
    image.src=poster(fieldFrames[fieldIndex].media);
  }
},true);

function fieldNeighbor(n){
  const prev=n<0;
  const name=read(fieldFrames[(fieldIndex+n+fieldFrames.length)%fieldFrames.length].name);
  const label=prev?say('Previous frame','Modelo anterior'):say('Next frame','Próximo modelo');
  return {name, label:label+' · '+name};
}
function fieldSwitch(n){
  const {name,label}=fieldNeighbor(n);
  return `<button class="field-step" data-field-step="${n}" aria-label="${esc(label)}">
    ${icon('arrow',24)}<span>${esc(name)}</span>
  </button>`;
}

function fieldTrip(){
  const active=fieldFrames[fieldIndex];
  return `<section id="mecha" aria-label="${t(groups[1].name)}" data-frame="${active.id}">
    <div class="field-stage" id="field-panel" role="tabpanel" aria-labelledby="mech-${fieldIndex}">
      <div class="field-landscape" aria-hidden="true">
        <img class="field-sky" loading="lazy" width="2480" height="1350" src="${fieldSource(active)}" alt="">
        <div class="field-grit"><i></i><i></i><i></i><i></i><i></i></div>
      </div>
      <div class="field-text" aria-live="polite" aria-atomic="true">${fieldHeading(active)}</div>
      <button type="button" class="field-photo" aria-label="${esc(fieldPlayLabel(active))}">${fieldBadge(active)}</button>
    </div>
    <div class="field-nav">
      ${fieldSwitch(-1)}
      <div class="field-track" role="tablist" aria-label="${say('Mecha frames','Modelos de mecha')}" style="--position:${fieldIndex/(fieldFrames.length-1)*100}%">
        ${fieldFrames.map((f,i)=>`<button role="tab" data-mech="${i}" id="mech-${i}" aria-controls="field-panel" aria-selected="${i===fieldIndex}" tabindex="${i===fieldIndex?0:-1}">
          <span>${t(f.name)}</span></button>`).join('')}
      </div>
      ${fieldSwitch(1)}
    </div>
  </section>`;
}

function fieldSelect(next,focus=false){
  const index=(next+fieldFrames.length)%fieldFrames.length;
  if(index===fieldIndex&&!$('.field-still'))return;
  playEffect('turn','chassis');
  fieldIndex=index;
  const frame=fieldFrames[fieldIndex], section=$('#mecha');
  const tabs=$$('[data-mech]',section);
  section.dataset.frame=frame.id;
  $('.field-stage',section).setAttribute('aria-labelledby','mech-'+fieldIndex);
  $('.field-text',section).innerHTML=fieldHeading(frame);
  fieldLoad(section,frame);
  $('.field-track',section).style.setProperty('--position',fieldIndex/(tabs.length-1)*100+'%');
  tabs.forEach((tab,i)=>{
    tab.setAttribute('aria-selected',String(i===fieldIndex));
    tab.tabIndex=i===fieldIndex?0:-1;
  });
  for(const step of $$('[data-field-step]',section)){
    const {name,label}=fieldNeighbor(Number(step.dataset.fieldStep));
    $('span',step).textContent=name;
    step.setAttribute('aria-label',label);
  }
  if(focus)tabs[fieldIndex].focus({preventScroll:true});
}

document.addEventListener('click',e=>{
  const trigger=e.target.closest('#mecha button');
  if(!trigger)return;
  const d=trigger.dataset;
  if('mech' in d)fieldSelect(+d.mech);
  if('fieldStep' in d)fieldSelect(fieldIndex+Number(d.fieldStep));
  if(trigger.matches('.field-photo')){
    if(!fieldSwiped||!e.detail)playAbility();
    return;
  }
  if('fieldWatch' in d){
    viewerTrigger='#mecha .field-actions button';
    watch(fieldFrames.map(f=>f.media),fieldIndex);
  }
});
document.addEventListener('keydown',e=>{
  if(!e.target.matches('#mecha button') || e.altKey || e.ctrlKey || e.metaKey)return;
  const i={ArrowLeft:fieldIndex-1,ArrowRight:fieldIndex+1,Home:0,End:fieldFrames.length-1}[e.key];
  if(i===undefined)return;
  e.preventDefault();
  fieldSelect(i,!e.target.matches('[data-field-step]'));
});

// Horizontal browsing over the picture leaves vertical scrolling to the browser.
let fieldTouch=null,fieldSwiped=false;
document.addEventListener('pointerdown',e=>{
  fieldSwiped=false;
  fieldTouch=e.isPrimary&&e.pointerType!=='mouse'&&e.target.closest('#mecha .field-photo')?e:null;
});
document.addEventListener('pointercancel',()=>{fieldTouch=null;});
document.addEventListener('pointerup',e=>{
  if(e.pointerId!==fieldTouch?.pointerId)return;
  const dx=e.clientX-fieldTouch.clientX,dy=e.clientY-fieldTouch.clientY;
  fieldTouch=null;
  if(Math.abs(dx)<Math.max(42,Math.abs(dy)*1.35))return;
  fieldSwiped=true;
  fieldSelect(fieldIndex-Math.sign(dx));
});

// Four pages of the handbook. The in-page demonstrations are local to this tab.
const offices=[
  {id:'staff',title:['We’re hiring','Vagas abertas'],dept:2,scene:'staff',frames:28,
   description:['Pick a recruit and issue a lanyard. This position comes with a head.','Escolha alguém e entregue um crachá. Desta vez, a cabeça fica no lugar.'],
   alt:['A zombie and a skeleton bump fists while a cow looks on. Issue a badge to each new hire.','Um zumbi e um esqueleto batem os punhos sob o olhar de uma vaca. Dê um crachá a cada novo funcionário.']},
  {id:'gene-lab',title:['Borrow a gene','Pegue um gene'],dept:3,scene:'genetics',frames:30,
   description:['One cow. One syringe. Enjoy your lunch a second time.','Uma vaca e uma seringa. Já pensou em almoçar a mesma comida duas vezes?'],
   alt:['A technician raises a green vial next to a turning helix. The DNA Sequencer reads four bases.','A técnica ergue um frasco verde junto à hélice. O Sequenciador de DNA lê quatro bases.']},
  {id:'machines',title:['Sort it out','Cada coisa em seu lugar'],dept:4,scene:'machines',frames:28,
   description:['One copper nugget a day buys a sorting service. Set the chests up and mail a lanyard.','Por uma pepita de cobre ao dia, o golem faz a triagem. Prepare os baús e envie um crachá.'],
   alt:['One copper golem presents a barrel. Another points to a sorting chest as the lid moves.','Um golem de cobre mostra um barril. O outro aponta para o baú de triagem enquanto a tampa se mexe.']},
  {id:'airships',title:['Fly to work','Vá de ghast'],dept:5,scene:'airships',frames:36,
   description:['Put your jar on a happy ghast. Your body can catch the next flight.','Prenda seu pote a um ghast feliz. Seu corpo pode pegar o próximo voo.'],
   alt:['A happy ghast carries a swinging load over the valley while a Kite banks alongside.','Um ghast feliz cruza o vale com a carga balançando. Uma Pipa vira ao lado dele.']}
];
const recruits=[
  {name:['Zombie','Zumbi'],x:16,y:84,clip:'lanyard_hire',
   tip:['Hostile applicants need half health or less before they’ll accept a Staff Lanyard.','Candidatos hostis só aceitam o Crachá de Funcionário com metade da vida ou menos.'],
   result:['Hired. Keep that Hard Hat on for the day shift. Sunburn is a little more serious here.','Contratado. Mantenha o capacete no turno do dia. Aqui, queimadura de sol é coisa séria.']},
  {name:['Skeleton','Esqueleto'],x:48,y:77,clip:'dusk_queue',
   tip:['Get this applicant down to half health. A night shift saves on hard hats.','Reduza a vida desse candidato à metade. O turno da noite economiza capacetes.'],
   result:['Hired. Put a job card in the Time Clock. At dusk the night shift lines up.','Contratado. Ponha um cartão de função no Relógio de Ponto. A fila do turno da noite começa ao anoitecer.']},
  {name:['Cow','Vaca'],x:76,y:88,clip:'detail_of_six',
   tip:['No combat required. Just use a Staff Lanyard. References available on the milk carton.','Sem combate. Basta usar o crachá. As referências estão na caixa de leite.'],
   result:['Hired. Use a Clipboard to assign work. At 1,000 tasks she’s up for Team Lead.','Contratada. Use a Prancheta para atribuir tarefas. Com 1.000 tarefas, ela já pode virar líder de equipe.']}
];
const assay=[
  ['syringe','cow_gene',['Take a sample','Coletar amostra'],['Use a syringe on a cow. The donor survives the paperwork.','Use uma seringa na vaca. A doadora sobrevive à papelada.'],31,50],
  ['blood_sample','centrifuge',['Spin the sample','Centrifugar'],['Blood Sample collected. Spin it in the Centrifuge to separate out a DNA Fraction.','Amostra de Sangue coletada. Use a Centrífuga para separar uma Fração de DNA.'],32,72],
  ['dna_fraction','cow_gene',['Read the DNA','Ler o DNA'],['Feed the fraction into the DNA Sequencer. Calling the bases yourself improves the read.','Ponha a fração no Sequenciador de DNA. Identificar as bases à mão melhora a leitura.'],69,38],
  ['bio_gel','gene_splicer',['Splice the gene','Combinar o gene'],['Ruminant Gut is on file. Add gel and a bottle at the Gene Splicer to make the serum.','Pança Ruminante no arquivo. Ponha gel e uma garrafa no Emendador de Genes para fazer o soro.'],91,51],
  ['serum_cassette','gene_splicer',['Start again','Recomeçar'],['Use the Injection Rig on yourself. You’ll feel fuller. You’ll also moo when hurt.','Use a Estação de Injeção em você. Dá saciedade. Também faz você mugir ao levar dano.'],70,22]
];
const bins=[
  [['Matching','Mesmo item'],['One chest holds lanyards. Another is empty. Send a lanyard to test which chest gets priority.','Um baú já tem crachás. O outro está vazio. Envie um crachá para testar a prioridade.'],['Filed with the other lanyards. The empty chest remains gloriously empty.','Guardado com os outros crachás. O baú vazio continua gloriosamente vazio.'],'copper-contract-sorting',9,74],
  [['Empty','Vazio'],['No chest holds lanyards. One chest is empty.','Nenhum baú tem crachás. Sobrou um baú vazio.'],['Filed in the empty chest. It’s the lanyard department now.','Guardado no baú vazio. Agora é o departamento de crachás.'],'copper-contract-sorting',11,45],
  [['All full','Lotados'],['Every chest is full. Management insists you try anyway.','Todos os baús estão lotados. A diretoria insiste que você tente mesmo assim.'],['Returned to sender. The shrug is included in the daily rate.','Devolvido ao remetente. Dar de ombros já está incluído na diária.'],'copper-shrug',54,88]
];
const flights=[
  [['Pilot','Piloto'],['Test flight','Voo de teste'],['Harness an adult happy ghast. The front seat is for your jar.','Equipe um ghast feliz adulto com arreios. O assento da frente é para o seu pote.'],['Look to steer. Jump to climb. Sneak to step out onto the roof.','Olhe para onde quer ir. Pule para subir. Agache para sair no teto.'],'rideshare_booster','company-airship',72,44],
  [['Body','Corpo'],['Call the Courier','Chamar entregador'],['Forgot your body? Leave a seat free and call the Courier mid-flight.','Esqueceu o corpo? Deixe um assento livre e chame o Entregador em pleno voo.'],['Body delivered to the spare seat. On a full flight, delivery waits until landing.','Corpo entregue no assento livre. Se o voo estiver lotado, a entrega espera até o pouso.'],'courier_seat','company-airship',41,24],
  [['Freight','Carga'],['Send freight','Despachar'],['Issue a Hauling card. Mark two chests. Budget one snowball a day.','Entregue um cartão de transporte. Marque dois baús. Reserve uma bola de neve por dia.'],['Cargo airborne. The net shows up to four stacks. Standing on your pilot stops the delivery.','Carga no ar. A rede mostra até quatro pilhas. Ficar em cima do piloto interrompe a entrega.'],'haul_over_wall','air-freight',62,86],
  [['Kite','Pipa'],['Land the Kite','Pousar a Pipa'],['Bring a Kite in over a hovering happy ghast. The runway has opinions.','Aproxime a Pipa por cima de um ghast feliz parado no ar. A pista tem personalidade.'],['Cleared to land on the roof. Please thank the runway.','Pouso liberado no teto. Agradeça à pista, por favor.'],'kite_deck','company-airship',14,57]
];
const deskState={hire:0,team:new Set(),step:0,bin:0,sorted:false,flight:0,aloft:false};
const officeFile=(o,suffix)=>o.scene==='staff'&&!suffix.startsWith('-')?'m/react/applicants'+suffix:'m/office/'+o.scene+suffix;
function officeTour(){
  return offices.map((o,i)=>`
    <section class="annex annex-${o.scene}" id="${o.id}" aria-labelledby="${o.id}-title">
      <div class="annex-page">
        <div class="annex-heading">
          <div class="annex-over"><span>${colTitle(o.dept)}</span> ${say(...tour[o.dept].tab)}</div>
          <h2 id="${o.id}-title">${say(...o.title)}<i>.</i></h2>
          <p>${say(...o.description)}</p>
        </div>
        <div class="annex-print">
          <div class="annex-ink">
            <img width="1440" height="${i===1?792:720}" fetchpriority="low" decoding="async" alt="${say(...o.alt)}" src="${officeFile(o,'.webp')}">
          </div>
          <div class="annex-notes"></div>
          <div class="annex-seal" aria-hidden="true"></div>
        </div>
        <div class="annex-desk">
          <div class="annex-tools" role="group" aria-label="${[say('Applicants','Candidatos'),say('Lab procedure','Etapas da análise'),say('Chest contents','Conteúdo dos baús'),say('Flight plan','Plano de voo')][i]}"></div>
          <div class="annex-reply" role="status" aria-atomic="true"></div>
          <div class="annex-acts">
            <button type="button" data-operate="${i}"></button>
            <button type="button" data-office-watch="${i}">${icon('play',18)} ${say('Watch in game','Ver no jogo')}</button>
          </div>
        </div>
        <div class="annex-footer">
          <a class="annex-manual"></a>
          <span>${i>=2?say('Requires Vanilla Backport + Platform','Requer Vanilla Backport + Platform'):''}</span>
          <a href="#${offices[i+1]?.id||'departments'}">${i===3?say('All features','Todos os recursos'):say(...tour[o.dept+1].tab)} ${icon('down',17)}</a>
        </div>
      </div>
    </section>`).join('');
}
function deskUpdate(i){
  const o=offices[i],root=$('#'+o.id),d=deskState;
  const pin=(x,y,key,label,active,face,action=false)=>`<button type="button" class="annex-pin" style="left:${x}%;top:${y}%" ${action?`data-operate="${i}"`:`data-option="${key}" aria-pressed="${active}"`} aria-label="${esc(label)}" title="${esc(label)}"><span class="${face==='✓'?'on-payroll':''}">${face}</span></button>`;
  const choose=(key,text,active,mark='')=>`<button type="button" data-option="${key}" aria-pressed="${active}">${mark}${text}</button>`;
  let options,pins,status,button,stamp='',guide,link,clip,item;
  if(i===0){
    const who=recruits[d.hire],on=d.team.has(d.hire);
    options=recruits.map((r,j)=>choose(j,say(...r.name),j===d.hire,d.team.has(j)?'✓ ':'')).join('');
    status=say(...(on?who.result:who.tip));
    button=on?say('Undo hire','Desfazer'):say('Issue lanyard','Dar crachá');
    pins=recruits.map((r,j)=>pin(r.x,r.y,j,say(...r.name)+(j===d.hire?' · '+button:''),j===d.hire,d.team.has(j)?'✓':String(j+1),j===d.hire)).join('');
    if(on)stamp=say('On payroll','Na folha');
    guide=say('Staff handbook','Guia da equipe');link='workforce';clip=who.clip;item='staff_lanyard';
  }else if(i===1){
    const stage=assay[d.step];
    const labels=[['Sample','Coleta'],['Centrifuge','Centrífuga'],['DNA Sequencer','Sequenciador de DNA'],['Gene Splicer','Emendador de Genes'],['Serum ready','Soro pronto']];
    options=assay.map(([file,,names],j)=>`<button type="button" aria-label="${say(...labels[j])+(j===d.step?' · '+say(...names):'')}" ${j===d.step?'aria-current="step"':''} data-option="${j}" ${j>d.step?'disabled':''}><img src="m/office/${file}.png" alt="" width="28" height="28">${j<d.step?'<b aria-hidden="true">✓</b>':''}</button>`).join('');
    const progress=say('Step ','Etapa ')+(d.step+1)+say(' of ',' de ')+assay.length;
    status=progress+' · '+say(...labels[d.step])+'\n'+say(...stage[3]);
    button=say(...stage[2]);
    pins=pin(stage[4],stage[5],0,button,true,icon(d.step===4?'left':'plus',19),true);
    if(d.step===4)stamp=say('Ruminant Gut','Pança Ruminante');
    guide=say('Genetics guide','Guia de genética');link='genetics';clip=stage[1];item=stage[0];
  }else if(i===2){
    const tray=bins[d.bin];
    options=bins.map(([name],j)=>choose(j,say(...name),j===d.bin)).join('');
    status=say(...tray[d.sorted?2:1]);button=d.sorted?say('Reset delivery','Reiniciar entrega'):say('Send lanyard','Enviar crachá');
    pins=pin(d.sorted?tray[4]:48,d.sorted?tray[5]:66,0,button,true,`<img alt="" width="26" height="26" src="m/items/staff_lanyard.png">`,true);
    if(d.sorted)stamp=d.bin===2?say('Returned','Devolvido'):say('Filed','Arquivado');
    guide=say('Copper workforce','Equipe de cobre');link='copper-workforce';clip=tray[3];item='staff_lanyard';
  }else{
    const trip=flights[d.flight];
    options=flights.map(([name],j)=>choose(j,say(...name),j===d.flight)).join('');
    const [x,y]=trip.slice(6);
    const trail=d.aloft?`<svg class="annex-route" aria-hidden="true" viewBox="0 0 1000 500"><path d="M995 425Q860 518 810 404T ${x*10} ${y*5}"/><path d="M995 425Q860 518 810 404T ${x*10} ${y*5}"/></svg>`:'';
    status=say(...trip[d.aloft?3:2]);button=d.aloft?say('Back to gate','Voltar ao portão'):say(...trip[1]);
    pins=trail+flights.map((f,j)=>pin(f[6],f[7],j,say(...f[0])+(j===d.flight?' · '+button:''),j===d.flight,j===d.flight?icon(d.aloft?'left':'arrow',16):'+',j===d.flight)).join('');
    if(d.aloft)stamp=say('Cleared','Autorizado');
    guide=d.flight===2?say('Air freight','Frete aéreo'):say('Flight manual','Manual de voo');link=trip[5];clip=trip[4];item='propeller';
  }
  root.dataset.clip=clip;
  const action=$('.annex-desk [data-operate]',root);
  action.innerHTML=`<img alt="" width="25" height="25" src="m/${i===1?'office':'items'}/${item}.png">${button}`;
  root.dataset.choice=[d.hire,d.step,d.bin,d.flight][i];
  root.classList.toggle('annex-done',!!stamp);
  const control=$('.annex-tools',root);
  if(control.innerHTML!==options)control.innerHTML=options;
  const where=$('.annex-notes',root);
  where.innerHTML=pins;
  const seal=$('.annex-seal',root);
  seal.textContent=stamp;
  const manual=$('.annex-manual',root);
  manual.href='#'+link;
  manual.innerHTML=guide+' '+icon('link',15);
  $('.annex-reply',root).textContent=status;

}
document.addEventListener('click',e=>{
  const target=e.target.closest('.annex button');
  if(!target)return;
  const root=target.closest('.annex');
  const i=offices.findIndex(o=>o.id===root.id);
  const d=deskState;
  const prev={...d,team:new Set(d.team)};
  const key=Number(target.dataset.option);
  const isPin=target.matches('.annex-pin');
  if('officeWatch' in target.dataset){
    viewerTrigger=`[data-office-watch="${i}"]`;
    const set=[recruits.map(x=>x.clip),assay.map(x=>x[1]),bins.map(x=>x[3]),flights.map(x=>x[4])][i];
    watch([...new Set([root.dataset.clip,...set])]);
    return;
  }
  if('operate' in target.dataset||i===1&&key===d.step){
    if(i===0)d.team.has(d.hire)?d.team.delete(d.hire):d.team.add(d.hire);
    if(i===1)d.step=(d.step+1)%assay.length;
    if(i===2)d.sorted=!d.sorted;
    if(i===3)d.aloft=!d.aloft;
  }else if(Number.isInteger(key)){
    if(i===0)d.hire=key;
    if(i===1&&key<d.step)d.step=key;
    if(i===2){d.bin=key;d.sorted=false;}
    if(i===3){d.flight=key;d.aloft=false;}
  }
  if('option' in target.dataset&&!('operate' in target.dataset)&&!(i===1&&d.step===prev.step+1))
    playEffect('tick','paper');
  else if(i===1&&!d.step||i===2&&!d.sorted)playEffect('back','paper');
  deskUpdate(i);
  reactDesk(i,prev);
  if(!target.isConnected){
    const focus=isPin?'.annex-pin[data-operate]':`.annex-tools [data-option="${key}"]`;
    $(focus,root)?.focus({preventScroll:true});
  }
});

// A Cycles camera pass supplies a matte for each pose. Only the part of
// the scene above the printed horizon needs a mask. The lab gets a little
// extra headroom for the helix that continues above the original camera.
const annexActive=new Map();
let annexObserver;
function stopOffice(o){
  const active=annexActive.get(o);
  if(!active)return;
  annexActive.delete(o);
  const {film,canvas,timer}=active;
  clearTimeout(timer);
  if(!film)return;
  film.pause();
  film.removeAttribute('src');
  film.load();
  canvas.parentElement?.classList.remove('idle-ready');
  canvas.remove();
}
function playOffice(o,box){
  if(annexActive.has(o)||!fieldCanMove())return;
  const job={};
  annexActive.set(o,job);
  const current=()=>annexActive.get(o)===job&&box.isConnected;
  job.timer=setTimeout(async()=>{
    if(!current()||!fieldCanMove())return;
    const film=job.film=document.createElement('video');
    const canvas=job.canvas=document.createElement('canvas');
    const crown=o.scene==='genetics'?72:0;
    canvas.width=1440;canvas.height=720+crown;
    canvas.setAttribute('aria-hidden','true');
    const ctx=canvas.getContext('2d');
    const sheet=new Image();
    const fail=()=>{if(current())stopOffice(o);};
    if(!ctx)return fail();
    film.muted=film.defaultMuted=film.loop=film.playsInline=true;
    film.disablePictureInPicture=true;
    film.onerror=fail;
    sheet.src=officeFile(o,'-poses.webp');
    film.src=officeFile(o,'.mp4');
    try{
      await sheet.decode();
      if(!current())return;
      // Each cell has two transparent pixels of padding to keep adjacent poses out of the filter.
      const w=sheet.naturalWidth/4-4,h=sheet.naturalHeight/Math.ceil(o.frames/4)-4;
      const rise=h*crown/(180+crown);
      let last=-1;
      function draw(time){
        if(!current()||film.readyState<2)return;
        const frame=Math.min(o.frames-1,Math.max(0,Math.round(time*12)));
        if(frame===last)return;
        last=frame;
        const x=(frame%4)*(w+4)+2,y=Math.floor(frame/4)*(h+4)+2;
        ctx.clearRect(0,0,1440,720+crown);
        ctx.drawImage(film,0,0,1440,720,0,crown,1440,720);
        if(o.id==='staff')paintStaff(ctx,film);
        ctx.save();
        ctx.beginPath();
        ctx.rect(0,crown,1440,180);
        ctx.clip();
        ctx.globalCompositeOperation='destination-in';
        ctx.drawImage(sheet,x,y+rise,w,h-rise,0,crown,1440,180);
        ctx.restore();
        if(crown)ctx.drawImage(sheet,x,y,w,rise,0,0,1440,crown);
        if(!canvas.isConnected)box.append(canvas);
        if(o.id==='staff')box.classList.add('idle-ready');
      }
      const next=(_,metadata)=>{
        if(!current())return;
        try{draw(metadata?.mediaTime??Math.floor(film.currentTime*12)/12);}catch{return fail();}
        if(film.requestVideoFrameCallback)film.requestVideoFrameCallback(next);
        else requestAnimationFrame(next);
      };
      await film.play();
      if(!current())return;
      // The response ends on the rest pose. Cue the matching idle pose
      // behind it instead of cutting back to an arbitrary point in the loop.
      job.hold=show=>{
        if(show){
          film.pause();
          film.currentTime=0;
        }else{
          last=-1;
          draw(film.currentTime);
          film.play().catch(fail);
        }
      };
      next();
      if(box.parentElement.classList.contains('playing-shot'))job.hold(true);
    }catch{fail();}
  },155);
}
function observeOfficeMotion(){
  annexObserver?.disconnect();
  annexObserver=null;
  for(const o of offices)stopOffice(o);
  if(!fieldCanMove()||!window.IntersectionObserver)return;
  const observer=annexObserver=new IntersectionObserver(entries=>{
    if(annexObserver!==observer)return;
    for(const {target,isIntersecting,intersectionRatio} of entries){
      const o=offices.find(d=>d.id===target.closest('.annex')?.id);
      if(!o)continue;
      if(isIntersecting&&intersectionRatio>=.15)playOffice(o,target);
      else stopOffice(o);
    }
  },{threshold:[0,.15]});
  $$('.annex-ink').forEach(el=>annexObserver.observe(el));
}
document.addEventListener('visibilitychange',observeOfficeMotion);
navigator.connection?.addEventListener?.('change',observeOfficeMotion);
window.addEventListener('pagehide',()=>offices.forEach(stopOffice));
window.addEventListener('pageshow',e=>{if(e.persisted)observeOfficeMotion();});
for(const modal of [viewer,sheet])new MutationObserver(observeOfficeMotion).observe(modal,{attributes:true,attributeFilter:['open']});

// Three rows of seven Blender poses, then eleven frames of recoil and recovery.
function paneControl(cover=false){
  const name=say('Knock on the glass. Move or drag to look around.','Bata no vidro. Mova o cursor ou arraste para olhar em volta.');
  return `<canvas class="glass-face" aria-hidden="true"></canvas>
    <button type="button" class="glass-hit" aria-label="${name}" title="${name}">
      ${cover?`<span class="glass-tag">${say('Tap or drag','Toque ou arraste')}</span>`:''}
    </button>`;
}
const glassSessions=new Map();
function stopGlass(){
  for(const [hit,end] of glassSessions)end();
  glassSessions.clear();
}
function bindGlass(hit){
  if(glassSessions.has(hit))return glassSessions.get(hit);
  const box=hit.parentElement,canvas=$('.glass-face',box),cover=box.matches('.cover-jar');
  const ctx=canvas.getContext('2d'), events=new AbortController(),opts={signal:events.signal};
  let cursor,art,drag,knock=0,hold=0,previous=-1,raf=0,tx=0,ty=0,x=0,y=0,then=0,timer;
  function wait(){
    if(!raf&&art?.naturalWidth)raf=requestAnimationFrame(draw);
  }
  function awake(){
    const id=cover?'cover':$('#workbench').dataset.gear==='goggles'?'goggles':'bare';
    if(!art||id!==cursor){
      cursor=id;previous=-1;box.dataset.face=id;
      art=new Image();art.decoding='async';
      art.onload=()=>{if(!events.signal.aborted){knock=knock?performance.now():0;wait();}};
      art.src='m/react/'+id+'.webp';
    }
    wait();
  }
  function clear(){
    cancelAnimationFrame(raf);raf=0;previous=-1;knock=hold=0;drag=null;
    x=y=tx=ty=0;box.classList.remove('awake');
  }
  function draw(now){
    raf=0;
    if(!box.isConnected||!motionEnabled()||sheet.open||viewer.open||document.hidden||!hit.offsetWidth)return clear();
    if(!art?.naturalWidth||!ctx)return;
    const approach=1-Math.exp(-Math.min(50,now-(then||now-20))/60);
    then=now;
    x+=(tx-x)*approach;y+=(ty-y)*approach;
    const age=now-knock;
    if(knock&&age>730)knock=0;
    if(!knock&&!drag&&now>=hold){tx=ty=0;if(Math.abs(x)+Math.abs(y)<.03)return clear();}
    const frame=knock?21+Math.max(0,Math.min(10,Math.floor(age/66))):
      (Math.round(y)+1)*7+3+Math.round(x*3);
    if(frame!==previous){
      const w=art.naturalWidth/4-4,h=art.naturalHeight/8-4;
      if(canvas.width!==w||canvas.height!==h){canvas.width=w;canvas.height=h;}
      ctx.clearRect(0,0,w,h);
      ctx.drawImage(art,(frame%4)*(w+4)+2,Math.floor(frame/4)*(h+4)+2,w,h,0,0,w,h);
      previous=frame;
      box.classList.add('awake');
    }
    wait();
  }
  const clamp=v=>Math.max(-1,Math.min(1,v));
  function look(e){
    const b=hit.getBoundingClientRect();
    tx=clamp(2.5*((e.clientX-b.left)/b.width-.5));ty=clamp(2.5*((e.clientY-b.top)/b.height-.5));
    hold=performance.now()+950;
    if(motionEnabled())awake();
  }
  const listen=(kind,fn)=>hit.addEventListener(kind,fn,opts);
  listen('pointerdown',e=>{
    if(e.button!==0||!e.isPrimary)return;
    drag={x:e.clientX,y:e.clientY,id:e.pointerId,moved:false};
    hit.setPointerCapture(e.pointerId);
    look(e);
  });
  listen('pointermove',e=>{
    if(drag&&Math.hypot(e.clientX-drag.x,e.clientY-drag.y)>7)drag.moved=true;
    if(drag||e.pointerType==='mouse'&&!navigator.connection?.saveData)look(e);
  });
  let ignore=false;
  listen('pointerup',()=>{ignore=!!drag?.moved;drag=null;hold=performance.now()+510;});
  listen('pointercancel',clear);
  listen('pointerleave',()=>{if(!drag)hold=0;});
  listen('keydown',e=>{
    if(!e.key.startsWith('Arrow'))return;
    e.preventDefault();
    if(e.key==='ArrowUp'||e.key==='ArrowDown')ty=e.key==='ArrowUp'?-1:1;
    else tx=clamp(tx+(e.key==='ArrowLeft'?-1:1)/3);
    hold=performance.now()+850;if(motionEnabled())awake();
  });
  listen('click',e=>{
    if(e.detail&&ignore){ignore=false;return;}
    const b=hit.getBoundingClientRect();
    const dot=document.createElement('i');
    dot.style.left=(e.detail?e.clientX-b.left:b.width*.5)+'px';
    dot.style.top=(e.detail?e.clientY-b.top:b.height*.5)+'px';
    hit.append(dot);
    setTimeout(()=>dot.remove(),670);
    hit.classList.add('tapped');clearTimeout(timer);
    timer=setTimeout(()=>hit.classList.remove('tapped'),850);
    const side=e.detail?(e.clientX-b.left)/b.width-.5:0;
    siteSound.mix('glass',[['knock'],['tink',42,.52]],side*.65);
    if(motionEnabled()){knock=performance.now();hold=knock+720;tx=ty=0;awake();}
  });
  const end=()=>{clear();clearTimeout(timer);events.abort();art=null;};
  glassSessions.set(hit,end);
  return end;
}
function monitorGlass(){
  stopGlass();
  for(const hit of $$('.glass-hit'))bindGlass(hit);
}
function updateGlass(){
  const hit=$('#workbench .glass-hit');
  if(!hit)return;
  glassSessions.get(hit)?.();glassSessions.delete(hit);bindGlass(hit);
}
window.addEventListener('pagehide',stopGlass);
window.addEventListener('pageshow',e=>{if(e.persisted)monitorGlass();});

// Damage is a transparent, temporary overlay. The underlying page stays interactive.
const lacrimal=(()=>{
  let bench,layer,ctx,tick=0,point,shots=[];
  const blocked='a,button,input,textarea,select,option,summary,label,video,audio,[contenteditable],[role="button"],[role="tab"],[draggable="true"],dialog';
  const clamp=x=>Math.min(1,Math.max(0,x));

  function aim(){
    if(!bench?.isConnected||bench.dataset.gear!=='laser'||document.hidden||viewer.open||sheet.open)return;
    const loop=$('canvas[data-loop="bare"]',bench), plate=idlePlates.get(loop);
    const moving=plate&&loop.classList.contains('rolling')&&loop.clientWidth;
    const still=$('.render-bare',bench);
    if(!moving&&!still.naturalWidth)return;
    const r=(moving?loop:still).getBoundingClientRect();
    if(!r.width||!r.height)return;
    // The Blender idle strip has 16 poses in a ping-pong loop. Its counter is
    // already one frame ahead. Measured iris centers are local to each crop.
    const phase=moving?(plate.frame+29)%30:0;
    const f=.5-.5*Math.cos(phase*Math.PI/15);
    const uv=moving?
      [[(198+5.7*f)/570,(377.5-13.9*f)/540],[(320+6.6*f)/570,(366.2-11.2*f)/540]]:
      [[445/1200,714/1200],[592/1200,702/1200]];
    const eyes=uv.map(([u,v])=>[r.left+r.width*u,r.top+r.height*v]);
    const bar=$('#masthead').getBoundingClientRect().bottom;
    if(eyes.some(([x,y])=>x<0||x>=innerWidth||y<bar||y>=innerHeight))return;
    return {eyes,scale:Math.max(.66,Math.min(1.3,still.getBoundingClientRect().width/600))};
  }

  function clear(){
    cancelAnimationFrame(tick);
    tick=0;
    siteSound.stop('laser');
    layer?.remove();
    layer=ctx=null;
    shots=[];
  }
  function sync(){
    if(!bench)return;
    const active=!!aim();
    document.documentElement.classList.toggle('laser-ready',active);
    if(!active&&layer)clear();
  }
  function reset(){
    bench=null;
    point=null;
    clear();
    document.documentElement.classList.remove('laser-ready');
  }
  function arm(test){
    const root=$('#workbench');
    if(root?.dataset.gear!=='laser')return reset();
    if(bench!==root)reset();
    bench=root;
    $('#fit-info p',bench).textContent=test?
      say('Two hearts per shot. Aim anywhere and fire again.','Dois corações por disparo. Mire e dispare de novo.'):
      say('Click or tap anywhere to fire. Repairs are on us.','Clique ou toque na página para disparar. O conserto é por nossa conta.');
    sync();
    if(test){
      const r=$('.render-bare',bench).getBoundingClientRect();
      const x=Math.min(innerWidth-30,r.left+r.width*.917);
      const y=Math.max($('#masthead').getBoundingClientRect().bottom+30,r.top+r.height*.30);
      shoot(x,y);
    }
  }

  function damage(){
    const tiles=[],shards=[],cracks=[];
    for(let x=-2;x<=2;x++)for(let y=-2;y<=2;y++){
      const radius=Math.hypot(x,y);
      if(radius>2+Math.random()*.65)continue;
      tiles.push({x,y,depth:Math.random(),start:radius*42,end:1570-radius*120+Math.random()*120});
    }
    // Dark inner walls face the light from the upper left.
    const inside=(x,y)=>tiles.some(t=>t.x===x&&t.y===y);
    for(const t of tiles){
      t.top=!inside(t.x,t.y-1);
      t.left=!inside(t.x-1,t.y);
      t.right=!inside(t.x+1,t.y);
      t.bottom=!inside(t.x,t.y+1);
    }
    for(let i=0;i<7;i++){
      const angle=(i+.4*Math.random())*Math.PI*2/7;
      const dx=Math.cos(angle),dy=Math.sin(angle);
      const path=[];
      for(let n=0;n<8;n++){
        const k=Math.random()*1.4-.7;
        path.push([Math.round(n*dx+k*dy),Math.round(n*dy-k*dx)]);
      }
      cracks.push(path);
    }
    for(let i=0;i<18;i++){
      const a=(i+Math.random())*Math.PI/9, speed=70+Math.random()*162;
      shards.push({vx:speed*Math.cos(a),vy:speed*Math.sin(a)-125,size:2+Math.random()*6,spin:(Math.random()-.5)*13});
    }
    return {tiles,shards,cracks};
  }

  function impact(hit,ms,scale){
    const {tiles,shards,cracks}=hit;
    ctx.save();
    ctx.scale(scale,scale);
    const force=clamp((1600-ms)/330);
    ctx.globalAlpha=force;
    ctx.beginPath();
    for(const path of cracks){
      ctx.moveTo(0,0);
      let y=0;
      for(const [a,b] of path){
        ctx.lineTo(a*6,y);
        ctx.lineTo(a*6,y=b*6);
      }
    }
    ctx.strokeStyle='#052229';
    ctx.lineWidth=3;
    ctx.stroke();
    ctx.strokeStyle='#a9f8ec';
    ctx.lineWidth=1;
    ctx.stroke();

    // Each piece of the top layer exposes a dark recess, then seals from
    // the rim inwards. Nothing is removed from the page or hit-testing tree.
    for(const t of tiles){
      const life=clamp((t.end-ms)/160)*clamp((ms-t.start+55)/60);
      if(!life)continue;
      ctx.globalAlpha=life;
      const x=t.x*10-5,y=t.y*10-5;
      ctx.fillStyle=t.depth>.55?'#071318':'#101f24';
      ctx.fillRect(x,y,10.5,10.5);
      if(t.left){
        ctx.fillStyle='#3c3530';
        ctx.fillRect(x,y,5,10);
        ctx.fillStyle='#221e20';
        ctx.fillRect(x+3,y,2,10);
      }
      if(t.top){
        ctx.fillStyle=t.depth>.4?'#855240':'#633c34';
        ctx.fillRect(x,y,10,5);
        ctx.fillStyle='#e2a060';
        ctx.fillRect(x,y,10,1.5);
      }
      ctx.fillStyle='#5b8181';
      if(t.right)ctx.fillRect(x+8.5,y,1.5,10);
      if(t.bottom)ctx.fillRect(x,y+8,10,2);
      if(t.end-ms<175||ms<180){
        ctx.fillStyle='#7bf9e4';
        ctx.fillRect(x,y,10,1.6);
      }
    }
    const seconds=ms/1000;
    if(seconds<.7)for(const [i,p] of shards.entries()){
      ctx.save();
      ctx.globalAlpha=clamp((.7-seconds)*4);
      ctx.translate(p.vx*seconds,p.vy*seconds+452*seconds*seconds);
      ctx.rotate(p.spin*seconds);
      ctx.fillStyle=i%3?'#63e5e5':'#f6ac61';
      ctx.fillRect(0,0,p.size,p.size);
      ctx.fillStyle=i%3?'#e8ffff':'#fff2bd';
      ctx.fillRect(0,0,p.size,p.size*.42);
      ctx.restore();
    }
    ctx.restore();
  }

  function glint(x,y,r){
    const light=ctx.createRadialGradient(x,y,0,x,y,r);
    light.addColorStop(0,'#ffffff');
    light.addColorStop(.22,'#bcffff');
    light.addColorStop(.48,'#15fcf89e');
    light.addColorStop(1,'#15fcf800');
    ctx.fillStyle=light;
    ctx.fillRect(x-r,y-r,r*2,r*2);
  }
  function beams(eyes,x,y,ms,scale){
    ctx.save();
    ctx.globalAlpha=clamp((275-ms)/145);
    const r=scale*(1-.52*ms/275);
    ctx.beginPath();
    for(const [ox,oy] of eyes){
      ctx.moveTo(ox,oy);
      ctx.lineTo(x,y);
    }
    for(const [w,c] of [[21,'#16e6ff24'],[12,'#08e5ef75'],[7,'#70ffff'],[3,'#ffffff']]){
      ctx.lineWidth=w*r;
      ctx.strokeStyle=c;
      ctx.stroke();
    }
    for(const [ox,oy] of eyes)glint(ox,oy,22*r);
    glint(x,y,41*r);
    ctx.fillStyle='#f6ffff';
    ctx.fillRect(x-23*r,y-2*r,46*r,4*r);
    ctx.fillRect(x-2*r,y-23*r,4*r,46*r);
    ctx.restore();
  }
  function draw(){
    tick=0;
    const pose=aim();
    if(!pose)return clear();
    const now=performance.now(),motion=motionEnabled();
    shots=shots.filter(hit=>now-hit.birth<(motion?1720:640));
    if(!shots.length)return clear();
    ctx.clearRect(0,0,innerWidth,innerHeight);
    for(const hit of shots){
      const x=hit.x-scrollX,y=hit.y-scrollY,ms=now-hit.birth;
      ctx.save();
      ctx.translate(x,y);
      impact(hit,motion?ms:900,pose.scale);
      ctx.restore();
      if(ms<(motion?275:145))beams(pose.eyes,x,y,motion?ms:160,pose.scale);
    }
    tick=requestAnimationFrame(draw);
  }
  function shoot(x,y){
    if(!aim())return;
    if(!layer){
      layer=document.createElement('canvas');
      layer.className='laser-field';
      layer.setAttribute('aria-hidden','true');
      const ratio=Math.min(devicePixelRatio,1.5,Math.sqrt(3400000/(innerWidth*innerHeight)));
      layer.width=Math.round(innerWidth*ratio);
      layer.height=Math.round(innerHeight*ratio);
      layer.style.width=innerWidth+'px';
      layer.style.height=innerHeight+'px';
      ctx=layer.getContext('2d');
      if(!ctx)return clear();
      ctx.scale(layer.width/innerWidth,layer.height/innerHeight);
      document.body.append(layer);
    }
    siteSound.mix('laser',[
      ['fire'],['crack',52,.76],['repair',motionEnabled()?1270:410,.83]
    ],(x/innerWidth-.5)*.63);
    if(shots.length===6)shots.shift();
    shots.push({x:x+scrollX,y:y+scrollY,birth:performance.now(),...damage()});
    if(!tick)draw();
  }

  document.addEventListener('pointerdown',e=>{
    // Remember whether the menu was open before its outside-click handler
    // dismisses it. Closing it should never also put a hole in the desk.
    point=bench&&e.isPrimary&&e.button===0&&!e.target.closest(blocked)&&
      $('#langs').hidden&&!$('#nav').classList.contains('open')?[e.clientX,e.clientY]:null;
  },{passive:true});
  document.addEventListener('pointercancel',()=>{point=null;});
  document.addEventListener('click',e=>{
    const from=point;
    point=null;
    if(!bench||!from||e.defaultPrevented||e.ctrlKey||e.metaKey||e.altKey||e.shiftKey||e.button!==0)return;
    if(e.target.closest(blocked)||Math.hypot(e.clientX-from[0],e.clientY-from[1])>10)return;
    if(!$('#langs').hidden||$('#nav').classList.contains('open')||draggedSlot!==null||skipBenchTap)return;
    shoot(e.clientX,e.clientY);
  });
  window.addEventListener('scroll',sync,{passive:true});
  window.addEventListener('resize',()=>{if(layer)clear();sync();});
  document.addEventListener('visibilitychange',sync);
  window.addEventListener('pagehide',clear);
  window.addEventListener('pageshow',sync);
  for(const dialog of [sheet,viewer])new MutationObserver(sync).observe(dialog,{attributes:true,attributeFilter:['open']});
  document.addEventListener('load',event=>{if(event.target.matches?.('#workbench .render-bare'))sync();},true);
  return {arm,reset};
})();
function armLaser(test=false){lacrimal.arm(test);}
function resetLaser(){lacrimal.reset();}

// One copper sample is issued to the entire office. Coordinates are in the
// viewport so the page can scroll under a carried or a thrown block.
let tele;
function resetTele(){
  tele?.dispose();
  tele=null;
}
function armTele(on=benchOn,userInput=true){
  tele??=teleSample();
  tele.arm(on,userInput);
}
function teleSample(){
  const host=document.createElement('div');
  host.className='tele-flight';
  host.style.visibility='hidden';
  host.innerHTML=`<svg class="tele-line" aria-hidden="true"><path/><path/><path/></svg>
    <div class="tele-shadow"></div>
    <div class="tele-payload">
      <button class="tele-cube" type="button" aria-describedby="tele-help"><b></b></button>
      <button class="tele-return" type="button">↩</button>
    </div><span class="tele-help" id="tele-help"></span>`;
  const cube=$('.tele-cube',host), sprite=$('b',cube), recall=$('.tele-return',host);
  const beam=$('.tele-line',host), paths=$$('path',beam), payload=$('.tele-payload',host), shadow=$('.tele-shadow',host);
  const events=new AbortController(), atlas=new Image();
  const listen=(node,type,handler)=>node.addEventListener(type,handler,{signal:events.signal});
  const clamp=(v,lo,hi)=>Math.min(Math.max(lo,v),hi);
  const moving=()=>motionEnabled()&&!navigator.connection?.saveData;
  let state,grip,frame,last,origin,berth,side,radius,w,h,ceiling;
  let x=0,y=0,vx=0,vy=0,spin=0,dx=0,dy=0,goalX=0,goalY=0,lastHit=0;
  let returnStamp=-1;
  function mode(next){
    if(state===next)return;
    if(next==='return')returnStamp=siteSound.stamp;
    state=host.dataset.state=next;
    const away=['flight','rest','placing'].includes(state),held=['drag','carry','keys'].includes(state);
    const pin=$('#workbench .fit-part');
    const free=state==='carry'||state==='keys';
    const parent=free?host:payload;
    if(recall.parentElement!==parent)parent.append(recall);
    recall.textContent=free?'↩ '+say('Return block','Devolver bloco'):'↩';
    benchOn=away;
    $('#workbench').classList.toggle('attached',away);
    pin.setAttribute('aria-pressed',String(away));
    $('b',pin).textContent=away?say('Recall block','Trazer de volta'):say('Throw block','Arremessar bloco');
    $('#fit-info p').textContent=away?
      say('Pick it up again. The wall won’t file a complaint.','Pode pegar de novo. A parede não vai reclamar.'):
      held?matchMedia('(pointer:coarse)').matches?
        say('Tap a spot to drop it. Drag and let go to throw.','Toque onde quer soltar o bloco. Arraste e solte para lançar.'):
        say('Click to drop. Esc returns company property.','Clique para soltar. Esc devolve o bem da empresa.'):
      say('Tap the block to lift it. Drag and flick to throw.','Toque no bloco para erguer. Arraste e solte para lançar.');
    cube.setAttribute('aria-pressed',String(held));
    cube.title=held?say('Drop the block','Soltar o bloco'):say('Lift the copper block','Erguer o bloco de cobre');
    cube.setAttribute('aria-label',cube.title);
    recall.title=matchMedia('(pointer:coarse)').matches?say('Return to jar','Devolver ao pote'):say('Return to jar (Esc)','Devolver ao pote (Esc)');
    recall.setAttribute('aria-label',recall.title);
    $('#tele-help',host).textContent=say('Move with arrow keys. Enter to lift or release. Escape to recall.','Use as setas para mover. Enter para erguer ou soltar. Esc para devolver.');
    wake();
  }
  function measure(){
    const r=$('#workbench .bench-tank').getBoundingClientRect();
    w=host.clientWidth;h=host.clientHeight;
    ceiling=$('#masthead').getBoundingClientRect().bottom;
    side=clamp(r.width*.28,76,Math.min(181,w*.3,h*.29));
    radius=side*.43;
    host.style.setProperty('--size',side+'px');
    origin={x:r.left+r.width*.59,y:r.top+r.height*.51};
    berth={x:r.left+r.width*.91,y:r.top+r.height*.22};
  }
  function point(px,py){
    goalX=clamp(px,radius,w-radius);
    goalY=clamp(py,ceiling+radius,h-radius);
  }
  function draw(){
    payload.style.transform=`translate3d(${x-side/2}px,${y-side/2}px,0)`;
    const i=(Math.round(spin)%16+16)%16;
    const turn=state==='flight'&&atlas.naturalWidth&&moving();
    sprite.classList.toggle('turn',!!turn);
    sprite.style.backgroundPosition=turn?`${(i%4)*100/3}% ${Math.floor(i/4)*100/3}%`:'';
    shadow.hidden=state!=='flight'&&state!=='rest';
    if(!shadow.hidden){
      shadow.style.transform=`translateX(${x-side/2}px)`;
      shadow.style.opacity=clamp(1-(h-radius-y)/(side*2),0,1);
    }
    const tether=origin.y>ceiling&&origin.y<h&&shadow.hidden;
    beam.style.display=tether?'':'none';
    if(tether){
      const reach=Math.hypot(x-origin.x,y-origin.y);
      const mid=(origin.y+y)/2+Math.min(72,reach*.35);
      const line=`M${origin.x} ${origin.y} Q${(x+origin.x)/2} ${mid} ${x} ${y}`;
      paths.forEach(path=>path.setAttribute('d',line));
    }
  }
  function wake(){
    if(!frame&&!document.hidden&&!sheet.open&&!viewer.open)frame=requestAnimationFrame(tick);
  }
  function launch(v,u){
    spin=0;
    mode('flight');
    vx=clamp(v,-2000,2000);
    vy=clamp(u,-1650,1650);
    if(!moving()){
      if(Math.abs(vx)>w*.5)x=vx<0?radius+12:w-radius-12;
      y=h-radius;
      mode('rest');
    }
  }
  function bounce(dt){
    vy+=clamp(h*2.3,1300,2350)*dt;
    x+=vx*dt;y+=vy*dt;
    spin+=dt*clamp(vx*.027+Math.sign(vx||1)*4,-28,28);
    if(x<radius||x>w-radius){x=clamp(x,radius,w-radius);vx*=-.69;}
    if(y<ceiling+radius){y=ceiling+radius;vy=Math.abs(vy)*.57;}
    if(y>=h-radius){
      y=h-radius;
      if(vy>420&&performance.now()-lastHit>460){
        lastHit=performance.now();
        playEffect('land','contact',clamp(vy/1100,.38,1));
      }
      vy*=-.49;vx*=.72;
      if(Math.abs(vy)<95){
        vy=0;vx*=Math.exp(-8*dt);
        if(Math.abs(vx)<22)mode('rest');
      }
    }
  }
  function tick(time){
    frame=0;
    if(!host.isConnected||document.hidden||sheet.open||viewer.open)return;
    const animated=moving();
    let dt=clamp((time-(last||time-16))/1000,.001,.045);
    last=time;
    if(state!=='rest'&&state!=='flight')measure();
    const docked=state==='dock'||state==='return';
    if(docked){
      goalX=berth.x;
      goalY=berth.y;
      if(state==='dock'||!animated){
        x=goalX;y=goalY;
        mode('dock');
      }
    }
    if(state==='drag'&&grip?.moved&&animated){
      const edge=grip.py>h-34?1:grip.py<ceiling+30?-1:0;
      if(edge)window.scrollBy({top:edge*dt*490,behavior:'instant'});
    }
    if(!animated&&state==='flight'){y=h-radius;mode('rest');}
    if(state==='rest'){x=clamp(x,radius,w-radius);y=h-radius;}
    // Bounded substeps give the same damped follow and bounce on slow phones.
    while(dt>0&&state!=='dock'&&state!=='rest'){
      const step=Math.min(dt,1/120);
      dt-=step;
      if(state==='flight')bounce(step);
      else if(!animated){x=goalX;y=goalY;vx=vy=0;}
      else{
        const k=state==='return'?15:31;
        vx+=(k*k*(goalX-x)-1.68*k*vx)*step;
        vy+=(k*k*(goalY-y)-1.68*k*vy)*step;
        x+=vx*step;y+=vy*step;
      }
    }
    const settled=Math.hypot(goalX-x,goalY-y)<(state==='return'?2:1.2);
    if(settled&&(state==='carry'||state==='keys')){x=goalX;y=goalY;vx=vy=0;}
    if(state==='return'&&settled){
      mode('dock');
      if(returnStamp===siteSound.stamp&&y+radius>ceiling&&y-radius<h)playEffect('dock','contact');
    }
    if(state==='placing'&&settled)launch(0,0);
    const visible=y+radius>ceiling&&y-radius<h;
    host.style.visibility=visible?'':'hidden';
    draw();
    if(animated&&state!=='dock'&&state!=='rest'&&(!settled||state==='flight'||state==='drag'))wake();
  }
  function home(){
    if(document.activeElement===recall)cube.focus({preventScroll:true});
    cancelGrip();playEffect('recall');vx=vy=0;
    mode('return');
  }
  function cancelGrip(){
    const id=grip?.id;
    grip=null;
    if(id!=null&&cube.hasPointerCapture(id))cube.releasePointerCapture(id);
  }
  function lift(px,py){
    playEffect('lift');
    point(px,py-side*.33);
    vx=vy=dx=dy=0;
    mode('carry');
  }
  function carry(e){
    point(e.clientX,e.clientY-side*.33);
    const t=performance.now(),dt=t-(carry.time||0);
    if(dt>0){
      const a=Math.min(1,dt/45);
      dx+=(1000*(e.clientX-carry.x)/dt-dx)*a;
      dy+=(1000*(e.clientY-carry.y)/dt-dy)*a;
    }
    carry.time=t;carry.x=e.clientX;carry.y=e.clientY;
    wake();
  }
  function release(){
    const damp=clamp(1-(performance.now()-carry.time)/120,0,1);
    playEffect(Math.hypot(dx,dy)*damp>295?'throw':'disconnect');
    launch(dx*damp,dy*damp);
  }
  listen(cube,'pointerdown',e=>{
    if(!e.isPrimary||e.button!==0)return;
    e.preventDefault();
    const picked=state==='carry'||state==='keys';
    grip={id:e.pointerId,x:e.clientX,y:e.clientY,py:e.clientY,picked};
    cube.setPointerCapture(e.pointerId);
    if(!picked)lift(e.clientX,Math.min(e.clientY,y));
    if(performance.now()-carry.time>120)dx=dy=0;
    carry.time=performance.now();carry.x=e.clientX;carry.y=e.clientY;
    mode('drag');
  });
  listen(document,'pointermove',e=>{
    if(viewer.open||sheet.open)return;
    if(grip?.id===e.pointerId){
      grip.py=e.clientY;
      if(Math.hypot(e.clientX-grip.x,e.clientY-grip.y)>5)grip.moved=true;
      carry(e);
    }else if(state==='carry'&&e.isPrimary&&e.pointerType!=='touch'&&!e.buttons)carry(e);
  });
  listen(cube,'pointerup',e=>{
    if(grip?.id!==e.pointerId)return;
    const drop=grip.moved||grip.picked;
    cancelGrip();
    if(drop)release();else mode('carry');
  });
  listen(cube,'lostpointercapture',()=>{if(grip)home();});
  listen(document,'click',e=>{
    if(viewer.open||sheet.open||!e.detail||state!=='carry'||e.target.closest('a,button,input,textarea,select,dialog,summary,#masthead,.bench-machine,[contenteditable]'))return;
    point(e.clientX,e.clientY);
    playEffect('disconnect');
    mode('placing');
  });
  listen(cube,'click',e=>{
    if(e.detail)return;
    if(state==='keys'||state==='carry'){
      playEffect('throw');launch(x>w/2?-w*.48:w*.48,-h*.38);
    }else{lift(x,y);mode('keys');}
  });
  listen(cube,'keydown',e=>{
    if(e.altKey||e.metaKey||e.ctrlKey)return;
    const delta={ArrowLeft:[-1,0],ArrowRight:[1,0],ArrowUp:[0,-1],ArrowDown:[0,1]}[e.key];
    if(!delta)return;
    e.preventDefault();
    if(state!=='keys'){lift(x,y);mode('keys');}
    const amount=e.shiftKey?72:30;
    point(goalX+delta[0]*amount,goalY+delta[1]*amount);
    wake();
  });
  listen(document,'keydown',e=>{
    if(e.key==='Escape'&&!sheet.open&&!viewer.open&&!e.defaultPrevented&&!e.target.closest('input,textarea,select,[contenteditable]')&&state!=='dock')home();
  });
  // Right after a flick, mobile browsers can suppress the next synthetic
  // click. Accept a deliberate tap on the return control itself, leaving
  // swipes and pinch gestures alone. Mouse and keyboard use native click.
  let returnTouch;
  listen(recall,'touchstart',e=>{returnTouch=e.touches.length===1?e.touches[0]:null;});
  listen(recall,'touchcancel',()=>{returnTouch=null;});
  listen(recall,'touchend',e=>{
    const start=returnTouch, end=e.changedTouches[0];
    returnTouch=null;
    if(!start||e.touches.length||start.identifier!==end.identifier||!['rest','carry','keys'].includes(state))return;
    if(Math.hypot(start.clientX-end.clientX,start.clientY-end.clientY)>12)return;
    if(!recall.contains(document.elementFromPoint(end.clientX,end.clientY)))return;
    if(e.cancelable)e.preventDefault();
    home();
  });
  listen(recall,'click',()=>{if(['rest','carry','keys'].includes(state))home();});
  listen(window,'scroll',wake);
  listen(document,'transitionend',e=>{if(e.target.matches('.bench-tank'))wake();});
  listen(window,'resize',()=>{measure();point(goalX,goalY);wake();});
  listen(window,'blur',()=>{if(grip){cancelGrip();mode('return');}});
  listen(document,'visibilitychange',wake);
  const resume=new MutationObserver(wake);
  for(const dialog of [sheet,viewer])resume.observe(dialog,{attributes:true,attributeFilter:['open']});
  resume.observe(document.documentElement,{attributes:true,attributeFilter:['class']});
  function arm(on,input){
    if(!host.isConnected)$('#workbench').after(host);
    measure();
    if(moving()&&!atlas.src)atlas.src='m/react/cube.webp';
    if(!state){x=berth.x;y=berth.y;}
    if(!input&&state){
      const prev=state;
      state=null;
      mode(prev);
    }else{
      cancelGrip();
      if(on)launch(-w*.73,-h*.29);
      else{
        if(!state)y+=side*.84;
        vx=vy=0;
        mode('return');
        if(!input)returnStamp=-1;
      }
    }
    wake();
  }
  function dispose(){
    siteSound.stop('contact');
    cancelGrip();
    events.abort();
    resume.disconnect();
    cancelAnimationFrame(frame);
    host.remove();
  }
  return {arm,dispose};
}

// The employee strip at the foot of the film has exactly the same clock,
// camera, and poses as the unbadged cast at the top. Cut between the actors.
const castEdges=[0,334,624,1000];
function paintStaff(ctx,film){
  for(const j of desks[0]?.wardrobe??deskState.team){
    const x=Math.round(castEdges[j]*1.44),w=Math.round(castEdges[j+1]*1.44)-x;
    ctx.drawImage(film,x,720,w,460,x,182,w,460);
  }
}
const desks=[];
let nearDesk;
function releaseReactions(){
  nearDesk?.disconnect();
  nearDesk=null;
  for(const slot of desks){
    cancelAnimationFrame(slot.frame);
    slot.serial++;
    slot.preload=null;
  }
  desks.length=0;
}
function prepareShot(slot,id){
  if(slot.preload?.id===id)return slot.preload.ready;
  const img=new Image();
  img.decoding='async';
  img.src='m/react/'+id+'.webp';
  const ready=img.decode().then(()=>img,()=>null);
  slot.preload={id,ready};
  return ready;
}
function primeDesk(i){
  const slot=desks[i],d=deskState;
  if(!slot?.near||!fieldCanMove())return;
  const id=['hire',d.step<4?'assay'+d.step:null,'sort'+d.bin,'fly'+d.flight][i];
  if(id)prepareShot(slot,id);
}
function mountReactions(){
  if(window.IntersectionObserver)nearDesk=new IntersectionObserver(entries=>{
    for(const {target,isIntersecting} of entries){
      const i=desks.findIndex(slot=>slot.box===target);
      if(i<0)continue;
      const slot=desks[i];
      slot.near=isIntersecting;
      if(isIntersecting)primeDesk(i);
      else slot.preload=null;
    }
  },{rootMargin:'200px 0px'});
  offices.forEach(({id},i)=>{
    const box=$('#'+id+' .annex-print');
    desks.push({box,serial:0,wardrobe:i?null:new Set(deskState.team)});
    nearDesk?.observe(box);
    reactDesk(i);
  });
}
function revealDesk(box){
  // On a short screen the controls can stay in view after the scene scrolls
  // behind the masthead. Reveal the action, leaving the buttons within reach.
  const plate=box.getBoundingClientRect(),edge=$('#masthead').getBoundingClientRect().bottom+12;
  const top=plate.top-(box.closest('.annex-genetics')?plate.height*.1:0);
  if(top<edge-8||plate.bottom>innerHeight+8){
    const dy=top<edge?top-edge:Math.min(top-edge,plate.bottom-innerHeight+12);
    window.scrollBy({top:dy,behavior:'instant'});
  }
}
async function reactDesk(i,prev){
  const slot=desks[i],d=deskState;
  if(!slot)return;
  // Only an actual change of employment moves the lanyard.
  if(i===0&&prev&&prev.team.size===d.team.size)return;
  const {box}=slot,serial=++slot.serial;
  const soundStamp=siteSound.stamp;
  siteSound.stop('desk'+i);
  cancelAnimationFrame(slot.frame);
  const setView=(busy,show,staff=false)=>{
    box.classList.toggle('responding',busy);
    if(!i)slot.wardrobe=new Set(d.team);
    if(box.classList.contains('playing-shot')!==show){
      box.classList.toggle('playing-shot',show);
      annexActive.get(offices[i])?.hold?.(show);
    }
    box.classList.toggle('issued',staff);
  };
  const actor=d.hire;
  const back=i===0?!d.team.has(actor):i===3&&!d.aloft;
  const moving=prev&&[true,d.step===prev.step+1,d.sorted,d.flight===prev.flight&&d.aloft!==prev.aloft][i];
  const result=[!!d.team.size,!!d.step,false,d.aloft][i];
  if(!moving&&!result){setView(false,false);primeDesk(i);return;}
  const shot=['hire','assay'+(d.step-1),'sort'+d.bin,'fly'+d.flight][i];
  const last=[15,10,19,15][i],h=i===1?550:500;
  if(moving){
    revealDesk(box);
    if(fieldCanMove())box.classList.add('responding');
  }
  const art=await prepareShot(slot,shot);
  if(serial!==slot.serial||!box.isConnected)return;
  if(!art){slot.preload=null;setView(false,false);return;}
  if(!slot.canvas){
    const c=slot.canvas=document.createElement('canvas');
    c.width=1000;c.height=h;c.className='duty-shot';
    c.setAttribute('aria-hidden','true');
    $('.annex-ink',box).after(c);
    slot.ctx=c.getContext('2d');
  }
  const {canvas,ctx}=slot;
  if(!ctx){setView(false,false);return;}
  canvas.dataset.shot=shot;
  function draw(frame,x=0,w=1000){
    const sx=frame%4*1004+2+x,sy=Math.floor(frame/4)*(h+4)+2;
    ctx.drawImage(art,sx,sy,w,h,x,0,w,h);
  }
  // Trigger on the first painted frame, after the artwork is decoded.
  if(moving&&soundStamp===siteSound.stamp)deskSound(i,d,back);
  let previous=-1,started=performance.now();
  function run(now){
    if(serial!==slot.serial||!box.isConnected)return;
    const tick=moving&&fieldCanMove()?Math.max(0,Math.floor((now-started)*.012)):last+1;
    const frame=back?Math.max(0,last-tick):Math.min(last,tick);
    if(previous!==frame){
      previous=frame;
      ctx.clearRect(0,0,1000,h);
      if(i)draw(frame);
      else for(let j=0;j<3;j++){
        draw(actor===j?frame:d.team.has(j)?15:0,castEdges[j],castEdges[j+1]-castEdges[j]);
      }
      canvas.dataset.frame=frame;
    }
    if(tick<=last){
      if(!box.classList.contains('playing-shot'))setView(true,true);
      slot.frame=requestAnimationFrame(run);
    }else{
      // Keep the state even when motion is disabled or the video is unloaded.
      setView(false,i!==0&&result,i===0&&result);
      primeDesk(i);
    }
  }
  run(started);
}

function render() {
  siteSound.quiet();resetLaser();resetTele();stopGlass();releaseReactions();
  stopPreview();
  document.documentElement.lang = say('en','pt-BR');
  document.title = 'Head in a Jar — Noggin & Sons';
  $('meta[name="description"]').content = say('Lose your head. Keep your job. A Minecraft mod for NeoForge 1.21.1.','Perca a cabeça. Mantenha o emprego. Um mod de Minecraft para NeoForge 1.21.1.');
  $('#masthead').innerHTML=coverHeader();
  $('#main').innerHTML=`
    ${coverHero()}
    ${workbench()}
    ${fieldTrip()}
    ${officeTour()}
    <section id="departments" class="section wrap">
      <div class="section-head">
        <div>${label(say('Department tour','Visita aos departamentos'))}<h2>${say('Explore the mod','Conheça o mod')}</h2></div>
        <label class="search">${icon('search')}<input id="filter" type="search" autocomplete="off" placeholder="${say('Search features…','Buscar recursos…')}" aria-label="${say('Search features','Buscar recursos')}"><kbd>/</kbd></label>
      </div>
      <div id="matches" role="status"></div>
      <div class="directory"></div>
    </section>
    ${orientation()}
    <section id="footage" class="section wrap">
      <div class="section-head">
        <div>${label(say('Company archive','Arquivo da empresa'))}<h2>${say('Gameplay footage','O mod em ação')}</h2></div>
        <label class="picker"><select id="reel" aria-label="${say('Filter footage','Filtrar galeria')}">
          <option value="all">${say('All footage','Toda a galeria')}</option>
          <option value="new">${say('Latest updates','Novidades')}</option>
          <option value="sound">${say('Videos','Vídeos')}</option>
          <option value="voiced">${say('With dialogue','Com diálogos')}</option>
          <option value="still">${say('Screenshots','Capturas de tela')}</option>
          ${groups.map((g,n)=>`<option value="${n}">${t(g.name)}</option>`).join('')}
        </select>${icon('down',16)}</label>
      </div>
      <div class="gallery"></div><div class="paging"></div>
    </section>
    <aside id="memos"><div class="wrap memoline"><div id="quotation" aria-live="polite"></div>
      <div class="pager"><button data-memo="-1" aria-label="${say('Previous memo','Memorando anterior')}">${icon('left')}</button><button data-memo="1" aria-label="${say('Next memo','Próximo memorando')}">${icon('right')}</button></div></div>
    </aside>
    <section class="bottom" id="apply"><div class="wrap end">
      <div>${label(say('Now hiring','Vagas abertas'))}<h2>${say('Your chair is ready.','Sua cadeira está pronta.')}</h2>
      <p>${say('Play in English or Brazilian Portuguese, right down to the voice of DOLORES.','Jogue em inglês ou português do Brasil, até na voz da DOLORES.')}</p></div>
      <div class="actions">${action()}<a href="${manual()}" class="btn outline">${say('Full handbook','Manual completo')} ${icon('link',17)}</a></div>
    </div></section>`;
  $('#footer').innerHTML = `<div class="wrap bar">${brand()}<small>${say('Heads must be secured at all times.','As cabeças devem estar sempre presas.')}</small>
    <a href="${repo}">GitHub ${icon('link',15)}</a><a href="#top">${say('Back to top','Voltar ao topo')} ${icon('up',16)}</a></div><div class="wrap">${disclosure()}</div>`;
  directory();
  day(0);
  gallery();
  memo(0);
  updateNav();
  offices.forEach((_,i)=>deskUpdate(i));
  mountReactions();
  fitBench(benchIndex,benchOn,false,false);
  applyMotion();
}

// The walk-through opens the same articles and clips as search and deep links.
const tour = [
  {tab:['Jars','Potes'], icon:'life_support_jar', prop:'surgical_saw', film:'operation',
   watch:['Watch the operation','Ver a cirurgia'],
   pitch:['Sign Form 27-B and wake up in a jar. Your body can still go to work. You’ll be driving it remotely.',
          'Assine o Formulário 27-B e acorde num pote. Seu corpo ainda pode ir trabalhar. Você vai controlá-lo à distância.'],
   pins:[[30,31,0],[74,56,2]]},
  {tab:['Mecha','Mechas'], icon:'colossus_frame', prop:'mecha_hydraulic_fist', film:'colossus_siege',
   watch:['Deploy the Colossus','Ver o Colosso em ação'],
   pitch:['Borrow a mob’s body or build your own. All eight mecha take the same pilot. Please keep the lid on.',
          'Pegue o corpo de um mob emprestado ou construa o seu. Os oito mechas aceitam o mesmo piloto. Mantenha a tampa fechada.'],
   pins:[[48,41,3],[77,51,4]]},
  {tab:['Staff','Equipe'], icon:'hard_hat', prop:'staff_lanyard', film:'lanyard_hire',
   watch:['Hire a colleague','Contratar um colega'],
   pitch:['Hand a mob a lanyard and put it to work. Good employees earn promotions. Unpaid employees have other plans.',
          'Dê um crachá a um mob e ponha-o para trabalhar. Quem se destaca ganha uma promoção. Quem não recebe tem outros planos.'],
   pins:[[18,47,0],[76,72,2]]},
  {tab:['Genetics','Genética'], icon:'dna_fraction', prop:'plasma_vial', film:'gene_splicer',
   watch:['Splice a gene','Combinar genes'],
   pitch:['Take a sample, spin it down and borrow a trait from another species. The lab calls this professional development.',
          'Colete uma amostra, centrifugue e pegue uma característica de outra espécie. O laboratório chama isso de capacitação profissional.'],
   pins:[[29,40,1],[83,63,3]]},
  {tab:['Machines','Máquinas'], icon:'servo', prop:'neuro_copper_wire', film:'hero',
   watch:['Visit the mailroom','Ver a triagem'],
   pitch:['Power the office with meat and put a head in charge of security. With Vanilla Backport, copper golems can even sort the mail.',
          'Gere energia com carne e deixe uma cabeça no comando da segurança. Com o Vanilla Backport, golens de cobre até separam a correspondência.'],
   pins:[[28,47,2],[76,46,3]]},
  {tab:['Airships','Dirigíveis'], icon:'propeller', prop:'ghast_tear_tag', film:'rideshare_booster',
   watch:['Take the front seat','Viajar na frente'],
   pitch:['Raise a happy ghast, buckle in your jar and fly freight over the walls. Your body gets its own seat.',
          'Crie um ghast feliz, prenda seu pote e voe com a carga por cima das muralhas. Seu corpo ganha um assento próprio.'],
   pins:[[23,46,1],[63,48,0]]}
];
let department=0;
function selectDepartment(n,focus=false) {
  if(focus)playEffect('page','paper');
  department=(n+groups.length)%groups.length;
  const group=groups[department], scene=tour[department];
  const tabs=$$('[data-dept]');
  tabs.forEach((tab,i)=>{
    tab.setAttribute('aria-selected',String(i===department));
    tab.tabIndex=i===department?0:-1;
  });
  if(focus)tabs[department].focus({preventScroll:true});
  const stage=$('#showcase');
  stage.setAttribute('aria-labelledby','dept-'+department);
  stage.dataset.scene=department;
  // Let the picture and the topic list light up together, including keyboard focus.
  const highlight=event=>{
    const link=event.target.closest('a');
    for(const a of $$('a',stage))a.classList.toggle('highlighted',!!link && link.hash===a.hash);
  };
  const clear=()=>$$('.highlighted',stage).forEach(a=>a.classList.remove('highlighted'));
  stage.onpointerover=stage.onfocusin=highlight;
  stage.onpointerleave=stage.onfocusout=clear;
  stage.innerHTML=`<div class="plate">
    <div class="artwork">
      <img class="illustration-print" alt="" width="1280" height="${department===3?704:640}" src="${department===3?'m/office/lab-print.webp':`m/dept${department}.webp?v=062`}" >
      <img class="prop" alt="" width="96" height="96" src="m/items/${scene.prop}.png">
      <button class="play-scene" data-play="${scene.film}"><span>${icon('play',18)}</span>${say(...scene.watch)}</button>
      ${scene.pins.map(([x,y,j])=>`<a class="callout ${x>50?'from-right':''}" style="left:${x}%;top:${y}%" href="#${group.ids[j]}">${icon('plus',16)}<span>${t(topics.get(group.ids[j]).title)}</span></a>`).join('')}
    </div>
  </div>
  <div class="brief">
    ${label(colTitle(department)+(department===5?' &nbsp; / &nbsp; Vanilla Backport':''))}
    <h3>${t(group.name)}</h3>
    <p>${say(...scene.pitch)}</p>
    <button class="brief-visit" type="button" data-jump="${department}">${say(...[
      ['Try the workbench','Usar a bancada'],['Pilot a mech','Pilotar um mecha'],['Meet the recruits','Conhecer a equipe'],
      ['Visit the lab','Ir ao laboratório'],['Try sorting mail','Testar a triagem'],['Board an airship','Embarcar no dirigível']
    ][department])} ${icon('up',17)}</button>
    <ul>${group.ids.map(id=>`<li><a href="#${id}">${t(topics.get(id).title)}${icon('arrow',18)}</a></li>`).join('')}</ul>
  </div>`;
}
function tourHome(){
  return `<div class="department-tabs" role="tablist" aria-label="${say('Departments','Departamentos')}">
    ${tour.map((d,i)=>`<button role="tab" id="dept-${i}" aria-controls="showcase" data-dept="${i}">
      <img alt="" width="36" height="36" src="m/items/${d.icon}.png">
      <span>${say(...d.tab)}</span></button>`).join('')}
    </div>
    <div id="showcase" role="tabpanel"></div>`;
}
document.addEventListener('keydown',event=>{
  const tab=event.target.closest('[data-dept]');
  if(!tab)return;
  const move={ArrowLeft:department-1,ArrowRight:department+1,Home:0,End:groups.length-1};
  if(matchMedia('(max-width:640px)').matches){
    move.ArrowDown=department+3;
    move.ArrowUp=department-3;
  }
  if(Object.hasOwn(move,event.key)){
    event.preventDefault();
    selectDepartment(move[event.key],true);
  }
});


function directory() {
  const term = words($('#filter').value.trim());
  const list=$('.directory');
  list.classList.toggle('touring',!term);
  if(!term){
    $('#matches').replaceChildren();
    list.innerHTML=tourHome();
    selectDepartment(department);
    return;
  }
  let count=0;
  list.innerHTML = groups.map((group,i) => {
    const matches = group.ids.filter(id => {
      const item = topics.get(id);
      const titles = [id,item.version,group.name.en,group.name.pt,item.title.en,item.title.pt];
      const text = [item.lede,...item.facts,...item.media.map(key => media[key].caption)].map(read);
      if (item.optional) text.push('Vanilla Backport Platform');
      const haystack = words([...titles,...text].join(' '));
      return term.split(/\s+/).every(word=>haystack.includes(word));
    });
    if (!matches.length) return '';
    count+=matches.length;
    return `<article class="department">
      <a href="#${matches[0]}" class="cover" aria-label="${t(group.name)}">
        <img src="m/dept${i}.webp?v=062" width="1280" height="640" alt="" loading="lazy">
        <span>${colTitle(i)}</span>
      </a>
      <div class="topics"><h3><a href="#${matches[0]}">${t(group.name)} ${icon('link',22)}</a></h3>
        <ul>${matches.map(id=>{
          const item=topics.get(id);
          return `<li><a href="#${id}"><span>${t(item.title)}${isRecent(item)?` <small>${say('New','Novo')}</small>`:''}</span>${icon('right',16)}</a></li>`;
        }).join('')}</ul>
      </div>
    </article>`;
  }).join('');
  $('#matches').innerHTML = !term ? '' : `<span>${count ? say(`${count} matching ${count===1?'topic':'topics'}`,`${count} ${count===1?'resultado':'resultados'}`) : say('Nothing on file. Try “mecha” or “saline”.','Nada em arquivo. Tente “mecha” ou “soro”.')}</span><button data-clear>${say('Clear search','Limpar busca')} ${icon('close',15)}</button>`;
}

function orientation(){
  const more=[
    say('Find amethyst at a Field Office','Onde achar ametista numa Filial'),
    say('How to power the chair','Como ligar a cadeira'),
    say('Compare jars and gear','Compare potes e equipamentos'),
    say('How the chair works','Como funciona a cadeira'),
    say('How to stay connected','Como manter a conexão'),
    say('Get your body back','Recupere seu corpo'),
    say('How to ride a host','Como montar num hospedeiro')
  ];
  const tracks='M0 38h115l50 50h180l28 -28h106 M0 50h110l50 50h96l38 38h185 M0 268h90l42 -42h105l35 -35h207 M0 284h96l44 -44h116l34 -34h189';
  return `<section id="first-week" class="section onboarding" aria-labelledby="week-title">
    <svg class="week-circuit" aria-hidden="true" viewBox="0 0 480 320" fill="none" stroke="currentColor" stroke-width="1.5">
      <path d="${tracks}"/><path class="week-pulse" d="${tracks}"/>
      <g fill="currentColor"><circle cx="115" cy="38" r="4"/><circle cx="160" cy="100" r="4"/>
        <circle cx="90" cy="268" r="4"/><circle cx="140" cy="240" r="4"/></g>
    </svg>
    <div class="wrap week-layout">
      <div class="week-intro">
        ${label(say('Getting started','Primeiros passos'))}
        <h2 id="week-title">${say('Your first week','Sua primeira semana')}</h2>
        <div class="week-track" role="group" aria-labelledby="week-title">
          ${catalog.days.map((d,i)=>`<button data-day="${i}" aria-controls="day" aria-label="${say('Day','Dia')} ${d.day} · ${t(d.title)}" title="${t(d.title)}"><span>${pad(d.day)}</span></button>`).join('')}
        </div>
      </div>
      <div id="day" aria-live="polite" aria-atomic="true">
        <div class="week-notes">${catalog.days.map((d,i)=>`<article aria-hidden="true">
          <h3><span>${say('Day','Dia')} ${pad(d.day)}</span>${t(d.title)}</h3>
          <p>${t(d.text)}</p>
          <a href="#${syllabus[i][1]}">${more[i]} ${icon('link',17)}</a>
        </article>`).join('')}</div>
        <div class="week-film"></div>
      </div>
      <div class="week-controls">
        <button data-shift="-1" aria-controls="day" aria-label="${say('Previous day','Dia anterior')}">${icon('left',21)}</button>
        <button data-shift="1" aria-controls="day">${say('Next day','Próximo dia')} ${icon('arrow',20)}</button>
      </div>
    </div>
  </section>`;
}

const syllabus = [
  ['field_office','closed-branches','Field Office','Filial'],
  ['galvanic_pile','facilities','Galvanic Pile','Pilha Galvânica'],
  ['chair','jars-and-gear','Separation Chair','Cadeira de Separação'],
  ['operation','separation-chair','The operation','A operação'],
  ['carry_hug','living-headless','Head Satchel','Bolsa de Cabeça'],
  ['body_printer','living-headless','Body Printer','Impressora de Corpos'],
  ['ride','hostile-takeover','Riding a host','Montando num hospedeiro']
];

function day(i) {
  const [key,,en,pt]=syllabus[i];
  const still=media[key].still, title=say(en,pt);
  const view=still?say('Enlarge','Ampliar'):say('Play video','Ver vídeo');
  const steps=$$('[data-day]');
  steps.forEach((b,n)=>b.setAttribute('aria-pressed',i===n));
  const next=$('[data-shift="1"]'), last=i===steps.length-1;
  next.innerHTML=(last?say('Back to day one','Voltar ao dia 1'):say('Next day','Próximo dia'))+icon('arrow',20);
  $$('.week-notes article').forEach((el,n)=>el.setAttribute('aria-hidden',i!==n));
  $('.week-film').innerHTML=`<button class="day-art" data-play="${key}" aria-label="${view} · ${title}" aria-describedby="day-image">
    <span class="week-shot"><img id="day-image" loading="lazy" src="${poster(key)}" alt="${t(media[key].alt)}"></span>
    <span class="week-name">${title}<b>${icon(still?'expand':'play',18)}${view}</b></span>
  </button>`;
}

// Reuse the numbered buttons so a tap, arrow key or step control follows the same path.
document.addEventListener('click',event=>{
  const shift=event.target.closest('#first-week [data-shift]');
  if(!shift)return;
  const steps=$$('[data-day]');
  const i=steps.findIndex(b=>b.getAttribute('aria-pressed')==='true');
  steps[(i+Number(shift.dataset.shift)+steps.length)%steps.length].click();
});
document.addEventListener('keydown',event=>{
  if(!event.target.matches('#first-week [data-day]') || event.altKey || event.metaKey || event.ctrlKey)return;
  const steps=$$('[data-day]'), n=steps.indexOf(event.target);
  const i=({ArrowRight:n+1,ArrowLeft:n-1,Home:0,End:steps.length-1})[event.key];
  if(i===undefined)return;
  event.preventDefault();
  const target=steps[(i+steps.length)%steps.length];
  target.focus({preventScroll:true});
  target.click();
});


const poster = key => media[key].still ? 'm/img/'+key+'.png' : 'm/'+(media[key].loop?'poster':'sound')+'/'+key+'.jpg';
const soundPath = key => 'm/sound/'+(media[key].voiced && lang==='pt'?'pt-BR/':'')+key;
const source = key => media[key].loop ? 'm/loop/'+key+'.mp4?v=tour1' : soundPath(key)+'.mp4?v=sound1';
const recentFilms = catalog.topics.filter(isRecent).flatMap(x=>x.media);
const picks = ['operation','botch','hero','colossus_siege','rideshare_booster','tank_self','handshake','headless_chicken','gene_splicer','secondment_climb'];
const archive = [...new Set([...picks,...allKeys])];
let reel = archive;
let memoIndex=0;
let galleryPage=0;
const step = 6;

// Loading all 131 videos on the home page is expensive, especially on mobile.
const canPreview=matchMedia('(hover:hover) and (pointer:fine)');
const motionEnabled=()=>!document.documentElement.classList.contains('motion-off');
let trailer;
function stopPreview(){
  if(!trailer)return;
  clearTimeout(trailer.timer);
  if(trailer.video){
    trailer.video.pause();
    trailer.video.removeAttribute('src');
    trailer.video.load();
    trailer.video.remove();
    trailer.progress.remove();
  }
  trailer=null;
}
document.addEventListener('pointerover',e=>{
  const b=e.target.closest('[data-film]');
  if(!b || b===trailer?.tile || media[b.dataset.film].still || !canPreview.matches || !motionEnabled() || navigator.connection?.saveData)return;
  stopPreview();
  trailer={tile:b,timer:setTimeout(()=>{
    if(!b.matches(':hover') || viewer.open || sheet.open || !motionEnabled())return stopPreview();
    const video=trailer.video=document.createElement('video');
    const progress=trailer.progress=document.createElement('i');
    progress.className='sensor';
    progress.style.transform='scaleX(0)';
    video.loop=video.muted=video.playsInline=true;
    video.setAttribute('aria-hidden','true');
    video.poster=poster(b.dataset.film);
    video.src=source(b.dataset.film);
    video.ontimeupdate=()=>{if(video.duration)progress.style.transform=`scaleX(${video.currentTime/video.duration})`;};
    $('.preview',b).append(video,progress);
    video.play().catch(()=>{if(trailer?.video===video)stopPreview();});
  },230)};
});
document.addEventListener('pointerout',e=>{
  if(trailer && !trailer.tile.contains(e.relatedTarget))stopPreview();
});
document.addEventListener('visibilitychange',()=>{if(document.hidden)stopPreview();});
prefersStill.addEventListener('change',stopPreview);


function gallery(page=0, focus=false) {
  stopPreview();
  const filter=$('#reel').value;
  reel = archive.filter(k=>filter==='all' || (['sound','voiced','still'].includes(filter) && media[k][filter]) ||
    (filter==='new' && recentFilms.includes(k)) || String(media[k].group)===filter);
  galleryPage=page;
  const pages=Math.ceil(reel.length/step);
  const start=step*page;
  $('.gallery').innerHTML=reel.slice(start,start+step).map(key=>{
    const item=media[key];
    const time=item.still?'':`<time datetime="PT${item.duration}S">${Math.floor(item.duration/60)}:${pad(item.duration%60)}</time>`;
    const kind=item.still?say('Screenshot','Captura de tela'):say('Play video','Ver vídeo');
    return `<button class="tile" data-film="${key}" aria-label="${t(item.title)} · ${kind}">
      <span class="preview"><img loading="lazy" src="${poster(key)}" alt="">
      ${time}<span>${icon(item.still?'photo':'play',18)}</span></span>
      <b>${t(groups[item.group].name)}</b><span>${t(item.title)}</span></button>`;
  }).join('');
  $('.paging').innerHTML=`<span role="status">${start+1}–${Math.min(start+step,reel.length)} ${say('of','de')} ${reel.length}</span>
    <div class="pager"><button data-page="-1" ${page===0?'disabled':''} aria-label="${say('Previous page','Página anterior')}">${icon('left')}</button>
    <button data-page="1" ${page>=pages-1?'disabled':''} aria-label="${say('Next page','Próxima página')}">${icon('right')}</button></div>`;
  if(focus) {
    $('.gallery button').focus({preventScroll:true});
    $('#footage').scrollIntoView({behavior:'instant'});
  }
}

function memo(i) {
  const list=catalog.memos;
  memoIndex=(i+list.length)%list.length;
  const quote=list[memoIndex];
  $('#quotation').innerHTML=`<span>${icon('memo')} ${say('Internal memo','Memorando interno')} ${pad(memoIndex+1)} / ${t(quote.speaker)}</span><q>${t(quote)}</q>`;
}

const dismiss = () => `<button class="close" data-dismiss aria-label="${say('Close','Fechar')}">${icon('close',23)}</button>`;
const sheetTop = title => `<div class="sheet-top">${label(title)}${dismiss()}</div>`;
const fallback = () => `<p class="optional">${say('Requires Vanilla Backport 1.2.2 and Platform.','Requer Vanilla Backport 1.2.2 e Platform.')} <a href="#download">${say('Installation','Instalação')}</a></p>`;
function updates(){
  return `${sheetTop(say('Internal bulletin','Boletim interno'))}
    <div class="paper"><h2 id="sheet-title">${say('What’s new','Novidades')}</h2>
    <p class="lede">${say('The minutes have been cleared for circulation. Please initial each page.','As atas foram liberadas para circulação. Rubrique todas as páginas.')}</p>
    ${bulletins.map(({version:v,day,title})=>`<section class="release">
      <span class="issue">v${v} &nbsp; / &nbsp; ${day} ${say('Dec','dez')} 2026</span>
      <h3>${t(title)}</h3>
      ${v==='0.8.6'?`<p>${say('Hover over any of the mod’s 190 items in your inventory and hold <strong>W</strong> for a Ponder lesson. Try the Separation Chair, open Recipe and click the Servo to see how to build it.','Passe o cursor sobre qualquer um dos 190 itens do mod no inventário e segure <strong>W</strong> para abrir uma aula do Ponder. Comece pela Cadeira de Separação, abra Receita e clique no Servo para ver como montá-lo.')}</p>
      <p>${say('The workshop has new sounds and 12 illustrated screens. Listen for the welder on the Assembly Gantry and watch the stirrer turn in the Saline Mixer.','A oficina ganhou novos sons e 12 telas ilustradas. Ouça a solda no Pórtico de Montagem e veja o agitador girar no Misturador de Soro.')}</p>
      <a class="text-link" href="${releases}">${say('Get Paid Training on GitHub','Baixar a versão 0.8.6 no GitHub')} ${icon('link',18)}</a>`:''}
      ${v==='0.8.5'?`<p>${say('Take your first steel ingot and search 27-B at a crafting table. Advancements now guide you through your first operation. The handbook is optional. The signature is still required.','Pegue o primeiro lingote de aço e busque 27-B na bancada. Os progressos agora guiam você pela primeira operação. O manual é opcional. A assinatura continua obrigatória.')}</p>
      <p>${say('The recipe book now puts water in the saline recipe. The Pile warns you before taking a stack. Jar fittings, carried swaps and the signing screen have also had a tune-up.','O livro de receitas agora coloca água na receita do soro. A Pilha avisa antes de aceitar uma pilha inteira. Também revisamos os suportes dos potes, a troca de controle com o pote na bolsa e a tela de assinatura.')}</p>`:''}
      ${catalog.topics.filter(x=>x.version===v).map(x=>`<a class="update-row" href="#${x.id}">
        <img src="${poster(x.media[0])}" alt=""><div><strong>${t(x.title)}</strong>${x.optional?'<small>Vanilla Backport</small>':''}<p>${t(x.lede)}</p></div>${icon('right',19)}
      </a>`).join('')}
    </section>`).join('')}
    <a class="text-link" href="${repo}/blob/main/CHANGELOG.md">${say('All release notes','Todas as notas de versão')} ${icon('link',18)}</a></div>`;
}

function disclosure(){
  return `<details class="site-disclosure">
    <summary>${say('Contains AI-generated content','Contém conteúdo gerado por IA')}</summary>
    <p>${say('We used generative AI for code, artwork, animation, writing, translation and this site. We used VoxCPM2 to generate DOLORES’s voice in English and Brazilian Portuguese.','Usamos IA generativa no código, na arte, nas animações, nos textos, na tradução e neste site. Geramos a voz da DOLORES em inglês e português do Brasil com o VoxCPM2.')}
    <a href="${repo}/blob/main/tools/voice/README.md">${say('Voice credits','Créditos da voz')} ${icon('link',14)}</a></p>
    <p>${say('The mod and the demos on this site combine effects made with OpenAI Sound, recordings and our own synthesized sounds.','No mod e nas demonstrações deste site, combinamos efeitos criados com o OpenAI Sound, gravações e sons sintetizados por nós.')}
    <a href="${repo}/blob/main/tools/snd/README.md">${say('Mod sound credits','Créditos de som do mod')} ${icon('link',14)}</a> ·
    <a href="m/sound/credits.txt">${say('Site sound credits','Créditos de som do site')} ${icon('link',14)}</a></p>
  </details>`;
}
function download(){
  return `${sheetTop(say('Employee intake','Admissão de pessoal'))}
    <div class="paper">
      <h2 id="sheet-title">${say('Download the mod','Baixar o mod')}</h2>
      <p class="lede">Head in a Jar &nbsp;·&nbsp; v${version} &nbsp;·&nbsp; ${latest()}</p>
      ${disclosure()}
      <div class="install">
        <a class="btn primary" href="${asset}">${icon('download')} Mod .jar</a>
        <a class="btn primary" href="${profile}">${icon('download')} ${say('Profile','Perfil')} .mrpack</a>
        <a class="text-link" href="${releases}">${say('View on GitHub','Ver no GitHub')} ${icon('link',17)}</a>
      </div>
      <h3>${say('Starting fresh?','Vai começar do zero?')}</h3>
      <p>${say('Import the .mrpack into a compatible launcher for Minecraft Java 1.21.1 with NeoForge 21.1.262 and GeckoLib 4.9.3. Create a world with structures enabled to find the closed branches.','Importe o .mrpack em um inicializador compatível para jogar Minecraft Java 1.21.1 com NeoForge 21.1.262 e GeckoLib 4.9.3. Crie um mundo com estruturas ativadas para encontrar as filiais fechadas.')}</p>
      <p>${say('Ponder and Flywheel come with Head in a Jar. Create is optional.','O Ponder e o Flywheel já vêm no Head in a Jar. O Create é opcional.')}</p>
      <h3>${say('Installing the JAR manually','Instalação manual do JAR')}</h3>
      <ol class="facts">
        <li>${say('Use Minecraft Java 1.21.1 with NeoForge 21.1.206 or newer and Java 21.','Use Minecraft Java 1.21.1 com NeoForge 21.1.206 ou superior e Java 21.')}</li>
        <li>${say('Install GeckoLib 4.9.3 or a later 4.x release for NeoForge 1.21.1. GeckoLib 5 is incompatible.','Instale GeckoLib 4.9.3 ou uma versão 4.x mais recente para NeoForge 1.21.1. GeckoLib 5 é incompatível.')}</li>
        <li>${say('Place both JARs in the mods folder. For multiplayer, install them on the client and server. Back up an existing world before updating.','Coloque os dois arquivos JAR na pasta mods. Para multijogador, instale no cliente e no servidor. Faça uma cópia do mundo antes de atualizar.')}</li>
      </ol>
      <details><summary>${say('Optional integrations','Integrações opcionais')} ${icon('plus')}</summary>
        ${catalog.mods.map(m=>`<p><strong>${t(m.name)}</strong> ${t(m.text)}</p>`).join('')}</details>
      <details><summary>${say('Advancements & server commands','Progressos e comandos do servidor')} ${icon('plus')}</summary>
        <p>${say('Open Advancements and Shift-click an icon in Orientation Day to bookmark your next goal. The base mod has 94 advancements. Vanilla Backport adds 24 and Brazil Legends adds one.','Abra os progressos e segure Shift ao clicar em um ícone de Dia de Integração para marcar sua próxima meta. O mod básico tem 94 progressos. O Vanilla Backport acrescenta 24 e o Brazil Legends acrescenta mais um.')}</p>
        <p>${say('Use /headoffice status to check your own file. Operators can check a player’s status, restore a loaded body and manage staff. See the handbook for the full command list.','Use /headoffice status para consultar sua ficha. Operadores podem verificar a situação de um jogador, restaurar um corpo carregado e gerenciar a equipe. Veja a lista completa de comandos no manual.')}</p></details>
      <details><summary>${say('Language & accessibility','Idioma e acessibilidade')} ${icon('plus')}</summary>
        <p>${say('The handbook, voice lines and subtitles are available in English and Brazilian Portuguese. Rebind your controls in Minecraft. In client settings you can reduce flashing and static, mute DOLORES or turn off her memos.','O manual, a voz e as legendas estão disponíveis em inglês e português do Brasil. Mude as teclas no Minecraft. Nas configurações do cliente, reduza os flashes e a estática, silencie DOLORES ou desative os memorandos.')}</p></details>
      <a class="text-link" href="${manual()}">${say('Open the full handbook','Abrir o manual completo')} ${icon('link',18)}</a>
    </div>`;
}

let currentTopic, currentImage=0;
function topic(item) {
  currentTopic=item;
  currentImage=0;
  const i=groupOf(item.id), group=groups[i];
  const isFrame=item.id==='mecha-frames';
  return `${sheetTop(colTitle(i)+' &nbsp;/&nbsp; '+t(group.name))}
    <div class="paper topic">
      <nav aria-label="${t(group.name)}" class="siblings">
        ${group.ids.map(id=>`<a href="#${id}" ${id===item.id?'aria-current="page"':''}>${t(topics.get(id).title)}</a>`).join('')}
      </nav>
      <div class="reading">
        <div class="summary">
          ${item.version?`<a class="version" href="${isRecent(item)?'#updates':repo+'/releases/tag/v'+item.version}">v${item.version} ${icon('link',13)}</a>`:''}
          <h2 id="sheet-title">${t(item.title)}</h2><p class="lede">${t(item.lede)}</p>
          ${item.optional?fallback():''}
        </div>
        <div class="illustration">
          <div id="stage"></div>
          <div class="stills">${item.media.map((key,n)=>`<button data-still="${n}" aria-label="${t(media[key].caption)}"><img alt="" src="${poster(key)}"></button>`).join('')}</div>
        </div>
        <div class="info">
          ${isFrame?`<div class="frames">${catalog.frames.map((f,n)=>`<button data-still="${n}"><b>${t(f.name)} · ${t(f.move)}</b>${t(f.line)}</button>`).join('')}</div>`:
            `<ul class="facts">${item.facts.map(f=>`<li>${t(f)}</li>`).join('')}</ul>`}
          <blockquote><span>${icon('memo',16)} ${say('Head Office','Sede')}</span>${t(item.memo)}</blockquote>
        </div>
      </div>
      <div class="return"><a href="#departments">${icon('left',16)} ${say('All features','Todos os recursos')}</a>
        <a href="${manual()}">${say('Full handbook','Manual completo')} ${icon('link',16)}</a></div>
    </div>`;
}

function figure(key,enlarged=false,state){
  const item=media[key], alt=t(item.alt||item.caption);
  if(item.still)return `<img src="${poster(key)}" alt="${alt}">`;
  const autoplay=!state && (enlarged || (!viewer.open && motionEnabled()));
  const captions=item.voiced ? `<track kind="captions" srclang="${say('en','pt-BR')}" label="${say('English','Português (BR)')}" src="${soundPath(key)}.vtt?v=sound1">` : '';
  return `<video data-site-film controls playsinline loop preload="metadata" ${siteSound.on?'':'muted'} ${autoplay?'autoplay':''} aria-label="${alt}" src="${source(key)}" poster="${poster(key)}">${captions}</video>`;
}
function pauseVideo(root){
  const video=$('video',root);
  if(!video)return;
  const {currentTime,paused,muted,volume,playbackRate}=video;
  video.autoplay=false;
  video.pause();
  return {currentTime,paused,muted,volume,playbackRate,captions:video.textTracks[0]?.mode};
}
function restoreVideo(root,state){
  const video=$('video',root);
  if(!state || !video)return;
  video.muted=!siteSound.on;
  video.volume=state.volume;
  video.defaultPlaybackRate=video.playbackRate=state.playbackRate;
  video.currentTime=state.currentTime;
  if(state.captions && video.textTracks[0])video.textTracks[0].mode=state.captions;
  // Request playback during the language button's user gesture. A blocked play leaves native controls available.
  if(!state.paused && (root===viewer || !viewer.open))video.play().catch(()=>{});
}
function showStill(pos,state){
  currentImage=pos;
  const key=currentTopic.media[pos];
  pauseVideo(sheet);
  $('#stage').innerHTML=`<div class="screen">${figure(key,false,state)}<button class="enlarge" aria-label="${say('Enlarge','Ampliar')}">${icon('expand',18)}</button></div>
    <div class="caption">${t(media[key].caption)}</div>`;
  restoreVideo(sheet,state);
  $$('[data-still]',sheet).forEach(btn=>btn.setAttribute('aria-pressed',Number(btn.dataset.still)===pos));
}

let playlist=[], playing=0, viewerTrigger;
function watch(keys,index=0,state) {
  siteSound.quiet();
  stopPreview();
  playlist=keys;
  playing=(index+keys.length)%keys.length;
  const key=keys[playing];
  pauseVideo(sheet);
  pauseVideo(viewer);
  if(!viewer.open || state) {
    viewer.innerHTML=`<div class="sheet-top"><span class="film-title"></span>${dismiss()}</div>
      <div class="screen"></div>
      <div class="film-bar"><div id="viewer-caption" aria-live="polite"></div>
      <div class="pager"><button data-skip="-1" aria-label="${say('Previous','Anterior')}">${icon('left')}</button><span></span>
      <button data-skip="1" aria-label="${say('Next','Próximo')}">${icon('right')}</button></div></div>`;
    if(!viewer.open)viewer.showModal();
  }
  $('.film-title',viewer).innerHTML=label(media[key].sound ? say('Sound preview','Prévia do áudio') : say('In-game footage','Cenas do jogo'));
  const toggle=$('.audio-languages',viewer);
  if(media[key].voiced && !toggle){
    $('.close',viewer).insertAdjacentHTML('beforebegin',`<div class="audio-languages" role="group" aria-label="${say('Audio and site language','Idioma do áudio e do site')}">
      ${icon('speaker',18)}
      <button data-lang="en" lang="en" aria-label="English" aria-pressed="${lang==='en'}">EN</button>
      <button data-lang="pt" lang="pt-BR" aria-label="Português do Brasil" aria-pressed="${lang==='pt'}">PT-BR</button>
    </div>`);
  }else if(!media[key].voiced && toggle){
    if(toggle.contains(document.activeElement))$('.close',viewer).focus({preventScroll:true});
    toggle.remove();
  }
  $('.screen',viewer).innerHTML=figure(key,true,state);
  restoreVideo(viewer,state);
  $('#viewer-caption').textContent=read(media[key].caption);
  $('.pager span',viewer).textContent=`${playing+1} / ${keys.length}`;
}
function closeViewer(){
  pauseVideo(viewer);
  viewer.close();
}
viewer.addEventListener('cancel',event=>{event.preventDefault();closeViewer();});
viewer.addEventListener('close',()=>{
  if(viewer.open)return;
  pauseVideo(viewer);
  viewer.replaceChildren();
  // Changing languages replaces the original trigger, so the dialog cannot restore focus to it.
  if(viewerTrigger && document.activeElement===document.body)$(viewerTrigger)?.focus({preventScroll:true});
  viewerTrigger=null;
});

function updateNav(){
  const hash=location.hash.slice(1);
  const current=sheet.open?(topics.has(hash)?'departments':hash):['top','workbench','mecha','staff','gene-lab','machines','airships','departments','first-week','footage'].filter(id=>$('#'+id)?.getBoundingClientRect().top<=150).pop()||'top';

  const mast=$('#masthead');
  if(mast.dataset.chapter!==current)mast.dataset.chapter=current;
  for(const link of $$('#nav a')) {
    if(link.hash==='#'+(['workbench','mecha','staff','gene-lab','machines','airships'].includes(current)?'departments':current))link.setAttribute('aria-current','location');
    else link.removeAttribute('aria-current');
  }
}

function menus(name) {
  const mobile=name==='mobile';
  $('#nav').classList.toggle('open',mobile);
  $('.hamburger').setAttribute('aria-expanded',mobile);
  $('.hamburger').innerHTML=icon(mobile?'close':'menu',24);
  $('#langs').hidden=name!=='language';
  $('.lang').setAttribute('aria-expanded',name==='language');
}

let originURL=location.pathname+location.search;
let routedURL;
function route(scroll=true) {
  routedURL=location.href;
  const id=location.hash.slice(1);
  const item=topics.get(id);
  if(viewer.open)closeViewer();
  pauseVideo(sheet);
  if (item || id==='download' || id==='updates') {
    siteSound.quiet();stopPreview();
    if(scroll&&navigator.userActivation?.isActive)playEffect('stamp','paper');
    if(!sheet.open) {
      originURL=history.state?.from || (location.pathname+location.search);
      sheet.showModal();
    }
    sheet.classList.toggle('wide',!!item);
    sheet.innerHTML=item?topic(item):id==='download'?download():updates();
    if(item)showStill(0);
    sheet.scrollTop=0;
    $('.close',sheet).focus({preventScroll:true});
  } else {
    if(sheet.open){sheet.close();sheet.replaceChildren();}
    const destination=document.getElementById(id);
    if(scroll && destination) destination.scrollIntoView({behavior:'instant'});
  }
  updateNav();
}
function closeSheet(){
  if(history.state?.from){history.back();return;}
  history.replaceState(null,'',originURL);
  route(false);
}

function withLanguage(href){
  const url=new URL(href,location.href);
  url.searchParams.set('lang',lang);
  return url.pathname+url.search+url.hash;
}
function translate(newLanguage){
  if(viewer.open && newLanguage===lang)return;
  const player=viewer.open && pauseVideo(viewer);
  const item=sheet.open && topics.get(location.hash.slice(1));
  const image=currentImage, scroll=sheet.scrollTop;
  const stage=item && pauseVideo(sheet);
  const current=$('#filter').value;
  const dayIdx=Number($('[data-day][aria-pressed="true"]').dataset.day);
  const filter=$('#reel').value;
  const page=galleryPage;
  const lastMemo=memoIndex;
  const top=window.scrollY;
  const nearest=$$('main section,main aside').filter(el=>el.getBoundingClientRect().top<=100).pop();
  const offset=top-(nearest?.offsetTop||0);
  lang=newLanguage;
  try{localStorage.setItem('headinajar-lang',lang);}catch{}
  history.replaceState(history.state,'',withLanguage(location.href));
  routedURL=location.href;
  if(sheet.open)originURL=withLanguage(originURL);
  render();
  $('#filter').value=current;
  directory();
  day(dayIdx);
  $('#reel').value=filter;
  gallery(page);
  memo(lastMemo);
  // Rebuild the translated topic in place. Routing again would dismiss the viewer and reset the slide.
  if(item){
    sheet.innerHTML=topic(item);
    showStill(image,stage);
    sheet.scrollTop=scroll;
  }
  if(player){
    watch(playlist,playing,player);
    $('[data-lang][aria-pressed="true"]',viewer).focus({preventScroll:true});
  }else $('.lang').focus({preventScroll:true});
  window.scrollTo({top:(document.getElementById(nearest?.id)?.offsetTop||0)+offset,behavior:'instant'});
}

document.addEventListener('click',event=>{
  const b=event.target.closest('button,a');
  if(event.target===viewer || event.target===sheet){
    const {left,right,top,bottom}=event.target.getBoundingClientRect();
    if(event.clientX<left||event.clientX>right||event.clientY<top||event.clientY>bottom)
      event.target===viewer?closeViewer():closeSheet();
    return;
  }
  if(b?.matches('.lang'))return menus($('#langs').hidden?'language':'');
  if(b?.matches('.hamburger'))return menus($('#nav').classList.contains('open')?'':'mobile');
  if(!$('#langs').hidden || $('#nav').classList.contains('open'))menus();
  if(!b)return;
  const d=b.dataset;
  if (b.matches('a[href^="#"]')) {
    if(event.ctrlKey||event.shiftKey||event.metaKey||event.altKey)return;
    event.preventDefault();
    const id=b.hash.slice(1);
    const opens=topics.has(id)||id==='download'||id==='updates';
    const state=opens?{from:sheet.open?originURL:location.pathname+location.search+location.hash}:null;
    if(b.hash!==location.hash)history[sheet.open?'replaceState':'pushState'](state,'',b.hash);
    route();
    return;
  }
  if(d.lang)return translate(d.lang);
  if(d.dept!==undefined){playEffect('page','paper');return selectDepartment(+d.dept);}
  if('clear' in d){$('#filter').value=''; directory();$('#filter').focus();}
  if(d.day){
    day(+d.day);
  }
  if(d.memo)memo(memoIndex+Number(d.memo));
  if(d.page)gallery(galleryPage+Number(d.page),true);
  if(d.still){
    showStill(+d.still);
    if(b.closest('.frames') && matchMedia('(max-width: 800px)').matches)$('#stage').scrollIntoView({block:'center'});
  }
  if(b.matches('.enlarge')){
    viewerTrigger='.enlarge';
    watch(currentTopic.media,currentImage);
  }
  if(d.play){
    const scene=b.matches('.play-scene');
    viewerTrigger=scene?'.play-scene':b.closest('#day')?'.day-art':'.intro [data-play]';
    const other=scene?archive.filter(k=>media[k].group===department && !media[k].still):picks;
    watch([d.play,...other.filter(k=>k!==d.play)]);
  }
  if(d.film){
    viewerTrigger=`[data-film="${d.film}"]`;
    watch(reel,reel.indexOf(d.film));
  }
  if(d.skip)watch(playlist,playing+Number(d.skip));
  if('dismiss' in d)viewer.open?closeViewer():closeSheet();
});
document.addEventListener('input',e=>{if(e.target.id==='filter')directory();});
document.addEventListener('change',e=>{if(e.target.id==='reel')gallery();});
document.addEventListener('keydown',e=>{
  if(viewer.open){
    if(e.target.tagName!=='VIDEO' && ['ArrowLeft','ArrowRight'].includes(e.key)){
      e.preventDefault(); watch(playlist,playing+(e.key==='ArrowLeft'?-1:1));
    }
    return;
  }
  if(sheet.open)return;
  if(e.key==='Escape'){
    if(!$('#langs').hidden)$('.lang').focus();
    if($('#nav').classList.contains('open'))$('.hamburger').focus();
    menus();
  }
  if(e.key==='/' && !e.ctrlKey && !e.metaKey && !/INPUT|TEXTAREA|SELECT/.test(e.target.tagName)){
    e.preventDefault();$('#filter').focus();$('#filter').select();
  }
});
sheet.addEventListener('cancel',e=>{e.preventDefault();closeSheet();});
// Changing the query while a dialog is open can make Back fire popstate without hashchange.
function historyRoute(){
  if(routedURL===location.href)return;
  const origin=new URL(originURL,location.href);
  const returning=sheet.open && location.hash===origin.hash;
  // Back may restore the language from before the viewer was opened.
  if(returning && origin.searchParams.get('lang')===lang && location.search!==origin.search)
    history.replaceState(history.state,'',withLanguage(location.href));
  route(!returning);
}
window.addEventListener('popstate',historyRoute);
window.addEventListener('hashchange',historyRoute);
window.addEventListener('scroll',updateNav,{passive:true});
render();
route();
