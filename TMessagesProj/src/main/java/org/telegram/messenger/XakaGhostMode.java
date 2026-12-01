package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

public final class XakaGhostMode {
    private static final String PREFS = "xakagramm_ghost_mode";
    private XakaGhostMode() {}
    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
    public static boolean blockReadReceipts() { return prefs().getBoolean("block_read_receipts", false); }
    public static void setBlockReadReceipts(boolean value) { prefs().edit().putBoolean("block_read_receipts", value).apply(); }
    public static boolean hideOnlineStatus() { return prefs().getBoolean("hide_online_status", false); }
    public static void setHideOnlineStatus(boolean value) { prefs().edit().putBoolean("hide_online_status", value).apply(); }
    public static boolean hideTypingStatus() { return prefs().getBoolean("hide_typing_status", false); }
    public static void setHideTypingStatus(boolean value) { prefs().edit().putBoolean("hide_typing_status", value).apply(); }
}
