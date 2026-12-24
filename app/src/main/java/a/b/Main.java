package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
public class Main extends Activity{
 LinearLayout root;EditText eMax,eStable,eMin;TextView result;
 Button btn(String t){
  Button b=new Button(this);b.setText(t);b.setTextSize(20);
  b.setTextColor(Color.BLACK);b.setTypeface(Typeface.DEFAULT_BOLD);
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
  g.setColor(Color.rgb(255,210,0));g.setCornerRadius(40);b.setBackground(g);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,150);
  p.setMargins(40,18,40,18);b.setLayoutParams(p);return b;}
 TextView tv(String t,int s,int c){
  TextView v=new TextView(this);v.setText(t);v.setTextSize(s);
  v.setTextColor(c);v.setTypeface(Typeface.DEFAULT_BOLD);
  v.setGravity(Gravity.CENTER);v.setPadding(30,16,30,16);return v;}
 EditText field(String hint){
  EditText e=new EditText(this);e.setHint(hint);e.setTextSize(20);
  e.setTextColor(Color.WHITE);e.setHintTextColor(Color.GRAY);
  e.setInputType(2);e.setGravity(Gravity.CENTER);
  android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
  g.setColor(Color.rgb(30,30,30));g.setCornerRadius(30);
  g.setStroke(2,Color.rgb(255,210,0));e.setBackground(g);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,140);
  p.setMargins(40,12,40,12);e.setLayoutParams(p);return e;}
 void entry(){
  root.removeAllViews();
  ImageView img=new ImageView(this);
  int id=getResources().getIdentifier("zhaimer_logo","drawable",getPackageName());
  if(id!=0)img.setImageResource(id);
  LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(520,520);
  ip.gravity=Gravity.CENTER;ip.setMargins(0,120,0,20);img.setLayoutParams(ip);
  root.addView(img);
  root.addView(tv("زهايمر كيمنك",36,Color.rgb(255,210,0)));
  root.addView(tv("ZHAIMER GAMING",20,Color.WHITE));
  root.addView(tv("فحص البنك اثناء اللعب",18,Color.rgb(120,255,140)));
  Button in=btn("دخول");
  in.setOnClickListener(v->inside());
  root.addView(in);}
 void inside(){
  root.removeAllViews();
  ScrollView sc=new ScrollView(this);
  LinearLayout l=new LinearLayout(this);l.setOrientation(1);
  sc.addView(l);root.addView(sc);
  l.addView(tv("فحص البنك اثناء اللعب",26,Color.rgb(255,210,0)));
  Button start=btn("ابدأ فحص البنك");
  start.setOnClickListener(v->{
   if(!Settings.canDrawOverlays(this)){
    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
     Uri.parse("package:"+getPackageName())));return;}
   getSharedPreferences("z",MODE_PRIVATE).edit().clear().apply();
   startService(new Intent(this,Over.class));});
  l.addView(start);
  Button stop=btn("ايقاف الفحص");
  stop.setOnClickListener(v->stopService(new Intent(this,Over.class)));
  l.addView(stop);
  l.addView(tv("خلصت المباراة؟ اكتب بنك اللعبة الي شفته",18,Color.WHITE));
  eMax=field("اعلى بنك وصل عندك");l.addView(eMax);
  eStable=field("استقر على شكد");l.addView(eStable);
  eMin=field("اقل بنك نزل");l.addView(eMin);
  Button res=btn("طلع النتيجة والاصلاح");
  result=tv("",19,Color.rgb(120,255,140));
  res.setOnClickListener(v->analyze());
  l.addView(res);l.addView(result);}
 int num(EditText e){
  try{return Integer.parseInt(e.getText().toString().trim());}
  catch(Exception ex){return -1;}}
 void analyze(){
  int mx=num(eMax),st=num(eStable),mn=num(eMin);
  if(mx<0||st<0||mn<0){result.setText("اكتب الارقام الثلاثة اول");return;}
  SharedPreferences p=getSharedPreferences("z",MODE_PRIVATE);
  int n=p.getInt("n",0),sp=p.getInt("sp",0),imx=p.getInt("mx",0);
  int imn=p.getInt("mn",0),tmax=p.getInt("tmax",0);
  long sum=p.getLong("sum",0);
  if(n<5){result.setText("شغّل الفحص والعب اول، ما عدنا تسجيل");return;}
  int avg=(int)(sum/n);
  String cause,fix;
  if(tmax>=43){cause="الخلل من حرارة الجهاز";
   fix="الاصلاح: برّد الجهاز، شيل الكفر، وخفف الفريمات شوية";}
  else if(sp>=5){cause="الخلل من نتك، يصعد وينزل";
   fix="الاصلاح: قرّب من الراوتر، واذا بقى فالمزود هو السبب";}
  else if(avg>100){cause="الخلل من نتك، عالي طول الوقت";
   fix="الاصلاح: جرّب بيانات الموبايل، اذا نزل فالمزود تعبان";}
  else if(st>100){cause="نتك مضبوط، الخلل سيرفر اللعبة او الطريق اله";
   fix="الاصلاح: بدّل سيرفر اللعبة او العب بوقت اخف، لا تبدل نتك";}
  else{cause="كلشي مضبوط، بنكك صح";
   fix="العب وانت مطمئن";}
  result.setText("بنك اللعبة: اعلى "+mx+"  استقر "+st+"  اقل "+mn
   +"\nقياسنا للانترنت: معدل "+avg+"  اعلى "+imx+"  اقل "+imn
   +"\nصعدات فوك المية: "+sp+"   اعلى حرارة: "+tmax
   +"\n\n"+cause+"\n"+fix);}
 public void onCreate(Bundle b){
  super.onCreate(b);
  root=new LinearLayout(this);root.setOrientation(1);
  root.setBackgroundColor(Color.BLACK);
  setContentView(root);entry();}
}
