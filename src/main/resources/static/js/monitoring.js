const csrf=document.querySelector('meta[name="_csrf"]')?.content, header=document.querySelector('meta[name="_csrf_header"]')?.content;
async function call(path,method='GET',data){const headers={};if(method!=='GET'){headers[header]=csrf;if(data){headers['Content-Type']='application/json'}}const res=await fetch(path,{method,headers,body:data?JSON.stringify(data):undefined});const body=await res.json();if(!res.ok)throw Error(body.message||'Request failed');return body}
const status=document.getElementById('monitor-message');
function message(text){if(status)status.textContent=text}
document.querySelectorAll('[data-gps]').forEach(el=>{const id=el.dataset.gps;async function refresh(){try{const p=await call('/api/trips/'+id+'/gps');el.textContent=p.latitude==null?'No location yet':p.latitude.toFixed(4)+', '+p.longitude.toFixed(4);if(p.latitude!=null&&p.longitude!=null&&window.L&&document.getElementById('map')){if(!window.sgMap){window.sgMap=L.map('map').setView([p.latitude,p.longitude],12);L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'© OpenStreetMap contributors'}).addTo(window.sgMap);window.sgMarker=L.marker([p.latitude,p.longitude]).addTo(window.sgMap)}else {window.sgMarker.setLatLng([p.latitude,p.longitude]);window.sgMap.panTo([p.latitude,p.longitude])}}}catch(e){message(e.message)}}refresh();setInterval(refresh,5000);});
document.querySelectorAll('[data-update]').forEach(f=>f.addEventListener('submit',async e=>{e.preventDefault();try{await call('/api/trips/'+f.dataset.update+'/gps','POST',{latitude:Number(f.latitude.value),longitude:Number(f.longitude.value)});message('Simulated GPS updated.')}catch(e){message(e.message)}}));
document.querySelectorAll('[data-sos]').forEach(b=>b.addEventListener('click',async()=>{try{await call('/api/trips/'+b.dataset.sos+'/sos','POST');message('Simulated SOS sent.')}catch(e){message(e.message)}}));
const feed=document.getElementById('alert-feed');
let lastAlerts='';
async function refreshAlerts(){
  if(!feed)return;
  try{
    const list=await call('/api/alerts');const count=document.getElementById('alert-count');if(count)count.textContent=list.length;
    const key=JSON.stringify(list);if(key===lastAlerts)return;lastAlerts=key;
    const drafts=new Map([...feed.querySelectorAll('textarea[data-alert]')].map(el=>[el.dataset.alert,el.value]));
    feed.replaceChildren();if(!list.length)feed.textContent='No unresolved alerts.';
    for(const a of list){
      const div=document.createElement('article');div.className='panel';const h=document.createElement('h3');h.textContent=a.type+' · '+a.boat;div.append(h);
      const p=document.createElement('p');p.textContent=a.status+' · Permit #'+a.tripId+' · GPS '+a.latitude+', '+a.longitude;div.append(p);
      const label=document.createElement('label');label.textContent='Resolution notes (optional)';const notes=document.createElement('textarea');notes.maxLength=1000;notes.rows=2;notes.dataset.alert=String(a.alertId);notes.value=drafts.get(String(a.alertId))||'';label.append(notes);div.append(label);
      for(const action of a.status==='OPEN'?['acknowledge','resolve']:['resolve']){
        const btn=document.createElement('button');btn.className='btn btn-outline-dark';btn.textContent=action;
        btn.onclick=async()=>{try{await call('/api/alerts/'+a.alertId+'/'+action,'PATCH',action==='resolve'?{notes:notes.value}:undefined);message('Alert '+(action==='resolve'?'resolved':'acknowledged')+'.');refreshAlerts()}catch(e){message(e.message)}};div.append(btn);
      }feed.append(div);
    }
  }catch(e){message(e.message)}
}
if(feed){refreshAlerts();setInterval(refreshAlerts,5000)}
