import ExecutionEnvironment from '@docusaurus/ExecutionEnvironment';

// Hover card for the Occulus skill tree maps (occulus/skill-trees.md). Each `.am-node` link carries its name (the
// icon's alt), its tier (`am-node-<tier>` class), `data-mana` and `data-aff`; this shows them in one card attached to
// <body>, so the tree's scroll box doesn't clip it.

const TIERS = ['blue', 'green', 'red', 'silver'];
const GAP = 8;

let tip: HTMLDivElement | null = null;
let current: HTMLElement | null = null;

function capitalize(s: string): string {
  return s.charAt(0).toUpperCase() + s.slice(1);
}

function tag(cls: string, text: string): HTMLSpanElement {
  const span = document.createElement('span');
  span.className = `am-tag ${cls}`;
  span.textContent = text;
  return span;
}

function row(label: string, ...content: (Node | string)[]): HTMLDivElement {
  const div = document.createElement('div');
  div.className = 'am-tip-row';
  const th = document.createElement('span');
  th.className = 'am-tip-label';
  th.textContent = label;
  div.append(th, ...content);
  return div;
}

function fill(node: HTMLElement): void {
  if (!tip) {
    tip = document.createElement('div');
    tip.className = 'am-tip';
    tip.setAttribute('role', 'tooltip');
    document.body.appendChild(tip);
  }
  tip.replaceChildren();

  const name = node.querySelector('img')?.getAttribute('alt') ?? '';
  const title = document.createElement('div');
  title.className = 'am-tip-name';
  title.textContent = name;
  tip.appendChild(title);

  const tier = TIERS.find((t) => node.classList.contains(`am-node-${t}`));
  if (tier) tip.appendChild(row('Tier', tag(`am-tier-${tier}`, capitalize(tier))));

  // Components cost a flat amount; shapes and modifiers multiply the spell's cost (×1.25).
  const mana = node.dataset.mana;
  if (mana) tip.appendChild(row('Mana cost', mana));

  const aff = node.dataset.aff;
  if (aff) {
    const tags = aff.split(' ').map((a) => tag(`am-aff-${a}`, capitalize(a)));
    tip.appendChild(row(tags.length > 1 ? 'Affinities' : 'Affinity', ...tags));
  }

  if (node.getAttribute('href')?.includes('/occulus/talents')) {
    const note = document.createElement('div');
    note.className = 'am-tip-note';
    note.textContent = 'Passive talent';
    tip.appendChild(note);
  }

  // The link's title names the mod a gated skill needs ("Ice Statue (Red), needs Electroblob's Wizardry").
  const needs = (node.dataset.amTitle ?? '').match(/, needs (.+)$/);
  if (needs) {
    const note = document.createElement('div');
    note.className = 'am-tip-note';
    note.textContent = `Needs ${needs[1]}`;
    tip.appendChild(note);
  }
}

function place(node: HTMLElement): void {
  if (!tip) return;
  // Measure at the corner: a fixed box shrinks to the room left of where it last was.
  tip.style.left = '0px';
  tip.style.top = '0px';
  const r = node.getBoundingClientRect();
  const w = tip.offsetWidth;
  const h = tip.offsetHeight;
  // Above the icon, or below it when there's no room; kept inside the viewport sideways.
  let top = r.top - h - GAP;
  if (top < GAP) top = r.bottom + GAP;
  let left = r.left + r.width / 2 - w / 2;
  left = Math.max(GAP, Math.min(left, window.innerWidth - w - GAP));
  tip.style.top = `${Math.round(top)}px`;
  tip.style.left = `${Math.round(left)}px`;
}

function show(node: HTMLElement): void {
  // Swap the native tooltip for the card; the title stays on the element as data for no-JS readers and for `fill`.
  if (node.title) {
    node.dataset.amTitle = node.title;
    node.setAttribute('aria-label', node.title);
    node.removeAttribute('title');
  }
  current = node;
  fill(node);
  tip!.classList.add('am-tip-visible');
  place(node);
}

function hide(): void {
  current = null;
  tip?.classList.remove('am-tip-visible');
}

function nodeFrom(target: EventTarget | null): HTMLElement | null {
  return target instanceof Element ? target.closest<HTMLElement>('.am-tree a.am-node') : null;
}

if (ExecutionEnvironment.canUseDOM) {
  document.addEventListener('mouseover', (e) => {
    const node = nodeFrom(e.target);
    if (node && node !== current) show(node);
    else if (!node && current) hide();
  });
  document.addEventListener('focusin', (e) => {
    const node = nodeFrom(e.target);
    if (node) show(node);
  });
  document.addEventListener('focusout', hide);
  window.addEventListener('scroll', hide, {capture: true, passive: true});
}

export function onRouteDidUpdate(): void {
  hide();
}
