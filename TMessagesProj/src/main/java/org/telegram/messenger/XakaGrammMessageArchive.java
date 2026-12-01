/*
 * XakaGramm local message archive.
 * Stores text snapshots on this device before Telegram removes messages from its cache.
 * This does not recover messages that were never received by this client.
 */
package org.telegram.messenger;

import android.app.Activity;
import android.content.SharedPreferences;
import android.text.TextUtils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.telegram.tgnet.TLRPC;

import java.util.ArrayList;

public final class XakaGrammMessageArchive {
    private static final String PREFS = "xakagramm_message_archive";
    private static final String ITEMS = "items";
    private static final int MAX_ITEMS = 300;
    private static final int MAX_TEXT_LENGTH = 4096;

    private XakaGrammMessageArchive() {
    }

    private static SharedPreferences preferences(int account) {
        return ApplicationLoader.applicationContext.getSharedPreferences(
                PREFS + "_" + account, Activity.MODE_PRIVATE);
    }

    public static synchronized void capture(int account, ArrayList<TLRPC.Message> messages) {
        if (messages == null || messages.isEmpty() || ApplicationLoader.applicationContext == null) {
            return;
        }
        SharedPreferences prefs = preferences(account);
        JSONArray stored;
        try {
            stored = new JSONArray(prefs.getString(ITEMS, "[]"));
        } catch (JSONException e) {
            stored = new JSONArray();
        }

        for (TLRPC.Message message : messages) {
            if (message == null || message.id == 0) {
                continue;
            }
            long dialogId = MessageObject.getDialogId(message);
            if (dialogId == 0) {
                continue;
            }
            String body = message.message == null ? "" : message.message;
            if (body.length() > MAX_TEXT_LENGTH) {
                body = body.substring(0, MAX_TEXT_LENGTH);
            }
            if (TextUtils.isEmpty(body) && message.media == null) {
                continue;
            }
            String key = dialogId + ":" + message.id;
            boolean exists = false;
            for (int i = 0; i < stored.length(); i++) {
                JSONObject old = stored.optJSONObject(i);
                if (old != null && key.equals(old.optString("key"))) {
                    exists = true;
                    break;
                }
            }
            if (exists) {
                continue;
            }
            JSONObject item = new JSONObject();
            try {
                item.put("key", key);
                item.put("dialog_id", dialogId);
                item.put("message_id", message.id);
                item.put("date", message.date);
                item.put("text", TextUtils.isEmpty(body) ? "[Медиа или вложение]" : body);
                item.put("deleted", false);
                item.put("saved_at", System.currentTimeMillis());
                stored.put(item);
            } catch (JSONException ignore) {
            }
        }

        JSONArray trimmed = new JSONArray();
        int start = Math.max(0, stored.length() - MAX_ITEMS);
        for (int i = start; i < stored.length(); i++) {
            JSONObject item = stored.optJSONObject(i);
            if (item != null) {
                trimmed.put(item);
            }
        }
        prefs.edit().putString(ITEMS, trimmed.toString()).apply();
    }

    public static synchronized String getSnapshotsJson(int account) {
        if (ApplicationLoader.applicationContext == null) {
            return "[]";
        }
        return preferences(account).getString(ITEMS, "[]");
    }

    public static synchronized void markDeletedUpTo(int account, long dialogId, int maxMessageId) {
        if (ApplicationLoader.applicationContext == null) {
            return;
        }
        SharedPreferences prefs = preferences(account);
        JSONArray stored;
        try {
            stored = new JSONArray(prefs.getString(ITEMS, "[]"));
        } catch (JSONException e) {
            return;
        }
        boolean changed = false;
        for (int i = 0; i < stored.length(); i++) {
            JSONObject item = stored.optJSONObject(i);
            if (item != null && item.optLong("dialog_id") == dialogId
                    && item.optInt("message_id") <= maxMessageId && !item.optBoolean("deleted")) {
                try {
                    item.put("deleted", true);
                    item.put("deleted_at", System.currentTimeMillis());
                    changed = true;
                } catch (JSONException ignore) {
                }
            }
        }
        if (changed) {
            prefs.edit().putString(ITEMS, stored.toString()).apply();
        }
    }

    public static synchronized boolean isDeleted(int account, long dialogId, int messageId) {
        if (ApplicationLoader.applicationContext == null) {
            return false;
        }
        try {
            JSONArray stored = new JSONArray(preferences(account).getString(ITEMS, "[]"));
            for (int i = 0; i < stored.length(); i++) {
                JSONObject item = stored.optJSONObject(i);
                if (item != null && item.optLong("dialog_id") == dialogId
                        && item.optInt("message_id") == messageId && item.optBoolean("deleted")) {
                    return true;
                }
            }
        } catch (JSONException ignore) {
        }
        return false;
    }

    public static synchronized void markDeleted(int account, long dialogId, ArrayList<Integer> messageIds) {
        if (messageIds == null || messageIds.isEmpty() || ApplicationLoader.applicationContext == null) {
            return;
        }
        SharedPreferences prefs = preferences(account);
        JSONArray stored;
        try {
            stored = new JSONArray(prefs.getString(ITEMS, "[]"));
        } catch (JSONException e) {
            return;
        }

        boolean changed = false;
        for (int i = 0; i < stored.length(); i++) {
            JSONObject item = stored.optJSONObject(i);
            if (item == null || item.optLong("dialog_id") != dialogId) {
                continue;
            }
            int id = item.optInt("message_id");
            if (messageIds.contains(id) && !item.optBoolean("deleted")) {
                try {
                    item.put("deleted", true);
                    item.put("deleted_at", System.currentTimeMillis());
                    changed = true;
                } catch (JSONException ignore) {
                }
            }
        }
        if (changed) {
            prefs.edit().putString(ITEMS, stored.toString()).apply();
        }
    }
}
