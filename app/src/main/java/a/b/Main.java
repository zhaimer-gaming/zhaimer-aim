package a.b;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;

public class Main extends Activity {
    boolean gyro = true;
    boolean gyroChosen = false;

    TextView tv(String t, int s, int c) {
        TextView v = new TextView(this);
        v.setText(t); v.setTextSize(s); v.setTextColor(c);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.CENTER);
        v.setPadding(20, 16, 20, 16);
        return v;
    }

    Button btn(String t) {
        Button b = new Button(this);
        b.setText(t); b.setTextSize(26);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 190);
        p.setMargins(40, 28, 40, 28);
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
        try {
            InputStream in = getAssets().open(
                "934688631_2423178415201768_2732644101223709987_n.webp");
            Bitmap bmp = BitmapFactory.decodeStream(in);
            in.close();
            ImageView img = new ImageView(this);
            img.setImageBitmap(bmp);
            img.setScaleType(ImageView.ScaleType.FIT_XY);
            img.setBackgroundColor(Color.BLACK);
            img.setOnTouchListener(new View.OnTouchListener() {
                public boolean onTouch(View v, MotionEvent e) {
                    if (e.getAction() != MotionEvent.ACTION_UP) return true;
                    float x = e.getX() / v.getWidth();
                    float y = e.getY() / v.getHeight();
                    if (y > 0.57f && y < 0.66f) {
                        gyro = x < 0.5f;
                        gyroChosen = true;
                        Toast.makeText(Main.this,
                            gyro ? "اخترت جيرو" : "اخترت بدون جيرو",
                            Toast.LENGTH_SHORT).show();
                    } else if (y > 0.67f && y < 0.79f) {
                        if (!gyroChosen) {
                            Toast.makeText(Main.this,
                                "اختار جيرو لو بدون جيرو أول",
                                Toast.LENGTH_LONG).show();
                        } else {
                            choose();
                        }
                    } else if (y > 0.80f && y < 0.90f) {
                        try {
                            startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse("https://www.tiktok.com/@xi0il7")));
                        } catch (Exception ex) {
                            Toast.makeText(Main.this,
                                "ما انفتح التيك توك", Toast.LENGTH_LONG).show();
                        }
                    }
                    return true;
                }
            });
            setContentView(img);
        } catch (Throwable e) {
            LinearLayout root = screen();
            root.addView(tv("زهايمر", 50, Color.WHITE));
            root.addView(tv("ما انفتحت صورة الواجهة: " + e.toString(), 20, Color.YELLOW));
        }
    }

    void choose() {
        LinearLayout root = screen();
        root.addView(tv("زهايمر", 44, Color.WHITE));
        root.addView(tv(gyro ? "جيرو" : "بدون جيرو", 30, Color.YELLOW));
        root.addView(tv("اختار نوع المواجهة", 30, Color.WHITE));
        Button close = btn("كلوز مواجهة قريبة");
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mode("كلوز مواجهة قريبة"); }
        });
        root.addView(close);
        Button far = btn("مسافات بعيدة");
        far.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { mode("مسافات بعيدة"); }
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
        root.addView(tv(gyro ? "جيرو" : "بدون جيرو", 28, Color.WHITE));
        root.addView(tv("هنا نحط مربع الفحص وإدخال أرقامك، وبعدها الإعدادات والحل", 24, Color.WHITE));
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
