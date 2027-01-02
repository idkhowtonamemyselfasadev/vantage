const {chromium}=require('playwright'),http=require('http'),fs=require('fs'),path=require('path'),sharp=require('sharp');const out=process.argv[2];
const s=http.createServer((q,r)=>{try{const p=path.join(__dirname,q.url.split('?')[0]);r.setHeader('content-type',{'.js':'text/javascript','.html':'text/html'}[path.extname(p)]||'x/y');r.end(fs.readFileSync(p))}catch{r.statusCode=404;r.end()}}).listen(8124);
(async()=>{const b=await chromium.launch({args:['--use-gl=swiftshader','--enable-webgl','--ignore-gpu-blocklist']});const p=await b.newPage();await p.goto('http://localhost:8124/artsheet.html?bake');await p.waitForFunction('window.done');
const names=await p.evaluate(()=>window.names);let t=0;for(const n of names){const u=await p.evaluate(n=>window.make(n,1024,.2),n);const {data}=await sharp(Buffer.from(u.split(',')[1],'base64')).resize(512,512).ensureAlpha().raw().toBuffer({resolveWithObject:true});
 // a long shadow fades out before it meets the right edge of the picture
 for(let y=0;y<512;y++)for(let x=430;x<512;x++){const i=(y*512+x)*4+3;if(data[i]<64)data[i]=Math.round(data[i]*(511-x)/81)}
 const buf=await sharp(data,{raw:{width:512,height:512,channels:4}}).png({palette:true,quality:90,effort:8,dither:.6}).toBuffer();fs.writeFileSync(path.join(out,n+'.png'),buf);t+=buf.length}
console.log(names.length,t);await b.close();s.close()})()
