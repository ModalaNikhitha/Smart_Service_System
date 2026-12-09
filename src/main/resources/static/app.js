const $ = id => document.getElementById(id);
let credentials = sessionStorage.getItem('sdCredentials') || '';
let currentUser = '';
let currentRole = '';

function authHeaders(json=true) {
  const h = { Authorization: `Basic ${credentials}` };
  if (json) h['Content-Type'] = 'application/json';
  return h;
}
async function api(url, options={}) {
  const response = await fetch(url, {...options, headers:{...authHeaders(), ...(options.headers||{})}});
  if (response.status === 401) throw new Error('Invalid username or password.');
  if (response.status === 403) throw new Error('Your role does not have permission for this action.');
  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || `Request failed (${response.status})`);
  }
  return response.status === 204 ? null : response.json();
}
function showWorkspace() {
  $('loginPanel').classList.add('hidden'); $('workspace').classList.remove('hidden');
  $('logoutBtn').classList.remove('hidden'); $('whoami').textContent = `${currentUser} · ${currentRole}`;
  $('createPanel').classList.toggle('hidden', currentRole === 'DEVELOPER');
}
async function login(event) {
  event.preventDefault();
  const user = $('username').value.trim(), pass = $('password').value;
  credentials = btoa(`${user}:${pass}`);
  try {
    const result = await fetch('/api/tickets', {headers:{Authorization:`Basic ${credentials}`}});
    if (!result.ok) throw new Error('Invalid username or password.');
    currentUser = user;
    currentRole = user === 'admin' ? 'ADMIN' : user === 'developer' ? 'DEVELOPER' : 'EMPLOYEE';
    sessionStorage.setItem('sdCredentials', credentials);
    showWorkspace(); await loadTickets();
  } catch(e) { $('loginError').textContent = e.message; }
}
async function loadTickets() {
  try {
    const tickets = await api('/api/tickets');
    $('ticketRows').innerHTML = '';
    $('emptyState').classList.toggle('hidden', tickets.length !== 0);
    $('totalCount').textContent = tickets.length;
    $('openCount').textContent = tickets.filter(t => !['RESOLVED','CLOSED'].includes(t.status)).length;
    $('resolvedCount').textContent = tickets.filter(t => ['RESOLVED','CLOSED'].includes(t.status)).length;
    tickets.forEach(t => {
      const tr = document.createElement('tr');
      const values = [t.id, t.title, t.priority, t.status, t.createdBy, t.assignedTo || '—'];
      values.forEach((v,i) => { const td=document.createElement('td'); td.textContent=v; if(i===2||i===3){const s=document.createElement('span');s.className='pill';s.textContent=v;td.textContent='';td.append(s);} tr.append(td); });
      const actions=document.createElement('td'); actions.className='actions';
      if(currentRole==='ADMIN') {
        const assign=document.createElement('button'); assign.textContent='Assign'; assign.onclick=()=>assignTicket(t.id); actions.append(assign);
        const del=document.createElement('button'); del.textContent='Delete'; del.className='danger'; del.onclick=()=>deleteTicket(t.id); actions.append(del);
      }
      if(currentRole==='DEVELOPER'||currentRole==='ADMIN') {
        const status=document.createElement('button'); status.textContent='Update'; status.className='secondary'; status.onclick=()=>updateStatus(t.id); actions.append(status);
      }
      tr.append(actions); $('ticketRows').append(tr);
    });
  } catch(e) { alert(e.message); }
}
async function assignTicket(id) {
  const name=prompt('Assign to username (demo: developer):','developer'); if(!name)return;
  try { await api(`/api/tickets/${id}/assign`,{method:'PUT',body:JSON.stringify({assignedTo:name})}); await loadTickets(); }
  catch(e){alert(e.message);}
}
async function updateStatus(id) {
  const status=prompt('Enter status: OPEN, ASSIGNED, IN_PROGRESS, RESOLVED or CLOSED','IN_PROGRESS'); if(!status)return;
  try { await api(`/api/tickets/${id}/status`,{method:'PUT',body:JSON.stringify({status})}); await loadTickets(); }
  catch(e){alert(e.message);}
}
async function deleteTicket(id) {
  if(!confirm('Delete this ticket?'))return;
  try { await api(`/api/tickets/${id}`,{method:'DELETE'}); await loadTickets(); }
  catch(e){alert(e.message);}
}
$('loginForm').addEventListener('submit', login);
$('ticketForm').addEventListener('submit', async e => {
  e.preventDefault();
  try {
    await api('/api/tickets',{method:'POST',body:JSON.stringify({title:$('title').value,description:$('description').value,priority:$('priority').value})});
    $('ticketForm').reset(); $('ticketMessage').textContent='Ticket created successfully.'; await loadTickets();
  } catch(err) { $('ticketMessage').textContent=err.message; }
});
$('refreshBtn').onclick=loadTickets;
$('logoutBtn').onclick=()=>{sessionStorage.removeItem('sdCredentials');location.reload();};
if(credentials) {
  fetch('/api/tickets',{headers:{Authorization:`Basic ${credentials}`}}).then(r=>{
    if(!r.ok) throw new Error(); currentUser=atob(credentials).split(':')[0];
    currentRole=currentUser==='admin'?'ADMIN':currentUser==='developer'?'DEVELOPER':'EMPLOYEE';
    showWorkspace(); loadTickets();
  }).catch(()=>{sessionStorage.removeItem('sdCredentials');credentials='';});
}
