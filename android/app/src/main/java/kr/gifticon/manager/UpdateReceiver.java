package kr.gifticon.manager;
import android.content.*;
import android.content.pm.PackageInstaller;
public class UpdateReceiver extends BroadcastReceiver {
 public void onReceive(Context c,Intent i){int status=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){Intent confirm=i.getParcelableExtra(Intent.EXTRA_INTENT);if(confirm!=null){confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);try{c.startActivity(confirm);}catch(Exception ignored){}}}else if(status!=PackageInstaller.STATUS_SUCCESS){android.widget.Toast.makeText(c,"업데이트 설치가 완료되지 않았습니다. 기존 앱은 유지됩니다.",android.widget.Toast.LENGTH_LONG).show();}}
}
