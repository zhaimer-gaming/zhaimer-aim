package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;

public class Main extends Activity {

    TextView tv(String t, int s, int c) {
        TextView v = 
        new TextView(this);
        v.setText(t);
        v.setTextSize(s);
        v.setTextColor(c);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.CENTER);
        v.setPadding(20, 18, 20, 18);
        return v;
    }

    Button btn(String t) {
        Button b = new Button(this);
        b.setText(t);
        b.setTextSize(24);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 170);
        p.setMargins(40, 25, 40, 25);
        b.setLayoutParams(p);
        return b;
    }

    LinearLayout screen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(30, 80, 30, 50);
        ScrollView sc = new ScrollView(this);
        sc.addView(root);
        setContentView(sc);
        return root;
    }

    void home() {
        LinearLayout root = screen();
        root.addView(tv("Z", 80, Color.YELLOW));
        root.addView(tv("زهايمر", 50, Color.WHITE));
        root.addView(tv("ZHAIMER GAMING", 22, Color.YELLOW));
        root.addView(tv("تعديل حساسية كلوز مواجهة", 30, Color.WHITE));

        Button enter = btn("دخول");
        enter.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { choose(); }
        });
        root.addView(enter);

        Button tik = btn("صفحتي على TikTok");
        tik.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://www.tiktok.com/@xi0il7")));
                } catch (Exception e) {
                    Toast.makeText(Main.this, "ما انفتح التيك توك", Toast.LENGTH_LONG).show();
                }
            }
        });
        root.addView(tik);
    }

    void choose() {
        LinearLayout root = screen();
        root.addView(tv("زهايمر", 44, Color.WHITE));
        root.addView(tv("اختار نوع المواجهة", 30, Color.YELLOW));

        Button close = btn("كلوز مواجهة قريبة");
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mode("كلوز مواجهة قريبة"); }
        });
        root.addView(close);

        Button far = btn("مواجهة بعيدة");
        far.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mode("مواجهة بعيدة"); }
        });
        root.addView(far);

        Button back = btn("رجوع");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { home(); }
        });
        root.addView(back);
    }

    void mode(String name) {
        LinearLayout root = screen();
        root.addView(tv(name, 36, Color.YELLOW));
        root.addView(tv("هنا نخلي إدخال حساسيتك الحالية وتشغيل مربع الفحص", 24, Color.WHITE));

        Button back = btn("رجوع");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { choose(); }
        });
        root.addView(back);
    }

    public void onCreate(Bundle s) {
        super.onCreate(s);
        home();
    }
}
