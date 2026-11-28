import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync, readdirSync } from 'node:fs';
import { JSDOM } from 'jsdom';
import { modules } from '../../site/menu-data.mjs';
import { freshState, restoreProfile, matchingModules } from '../../site/menu.mjs';

test('catalog covers all actual modules and their setting IDs', () => {
  const source = new URL('../../src/main/java/dev/voidware/modules/', import.meta.url);
  const actual = [];
  for (const name of readdirSync(source, { recursive: true }).filter(n => n.endsWith('.java'))) {
    const java = readFileSync(new URL(name.replaceAll('\\', '/'), source), 'utf8');
    const match = java.match(/super\("([^"]+)", "([^"]+)", "([^"]+)", Category\.([A-Z]+)/);
    if (!match) continue;
    actual.push(match[1]);
    const module = modules.find(m => m.id === match[1]);
    assert.ok(module, match[1]); assert.equal(module.name, match[2]); assert.equal(module.description, match[3]); assert.equal(module.category.toUpperCase(), match[4]);
    assert.deepEqual(module.settings.map(s => s.id), [...java.matchAll(/new \w+Setting\("([^"]+)"/g)].map(m => m[1]));
  }
  assert.deepEqual(modules.map(m => m.id).sort(), actual.sort());
  assert.equal(matchingModules('Combat', '').length, modules.filter(m => m.category === 'Combat').length);
  assert.equal(matchingModules('All modules', ' SPEED ').length, 2);
  assert.equal(matchingModules('Misc', '').length, 1);
});

test('profile validation rejects unknown data and clamps numeric values', () => {
  const state = freshState(); state.enabled = ['speed', 'unknown', 'speed'];
  state.settings.speed.multiplier = 999; state.settings.fly.speed = NaN;
  state.settings.auto_clicker.cooldown = 'false'; state.settings.tracers.color = '<script>';
  state.hud[0].x = -100; state.hud[0].scale = 99;
  const restored = restoreProfile(state);
  assert.deepEqual(restored.enabled, ['speed']); assert.equal(restored.settings.speed.multiplier, 5);
  assert.equal(restored.settings.fly.speed, .05); assert.equal(restored.settings.auto_clicker.cooldown, true);
  assert.equal(restored.settings.tracers.color, '#BD9CFF'); assert.equal(restored.hud[0].x, 0); assert.equal(restored.hud[0].scale, 2);
  assert.deepEqual(restoreProfile(null), freshState());
  state.settings.mine_bot.targets = 'diamond_ore';
  assert.equal(restoreProfile(state).settings.mine_bot.targets, 'diamond_ore');
  state.settings.mine_bot.targets = 'x'.repeat(257);
  assert.equal(restoreProfile(state).settings.mine_bot.targets, 'coal_ore,deepslate_coal_ore');
});

test('click through search, toggles, every settings panel, profiles, HUD, and keyboard controls', async () => {
  const dom = new JSDOM(readFileSync(new URL('../../site/index.html', import.meta.url), 'utf8'), { url: 'https://example.test/' });
  const { window } = dom;
  Object.assign(globalThis, { document: window.document, localStorage: window.localStorage, ResizeObserver: class { observe() {} disconnect() {} } });
  window.HTMLDialogElement.prototype.showModal = function () { this.open = true; };
  window.HTMLDialogElement.prototype.close = function () { this.open = false; this.dispatchEvent(new window.Event('close')); };
  window.HTMLElement.prototype.setPointerCapture = function () {};
  await import('../../site/menu.mjs?interaction-test');
  const doc = window.document;
  const byLabel = label => doc.querySelector(`[aria-label="${label}"]`);
  const clickText = (text, scope = doc) => { const b = [...scope.querySelectorAll('button')].find(n => n.textContent === text); assert.ok(b, text); b.click(); };
  const input = (node, value) => { node.value = value; node.dispatchEvent(new window.Event('input', { bubbles: true })); };
  const key = (node, key, code = key) => node.dispatchEvent(new window.KeyboardEvent('keydown', { key, code, bubbles: true, cancelable: true }));
  const dialog = doc.querySelector('dialog');
  const close = () => clickText('Close', dialog);
  assert.equal(doc.querySelectorAll('.demo-card').length, modules.length);
  clickText('Combat6'); assert.equal(doc.querySelectorAll('.demo-card').length, 6);
  clickText('Misc1'); assert.equal(doc.querySelectorAll('.demo-card').length, 1);
  input(byLabel('Search demo modules'), 'not-a-module'); assert.match(doc.querySelector('.demo-empty').textContent, /No matching modules/);
  input(byLabel('Search demo modules'), '');
  clickText('All modules' + modules.length);
  input(byLabel('Search demo modules'), 'autoclicker'); assert.equal(doc.querySelectorAll('.demo-card').length, 1);
  byLabel('Enable AutoClicker').click(); assert.equal(byLabel('Enable AutoClicker').getAttribute('aria-checked'), 'true');
  byLabel('AutoClicker settings').click(); input(dialog.querySelector('input[type=range]'), '14');
  clickText('Unbound', dialog); key(dialog, 'k', 'KeyK'); assert.match(dialog.textContent, /KeyK/); close();
  input(byLabel('Search demo modules'), '');
  for (const m of modules) {
    byLabel(m.name + ' settings').click(); assert.equal(dialog.open, true);
    const controls = [...dialog.querySelectorAll('.demo-fields input,.demo-fields select')];
    assert.equal(controls.length, m.settings.length);
    m.settings.forEach((s, i) => { const c = controls[i]; if (s.type === 'Boolean') assert.equal(c.checked, s.value); else assert.equal(c.value.toLowerCase(), String(m.id === 'auto_clicker' && s.id === 'cps' ? 14 : s.value).toLowerCase()); });
    close();
  }
  clickText('Profiles'); input(byLabel('Profile name'), 'my_setup'); dialog.querySelector('form').dispatchEvent(new window.Event('submit', { bubbles: true, cancelable: true })); close();
  doc.querySelector('#demo-reset').click(); assert.equal(byLabel('Enable AutoClicker').getAttribute('aria-checked'), 'false');
  clickText('Profiles'); byLabel('Load profile my_setup').click(); close(); assert.equal(byLabel('Enable AutoClicker').getAttribute('aria-checked'), 'true');
  clickText('HUD editor'); const widget = byLabel('FPS widget; use arrow keys to move'); const x = freshState().hud[0].x; key(widget, 'ArrowRight');
  assert.ok(JSON.parse(localStorage.getItem('voidware-menu-preview-v1')).state.hud[0].x > x);
  input(byLabel('Widget color'), '#ff0000'); assert.equal(widget.style.color, 'rgb(255, 0, 0)');
  widget.dispatchEvent(new window.MouseEvent('pointerdown', { button: 0, clientX: 1, clientY: 1 }));
  widget.dispatchEvent(new window.MouseEvent('pointermove', { clientX: 20, clientY: 20 }));
  widget.dispatchEvent(new window.MouseEvent('pointerup'));
  assert.equal(JSON.parse(localStorage.getItem('voidware-menu-preview-v1')).state.hud[0].x, 1);
  const visibility = byLabel('Widget visible'); visibility.checked = false; visibility.dispatchEvent(new window.Event('input')); assert.equal(widget.style.opacity, '0.35'); close();
  key(doc.querySelector('#menu-demo'), 'Shift', 'ShiftRight'); assert.ok(doc.querySelector('.demo-closed'));
  clickText('Open menu'); assert.equal(doc.querySelectorAll('.demo-card').length, modules.length);
  key(doc.querySelector('#menu-demo'), 'Escape'); assert.ok(doc.querySelector('.demo-closed'));
  doc.querySelector('#demo-reset').click(); assert.equal(doc.querySelectorAll('.demo-card').length, modules.length);
  delete globalThis.document; delete globalThis.localStorage; delete globalThis.ResizeObserver; window.close();
});
