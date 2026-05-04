package com.instabusiness.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.instabusiness.app.models.Message;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MessageStore {

    private static final String PREF_NAME = "ib_messages";
    private static final String KEY_CONV_IDS = "conversation_ids";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /** Save a message for a conversation (influencer id) */
    public static void addMessage(Context ctx, int influencerId, Message msg) {
        List<Message> msgs = getMessages(ctx, influencerId);
        msgs.add(msg);
        saveMessages(ctx, influencerId, msgs);

        // track conversation ID
        Set<String> ids = new HashSet<>(prefs(ctx).getStringSet(KEY_CONV_IDS, new HashSet<>()));
        ids.add(String.valueOf(influencerId));
        prefs(ctx).edit().putStringSet(KEY_CONV_IDS, ids).apply();
    }

    /** Get all messages for a conversation */
    public static List<Message> getMessages(Context ctx, int influencerId) {
        String json = prefs(ctx).getString("conv_" + influencerId, "[]");
        List<Message> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new Message(
                    obj.getString("text"),
                    obj.getBoolean("isSent"),
                    obj.getString("time")
                ));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    /** Get all conversation influencer IDs */
    public static List<Integer> getConversationIds(Context ctx) {
        Set<String> ids = prefs(ctx).getStringSet(KEY_CONV_IDS, new HashSet<>());
        List<Integer> result = new ArrayList<>();
        for (String id : ids) {
            try { result.add(Integer.parseInt(id)); }
            catch (NumberFormatException ignored) {}
        }
        return result;
    }

    /** Check if a conversation exists */
    public static boolean hasConversation(Context ctx, int influencerId) {
        return prefs(ctx).getStringSet(KEY_CONV_IDS, new HashSet<>())
                .contains(String.valueOf(influencerId));
    }

    /** Get last message text for inbox preview */
    public static String getLastMessageText(Context ctx, int influencerId) {
        List<Message> msgs = getMessages(ctx, influencerId);
        if (msgs.isEmpty()) return "";
        return msgs.get(msgs.size() - 1).text;
    }

    /** Get last message time for inbox preview */
    public static String getLastMessageTime(Context ctx, int influencerId) {
        List<Message> msgs = getMessages(ctx, influencerId);
        if (msgs.isEmpty()) return "";
        return msgs.get(msgs.size() - 1).time;
    }

    /** Save liked influencer IDs */
    public static void toggleLike(Context ctx, int influencerId) {
        SharedPreferences p = ctx.getSharedPreferences("ib_likes", Context.MODE_PRIVATE);
        Set<String> liked = new HashSet<>(p.getStringSet("liked", new HashSet<>()));
        String key = String.valueOf(influencerId);
        if (liked.contains(key)) liked.remove(key);
        else liked.add(key);
        p.edit().putStringSet("liked", liked).apply();
    }

    public static boolean isLiked(Context ctx, int influencerId) {
        SharedPreferences p = ctx.getSharedPreferences("ib_likes", Context.MODE_PRIVATE);
        return p.getStringSet("liked", new HashSet<>()).contains(String.valueOf(influencerId));
    }

    private static void saveMessages(Context ctx, int influencerId, List<Message> msgs) {
        JSONArray arr = new JSONArray();
        for (Message m : msgs) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("text", m.text);
                obj.put("isSent", m.isSent);
                obj.put("time", m.time);
                arr.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs(ctx).edit().putString("conv_" + influencerId, arr.toString()).apply();
    }
}
