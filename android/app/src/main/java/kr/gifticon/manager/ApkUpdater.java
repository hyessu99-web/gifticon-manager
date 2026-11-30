package kr.gifticon.manager;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.os.Build;
import org.json.*;
import java.net.*;
import java.io.*;
import java.util.*;
public final class ApkUpdater {
 private final Activity a; private boolean busy;
 public ApkUpdater(Activity a){this.a=a;}
 public synchronized void check(){if(busy||!a.getSharedPreferences("updates",0).getBoolean("enabled",true))return;busy=true;new Thread(()->{try{run();}catch(Exception ignored){}finally{synchronized(this){busy=false;}}}).start();}
 private HttpURLConnection connection(String url)throws Exception{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(20000);return c;}
 private void run()throws Exception{
 HttpURLConnection c=connection("https://api.github.com/repos/hyessu99-web/gifticon-manager/releases/latest");c.setRequestProperty("Accept","application/vnd.github+json");JSONObject release;try{if(c.getResponseCode()!=200)return;try(InputStream in=c.getInputStream()){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1){if(out.size()+n>1048576)return;out.write(b,0,n);}release=new JSONObject(out.toString("UTF-8"));}}finally{c.disconnect();}
 JSONArray assets=release.optJSONArray("assets");if(assets==null)return;
 for(int j=0;j<assets.length();j++){JSONObject asset=assets.getJSONObject(j);String url=asset.optString("browser_download_url");if(!url.startsWith("https://github.com/hyessu99-web/gifticon-manager/releases/download/")||!asset.optString("name").endsWith(".apk"))continue;
 String tag=release.optString("tag_name");if(tag.equals(a.getSharedPreferences("updates",0).getString("checked","")))return;
 File file=new File(a.getCacheDir(),"verified-update.apk");try{HttpURLConnection d=connection(url);try{if(d.getResponseCode()!=200)return;try(InputStream in=d.getInputStream();OutputStream out=new FileOutputStream(file)){byte[] b=new byte[65536];int n;long total=0;while((n=in.read(b))!=-1){total+=n;if(total>150L*1024*1024)throw new IOException();out.write(b,0,n);}}}finally{d.disconnect();}
 String digest=asset.optString("digest");if(digest.startsWith("sha256:")){java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(file)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder hex=new StringBuilder();for(byte x:md.digest())hex.append(String.format(Locale.ROOT,"%02x",x&255));if(!digest.equalsIgnoreCase("sha256:"+hex))return;}
 PackageManager pm=a.getPackageManager();int flags=Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:PackageManager.GET_SIGNATURES;PackageInfo old=pm.getPackageInfo(a.getPackageName(),flags),next=pm.getPackageArchiveInfo(file.getAbsolutePath(),flags);if(next==null||!old.packageName.equals(next.packageName))return;long ov=Build.VERSION.SDK_INT>=28?old.getLongVersionCode():old.versionCode,nv=Build.VERSION.SDK_INT>=28?next.getLongVersionCode():next.versionCode;if(nv<=ov){a.getSharedPreferences("updates",0).edit().putString("checked",tag).apply();return;}
 Signature[] os=Build.VERSION.SDK_INT>=28?old.signingInfo.getApkContentsSigners():old.signatures,ns=Build.VERSION.SDK_INT>=28?next.signingInfo.getApkContentsSigners():next.signatures;if(os==null||ns==null||os.length==0||!new HashSet<>(Arrays.asList(os)).equals(new HashSet<>(Arrays.asList(ns))))return;
 if(Build.VERSION.SDK_INT>=26&&!pm.canRequestPackageInstalls()){a.runOnUiThread(()->{if(!a.isFinishing())new AlertDialog.Builder(a).setMessage("검증된 업데이트가 있습니다. 설치 권한을 허용한 후 앱을 다시 열어 주세요.").setNegativeButton("나중에",null).setPositiveButton("설정",(x,y)->a.startActivity(new Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,android.net.Uri.parse("package:"+a.getPackageName())))).show();});return;}
 PackageInstaller installer=pm.getPackageInstaller();PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);params.setAppPackageName(a.getPackageName());int id=installer.createSession(params);try(PackageInstaller.Session session=installer.openSession(id);InputStream in=new FileInputStream(file)){try(OutputStream out=session.openWrite("base.apk",0,file.length())){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);session.fsync(out);}Intent result=new Intent(a,UpdateReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(a,id,result,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));session.commit(pi.getIntentSender());}catch(Exception e){installer.abandonSession(id);throw e;}return;
 }finally{file.delete();}}
 }
}
