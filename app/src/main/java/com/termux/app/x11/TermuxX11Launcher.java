package com.termux.app.x11;

import android.content.Context;
import android.content.Intent;

import com.termux.shared.logger.Logger;
import com.termux.x11.MainActivity;

/**
 * Opens the embedded Termux:X11 window ({@link MainActivity} from the {@code :lorie} module),
 * which runs inside this app (com.termux). The X server itself is started from a Termux
 * session with {@code termux-x11 :0}; the window attaches to it when it connects.
 */
public final class TermuxX11Launcher {

    private static final String LOG_TAG = "TermuxX11Launcher";

    private TermuxX11Launcher() {}

    /** Opens X11 inside the Termux screen when possible, otherwise as a standalone window. */
    public static void openX11Window(Context context) {
        if (context instanceof com.termux.app.TermuxActivity) {
            ((com.termux.app.TermuxActivity) context).showX11();
            return;
        }
        openStandalone(context);
    }

    /** Fallback: X11 as its own Activity window. */
    public static void openStandalone(Context context) {
        try {
            Intent intent = new Intent(context, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            // Started from a non-Activity context (e.g. service)? Then a task flag is mandatory.
            if (!(context instanceof android.app.Activity))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Failed to open X11 window", e);
        }
    }
}
