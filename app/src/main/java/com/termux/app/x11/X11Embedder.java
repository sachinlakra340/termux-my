package com.termux.app.x11;

import android.app.Activity;
import android.app.LocalActivityManager;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;

import com.termux.shared.logger.Logger;
import com.termux.x11.MainActivityEmbedded;

/**
 * Runs the Termux:X11 window ({@link MainActivityEmbedded}) inside a container of the Termux screen,
 * so X11 behaves like another "session" of the Termux window instead of a separate Activity window.
 * Uses {@link LocalActivityManager}; if that fails on a device, callers fall back to the
 * standalone X11 Activity (see {@link TermuxX11Launcher}).
 */
@SuppressWarnings("deprecation")
public final class X11Embedder implements MainActivityEmbedded.Host {

    private static final String LOG_TAG = "X11Embedder";
    private static final String ID = "x11";

    private final Activity mActivity;
    private final FrameLayout mContainer;
    private final Handler mHandler = new Handler(Looper.getMainLooper());

    private LocalActivityManager mManager;
    private boolean mShown = false;
    private boolean mHostResumed = false;

    public X11Embedder(Activity activity, FrameLayout container) {
        mActivity = activity;
        mContainer = container;
    }

    public boolean isShown() {
        return mShown;
    }

    /** Shows the X11 window, starting it if needed. Returns false if embedding is not possible here. */
    public boolean show() {
        if (mShown) return true;
        try {
            if (mManager == null) {
                mManager = new LocalActivityManager(mActivity, true);
                mManager.dispatchCreate(null);
            }
            MainActivityEmbedded.host = this;

            if (mManager.getActivity(ID) == null) {
                Window window = mManager.startActivity(ID, new Intent(mActivity, MainActivityEmbedded.class));
                if (window == null) throw new IllegalStateException("startActivity returned no window");
                View decor = window.getDecorView();
                if (decor.getParent() instanceof ViewGroup)
                    ((ViewGroup) decor.getParent()).removeView(decor);
                mContainer.removeAllViews();
                mContainer.addView(decor, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                decor.setVisibility(View.VISIBLE);
            }

            mContainer.setVisibility(View.VISIBLE);
            mShown = true;
            mManager.dispatchResume();
            return true;
        } catch (Throwable t) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Could not embed X11 window", t);
            tearDown();
            return false;
        }
    }

    /** Hides the X11 window but keeps the X server connection alive. */
    public void hide() {
        if (!mShown) return;
        mShown = false;
        try {
            if (mManager != null) mManager.dispatchPause(false);
        } catch (Throwable t) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Error pausing X11 window", t);
        }
        mContainer.setVisibility(View.GONE);
    }

    /** Host screen resumed. */
    public void onHostResume() {
        mHostResumed = true;
        if (mShown && mManager != null) {
            try { mManager.dispatchResume(); } catch (Throwable t) { Logger.logStackTraceWithMessage(LOG_TAG, "resume", t); }
        }
    }

    /** Host screen paused. */
    public void onHostPause(boolean finishing) {
        mHostResumed = false;
        if (mShown && mManager != null) {
            try { mManager.dispatchPause(finishing); } catch (Throwable t) { Logger.logStackTraceWithMessage(LOG_TAG, "pause", t); }
        }
    }

    public void onHostStop() {
        if (mManager != null) {
            try { mManager.dispatchStop(); } catch (Throwable t) { Logger.logStackTraceWithMessage(LOG_TAG, "stop", t); }
        }
    }

    public void onHostDestroy(boolean finishing) {
        MainActivityEmbedded.host = null;
        if (mManager != null) {
            try { mManager.dispatchDestroy(finishing); } catch (Throwable t) { Logger.logStackTraceWithMessage(LOG_TAG, "destroy", t); }
            mManager = null;
        }
    }

    /** The X11 window asked to close (X server stopped, Exit button). */
    @Override
    public void onEmbeddedFinish() {
        mHandler.post(() -> {
            tearDown();
            if (mActivity instanceof com.termux.app.TermuxActivity)
                ((com.termux.app.TermuxActivity) mActivity).onX11Closed();
        });
    }

    private void tearDown() {
        mShown = false;
        try {
            if (mManager != null) mManager.destroyActivity(ID, true);
        } catch (Throwable t) {
            Logger.logStackTraceWithMessage(LOG_TAG, "Error destroying X11 window", t);
        }
        mContainer.removeAllViews();
        mContainer.setVisibility(View.GONE);
    }
}
