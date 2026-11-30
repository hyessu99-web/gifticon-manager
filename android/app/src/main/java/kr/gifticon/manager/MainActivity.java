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
 private WebView web; private GpsMonitor gps; private ApkUpdater updater;
 private ValueCallback<Uri[]> pending;
 private static final int PICK=41, SAVE=42; private String backup;
 @Override public void onCreate(Bundle b){
 super.onCreate(b);
 gps=new GpsMonitor(this); updater=new ApkUpdater(this); web=new WebView(this);
 android.widget.FrameLayout root=new android.widget.FrameLayout(this);
 root.addView(web,new android.widget.FrameLayout.LayoutParams(-1,-1));
 getWindow().setStatusBarColor(0xfffaf5fc);
 getWindow().setNavigationBarColor(0xfffaf5fc);
 getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | (Build.VERSION.SDK_INT>=26?android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
 if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
 root.setOnApplyWindowInsetsListener((v,insets)->{
 int l,t,r,bot;
 if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout()|android.view.WindowInsets.Type.ime());l=bars.left;t=bars.top;r=bars.right;bot=bars.bottom;}
 else{l=insets.getSystemWindowInsetLeft();t=insets.getSystemWindowInsetTop();r=insets.getSystemWindowInsetRight();bot=insets.getSystemWindowInsetBottom();}
 android.widget.FrameLayout.LayoutParams lp=(android.widget.FrameLayout.LayoutParams)web.getLayoutParams();
 if(lp.leftMargin!=l||lp.topMargin!=t||lp.rightMargin!=r||lp.bottomMargin!=bot){lp.setMargins(l,t,r,bot);web.setLayoutParams(lp);}
 return Build.VERSION.SDK_INT>=30?android.view.WindowInsets.CONSUMED:insets.consumeSystemWindowInsets();
 });
 setContentView(root);root.requestApplyInsets();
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
 if(photo && !p.isCaptureEnabled() && p.getMode()!=FileChooserParams.MODE_OPEN_MULTIPLE){
 Intent gallery=new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
 gallery.setType("image/*");gallery.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE);
 gallery.setPackage("com.sec.android.gallery3d");
 try{startActivityForResult(gallery,PICK);return true;}catch(android.content.ActivityNotFoundException | SecurityException ignored){}
 }
 Intent i;
 if(photo && p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE){i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);}
 else if(photo && !p.isCaptureEnabled() && Build.VERSION.SDK_INT>=33){i=new Intent(MediaStore.ACTION_PICK_IMAGES);i.setType("image/*");}
 else if(photo && !p.isCaptureEnabled()){i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("image/*");}
 else {i=p.createIntent();}
 if(p.getMode()==FileChooserParams.MODE_OPEN_MULTIPLE){i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);if(Build.VERSION.SDK_INT>=33 && MediaStore.ACTION_PICK_IMAGES.equals(i.getAction()))i.putExtra(MediaStore.EXTRA_PICK_IMAGES_MAX,Math.min(20,MediaStore.getPickImagesMaxLimit()));}try{startActivityForResult(i,PICK); }catch(Exception e){pending.onReceiveValue(null);pending=null;Toast.makeText(MainActivity.this,"사진 선택기를 열 수 없습니다.",Toast.LENGTH_SHORT).show();}
 return true;
 }});
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void save(String json,String name){runOnUiThread(()->{if(backup!=null)return;backup=json;try{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).setType("application/json").addCategory(Intent.CATEGORY_OPENABLE).putExtra(Intent.EXTRA_TITLE,name);startActivityForResult(i,SAVE);}catch(Exception e){backup=null;Toast.makeText(MainActivity.this,"저장 위치를 열 수 없습니다.",Toast.LENGTH_SHORT).show();}});}},"GifticonFiles");
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void open(){runOnUiThread(()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/hyessu99-web/gifticon-manager/releases")));}catch(Exception e){Toast.makeText(MainActivity.this,"배포 페이지를 열 수 없습니다.",Toast.LENGTH_SHORT).show();}});}},"GifticonUpdate");
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void configure(boolean on,int radius,String brands){gps.configure(on,radius,brands);}},"GifticonGps");
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void check(){updater.check();}},"GifticonAutoUpdate");
 updater.check();
 web.addJavascriptInterface(new Object(){@JavascriptInterface public void finish(){runOnUiThread(()->MainActivity.this.finish());}},"GifticonExit");
 web.loadUrl("https://appassets.androidplatform.net/assets/index.html");
 }
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==SAVE){String value=backup;backup=null;if(result==RESULT_OK&&data!=null&&data.getData()!=null&&value!=null){try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){if(out==null)throw new java.io.IOException();out.write(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));out.flush();Toast.makeText(this,"JSON 백업 저장 완료",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"백업 저장 실패",Toast.LENGTH_SHORT).show();}}return;}if(req==PICK && pending!=null){java.util.ArrayList<Uri> uris=new java.util.ArrayList<>();if(result==RESULT_OK&&data!=null){if(data.getClipData()!=null){for(int j=0;j<data.getClipData().getItemCount();j++)uris.add(data.getClipData().getItemAt(j).getUri());}else if(data.getData()!=null)uris.add(data.getData());}pending.onReceiveValue(uris.isEmpty()?null:uris.toArray(new Uri[0]));pending=null;}}
 @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] results){super.onRequestPermissionsResult(requestCode,permissions,results);if(requestCode>=71&&requestCode<=73&&results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)web.evaluateJavascript("typeof gpsSync17==='function' && gpsSync17()",null);}
 @Override protected void onResume(){super.onResume();if(web!=null)web.evaluateJavascript("typeof gpsSync17==='function' && gpsSync17()",null);}
 @Override protected void onDestroy(){gps.destroy();super.onDestroy();}
 @Override public void onBackPressed(){web.evaluateJavascript("window.back15 ? window.back15() : false",v->{if("false".equals(v))finish();});}
}
