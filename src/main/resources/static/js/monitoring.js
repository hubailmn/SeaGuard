const csrf=document.querySelector('meta[name="_csrf"]')?.content, header=document.querySelector('meta[name="_csrf_header"]')?.content;
async function call(path,method='GET',data){const headers={};if(method!=='GET'){headers[header]=csrf;if(data){headers['Content-Type']='application/json'}}const res=await fetch(path,{method,headers,body:data?JSON.stringify(data):undefined});const body=await res.json();if(!res.ok)throw Error(body.message||'Request failed');return body}
const status=document.getElementById('monitor-message');
function message(text){if(status)status.textContent=text}
document.querySelectorAll('[data-gps]').forEach(el=>{const id=el.dataset.gps;async function refresh(){try{const p=await call('/api/trips/'+id+'/gps');el.textContent=p.latitude==null?'No location yet':p.latitude.toFixed(4)+', '+p.longitude.toFixed(4);if(p.latitude!=null&&p.longitude!=null&&window.L&&document.getElementById('map')){if(!window.sgMap){window.sgMap=L.map('map').setView([p.latitude,p.longitude],12);L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'© OpenStreetMap contributors'}).addTo(window.sgMap);window.sgMarker=L.marker([p.latitude,p.longitude]).addTo(window.sgMap)}else {window.sgMarker.setLatLng([p.latitude,p.longitude]);window.sgMap.panTo([p.latitude,p.longitude])}}}catch(e){message(e.message)}}refresh();setInterval(refresh,5000);});
document.querySelectorAll('[data-update]').forEach(f=>f.addEventListener('submit',async e=>{e.preventDefault();try{await call('/api/trips/'+f.dataset.update+'/gps','POST',{latitude:Number(f.latitude.value),longitude:Number(f.longitude.value)});message('Simulated GPS updated.')}catch(e){message(e.message)}}));
document.querySelectorAll('[data-sos]').forEach(b=>b.addEventListener('click',async()=>{try{await call('/api/trips/'+b.dataset.sos+'/sos','POST');message('Simulated SOS sent.')}catch(e){message(e.message)}}));
const feed = document.getElementById('alert-feed');
const feedStatus = document.getElementById('alert-feed-status');
const alertDate = new Intl.DateTimeFormat('en-GB', {
  dateStyle: 'medium', timeStyle: 'short', timeZone: 'Asia/Riyadh'
});
let lastAlerts = '';
let alertRequest = 0;
let updatingAlert = false;

function formatAlertRow(alert, previous) {
  const row = document.createElement('article');
  row.className = 'alert-row';
  row.dataset.alertId = alert.alertId;

  const overview = document.createElement('div');
  const heading = document.createElement('h3');
  const type = document.createElement('span');
  type.className = 'badge badge-urgent';
  type.textContent = alert.type === 'SOS' ? 'SOS' : 'Overdue';
  heading.append(alert.boat, ' ', type);

  const details = document.createElement('p');
  details.className = 'muted';
  const state = alert.status === 'OPEN' ? 'Open' : 'Acknowledged';
  details.textContent = `${state} · Permit #${alert.tripId}`;

  const schedule = document.createElement('p');
  const returnTime = new Date(`${alert.expectedReturnTime}+03:00`);
  schedule.textContent = `Expected return: ${alertDate.format(returnTime)} (Riyadh)`;

  const location = document.createElement('p');
  location.textContent = alert.latitude == null || alert.longitude == null
    ? 'No location reported yet'
    : `Last reported location: ${alert.latitude.toFixed(4)}, ${alert.longitude.toFixed(4)}`;
  overview.append(heading, details, schedule, location);
  row.append(overview);

  const resolution = document.createElement('details');
  resolution.className = 'alert-details';
  resolution.open = previous?.querySelector('details').open ?? false;
  const summary = document.createElement('summary');
  summary.textContent = 'Resolution details';
  summary.dataset.control = 'details';

  const label = document.createElement('label');
  label.textContent = 'Resolution notes (optional)';
  const notes = document.createElement('textarea');
  notes.maxLength = 1000;
  notes.rows = 2;
  notes.dataset.control = 'notes';
  notes.value = previous?.querySelector('textarea').value ?? '';
  label.append(notes);

  const resolve = document.createElement('button');
  resolve.type = 'button';
  resolve.className = 'btn btn-outline-dark';
  resolve.textContent = 'Resolve alert';
  resolve.dataset.control = 'resolve';
  resolve.onclick = () => updateAlert(alert.alertId, 'resolve', {notes: notes.value});
  resolution.append(summary, label, resolve);

  if (alert.status === 'OPEN') {
    const acknowledge = document.createElement('button');
    acknowledge.type = 'button';
    acknowledge.className = 'btn btn-primary';
    acknowledge.textContent = 'Acknowledge';
    acknowledge.dataset.control = 'acknowledge';
    acknowledge.onclick = () => updateAlert(alert.alertId, 'acknowledge');
    row.append(acknowledge);
  }
  row.append(resolution);
  return row;
}

async function updateAlert(id, action, data) {
  if (updatingAlert) return;
  updatingAlert = true;
  ++alertRequest;
  feed.setAttribute('aria-busy', 'true');
  try {
    await call(`/api/alerts/${id}/${action}`, 'PATCH', data);
    message(action === 'resolve' ? 'Alert resolved.' : 'Alert acknowledged.');
  } catch (error) {
    message(error.message);
  } finally {
    updatingAlert = false;
    feed.removeAttribute('aria-busy');
    refreshAlerts();
  }
}

async function refreshAlerts() {
  if (updatingAlert) return;
  const request = ++alertRequest;
  try {
    const alerts = await call('/api/alerts');
    if (request !== alertRequest) return;

    document.getElementById('alert-count').textContent = alerts.length;
    const feedMessage = alerts.length ? '' : 'No unresolved alerts.';
    if (feedStatus.textContent !== feedMessage) feedStatus.textContent = feedMessage;
    const key = JSON.stringify(alerts);
    if (key === lastAlerts) return;

    const previous = new Map([...feed.querySelectorAll('[data-alert-id]')]
      .map(row => [row.dataset.alertId, row]));
    const focused = document.activeElement;
    const focusedAlert = focused.closest('[data-alert-id]')?.dataset.alertId;
    const control = focused.dataset.control;
    const ordered = alerts.filter(alert => alert.type === 'SOS')
      .concat(alerts.filter(alert => alert.type !== 'SOS'));
    const rows = ordered.map(alert => formatAlertRow(alert, previous.get(String(alert.alertId))));

    feed.replaceChildren(...rows);
    lastAlerts = key;

    if (focusedAlert && control) {
      const row = rows.find(item => item.dataset.alertId === focusedAlert);
      const nextFocus = row?.querySelector(`[data-control="${control}"]`)
        ?? row?.querySelector('summary') ?? document.getElementById('attention-heading');
      nextFocus.focus({preventScroll: true});
    }
  } catch {
    if (request !== alertRequest) return;
    const errorMessage = feed.children.length
      ? 'Could not refresh alerts. The last loaded list is still shown.'
      : 'Could not load alerts. Retrying…';
    if (feedStatus.textContent !== errorMessage) feedStatus.textContent = errorMessage;
  }
}
if (feed) {
  refreshAlerts();
  setInterval(refreshAlerts, 5000);
}
