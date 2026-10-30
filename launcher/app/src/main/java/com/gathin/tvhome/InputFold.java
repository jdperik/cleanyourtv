package com.gathin.tvhome;

import android.media.tv.TvInputManager;

/** Which Inputs menu rows inputs_connected_only folds behind "More inputs". */
final class InputFold {
    private InputFold() {}

    /**
     * state is the row's TvInputManager input state, or -1 when it has none to show (the AV jacks, or an HDMI state
     * that cannot be trusted). An AV jack has no hotplug detection, so it always folds. An HDMI port or CEC device
     * stays only while it reports INPUT_STATE_CONNECTED: a port with nothing on it can report
     * CONNECTED_STANDBY (TCL), and so does a device asleep in standby, so both fold. A state of -1 keeps the row.
     */
    static boolean folds(boolean hdmi, int state) {
        if (!hdmi) return true;
        return state != -1 && state != TvInputManager.INPUT_STATE_CONNECTED;
    }

    /**
     * True when config.xml inputs_always_shown names this input: its full id, or the part after the last slash
     * ("HW0" for ".../ExternalTvInputService/HW0"), so a list stays readable.
     */
    static boolean pinned(Iterable<String> shown, String inputId) {
        if (inputId == null) return false;
        String tail = inputId.substring(inputId.lastIndexOf('/') + 1);
        for (String s : shown) {
            String v = s.trim();
            if (!v.isEmpty() && (v.equals(inputId) || v.equals(tail))) return true;
        }
        return false;
    }
}
