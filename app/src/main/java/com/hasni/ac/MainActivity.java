package com.hasni.ac;

import android.app.Activity;
import android.os.Bundle;
import android.hardware.ConsumerIrManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private ConsumerIrManager ir;
    private TextView status, tempView, modeView;
    private int temp = 24, mode = 0, fan = 0;
    private boolean power = false;
    private final String[] modes = {"AUTO", "COOL", "HEAT", "DRY", "FAN"};
    private final String[] fans = {"AUTO", "LOW", "MED", "HIGH"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ir = (ConsumerIrManager)getSystemService(Context.CONSUMER_IR_SERVICE);
        buildUi();
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(color); t.setGravity(Gravity.CENTER); return t;
    }
    private GradientDrawable bg(int color, int stroke) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(28);
        d.setStroke(2, stroke); return d;
    }
    private Button button(String label) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.rgb(230,190,90));
        b.setAllCaps(false); b.setBackground(bg(Color.rgb(28,28,31), Color.rgb(170,130,50)));
        return b;
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this); root.setOrientation(1);
        root.setPadding(22,28,22,28); root.setBackgroundColor(Color.rgb(9,10,13));
        scroll.addView(root); setContentView(scroll);

        TextView title = text("HASNI AC", 30, Color.rgb(224,185,91));
        title.setTypeface(Typeface.DEFAULT_BOLD); root.addView(title);
        TextView subtitle = text("تحكم بالأشعة تحت الحمراء", 14, Color.LTGRAY);
        root.addView(subtitle);

        status = text("جارٍ فحص مرسل الأشعة...", 14, Color.WHITE);
        status.setPadding(8,24,8,24); root.addView(status);
        if (ir == null || !ir.hasIrEmitter()) status.setText("هذا الهاتف لا يعلن عن مرسل IR متاح.");
        else status.setText("مرسل IR متاح على هذا الهاتف.");

        Button p = button("تشغيل / إيقاف"); p.setTextSize(20);
        p.setOnClickListener(v -> { power = !power; send(); });
        root.addView(p, new LinearLayout.LayoutParams(-1,150));

        tempView = text(temp + "°", 58, Color.WHITE);
        root.addView(tempView);
        LinearLayout temps = new LinearLayout(this); temps.setGravity(Gravity.CENTER);
        Button minus = button("−"); Button plus = button("+");
        minus.setOnClickListener(v -> { temp = Math.max(16,temp-1); update(); send(); });
        plus.setOnClickListener(v -> { temp = Math.min(30,temp+1); update(); send(); });
        temps.addView(minus,new LinearLayout.LayoutParams(130,90));
        temps.addView(plus,new LinearLayout.LayoutParams(130,90)); root.addView(temps);

        modeView = text("الوضع: " + modes[mode], 18, Color.rgb(224,185,91));
        root.addView(modeView);
        LinearLayout modeRow = new LinearLayout(this); modeRow.setGravity(Gravity.CENTER);
        Button prev = button("الوضع السابق"), next = button("الوضع التالي");
        prev.setOnClickListener(v -> { mode=(mode+4)%5; update(); send(); });
        next.setOnClickListener(v -> { mode=(mode+1)%5; update(); send(); });
        modeRow.addView(prev,new LinearLayout.LayoutParams(0,90,1));
        modeRow.addView(next,new LinearLayout.LayoutParams(0,90,1)); root.addView(modeRow);

        Button f = button("سرعة المروحة: " + fans[fan]);
        f.setOnClickListener(v -> { fan=(fan+1)%4; f.setText("سرعة المروحة: "+fans[fan]); send(); });
        root.addView(f,new LinearLayout.LayoutParams(-1,90));

        Button swing = button("Swing");
        swing.setOnClickListener(v -> status.setText("ميزة Swing تحتاج رمز AUX 1 المؤكد قبل إرسالها."));
        root.addView(swing,new LinearLayout.LayoutParams(-1,90));

        TextView note = text("ملاحظة: واجهة التحكم جاهزة، لكن مطابقة إشارات AUX 1 للمكيف RAYLAN لم تُثبت بعد. لا تعتبر إرسال الأوامر مضموناً قبل اختبارها على الجهاز.", 13, Color.LTGRAY);
        note.setPadding(12,28,12,12); root.addView(note);
    }

    private void update() {
        tempView.setText(temp+"°"); modeView.setText("الوضع: "+modes[mode]);
    }
    private void send() {
        if (ir == null || !ir.hasIrEmitter()) { status.setText("لا يوجد مرسل IR متاح."); return; }
        try {
            int[] pattern = AuxProtocol.encode(power, temp, mode, fan);
            ir.transmit(38000, pattern);
            status.setText("تم إرسال إطار IR تجريبي. توافق AUX 1 غير مؤكد.");
        } catch (Exception e) { status.setText("تعذر إرسال الأشعة: "+e.getMessage()); }
    }
}
