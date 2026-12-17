package com.moviepro.app;
import android.app.Activity;
import android.widget.Toast;
import org.json.JSONArray;
import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.function.Consumer;

final class Api {
  // ضع بيانات مشروعك من Supabase
  static final String URL_BASE = "https://YOUR_PROJECT.supabase.co";
  static final String KEY = "YOUR_ANON_KEY";

  static void get(Activity a, String query, Consumer<JSONArray> done) {
    new Thread(() -> {
      try {
        HttpURLConnection c = (HttpURLConnection) new URL(URL_BASE + "/rest/v1/" + query).openConnection();
        c.setRequestProperty("apikey", KEY);
        c.setConnectTimeout(15000);
        c.setReadTimeout(15000);
        try (InputStream in = c.getInputStream(); Scanner s = new Scanner(in, "UTF-8")) {
          JSONArray r = new JSONArray(s.useDelimiter("\\A").next());
          a.runOnUiThread(() -> { if (!a.isDestroyed()) done.accept(r); });
        }
      } catch (Exception e) {
        a.runOnUiThread(() -> Toast.makeText(a, "تعذر تحميل البيانات", Toast.LENGTH_LONG).show());
      }
    }).start();
  }
}
