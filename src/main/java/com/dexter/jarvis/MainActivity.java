
package com.dexter.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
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
    private final String[][] talk = {
        {"سلام|درود", "سلام، در خدمتم"},
        {"خوبی|چطوری|حالت", "خوبم، ممنون. شما چطورید؟"},
        {"خوبم|عالیم", "خدا را شکر"},
        {"خسته ام|خستم", "کمی استراحت کنید و آب بنوشید"},
        {"ناراحتم|حالم بده", "متاسفم. اگر دوست دارید با یک نفر نزدیک صحبت کنید"},
        {"صبح بخیر", "صبح شما هم بخیر"},
        {"شب بخیر", "شب خوش، خوب بخوابید"},
        {"مرسی|ممنون|متشکرم|دمت گرم", "خواهش می‌کنم"},
        {"خداحافظ", "خدانگهدار"},
        {"اسمت|اسم تو", "اسم من جارویس است"},
        {"کی ساختت|سازنده", "دکستر من را ساخته"},
        {"چند سالته", "من تازه ساخته شده‌ام"},
        {"چه کاری|چیکار میتونی|کمک", "ساعت و تاریخ می‌گویم، برنامه باز می‌کنم و جستجو می‌کنم"},
        {"دوستت دارم", "لطف دارید"},
        {"جوک|لطیفه", "به ساعت گفتند چرا خسته‌ای؟ گفت از صبح دارم دور خودم می‌چرخم"}
    };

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
        String s = said.replace('ي', 'ی').replace('ك', 'ک').replace('\u200c', ' ');
        String answer = null;
        Intent go = null;

        if (s.contains("ساعت")) {
            answer = "ساعت " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
        } else if (s.contains("تاریخ") || s.contains("چندمه") || s.contains("امروز چند")) {
            answer = new android.icu.text.SimpleDateFormat("EEEE d MMMM y",
                    new android.icu.util.ULocale("fa_IR@calendar=persian")).format(new Date());
        } else if (s.contains("دوربین")) {
            answer = "دوربین را باز می‌کنم";
            go = new Intent("android.media.action.STILL_IMAGE_CAMERA");
        } else if (s.contains("تنظیمات")) {
            answer = "تنظیمات را باز می‌کنم";
            go = new Intent(android.provider.Settings.ACTION_SETTINGS);
        } else if (s.contains("شماره گیر") || s.contains("تماس")) {
            answer = "شماره‌گیر را باز می‌کنم";
            go = new Intent(Intent.ACTION_DIAL);
        } else if (s.contains("یوتیوب")) {
            answer = "یوتیوب را باز می‌کنم";
            go = view("https://youtube.com");
        } else if (s.contains("نقشه")) {
            answer = "نقشه را باز می‌کنم";
            go = view("geo:0,0?q=");
        } else {
            for (String[] row : talk) {
                for (String key : row[0].split("\\|")) {
                    if (answer == null && s.contains(key)) answer = row[1];
                }
            }
        }
        String topic = s.replaceAll("کیست|چیست|کیه|چیه|کی بود|چی بود|؟", "").trim();
        if (answer == null && !topic.isEmpty() && !topic.equals(s.trim())) {
            wiki(said, topic);
            return;
        }
        if (answer == null) {
            answer = "این را جستجو می‌کنم";
            go = view("https://www.google.com/search?q=" + Uri.encode(said));
        }
        if (go != null) {
            try {
                startActivity(go);
            } catch (Exception e) {
                answer = "نتوانستم بازش کنم";
            }
        }
        reply(said, answer);
    }

    private void reply(String said, String answer) {
        text.setText("شما: " + said + "\n\nجارویس: " + answer);
        tts.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "a");
    }

    private void wiki(String said, String topic) {
        text.setText("در حال جستجو...");
        new Thread(() -> {
            String r;
            try {
                java.net.HttpURLConnection c = (java.net.HttpURLConnection)
                        new java.net.URL("https://fa.wikipedia.org/api/rest_v1/page/summary/"
                        + Uri.encode(topic.replace(' ', '_'))).openConnection();
                c.setRequestProperty("User-Agent", "Jarvis/1.0");
                c.setConnectTimeout(10000);
                c.setReadTimeout(10000);
                java.util.Scanner sc = new java.util.Scanner(c.getInputStream(), "UTF-8")
                        .useDelimiter("\\A");
                r = new org.json.JSONObject(sc.next()).getString("extract");
                sc.close();
                if (r.length() > 400) r = r.substring(0, 400) + "...";
            } catch (Exception e) {
                r = "چیزی پیدا نکردم";
            }
            final String a = r;
            runOnUiThread(() -> reply(said, a));
        }).start();
    }

    private Intent view(String url) {
        return new Intent(Intent.ACTION_VIEW, Uri.parse(url));
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
