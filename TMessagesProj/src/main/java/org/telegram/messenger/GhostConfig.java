package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.util.concurrent.ConcurrentHashMap;

/**
 * [GHOST] Fork settings: what the app stops telling the server about the user.
 * Kept in its own preferences file and its own class so that upstream merges stay small.
 */
public class GhostConfig {

    /** read receipts for chats (readHistory and friends) are not sent */
    public static volatile boolean hideRead;
    /** "listened"/"watched" marks for voice and video messages are not sent */
    public static volatile boolean hideReadContents;
    /** typing, recording and other chat actions are not sent */
    public static volatile boolean hideTyping;
    /** the app never reports the user as online */
    public static volatile boolean hideOnline;

    /** how long an explicit "Mark as read" keeps a chat's read receipts allowed */
    private static final long FORCE_READ_WINDOW = 15_000;
    private static final ConcurrentHashMap<Long, Long> forcedReads = new ConcurrentHashMap<>();

    private static volatile boolean loaded;

    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("ghostconfig", Context.MODE_PRIVATE);
    }

    public static void load() {
        if (loaded || ApplicationLoader.applicationContext == null) {
            return;
        }
        synchronized (GhostConfig.class) {
            if (loaded) {
                return;
            }
            SharedPreferences p = prefs();
            hideRead = p.getBoolean("hideRead", false);
            hideReadContents = p.getBoolean("hideReadContents", false);
            hideTyping = p.getBoolean("hideTyping", false);
            hideOnline = p.getBoolean("hideOnline", false);
            loaded = true;
        }
    }

    public static void save() {
        prefs().edit()
            .putBoolean("hideRead", hideRead)
            .putBoolean("hideReadContents", hideReadContents)
            .putBoolean("hideTyping", hideTyping)
            .putBoolean("hideOnline", hideOnline)
            .apply();
    }

    /** The user asked to mark this chat as read: its read receipts go through for a short while. */
    public static void forceRead(long dialogId) {
        forcedReads.put(dialogId, SystemClock.elapsedRealtime() + FORCE_READ_WINDOW);
    }

    /** Whether a read receipt for the chat may be sent now. */
    public static boolean canSendRead(long dialogId) {
        load();
        if (!hideRead) {
            return true;
        }
        final Long until = forcedReads.get(dialogId);
        if (until == null) {
            return false;
        }
        if (until < SystemClock.elapsedRealtime()) {
            forcedReads.remove(dialogId);
            return false;
        }
        return true;
    }

    public static boolean canSendReadContents() {
        load();
        return !hideReadContents;
    }

    public static boolean canSendTyping() {
        load();
        return !hideTyping;
    }

    public static boolean canSendOnline() {
        load();
        return !hideOnline;
    }
}
