const $ = s => document.querySelector(s);
const login = $('#login'), editor = $('#editor'), dialog = $('dialog');
let register = false, people = [], editing;

async function api(path, method='GET', body) {
  const headers = {};
  if (method !== 'GET') {
    headers['X-CSRF-TOKEN'] = (await (await fetch('/csrf')).json()).token;
    if (body && !(body instanceof URLSearchParams)) {
      headers['Content-Type'] = 'application/json';
      body = JSON.stringify(body);
    }
  }
  const response = await fetch(path, {method, headers, body});
  if (response.status === 401 && path !== '/login') {
    dialog.close();
    $('#auth').hidden = false;
    $('main').hidden = $('#logout').hidden = true;
    $('#who').textContent = '';
    $('tbody').replaceChildren();
    people = [];
    return null;
  }
  if (!response.ok) throw Error(({401:'Check your email and password.',409:'Email already registered.',400:'Check your details. Passwords must be 8–72 bytes.',404:'Employee no longer exists.'})[response.status] || 'Request failed. Refresh and try again.');
  const text = await response.text();
  return text ? JSON.parse(text) : true;
}

$('#toggle').onclick = () => {
  register = !register;
  $('#title').textContent = register ? 'Create your directory' : 'Manager login';
  $('#enter').textContent = register ? 'Register' : 'Sign in';
  $('#toggle').textContent = register ? 'Already registered? Sign in' : 'Create a manager account';
  login.querySelector('output').value = '';
};
login.onsubmit = async event => {
  event.preventDefault();
  const data = new FormData(login);
  const email = data.get('username').toLowerCase(), password = data.get('password');
  $('#enter').disabled = true;
  try {
    if (register) await api('/register','POST',{email,password});
    await api('/login','POST',new URLSearchParams({username:email,password}));
    login.reset();
    await refresh();
  } catch (e) { login.querySelector('output').value = e.message; }
  finally { $('#enter').disabled = false; }
};
$('#logout').onclick = async () => {
  try { await api('/logout','POST'); location.reload(); } catch(e) { alert(e.message); }
};

async function refresh() {
  const data = await api('/employees');
  if (!data) return;
  $('#auth').hidden = true;
  $('main').hidden = $('#logout').hidden = false;
  $('#who').textContent = data.manager;
  people = data.people;
  const departments = [...new Set(people.map(p => p.department))].sort();
  const selected = $('#dept').value;
  $('#dept').replaceChildren(new Option('All departments',''), ...departments.map(d => new Option(d,d)));
  $('#departments').replaceChildren(...departments.map(d => new Option(d,d)));
  if (departments.includes(selected)) $('#dept').value = selected;
  $('#stats').replaceChildren();
  for (const label of ['Total employees','Active','On leave','Departments']) {
    const card = document.createElement('div');
    card.textContent = label;
    const number = document.createElement('b');
    number.textContent = label === 'Departments' ? departments.length : label === 'Total employees' ? people.length : people.filter(p => p.status === label).length;
    card.append(number);
    $('#stats').append(card);
  }
  render();
}
function render() {
  const body = $('tbody');
  body.replaceChildren();
  const visible = people.filter(p => (!$('#dept').value || p.department === $('#dept').value)
    && (!$('#filter').value || p.status === $('#filter').value)
    && [p.name,p.email,p.roleTitle].join(' ').toLowerCase().includes($('#q').value.trim().toLowerCase()));
  for (const p of visible) {
    const row = body.insertRow(), cell = row.insertCell();
    cell.textContent = p.name;
    const email = document.createElement('em');
    email.textContent = p.email;
    cell.append(email);
    row.insertCell().textContent = p.roleTitle;
    row.insertCell().textContent = p.department;
    const badge = document.createElement('mark');
    badge.textContent = p.status;
    badge.className = p.status === 'Inactive' ? 'off' : p.status === 'On leave' ? 'leave' : '';
    row.insertCell().append(badge);
    const actions = row.insertCell();
    for (const label of ['Edit','Delete']) {
      const button = document.createElement('button');
      button.textContent = label;
      button.onclick = async () => {
        if (label === 'Edit') return openEditor(p);
        if (confirm('Delete '+p.name+' permanently?')) {
          try { await api('/employees/'+p.id,'DELETE'); await refresh(); }
          catch(e) { alert(e.message); }
        }
      };
      actions.append(button);
    }
  }
  $('#count').textContent = !people.length ? 'Your directory is empty. Add your first employee above.' : visible.length+' of '+people.length+' employees';
}
function openEditor(p) {
  editing = p?.id;
  editor.reset();
  editor.querySelector('output').value = '';
  editor.querySelector('h2').textContent = p ? 'Edit employee' : 'Add employee';
  if (p) for (const field of editor.elements) if (field.name) field.value = p[field.name];
  dialog.showModal();
}
$('#add').onclick = () => openEditor();
$('#cancel').onclick = () => dialog.close();
editor.onsubmit = async event => {
  event.preventDefault();
  try {
    await api(editing ? '/employees/'+editing : '/employees', editing ? 'PUT' : 'POST', Object.fromEntries(new FormData(editor)));
    dialog.close();
    $('#q').value = $('#dept').value = $('#filter').value = '';
    await refresh();
  } catch(e) { editor.querySelector('output').value = e.message; }
};
for (const id of ['#q','#filter','#dept']) $(id).oninput = render;
refresh().catch(e => alert(e.message));
