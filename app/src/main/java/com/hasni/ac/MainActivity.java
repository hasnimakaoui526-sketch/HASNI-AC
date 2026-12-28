package com.hasni.ac;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.ConsumerIrManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * HASNI AC - AUX 1 remote profile for RAYLAN RAC-XA-T1 12K.
 * Every supported control sends the matching original AUX 1 timing array.
 */
public class MainActivity extends Activity {
    private static final int GOLD = Color.rgb(224, 185, 91);
    private static final int DARK = Color.rgb(9, 10, 13);
    private static final int PANEL = Color.rgb(25, 25, 29);
    private static final int MUTED = Color.rgb(165, 165, 170);
    private static final String PREFS = "hasni_ac_state";
    private static final int SLEEP_REQUEST_CODE = 5101;

    private ConsumerIrManager ir;
    private SharedPreferences prefs;
    private TextView statusView;
    private TextView temperatureView;
    private TextView sleepStatusView;
    private Button powerButton;
    private Button[] modeButtons = new Button[2];
    private Button[] fanButtons = new Button[4];
    private Button sleepButton;

    private int temperature = 24;
    private int mode = Aux1Protocol.MODE_COOL;
    private int fan = Aux1Protocol.FAN_AUTO;
    private boolean power = false;

    private final String[] modeNames = {"تبريد", "تدفئة"};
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

    @Override
    protected void onResume() {
        super.onResume();
        if (prefs != null && statusView != null) {
            loadState();
            refreshUi();
            if (prefs.getBoolean("sleep_triggered", false)) {
                statusView.setText(prefs.getString(
                        "sleep_result", "انتهى مؤقت النوم وأُرسل أمر الإيقاف."));
                prefs.edit().putBoolean("sleep_triggered", false).apply();
            }
        }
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

        root.addView(text("RAYLAN  •  RAC-XA-T1 12K", 13, MUTED, true), lp(-1, -2, 2));
        TextView title = text("HASNI AC", 32, GOLD, true);
        title.setLetterSpacing(0.08f);
        root.addView(title, lp(-1, -2, 2));
        root.addView(text("تحكم بالأشعة تحت الحمراء • ملف AUX 1 الأصلي", 14, Color.WHITE, false),
                lp(-1, -2, 2));

        statusView = text("", 13, MUTED, false);
        statusView.setBackground(shape(PANEL, Color.rgb(60, 54, 40)));
        statusView.setPadding(dp(12), dp(12), dp(12), dp(12));
        root.addView(statusView, lp(-1, -2, 12));

        powerButton = makeButton("تشغيل المكيف");
        powerButton.setTextSize(19);
        powerButton.setMinHeight(dp(64));
        powerButton.setOnClickListener(v -> {
            boolean nextPower = !power;
            transmitPattern(Aux1Protocol.power(nextPower),
                    nextPower ? "تشغيل المكيف" : "إيقاف المكيف");
            power = nextPower;
            saveState();
            refreshUi();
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

        minus.setOnClickListener(v -> changeTemperature(-1));
        plus.setOnClickListener(v -> changeTemperature(1));

        addSection(root, "وضع التشغيل");
        Button[] modes = new Button[2];
        for (int i = 0; i < modeButtons.length; i++) {
            final int selected = (i == 0) ? Aux1Protocol.MODE_COOL : Aux1Protocol.MODE_HEAT;
            modeButtons[i] = makeButton(modeNames[i]);
            modeButtons[i].setOnClickListener(v -> {
                transmitPattern(Aux1Protocol.mode(selected),
                        selected == Aux1Protocol.MODE_COOL ? "التبريد" : "التدفئة");
                mode = selected;
                saveState();
                refreshUi();
            });
            modes[i] = modeButtons[i];
        }
        addButtonRow(root, modes);

        addSection(root, "سرعة المروحة");
        Button[] fans = new Button[4];
        for (int i = 0; i < fanButtons.length; i++) {
            final int selected = i;
            fanButtons[i] = makeButton(fanNames[i]);
            fanButtons[i].setOnClickListener(v -> {
                transmitPattern(Aux1Protocol.fan(selected), "سرعة المروحة: " + fanNames[selected]);
                fan = selected;
                saveState();
                refreshUi();
            });
            fans[i] = fanButtons[i];
        }
        addButtonRow(root, fans);

        addSection(root, "مؤقت النوم");
        sleepButton = makeButton("إيقاف المكيف تلقائياً");
        sleepButton.setOnClickListener(v -> showSleepTimer());
        root.addView(sleepButton, lp(-1, dp(54), 3));
        sleepStatusView = text("", 12, MUTED, false);
        root.addView(sleepStatusView, lp(-1, -2, 2));

        TextView note = text(
                "تم استخراج 23 إطار AUX 1 من التطبيق الأصلي: 15 درجة حرارة، تشغيل وإيقاف، تبريد وتدفئة، و4 سرعات مروحة.\n" +
                "أوامر Swing والأوضاع الأخرى غير موجودة في ملف AUX 1 المستخرج، لذلك لم أضع لها أزراراً لا تستجيب.\n" +
                "الهاتف يرسل الإشارة ولا يستطيع تأكيد استجابة المكيف من دون حساس استقبال.",
                12, MUTED, false);
        note.setPadding(dp(10), dp(14), dp(10), dp(14));
        root.addView(note, lp(-1, -2, 12));
    }

    private void changeTemperature(int delta) {
        int next = temperature + delta;
        if (!Aux1Protocol.supportsTemperature(next)) return;
        transmitPattern(Aux1Protocol.temperature(next), "ضبط الحرارة على " + next + " درجة");
        temperature = next;
        saveState();
        refreshUi();
    }

    private void transmitPattern(int[] pattern, String label) {
        if (ir == null) {
            statusView.setText("فشل الإرسال: خدمة الأشعة تحت الحمراء غير متاحة في الهاتف.");
            return;
        }
        try {
            if (!ir.hasIrEmitter()) {
                statusView.setText("فشل الإرسال: الهاتف لا يحتوي على مرسل IR متاح.");
                return;
            }
            if (pattern == null || pattern.length != 212) {
                statusView.setText("فشل الإرسال: بيانات AUX 1 غير مكتملة.");
                return;
            }
            ir.transmit(Aux1Protocol.CARRIER_HZ, pattern);
            statusView.setText("تم إرسال " + label + " عبر IR • AUX 1 • 38 kHz.");
        } catch (SecurityException e) {
            statusView.setText("رفض أندرويد الإرسال. تحقق من صلاحية TRANSMIT_IR وأعد تثبيت التطبيق.");
        } catch (IllegalArgumentException e) {
            statusView.setText("رفض مرسل الهاتف توقيتات الإشارة: " + safeMessage(e));
        } catch (Exception e) {
            statusView.setText("فشل إرسال " + label + ": " + safeMessage(e));
        }
    }

    private String safeMessage(Exception e) {
        return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
    }

    private void loadState() {
        temperature = Math.max(Aux1Protocol.MIN_TEMPERATURE,
                Math.min(Aux1Protocol.MAX_TEMPERATURE, prefs.getInt("temperature", 24)));
        mode = prefs.getInt("mode", Aux1Protocol.MODE_COOL);
        if (mode != Aux1Protocol.MODE_COOL && mode != Aux1Protocol.MODE_HEAT) {
            mode = Aux1Protocol.MODE_COOL;
        }
        fan = Math.max(Aux1Protocol.FAN_AUTO,
                Math.min(Aux1Protocol.FAN_HIGH, prefs.getInt("fan", Aux1Protocol.FAN_AUTO)));
        power = prefs.getBoolean("power", false);
    }

    private void saveState() {
        prefs.edit()
                .putInt("temperature", temperature)
                .putInt("mode", mode)
                .putInt("fan", fan)
                .putBoolean("power", power)
                .apply();
    }

    private void refreshUi() {
        if (temperatureView != null) temperatureView.setText(temperature + "°");
        if (powerButton != null) {
            powerButton.setText(power ? "إيقاف المكيف" : "تشغيل المكيف");
            powerButton.setTextColor(power ? Color.WHITE : GOLD);
            powerButton.setBackground(shape(
                    power ? Color.rgb(98, 50, 36) : Color.rgb(49, 42, 25),
                    power ? Color.rgb(220, 120, 75) : GOLD));
        }
        for (int i = 0; i < modeButtons.length; i++) {
            int buttonMode = (i == 0) ? Aux1Protocol.MODE_COOL : Aux1Protocol.MODE_HEAT;
            boolean selected = buttonMode == mode;
            modeButtons[i].setTextColor(selected ? Color.BLACK : GOLD);
            modeButtons[i].setBackground(shape(
                    selected ? GOLD : PANEL, selected ? GOLD : Color.rgb(112, 86, 39)));
        }
        for (int i = 0; i < fanButtons.length; i++) {
            fanButtons[i].setTextColor(i == fan ? Color.BLACK : GOLD);
            fanButtons[i].setBackground(shape(
                    i == fan ? GOLD : PANEL, i == fan ? GOLD : Color.rgb(112, 86, 39)));
        }

        long end = prefs.getLong("sleep_end", 0L);
        if (sleepStatusView != null && sleepButton != null) {
            if (end > System.currentTimeMillis()) {
                long minutes = Math.max(1, (end - System.currentTimeMillis() + 59999L) / 60000L);
                sleepStatusView.setText("سيُرسل أمر الإيقاف بعد " + minutes + " دقيقة.");
                sleepButton.setText("إلغاء مؤقت النوم");
            } else {
                sleepStatusView.setText("لا يوجد مؤقت نشط.");
                sleepButton.setText("إيقاف المكيف تلقائياً");
            }
        }
    }

    private PendingIntent sleepPendingIntent() {
        Intent intent = new Intent(this, SleepTimerReceiver.class);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(this, SLEEP_REQUEST_CODE, intent, flags);
    }

    private void showSleepTimer() {
        long end = prefs.getLong("sleep_end", 0L);
        if (end > System.currentTimeMillis()) {
            cancelSleepTimer();
            return;
        }
        final String[] options = {"بعد 30 دقيقة", "بعد 60 دقيقة", "بعد 90 دقيقة", "بعد 120 دقيقة"};
        final int[] minutes = {30, 60, 90, 120};
        new AlertDialog.Builder(this)
                .setTitle("مؤقت إطفاء المكيف")
                .setItems(options, (dialog, which) -> scheduleSleepTimer(minutes[which]))
                .setNeutralButton("إلغاء", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void scheduleSleepTimer(int minutes) {
        try {
            AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarm == null) throw new IllegalStateException("خدمة التنبيه غير متاحة");
            long trigger = System.currentTimeMillis() + minutes * 60L * 1000L;
            PendingIntent pending = sleepPendingIntent();
            if (Build.VERSION.SDK_INT >= 23) {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending);
            } else {
                alarm.setExact(AlarmManager.RTC_WAKEUP, trigger, pending);
            }
            prefs.edit().putLong("sleep_end", trigger).putBoolean("sleep_triggered", false).apply();
            refreshUi();
            statusView.setText("تم ضبط مؤقت النوم. سيرسل التطبيق إطار إيقاف AUX 1 بعد " + minutes + " دقيقة.");
        } catch (Exception e) {
            statusView.setText("تعذر ضبط المؤقت: " + safeMessage(e));
        }
    }

    private void cancelSleepTimer() {
        try {
            AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarm != null) alarm.cancel(sleepPendingIntent());
            prefs.edit().remove("sleep_end").apply();
            refreshUi();
            statusView.setText("تم إلغاء مؤقت النوم.");
        } catch (Exception e) {
            statusView.setText("تعذر إلغاء المؤقت: " + safeMessage(e));
        }
    }

    private void showInitialStatus() {
        if (ir == null || !ir.hasIrEmitter()) {
            statusView.setText("ملف AUX 1 محمّل، لكن مرسل الأشعة تحت الحمراء غير متاح.");
        } else {
            statusView.setText("ملف AUX 1 الأصلي محمّل • 23 إطاراً • 38 kHz • جاهز للإرسال.");
        }
    }
}
