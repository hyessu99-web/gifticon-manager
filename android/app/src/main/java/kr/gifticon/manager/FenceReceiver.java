package kr.gifticon.manager;
import android.app.*;
import android.content.*;
import android.os.Build;
import com.google.android.gms.location.*;
public class FenceReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){
 if(!c.getSharedPreferences("gps-config",0).getBoolean("enabled",false))return;
 GeofencingEvent e=GeofencingEvent.fromIntent(i);
 if(e==null||e.hasError()||e.getGeofenceTransition()!=Geofence.GEOFENCE_TRANSITION_ENTER||e.getTriggeringGeofences()==null)return;
 NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
 if(!nm.areNotificationsEnabled())return;
 if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("nearby","매장 접근 알림",NotificationManager.IMPORTANCE_DEFAULT));
 android.content.SharedPreferences p=c.getSharedPreferences("gps-notices",0);
 for(Geofence f:e.getTriggeringGeofences()){
 String brand=c.getSharedPreferences("gps-fences",0).getString(f.getRequestId(),"");
 if(brand.isEmpty()||System.currentTimeMillis()-p.getLong(brand,0)<86400000)continue;
 Intent launch=new Intent(c,MainActivity.class).putExtra("brand",brand).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
 PendingIntent pi=PendingIntent.getActivity(c,brand.hashCode(),launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
 Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"nearby"):new Notification.Builder(c);
 nm.notify(brand.hashCode(),n.setSmallIcon(android.R.drawable.ic_dialog_map).setContentTitle(brand+" 기프티콘").setContentText("사용 가능한 기프티콘을 확인해 보세요.").setContentIntent(pi).setAutoCancel(true).build());
 p.edit().putLong(brand,System.currentTimeMillis()).apply();
 }
 }
 static PendingIntent pending(Context c){return PendingIntent.getBroadcast(c,81,new Intent(c,FenceReceiver.class),PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=31?PendingIntent.FLAG_MUTABLE:0));}
}
