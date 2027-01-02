import {defs as D,box as B,add as A,px as X,ring as R,edges as E,star as S,grass as G,tree as Tr,T} from './models.js';
const H=Math.PI/2, TAU=Math.PI*2;
const sub=(g,f,x=0,y=0,z=0,s=1,r=0)=>{const q=new T.Group();f(q);q.position.set(x,y,z);q.scale.setScalar(s);q.rotation.y=r;g.add(q);return q};
const flat=(g,r,t,c,y=.15)=>A(g,R(r,t),c,0,y,0,m=>m.rotation.x=H);
const disc=(g,r,h,c,y=0,x=0,z=0)=>A(g,new T.CylinderGeometry(r,r,h,48),c,x,y,z);
const ball=(g,r,c,x,y,z)=>A(g,new T.SphereGeometry(r,40,28),c,x,y,z);
const arc=(r,t,a)=>new T.TorusGeometry(r,t,12,48,a);
const man=(g,c='v',h='#e9b78e',hair='dd')=>{B(g,h,0,2.35,0,.95,.95,.95);B(g,hair,0,2.78,-.03,1.02,.22,1.02);B(g,c,0,1.35,0,.95,1.1,.52);for(const s of[-1,1]){B(g,c,s*.66,1.45,0,.34,.85,.48);B(g,h,s*.66,.93,0,.33,.25,.46);B(g,'k',s*.24,.42,0,.43,.84,.48);B(g,'k',s*.2,2.38,.48,.13,.18,.05)}};
const hand=(g,c='v')=>{const q=new T.Group();B(q,c,0,.55,0,.95,1.3,.95);B(q,'#e9b78e',0,1.75,0,.9,1.2,.9);q.rotation.set(.35,0,-.35);q.position.y=.1;g.add(q)};
const heart=(g,c='r',d=.7,s=.36)=>X(g,['.rr.rr.','rrrrrrr','rwrrrrr','rrrrrrr','.rrrrr.','..rrr..','...r...'],{r:c,w:'#ffd9d6'},d,s);
const chest=(g,c='d')=>{B(g,c,0,.55,0,1.7,1.05,1.5);B(g,c,0,1.3,0,1.7,.5,1.5);B(g,'k',0,1.06,0,1.66,.06,1.46);B(g,'y',0,1.1,.78,.28,.42,.12)};
const key=(g,y=0,c='w')=>{B(g,'s',0,.25+y,0,2.1,.5,2.1,.12);B(g,c,0,.7+y,0,1.7,.55,1.7,.16)};
const totem=D.ghost, sword=D.sword;
const spawner=(g,c='sd')=>{for(const x of[-1,1])for(const z of[-1,1])B(g,c,x*.85,1,z*.85,.25,2,.25);for(const y of[.1,1.9])for(let i=-1;i<2;i++){B(g,c,i*.85,y,0,.2,.2,1.9);B(g,c,0,y,i*.85,1.9,.2,.2)}for(const s of[-1,1])for(const i of[-.3,.3]){B(g,c,i,1,s*.85,.1,1.8,.1);B(g,c,s*.85,1,i,.1,1.8,.1)}B(g,'gd',0,.95,0,.8,.8,.8)};
const chunk=(g,x,z,a,b)=>{B(g,a,x,.9,z,.95,.3,.95);B(g,b,x,.5,z,.95,.5,.95)};
const screen=(g,c='w')=>{B(g,'k',0,1.6,0,3,2,.25,.12);B(g,c,0,1.6,.12,2.75,1.75,.08,.06);B(g,'sd',0,.4,0,.35,.6,.25);B(g,'s',0,.1,0,1.3,.18,.8)};
const coin=(g,x,y,z)=>{disc(g,.75,.24,'y',y,x,z);disc(g,.5,.28,'#f2b632',y,x,z)};
const xp=(g,x,y,z,r)=>{ball(g,r,'#b6e35c',x,y,z);ball(g,r*.45,'#eaffb5',x-r*.3,y+r*.3,z+r*.7)};
const arrow=(g,c,x=0,y=0,z=0,rz=0,s=1)=>{const q=sub(g,q=>{B(q,c,0,0,0,.34,1.3,.34);const m=A(q,new T.ConeGeometry(.55,.8,4),c,0,1,0);m.rotation.y=.785},x,y,z,s);q.rotation.z=rz};
const crystal=(g,c,x,z,h,r,t=0)=>{const q=new T.Group();A(q,new T.CylinderGeometry(r,r*1.05,h,6),c,0,h/2,0);A(q,new T.ConeGeometry(r,r*1.5,6),c,0,h+r*.75,0);q.position.set(x,.2,z);q.rotation.z=t;g.add(q)};
const pin=(g,c='v',s=1)=>{const q=new T.Group();A(q,new T.ConeGeometry(.72,1.5,40),c,0,.85,0,m=>m.rotation.x=Math.PI);ball(q,.78,c,0,1.85,0);ball(q,.34,'w',0,1.95,.62);q.scale.setScalar(s);g.add(q)};
const digits=(g,rows,c,x,y,s)=>{const q=new T.Group();X(q,rows,{x:c},1.2,1);q.scale.setScalar(s);q.position.set(x,y,0);g.add(q)};
const house=g=>{B(g,'s',0,.75,0,2.2,1.5,1.9);B(g,'dd',0,.55,.97,.5,1.05,.08);B(g,'b',-.68,.9,.97,.42,.42,.06);B(g,'b',.68,.9,.97,.42,.42,.06);B(g,'r',0,1.62,0,2.6,.3,2.3);B(g,'r',0,1.92,0,2,.3,1.8);B(g,'r',0,2.22,0,1.3,.3,1.2)};
const cam=g=>{B(g,'k',0,1.5,0,2.1,1.35,1,.14);B(g,'v',0,1.95,.02,2.12,.2,1.02,.05);A(g,new T.CylinderGeometry(.56,.56,.5,40),'s',0,1.35,.65,m=>m.rotation.x=H);A(g,new T.CylinderGeometry(.4,.4,.1,40),'b',0,1.35,.9,m=>m.rotation.x=H);B(g,'s',.6,2.3,0,.5,.25,.5)};
const eye=(g,c='v')=>{ball(g,1.25,'w',0,1.4,0);ball(g,.72,c,0,1.4,.7);ball(g,.38,'k',0,1.4,1.1);ball(g,.12,'w',.18,1.62,1.42)};
const note=(g,c,x,y,z,s=1)=>sub(g,q=>{ball(q,.34,c,0,0,0);ball(q,.34,c,1,.15,0);B(q,c,.28,.85,0,.14,1.6,.14);B(q,c,1.28,1,0,.14,1.6,.14);B(q,c,.78,1.75,0,1.14,.3,.16).rotation.z=.14},x,y,z,s);
const page=(g,c='w')=>{B(g,c,0,1.55,0,2,2.7,.2,.06)};
const line=(g,y,w=1.3,c='sd',x=0)=>B(g,c,x,y,.13,w,.14,.06,.03);
const gear=D.client;
const bolt=g=>{const s=new T.Shape();[[.35,1.7],[-1,-.15],[-.1,-.15],[-.4,-1.7],[1,.35],[.1,.35]].forEach(([x,y],i)=>s[i?'lineTo':'moveTo'](x,y));A(g,new T.ExtrudeGeometry(s,{depth:.55,bevelEnabled:true,bevelSize:.07,bevelThickness:.07,bevelSegments:2}),'y',0,1.75,-.25)};
export const art={
 mark(g){for(const[y,c]of[[.9,'v'],[2,'vl']])for(const s of[-1,1]){const m=B(g,c,s*.62,y,0,1.75,.5,.8,.06);m.rotation.z=-s*.72}},
 finder:D.finder,render:g=>eye(g),cosmetic:D.star,donut:D.donut,combat:sword,client:gear,active:bolt,settings:gear,
 keybinds(g){sub(g,q=>key(q),-.0,0,0);B(g,'v',-.28,1,0,.2,.06,.95,.02);B(g,'v',.2,1,-.22,.2,.06,.75,.02).rotation.y=-.75;B(g,'v',.2,1,.25,.2,.06,.75,.02).rotation.y=.75},
 friends(g){sub(g,q=>man(q,'v'),-.75,0,.15,.85);sub(g,q=>man(q,'t','#c98f66','k'),.8,0,-.15,.85)},
 players(g){sub(g,q=>man(q,'v'),-.95,0,.1);sub(g,q=>man(q,'t','#c98f66','k'),.95,0,-.1)},
 world:D.world,
 configs(g){['v','y','t'].forEach((c,i)=>{B(g,c,[0,.12,-.06][i],.3+i*.62,0,2.4,.55,1.7,.08);B(g,'w',[.08,.2,.02][i],.3+i*.62,.06,2.36,.36,1.66,.03)})},
 waypoints:g=>{pin(g);flat(g,1,.09,'vl',.1)},
 hudlayout(g){screen(g);B(g,'v',-.85,2.1,.2,.8,.45,.08);B(g,'y',.85,1.15,.2,.8,.45,.08);B(g,'t',.85,2.1,.2,.8,.3,.08)},
 base_finder(g){house(g);edges(g)},
 stash_finder(g){sub(g,chest,-.75,0,.3,.8);sub(g,chest,.8,0,-.2,.8);sub(g,chest,0,1.25,0,.8)},
 trail_finder(g){for(let i=0;i<5;i++)chunk(g,-2+i,Math.round(Math.sin(i*1.1))*.95,'y','d');for(const[x,z]of[[-2,1],[-1,-.5],[0,-.3],[1,-1.3],[2,-.2]])G(g,x,.5,z*1.0+1.6,.9)},
 activated_spawners(g){spawner(g);for(const[x,y,z]of[[1.3,2.3,.5],[-1.2,2.6,.3],[.1,2.8,.9]])B(g,'o',x,y,z,.25,.25,.25)},
 new_chunks(g){for(let x=0;x<3;x++)for(let z=0;z<3;z++)chunk(g,x-1,z-1,(x+z)%2?'g':'gd','d');chunk(g,1,1,'v','vl');sub(g,q=>B(q,'v',0,0,0,.95,.8,.95),1,1.9,1,1)},
 debris_finder(g){B(g,'#7a5546',0,1,0,1.9,1.9,1.9);for(const[x,y,z]of[[-.4,1.4,.96],[.45,.6,.96]])A(g,R(.3,.08),'#b98a72',x,y,z);for(const[x,z]of[[.4,.3],[-.4,-.3]])A(g,R(.3,.08),'#b98a72',x,1.96,z,m=>m.rotation.x=H);E(g,0,1,0,2.35,'o')},
 seed_cracker(g){disc(g,.5,.8,'d',.4);B(g,'dd',0,.85,0,1.2,.2,1.2);A(g,new T.SphereGeometry(.55,24,20),'g',-.42,1.9,0,m=>m.scale.set(1,.5,.7));A(g,new T.SphereGeometry(.55,24,20),'gd',.45,2.15,0,m=>m.scale.set(1,.5,.7));B(g,'gd',0,1.4,0,.16,1.1,.16)},
 anchor_finder(g){B(g,'#3a2b52',0,.9,0,1.9,1.8,1.9);B(g,'y',0,1.84,0,1.1,.12,1.1);B(g,'v',0,1.9,0,.75,.1,.75);for(const x of[-.5,0,.5])B(g,'y',x,.9,.97,.25,.25,.06)},
 sound_detector(g){B(g,'d',-.4,1,0,1.7,1.7,1.7);B(g,'dd',-.4,1,.02,1.3,1.3,1.72);note(g,'v',1,1.9,.5,.8)},
 player_notifier(g){man(g);B(g,'r',1.25,2.6,.2,.3,1,.3);B(g,'r',1.25,1.75,.2,.3,.3,.3)},
 entity_scan(g){sub(g,D.pet,0,.1,0,.75,.2);flat(g,1.7,.07,'v',.08);flat(g,1.7,.07,'vl',1.1);flat(g,1.7,.07,'vl',2.1)},
 hidden_players(g){man(g,'s','s','sd');E(g,0,1.45,0,0,'v');for(const x of[-1,1])for(const z of[-.8,.8])B(g,'v',x,1.45,z,.08,2.9,.08);for(const y of[0,2.9]){for(const z of[-.8,.8])B(g,'v',0,y,z,2.05,.08,.08);for(const x of[-1,1])B(g,'v',x,y,0,.08,.08,1.65)}},
 vanish_watch(g){page(g);for(let i=0;i<4;i++){B(g,['v','t','s','y'][i],-.65,2.45-i*.6,.13,.32,.32,.1);line(g,2.45-i*.6,1,i==2?'#e9e7ef':'sd',.2)}},
 palette_scan(g){const c=['v','r','y','g','t','b','o','p','vl'];for(let i=0;i<9;i++)B(g,c[i],(i%3-1)*.85,.4+[.2,.5,0,.1,.7,.3,.4,0,.6][i]/2,((i/3|0)-1)*.85,.78,.8+[.2,.5,0,.1,.7,.3,.4,0,.6][i],.78)},
 light_scan(g){B(g,'dd',0,.9,0,.4,1.6,.4);B(g,'y',0,1.95,0,.46,.5,.46);ball(g,.3,'o',0,2.4,0);for(let i=0;i<8;i++){const a=i*TAU/8;B(g,'y',Math.cos(a)*1.25,2.1+Math.sin(a)*1.25,0,.4,.13,.13).rotation.z=a}},
 deep_leaks(g){B(g,'#5b5870',0,.8,0,2.4,1.5,2);B(g,'#77738c',0,1.65,0,2.4,.25,2);for(const[x,y]of[[-.6,.9],[.5,.6],[.75,1.2]])B(g,'b',x,y,1,.3,.3,.14);ball(g,.25,'b',-.6,.1,1.3);ball(g,.18,'b',.5,.05,1.4);for(const[x,h]of[[-.5,2.3],[.1,2.8],[.6,2.2]])ball(g,.14,'b',x,h,.3)},
 sky_fingerprint(g){ball(g,.9,'w',-.6,1.3,0);ball(g,1.1,'w',.4,1.5,-.1);ball(g,.75,'w',1.3,1.15,0);B(g,'w',.3,.85,0,2.6,.75,1.2,.3);[.35,.65,.95].forEach(r=>A(g,arc(r,.07,Math.PI),'v',.35,1.1,1.1))},
 simulation_ring(g){G(g,0,.75,0,1.1);flat(g,1.3,.09,'v',.15);flat(g,1.8,.09,'vl',.15);for(const a of[.5,2.6,4.7])B(g,'o',Math.cos(a)*1.8,.35,Math.sin(a)*1.8,.38,.38,.38)},
 owed_growth(g){B(g,'dd',0,.3,0,2.6,.5,2.6);for(let i=0;i<9;i++){const h=[.5,.9,1.3,.7,1.5,1,1.1,.6,1.7][i];B(g,'gd',(i%3-1)*.8,.5+h/2,((i/3|0)-1)*.8,.2,h,.2);B(g,'y',(i%3-1)*.8,.6+h,((i/3|0)-1)*.8,.32,.45,.32)}},
 base_finder_2(g){house(g)},amethyst_finder(g){crystal(g,'v',0,0,1.7,.42);crystal(g,'vl',.75,.2,1,.32,-.35);crystal(g,'vl',-.75,.1,1.1,.32,.35)},
 storage_esp(g){chest(g);E(g,0,.8,0,2.1,'v')},
 block_esp(g){B(g,'s',0,1,0,1.7,1.7,1.7);for(const[x,y]of[[-.4,1.4],[.4,.7],[.5,1.5]])B(g,'t',x,y,.83,.36,.36,.1);B(g,'t',.3,1.83,.2,.4,.1,.4);E(g,0,1,0,2.1,'t')},
 entity_esp(g){sub(g,D.pet,0,.15,0,.78);for(const x of[-.95,.95])for(const z of[-1.5,1.5])B(g,'v',x,1.05,z,.08,2.1,.08);for(const y of[0,2.1]){for(const z of[-1.5,1.5])B(g,'v',0,y,z,1.95,.08,.08);for(const x of[-.95,.95])B(g,'v',x,y,0,.08,.08,3.05)}},
 item_esp(g){A(g,new T.OctahedronGeometry(1,0),'#7fe0dc',0,1.5,0,m=>m.scale.y=1.15);flat(g,.9,.08,'v',.1);flat(g,1.3,.06,'vl',.1)},
 hole_esp(g){for(let x=-1;x<2;x++)for(let z=-1;z<2;z++)if(x||z)B(g,(x+z)%2?'#4a3c6b':'#5b4c80',x*.9,.6,z*.9,.88,1.2,.88);B(g,'g',0,.1,0,.88,.2,.88);E(g,0,.75,0,.95,'g')},
 search(g){for(let i=0;i<4;i++)B(g,['s','d','g','sd'][i],(i%2-.5)*1,.45,((i/2|0)-.5)*1-.5,.95,.9,.95);sub(g,D.finder,.2,.3,1,.8)},
 esp_style(g){E(g,-.5,1,0,1.5,'v',.1);E(g,.5,1.6,-.3,1.5,'t',.1)},
 xray(g){const c=['b','y','r','g'];for(let i=0;i<8;i++)B(g,i%3==0?'s':c[i%4],(i&1?.55:-.55),(i&2?1.6:.5),(i&4?.55:-.55),.5,.5,.5);E(g,0,1.05,0,2.1,'sd',.07)},
 fullbright(g){ball(g,1.05,'y',0,1.8,0);for(let i=0;i<10;i++){const a=i*TAU/10;B(g,'o',Math.cos(a)*1.55,1.8+Math.sin(a)*1.55,0,.5,.22,.22).rotation.z=a}},
 no_render(g){ball(g,.55,'s',-.6,1.3,0);ball(g,.7,'s',.1,1.5,0);ball(g,.5,'s',.75,1.25,0);A(g,R(1.5,.17),'r',0,1.45,.3);B(g,'r',0,1.45,.35,2.9,.32,.25).rotation.z=-.78},
 freecam:cam,
 free_look(g){man(g);A(g,arc(1.35,.1,4.2),'v',0,2.3,0,m=>m.rotation.set(H,0,.4));A(g,new T.ConeGeometry(.28,.5,20),'v',1.25,2.3,.55,m=>m.rotation.set(H*1.1,0,.2))},
 radar(g){disc(g,1.7,.25,'w',.2);flat(g,1.7,.12,'v',.3);flat(g,1.05,.04,'vl',.34);flat(g,.5,.04,'vl',.34);B(g,'v',.55,.36,-.5,1.5,.06,.1).rotation.y=.75;ball(g,.17,'r',.7,.45,.5);ball(g,.17,'g',-.8,.45,-.2);ball(g,.17,'y',-.2,.45,1)},
 module_list(g){[2.4,2,1.6,1.1].forEach((w,i)=>B(g,['v','vl','t','y'][i],1.2-w/2,2.5-i*.62,0,w,.45,.45,.1))},
 target_hud(g){man(g);B(g,'w',0,3.35,0,2.4,.42,.2,.08);B(g,'g',-.3,3.35,.1,1.6,.22,.08)},
 logout_spots(g){man(g,'#e3e0ee','#e3e0ee','#d6d2e6');B(g,'r',1.1,.9,.6,.9,.28,.28).rotation.z=.78;B(g,'r',1.1,.9,.6,.9,.28,.28).rotation.z=-.78},
 trajectories(g){for(let i=0;i<9;i++){const t=i/8,x=-1.8+t*3.6;ball(g,.1+.05*t,i<8?'vl':'t',x,.5+2.2*(1-(t*2-1)**2),0)}ball(g,.42,'t',1.8,.5,0);flat(g,.01,.01,'w',.1);A(g,R(.7,.07),'r',1.8,.1,0,m=>m.rotation.x=H)},
 hand_view(g){hand(g)},'3d_hand':g=>{hand(g,'t');sub(g,sword,.9,1.6,.5,.45)},
 motion_blur(g){[.35,.55,.75].forEach((w,i)=>B(g,['#eeecf5','s','vl'][i],-1.5+i*.55,1.2,0,.45,1.1+i*.2,1.1+i*.2));B(g,'v',.65,1.2,0,1.6,1.7,1.7)},
 crosshair:D.cross,
 hit_colour(g){sub(g,q=>{B(q,'r',0,.95,0,1.1,1,1.7);B(q,'r',0,1.65,1,1.2,1.05,1);for(const s of[-1,1]){B(q,'k',s*.3,1.8,1.51,.18,.2,.05);for(const z of[-.55,.55])B(q,'#d4544b',s*.33,.25,z,.3,.5,.3)}B(q,'#ffb9b3',0,1.45,1.55,.6,.35,.2)})},
 time_changer:D.time,block_outline:D.outline,
 colour_grading(g){for(const[a,c]of[[H,'r'],[H+TAU/3,'g'],[H+2*TAU/3,'b']])A(g,new T.CylinderGeometry(.85,.85,.3,48),c,Math.cos(a)*.62,1.5+Math.sin(a)*.62,(a-H)*.12,m=>m.rotation.x=H)},
 hand_aura(g){hand(g);for(const[x,y,z,r]of[[1.1,2.2,.5,.2],[-.9,2,.6,.16],[.9,1.1,.9,.14],[-.6,2.9,0,.2],[1.3,3,0,.13]])ball(g,r,'vl',x,y,z);A(g,R(1.2,.07),'v',.3,1.7,0,m=>m.rotation.set(1.2,.3,0))},
 atmosphere:D.sky,
 zoom(g){for(const[r,x,c]of[[.55,-.95,'vd'],[.7,-.1,'v'],[.88,.85,'vl']])A(g,new T.CylinderGeometry(r,r,.95,40),c,x,1.5,0,m=>m.rotation.z=H);A(g,new T.CylinderGeometry(.74,.74,.06,40),'b',1.34,1.5,0,m=>m.rotation.z=H);B(g,'dd',-.2,.5,0,.2,1.2,.2)},
 custom_fov(g){eye(g,'t');B(g,'v',-1.35,1.4,.5,.12,.12,2.2).rotation.y=-.6;B(g,'v',1.35,1.4,.5,.12,.12,2.2).rotation.y=.6},
 swing_animation(g){sub(g,sword,.1,0,0,.8);A(g,arc(1.9,.09,1.7),'v',-.4,.6,.4,m=>m.rotation.z=.1)},
 hit_particles(g){B(g,'r',0,1.3,0,.9,.9,.9);for(let i=0;i<12;i++){const a=i*TAU/12,r=1.25+(i%3)*.25;B(g,['y','o','r'][i%3],Math.cos(a)*r,1.3+Math.sin(a)*r,(i%4-1.5)*.35,.26,.26,.26).rotation.set(a,a,0)}},
 jump_circles:D.jump,
 low_health_warning(g){heart(g)},
 custom_glint(g){sub(g,sword,0,.1,0,.85);for(const[x,y,s]of[[-1,2.4,.45],[1.3,1,.35],[.2,3.2,.3]])A(g,S(s,s*.35,4,.1),'v',x,y,.5)},
 orbs(g){ball(g,.6,'v',-.3,1.5,.2);ball(g,.4,'t',1,2.3,-.2);ball(g,.34,'y',-1.1,2.5,0);ball(g,.28,'p',1,1,.6);A(g,R(1.55,.05),'vl',0,1.6,0,m=>m.rotation.set(1.2,.35,0))},
 totem_spirit(g){totem(g);ball(g,.2,'g',-1.2,2.5,.2);ball(g,.14,'g',1.2,2.8,0);ball(g,.16,'y',1.3,1.9,.3)},
 pet:D.pet,dig_burst:D.dig,
 footprints:g=>{for(let i=0;i<5;i++)B(g,['#e6e2ff','#d5cfff','vl','#8d80f5','v'][i],i%2?.4:-.4,.12,-1.8+i*.9,.5,.22,.72,.1)},
 landing_ring(g){[.7,1.25,1.8].forEach((r,i)=>flat(g,r,.12,['v','vl','#e0dbff'][i],.12));arrow(g,'t',0,2.6,0,Math.PI)},
 blade_trail(g){sub(g,sword,.3,.1,0,.8);for(const[r,c]of[[1.7,'v'],[2,'vl'],[2.3,'#e0dbff']])A(g,arc(r,.07,1.5),c,-.6,.5,-.2,m=>m.rotation.z=.25)},
 damage_numbers(g){digits(g,['xxx','..x','..x','.x.','.x.'],'r',-.75,0+.8,.42);digits(g,['xxx','x..','xxx','..x','xxx'],'o',.95,1.1,.34)},
 kill_effect(g){B(g,'w',0,1.5,0,1.5,1.3,1.4,.14);B(g,'w',0,.75,.1,.95,.4,1.1);for(const s of[-1,1])B(g,'k',s*.38,1.5,.7,.4,.4,.1);B(g,'k',0,1.13,.7,.16,.2,.1);for(let i=0;i<8;i++){const a=i*TAU/8+.2;B(g,i%2?'v':'r',Math.cos(a)*1.55,1.5+Math.sin(a)*1.4,0,.22,.22,.22)}},
 loot_sparkle:D.chest,
 pay_pop(g){coin(g,0,.25,0);coin(g,.1,.55,.05);coin(g,-.05,.85,0);A(g,new T.CylinderGeometry(.8,.8,.24,48),'y',0,2.1,0,m=>m.rotation.x=H);digits(g,['.x.','xxx','x..','xxx','..x','xxx','.x.'],'#b97f00',0,1.72,.11)},
 find_pulse:D.pulse,
 region_map(g){const c=['g','y','b','p','v','t','o','vl','gd'];for(let i=0;i<9;i++)B(g,c[i],(i%3-1)*1,.15+(i==4?.15:0),((i/3|0)-1)*1,.95,.3,.95);sub(g,q=>pin(q,'r'),0,.45,0,.7)},
 base_esp(g){house(g);E(g,0,1.2,0,2.9,'r',.08)},
 farm_fps_optimizer(g){B(g,'dd',0,.3,0,2.4,.5,2);for(let i=0;i<6;i++){B(g,'gd',(i%3-1)*.75,.95,((i/3|0)-.5)*.9,.2,.9,.2);B(g,'y',(i%3-1)*.75,1.45,((i/3|0)-.5)*.9,.34,.5,.34)}sub(g,bolt,.9,1.7,.9,.5)},
 profit_tracker(g){[.6,1.1,1.6,2.3].forEach((h,i)=>B(g,['vl','vl','v','g'][i],-1.2+i*.8,h/2+.1,0,.62,h,.62));arrow(g,'gd',1.2,2.9,0,0,.6);B(g,'s',0,.05,0,3.4,.1,1)},
 shard_watch(g){crystal(g,'v',0,0,1.5,.5);crystal(g,'vl',.85,.3,.8,.3,-.3);sub(g,q=>eye(q),-.9,.3,.9,.45)},
 donut_wheel(g){const c=['v','y','t','p','r','b'];for(let i=0;i<6;i++){const a=i*TAU/6;A(g,new T.TorusGeometry(1.25,.36,16,24,TAU/6-.12),c[i],0,1.6,0,m=>m.rotation.z=a)}ball(g,.4,'w',0,1.6,0)},
 rtp_loop(g){ball(g,.75,'t',0,1.4,0);for(const a of[.3,Math.PI+.3]){A(g,arc(1.45,.13,2.3),'v',0,1.4,0,m=>m.rotation.z=a);A(g,new T.ConeGeometry(.36,.6,24),'v',Math.cos(a+2.45)*1.45,1.4+Math.sin(a+2.45)*1.45,0,m=>m.rotation.z=a+2.45)}},
 macro(g){B(g,'k',0,1.4,0,2.9,1.9,.3,.12);B(g,'v',-.8,1.75,.2,.3,.3,.1);B(g,'v',-.55,1.5,.2,.3,.3,.1);B(g,'v',-.8,1.25,.2,.3,.3,.1);B(g,'w',.35,1.1,.2,1,.2,.1)},
 void_rescue(g){B(g,'#3a2b52',0,.1,0,2.7,.2,2.7);B(g,'k',0,.22,0,1.9,.1,1.9);sub(g,q=>man(q),0,1,0,.65);arrow(g,'g',1.3,1.3,.4,0,.8)},
 kill_aura(g){sub(g,sword,0,.1,0,.8);flat(g,1.5,.1,'r',.2);flat(g,1.9,.06,'#ffc0ba',.2)},
 auto_totem(g){totem(g);A(g,arc(1.5,.1,2.4),'v',0,1.4,0,m=>m.rotation.z=-1.2);A(g,new T.ConeGeometry(.3,.5,20),'v',.45,2.83,0,m=>m.rotation.z=1.3)},
 attack_cooldown(g){sub(g,sword,-.1,.55,0,.72);B(g,'s',0,.25,.3,2.8,.36,.4,.12);B(g,'v',-.45,.25,.34,1.9,.38,.42,.12)},
 hit_reach(g){B(g,'y',0,.9,0,3.4,.9,.3);for(let i=0;i<8;i++)B(g,'k',-1.45+i*.415,i%2?1.2:1.12,.16,.07,i%2?.25:.42,.05);sub(g,sword,0,1.35,-.2,.5)},
 totem_counter(g){sub(g,totem,-.5,0,0,.95);digits(g,['xx.','..x','xxx','x..','xxx'].map((r,i)=>['xxx','..x','xxx','x..','xxx'][i]),'v',1.15,.5,.32)},
 clickgui(g){B(g,'w',-.55,1.55,0,1.1,2.9,.2,.08);B(g,'s',.7,1.55,-.05,1.5,2.9,.1,.06);for(let i=0;i<5;i++){line(g,2.5-i*.45,.6,i%2?'sd':'v',-.6)}ball(g,.36,'y',.7,1.7,.2)},
 hud(g){art.hudlayout(g)},
 relog(g){B(g,'dd',0,1.5,0,1.6,2.9,.25);B(g,'d',0,1.5,.08,1.3,2.6,.2);ball(g,.12,'y',.42,1.4,.25);arrow(g,'v',1.45,1,.7,H,.7)},
 find_log(g){page(g);B(g,'d',0,2.95,0,1.1,.35,.35);for(let i=0;i<4;i++){B(g,['v','t','y','r'][i],-.62,2.35-i*.55,.13,.24,.24,.1);line(g,2.35-i*.55,.95,'sd',.2)}},
 frame_budget(g){A(g,arc(1.5,.26,Math.PI*.6),'g',0,.9,0,m=>m.rotation.z=Math.PI*.4);A(g,arc(1.5,.26,Math.PI*.25),'y',0,.9,0,m=>m.rotation.z=Math.PI*.15);A(g,arc(1.5,.26,Math.PI*.15),'r',0,.9,0);B(g,'k',-.4,1.35,.1,.14,1.3,.14).rotation.z=.7;ball(g,.24,'k',0,.9,.1)},
 vantage_online(g){ball(g,1.25,'b',0,1.5,0);for(const[x,y,z,s]of[[-.6,1.9,.95,.5],[.5,1.4,1.1,.55],[.1,2.5,.6,.5],[-.5,.9,.95,.4]])B(g,'g',x,y,z,s*1.4,s,.25,.1);flat(g,1.8,.07,'v',1.5)},
 fast_xp(g){A(g,new T.SphereGeometry(.95,40,28),'#b6e35c',0,1,0);A(g,new T.CylinderGeometry(.34,.4,.8,32),'#e4f7bd',0,2.1,0);B(g,'d',0,2.6,0,.55,.35,.55);xp(g,1.3,2.2,.2,.26);xp(g,-1.2,2.5,.2,.2);xp(g,1.35,1.2,.5,.17)},
 streamer_mode(g){man(g);B(g,'k',0,2.38,.5,1.15,.34,.1)},
 panic_key(g){B(g,'y',0,.3,0,2.3,.6,2.3,.1);disc(g,.95,.3,'s',.7);A(g,new T.SphereGeometry(.85,40,20,0,TAU,0,H),'r',0,.82,0)},
 service_demo(g){for(let x=0;x<3;x++)for(let z=0;z<3;z++)chunk(g,x-1,z-1,(x*z)%3==1?'t':'s','sd')},
};
function edges(g){E(g,0,1.2,0,2.9,'v',.08)}
