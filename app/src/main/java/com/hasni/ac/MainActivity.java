package com.hasni.ac;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/*
 * HASNI AC - Arabic IR controller.
 * The AUX frame layout is adapted from the GPL-2.0 AUXHeatpumpIR protocol
 * implementation (Toni A, arduino-heatpumpir); see LICENSE and README.
 * Changed for Android ConsumerIrManager on 2026-12-28.
 */
public class MainActivity extends Activity {
    private static final int GOLD = Color.rgb(224, 185, 91);
    private static final int DARK = Color.rgb(9, 10, 13);
    private static final int PANEL = Color.rgb(25, 25, 29);
    private static final int MUTED = Color.rgb(165, 165, 170);
    private static final String PREFS = "hasni_ac_state";

    private ConsumerIrManager ir;
    private SharedPreferences prefs;
    private TextView statusView;
    private TextView temperatureView;
    private Button powerButton;
    private Button[] modeButtons = new Button[5];
    private Button[] fanButtons = new Button[4];
    private Button swingVButton;
    private Button swingHButton;

    private int temperature = 24;
    // AUXHeatpumpIR codes: AUTO, COOL, HEAT, DRY, FAN
    private int mode = 1;
    // AUXHeatpumpIR codes: AUTO, FAN1, FAN2, FAN3
    private int fan = 0;
    private boolean power = false;
    private boolean swingV = false;
    private boolean swingH = false;

    private final String[] modeNames = {"تلقائي", "تبريد", "تدفئة", "تجفيف", "مروحة"};
    private final String[] fanNames = {"تلقائي", "منخفض", "متوسط", "عالٍ"};

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(DARK);
        getWindow().setNavigationBarColor(DARK);
        ir = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadState();
        buildUi();
        refreshUi();
        showInitialStatus();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable shape(int fill, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setIncludeFontPadding(true);
        return t;
    }

    private Button makeButton(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setTextColor(GOLD);
        b.setAllCaps(false);
        b.setMinHeight(dp(48));
        b.setPadding(dp(8), dp(5), dp(8), dp(5));
        b.setBackground(shape(PANEL, Color.rgb(112, 86, 39)));
        return b;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    private LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int width, int height, int margin) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height);
        p.setMargins(dp(margin), dp(margin), dp(margin), dp(margin));
        return p;
    }

    private void addSection(LinearLayout root, String heading) {
        TextView h = text(heading, 17, GOLD, true);
        h.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        h.setPadding(dp(4), dp(12), dp(4), dp(5));
        root.addView(h, lp(-1, -2, 2));
    }

    private void addButtonRow(LinearLayout root, Button[] buttons) {
        LinearLayout row = horizontal();
        for (Button b : buttons) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1f);
            p.setMargins(dp(3), dp(4), dp(3), dp(4));
            row.addView(b, p);
        }
        root.addView(row, lp(-1, -2, 0));
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(DARK);

        LinearLayout root = vertical();
        root.setPadding(dp(18), dp(18), dp(18), dp(22));
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("RAYLAN  •  RAC-XA-T1 12K", 13, MUTED, true);
        root.addView(brand, lp(-1, -2, 2));

        TextView title = text("HASNI AC", 32, GOLD, true);
        title.setLetterSpacing(0.08f);
        root.addView(title, lp(-1, -2, 2));

        TextView subtitle = text("جهاز تحكم بالأشعة تحت الحمراء", 14, Color.WHITE, false);
        root.addView(subtitle, lp(-1, -2, 2));

        statusView = text("", 13, MUTED, false);
        statusView.setBackground(shape(PANEL, Color.rgb(60, 54, 40)));
        statusView.setPadding(dp(12), dp(12), dp(12), dp(12));
        root.addView(statusView, lp(-1, -2, 12));

        powerButton = makeButton("تشغيل المكيف");
        powerButton.setTextSize(19);
        powerButton.setMinHeight(dp(64));
        powerButton.setOnClickListener(v -> {
            power = !power;
            saveState();
            refreshUi();
            transmitState();
        });
        root.addView(powerButton, lp(-1, dp(66), 8));

        addSection(root, "درجة الحرارة");
        LinearLayout temperatureRow = horizontal();
        Button minus = makeButton("−");
        Button plus = makeButton("+");
        temperatureView = text(temperature + "°", 48, Color.WHITE, true);
        temperatureRow.addView(minus, new LinearLayout.LayoutParams(dp(76), dp(60)));
        temperatureRow.addView(temperatureView, new LinearLayout.LayoutParams(0, dp(74), 1f));
        temperatureRow.addView(plus, new LinearLayout.LayoutParams(dp(76), dp(60)));
        root.addView(temperatureRow, lp(-1, -2, 0));
        minus.setOnClickListener(v -> {
            if (temperature > 16) {
                temperature--;
                saveState();
                refreshUi();
                transmitState();
            }
        });
        plus.setOnClickListener(v -> {
            if (temperature < 30) {
                temperature++;
                saveState();
                refreshUi();
                transmitState();
            }
        });

        addSection(root, "وضع التشغيل");
        Button[] rowOne = new Button[3];
        Button[] rowTwo = new Button[2];
        for (int i = 0; i < modeButtons.length; i++) {
            final int selected = i;
            modeButtons[i] = makeButton(modeNames[i]);
            modeButtons[i].setOnClickListener(v -> {
                mode = selected;
                saveState();
                refreshUi();
                transmitState();
            });
        }
        rowOne[0] = modeButtons[0];
        rowOne[1] = modeButtons[1];
        rowOne[2] = modeButtons[2];
        rowTwo[0] = modeButtons[3];
        rowTwo[1] = modeButtons[4];
        addButtonRow(root, rowOne);
        addButtonRow(root, rowTwo);

        addSection(root, "سرعة المروحة");
        Button[] allFans = new Button[4];
        for (int i = 0; i < fanButtons.length; i++) {
            final int selected = i;
            fanButtons[i] = makeButton(fanNames[i]);
            fanButtons[i].setOnClickListener(v -> {
                fan = selected;
                saveState();
                refreshUi();
                transmitState();
            });
            allFans[i] = fanButtons[i];
        }
        addButtonRow(root, allFans);

        addSection(root, "اتجاه الهواء");
        swingVButton = makeButton("");
        swingHButton = makeButton("");
        swingVButton.setOnClickListener(v -> {
            swingV = !swingV;
            saveState();
            refreshUi();
            transmitState();
        });
        swingHButton.setOnClickListener(v -> {
            swingH = !swingH;
            saveState();
            refreshUi();
            transmitState();
        });
        addButtonRow(root, new Button[]{swingVButton, swingHButton});

        TextView footer = text(
                "ملف الإرسال: AUX 1 — YKR-N/002E / YKR-P/002E\n" +
                "الهاتف يرسل الأمر عبر IR ولا يستطيع قراءة حالة المكيف أو تأكيد استقباله. " +
                "توافق هذا الملف مع نسخة RAYLAN يحتاج اختبار الاستجابة الفعلية.",
                12, MUTED, false);
        footer.setPadding(dp(10), dp(14), dp(10), dp(14));
        root.addView(footer, lp(-1, -2, 12));
    }

    private void loadState() {
        temperature = prefs.getInt("temperature", 24);
        mode = prefs.getInt("mode", 1);
        fan = prefs.getInt("fan", 0);
        power = prefs.getBoolean("power", false);
        swingV = prefs.getBoolean("swing_v", false);
        swingH = prefs.getBoolean("swing_h", false);
        temperature = Math.max(16, Math.min(30, temperature));
        mode = Math.max(0, Math.min(4, mode));
        fan = Math.max(0, Math.min(3, fan));
    }

    private void saveState() {
        prefs.edit()
                .putInt("temperature", temperature)
                .putInt("mode", mode)
                .putInt("fan", fan)
                .putBoolean("power", power)
                .putBoolean("swing_v", swingV)
                .putBoolean("swing_h", swingH)
                .apply();
    }

    private void refreshUi() {
        temperatureView.setText(temperature + "°");
        powerButton.setText(power ? "إيقاف المكيف" : "تشغيل المكيف");
        powerButton.setTextColor(power ? Color.WHITE : GOLD);
        powerButton.setBackground(shape(
                power ? Color.rgb(98, 50, 36) : Color.rgb(49, 42, 25),
                power ? Color.rgb(220, 120, 75) : GOLD));
        for (int i = 0; i < modeButtons.length; i++) {
            modeButtons[i].setTextColor(i == mode ? Color.BLACK : GOLD);
            modeButtons[i].setBackground(shape(
                    i == mode ? GOLD : PANEL,
                    i == mode ? GOLD : Color.rgb(112, 86, 39)));
        }
        for (int i = 0; i < fanButtons.length; i++) {
            fanButtons[i].setTextColor(i == fan ? Color.BLACK : GOLD);
            fanButtons[i].setBackground(shape(
                    i == fan ? GOLD : PANEL,
                    i == fan ? GOLD : Color.rgb(112, 86, 39)));
        }
        swingVButton.setText("رأسي: " + (swingV ? "متأرجح" : "ثابت"));
        swingHButton.setText("أفقي: " + (swingH ? "متأرجح" : "ثابت"));
        swingVButton.setTextColor(swingV ? Color.BLACK : GOLD);
        swingHButton.setTextColor(swingH ? Color.BLACK : GOLD);
        swingVButton.setBackground(shape(swingV ? GOLD : PANEL, GOLD));
        swingHButton.setBackground(shape(swingH ? GOLD : PANEL, GOLD));
    }

    private boolean supportsCarrier(int frequencyHz) {
        if (ir == null || !ir.hasIrEmitter()) return false;
        try {
            ConsumerIrManager.CarrierFrequencyRange[] ranges = ir.getCarrierFrequencies();
            if (ranges == null) return false;
            for (ConsumerIrManager.CarrierFrequencyRange range : ranges) {
                if (frequencyHz >= range.getMinFrequency()
                        && frequencyHz <= range.getMaxFrequency()) return true;
            }
        } catch (Exception ignored) {
            return false;
        }
        return false;
    }

    private void showInitialStatus() {
        if (ir == null || !ir.hasIrEmitter()) {
            statusView.setText("مرسل الأشعة تحت الحمراء غير متاح في الهاتف.");
        } else if (!supportsCarrier(AuxProtocol.CARRIER_HZ)) {
            statusView.setText("مرسل IR موجود، لكن الهاتف لا يعلن دعماً لتردد 38 kHz المطلوب لهذا الملف.");
        } else {
            statusView.setText("مرسل IR متاح • تردد 38 kHz مدعوم • اضغط زر التشغيل للإرسال.");
        }
    }

    private void transmitState() {
        if (ir == null || !ir.hasIrEmitter()) {
            statusView.setText("فشل الإرسال: لا يوجد مرسل IR متاح.");
            return;
        }
        if (!supportsCarrier(AuxProtocol.CARRIER_HZ)) {
            statusView.setText("فشل الإرسال: تردد 38 kHz غير مدعوم أو غير معلن من الهاتف.");
            return;
        }
        try {
            int[] pattern = AuxProtocol.encode(
                    power, temperature, mode, fan, swingV, swingH);
            ir.transmit(AuxProtocol.CARRIER_HZ, pattern);
            statusView.setText("تم تمرير أمر الأشعة إلى مرسل الهاتف. هذا لا يؤكد أن المكيف استقبله.");
        } catch (SecurityException e) {
            statusView.setText("رفض أندرويد الإرسال بسبب صلاحية TRANSMIT_IR. أعد تثبيت هذه النسخة.");
        } catch (Exception e) {
            statusView.setText("فشل إرسال الأشعة: " +
                    (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
        }
    }
}
