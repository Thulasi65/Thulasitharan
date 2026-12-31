package com.thulasi.aiagent;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Calendar;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.provider.Settings;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;
    private SpeechRecognizer recognizer;

    public class VoiceBridge {
        @JavascriptInterface public void startVoice() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
                    sendError("mic permission kodu, apram marupadiyum tap pannu");
                    return;
                }
                startListening();
            });
        }

        @JavascriptInterface public void openApp(String name) {
            runOnUiThread(() -> {
                try {
                    Intent i = null;
                    switch (name) {
                        case "youtube": i = getPackageManager().getLaunchIntentForPackage("com.google.android.youtube"); break;
                        case "instagram": i = getPackageManager().getLaunchIntentForPackage("com.instagram.android"); break;
                        case "whatsapp": i = getPackageManager().getLaunchIntentForPackage("com.whatsapp"); break;
                        case "chrome": i = getPackageManager().getLaunchIntentForPackage("com.android.chrome"); break;
                        case "camera": i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE); break;
                        case "settings": i = new Intent(Settings.ACTION_SETTINGS); break;
                        case "files": i = new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS); break;
                    }
                    if (i == null && name.equals("youtube")) i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com"));
                    if (i == null) { Toast.makeText(MainActivity.this, name+" app phone-la illa", Toast.LENGTH_SHORT).show(); return; }
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, name+" open panna mudiyala", Toast.LENGTH_SHORT).show();
                }
            });
        }
        @JavascriptInterface public void setReminder(int hour, int minute) {
            runOnUiThread(() -> {
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 2);
                }
                getSharedPreferences("reminder", MODE_PRIVATE).edit().putInt("hour",hour).putInt("minute",minute).apply();
                Calendar c = Calendar.getInstance();
                c.set(Calendar.HOUR_OF_DAY,hour); c.set(Calendar.MINUTE,minute); c.set(Calendar.SECOND,0);
                if (c.getTimeInMillis() <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR,1);
                Intent ri = new Intent(MainActivity.this, ReminderReceiver.class);
                PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this,1,ri,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                am.setRepeating(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), AlarmManager.INTERVAL_DAY, pi);
                Toast.makeText(MainActivity.this, "Daily reminder set "+hour+":"+String.format("%02d",minute), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void sendResult(String text) {
        web.evaluateJavascript("window.onVoiceResult && onVoiceResult(" + JSONObject.quote(text) + ")", null);
    }
    private void sendError(String err) {
        web.evaluateJavascript("window.onVoiceError && onVoiceError(" + JSONObject.quote(err) + ")", null);
    }

    private void startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            sendError("phone-la voice recognition illa");
            return;
        }
        if (recognizer != null) recognizer.destroy();
        recognizer = SpeechRecognizer.createSpeechRecognizer(this);
        recognizer.setRecognitionListener(new RecognitionListener() {
            public void onReadyForSpeech(Bundle p) {}
            public void onBeginningOfSpeech() {}
            public void onRmsChanged(float v) {}
            public void onBufferReceived(byte[] b) {}
            public void onEndOfSpeech() {}
            public void onError(int e) { sendError("code " + e); }
            public void onResults(Bundle results) {
                ArrayList<String> list = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (list != null && !list.isEmpty()) sendResult(list.get(0));
                else sendError("puriyala, marupadiyum pesunga");
            }
            public void onPartialResults(Bundle p) {}
            public void onEvent(int t, Bundle p) {}
        });
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ta-IN");
        i.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        recognizer.startListening(i);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new VoiceBridge(), "AndroidVoice");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
    }

    @Override protected void onDestroy() {
        if (recognizer != null) recognizer.destroy();
        super.onDestroy();
    }
}
