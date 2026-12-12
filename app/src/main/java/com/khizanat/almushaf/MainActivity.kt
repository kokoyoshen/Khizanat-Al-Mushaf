package com.khizanat.almushaf

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.MotionEvent
import android.widget.*
import android.media.MediaPlayer
import android.content.ClipData
import android.content.ClipboardManager
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

data class Surah(val n:Int,val ar:String,val en:String,val count:Int,val type:String)
data class Verse(val n:Int,val text:String,val audio:String,val tafsir:String,val page:Int)

class MainActivity:Activity(){
 private val bg=Color.rgb(7,39,34); private val green=Color.rgb(12,75,63); private val gold=Color.rgb(211,177,112); private val cream=Color.rgb(247,241,225)
 private val prefs by lazy{getSharedPreferences("khizana",MODE_PRIVATE)}
 private val io=Executors.newSingleThreadExecutor(); private var player:MediaPlayer?=null; private var playbackIndex=-1; private var continuousPlayback=false
 private var active:Surah?=null; private var verses=listOf<Verse>(); private var showTafsir=false; private var font=27f
 private val reciters=listOf("مشاري العفاسي" to "ar.alafasy","عبدالباسط عبدالصمد" to "ar.abdulbasitmurattal","عبدالرحمن السديس" to "ar.abdurrahmaansudais","محمود خليل الحصري" to "ar.husary","محمد صديق المنشاوي" to "ar.minshawi")
 private var reciterId:String
  get() = prefs.getString("reciter","ar.alafasy") ?: "ar.alafasy"
  set(value) { prefs.edit().putString("reciter",value).apply() }
 private lateinit var root:LinearLayout; private lateinit var body:LinearLayout; private lateinit var pageScroll:ScrollView
 private val pageViews=mutableListOf<View>(); private var touchStartX=0f; private var touchStartY=0f
 private val data="""الفاتحة|Al-Fatiha|7|مكية
البقرة|Al-Baqarah|286|مدنية
آل عمران|Aal-E-Imran|200|مدنية
النساء|An-Nisa|176|مدنية
المائدة|Al-Maidah|120|مدنية
الأنعام|Al-Anam|165|مكية
الأعراف|Al-Araf|206|مكية
الأنفال|Al-Anfal|75|مدنية
التوبة|At-Tawbah|129|مدنية
يونس|Yunus|109|مكية
هود|Hud|123|مكية
يوسف|Yusuf|111|مكية
الرعد|Ar-Rad|43|مدنية
إبراهيم|Ibrahim|52|مكية
الحجر|Al-Hijr|99|مكية
النحل|An-Nahl|128|مكية
الإسراء|Al-Isra|111|مكية
الكهف|Al-Kahf|110|مكية
مريم|Maryam|98|مكية
طه|Taha|135|مكية
الأنبياء|Al-Anbiya|112|مكية
الحج|Al-Hajj|78|مدنية
المؤمنون|Al-Muminun|118|مكية
النور|An-Nur|64|مدنية
الفرقان|Al-Furqan|77|مكية
الشعراء|Ash-Shuara|227|مكية
النمل|An-Naml|93|مكية
القصص|Al-Qasas|88|مكية
العنكبوت|Al-Ankabut|69|مكية
الروم|Ar-Rum|60|مكية
لقمان|Luqman|34|مكية
السجدة|As-Sajdah|30|مكية
الأحزاب|Al-Ahzab|73|مدنية
سبأ|Saba|54|مكية
فاطر|Fatir|45|مكية
يس|Ya-Sin|83|مكية
الصافات|As-Saffat|182|مكية
ص|Sad|88|مكية
الزمر|Az-Zumar|75|مكية
غافر|Ghafir|85|مكية
فصلت|Fussilat|54|مكية
الشورى|Ash-Shuraa|53|مكية
الزخرف|Az-Zukhruf|89|مكية
الدخان|Ad-Dukhan|59|مكية
الجاثية|Al-Jathiyah|37|مكية
الأحقاف|Al-Ahqaf|35|مكية
محمد|Muhammad|38|مدنية
الفتح|Al-Fath|29|مدنية
الحجرات|Al-Hujurat|18|مدنية
ق|Qaf|45|مكية
الذاريات|Adh-Dhariyat|60|مكية
الطور|At-Tur|49|مكية
النجم|An-Najm|62|مكية
القمر|Al-Qamar|55|مكية
الرحمن|Ar-Rahman|78|مدنية
الواقعة|Al-Waqiah|96|مكية
الحديد|Al-Hadid|29|مدنية
المجادلة|Al-Mujadila|22|مدنية
الحشر|Al-Hashr|24|مدنية
الممتحنة|Al-Mumtahanah|13|مدنية
الصف|As-Saff|14|مدنية
الجمعة|Al-Jumuah|11|مدنية
المنافقون|Al-Munafiqun|11|مدنية
التغابن|At-Taghabun|18|مدنية
الطلاق|At-Talaq|12|مدنية
التحريم|At-Tahrim|12|مدنية
الملك|Al-Mulk|30|مكية
القلم|Al-Qalam|52|مكية
الحاقة|Al-Haqqah|52|مكية
المعارج|Al-Maarij|44|مكية
نوح|Nuh|28|مكية
الجن|Al-Jinn|28|مكية
المزمل|Al-Muzzammil|20|مكية
المدثر|Al-Muddaththir|56|مكية
القيامة|Al-Qiyamah|40|مكية
الإنسان|Al-Insan|31|مدنية
المرسلات|Al-Mursalat|50|مكية
النبأ|An-Naba|40|مكية
النازعات|An-Naziat|46|مكية
عبس|Abasa|42|مكية
التكوير|At-Takwir|29|مكية
الانفطار|Al-Infitar|19|مكية
المطففين|Al-Mutaffifin|36|مكية
الانشقاق|Al-Inshiqaq|25|مكية
البروج|Al-Buruj|22|مكية
الطارق|At-Tariq|17|مكية
الأعلى|Al-Ala|19|مكية
الغاشية|Al-Ghashiyah|26|مكية
الفجر|Al-Fajr|30|مكية
البلد|Al-Balad|20|مكية
الشمس|Ash-Shams|15|مكية
الليل|Al-Layl|21|مكية
الضحى|Ad-Duha|11|مكية
الشرح|Ash-Sharh|8|مكية
التين|At-Tin|8|مكية
العلق|Al-Alaq|19|مكية
القدر|Al-Qadr|5|مكية
البينة|Al-Bayyinah|8|مدنية
الزلزلة|Az-Zalzalah|8|مدنية
العاديات|Al-Adiyat|11|مكية
القارعة|Al-Qariah|11|مكية
التكاثر|At-Takathur|8|مكية
العصر|Al-Asr|3|مكية
الهمزة|Al-Humazah|9|مكية
الفيل|Al-Fil|5|مكية
قريش|Quraysh|4|مكية
الماعون|Al-Maun|7|مكية
الكوثر|Al-Kawthar|3|مكية
الكافرون|Al-Kafirun|6|مكية
النصر|An-Nasr|3|مدنية
المسد|Al-Masad|5|مكية
الإخلاص|Al-Ikhlas|4|مكية
الفلق|Al-Falaq|5|مكية
الناس|An-Nas|6|مكية"""
 private val surahs=data.lines().mapIndexed{i,line->val p=line.split("|");Surah(i+1,p[0],p[1],p[2].toInt(),p[3])}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=bg;window.navigationBarColor=bg;home()}
 private fun card(c:Int=green)=GradientDrawable().apply{setColor(c);cornerRadius=22f}
 private fun label(s:String,size:Float=16f,color:Int=cream,bold:Boolean=false)=TextView(this).apply{text=s;textSize=size;setTextColor(color);gravity=Gravity.CENTER_VERTICAL;if(bold)setTypeface(typeface,Typeface.BOLD);setPadding(4,6,4,6)}
 private fun action(s:String,run:()->Unit)=TextView(this).apply{text=s;textSize=15f;setTextColor(gold);gravity=Gravity.CENTER;setPadding(14,13,14,13);background=card(green);setOnClickListener{run()}}
 private fun screen(title:String,back:(()->Unit)?=null){
  root=LinearLayout(this).apply{orientation=1;setBackgroundColor(bg)}
  val bar=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(14,10,14,10)}
  if(back!=null)bar.addView(action("‹ رجوع",back))
  bar.addView(label(title,21f,gold,true),LinearLayout.LayoutParams(0,-2,1f).apply{leftMargin=10})
  root.addView(bar)
  body=LinearLayout(this).apply{orientation=1;setPadding(16,8,16,24)}
  pageScroll=ScrollView(this).apply{isFillViewport=true;addView(body)}
  root.addView(pageScroll,LinearLayout.LayoutParams(-1,0,1f))
  setContentView(root)
 }
 private fun home(){
  screen("خَزَانَةُ الْمُصْحَف")
  val hero=LinearLayout(this).apply{orientation=1;gravity=Gravity.CENTER;setPadding(20,28,20,28);background=card()}
  hero.addView(label("﷽",44f,gold,true).apply{gravity=Gravity.CENTER})
  hero.addView(label("رفيقك في رحاب القرآن الكريم",18f,cream,true).apply{gravity=Gravity.CENTER})
  hero.addView(label("قراءة • تدبّر • استماع",13f,gold).apply{gravity=Gravity.CENTER})
  body.addView(hero,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=16})
  val n=prefs.getInt("last_s",1);val a=prefs.getInt("last_a",1)
  body.addView(action("▶ متابعة القراءة  |  "+surahs[n-1].ar+" — آية "+a){open(surahs[n-1],a)},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=10})
  body.addView(action("📖 فهرس السور"){index()},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=10})
  body.addView(action("🔖 العلامات المرجعية"){bookmarks()},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=10})
  body.addView(action("عن التطبيق"){about()})
  body.addView(label("114 سورة • القرآن الكريم كاملاً",13f,Color.LTGRAY).apply{gravity=Gravity.CENTER})
 }
 private fun index(){
  screen("فهرس السور",::home)
  val search=EditText(this).apply{hint="ابحث عن سورة";setHintTextColor(Color.LTGRAY);setTextColor(cream);textSize=16f;background=card(green);setPadding(14,8,14,8)}
  body.addView(search)
  val list=LinearLayout(this).apply{orientation=1};body.addView(list)
  fun draw(q:String){list.removeAllViews();surahs.filter{it.ar.contains(q,true)||it.en.contains(q,true)||it.n.toString()==q}.forEach{s->
   val row=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(12,8,12,8);background=card(Color.rgb(11,52,45));setOnClickListener{open(s,1)}}
   row.addView(label(s.n.toString(),15f,gold,true),LinearLayout.LayoutParams(36,44))
   val col=LinearLayout(this).apply{orientation=1}
   col.addView(label(s.ar,20f,cream,true));col.addView(label(s.en+"  •  "+s.count+" آية  •  "+s.type,11f,Color.LTGRAY))
   row.addView(col,LinearLayout.LayoutParams(0,-2,1f));list.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=7})
  }}
  search.addTextChangedListener(object:android.text.TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){draw(s.toString())};override fun afterTextChanged(e:android.text.Editable?){}})
  draw("")
 }
 private fun fetch(url:String,done:(String?)->Unit){io.execute{var out:String?=null;try{val c=URL(url).openConnection() as HttpURLConnection;c.connectTimeout=15000;c.readTimeout=25000;out=c.inputStream.bufferedReader(Charsets.UTF_8).use{it.readText()};c.disconnect()}catch(_:Exception){};runOnUiThread{done(out)}}}
 private fun open(s:Surah,start:Int=1){
  active=s;showTafsir=false;screen(s.ar,::index)
  val tools=LinearLayout(this).apply{gravity=Gravity.CENTER}
  tools.addView(action("التفسير"){showTafsir=!showTafsir;render()},LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=5})
  tools.addView(action("−"){font=(font-2).coerceAtLeast(19f);render()},LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=5})
  tools.addView(action("+"){font=(font+2).coerceAtMost(38f);render()},LinearLayout.LayoutParams(0,-2,1f))
  body.addView(tools)
  val chooser=Spinner(this)
  chooser.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,reciters.map{it.first})
  chooser.setSelection(reciters.indexOfFirst{it.second==reciterId}.coerceAtLeast(0))
  chooser.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{override fun onNothingSelected(p:AdapterView<*>?){};override fun onItemSelected(p:AdapterView<*>?,v:View?,position:Int,id:Long){val chosen=reciters[position].second;if(chosen!=reciterId){reciterId=chosen;open(s,start)}}}
  body.addView(label("اختر القارئ",13f,gold));body.addView(chooser)
  body.addView(label("جارٍ تحميل السورة...",16f,gold))
  val cached=prefs.getString("surah_"+s.n+"_"+reciterId,null)
  if(cached!=null)parse(cached,s,start) else fetch("https://api.alquran.cloud/v1/surah/"+s.n+"/editions/quran-uthmani,"+reciterId+",ar.muyassar"){raw->
   if(raw==null){body.removeAllViews();body.addView(label("تعذر الاتصال. تحقق من الإنترنت ثم أعد المحاولة."));body.addView(action("إعادة المحاولة"){open(s,start)});return@fetch}
   prefs.edit().putString("surah_"+s.n+"_"+reciterId,raw).apply();parse(raw,s,start)
  }
 }
 private fun parse(raw:String,s:Surah,start:Int){
  try{val arr=JSONObject(raw).getJSONArray("data");val ar=arr.getJSONObject(0).getJSONArray("ayahs");val au=arr.getJSONObject(1).getJSONArray("ayahs");val tf=arr.getJSONObject(2).getJSONArray("ayahs")
   verses=(0 until ar.length()).map{i->Verse(ar.getJSONObject(i).getInt("numberInSurah"),ar.getJSONObject(i).getString("text"),au.getJSONObject(i).optString("audio"),tf.getJSONObject(i).optString("text"),ar.getJSONObject(i).optInt("page",1))}
   prefs.edit().putInt("last_s",s.n).putInt("last_a",start).apply();render()
  }catch(_:Exception){body.removeAllViews();body.addView(label("تعذر قراءة بيانات السورة."))}
 }
 private fun render(){
  val s=active?:return;body.removeAllViews();pageViews.clear()
  val tools=LinearLayout(this).apply{gravity=Gravity.CENTER}
  tools.addView(action("التفسير"){showTafsir=!showTafsir;render()},LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=5})
  tools.addView(action("−"){font=(font-2).coerceAtLeast(19f);render()},LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=5})
  tools.addView(action("+"){font=(font+2).coerceAtMost(38f);render()},LinearLayout.LayoutParams(0,-2,1f))
  body.addView(tools)
  val readingActions=LinearLayout(this).apply{gravity=Gravity.CENTER}
  readingActions.addView(action("▶ استماع متواصل من البداية"){playFrom(0)},LinearLayout.LayoutParams(0,-2,1f).apply{rightMargin=6})
  readingActions.addView(action("إيقاف التلاوة"){stopPlayback()},LinearLayout.LayoutParams(0,-2,1f))
  body.addView(readingActions,LinearLayout.LayoutParams(-1,-2).apply{topMargin=6;bottomMargin=6})
  val chooser=Spinner(this)
  chooser.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,reciters.map{it.first})
  chooser.setSelection(reciters.indexOfFirst{it.second==reciterId}.coerceAtLeast(0))
  chooser.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{override fun onNothingSelected(p:AdapterView<*>?){};override fun onItemSelected(p:AdapterView<*>?,v:View?,position:Int,id:Long){val chosen=reciters[position].second;if(chosen!=reciterId){reciterId=chosen;open(s,1)}}}
  body.addView(label("القارئ",13f,gold));body.addView(chooser)
  body.addView(label("اسحب يمينًا أو شمالًا لتقليب صفحات المصحف",12f,gold).apply{gravity=Gravity.CENTER})
  verses.groupBy{it.page}.forEach{(pageNo,pageVerses)->
   val paper=LinearLayout(this).apply{orientation=1;setPadding(22,20,22,20);background=GradientDrawable().apply{setColor(Color.rgb(255,247,207));cornerRadius=8f;setStroke(3,Color.rgb(190,151,75))}}
   paper.addView(label("۞  الْقُرْآنُ الْكَرِيمُ  ۞",18f,green,true).apply{gravity=Gravity.CENTER})
   paper.addView(label("سُورَةُ "+s.ar,23f,green,true).apply{gravity=Gravity.CENTER})
   paper.addView(label("صفحة المصحف  "+pageNo,11f,green).apply{gravity=Gravity.CENTER})
   paper.addView(action("🔖 حفظ موضع الصفحة"){bookmark(s.n,pageVerses.first().n)},LinearLayout.LayoutParams(-1,-2).apply{topMargin=5;bottomMargin=5})
   if(pageVerses.first().n==1&&s.n!=1&&s.n!=9)paper.addView(label("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",21f,green).apply{gravity=Gravity.CENTER})
   paper.addView(label("❖  ❖  ❖",13f,gold).apply{gravity=Gravity.CENTER})
   pageVerses.forEach{v->
    val verseText=label(v.text+"  ۞ "+v.n,font,Color.rgb(35,48,38)).apply{gravity=Gravity.CENTER;textAlignment=View.TEXT_ALIGNMENT_CENTER;setLineSpacing(12f,1.16f);typeface=Typeface.SERIF;setPadding(0,10,0,7)}
    paper.addView(verseText)
    if(showTafsir)paper.addView(label("التفسير الميسر: "+v.tafsir,14f,green))
   }
   paper.addView(label("۞  "+pageNo+"  ۞",13f,green).apply{gravity=Gravity.CENTER})
   paper.cameraDistance=12000f
   pageViews.add(paper)
   body.addView(paper,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=18})
  }
 }
 private fun playFrom(index:Int){
  if(index !in verses.indices)return
  player?.setOnCompletionListener(null);player?.release();player=null
  playbackIndex=index;continuousPlayback=true;playCurrent()
 }
 private fun playCurrent(){
  if(!continuousPlayback||playbackIndex !in verses.indices){continuousPlayback=false;player?.release();player=null;toast("انتهت تلاوة السورة");return}
  val v=verses[playbackIndex];val url=v.audio
  if(url.isBlank()){playbackIndex++;playCurrent();return}
  try{
   player?.release()
   player=MediaPlayer().apply{
    setDataSource(url)
    setOnPreparedListener{if(continuousPlayback)it.start()}
    setOnCompletionListener{it.release();player=null;if(continuousPlayback){playbackIndex++;playCurrent()}}
    setOnErrorListener{mp,_,_->mp.release();player=null;if(continuousPlayback){playbackIndex++;playCurrent()};true}
    prepareAsync()
   }
   if(playbackIndex==verses.indexOfFirst{it.n==v.n})toast("بدأت التلاوة من الآية "+v.n+" وستستمر تلقائياً")
  }catch(_:Exception){player?.release();player=null;if(continuousPlayback){playbackIndex++;playCurrent()}}
 }
 private fun stopPlayback(){continuousPlayback=false;playbackIndex=-1;player?.setOnCompletionListener(null);player?.release();player=null}
 private fun bookmark(s:Int,a:Int){val set=prefs.getString("marks","").orEmpty().split(",").filter{it.isNotBlank()}.toMutableSet();set.add("$s:$a");prefs.edit().putString("marks",set.joinToString(",")).apply();toast("تم حفظ العلامة")}
 private fun bookmarks(){screen("العلامات المرجعية",::home);val keys=prefs.getString("marks","").orEmpty().split(",").filter{it.isNotBlank()};if(keys.isEmpty())body.addView(label("لا توجد علامات محفوظة بعد."));keys.forEach{k->val p=k.split(":");val s=surahs[p[0].toInt()-1];val a=p[1].toInt();body.addView(action(s.ar+" — الآية "+a){open(s,a)},LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=8})}}
 private fun about(){screen("عن التطبيق",::home);body.addView(label("خَزَانَةُ الْمُصْحَف",25f,gold,true));body.addView(label("قارئ للقرآن الكريم كاملاً مع فهرس السور، والتفسير الميسر، والتلاوات الصوتية، والبحث، والعلامات المرجعية، وحفظ آخر موضع قراءة. يتم حفظ السور التي تفتحها على جهازك لقراءتها لاحقاً دون اتصال.",16f))}
 private fun toast(s:String)=Toast.makeText(this,s,Toast.LENGTH_SHORT).show()
 override fun dispatchTouchEvent(event:MotionEvent):Boolean{
  if(event.action==MotionEvent.ACTION_DOWN){touchStartX=event.x;touchStartY=event.y}
  if(event.action==MotionEvent.ACTION_UP && active!=null && pageViews.isNotEmpty()){
   val dx=event.x-touchStartX;val dy=event.y-touchStartY
   if(kotlin.math.abs(dx)>85f && kotlin.math.abs(dx)>kotlin.math.abs(dy)*1.25f){
    val current=pageViews.indices.minByOrNull{ kotlin.math.abs(pageViews[it].top-pageScroll.scrollY) } ?: 0
    val next=(current+if(dx<0)1 else -1).coerceIn(0,pageViews.lastIndex)
    if(next!=current){
     val page=pageViews[current]
     page.pivotX=if(dx<0)page.width.toFloat() else 0f
     page.animate()
      .rotationY(if(dx<0)-88f else 88f)
      .translationX(if(dx<0)-page.width*0.12f else page.width*0.12f)
      .scaleX(0.94f)
      .alpha(0.72f)
      .setDuration(300)
      .withEndAction{
       page.rotationY=0f
       page.translationX=0f
       page.scaleX=1f
       page.alpha=1f
       pageScroll.smoothScrollTo(0,pageViews[next].top)
       val incoming=pageViews[next]
       incoming.cameraDistance=12000f
       incoming.pivotX=if(dx<0)0f else incoming.width.toFloat()
       incoming.rotationY=if(dx<0)88f else -88f
       incoming.alpha=0.78f
       incoming.animate().rotationY(0f).alpha(1f).setDuration(300).start()
      }.start()
    }
    return true
   }
  }
  return super.dispatchTouchEvent(event)
 }
 override fun onDestroy(){stopPlayback();io.shutdown();super.onDestroy()}
}