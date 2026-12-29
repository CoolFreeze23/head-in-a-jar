package com.coolfreeze23.headinajar.client;

/**
 * Form 27-B signs once when a continuous press reaches {@link #HOLD_TICKS}.
 * Releasing the initiating button, leaving the target or losing eligibility cancels the hold.
 */
public final class SignHold {
    public static final int HOLD_TICKS = 40;
    private int button = -1;
    private int held;

    /** A mouse button went down on the Sign button. */
    public void press(int button) {
        this.button = button;
        held = 0;
    }

    /** A mouse button came up; true if it was the one holding the pen. */
    public boolean release(int button) {
        if (button != this.button) return false;
        reset();
        return true;
    }

    public void reset() {
        button = -1;
        held = 0;
    }

    /** One client tick. Returns true on the one tick the form gets signed. */
    public boolean tick(boolean overButton, boolean canSign) {
        if (button < 0) return false;
        if (!overButton || !canSign) {
            reset();
            return false;
        }
        if (held >= HOLD_TICKS) return false;
        return ++held == HOLD_TICKS;
    }

    public boolean holding() {
        return button >= 0;
    }

    /** Ticks held so far, 0 to {@link #HOLD_TICKS}. */
    public int held() {
        return held;
    }
}
