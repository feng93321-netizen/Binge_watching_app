package com.cupfox.app;

import android.util.Log;

import org.json.JSONObject;
import java.io.File;

public final class EncCache {
    private static final String TAG = "CupfoxBridge";
    private static File cacheFile;

    public static void init(android.content.Context ctx) {
        try {
            cacheFile = new File(ctx.getFilesDir(), "web/data/playenc.json");
        } catch (Exception e) {
            cacheFile = null;
        }
    }

    /**
     * 从 playenc.json 读 enc。命中返回 enc 字符串，未命中返回 null。
     */
    public static String get(String playHref) {
        if (cacheFile == null || !cacheFile.exists()) return null;
        try {
            String raw = readFile(cacheFile);
            JSONObject obj = new JSONObject(raw);
            Object v = obj.opt(playHref);
            if (v == null) return null;
            if (v instanceof JSONObject) return ((JSONObject) v).optString("enc", "");
            if (v instanceof String) return (String) v;
        } catch (Exception e) {
            Log.w(TAG, "enc cache read failed: " + e.getMessage());
        }
        return null;
    }

    /**
     * 把 enc 写入 playenc.json。
     */
    public static void put(String playHref, String enc) {
        if (cacheFile == null || enc == null || enc.isEmpty()) return;
        try {
            JSONObject obj = new JSONObject();
            if (cacheFile.exists()) {
                String raw = readFile(cacheFile);
                try { obj = new JSONObject(raw); } catch (Exception ignored) {}
            }
            JSONObject entry = new JSONObject();
            entry.put("enc", enc);
            entry.put("ts", System.currentTimeMillis() / 1000.0);
            obj.put(playHref, entry);
            File tmp = new File(cacheFile.getAbsolutePath() + ".tmp");
            write(tmp, obj.toString());
            if (cacheFile.exists()) cacheFile.delete();
            tmp.renameTo(cacheFile);
        } catch (Exception e) {
            Log.w(TAG, "enc cache write failed: " + e.getMessage());
        }
    }

    /** Remove encrypted playback parameters created before a new verification. */
    public static void clear() {
        try {
            if (cacheFile != null && cacheFile.exists() && !cacheFile.delete()) {
                Log.w(TAG, "enc cache could not be cleared");
            }
        } catch (Exception e) {
            Log.w(TAG, "enc cache clear failed: " + e.getMessage());
        }
    }

    private static String readFile(File f) throws Exception {
        byte[] data = new byte[(int) f.length()];
        java.io.FileInputStream in = new java.io.FileInputStream(f);
        int off = 0;
        while (off < data.length) {
            int n = in.read(data, off, data.length - off);
            if (n < 0) break;
            off += n;
        }
        in.close();
        return new String(data, "UTF-8");
    }

    private static void write(File f, String content) throws Exception {
        java.io.FileOutputStream out = new java.io.FileOutputStream(f);
        byte[] bytes = content.getBytes("UTF-8");
        out.write(bytes);
        out.close();
    }
}
