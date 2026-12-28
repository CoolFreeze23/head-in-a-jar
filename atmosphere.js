'use strict';

// The two posters share the same 2560 × 1092 composition. Pin highlights to the
// painting, then move only the suspended dust and the title with the pointer.
(() => {
  const root = document.documentElement;
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  const pointer = matchMedia('(hover: hover) and (pointer: fine)');
  const preference = 'headinajar-motion';
  let paused = false;
  try { paused = localStorage.getItem(preference) === 'off'; } catch {}

  function syncMotion() {
    root.classList.toggle('motion-off', paused || reduced.matches);
    const control = document.querySelector('.lab-motion');
    if (!control) return;
    control.title = paused ? say('Play animations','Ativar animações') : say('Pause animations','Pausar animações');
    control.setAttribute('aria-label', control.title);
    control.innerHTML = paused ? icon('play', 18) :
      '<svg aria-hidden="true" width="18" height="18" viewBox="0 0 18 18" fill="currentColor"><path d="M4 3h3v12H4zm7 0h3v12h-3z"/></svg>';
  }
  reduced.addEventListener('change', syncMotion);
  const visibility = new IntersectionObserver(entries => {
    for (const entry of entries) entry.target.classList.toggle('lab-asleep', !entry.isIntersecting);
  });

  // Coordinates are in artwork pixels. A fixed pattern keeps the two columns
  // of air inside the glass and clear of the face, even at tablet crops.
  function sprites(points) {
    return points.map(([x,y,size,seconds],i) =>
      `<i style="left:${x/25.6}%;top:${y/10.92}%;width:max(2px,${size/25.6}cqw);animation-duration:${seconds}s;animation-delay:-${(i*.76+.9)%seconds}s"></i>`
    ).join('');
  }

  window.refreshLab = () => {
    const hero = document.querySelector('.intro');
    if (!hero || hero.querySelector('.lab-scene')) return;
    visibility.disconnect();
    visibility.observe(hero);
    hero.insertAdjacentHTML('beforeend', `
      <div class="lab-scene">
        <div class="lab-world" aria-hidden="true">
          <div class="lab-beams"></div>
          <div class="lab-lantern"></div>
          <div class="lab-golem"></div>
          <div class="lab-tank"></div>
          <div class="lab-air">${sprites([
            [1586,825,19,5.8],[1617,833,9,3.9],[1629,830,15,5.1],[1574,822,7,4.4],[1606,837,12,5.5],
            [2093,861,18,5.3],[2120,863,10,4.1],[2075,850,8,4.9],[2110,858,16,6.2],[2060,854,12,5.8]
          ])}</div>
          <div class="lab-glass"></div>
          <div class="lab-spark"></div>
          <div class="lab-dust">${sprites([
            [699,149,6,6],[923,300,9,8],[990,196,6,4],[1132,363,7,7],[841,97,5,5],[952,494,5,8],
            [678,64,5,5],[1154,695,5,6],[1086,546,8,7],[1491,460,6,5],[1361,432,5,4],[1224,686,5,7],
            [2352,486,6,5],[2526,268,7,8],[2356,217,4,6],[2470,395,5,4]
          ])}</div>
        </div>
        <button type="button" class="lab-motion"></button>
      </div>`);
    const scene = hero.querySelector('.lab-scene');
    const reset = () => {
      hero.style.removeProperty('--look-x');
      hero.style.removeProperty('--look-y');
      hero.classList.remove('lab-near');
    };
    scene.querySelector('button').addEventListener('click', () => {
      paused = !paused;
      try { localStorage.setItem(preference, paused ? 'off' : 'on'); } catch {}
      reset();
      syncMotion();
    });
    hero.addEventListener('pointermove', event => {
      if (paused || reduced.matches || !pointer.matches || event.pointerType === 'touch') return;
      const box = scene.getBoundingClientRect();
      const x = (event.clientX - box.left) / box.width;
      const y = (event.clientY - box.top) / box.height;
      hero.style.setProperty('--look-x', Math.max(-1, Math.min(1,x*2-1)).toFixed(2));
      hero.style.setProperty('--look-y', Math.max(-1, Math.min(1,y*2-1)).toFixed(2));
      hero.classList.toggle('lab-near', x>.59 && x<.9 && y>.1 && y<.82);
    }, {passive:true});
    hero.addEventListener('pointerleave', reset);
    syncMotion();
  };
  window.refreshLab();
})();
