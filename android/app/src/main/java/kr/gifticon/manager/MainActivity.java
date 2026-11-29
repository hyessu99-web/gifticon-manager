package kr.gifticon.manager;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.provider.CalendarContract;
import android.webkit.*;
import android.widget.Toast;
import androidx.webkit.WebViewAssetLoader;
public class MainActivity extends Activity {
 private WebView web;
 private ValueCallback<Uri[]> pending;
 private static final int PICK=41;
 @Override public void onCreate(Bundle b){
 super.onCreate(b);
 web=new WebView(this); setContentView(web);
 WebSettings s=web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setAllowFileAccess(false); s.setAllowContentAccess(true);
 WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
 web.setWebViewClient(new WebViewClient(){
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return loader.shouldInterceptRequest(r.getUrl());}
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return r.isForMainFrame() && !"appassets.androidplatform.net".equals(r.getUrl().getHost());}
 });
 web.setWebChromeClient(new WebChromeClient(){
 @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
 if(pending!=null)pending.onReceiveValue(null);pending=cb;
 boolean photo=false;for(String t:p.getAcceptTypes())if(t.contains("image/"))photo=true;
 if(photo && !p.isCaptureEnabled()){
 Intent gallery=new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
 gallery.setType("image/*");
 gallery.setPackage("com.sec.android.gallery3d");
 try{startActivityForResult(gallery,PICK);return true;}catch(android.content.ActivityNotFoundException | SecurityException ignored){}
 }
 Intent i;
 if(photo && !p.isCaptureEnabled() && Build.VERSION.SDK_INT>=33){i=new Intent(MediaStore.ACTION_PICK_IMAGES);i.setType("image/*");}
 else if(photo && !p.isCaptureEnabled()){i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");}
 else {i=p.createIntent();}
 try{startActivityForResult(i,PICK);}catch(Exception e){pending.onReceiveValue(null);pending=null;Toast.makeText(MainActivity.this,"사진 선택기를 열 수 없습니다.",Toast.LENGTH_SHORT).show();}
 return true;
 }});
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void calendar(String title,long start){runOnUiThread(()->{try{Intent i=new Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI);i.putExtra(CalendarContract.Events.TITLE,title);i.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME,start);i.putExtra(CalendarContract.EXTRA_EVENT_END_TIME,start+1800000);startActivity(i);}catch(Exception e){Toast.makeText(MainActivity.this,"캘린더 앱을 열 수 없습니다.",Toast.LENGTH_SHORT).show();}});}},"GifticonCalendar");
 web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
 }
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==PICK && pending!=null){pending.onReceiveValue(result==RESULT_OK && data!=null && data.getData()!=null?new Uri[]{data.getData()}:null);pending=null;}}
 @Override public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
