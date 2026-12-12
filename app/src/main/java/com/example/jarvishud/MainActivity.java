package com.example.jarvishud;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.RecognitionListener;
import android.speech.tts.TextToSpeech;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {

    WebView webView;
    SpeechRecognizer recognizer;
    TextToSpeech tts;

    String selectedLanguage = "ta-IN";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        webView.addJavascriptInterface(this, "Android");

        webView.setWebViewClient(new WebViewClient());

        webView.loadUrl("file:///android_asset/index.html");

        tts = new TextToSpeech(this,
            new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int status) {
                    if (status == TextToSpeech.SUCCESS) {
                        tts.setLanguage(new Locale("ta", "IN"));
                    }
                }
            });
    }

    @JavascriptInterface
    public void startListening(String language) {

        selectedLanguage = language;

        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (checkSelfPermission(
                    Manifest.permission.RECORD_AUDIO)
                    != PackageManager.PERMISSION_GRANTED) {

                    requestPermissions(
                        new String[]{
                            Manifest.permission.RECORD_AUDIO
                        }, 100);

                    return;
                }

                if (!SpeechRecognizer.isRecognitionAvailable(
                    MainActivity.this)) {

                    Toast.makeText(
                        MainActivity.this,
                        "Speech service unavailable",
                        Toast.LENGTH_LONG
                    ).show();

                    return;
                }

                if (recognizer != null) {
                    recognizer.destroy();
                }

                recognizer =
                    SpeechRecognizer.createSpeechRecognizer(
                        MainActivity.this);

                recognizer.setRecognitionListener(
                    new RecognitionListener() {

                    @Override
                    public void onReadyForSpeech(Bundle params) {}

                    @Override
                    public void onBeginningOfSpeech() {}

                    @Override
                    public void onRmsChanged(float rms) {}

                    @Override
                    public void onBufferReceived(byte[] buffer) {}

                    @Override
                    public void onEndOfSpeech() {}

                    @Override
                    public void onError(int error) {
                        sendResult("");
                    }

                    @Override
                    public void onResults(Bundle results) {

                        ArrayList<String> data =
                            results.getStringArrayList(
                                SpeechRecognizer.RESULTS_RECOGNITION);

                        if (data != null && !data.isEmpty()) {
                            sendResult(data.get(0));
                        }
                    }

                    @Override
                    public void onPartialResults(Bundle results) {}

                    @Override
                    public void onEvent(int type, Bundle params) {}
                });

                Intent intent =
                    new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    selectedLanguage);

                intent.putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    false);

                recognizer.startListening(intent);
            }
        });
    }

    private void sendResult(final String text) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                String safeText =
                    org.json.JSONObject.quote(text);

                webView.evaluateJavascript(
                    "window.onNativeSpeechResult(" +
                    safeText + ");",
                    null);
            }
        });
    }

    @JavascriptInterface
    public void speak(final String text,
                      final String language) {

        runOnUiThread(new Runnable() {
            @Override
            public void run() {

                if (tts == null) return;

                Locale locale = language.equals("ta-IN")
                    ? new Locale("ta", "IN")
                    : new Locale("en", "IN");

                tts.setLanguage(locale);

                tts.speak(
                    text,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "JARVIS");
            }
        });
    }

    @Override
    public void onDestroy() {

        if (recognizer != null) {
            recognizer.destroy();
        }

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }

        super.onDestroy();
    }
                  }
