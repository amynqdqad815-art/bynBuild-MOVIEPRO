package com.moviepro.app;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import org.json.*;
import java.util.*;

public class PlayerActivity extends AppCompatActivity {
  private ExoPlayer player;
  private SharedPreferences prefs;
  private String currentId;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    setContentView(R.layout.player);
    prefs = getSharedPreferences("watch", MODE_PRIVATE);
    currentId = b != null ? b.getString("id") : getIntent().getStringExtra("id");
  }
  @Override protected void onStart() {
    super.onStart();
    List<MediaItem> items = new ArrayList<>();
    int start = 0;
    try {
      JSONArray all = new JSONArray(getIntent().getStringExtra("episodes"));
      for (int i = 0; i < all.length(); i++) {
        JSONObject o = all.getJSONObject(i);
        MediaItem.Builder m = new MediaItem.Builder().setMediaId(o.getString("id")).setUri(o.getString("video_url"));
        if (!o.isNull("subtitle_url") && !o.optString("subtitle_url").isEmpty())
          m.setSubtitleConfigurations(Collections.singletonList(
              new MediaItem.SubtitleConfiguration.Builder(Uri.parse(o.getString("subtitle_url")))
                  .setMimeType(MimeTypes.TEXT_VTT).setLanguage("ar").build()));
        if (o.getString("id").equals(currentId)) start = i;
        items.add(m.build());
      }
    } catch (JSONException e) { finish(); return; }
    player = new ExoPlayer.Builder(this).build();
    ((PlayerView) findViewById(R.id.player)).setPlayer(player);
    player.addListener(new Player.Listener() {
      @Override public void onPositionDiscontinuity(Player.PositionInfo old, Player.PositionInfo now, int reason) {
        if (old.mediaItemIndex == now.mediaItemIndex || old.mediaItem == null || now.mediaItem == null) return;
        save(old.mediaItem.mediaId, reason == Player.DISCONTINUITY_REASON_AUTO_TRANSITION ? 0 : old.positionMs);
        currentId = now.mediaItem.mediaId;
        remember();
        player.seekTo(prefs.getLong("pos_" + currentId, 0));
      }
      @Override public void onPlaybackStateChanged(int state) {
        if (state == Player.STATE_ENDED) save(currentId, 0);
      }
      @Override public void onPlayerError(PlaybackException e) {
        Toast.makeText(PlayerActivity.this, "تعذر تشغيل الفيديو", Toast.LENGTH_LONG).show();
      }
    });
    player.setMediaItems(items, start, prefs.getLong("pos_" + currentId, 0));
    remember();
    player.prepare();
    player.play();
  }
  private void save(String id, long pos) { prefs.edit().putLong("pos_" + id, pos).apply(); }
  private void remember() {
    prefs.edit().putString("last_" + getIntent().getStringExtra("series"), currentId).apply();
  }
  @Override protected void onSaveInstanceState(Bundle b) {
    super.onSaveInstanceState(b);
    b.putString("id", currentId);
  }
  @Override protected void onStop() {
    if (player != null) {
      save(currentId, player.getPlaybackState() == Player.STATE_ENDED ? 0 : player.getCurrentPosition());
      player.release();
      player = null;
    }
    super.onStop();
  }
}
