package io.github.rsaugier.visionlauncher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;

import java.util.Locale;

/** Single-button home screen that opens Guided Vision (Gemini Live with the camera). */
public class MainActivity extends Activity implements SessionWatcher.Listener {

    private static final String TAG = "VisionLauncher";

    /**
     * Target of Gemini's Guided Vision accessibility shortcut, used here only to check that it
     * exists. Not documented by Google: it may change or be disabled remotely.
     */
    private static final ComponentName GUIDED_VISION = new ComponentName(
            "com.google.android.apps.bard",
            "com.google.android.apps.bard.shellapp.VisualInterpreterShortcutActivity");

    /** Settings.Secure key, not in the public API: shortcuts of the Accessibility button. */
    private static final String BUTTON_TARGETS = "accessibility_button_targets";

    /** Delay before checking that Gemini opened. Repeated taps are ignored in the meantime. */
    private static final long LAUNCH_CHECK_MS = 5000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView status;
    private TextToSpeech tts;
    private boolean ttsReady;
    private int pendingSpeech; // String resource, or 0.
    /** Source of the spoken messages: in English if the phone has no voice for its language. */
    private Resources speechResources;
    private boolean resumed;
    private boolean launching;

    private final Runnable launchCheck = new Runnable() {
        @Override
        public void run() {
            launching = false;
            // Gemini can close without an error: if we are still in the foreground, nothing opened.
            // Do not require window focus: an open notification shade would hide the failure.
            if (resumed) {
                Log.w(TAG, "Guided Vision did not open");
                VisionService.stopTicking();
                showError(R.string.error_not_opened);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        status = (TextView) findViewById(R.id.status);
        speechResources = getResources();
        View.OnClickListener wrongPlace = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                say(R.string.say_wrong_place);
            }
        };
        findViewById(R.id.top_margin).setOnClickListener(wrongPlace);
        findViewById(R.id.bottom_margin).setOnClickListener(wrongPlace);
        findViewById(R.id.open_vision).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGuidedVision();
            }
        });
        VisionService.setScreen(this);
        tts = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
            @Override
            public void onInit(int result) {
                onTtsInit(result);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (!launching) {
            VisionService.forgetSession();
            int shortcutError = findShortcutError();
            if (shortcutError != 0) {
                showError(shortcutError);
                return;
            }
            status.setText("");
            // TalkBack already announces the screen: do not talk over it.
            if (!isTalkBackOn()) {
                say(R.string.say_welcome);
            }
        }
    }

    @Override
    protected void onPause() {
        resumed = false;
        if (!launching) {
            pendingSpeech = 0;
            tts.stop();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        VisionService.setScreen(null);
        VisionService.forgetSession();
        handler.removeCallbacks(launchCheck);
        tts.shutdown();
        super.onDestroy();
    }

    /** Back must not leave a home screen. */
    @Override
    public void onBackPressed() {
    }

    @Override
    public void onSessionStarted() {
        handler.removeCallbacks(launchCheck);
        launching = false;
    }

    @Override
    public void onStartTimeout() {
        // On the home screen, launchCheck has already reported the failure.
        if (!resumed) {
            say(R.string.error_no_camera);
        }
    }

    /** The service returns here by itself, and onResume speaks. */
    @Override
    public void onSessionEnded() {
    }

    private void openGuidedVision() {
        if (launching) {
            return;
        }
        Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (vibrator != null) {
            vibrator.vibrate(150);
        }
        status.setText("");

        Intent target = new Intent().setComponent(GUIDED_VISION);
        if (getPackageManager().resolveActivity(target, 0) == null) {
            Log.w(TAG, "Not found: " + GUIDED_VISION);
            showError(R.string.error_missing);
            return;
        }
        if (!VisionService.isOn()) {
            Log.w(TAG, "Accessibility service is off");
            showError(R.string.error_service_off);
            return;
        }
        int shortcutError = findShortcutError();
        if (shortcutError != 0) {
            showError(shortcutError);
            return;
        }
        if (!VisionService.openGuidedVision()) {
            Log.w(TAG, "Accessibility button refused");
            showError(R.string.error_not_opened);
            return;
        }
        Log.i(TAG, "Accessibility button pressed");
        launching = true;
        say(R.string.say_opening);
        handler.postDelayed(launchCheck, LAUNCH_CHECK_MS);
    }

    /**
     * Checks that Guided Vision is the only shortcut of the Accessibility button. With several,
     * Android shows a menu, which a blind person may not be able to use.
     * Returns the message to show, or 0 if all is well or if the setting cannot be read.
     */
    private int findShortcutError() {
        String targets;
        try {
            targets = Settings.Secure.getString(getContentResolver(), BUTTON_TARGETS);
        } catch (SecurityException e) {
            Log.w(TAG, "Cannot read the Accessibility button shortcuts", e);
            return 0;
        }
        boolean guidedVision = false;
        boolean own = false;
        boolean other = false;
        for (String target : (targets == null ? "" : targets).split(":")) {
            if (target.isEmpty()) {
                continue;
            }
            // Android's own features may be listed under a plain name instead of a component.
            ComponentName component = ComponentName.unflattenFromString(target);
            String packageName = component == null ? "" : component.getPackageName();
            if (packageName.equals(GUIDED_VISION.getPackageName())) {
                guidedVision = true;
            } else if (packageName.equals(getPackageName())) {
                own = true;
            } else {
                other = true;
            }
        }
        if (own) {
            Log.w(TAG, "The shortcut of Vision Launcher is on");
            return R.string.error_own_shortcut;
        }
        if (!guidedVision || other) {
            Log.w(TAG, "Unexpected Accessibility button shortcuts: " + targets);
            return R.string.error_shortcuts;
        }
        return 0;
    }

    private void showError(int message) {
        status.setText(message);
        say(message);
    }

    private boolean isTalkBackOn() {
        AccessibilityManager manager =
                (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        return manager != null && manager.isTouchExplorationEnabled();
    }

    private void onTtsInit(int result) {
        if (result != TextToSpeech.SUCCESS) {
            Log.w(TAG, "Text-to-speech unavailable");
            return;
        }
        chooseVoice();
        ttsReady = true;
        if (pendingSpeech != 0) {
            speak(pendingSpeech);
            pendingSpeech = 0;
        }
    }

    /** Selects a voice that can read our messages. */
    private void chooseVoice() {
        Locale language = Locale.forLanguageTag(getString(R.string.tts_language));
        // Keep the accent of the phone's region if possible, for example pt-PT or fr-CA.
        Locale phone = getResources().getConfiguration().getLocales().get(0);
        if (phone.getLanguage().equals(language.getLanguage())) {
            language = phone;
        }
        if (tts.setLanguage(language) >= TextToSpeech.LANG_AVAILABLE) {
            return;
        }
        Log.w(TAG, "No voice for " + language.toLanguageTag() + ": speaking English");
        if (tts.setLanguage(Locale.ENGLISH) >= TextToSpeech.LANG_AVAILABLE) {
            Configuration english = new Configuration(getResources().getConfiguration());
            english.setLocale(Locale.ENGLISH);
            speechResources = createConfigurationContext(english).getResources();
        }
    }

    private void say(int message) {
        if (ttsReady) {
            speak(message);
        } else {
            pendingSpeech = message; // The speech engine starts slowly after boot.
        }
    }

    private void speak(int message) {
        tts.speak(speechResources.getString(message), TextToSpeech.QUEUE_FLUSH, null, "message");
    }
}
