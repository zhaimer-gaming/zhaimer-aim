package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.net.wifi.*;
import android.os.*;
import android.telephony.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
public class Over extends Service{
 WindowManager wm;LinearLayout box;TextView title,main,chart,info,verdict;
 Handler h=new Handler();boolean run=true;
 int mn=9999,mx=0,sp=0,n=0;long sum=0;int tmax=0;
 volatile int rou=999;volatile int dev=-1;
 ArrayList<Integer> hist=new ArrayList<>();
 public IBinder onBind(Intent i){return null;}
 boolean isWifi(){
  try{
   ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
   NetworkCapabilities c=cm.getNetworkCapabilities(cm.getActiveNetwork());
   if(c==null)return false;
   if(c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR))return false;
   return c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
  }catch(Exception e){return false;}}
 String gen(){
  try{
   TelephonyManager t=(TelephonyManager)getSystemService(TELEPHONY_SERVICE);
   int nt=t.getDataNetworkType();
   if(nt==TelephonyManager.NETWORK_TYPE_NR)return " 5G";
   if(nt==TelephonyManager.NETWORK_TYPE_LTE)return " 4G";
   if(nt==TelephonyManager.NETWORK_TYPE_UMTS||nt==TelephonyManager.NETWORK_TYPE_HSPA
    ||nt==TelephonyManager.NETWORK_TYPE_HSDPA||nt==TelephonyManager.NETWORK_TYPE_HSUPA
    ||nt==TelephonyManager.NETWORK_TYPE_HSPAP)return " 3G";
   if(nt==TelephonyManager.NETWORK_TYPE_EDGE||nt==TelephonyManager.NETWORK_TYPE_GPRS)return " 2G";
  }catch(Exception e){}
  return "";}
 int cellSignal(){
  try{
   TelephonyManager t=(TelephonyManager)getSystemService(TELEPHONY_SERVICE);
   if(Build.VERSION.SDK_INT>=28){
    android.telephony.SignalStrength s=t.getSignalStrength();
    if(s!=null)for(android.telephony.CellSignalStrength c:s.getCellSignalStrengths())
     return c.getDbm();}
  }catch(Exception e){}
  return 0;}
 String gateway(){
  try{
   ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
   LinkProperties lp=cm.getLinkProperties(cm.getActiveNetwork());
   if(lp!=null)for(RouteInfo r:lp.getRoutes())
    if(r.isDefaultRoute()&&r.getGateway()!=null)
     return r.getGateway().getHostAddress();
  }catch(Exception e){}
  try{
   WifiManager w=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);
   int g=w.getDhcpInfo().gateway;
   if(g!=0)return (g&255)+"."+((g>>8)&255)+"."+((g>>16)&255)+"."+((g>>24)&255);
   int ip=w.getConnectionInfo().getIpAddress();
   if(ip!=0)return (ip&255)+"."+((ip>>8)&255)+"."+((ip>>16)&255)+".1";
  }catch(Exception e){}
  return "192.168.1.1";}
 int countDevices(){
  try{
   String gw=gateway();
   String base=gw.substring(0,gw.lastIndexOf('.')+1);
   ExecutorService ex=Executors.newFixedThreadPool(32);
   java.util.concurrent.atomic.AtomicInteger cnt=new java.util.concurrent.atomic.AtomicInteger(0);
   CountDownLatch latch=new CountDownLatch(254);
   for(int i=1;i<=254;i++){
    final String ip=base+i;
    ex.execute(()->{
     try{if(java.net.InetAddress.getByName(ip).isReachable(350))cnt.incrementAndGet();}
     catch(Exception e){}
     latch.countDown();});}
   latch.await(6,TimeUnit.SECONDS);ex.shutdownNow();
   return cnt.get();
  }catch(Exception e){return -1;}}
 int ping(String host){
  try{
   java.lang.Process p=Runtime.getRuntime().exec("/system/bin/ping -c 1 -W 1 "+host);
   BufferedReader r=new BufferedReader(new InputStreamReader(p.getInputStream()));
   String line;
   while((line=r.readLine())!=null){
    int i=line.indexOf("time=");
    if(i>=0){String s=line.substring(i+5);int j=s.indexOf(" ");
     return (int)Double.parseDouble(s.substring(0,j));}}
   p.waitFor();
  }catch(Exception e){}
  return 999;}
 int signal(){
  try{
   WifiManager w=(WifiManager)getApplicationContext().getSystemService(WIFI_SERVICE);
   return w.getConnectionInfo().getRssi();
  }catch(Exception e){return 0;}}
 int temp(){
  try{
   Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
   return i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,0)/10;
  }catch(Exception e){return 0;}}
 void save(){
  getSharedPreferences("z",MODE_PRIVATE).edit()
   .putInt("n",n).putInt("sp",sp).putInt("mx",mx)
   .putInt("mn",mn==9999?0:mn).putLong("sum",sum)
   .putInt("tmax",tmax).apply();}
 String chart(){
  String[] b={"▁","▂","▃","▄","▅","▆","▇","█"};String s="";
  for(int v:hist){int i=v/20;if(i>7)i=7;s+=b[i];}
  return s;}
 TextView tv(String t,int size,int color){
  TextView v=new TextView(this);v.setText(t);v.setTextSize(size);
  v.setTextColor(color);v.setTypeface(Typeface.DEFAULT_BOLD);
  v.setGravity(Gravity.CENTER);return v;}
 public int onStartCommand(Intent i,int f,int id){
  if(Build.VERSION.SDK_INT>=26){
   NotificationChannel c=new NotificationChannel("z","z",NotificationManager.IMPORTANCE_LOW);
   getSystemService(NotificationManager.class).createNotificationChannel(c);
   startForeground(1,new Notification.Builder(this,"z")
    .setContentTitle("زهايمر كيمنك").setContentText("فحص البنك شغال")
    .setSmallIcon(android.R.drawable.presence_online).build());}
  float d=getResources().getDisplayMetrics().density;
  if(box==null){
   wm=(WindowManager)getSystemService(WINDOW_SERVICE);
   box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
   box.setPadding((int)(16*d),(int)(10*d),(int)(16*d),(int)(12*d));
   android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
   g.setColor(Color.argb(225,0,0,0));g.setCornerRadius(24*d);
   g.setStroke((int)(2*d),Color.rgb(60,255,120));box.setBackground(g);
   title=tv("ZHAIMER GAMING  ⠿",15,Color.rgb(120,255,140));
   main=tv("البنك: يفحص...",26,Color.WHITE);
   chart=tv("",20,Color.rgb(120,255,140));
   info=tv("يفحص الشبكة...",15,Color.rgb(255,220,80));
   verdict=tv("يفحص... انتظر",16,Color.rgb(120,255,140));
   box.addView(title);box.addView(main);box.addView(chart);
   box.addView(info);box.addView(verdict);
   final WindowManager.LayoutParams p=new WindowManager.LayoutParams(
    (int)(300*d),-2,Build.VERSION.SDK_INT>=26?2038:2002,8,-3);
   p.gravity=Gravity.TOP|Gravity.CENTER_HORIZONTAL;p.y=(int)(50*d);
   wm.addView(box,p);
   title.setOnTouchListener(new View.OnTouchListener(){
    int sx,sy;float tx,ty;
    public boolean onTouch(View v,MotionEvent e){
     if(e.getAction()==MotionEvent.ACTION_DOWN){
      sx=p.x;sy=p.y;tx=e.getRawX();ty=e.getRawY();return true;}
     if(e.getAction()==MotionEvent.ACTION_MOVE){
      p.x=sx+(int)(e.getRawX()-tx);p.y=sy+(int)(e.getRawY()-ty);
      wm.updateViewLayout(box,p);return true;}
     return true;}});}
  run=true;
  new Thread(()->{
   while(run){if(isWifi()){int v=ping(gateway());if(v<900)rou=v;}
    try{Thread.sleep(700);}catch(Exception e){}}}).start();
  new Thread(()->{
   while(run){if(isWifi())dev=countDevices();
    try{Thread.sleep(60000);}catch(Exception e){}}}).start();
  new Thread(()->{
   Boolean lastWifi=null;
   while(run){
    int net=ping("8.8.8.8");
    boolean wifi=isWifi();
    if(lastWifi==null||lastWifi!=wifi){hist.clear();lastWifi=wifi;}
    int sig=wifi?signal():cellSignal();
    int tp=temp();if(tp>tmax)tmax=tp;
    if(net<900){
     n++;sum+=net;if(net<mn)mn=net;if(net>mx)mx=net;if(net>100)sp++;save();
     hist.add(net);if(hist.size()>16)hist.remove(0);
     int up=0;long s2=0;int lo=9999,hi=0;
     for(int x:hist){if(x>100)up++;s2+=x;if(x<lo)lo=x;if(x>hi)hi=x;}
     int avg=(int)(s2/hist.size());
     String st;int col;
     if(hist.size()<8){st="يفحص... انتظر";col=Color.rgb(120,255,140);}
     else if(wifi&&sig!=0&&sig<-72&&sig>-120){st="الاشارة ضعيفة، قرّب من الراوتر";col=Color.RED;}
     else if(wifi&&rou<900&&rou>60){st="الخلل واي فاي، قرّب من الراوتر";col=Color.RED;}
     else if(!wifi&&sig!=0&&sig<-110){st="اشارة البيانات ضعيفة";col=Color.RED;}
     else if(up>=2&&wifi&&dev>=5){st="الخط مشغول، اجهزة هواي على الراوتر";col=Color.RED;}
     else if(up>=2&&wifi){st="الخلل برة الراوتر، الخط متذبذب";col=Color.RED;}
     else if(up>=2){st="متذبذب، يعبر المية";col=Color.RED;}
     else if(avg<=60){st="صح، مضبوط";col=Color.rgb(120,255,140);}
     else if(avg<=80&&hi-lo<=25){st="مستقر، يصلح للعب";col=Color.rgb(120,255,140);}
     else if(avg<=80){st="مشكوك بي";col=Color.rgb(255,220,80);}
     else if(avg<=100){st="عالي";col=Color.rgb(255,160,60);}
     else{st="مو مضبوط";col=Color.RED;}
     String m="البنك: "+net, ch=chart();
     String inf=wifi
      ?"راوتر: "+(rou>=900?"..":rou)+"  اشارة: "+(sig==0||sig<=-120?"..":sig)
       +"  اجهزة: "+(dev<0?"يعد...":dev)+"  حرارة: "+tp
      :"بيانات"+gen()+"   قوة: "+(sig==0?"..":sig)+"   حرارة: "+tp;
     h.post(()->{main.setText(m);chart.setText(ch);info.setText(inf);
      verdict.setText(st);verdict.setTextColor(col);});}
    else{
     h.post(()->{main.setText("البنك: ماكو رد");
      verdict.setText("تأكد النت شغال");verdict.setTextColor(Color.RED);});}
    try{Thread.sleep(500);}catch(Exception e){}
   }}).start();
  return START_STICKY;}
 public void onDestroy(){run=false;if(box!=null)wm.removeView(box);super.onDestroy();}
}
