package studio.mizzen.lantern

import android.Manifest
import androidx.camera.view.PreviewView
import androidx.camera.lifecycle.ProcessCameraProvider
import android.content.pm.PackageManager
import android.util.Base64
import android.app.AlertDialog
import android.os.*
import android.view.*
import android.widget.*
import android.text.InputType
import android.webkit.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.presagetech.smartspectra.*
import com.presagetech.smartspectra.proto.MetricTypesProto.MetricType
import kotlinx.coroutines.*

class MainActivity: ComponentActivity(){
 private val sdk by lazy { SmartSpectraSdk.shared }
 private lateinit var web: WebView
 private lateinit var preview:PreviewView
 private var showVideo=false
 private var active=false
 private var startupAt:Long?=null
 private var busy=false
 private var ready=false
 private var tracked=false
 private var faceTime=0L; private var armed=false; private var count=0
 private var last=0L
 private var prev=0L
 private var job:Job?=null
 private var token=""
 private var visible=false
 private val loss=Runnable { if(active){ armed=false;count=0; ready=false; tracked=false; emit("lost") } }
 private val watchdog=Runnable { if(active&&!tracked)stopCamera("nosignal") }
 private val limit=Runnable { if(active) stopCamera("timeout") }
 private val permission=registerForActivityResult(ActivityResultContracts.RequestPermission()){
  if(it && visible) begin() else emit("denied")
 }
 private fun emit(name:String){
  if(!isDestroyed) web.evaluateJavascript("window.signal && signal('$name')",null)
 }
 private fun consent(){
  if(busy){ emit("busy");return }
  if(active || !visible) return
  val bundled=assets.list("")?.contains("owner.dat")==true
  val field=EditText(this).apply{
   hint=if(token.isEmpty()) "Presage API key" else "Use this session’s key"
   isSingleLine=true; isSaveEnabled=false
   inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
   importantForAutofill=View.IMPORTANT_FOR_AUTOFILL_NO
  }
  val disclosure=if(bundled) "Private build · key included. Do not share." else "Key held in memory until exit."
  val opt=CheckBox(this).apply{
   text="Show live camera crop on screen (visible in recordings)"
   isChecked=false
  }
  val fields=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;if(!bundled)addView(field)}
  val dialog=AlertDialog.Builder(this).setTitle("Aurora Rush · gesture controls")
   .setMessage("SmartSpectra uses your selfie camera for blink and facial expression detection. Presage may process data online. SDK telemetry off. No face recording. $disclosure Tap Exit to stop. Camera stops after 3 minutes.")
   .setView(fields).setNegativeButton("Cancel",null).setPositiveButton("I agree · start"){_,_->
    showVideo=opt.isChecked
    val k=if(bundled) assets.open("owner.dat").bufferedReader().use { it.readText().trim() } else field.text.toString().trim()
    if(k.isNotEmpty()) token=k
    field.text.clear()
    when {
     token.isBlank() -> emit("nokey")
     checkSelfPermission(Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED -> begin()
     else -> permission.launch(Manifest.permission.CAMERA)
    }
   }.create()
  dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
  dialog.show()
  // Overlap provider initialization with reading the disclosure. No use case
  // is bound, no frames are acquired, and only begin() can start SmartSpectra.
  runCatching { ProcessCameraProvider.getInstance(applicationContext) }
 }
 @Suppress("SetJavaScriptEnabled")
 override fun onCreate(state:Bundle?){
  super.onCreate(state)
  web=WebView(this)
  web.setBackgroundColor(0xff24192f.toInt())
  web.settings.apply{javaScriptEnabled=true;allowFileAccess=false;allowContentAccess=false;blockNetworkLoads=true}
  web.webViewClient=object:WebViewClient(){
   override fun shouldOverrideUrlLoading(v:WebView,r:WebResourceRequest)=true
  }
  web.addJavascriptInterface(object{
   @JavascriptInterface fun camera(){runOnUiThread{consent()}}
   @JavascriptInterface fun stop(){runOnUiThread{stopCamera("off")}}
   @JavascriptInterface fun panel(x:Int,y:Int,w:Int,h:Int){runOnUiThread{
    if(active&&showVideo&&w>0&&h>0){
     val a=web.width/675f;val b=web.height/1160f
     preview.layoutParams=FrameLayout.LayoutParams((w*a).toInt(),(h*b).toInt()).apply{
      leftMargin=(x*a).toInt();topMargin=(y*b).toInt()
     }
     preview.visibility=View.VISIBLE
    }else preview.visibility=View.INVISIBLE
   }}
   @JavascriptInterface fun buzz(){runOnUiThread{web.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)}}
  },"Auction")
  val root=FrameLayout(this)
  root.setOnApplyWindowInsetsListener{v,i->
   v.setPadding(i.systemWindowInsetLeft,i.systemWindowInsetTop,i.systemWindowInsetRight,i.systemWindowInsetBottom);i
  }
  root.setBackgroundColor(0xff24192f.toInt());root.addView(web)
  preview=PreviewView(this).apply{
   implementationMode=PreviewView.ImplementationMode.COMPATIBLE
   scaleType=PreviewView.ScaleType.FILL_CENTER;visibility=View.INVISIBLE
   isClickable=false
  }
  root.addView(preview,FrameLayout.LayoutParams(180,96))
  setContentView(root)
  var html=assets.open("game.html").bufferedReader().use{it.readText()}
  web.loadDataWithBaseURL("https://auction.invalid/",html,"text/html","utf-8",null)
  sdk.config.enableTelemetry=false
  sdk.config.imageOutputEnabled=false
  sdk.config.requestedMetrics=listOf(MetricType.BLINKING,MetricType.EXPRESSIONS)
  sdk.useCamera(CameraSelection.Front)
  sdk.error.observe(this){if(active && it!=null)stopCamera("error")}
  sdk.metrics.observe(this){m->
   if(active && m!=null && m.hasFace())for(b in m.face.blinkingList){
    if(!active || b.timestamp<=last)continue
    if(last>0 && b.timestamp-last>1000000L)loss.run()
    last=b.timestamp
    web.removeCallbacks(loss)
    if(!b.stable){if(tracked)loss.run();continue}
    web.postDelayed(loss,1000)
    if(!b.detected){
     ready=true
     if(!tracked){
      web.removeCallbacks(watchdog)
      startupAt?.let { android.util.Log.i("AuroraRush","Camera ready in ${SystemClock.elapsedRealtime()-it} ms") }
      startupAt=null
      tracked=true;emit("open")
     }
    }else if(ready){
     ready=false
     if(prev==0L || last-prev>=350000L){prev=last;emit("blink")}
    }
   }
   if(active && tracked && m!=null && m.hasFace())for(e in m.face.expressionList){
    if(e.timestamp<=faceTime)continue
    faceTime=e.timestamp
    if(!e.stable || e.scoresCount==0){count=0;continue}
    val best=e.scoresList.maxByOrNull{it.confidence} ?: continue
    val sum=e.scoresList.sumOf{it.confidence.toDouble()}
    val happy=if(best.type.name=="HAPPY" && sum>0) best.confidence/sum else 0.0
    if(happy<0.30){count=0;armed=true}
    else if(armed && happy>=0.56){count++;if(count>=2){emit("smile");armed=false;count=0}}
    else count=0
   }
  }
 }
 private fun begin(){
  if(active||busy||!visible)return
  startupAt=SystemClock.elapsedRealtime()
  faceTime=0;armed=false;count=0;last=0;prev=0;ready=false;tracked=false;active=true
  window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  if(showVideo){
   preview.layoutParams=FrameLayout.LayoutParams(web.width*3/5,web.height/3).apply{
    leftMargin=web.width/5;topMargin=web.height/12
   }
   preview.visibility=View.VISIBLE
  }
  emit(if(showVideo)"startingPreview" else "starting")
  web.postDelayed(watchdog,20000);web.postDelayed(limit,180000)
  job=lifecycleScope.launch{
   runCatching{sdk.config.apiKey=token;sdk.config.previewSurfaceProvider=if(showVideo) preview.surfaceProvider else null;sdk.start()}.onFailure{if(active)stopCamera("error")}
  }
 }
 private fun stopCamera(reason:String){
  if(!active)return
  startupAt=null
  preview.visibility=View.INVISIBLE;active=false;busy=true;web.removeCallbacks(watchdog);web.removeCallbacks(loss);web.removeCallbacks(limit)
  window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
  emit(reason)
  CoroutineScope(Dispatchers.Main.immediate).launch{
   job?.join()
   runCatching{sdk.stop()}.onFailure{emit("error")}
   busy=false
  }
 }
 override fun onStart(){super.onStart();visible=true}
 override fun onStop(){visible=false;stopCamera("off");super.onStop()}
 override fun onDestroy(){token="";web.destroy();super.onDestroy()}
}