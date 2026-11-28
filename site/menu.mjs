import { modules } from './menu-data.mjs';

export const categories = ['Combat', 'Movement', 'Player', 'World', 'Render', 'Misc'];
export const widgetNames = ['FPS', 'Coordinates', 'Direction', 'Biome', 'Keystrokes', 'CPS', 'Session', 'Active modules', 'Armor', 'Target', 'World', 'Name', 'Profile', 'PlayerCount', 'Weather', 'BindList', 'IP', 'Memory', 'Hunger', 'Logo', 'Watermark', 'Ping', 'Time', 'Durability', 'Inventory', 'OnlineTime', 'Speed', 'PotionEffects', 'EntityList', 'Position', 'FeatureList', 'CrystalCounter', 'ServerBrand', 'TPS'];
export function freshState() {
  return { enabled: [], settings: Object.fromEntries(modules.map(m => [m.id, Object.fromEntries([...m.settings.map(s => [s.id, s.value]), ['keybind', 'Unbound']])])),
    hud: widgetNames.map((name, i) => ({ name, visible: i < 2, x: i < 7 ? .02 : .65, y: .04 + (i % 7) * .12, color: '#dfd4f8', scale: 1 })) };
}
export function matchingModules(category, query) {
  return modules.filter(m => (category === 'All modules' || m.category === category) && `${m.name} ${m.description}`.toLowerCase().includes(query.trim().toLowerCase())).sort((a, b) => a.name.localeCompare(b.name));
}
// Saved browser data is untrusted: copy only known fields and valid values.
export function restoreProfile(raw) {
  const next = freshState();
  if (!raw || typeof raw !== 'object') return next;
  next.enabled = modules.filter(m => Array.isArray(raw.enabled) && raw.enabled.includes(m.id)).map(m => m.id);
  for (const m of modules) {
    const saved = raw.settings?.[m.id];
    for (const s of m.settings) {
      const v = saved?.[s.id];
      if (s.type === 'Boolean' && typeof v === 'boolean' || s.type === 'Mode' && s.choices.includes(v) || s.type === 'Color' && /^#[a-f\d]{6}$/i.test(v)) next.settings[m.id][s.id] = v;
      if (s.type === 'String' && typeof v === 'string' && v.length <= s.maxLength && !/[\x00-\x1f\x7f]/.test(v)) next.settings[m.id][s.id] = v;
      if (['Integer', 'Number'].includes(s.type) && typeof v === 'number' && Number.isFinite(v)) next.settings[m.id][s.id] = Math.max(s.min, Math.min(s.max, s.type === 'Integer' ? Math.round(v) : v));
    }
    if (typeof saved?.keybind === 'string' && /^[\w +\-]{1,30}$/.test(saved.keybind)) next.settings[m.id].keybind = saved.keybind;
  }
  next.hud.forEach((w, i) => {
    const v = raw.hud?.[i];
    if (!v || v.name !== w.name) return;
    for (const k of ['x', 'y', 'scale']) if (typeof v[k] === 'number' && Number.isFinite(v[k])) w[k] = Math.max(k === 'scale' ? .5 : 0, Math.min(k === 'scale' ? 2 : 1, v[k]));
    if (typeof v.visible === 'boolean') w.visible = v.visible;
    if (typeof v.color === 'string' && /^#[a-f\d]{6}$/i.test(v.color)) w.color = v.color;
  });
  return next;
}

if (typeof document !== 'undefined') {
  const root = document.querySelector('#menu-demo');
  const app = root.querySelector('#demo-app');
  const storageKey = 'voidware-menu-preview-v1';
  let state = freshState(), profiles = {}, profile = 'default', category = 'All modules', query = '', closed = false;
  let storageAvailable = true, binding = null;
  try {
    const text = localStorage.getItem(storageKey);
    if (text && text.length < 250000) {
      const saved = JSON.parse(text);
      state = restoreProfile(saved.state);
      for (const [name, value] of Object.entries(saved.profiles || {}).slice(0, 20)) if (/^[A-Za-z0-9_-]{1,48}$/.test(name) && !['__proto__', 'constructor', 'prototype'].includes(name)) profiles[name] = restoreProfile(value);
      if (typeof saved.profile === 'string' && Object.hasOwn(profiles, saved.profile)) profile = saved.profile;
    }
  } catch { storageAvailable = false; }
  const el = (tag, attrs = {}, text) => {
    const node = document.createElement(tag);
    for (const [key, value] of Object.entries(attrs)) node.setAttribute(key, value);
    if (text !== undefined) node.textContent = text;
    return node;
  };
  const button = (text, action, attrs = {}) => {
    const node = el('button', { type: 'button', ...attrs }, text);
    node.addEventListener('click', action); return node;
  };
  const save = () => {
    try { localStorage.setItem(storageKey, JSON.stringify({ state, profiles, profile })); }
    catch { storageAvailable = false; }
  };
  const dialog = el('dialog', { class: 'demo-dialog', 'aria-labelledby': 'demo-dialog-title' });
  root.append(dialog);
  dialog.addEventListener('close', () => { binding = null; renderCards(); root.focus(); });
  const openDialog = (title) => {
    dialog.replaceChildren();
    const header = el('header'); header.append(el('h3', { id: 'demo-dialog-title' }, title), button('Close', () => dialog.close(), { 'aria-label': 'Close ' + title }));
    dialog.append(header);
    if (!dialog.open) dialog.showModal();
  };
  function render() {
    app.replaceChildren();
    if (closed) {
      const panel = el('div', { class: 'demo-closed' });
      panel.append(el('h3', {}, 'Your workspace is one click away.'), button('Open menu', () => { closed = false; render(); app.querySelector('button').focus(); }));
      app.append(panel); return;
    }
    const shell = el('div', { class: 'demo-shell' });
    const sidebar = el('nav', { class: 'demo-sidebar', 'aria-label': 'Preview categories' });
    const logo = el('div', { class: 'demo-logo' }); logo.append(el('img', { src: 'mark.svg', alt: '', width: '30', height: '30' }), document.createTextNode('VoidWare'));
    sidebar.append(logo, el('small', {}, 'WORKSPACE'));
    for (const name of ['All modules', ...categories]) {
      const b = button('', () => {
        category = name;
        sidebar.querySelectorAll('[aria-pressed]').forEach(n => n.setAttribute('aria-pressed', String(n === b)));
        app.querySelector('#demo-title').textContent = name; renderCards();
      }, { 'aria-pressed': String(category === name) });
      b.append(el('span', {}, name), el('span', { 'aria-hidden': 'true' }, String(matchingModules(name, '').length))); sidebar.append(b);
    }
    const actions = el('div', { class: 'demo-tools' }); actions.append(button('HUD editor', hudEditor), button('Profiles', profileEditor)); sidebar.append(actions);
    const content = el('div', { class: 'demo-content' }); const header = el('div', { class: 'demo-heading' });
    const title = el('div'); title.append(el('h3', { id: 'demo-title' }, category), el('p', {}, 'Fine-tune the way you play.'));
    const search = el('input', { type: 'search', class: 'demo-search', placeholder: 'Search modules…', 'aria-label': 'Search demo modules', maxlength: '80' }); search.value = query;
    search.addEventListener('input', () => { query = search.value; renderCards(); });
    header.append(title, search);
    content.append(header, el('div', { class: 'demo-count', id: 'demo-count', 'aria-live': 'polite' }), el('div', { class: 'demo-cards', id: 'demo-cards' }), el('p', { class: 'demo-status', id: 'demo-status' }));
    shell.append(sidebar, content); app.append(shell); renderCards();
  }
  function renderCards() {
    const cards = app.querySelector('#demo-cards'); if (!cards) return;
    cards.replaceChildren(); const filtered = matchingModules(category, query);
    app.querySelector('#demo-count').replaceChildren(el('span', {}, `${filtered.length} modules`), el('span', {}, `${state.enabled.length} enabled in demo`));
    app.querySelector('#demo-status').textContent = `Browser preview · ${profile}${storageAvailable ? '' : ' · storage unavailable; changes last for this visit'}`;
    if (!filtered.length) cards.append(el('p', { class: 'demo-empty' }, category === 'Misc' && !query ? 'No Misc modules in this version. Explore another category.' : 'No matching modules. Try another search or category.'));
    for (const m of filtered) {
      const card = el('article', { class: 'demo-card' }); const header = el('header');
      const toggle = button('', () => {
        const enabled = !state.enabled.includes(m.id); state.enabled = enabled ? [...state.enabled, m.id] : state.enabled.filter(id => id !== m.id);
        toggle.setAttribute('aria-checked', String(enabled)); save();
        app.querySelector('#demo-count').lastChild.textContent = `${state.enabled.length} enabled in demo`;
      }, { class: 'demo-switch', role: 'switch', 'aria-label': 'Enable ' + m.name, 'aria-checked': String(state.enabled.includes(m.id)) });
      header.append(el('h4', {}, m.name), toggle);
      const footer = el('footer'); footer.append(el('span', {}, m.category), button('Settings', () => settingsEditor(m), { 'aria-label': m.name + ' settings' }));
      card.append(header, el('p', {}, m.description), footer); cards.append(card);
    }
  }
  function settingsEditor(m) {
    openDialog(m.name + ' settings'); dialog.append(el('p', {}, m.description)); const fields = el('div', { class: 'demo-fields' });
    for (const s of m.settings) {
      const label = el('label', { class: 'demo-field' }); label.append(el('span', {}, s.name));
      const value = state.settings[m.id][s.id]; let input;
      if (s.type === 'Mode') { input = el('select'); s.choices.forEach(choice => input.append(el('option', { value: choice }, choice))); input.value = value; }
      else {
        input = el('input', { type: s.type === 'Boolean' ? 'checkbox' : s.type === 'Color' ? 'color' : s.type === 'String' ? 'text' : 'range' });
        if (s.type === 'String') input.maxLength = s.maxLength;
        if (s.type === 'Boolean') input.checked = value;
        else { if (s.min !== undefined) { input.min = s.min; input.max = s.max; input.step = s.type === 'Integer' ? 1 : s.max <= .3 ? .01 : .1; } input.value = value; }
      }
      const control = el('span'); const output = el('output', {}, s.type === 'Boolean' ? '' : String(value));
      input.addEventListener('input', () => { const v = s.type === 'Boolean' ? input.checked : ['Number', 'Integer'].includes(s.type) ? Number(input.value) : input.value; state.settings[m.id][s.id] = v; output.textContent = s.type === 'Boolean' ? '' : String(v); save(); });
      control.append(input, output); label.append(control); fields.append(label);
    }
    const key = button(state.settings[m.id].keybind, () => { binding = { id: m.id, button: key }; key.textContent = 'Press a key…'; });
    const row = el('div', { class: 'demo-field' }); row.append(el('span', {}, 'Keybind'), key); fields.append(row); dialog.append(fields);
    dialog.append(el('p', {}, 'Keybind capture: press a key, Delete to clear, or Esc to cancel. Right Shift stays reserved for the menu.'));
    dialog.append(button('Reset these settings', () => { state.settings[m.id] = freshState().settings[m.id]; binding = null; save(); settingsEditor(m); }));
  }
  function profileEditor() {
    openDialog('Profiles'); dialog.append(el('p', {}, 'Save module settings and HUD layout in this browser. Demo profiles are separate from your Minecraft installation.'));
    const message = el('p', { class: 'demo-message', role: 'status' });
    const form = el('form', { class: 'demo-profile-form' }); const name = el('input', { placeholder: 'Profile name', 'aria-label': 'Profile name', maxlength: '48', pattern: '[A-Za-z0-9_-]{1,48}', required: '' });
    form.append(name, el('button', { type: 'submit' }, 'Save profile'));
    form.addEventListener('submit', event => {
      event.preventDefault(); const key = name.value.trim();
      if (!/^[A-Za-z0-9_-]{1,48}$/.test(key) || ['__proto__', 'constructor', 'prototype'].includes(key)) { message.textContent = 'Use 1–48 letters, numbers, underscores, or dashes.'; return; }
      if (!Object.hasOwn(profiles, key) && Object.keys(profiles).length >= 20) { message.textContent = 'Delete a profile before adding another (20 maximum).'; return; }
      profiles[key] = restoreProfile(state); profile = key; save(); drawList(); message.textContent = storageAvailable ? `Saved ${key}.` : 'Saved for this visit; browser storage is unavailable.';
    });
    const list = el('div', { class: 'demo-profile-list' });
    function drawList() {
      list.replaceChildren();
      if (!Object.keys(profiles).length) list.append(el('p', {}, 'No saved profiles yet. Try a few controls, then save your setup.'));
      for (const key of Object.keys(profiles)) {
        const row = el('div', { class: 'demo-profile-row' }); row.append(el('span', {}, key), button('Load', () => { state = restoreProfile(profiles[key]); profile = key; save(); message.textContent = `Loaded ${key}.`; }, { 'aria-label': 'Load profile ' + key }), button('Delete', () => { delete profiles[key]; save(); drawList(); message.textContent = `Deleted ${key}.`; }, { 'aria-label': 'Delete profile ' + key })); list.append(row);
      }
    }
    dialog.append(form, message, list); drawList();
  }
  function hudEditor() {
    openDialog('HUD editor'); let selected = 0;
    dialog.append(el('p', { class: 'demo-hud-hint' }, 'Select a widget, then drag it or use arrow keys to move it. Hidden widgets appear faintly here so you can select them. Values are sample data.'));
    const toolbar = el('div', { class: 'demo-hud-toolbar' }); const select = el('select', { 'aria-label': 'HUD widget' }); widgetNames.forEach((name, i) => select.append(el('option', { value: i }, name)));
    const visible = el('input', { type: 'checkbox', 'aria-label': 'Widget visible' }); const color = el('input', { type: 'color', 'aria-label': 'Widget color' }); const scale = el('input', { type: 'range', min: '.5', max: '2', step: '.1', 'aria-label': 'Widget scale' });
    const visibilityLabel = el('label'); visibilityLabel.append(visible, document.createTextNode('Visible'));
    const scaleLabel = el('label'); const scaleOutput = el('output'); scaleLabel.append(document.createTextNode('Scale'), scale, scaleOutput);
    toolbar.append(select, visibilityLabel, color, scaleLabel); const canvas = el('div', { class: 'demo-hud', 'aria-label': 'Draggable HUD preview' });
    const samples = ['VOIDWARE / 144 FPS', 'XYZ 12.0 64.0 -28.0', 'Facing north', 'Plains', '[W] A S D', '8 CPS', 'Session 00:12:34', 'Speed · Fullbright', 'Armor: diamond', 'Target: Pig · 10 HP', 'Overworld · Local'];
    const widgets = state.hud.map((w, i) => {
      const b = button(samples[i], () => choose(i), { class: 'demo-hud-widget', 'aria-label': w.name + ' widget; use arrow keys to move', 'aria-pressed': 'false' });
      let drag;
      b.addEventListener('pointerdown', e => { if (e.button !== 0) return; choose(i); b.focus(); const rect = b.getBoundingClientRect(); drag = { x: e.clientX - rect.left, y: e.clientY - rect.top }; b.setPointerCapture(e.pointerId); });
      b.addEventListener('pointermove', e => { if (!drag) return; const rect = canvas.getBoundingClientRect(); w.x = Math.max(0, Math.min(1, (e.clientX - rect.left - drag.x) / Math.max(1, canvas.clientWidth - b.offsetWidth))); w.y = Math.max(0, Math.min(1, (e.clientY - rect.top - drag.y) / Math.max(1, canvas.clientHeight - b.offsetHeight))); place(b, w); });
      const endDrag = () => { if (drag) { drag = null; save(); } }; b.addEventListener('pointerup', endDrag); b.addEventListener('pointercancel', endDrag);
      b.addEventListener('keydown', e => { if (!['ArrowLeft', 'ArrowRight', 'ArrowUp', 'ArrowDown'].includes(e.key)) return; e.preventDefault(); w.x = Math.max(0, Math.min(1, w.x + (e.key === 'ArrowLeft' ? -.02 : e.key === 'ArrowRight' ? .02 : 0))); w.y = Math.max(0, Math.min(1, w.y + (e.key === 'ArrowUp' ? -.02 : e.key === 'ArrowDown' ? .02 : 0))); place(b, w); save(); });
      canvas.append(b); return b;
    });
    function place(b, w) { b.style.color = w.color; b.style.fontSize = `${13 * w.scale}px`; b.style.opacity = w.visible ? '1' : '.35'; b.style.left = `${w.x * Math.max(0, canvas.clientWidth - b.offsetWidth)}px`; b.style.top = `${w.y * Math.max(0, canvas.clientHeight - b.offsetHeight)}px`; }
    function choose(i) { selected = i; select.value = i; const w = state.hud[i]; visible.checked = w.visible; color.value = w.color; scale.value = w.scale; scaleOutput.textContent = `${w.scale}×`; widgets.forEach((b, j) => b.setAttribute('aria-pressed', String(j === i))); }
    select.addEventListener('change', () => choose(Number(select.value)));
    for (const input of [visible, color, scale]) input.addEventListener('input', () => { const w = state.hud[selected]; w.visible = visible.checked; w.color = color.value; w.scale = Number(scale.value); scaleOutput.textContent = `${w.scale}×`; place(widgets[selected], w); save(); });
    dialog.append(toolbar, canvas, button('Reset HUD layout', () => { observer.disconnect(); state.hud = freshState().hud; save(); hudEditor(); }));
    choose(0); const observer = new ResizeObserver(() => widgets.forEach((b, i) => place(b, state.hud[i]))); observer.observe(canvas);
    dialog.addEventListener('close', () => observer.disconnect(), { once: true });
  }
  root.addEventListener('keydown', e => {
    if (binding) {
      e.preventDefault(); e.stopPropagation();
      if (e.key !== 'Escape' && e.code !== 'ShiftRight') state.settings[binding.id].keybind = ['Delete', 'Backspace'].includes(e.key) ? 'Unbound' : e.code.slice(0, 30);
      binding.button.textContent = state.settings[binding.id].keybind; binding = null; save(); return;
    }
    if (e.code === 'ShiftRight' && !e.repeat) { e.preventDefault(); if (dialog.open) dialog.close(); closed = !closed; render(); root.focus(); }
    else if (e.key === 'Escape' && !dialog.open && !closed) { e.preventDefault(); closed = true; render(); app.querySelector('button').focus(); }
  });
  root.querySelector('#demo-reset').addEventListener('click', () => { if (dialog.open) dialog.close(); state = freshState(); category = 'All modules'; query = ''; profile = 'default'; closed = false; save(); render(); });
  render();
}
