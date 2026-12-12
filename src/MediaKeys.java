package fr.jdejaune.yellowenglish;

import android.view.KeyEvent;

/** Android constants are inlined so the event sequence can be tested on a JVM. */
final class MediaKeys {
    interface Sink { void send(int action, int code); }

    static void press(int code, Sink sink) {
        switch (code) {
            case KeyEvent.KEYCODE_MEDIA_PLAY:
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                sink.send(KeyEvent.ACTION_DOWN, code);
                sink.send(KeyEvent.ACTION_UP, code);
                break;
            default:
                throw new IllegalArgumentException("Unsupported media key");
        }
    }
}
