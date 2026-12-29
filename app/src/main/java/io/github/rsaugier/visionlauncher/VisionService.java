package io.github.rsaugier.visionlauncher;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.accessibility.AccessibilityEvent;

/**
 * Presses Android's Accessibility button on behalf of the big button.
 *
 * Gemini closes Guided Vision at once when an ordinary app starts it, but opens it when the system
 * does, which is what happens when Guided Vision is the shortcut of the Accessibility button.
 * This service receives no events and cannot read the screen. It also follows the session, to
 * return to the home screen when it ends: unlike the activity, it stays alive behind Gemini.
 */
public class VisionService extends AccessibilityService implements SessionWatcher.Listener {

    /** Set while the service is turned on in the accessibility settings. Main thread only. */
    private static VisionService instance;

    /** The home screen, which speaks. Main thread only. */
    private static SessionWatcher.Listener screen;

    private SessionWatcher watcher;

    private final BroadcastReceiver screenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (watcher == null) {
                return;
            }
            if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())) {
                watcher.onScreenOff();
            } else if (!getSystemService(KeyguardManager.class).isKeyguardLocked()) {
                watcher.onScreenUsable();
            }
        }
    };

    static void setScreen(SessionWatcher.Listener listener) {
        screen = listener;
    }

    static boolean isOn() {
        return instance != null;
    }

    /** Returns false if the service is off or Android refused the action. */
    static boolean openGuidedVision() {
        if (instance == null
                || !instance.performGlobalAction(GLOBAL_ACTION_ACCESSIBILITY_BUTTON)) {
            return false;
        }
        instance.watcher.start();
        return true;
    }

    /** Silences the waiting sound. */
    static void stopTicking() {
        if (instance != null) {
            instance.watcher.stopTicking();
        }
    }

    /** Call when the user is back on the home screen: there is nothing to return from. */
    static void forgetSession() {
        if (instance != null) {
            instance.watcher.cancel();
        }
    }

    @Override
    public void onSessionStarted() {
        if (screen != null) {
            screen.onSessionStarted();
        }
    }

    @Override
    public void onStartTimeout() {
        if (screen != null) {
            screen.onStartTimeout();
        }
    }

    @Override
    public void onSessionEnded() {
        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    private void disconnect() {
        instance = null;
        if (watcher != null) {
            unregisterReceiver(screenReceiver);
            watcher.close();
            watcher = null;
        }
    }

    @Override
    protected void onServiceConnected() {
        if (watcher == null) {
            watcher = new SessionWatcher(this, this);
            IntentFilter filter = new IntentFilter(Intent.ACTION_SCREEN_OFF);
            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_USER_PRESENT); // Unlocked.
            registerReceiver(screenReceiver, filter);
        }
        instance = this;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        disconnect();
        return super.onUnbind(intent);
    }

    @Override
    public void onDestroy() {
        disconnect();
        super.onDestroy();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }
}
