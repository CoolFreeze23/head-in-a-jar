'use strict';

const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
const repo = 'https://github.com/CoolFreeze23/head-in-a-jar';
const version = '0.8.5';
const releases = repo + '/releases/tag/v' + version;
const asset = repo + '/releases/download/v' + version + '/head-in-a-jar-' + version + '.jar';
const profile = asset.replace(/\.jar$/, '.mrpack');
const topics = new Map(catalog.topics.map(item => [item.id, item]));
const groups = catalog.departments;
const media = catalog.media;
const allKeys = Object.keys(media);
const groupOf = id => groups.findIndex(group => group.ids.includes(id));
const isRecent = item => [version,'0.8.4','0.8.3'].includes(item.version);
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
const latest = () => say('Orientation Day','Dia de Integração');
const colTitle = (n) => say('Dept.','Depto.')+' '+pad(n+1);

function render() {
  stopPreview();
  document.documentElement.lang = say('en','pt-BR');
  document.title = 'Head in a Jar — Noggin & Sons';
  $('meta[name="description"]').content = say('Lose your head. Keep your job. A Minecraft mod for NeoForge 1.21.1.','Perca a cabeça. Mantenha o emprego. Um mod de Minecraft para NeoForge 1.21.1.');
  const links = [
    ['top',say('Overview','Início')],['departments',say('Features','Recursos')],
    ['updates',say('What’s new','Novidades')],['first-week',say('Getting started','Primeiros passos')],['footage',say('Footage','Galeria')]
  ];
  $('#masthead').innerHTML = `<a class="skip" href="#main">${say('Skip to content','Pular para o conteúdo')}</a>
    <div class="wrap bar">${brand()}
      <nav id="nav" aria-label="${say('Main navigation','Navegação principal')}">
        ${links.map(([id,title]) => `<a href="#${id}">${title}</a>`).join('')}
        <a class="mobile-download" href="#download">${say('Download','Baixar')}</a>
      </nav>
      <div class="tools">
        <div class="languages">
          <button class="lang" aria-label="${say('Language, English','Idioma, português')}" aria-controls="langs" aria-expanded="false">${icon('globe',18)}${say('EN','PT')}${icon('down',14)}</button>
          <div id="langs" hidden><button data-lang="en" lang="en" aria-pressed="${lang==='en'}">English</button><button lang="pt-BR" data-lang="pt" aria-pressed="${lang==='pt'}">Português (BR)</button></div>
        </div>
        <a class="github" aria-label="GitHub" href="${repo}">${icon('git',21)}<span>GitHub</span>${icon('link',15)}</a>
        <button class="hamburger" aria-label="Menu" aria-controls="nav" aria-expanded="false">${icon('menu',24)}</button>
      </div>
    </div>`;
  $('#main').innerHTML = `
    <section class="intro" id="top">
      <div class="wrap"><div class="lead">
        ${label('Minecraft 1.21.1 <b>·</b> NeoForge')}
        <h1><picture>
          <source media="(max-width:900px)" srcset="m/banner-062.webp" width="1560" height="665">
          <img src="m/wordmark-062.webp" width="820" height="733" alt="Head in a Jar" fetchpriority="high">
        </picture></h1>
        <h2>${say('<span>Lose your head.</span> <em>Keep your job.</em>','<span>Perca a cabeça.</span> <em>Mantenha o emprego.</em>')}</h2>
        <p>${say('Live in a jar, borrow a mob’s body, pilot a mecha, and put your colleagues on the payroll. All it takes is a signature on Form 27-B.','Viva num pote, pegue o corpo de um mob emprestado, pilote um mecha e contrate seus colegas. Basta assinar o Formulário 27-B.')}</p>
        <div class="actions">${action()}<button class="btn outline" data-play="operation"><span class="play">${icon('play',18)}</span>${say('Watch gameplay','Ver em ação')}</button></div>
      </div></div>
    </section>
    <a class="bulletin" href="#updates">
      <div class="wrap">
        <span class="edition">${icon('memo',21)}${say('Latest update','Última atualização')}</span>
        <b>v${version}</b><strong>${latest()}</strong>
        <span class="joke">${say('The branches are closed. The phones still work.','As filiais fecharam. Os telefones ainda funcionam.')}</span>
        <span class="read-more"><span>${say('Read the memo','Ler o memorando')}</span>${icon('arrow',21)}</span>
      </div>
    </a>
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
    <a href="${repo}">GitHub ${icon('link',15)}</a><a href="#top">${say('Back to top','Voltar ao topo')} ${icon('up',16)}</a></div>`;
  directory();
  day(0);
  gallery();
  memo(0);
  updateNav();
  window.refreshLab?.();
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
      <img class="illustration-print" alt="" width="1280" height="640" src="m/dept${department}.webp?v=062">
      <img class="prop" alt="" width="96" height="96" src="m/items/${scene.prop}.png">
      <button class="play-scene" data-play="${scene.film}"><span>${icon('play',18)}</span>${say(...scene.watch)}</button>
      ${scene.pins.map(([x,y,j])=>`<a class="callout ${x>50?'from-right':''}" style="left:${x}%;top:${y}%" href="#${group.ids[j]}">${icon('plus',16)}<span>${t(topics.get(group.ids[j]).title)}</span></a>`).join('')}
    </div>
  </div>
  <div class="brief">
    ${label(colTitle(department)+(department===5?' &nbsp; / &nbsp; Vanilla Backport':''))}
    <h3>${t(group.name)}</h3>
    <p>${say(...scene.pitch)}</p>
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
  const view=still?say('Enlarge','Ampliar'):say('Play with sound','Ver com som');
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
const motionEnabled=()=>!prefersStill.matches&&!document.documentElement.classList.contains('motion-off');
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
    const kind=item.still?say('Screenshot','Captura de tela'):say('Play with sound','Ver com som');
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
    ${[version,'0.8.4','0.8.3'].map((v,i)=>`<section class="release">
      <span class="issue">v${v} &nbsp; / &nbsp; ${[say('13 Dec 2026','13 dez 2026'),say('6 Dec 2026','6 dez 2026'),say('5 Dec 2026','5 dez 2026')][i]}</span>
      <h3>${[latest(),say('The Copper Workforce','A Força de Trabalho de Cobre'),say('The Company Airship','O Dirigível da Empresa')][i]}</h3>
      ${i===0?`<p>${say('Take your first steel ingot and search 27-B at a crafting table. Advancements now guide you through your first operation. The handbook is optional. The signature is still required.','Pegue o primeiro lingote de aço e busque 27-B na bancada. Os progressos agora guiam você pela primeira operação. O manual é opcional. A assinatura continua obrigatória.')}</p>
      <p>${say('The recipe book now puts water in the saline recipe. The Pile warns you before taking a stack. Jar fittings, carried swaps and the signing screen have also had a tune-up.','O livro de receitas agora coloca água na receita do soro. A Pilha avisa antes de aceitar uma pilha inteira. Também revisamos os suportes dos potes, a troca de controle com o pote na bolsa e a tela de assinatura.')}</p>`:''}
      ${catalog.topics.filter(x=>x.version===v).map(x=>`<a class="update-row" href="#${x.id}">
        <img src="${poster(x.media[0])}" alt=""><div><strong>${t(x.title)}</strong>${x.optional?'<small>Vanilla Backport</small>':''}<p>${t(x.lede)}</p></div>${icon('right',19)}
      </a>`).join('')}
    </section>`).join('')}
    <a class="text-link" href="${repo}/blob/main/CHANGELOG.md">${say('All release notes','Todas as notas de versão')} ${icon('link',18)}</a></div>`;
}

function download(){
  return `${sheetTop(say('Employee intake','Admissão de pessoal'))}
    <div class="paper">
      <h2 id="sheet-title">${say('Download the mod','Baixar o mod')}</h2>
      <p class="lede">Head in a Jar &nbsp;·&nbsp; v${version} &nbsp;·&nbsp; ${latest()}</p>
      <div class="install">
        <a class="btn primary" href="${asset}">${icon('download')} Mod .jar</a>
        <a class="btn primary" href="${profile}">${icon('download')} ${say('Profile','Perfil')} .mrpack</a>
        <a class="text-link" href="${releases}">${say('View on GitHub','Ver no GitHub')} ${icon('link',17)}</a>
      </div>
      <h3>${say('Starting fresh?','Vai começar do zero?')}</h3>
      <p>${say('Import the .mrpack into a compatible launcher for Minecraft Java 1.21.1 with NeoForge 21.1.265 and GeckoLib 4.9.3. Create a world with structures enabled to find the closed branches.','Importe o .mrpack em um inicializador compatível para jogar Minecraft Java 1.21.1 com NeoForge 21.1.265 e GeckoLib 4.9.3. Crie um mundo com estruturas ativadas para encontrar as filiais fechadas.')}</p>
      <h3>${say('Installing the JAR manually','Instalação manual do JAR')}</h3>
      <ol class="facts">
        <li>${say('Use Minecraft Java 1.21.1 with NeoForge 21.1.200 or newer and Java 21.','Use Minecraft Java 1.21.1 com NeoForge 21.1.200 ou superior e Java 21.')}</li>
        <li>${say('Install GeckoLib 4.9.3 or a later 4.x release for NeoForge 1.21.1. GeckoLib 5 is incompatible.','Instale GeckoLib 4.9.3 ou uma versão 4.x mais recente para NeoForge 1.21.1. GeckoLib 5 é incompatível.')}</li>
        <li>${say('Place both JARs in the mods folder. For multiplayer, install them on the client and server. Back up an existing world before updating.','Coloque os dois arquivos JAR na pasta mods. Para multijogador, instale no cliente e no servidor. Faça uma cópia do mundo antes de atualizar.')}</li>
      </ol>
      <details><summary>${say('Optional integrations','Integrações opcionais')} ${icon('plus')}</summary>
        ${catalog.mods.map(m=>`<p><strong>${t(m.name)}</strong> ${t(m.text)}</p>`).join('')}</details>
      <details><summary>${say('Advancements & server commands','Progressos e comandos do servidor')} ${icon('plus')}</summary>
        <p>${say('Open Advancements and hover over the icons in Orientation Day. The base mod has 93 advancements. Vanilla Backport adds 24.','Abra os progressos e passe o cursor sobre os ícones em Dia de Integração. O mod básico tem 93 progressos. O Vanilla Backport acrescenta 24.')}</p>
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
  return `<video controls playsinline loop preload="metadata" ${item.sound&&enlarged?'':'muted'} ${autoplay?'autoplay':''} aria-label="${alt}" src="${source(key)}" poster="${poster(key)}">${captions}</video>`;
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
  video.muted=state.muted;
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
  const current=sheet.open?(topics.has(hash)?'departments':hash):['top','departments','first-week','footage'].filter(id=>$('#'+id)?.getBoundingClientRect().top<=150).pop()||'top';
  for(const link of $$('#nav a')) {
    if(link.hash==='#'+current)link.setAttribute('aria-current','location');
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
    stopPreview();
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
  if(d.dept!==undefined)return selectDepartment(+d.dept);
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
