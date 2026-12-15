package com.leavly.demo.premium
import android.Manifest
import android.app.*
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.leavly.demo.MainActivity
import com.leavly.demo.R
import com.leavly.demo.core.*

object PlatformServices {
    fun supported(a:FragmentActivity)=BiometricManager.from(a).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)==BiometricManager.BIOMETRIC_SUCCESS
    fun authenticate(a:FragmentActivity,success:()->Unit,error:(String)->Unit){
        if(!supported(a)){error("Enroll a supported fingerprint or face in Android settings first.");return}
        BiometricPrompt(a,ContextCompat.getMainExecutor(a),object:BiometricPrompt.AuthenticationCallback(){override fun onAuthenticationSucceeded(result:BiometricPrompt.AuthenticationResult){success()};override fun onAuthenticationError(errorCode:Int,errString:CharSequence){error(errString.toString())}}).authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("Unlock LEAVLY").setSubtitle("Confirm your identity on this device").setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG).setNegativeButtonText("Cancel").build())
    }
    fun intent(c:Context,destination:Int)=Intent(c,MainActivity::class.java).putExtra("destination",destination).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    fun pending(c:Context,destination:Int)=PendingIntent.getActivity(c,destination,intent(c,destination),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    fun notify(c:Context,n:Notice){
        val p=PremiumStore(c);if(!p.enabled("native-notifications")||!p.enabled("notify-${n.category}"))return
        if(Build.VERSION.SDK_INT>=33&&ContextCompat.checkSelfPermission(c,Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return
        val manager=c.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("leavly-exchanges","LEAVLY updates",NotificationManager.IMPORTANCE_DEFAULT))
        NotificationManagerCompat.from(c).notify(n.id.hashCode(),NotificationCompat.Builder(c,"leavly-exchanges").setSmallIcon(R.drawable.leavly_logo).setContentTitle("LEAVLY · ${n.title}").setContentText("Open LEAVLY to review your demo activity.").setVisibility(NotificationCompat.VISIBILITY_PRIVATE).setContentIntent(pending(c,n.destination)).setAutoCancel(true).build())
    }
    fun publish(c:Context,s:ExchangeState?){
        val p=PremiumStore(c);val shared=s!=null&&p.enabled("wear-share")&&!p.enabled("biometric-lock")
        val request=PutDataMapRequest.create("/leavly/balance").apply{dataMap.putBoolean("available",shared);dataMap.putInt("hours",if(shared)s!!.me.hours else 0);dataMap.putLong("cents",if(shared)s!!.me.cents else 0);dataMap.putLong("updated",System.currentTimeMillis())}.asPutDataRequest().setUrgent()
        runCatching{Wearable.getDataClient(c).putDataItem(request)}
        BalanceWidget.refresh(c,s)
    }
    fun firebaseReady(c:Context)=FirebaseApp.getApps(c).isNotEmpty()
    fun configureRemote(c:Context,enabled:Boolean){
        if(!firebaseReady(c))return
        runCatching { val messaging=FirebaseMessaging.getInstance(); messaging.isAutoInitEnabled=enabled; if(!enabled)messaging.deleteToken() }
    }
    fun testToken(c:Context,result:(String?,String?)->Unit){
        if(!firebaseReady(c)){result(null,"Firebase configuration required");return}
        runCatching{FirebaseMessaging.getInstance().token.addOnCompleteListener{task->if(task.isSuccessful)result(task.result,null)else result(null,"Unable to register for remote push. Check connectivity and Play services.")}}.onFailure{result(null,"Firebase token unavailable")}
    }
}
class LeavlyMessagingService:FirebaseMessagingService(){
    override fun onMessageReceived(message:RemoteMessage){
        // Data-only messages. Only explicitly opted-in local demo users may receive them.
        val p=PremiumStore(this)
        val session=com.leavly.demo.section.onboarding.DemoSessionStore(this)
        val employee=message.data["employee"]?:return
        if(!RemotePushRules.accept(p.enabled("remote-notifications"),session.activeEmployee()!=null,ExchangeStore(this).read().current,employee))return
        val category=RemotePushRules.category(message.data["category"])
        val dest=RemotePushRules.destination(category)
        val n=Notice("${message.messageId?:java.util.UUID.randomUUID().toString()}-$employee",employee,category,message.data["title"]?.take(80)?:"New update",message.data["body"]?.take(240)?:"Open LEAVLY for details.",dest)
        if(p.notices().none{it.id==n.id}){p.add(listOf(n));PlatformServices.notify(this,n)}
    }
}
class BalanceWidget:AppWidgetProvider(){
    override fun onUpdate(c:Context,m:AppWidgetManager,ids:IntArray){val active=com.leavly.demo.section.onboarding.DemoSessionStore(c).activeEmployee()!=null;refresh(c,if(active)ExchangeStore(c).read() else null)}
    companion object {fun refresh(c:Context,s:ExchangeState?){val p=PremiumStore(c);val m=AppWidgetManager.getInstance(c);val ids=m.getAppWidgetIds(ComponentName(c,BalanceWidget::class.java));for(id in ids){val v=RemoteViews(c.packageName,R.layout.leavly_widget);val show=s!=null&&p.enabled("widget-share")&&!p.enabled("biometric-lock");v.setTextViewText(R.id.widget_pto,if(show)"${s!!.me.hours} h PTO" else "Balances hidden");v.setTextViewText(R.id.widget_wallet,if(show)money(s!!.me.cents) else "Open LEAVLY to view");v.setOnClickPendingIntent(R.id.widget_open,PlatformServices.pending(c,0));v.setOnClickPendingIntent(R.id.widget_market,PlatformServices.pending(c,1));m.updateAppWidget(id,v)}}}
}
class WatchRefreshService:com.google.android.gms.wearable.WearableListenerService(){
    override fun onMessageReceived(event:com.google.android.gms.wearable.MessageEvent){if(event.path!="/leavly/refresh")return;val session=com.leavly.demo.section.onboarding.DemoSessionStore(this);PlatformServices.publish(this,if(session.activeEmployee()!=null)ExchangeStore(this).read() else null)}
}
