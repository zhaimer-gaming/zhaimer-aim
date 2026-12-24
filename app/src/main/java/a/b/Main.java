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
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(s);
        v.setTextColor(c);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.CENTER);
        v.setPadding(20, 14, 20, 14);
        return v;
    }

    Button btn(String t, int bg) {
        Button b = new Button(this);
        b.setText(t);
        b.setTextSize(22);
        b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        android.graphics.drawable.GradientDrawable g =
            new android.graphics.drawable.GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(45);
        g.setStroke(3, Color.rgb(255, 210, 0));
        b.setBackground(g);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 165);
        p.setMargins(45, 22, 45, 22);
        b.setLayoutParams(p);
        return b;
    }

    LinearLayout screen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(30, 70, 30, 50);
        ScrollView sc = new ScrollView(this);
        sc.addView(root);
        setContentView(sc);
        return root;
    }

    void home() {
        LinearLayout root = screen();
        root.addView(tv("🐯", 90, Color.WHITE));
        root.addView(tv("Z", 70, Color.rgb(255, 210, 0)));
        root.addView(tv("زهايمر", 48, Color.WHITE));
        root.addView(tv("ZHAIMER GAMING", 22, Color.rgb(255, 210, 0)));
        root.addView(tv("تعديل حساسية كلوز مواجهة", 30, Color.WHITE));

        Button enter = btn("دخول", Color.rgb(190, 0, 0));
        enter.setOnClickListener(v -> choose());
        root.addView(enter);

        Button tik = btn("صفحتي على TikTok", Color.rgb(25, 25, 25));
        tik.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.tiktok.com/@xi0il7")));
            } catch (Exception e) {
                Toast.makeText(this, "ما انفتح التيك توك", Toast.LENGTH_LONG).show();
            }
        });
        root.addView(tik);
    }

    void choose() {
        LinearLayout root = screen();
        root.addView(tv("زهايمر", 42, Color.WHITE));
        root.addView(tv("اختار نوع المواجهة", 30, Color.rgb(255, 210, 0)));

        Button close = btn("كلوز مواجهة قريبة", Color.rgb(190, 0, 0));
        close.setOnClickListener(v -> mode("كلوز مواجهة قريبة"));
        root.addView(close);

        Button far = btn("مواجهة بعيدة", Color.rgb(20, 70, 160));
        far.setOnClickListener(v -> mode("مواجهة بعيدة"));
        root.addView(far);

        Button back = btn("رجوع", Color.rgb(45, 45, 45));
        back.setOnClickListener(v -> home());
        root.addView(back);
    }

    void mode(String name) {
        LinearLayout root = screen();
        root.addView(tv(name, 36, Color.rgb(255, 210, 0)));
        root.addView(tv("هنا راح نخلي إدخال حساسيتك الحالية\nوتشغيل مربع الفحص فوق اللعبة", 24, Color.WHITE));

        Button back = btn("رجوع", Color.rgb(45, 45, 45));
        back.setOnClickListener(v -> choose());
        root.addView(back);
    }

    protected void onCreate(Bundle s) {
        super.onCreate(s);
        home();
    }
}
