package com.moviepro.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    setContentView(R.layout.list);
  }
  @Override protected void onStart() {
    super.onStart();
    ListView list = findViewById(R.id.items);
    Api.get(this, "series?select=*&order=created_at.desc", data -> {
      list.setAdapter(new Rows(data, "poster_url", o -> o.optString("title")));
      ((TextView) findViewById(R.id.info)).setText(data.length() == 0 ? "لا توجد مسلسلات بعد" : "أحدث المسلسلات");
      list.setOnItemClickListener((p, v, i, id) -> startActivity(
          new Intent(this, SeriesActivity.class).putExtra("series", data.optJSONObject(i).toString())));
    });
  }
}
