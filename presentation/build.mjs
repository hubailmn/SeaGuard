import fs from 'node:fs/promises';
import path from 'node:path';
import { Presentation, PresentationFile } from '@oai/artifact-tool';
import { makeSpeakerNotesParagraphs } from '/Users/hubailmn/.codex/plugins/cache/openai-primary-runtime/presentations/26.1221.11919/skills/presentations/container_tools/artifact_tool_utils.mjs';
const dir='/tmp/seaguard-deck-build';
const deck=Presentation.create({slideSize:{width:1280,height:720}});
const ink='#0C3042', teal='#087B88', dark='#092D3E', paper='#F7FAFB', muted='#465F69';
const fontFamily='Inter';
function box(s,name,x,y,w,h,text,size=20,color=ink,bold=false,fill='none') {
  const a=s.shapes.add({name,geometry:'rect',position:{left:x,top:y,width:w,height:h},fill,line:{style:'solid',fill:'none',width:0}});
  if(text){a.text=text;a.text.style={fontFamily,fontSize:size+'pt',color,bold,verticalAlignment:'middle'};}
  return a;
}
function source(s,cues,refs){s.speakerNotes.text=makeSpeakerNotesParagraphs({cues,sources:refs});}
function slide(title,sub,refs=['Phase 2 technical report and repository source']) {
  const s=deck.slides.add();s.background.fill=paper;
  box(s,'Title',65,45,1150,66,title,32,ink,true);
  if(sub)box(s,'Subtitle',65,118,1150,55,sub.replace(/\.$/,''),17,muted);
  box(s,'Footer',65,660,1150,34,'SeaGuard   /   CS3809 Software Implementation Systems',11,muted);
  source(s,[],refs);return s;
}
function panel(s,x,y,w,title,body){box(s,'Panel heading',x,y,w,48,title,23,teal,true);box(s,'Body',x,y+57,w,125,body,19,ink);}
function step(s,x,y,w,label){box(s,'Workflow step',x,y,w,88,label,19,'#FFFFFF',true,teal);}
let s=deck.slides.add();s.background.fill=dark;
box(s,'Title',70,98,1130,100,'SeaGuard',52,'#FFFFFF',true);
box(s,'Subtitle',75,214,1100,75,'Marine Trip Permit & Safety Monitoring System',26,'#BCEEF0');
box(s,'Course',75,330,1120,50,'Umm Al-Qura University  /  CS3809',19,'#FFFFFF');
box(s,'Team',75,395,1130,130,'Assel Basardah, Ammar Hani Fatta, Faisal Elwan\nMeshal Munshi Ahmed, Mohammad Nedhal Al Hubail',18,'#FFFFFF');
box(s,'Date',75,590,1100,35,'23 December 2026',16,'#BCEEF0');
source(s,['Introduce the academic prototype and distinguish simulated GPS from real maritime operations.'],['SeaGuard Phase 1 proposal']);
s=slide('One system for marine trip safety','SeaGuard connects permit requests to passenger records and safety monitoring.');
panel(s,70,205,540,'Problem','Manual or separate records can fragment the permit, passenger list and return status.');
panel(s,670,205,540,'Product vision','A shared web prototype gives each role access to the trip information it needs.');
box(s,'Scope',70,478,1120,90,'Academic demonstration only: no official permits, live GPS device or emergency dispatch.',20,ink,true,'#E3F0F2');
s=slide('Three roles, one trip','A single permit links users, boat, passenger manifest and monitoring.');
panel(s,70,215,355,'Boat owner','Register a boat, request a permit, maintain the manifest and activate a trip.');
panel(s,460,215,355,'Passenger','View an assigned trip, confirm or decline participation, receive notifications.');
panel(s,850,215,355,'Officer','Review requests, approve or reject, monitor simulated locations and handle alerts.');
box(s,'Workflow',70,512,1135,85,'Owner submits  →  Passenger confirms  →  Officer reviews',22,'#FFFFFF',true,dark);
s=slide('Six implemented features','The Phase 1 functional scope is present in the Spring Boot prototype.');
const features=[['Authentication','BCrypt sign-in, role dashboards'],['Boats and permits','Owner-specific management and validation'],['Passenger manifest','Capacity and duplicate checks'],['Officer dashboard','Review and trip status'],['Safety monitoring','Simulated GPS, SOS, overdue alerts'],['Passenger portal','Confirmation and in-app notifications']];
features.forEach((v,i)=>{const x=70+(i%2)*575,y=190+Math.floor(i/2)*145;box(s,'Panel heading',x,y,540,44,v[0],22,teal,true);box(s,'Description',x,y+50,540,68,v[1],18,ink)});
s=slide('Three-tier architecture','Presentation, application and persistence have separate responsibilities.');
step(s,110,205,340,'Presentation\nThymeleaf + JS');
box(s,'Arrow',463,220,60,60,'→',29,teal,true);
step(s,530,205,340,'Application\nSpring MVC + REST');
box(s,'Arrow',880,220,60,60,'→',29,teal,true);
step(s,945,205,265,'Data\nJPA / H2 / MySQL');
panel(s,95,360,530,'Application services','Transactions enforce ownership, permits, capacity, alerts and input rules.');
panel(s,675,360,525,'Scheduled monitor','Checks active trip deadlines and inserts an overdue alert when required.');
s=slide('Six relational tables','Primary and foreign keys link the record of a trip to its people and safety alerts.');
step(s,70,205,275,'USERS');
box(s,'Relation',345,215,160,58,'owns 1:N →',16,teal,true);
step(s,515,205,275,'BOATS');
box(s,'Relation',790,215,150,58,'has 1:N →',16,teal,true);
step(s,945,205,265,'TRIP_PERMITS');
box(s,'Relations',70,317,1140,65,'TRIP_PERMITS  ── 1:N ──→  each of the three related tables below',20,teal,true);
step(s,70,420,350,'TRIP_PASSENGERS');
step(s,465,420,350,'ALERTS');
step(s,860,420,350,'NOTIFICATIONS');
box(s,'Detail',70,535,1140,85,'Users can be linked to passenger assignments, review permits, receive notifications and acknowledge or resolve alerts.',18,ink);
s=slide('Permit lifecycle','The service validates every transition; terminal permits cannot be reactivated.');
step(s,70,210,290,'PENDING');
box(s,'Arrow',360,220,110,65,'approve →',14,teal,true);
step(s,470,210,290,'APPROVED');
box(s,'Arrow',760,220,110,65,'activate →',14,teal,true);
step(s,870,210,340,'ACTIVE');
box(s,'Arrow',105,305,200,55,'↓ reject',18,teal,true);
box(s,'Deadline',470,305,385,55,'ACTIVE → OVERDUE at deadline',16,teal,true);
box(s,'Return',900,305,280,55,'↓ return',18,teal,true);
step(s,70,380,290,'REJECTED');
step(s,470,380,290,'OVERDUE');
box(s,'Arrow',760,390,110,65,'return →',14,teal,true);
step(s,870,380,340,'COMPLETED');
box(s,'Notes',70,535,1140,75,'A rejection requires a reason. Completion records actual return time. SOS creates an alert without changing permit status.',18,ink);
s=slide('Security and privacy','The application combines role-level routes with object-level checks.');
panel(s,70,205,540,'Access controls','Owners access their own boats and trips. Passengers access assigned trips. Officers review permits and alerts.');
panel(s,670,205,540,'Data handling','BCrypt passwords, CSRF tokens, server-side validation and DTO responses that omit sensitive account data.');
box(s,'Scope',70,480,1140,105,'Fictional demo data only. Production would require authorized integrations, HTTPS, access auditing and retention policies.',19,ink,true,'#E3F0F2');
s=slide('8 automated tests passed','Final Maven clean package, 23 December 2026, Java 21 targeting Java 17.');
box(s,'Count',70,205,370,150,'8 / 8',56,teal,true);
box(s,'Label',70,350,370,80,'0 failures, errors or skips',19,ink,true);
panel(s,480,195,710,'2 unit tests','Permit state machine and manifest capacity.');
panel(s,480,385,710,'6 integration tests','Role access, JPA, permit/manifest workflow, notifications, GPS, SOS, overdue deduplication and validation.');
box(s,'Qualification',70,580,1140,52,'Separate Selenium browser profile is provided but has not yet been verified.',16,muted);
s=slide('Agile and Git evidence','Eight real backlog issues and a local implementation history.');
panel(s,70,205,540,'Backlog and commits','PB-01 to PB-08 entered as GitHub issues. Local milestones cover F1 through F6, setup and tests.');
panel(s,670,205,540,'Quality gates','Each milestone compiled before local merge. GitHub Actions configuration is present.');
box(s,'Repository',70,465,1135,80,'github.com/hubailmn/SeaGuard  (private)',22,'#FFFFFF',true,dark);
box(s,'Qualification',70,560,1140,60,'Remote publication, pull request checks and independent reviews are still pending.',17,muted);
s=slide('Live demo and team handoff','Suggested speaking responsibilities, subject to team confirmation.');
const team=[['Assel','Login, RBAC and security'],['Ammar','Boat and permit request'],['Faisal','Manifest and passenger confirmation'],['Meshal','Officer review and dashboard'],['Mohammad','GPS, SOS, overdue alerts and tests']];
team.forEach((v,i)=>{box(s,'Name',70,195+i*72,275,58,v[0],19,teal,true);box(s,'Responsibility',350,195+i*72,850,58,v[1],19,ink)});
box(s,'Disclosure',70,570,1140,65,'Actual individual contributions and reviews require independent evidence. OpenAI ChatGPT assisted implementation, tests and documentation.',16,muted);

await fs.mkdir(dir,{recursive:true});
const pptx=await PresentationFile.exportPptx(deck);await pptx.save(path.join(dir,'candidate.pptx'));
for(const [i,sl] of deck.slides.items.entries()){const png=await deck.export({slide:sl,format:'png',scale:1});await fs.writeFile(path.join(dir,'slide-'+(i+1)+'.png'),new Uint8Array(await png.arrayBuffer()));}
