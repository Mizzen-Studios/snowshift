const {chromium}=require('playwright'),a=require('node:assert/strict');
(async()=>{const b=await chromium.launch({executablePath:'/opt/handoff-chromium-1208/chrome',args:['--no-sandbox']});try{
const p=await b.newPage({viewport:{width:412,height:824}}),errors=[];p.on('pageerror',e=>errors.push(e.message));
await p.addInitScript(()=>window.requestAnimationFrame=()=>{});
await p.goto('file://'+require('path').resolve(__dirname,'../docs/index.html'));await p.getByText('Ride with taps').click();
console.log(await p.evaluate(()=>{
const assert=(ok,msg)=>{if(!ok)throw Error(msg)};
assert(course.filter(o=>o.kind==='obstacle').length>=3,'course preview');
for(const z of [0,10,50,120,239]){const p=project(z,1),edge=project(z,2.3);assert(Math.abs((p.X-195)/(edge.X-195)-1/2.3)<1e-8,'lane anchored');assert(Math.abs((p.Y-260)/330-p.scale)<1e-8,'consistent scale')}
assert(project(240).scale<.08,'far visibility');assert(speedAt(120)>speedAt(0)&&speedAt(10000)===34,'progression cap');
const encounter=(kind,lane=-1)=>{course=[{z:.01,kind,lane},{z:200,kind:'obstacle',lane:1}];step(.01)};
start(false);encounter('boots');assert(boostUntil>t&&points===50,'boots');step(.1);assert(pace>23,'boost speed');t=boostUntil+.01;step(.01);assert(pace<23,'boost expiry');
start(false);encounter('shield');assert(shield,'shield pickup');encounter('obstacle');assert(!shield&&hp===3,'shield consumed');encounter('obstacle');assert(hp===2,'hit');
start(false);encounter('ramp');step(.4);assert(jumpHeight()>.5&&jumpDuration===1.65,'ramp jump');encounter('obstacle',0);assert(hp===3&&hits===1,'rail cleared');
start(false);encounter('gem');assert(points===250,'gem');start(false);encounter('boots',1);assert(boostUntil===0,'missed bonus');encounter('obstacle',0);assert(hp===2,'grounded rail hit');
state='paused';const snapshot=[t,distance,course[0].z,boostUntil];step(1);assert(JSON.stringify(snapshot)===JSON.stringify([t,distance,course[0].z,boostUntil]),'pause freezes all');
start(false);for(let i=0;i<3;i++)encounter('obstacle');assert(state==='end','game over');start(false);assert(hp===3&&points===0&&!shield&&boostUntil===0,'restart reset');
start(false);let total=0;for(let i=0;i<18000;i++){hp=999;step(1/60);total++;assert(course.length<20,'bounded course');assert(course.filter(o=>o.kind==='obstacle'&&o.z>0).length>=3,'continuous preview')}
return 'PASS projection, preview, progression, all bonuses, collision, pause, restart, 5 minute simulation ('+total+' frames)';}));
await p.evaluate(()=>{start(false);course=[{z:6,kind:'obstacle',lane:1},{z:32,kind:'ramp',lane:-1},{z:65,kind:'obstacle',lane:0},{z:100,kind:'boots',lane:1},{z:140,kind:'obstacle',lane:-1},{z:210,kind:'obstacle',lane:1}];draw()});
await p.screenshot({path:'/tmp/aurora-gameplay-test.png'});await p.locator('#sound').click();a.equal(await p.evaluate('muted'),true);await p.locator('#sound').click();a.equal(await p.evaluate('muted'),false);a.equal(await p.evaluate('audioCtx.state'),'running');
await p.evaluate(()=>{window.Auction={};live=true;tracked=true;signal('lost')});a.equal(await p.evaluate('state'),'paused');await p.evaluate(()=>signal('open'));await p.getByText('Resume').click();a.equal(await p.evaluate('state'),'ride');a.deepEqual(errors,[]);console.log('PASS audio toggle, camera tracking-loss pause/resume, zero browser errors');
}finally{await b.close()}})().catch(e=>{console.error(e);process.exit(1)});
