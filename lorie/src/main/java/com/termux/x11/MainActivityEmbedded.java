package com.termux.x11;

/**
 * The X11 window when it is shown inside another screen (Termux) through a LocalActivityManager
 * instead of as a separate Activity window. It never finishes the real host: finish() only asks
 * the host to take the X11 view down.
 */
public class MainActivityEmbedded extends MainActivity {
    public interface Host {
        void onEmbeddedFinish();
    }

    /** Set by the screen embedding this window. */
    public static volatile Host host;

    @Override
    protected boolean isEmbedded() {
        return true;
    }

    /** A child activity's finish() would finish its parent (the Termux screen), so it is redirected. */
    @Override
    public void finish() {
        Host h = host;
        if (h != null)
            h.onEmbeddedFinish();
    }
}
