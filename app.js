const API='https://api.alquran.cloud/v1';
const $=id=>document.getElementById(id);
const digits=n=>String(n).replace(/\d/g,d=>'٠١٢٣٤٥٦٧٨٩'[d]);
let surahs=[],page=1,verses=[],showTafsir=false,playing=false,queue=[],queueIndex=0,activeSurah=1;
const audio=$('audio');
function toast(msg){const t=$('toast');t.textContent=msg;t.classList.add('show');setTimeout(()=>t.classList.remove('show'),2200)}
async function api(path){const r=await fetch(API+path);if(!r.ok)throw Error('تعذر الاتصال بمصدر المصحف');const j=await r.json();if(j.code!==200)throw Error(j.status||'حدث خطأ');return j.data}
async function qf(path){const r=await fetch('https://api.quran.com/api/v4'+path,{cache:'no-store'});if(!r.ok)throw Error('تعذر الاتصال بمصدر القرآن البديل');return r.json()}
async function init(){try{
 try{surahs=await api('/surah')}
 catch(_){const d=await qf('/chapters?language=ar');surahs=d.chapters.map(s=>({number:s.id,name:s.name_arabic,englishName:s.name_simple,revelationType:s.revelation_place==='makkah'?'Meccan':'Medinan',numberOfAyahs:s.verses_count}))}
 renderSurahs();const saved=localStorage.getItem('khizanah-page');page=Math.max(1,Math.min(604,Number(saved)||1));await loadPage(page)
 }catch(e){$('pageContent').textContent='تعذر تحميل المصحف من المصدرين. تحقق من الاتصال بالإنترنت ثم أعد المحاولة.';toast(e.message)}}
function renderSurahs(filter=''){const list=$('surahList');list.innerHTML='';surahs.filter(s=>s.name.includes(filter)||s.englishName.toLowerCase().includes(filter.toLowerCase())||String(s.number)===filter).forEach(s=>{const b=document.createElement('button');b.className='surah-item'+(s.number===activeSurah?' active':'');b.innerHTML='<span class="surah-num"><span>'+digits(s.number)+'</span></span><span class="surah-name">'+s.name+'</span><span class="surah-type">'+(s.revelationType==='Meccan'?'مكية':'مدنية')+'</span>';b.onclick=()=>goSurah(s.number);list.appendChild(b)})}
$('surahSearch').addEventListener('input',e=>renderSurahs(e.target.value.trim()));
async function loadPage(n,animation=''){
 if(n<1||n>604)return;
 page=n;
 $('prevPage').disabled=n===1;$('nextPage').disabled=n===604;
 $('pageNumber').textContent='الصفحة '+digits(n);$('currentPage').textContent=digits(n);
 $('pageContent').innerHTML='<div class="loading">تُقَلَّب الصفحة...</div>';
 try{
  // حمّل نص القرآن وحده أولاً حتى لا يمنع تعطل التفسير ظهور الآيات.
  let textData;
  try{textData=await api('/page/'+n+'/quran-uthmani')}
  catch(_){
   const backup=await qf('/verses/by_page/'+n+'?fields=chapter_id,verse_number,verse_key,text_uthmani,page_number&per_page=50');
   if(!backup.verses?.length)throw Error('لم تصل آيات هذه الصفحة من المصدر');
   textData={ayahs:backup.verses.map(a=>({number:a.id,numberInSurah:a.verse_number,text:a.text_uthmani,page:a.page_number,surah:{number:a.chapter_id,name:surahs[a.chapter_id-1]?.name||'',numberOfAyahs:surahs[a.chapter_id-1]?.numberOfAyahs||0}}))};
  }
  if(!textData?.ayahs?.length)throw Error('لم تصل آيات هذه الصفحة من المصدر');
  verses=textData.ayahs.map(a=>({...a,tafsir:''}));
  // التفسير اختياري؛ فشله لا يمنع قراءة القرآن.
  if(showTafsir){
   try{
    const tafsirData=await api('/page/'+n+'/ar.muyassar');
    const tafsirAyahs=Array.isArray(tafsirData)?tafsirData[0]?.ayahs:tafsirData.ayahs;
    verses=verses.map((a,i)=>({...a,tafsir:tafsirAyahs?.[i]?.text||''}));
   }catch(_){}
  }
  renderPage();
  const first=verses[0];
  if(first){
   activeSurah=first.surah.number;
   const s=surahs[activeSurah-1];
   $('surahTitle').textContent=s?.name||first.surah.name;
   $('surahMeta').textContent=(s?.revelationType==='Meccan'?'مكية':'مدنية')+' · '+digits(s?.numberOfAyahs||first.surah.numberOfAyahs)+' آية';
   renderSurahs($('surahSearch').value.trim());
  }
  localStorage.setItem('khizanah-page',String(n));
  if(animation){const el=$('mushafPage');el.classList.remove('turn-next','turn-prev');void el.offsetWidth;el.classList.add(animation)}
 }catch(e){
  $('pageContent').innerHTML='<div class="loading">تعذر تحميل نص الصفحة من المصدر. تحقق من اتصال الإنترنت ثم اضغط إعادة المحاولة.</div>';
  toast('تعذر تحميل آيات الصفحة');
 }
}
function renderPage(){const c=$('pageContent');c.innerHTML='';for(const a of verses){const span=document.createElement('span');span.className='ayah';span.textContent=a.text;span.title='اضغط للاستماع إلى الآية';span.onclick=()=>playFrom(a.number);c.appendChild(span);const end=document.createElement('span');end.className='ayah-end';end.textContent='۞'+digits(a.numberInSurah)+'۞';c.appendChild(end);if(showTafsir&&a.tafsir){const t=document.createElement('div');t.className='tafsir';t.textContent='التفسير الميسر: '+a.tafsir;c.appendChild(t)}}}
async function goSurah(id){try{let firstPage;try{const data=await api('/surah/'+id);firstPage=data.ayahs[0].page}catch(_){const data=await qf('/verses/by_chapter/'+id+'?fields=page_number&per_page=1');firstPage=data.verses?.[0]?.page_number}if(firstPage)await loadPage(firstPage,'turn-next');else throw Error('تعذر فتح السورة')}catch(e){toast(e.message)}}
$('prevPage').onclick=()=>loadPage(page-1,'turn-prev');$('nextPage').onclick=()=>loadPage(page+1,'turn-next');
$('tafsirToggle').onclick=()=>{showTafsir=!showTafsir;$('tafsirToggle').textContent='التفسير: '+(showTafsir?'إخفاء':'إظهار');renderPage()};
const reciterIds={'ar.alafasy':'ar.alafasy','ar.abdulbasit':'ar.abdulbasitmurattal','ar.husary':'ar.husary','ar.minshawi':'ar.minshawi','ar.sudais':'ar.sudais'};
function audioUrl(number){return 'https://cdn.islamic.network/quran/audio/128/'+reciterIds[$('reciter').value]+'/'+number+'.mp3'}
async function playFrom(number){try{const selected=verses.find(a=>a.number===number)||verses[0];if(!selected)return;const wholeSurah=await api('/surah/'+selected.surah.number);queue=wholeSurah.ayahs.filter(a=>a.number>=number).map(a=>a.number);queueIndex=0;$('audioTitle').textContent='تلاوة متواصلة · '+wholeSurah.name;playCurrent()}catch(e){toast('تعذر تجهيز التلاوة');}}
function playCurrent(){if(queueIndex>=queue.length){playing=false;$('playBtn').textContent='▶';$('audioStatus').textContent='انتهت الصفحة';return}const n=queue[queueIndex];audio.src=audioUrl(n);audio.play().then(()=>{playing=true;$('playBtn').textContent='Ⅱ';$('audioTitle').textContent='تلاوة متواصلة';$('audioStatus').textContent='الآية '+digits(n)+' · '+$('reciter').selectedOptions[0].text}).catch(()=>{toast('اضغط تشغيل للسماح بالتلاوة');playing=false})}
audio.addEventListener('ended',()=>{queueIndex++;playCurrent()});$('playBtn').onclick=()=>{if(playing){audio.pause();playing=false;$('playBtn').textContent='▶';$('audioStatus').textContent='متوقف مؤقتًا'}else if(queue.length){audio.play().then(()=>{playing=true;$('playBtn').textContent='Ⅱ'})}else if(verses.length)playFrom(verses[0].number)};
$('stopBtn').onclick=()=>{audio.pause();audio.currentTime=0;queue=[];playing=false;$('playBtn').textContent='▶';$('audioStatus').textContent='تم إيقاف التلاوة'};
$('bookmarkTop').onclick=()=>{const marks=JSON.parse(localStorage.getItem('khizanah-bookmarks')||'[]');if(!marks.includes(page))marks.push(page);localStorage.setItem('khizanah-bookmarks',JSON.stringify(marks));toast('تم حفظ الصفحة '+digits(page)+' في علاماتك المرجعية')};
$('themeBtn').onclick=()=>{document.body.classList.toggle('dark');localStorage.setItem('khizanah-dark',document.body.classList.contains('dark')?'1':'0')};
if(localStorage.getItem('khizanah-dark')==='1')document.body.classList.add('dark');
init();