/*
 * XakaStars: a local-only virtual star balance and collectible inventory.
 * These points are not Telegram Stars and have no monetary or transfer value.
 */
package org.telegram.messenger;

import android.app.Activity;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

public final class XakaStars {
    private static final String PREFS = "xakagramm_xakastars";
    private static final String BALANCE = "balance";
    private static final String OWNED = "owned";
    private static final String EQUIPPED = "equipped";

    private static final String[] IDS = {"pixel_cat", "cosmic_fox", "neon_phantom", "void_crown", "pixel_dragon"};
    private static final String[] NAMES = {"Pixel Cat", "Cosmic Fox", "Neon Phantom", "Void Crown", "Pixel Dragon"};
    private static final String[] RARITIES = {"Common", "Rare", "Epic", "Legendary", "Mythic"};
    private static final int[] PRICES = {100, 250, 500, 900, 1500};
    private static final String[] ART = {"🐱", "🦊", "👻", "👑", "🐉"};

    private XakaStars() {
    }

    private static SharedPreferences prefs(int account) {
        return ApplicationLoader.applicationContext.getSharedPreferences(PREFS + "_" + account, Activity.MODE_PRIVATE);
    }

    public static synchronized int getBalance(int account) {
        if (ApplicationLoader.applicationContext == null) return 0;
        return Math.max(0, prefs(account).getInt(BALANCE, 0));
    }

    public static synchronized int grant(int account, int amount) {
        if (ApplicationLoader.applicationContext == null || amount <= 0) return getBalance(account);
        SharedPreferences p = prefs(account);
        int next = Math.min(100000000, getBalance(account) + amount);
        p.edit().putInt(BALANCE, next).apply();
        return next;
    }

    public static int getItemCount() {
        return IDS.length;
    }

    public static String getItemId(int index) {
        return index >= 0 && index < IDS.length ? IDS[index] : "";
    }

    public static String getItemName(int index) {
        return index >= 0 && index < NAMES.length ? NAMES[index] : "";
    }

    public static String getItemRarity(int index) {
        return index >= 0 && index < RARITIES.length ? RARITIES[index] : "";
    }

    public static int getItemPrice(int index) {
        return index >= 0 && index < PRICES.length ? PRICES[index] : 0;
    }

    public static String getItemArt(int index) {
        return index >= 0 && index < ART.length ? ART[index] : "★";
    }

    private static JSONArray readOwned(SharedPreferences p) {
        try {
            return new JSONArray(p.getString(OWNED, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    public static synchronized boolean isOwned(int account, String id) {
        if (ApplicationLoader.applicationContext == null || id == null) return false;
        JSONArray owned = readOwned(prefs(account));
        for (int i = 0; i < owned.length(); i++) {
            if (id.equals(owned.optString(i))) return true;
        }
        return false;
    }

    public static synchronized boolean purchase(int account, int index) {
        if (ApplicationLoader.applicationContext == null || index < 0 || index >= IDS.length) return false;
        SharedPreferences p = prefs(account);
        if (isOwned(account, IDS[index]) || getBalance(account) < PRICES[index]) return false;
        JSONArray owned = readOwned(p);
        owned.put(IDS[index]);
        p.edit().putInt(BALANCE, getBalance(account) - PRICES[index]).putString(OWNED, owned.toString()).apply();
        return true;
    }

    public static synchronized boolean equip(int account, String id) {
        if (!isOwned(account, id)) return false;
        prefs(account).edit().putString(EQUIPPED, id).apply();
        return true;
    }

    public static synchronized String getEquipped(int account) {
        if (ApplicationLoader.applicationContext == null) return "";
        return prefs(account).getString(EQUIPPED, "");
    }

    public static synchronized String[] getOwnedIds(int account) {
        if (ApplicationLoader.applicationContext == null) return new String[0];
        JSONArray owned = readOwned(prefs(account));
        ArrayList<String> result = new ArrayList<>();
        for (int i = 0; i < owned.length(); i++) {
            String id = owned.optString(i);
            for (String known : IDS) {
                if (known.equals(id) && !result.contains(id)) result.add(id);
            }
        }
        return result.toArray(new String[0]);
    }

    public static int indexOf(String id) {
        for (int i = 0; i < IDS.length; i++) {
            if (IDS[i].equals(id)) return i;
        }
        return -1;
    }
}
