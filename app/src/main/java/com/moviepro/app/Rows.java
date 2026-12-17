package com.moviepro.app;
import android.view.*;
import android.widget.*;
import com.bumptech.glide.Glide;
import org.json.*;
import java.util.function.Function;

final class Rows extends BaseAdapter {
  private final JSONArray data;
  private final Function<JSONObject, String> label;
  private final String image;
  Rows(JSONArray d, String img, Function<JSONObject, String> l) { data = d; image = img; label = l; }
  public int getCount() { return data.length(); }
  public JSONObject getItem(int i) { return data.optJSONObject(i); }
  public long getItemId(int i) { return i; }
  public View getView(int i, View v, ViewGroup p) {
    if (v == null) v = LayoutInflater.from(p.getContext()).inflate(R.layout.row, p, false);
    JSONObject o = getItem(i);
    ((TextView) v.findViewById(R.id.name)).setText(label.apply(o));
    Glide.with(v).load(o.isNull(image) ? null : o.optString(image)).into((ImageView) v.findViewById(R.id.thumb));
    return v;
  }
}
