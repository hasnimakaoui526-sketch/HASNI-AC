package com.hasni.ac;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.ConsumerIrManager;

/** Sends the extracted AUX 1 power-off frame when the sleep timer expires. */
public class SleepTimerReceiver extends BroadcastReceiver {
    private static final String PREFS = "hasni_ac_state";

    @Override
    public void onReceive(Context context, android.content.Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String result;
        boolean sent = false;
        try {
            ConsumerIrManager ir = (ConsumerIrManager)
                    context.getSystemService(Context.CONSUMER_IR_SERVICE);
            if (ir == null || !ir.hasIrEmitter()) {
                throw new IllegalStateException("مرسل IR غير متاح عند انتهاء المؤقت");
            }
            ir.transmit(Aux1Protocol.CARRIER_HZ, Aux1Protocol.power(false));
            result = "انتهى مؤقت النوم وأُرسل أمر إيقاف AUX 1.";
            sent = true;
        } catch (Exception e) {
            result = "انتهى المؤقت لكن تعذر إرسال الإيقاف: " +
                    (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
        }

        prefs.edit()
                .putBoolean("power", false)
                .putBoolean("sleep_triggered", true)
                .putString("sleep_result", result)
                .putBoolean("sleep_last_sent", sent)
                .remove("sleep_end")
                .apply();
    }
}
