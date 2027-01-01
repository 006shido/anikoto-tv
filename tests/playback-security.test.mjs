import assert from 'node:assert/strict';
import fs from 'node:fs';
import vm from 'node:vm';

const origins=['https://anikoto.cz','https://megaplay.buzz'];
const source=fs.readFileSync(new URL('../app/src/main/assets/playback.js',import.meta.url),'utf8')
  .replace('__ORIGINS__',JSON.stringify(origins)).replace('__TOKEN__','test-routing-nonce').replace('__SPEED__','1');
function world(origin='https://anikoto.cz'){
  const posted=[],handlers={},parent={},video={currentTime:40,duration:100,playbackRate:1,textTracks:[],play(){this.paused=false;return Promise.resolve();},pause(){this.paused=true;}};
  const frames=['https://megaplay.buzz/stream/1','https://ads.invalid/','https://megaplay.buzz.evil.test/','http://megaplay.buzz/','https://user@megaplay.buzz/',null].map(src=>({getAttribute:()=>src,contentWindow:{postMessage:(message,target)=>posted.push({message,target})}}));
  const context={URL,location:{origin},parent,window:{},document:{baseURI:origin+'/',head:null,documentElement:{classList:{toggle(){}}},addEventListener(){},querySelector(){return null;},querySelectorAll(selector){return selector==='iframe'?frames:selector==='video'?[video]:[];}},addEventListener:(name,fn)=>handlers[name]=fn,setInterval(){}};
  vm.runInNewContext(source,context);return {...context,posted,handlers,video};
}
const trusted=world();trusted.window.__tvCommand('forward');
assert.equal(trusted.video.currentTime,50);
assert.equal(trusted.posted.length,1);
assert.equal(trusted.posted[0].target,'https://megaplay.buzz');
assert.ok(!trusted.posted.some(p=>p.target==='*'));
assert.equal(world('https://ads.invalid').window.__tvCommand,undefined);
for(const invalid of ['seek:Infinity','seek:-1','seek:604801','captions:1.5','captions:32','speed:10','eval:alert(1)',{},'x'.repeat(65)]){
  const w=world();w.window.__tvCommand(invalid);assert.equal(w.posted.length,0);assert.equal(w.video.currentTime,40);
}
for(const {origin,source} of [{origin:'https://ads.invalid',source:'parent'},{origin:'https://anikoto.cz',source:'stranger'}]){
  const w=world();w.handlers.message({origin,source:source==='parent'?w.parent:{},data:{tvToken:'test-routing-nonce',action:'forward'}});assert.equal(w.video.currentTime,40);
}
const player=world('https://megaplay.buzz');player.handlers.message({origin:'https://anikoto.cz',source:player.parent,data:{tvToken:'test-routing-nonce',action:'seek:60'}});assert.equal(player.video.currentTime,60);
console.log('Playback security checks passed: exact targets, sender/source checks, unknown origins, and bounded commands.');
