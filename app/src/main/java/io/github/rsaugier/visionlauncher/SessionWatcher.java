package io.github.rsaugier.visionlauncher;

import android.content.Context;
import android.hardware.camera2.CameraManager;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.AudioRecordingConfiguration;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Follows a Guided Vision session from the outside: Android tells any app when a camera or the
 * microphone is in use, without giving access to images or sound.
 *
 * The session starts when a camera opens, and ends when the cameras and the microphone have all
 * been free for a while. A camera pause alone is not an end: the microphone stays in use.
 *
 * Switching the screen off also ends it: Gemini then closes the camera for good, but keeps
 * listening. An app cannot stop another one, so we take the audio focus, as a music player would,
 * to ask Gemini to be quiet. Gemini is free to ignore it.
 * Main thread only.
 */
class SessionWatcher {

    interface Listener {
        /** A camera opened after the launch. */
        void onSessionStarted();

        /** No camera opened in time. */
        void onStartTimeout();

        /**
         * Time to go back to the home screen. After a screen off, called a second time when the
         * screen is usable again, unless cancel() was called: Android may ignore the first.
         */
        void onSessionEnded();
    }

    private static final String TAG = "VisionLauncher";

    /** The first tick leaves time for the spoken message. */
    private static final long FIRST_TICK_MS = 4000;
    private static final long TICK_MS = 2000;
    private static final int TICK_LENGTH_MS = 80;
    private static final int TICK_VOLUME = 50; // Percent.

    private static final long START_TIMEOUT_MS = 45000;

    /** Gemini may release the camera and the microphone briefly during a session. */
    private static final long END_DELAY_MS = 4000;

    /** Leaves time for the home screen to show by itself when the screen comes on. */
    private static final long SCREEN_ON_DELAY_MS = 500;

    /** SCREEN_OFF: the user switched the screen off during a session. */
    private enum State { IDLE, STARTING, RUNNING, SCREEN_OFF }

    /** How long to keep the audio focus if Gemini goes on listening. */
    private static final long FOCUS_TIMEOUT_MS = 10000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final CameraManager cameraManager;
    private final AudioManager audioManager;
    private final Listener listener;
    private final Set<String> camerasInUse = new HashSet<>();
    private State state = State.IDLE;
    private ToneGenerator tone;
    private AudioFocusRequest focus;

    private final CameraManager.AvailabilityCallback cameraCallback =
            new CameraManager.AvailabilityCallback() {
        @Override
        public void onCameraUnavailable(String cameraId) {
            camerasInUse.add(cameraId);
            Log.i(TAG, "Cameras in use: " + camerasInUse);
            if (state == State.STARTING) {
                stopWaiting();
                state = State.RUNNING;
                listener.onSessionStarted();
            }
            checkEnd();
        }

        @Override
        public void onCameraAvailable(String cameraId) {
            if (camerasInUse.remove(cameraId)) {
                Log.i(TAG, "Cameras in use: " + camerasInUse);
                checkEnd();
            }
        }
    };

    private final AudioManager.AudioRecordingCallback microphoneCallback =
            new AudioManager.AudioRecordingCallback() {
        @Override
        public void onRecordingConfigChanged(List<AudioRecordingConfiguration> configs) {
            Log.i(TAG, "Microphone uses: " + configs.size());
            if (configs.isEmpty()) {
                releaseFocus();
            }
            checkEnd();
        }
    };

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (tone != null) {
                tone.startTone(ToneGenerator.TONE_PROP_BEEP, TICK_LENGTH_MS);
            }
            handler.postDelayed(this, TICK_MS);
        }
    };

    private final Runnable focusTimeout = new Runnable() {
        @Override
        public void run() {
            Log.w(TAG, "The microphone is still in use");
            releaseFocus();
        }
    };

    private final Runnable startTimeout = new Runnable() {
        @Override
        public void run() {
            Log.w(TAG, "No camera opened");
            cancel();
            listener.onStartTimeout();
        }
    };

    private final Runnable end = new Runnable() {
        @Override
        public void run() {
            // Never leave the screen of a ringing or ongoing call.
            if (isInCall()) {
                handler.postDelayed(this, END_DELAY_MS);
                return;
            }
            Log.i(TAG, "Session ended");
            cancel();
            listener.onSessionEnded();
        }
    };

    SessionWatcher(Context context, Listener listener) {
        this.listener = listener;
        cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        cameraManager.registerAvailabilityCallback(cameraCallback, handler);
        audioManager.registerAudioRecordingCallback(microphoneCallback, handler);
    }

    void onScreenOff() {
        if ((state != State.STARTING && state != State.RUNNING) || isInCall()) {
            return; // In a call, the screen goes off near the ear.
        }
        Log.i(TAG, "Screen off: leaving the session");
        cancel();
        state = State.SCREEN_OFF;
        takeFocus();
        listener.onSessionEnded();
    }

    /** Call when the screen is on and unlocked. */
    void onScreenUsable() {
        if (state == State.SCREEN_OFF) {
            handler.removeCallbacks(end);
            handler.postDelayed(end, SCREEN_ON_DELAY_MS);
        }
    }

    void close() {
        cancel();
        releaseFocus();
        cameraManager.unregisterAvailabilityCallback(cameraCallback);
        audioManager.unregisterAudioRecordingCallback(microphoneCallback);
    }

    /** Call when Guided Vision has been asked to open. */
    void start() {
        cancel();
        releaseFocus();
        state = State.STARTING;
        try {
            tone = new ToneGenerator(AudioManager.STREAM_MUSIC, TICK_VOLUME);
        } catch (RuntimeException e) {
            Log.w(TAG, "No waiting sound", e);
        }
        handler.postDelayed(tick, FIRST_TICK_MS);
        handler.postDelayed(startTimeout, START_TIMEOUT_MS);
    }

    /** Silences the waiting sound, but still notices a session that starts late. */
    void stopTicking() {
        handler.removeCallbacks(tick);
        if (tone != null) {
            tone.release();
            tone = null;
        }
    }

    /** Forgets the current session: nothing more is reported. */
    void cancel() {
        stopWaiting();
        handler.removeCallbacks(end);
        state = State.IDLE;
    }

    private void stopWaiting() {
        stopTicking();
        handler.removeCallbacks(startTimeout);
    }

    private void takeFocus() {
        releaseFocus();
        if (audioManager.getActiveRecordingConfigurations().isEmpty()) {
            return;
        }
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build())
                .setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() {
                    @Override
                    public void onAudioFocusChange(int change) {
                        Log.i(TAG, "Audio focus change: " + change);
                    }
                }, handler)
                .build();
        Log.i(TAG, "Audio focus request: " + audioManager.requestAudioFocus(focus));
        handler.postDelayed(focusTimeout, FOCUS_TIMEOUT_MS);
    }

    private void releaseFocus() {
        handler.removeCallbacks(focusTimeout);
        if (focus != null) {
            audioManager.abandonAudioFocusRequest(focus);
            focus = null;
        }
    }

    private boolean isInCall() {
        return audioManager.getMode() != AudioManager.MODE_NORMAL;
    }

    private void checkEnd() {
        if (state != State.RUNNING) {
            return;
        }
        handler.removeCallbacks(end);
        if (camerasInUse.isEmpty()
                && audioManager.getActiveRecordingConfigurations().isEmpty()) {
            handler.postDelayed(end, END_DELAY_MS);
        }
    }
}
