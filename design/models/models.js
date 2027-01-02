import * as T from "three";export {T};
import {RoundedBoxGeometry} from './node_modules/three/examples/jsm/geometries/RoundedBoxGeometry.js';
const M=(c,o)=>new T.MeshStandardMaterial({color:c,roughness:.95,metalness:0,...o});
const P={w:'#ffffff',v:'#6a5cf0',vl:'#b9b1ff',vd:'#3d329f',g:'#a9d98f',gd:'#74b46a',d:'#c99a6b',dd:'#9a6d45',s:'#d9d6e2',sd:'#aaa5ba',y:'#ffd15c',o:'#ff9a56',r:'#f2695f',b:'#8fcbf5',k:'#2a2740',p:'#ffb3c7',t:'#5cc9b8'};
export const box=(g,c,x,y,z,w=1,h=1,d=1,r=.06)=>{const m=new T.Mesh(new RoundedBoxGeometry(w,h,d,2,Math.min(r,w/2.01,h/2.01,d/2.01)),M(P[c]||c));m.position.set(x,y,z);m.castShadow=m.receiveShadow=true;g.add(m);return m};
export const add=(g,geo,c,x=0,y=0,z=0,f)=>{const m=new T.Mesh(geo,M(P[c]||c));m.position.set(x,y,z);m.castShadow=m.receiveShadow=true;f&&f(m);g.add(m);return m};
// extruded paper cut-outs from pixel maps
export const px=(g,rows,key,d=.9,s=1)=>{const H=rows.length,W=rows[0].length;rows.forEach((r,j)=>[...r].forEach((c,i)=>{if(key[c])box(g,key[c],(i-W/2+.5)*s,(H-j-.5)*s,0,s,s,d,.03)}))};
export const ring=(r,t)=>new T.TorusGeometry(r,t,12,64);
export const edges=(g,x,y,z,s,c='v',t=.07)=>{const h=s/2;for(const a of[-h,h])for(const b of[-h,h]){box(g,c,x,y+a,z+b,s+t,t,t,.02);box(g,c,x+a,y,z+b,t,s+t,t,.02);box(g,c,x+a,y+b,z,t,t,s+t,.02)}};
export const star=(r1,r2,n=5,d=.5)=>{const s=new T.Shape();for(let i=0;i<n*2;i++){const a=Math.PI/2+i*Math.PI/n,r=i%2?r2:r1;s[i?'lineTo':'moveTo'](Math.cos(a)*r,Math.sin(a)*r)}return new T.ExtrudeGeometry(s,{depth:d,bevelEnabled:true,bevelSize:.06,bevelThickness:.06,bevelSegments:2})};
export const grass=(g,x,y,z,s=1)=>{box(g,'d',x,y-.14*s,z,s,.72*s,s);box(g,'g',x,y+.36*s,z,s,.28*s,s)};
export const tree=(g,x,y,z,s=1)=>{box(g,'dd',x,y+.4*s,z,.35*s,.9*s,.35*s);box(g,'gd',x,y+1.1*s,z,1.7*s,.5*s,1.7*s);box(g,'g',x,y+1.55*s,z,1.25*s,.45*s,1.25*s);box(g,'gd',x,y+1.95*s,z,.75*s,.4*s,.75*s)};
export const defs={
 time(g){add(g,new T.CylinderGeometry(1.5,1.5,.5,48),'w',0,1.5,0,m=>m.rotation.x=Math.PI/2);add(g,ring(1.5,.17),'y',0,1.5,.1);box(g,'k',0,1.95,.32,.14,.95,.1);box(g,'k',.35,1.5,.32,.8,.14,.1);},
 outline(g){grass(g,0,1,0,1.7);edges(g,0,1,0,2.15)},
 sky(g){add(g,new T.SphereGeometry(1.2,48,32),'vl',0,1.5,0);add(g,ring(1.75,.1),'v',0,1.5,0,m=>m.rotation.set(1.25,.25,0));add(g,star(.35,.15,5,.1),'y',1.5,2.7,0);add(g,star(.22,.1,5,.1),'y',-1.5,2.6,.3)},
 dig(g){box(g,'s',0,.8,0,1.6,1.6,1.6);box(g,'b',.45,1.1,.8,.45,.45,.1);box(g,'b',-.35,.6,.8,.35,.35,.1);[[1.2,1.8,.4,.4,'b'],[.9,2.4,0,.3,'s'],[-.9,2.2,.5,.35,'s'],[-1.3,1.5,.3,.25,'b'],[.1,2.5,.6,.25,'b']].forEach(([x,y,z,s,c])=>box(g,c,x,y,z,s,s,s).rotation.set(.5,.6,.3))},
 chest(g){box(g,'d',0,.6,0,2.2,1.2,1.5);box(g,'dd',0,1.22,0,2.1,.1,1.4);const l=box(g,'d',0,1.75,-.6,2.2,.6,1.5);l.rotation.x=-.75;box(g,'y',0,1.05,.8,.3,.45,.15);add(g,star(.45,.18,4,.1),'y',0,2.5,.5);add(g,star(.25,.1,4,.1),'y',.9,2.1,.7)},
 pulse(g){[.5,1.1,1.7].forEach((r,i)=>add(g,ring(r,.11),['v','vl','w'][i],0,.15+i*.02,0,m=>m.rotation.x=Math.PI/2));add(g,new T.ConeGeometry(.4,.9,32),'v',0,.9,0,m=>m.rotation.x=Math.PI);add(g,new T.SphereGeometry(.42,32,24),'v',0,1.5,0)},
 sword(g){px(g,['........vv','.......vbv','......vbv.','.....vbv..','.k..vbv...','.kkvbv....','..kkv.....','..dkkk....','.d..kk....','d.........'],{v:'vl',b:'w',k:'vd',d:'d'},.34,.33)},
 pet(g){box(g,'o',0,.95,0,1.1,1,1.7);box(g,'o',0,1.65,1,1.2,1.05,1);box(g,'w',0,1.42,1.6,.55,.4,.4);box(g,'k',0,1.55,1.82,.2,.16,.08);for(const s of[-1,1]){box(g,'k',s*.35,1.85,1.51,.16,.2,.05);box(g,'o',s*.42,2.32,1,.3,.4,.2);box(g,'k',s*.33,.25,.55,.3,.5,.3);box(g,'k',s*.33,.25,-.55,.3,.5,.3)}box(g,'o',0,1.1,-1.3,.5,.5,1);box(g,'w',0,1.1,-1.9,.5,.5,.4)},
 ghost(g){box(g,'y',0,2.1,0,1.1,1,.8);box(g,'y',0,1.15,0,.9,1.1,.6);box(g,'g',-.22,2.15,.41,.2,.2,.06);box(g,'g',.22,2.15,.41,.2,.2,.06);box(g,'o',-.75,1.35,0,.6,.35,.4);box(g,'o',.75,1.35,0,.6,.35,.4);box(g,'o',0,.4,0,.7,.5,.5)},
 steps(g){[[-.55,-1],[.45,-.1],[-.55,.8]].forEach(([x,z],i)=>{box(g,['vl','vl','v'][i],x,.1,z,.55,.2,.8,.1)});},
 jump(g){add(g,ring(1.5,.14),'v',0,.15,0,m=>m.rotation.x=Math.PI/2);add(g,ring(1,.08),'vl',0,.15,0,m=>m.rotation.x=Math.PI/2);box(g,'t',0,1.7,0,.9,.9,.9)},
 cross(g){add(g,ring(1.2,.13),'w',0,1.5,0);for(const[x,y,w,h]of[[0,.85,.18,.8],[0,-.85,.18,.8],[.85,0,.8,.18],[-.85,0,.8,.18]])box(g,'r',x,1.5+y,0,w,h,.25)},
 finder(g){add(g,ring(1,.2),'v',-.2,1.9,0);add(g,new T.CylinderGeometry(.95,.95,.08,40),'b',-.2,1.9,0,m=>m.rotation.x=Math.PI/2);box(g,'vd',.95,.75,0,.4,1.4,.4,.12).rotation.z=.78},
 render(g){add(g,new T.SphereGeometry(1.3,48,32),'w',0,1.4,0);add(g,new T.SphereGeometry(.75,40,24),'v',.0,1.4,.72);add(g,new T.SphereGeometry(.4,32,24),'k',0,1.4,1.15)},
 star(g){add(g,star(1.7,.75),'y',0,1.5,-.2)},
 donut(g){add(g,ring(1.05,.55),'d',0,1.5,0);add(g,ring(1.05,.5),'p',0,1.5,.14);for(let i=0;i<9;i++){const a=i*.698;box(g,['w','v','y'][i%3],Math.cos(a)*1.05,1.5+Math.sin(a)*1.05,.63,.1,.3,.08,.04).rotation.z=a*2}},
 client(g){add(g,new T.CylinderGeometry(1.1,1.1,.5,40),'t',0,1.5,0,m=>m.rotation.x=Math.PI/2);for(let i=0;i<8;i++){const a=i*Math.PI/4;box(g,'t',Math.cos(a)*1.2,1.5+Math.sin(a)*1.2,0,.5,.5,.5).rotation.z=a}add(g,new T.CylinderGeometry(.45,.45,.54,32),'w',0,1.5,0,m=>m.rotation.x=Math.PI/2)},
 active(g){px(g,['..vvv','.vvv.','vvv..','vvvvv','..vv.','.vv..','.v...'],{v:'r'},.5,.42)},
 world(g){const n=9,h=(x,z)=>Math.round(1.3*Math.sin(x*.55+.4)+1.2*Math.cos(z*.6)+ (x+z<5?1:0));for(let x=0;x<n;x++)for(let z=0;z<n;z++){const y=h(x,z)*.5,X=x-n/2+.5,Z=z-n/2+.5;const wat=y<=-.5;box(g,wat?'b':((x*7+z*3)%4?'g':'gd'),X,wat?-.35:y,Z,1,.5,1,.02);box(g,'d',X,y-.5+(wat?-.1:0),Z,1,.5,1,.02)}
  for(let i=0;i<3;i++)box(g,['s','sd','s'][i],0,-2-i*.55,0,n,.5,n,.03);tree(g,-2.5,.9,-2.5,1.1);tree(g,2.5,0.3,-3,.9);tree(g,-3,.3,1.5,.8);edges(g,2,-2.9,4.2,1.1,'v',.12);edges(g,-1.5,-2.5,4.2,1.1,'v',.12);
  for(const[x,y,z]of[[-2,5.4,1],[3,5,-2]]){box(g,'w',x,y,z,2.4,.45,1.3);box(g,'w',x+.2,y+.35,z,1.3,.4,.9)}},
 book(g){/* popup cosmetic scene */
  box(g,'#f5d9cf',-2.6,.1,0,5,.2,5.6,.04);box(g,'#fff',2.6,.1,0,5,.2,5.6,.04);box(g,'#eee',0,.05,0,.4,.1,5.6,.04)}
};
export function shot(name,w,h,{yaw=-.6,pitch=.42,view=4.2,cy=1.35,shadow=.16,shift=0,extra}={}){
 const r=new T.WebGLRenderer({alpha:true,antialias:true,preserveDrawingBuffer:true});r.setSize(w*2,h*2);r.shadowMap.enabled=true;r.shadowMap.type=T.PCFSoftShadowMap;r.toneMapping=T.NoToneMapping;
 const s=new T.Scene(),g=new T.Group();(extra||defs[name])(g,{box,add,px,ring,star,edges,grass,tree,T,defs});s.add(g);
 const c=new T.OrthographicCamera(-view*w/h*(.5-shift),view*w/h*(.5+shift),view/2,-view/2,.1,100);const d=30;c.position.set(Math.sin(-yaw)*Math.cos(pitch)*d,cy+Math.sin(pitch)*d,Math.cos(yaw)*Math.cos(pitch)*d);c.lookAt(0,cy,0);
 s.add(new T.HemisphereLight('#ffffff','#d8d2ee',2.1));const l=new T.DirectionalLight('#fff6e8',1.9);l.position.set(-6,22,9);l.castShadow=true;l.shadow.mapSize.set(2048,2048);l.shadow.radius=5;const k=view;Object.assign(l.shadow.camera,{left:-k,right:k,top:k,bottom:-k,near:.1,far:60});l.shadow.bias=-.0006;l.shadow.normalBias=.03;s.add(l);
 const bb=new T.Box3().setFromObject(g);const f=new T.Mesh(new T.PlaneGeometry(60,60),new T.ShadowMaterial({color:'#2a2455',opacity:shadow}));f.rotation.x=-Math.PI/2;f.position.y=bb.min.y-.01;f.receiveShadow=true;s.add(f);
 r.render(s,c);const u=r.domElement.toDataURL();r.dispose();r.forceContextLoss();return u}
