package com.dexter.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextToSpeech tts;
    private TextView text;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        text = new TextView(this);
        text.setTextSize(22);
        text.setGravity(Gravity.CENTER);
        text.setText("سلام، من جارویس هستم");
        Button button = new Button(this);
        button.setText("🎤 صحبت کن");
        button.setOnClickListener(v -> listen());
        box.addView(text);
        box.addView(button);
        setContentView(box);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("fa", "IR"));
            }
        });
    }

    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR");
        try {
            startActivityForResult(i, 1);
        } catch (Exception e) {
            text.setText("تشخیص گفتار روی این گوشی فعال نیست");
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 1 || result != RESULT_OK || data == null) return;
        ArrayList<String> words =
                data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        if (words == null || words.isEmpty()) return;
        String said = words.get(0);
        String answer = "هنوز این را بلد نیستم";
        if (said.contains("سلام")) answer = "سلام، در خدمتم";
        else if (said.contains("ساعت")) answer = "ساعت "
                + new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        else if (said.contains("اسم")) answer = "اسم من جارویس است";
        text.setText("شما: " + said + "\n\nجارویس: " + answer);
        tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "a");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
