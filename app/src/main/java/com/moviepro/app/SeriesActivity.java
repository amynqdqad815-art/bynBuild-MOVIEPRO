package com.moviepro.app;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import org.json.*;
import java.util.ArrayList;

public class SeriesActivity extends AppCompatActivity {
  private JSONObject series;
  private int season = 0;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    setContentView(R.layout.list);
    try { series = new JSONObject(getIntent().getStringExtra("series")); } catch (JSONException e) { finish(); }
    if (b != null) season = b.getInt("season");
  }
  @Override protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putInt("season", season);
  }
  @Override protected void onStart() {
    super.onStart();
    ImageView cover = findViewById(R.id.cover);
    cover.setVisibility(View.VISIBLE);
    Glide.with(this).load(series.optString("poster_url")).into(cover);
    ((TextView) findViewById(R.id.title)).setText(series.optString("title"));
    Api.get(this, "seasons?series_id=eq." + series.optString("id")
        + "&select=number,episodes(*)&order=number&episodes.order=number", this::show);
  }
  private void show(JSONArray seasons) {
    ((TextView) findViewById(R.id.info)).setText("سنة الإنتاج: " + series.optString("year", "-")
        + "  |  التقييم: " + series.optString("rating", "-") + "  |  المواسم: " + seasons.length()
        + "\n" + series.optString("description"));
    JSONArray all = new JSONArray();
    ArrayList<String> names = new ArrayList<>();
    for (int s = 0; s < seasons.length(); s++) {
      JSONObject o = seasons.optJSONObject(s);
      names.add("الموسم " + o.optInt("number"));
      JSONArray eps = o.optJSONArray("episodes");
      for (int e = 0; e < eps.length(); e++) all.put(eps.optJSONObject(e));
    }
    Spinner spinner = findViewById(R.id.seasons);
    spinner.setVisibility(View.VISIBLE);
    spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
    spinner.setSelection(Math.min(season, Math.max(0, names.size() - 1)));
    ListView list = findViewById(R.id.items);
    spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
      public void onItemSelected(AdapterView<?> p, View v, int i, long id) {
        season = i;
        JSONArray eps = seasons.optJSONObject(i).optJSONArray("episodes");
        list.setAdapter(new Rows(eps, "thumb_url", o -> "▶ الحلقة " + o.optInt("number") + " – "
            + o.optString("title") + "\n" + o.optInt("duration_min") + " دقيقة"));
        list.setOnItemClickListener((a, row, j, x) -> play(all, eps.optJSONObject(j).optString("id")));
      }
      public void onNothingSelected(AdapterView<?> p) {}
    });
    String last = getSharedPreferences("watch", MODE_PRIVATE).getString("last_" + series.optString("id"), null);
    View resume = findViewById(R.id.resume);
    boolean found = false;
    for (int i = 0; i < all.length(); i++) found |= all.optJSONObject(i).optString("id").equals(last);
    resume.setVisibility(found ? View.VISIBLE : View.GONE);
    resume.setOnClickListener(v -> play(all, last));
  }
  private void play(JSONArray all, String id) {
    startActivity(new Intent(this, PlayerActivity.class).putExtra("episodes", all.toString())
        .putExtra("id", id).putExtra("series", series.optString("id")));
  }
}
