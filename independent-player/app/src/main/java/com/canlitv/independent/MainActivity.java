package com.canlitv.independent;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.ui.PlayerView;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final String DEFAULT_PLAYLIST_URL = "builtin://channels-tr.m3u";
    private static final String REMOTE_SOURCE_URL = "https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u";
    private boolean repairingPlayback = false;

    static class VideoChoice {
        Tracks.Group group;
        int trackIndex;
        String label;
        VideoChoice(Tracks.Group g, int i, String l) { group=g; trackIndex=i; label=l; }
    }

    static class Channel {
        String name, url, group, logo;
        Channel(String n, String u, String g, String l) { name=n; url=u; group=g; logo=l; }
    }

    private final ArrayList<Channel> channels = new ArrayList<>();
    private ExoPlayer player;
    private DefaultTrackSelector trackSelector;
    private PlayerView playerView;
    private LinearLayout channelItems, overlayPanel, rootLayout;
    private FrameLayout videoFrame;
    private View titleView, playlistEntry, statusView, nowPlayingView;
    private TextView fullscreenButton;
    private boolean fullscreen = false;
    private EditText playlistUrl;
    private TextView status, nowPlaying, overlayToggle, qualityButton;
    private ScrollView channelScroll;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private int selectedChannel = -1;
    private boolean overlayVisible = true;
    private SharedPreferences prefs;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(10,15,23));
        getWindow().setNavigationBarColor(Color.BLACK);
        prefs = getSharedPreferences("canlitv_settings", MODE_PRIVATE);
        trackSelector = new DefaultTrackSelector(this);
        player = new ExoPlayer.Builder(this).setTrackSelector(trackSelector).build();
        player.addListener(new Player.Listener() {
            @Override public void onPlayerError(androidx.media3.common.PlaybackException error) {
                android.util.Log.e("CanliTV", "Playback error: " + error.getErrorCodeName(), error);
                runOnUiThread(() -> status.setText("Yayın hatası: " + error.getErrorCodeName() + ". Alternatif adres kontrol ediliyor..."));
                try {
                    repairCurrentChannel();
                } catch (Exception ex) {
                    android.util.Log.e("CanliTV", "Repair start failed", ex);
                    runOnUiThread(() -> status.setText("Yayın açılamadı: " + ex.getMessage()));
                }
            }
        });

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.rgb(10,15,23));

        TextView title = new TextView(this);
        title.setText("CANLI TV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(21);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setPadding(dp(16),dp(8),dp(16),dp(8));
        titleView = title;
        rootLayout.addView(title, new LinearLayout.LayoutParams(-1,dp(48)));

        LinearLayout entry = new LinearLayout(this);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setPadding(dp(8),dp(2),dp(8),dp(2));
        playlistUrl = new EditText(this);
        playlistUrl.setSingleLine(true);
        playlistUrl.setTextColor(Color.WHITE);
        playlistUrl.setHintTextColor(Color.LTGRAY);
        playlistUrl.setHint("M3U / M3U8 liste adresi");
        playlistUrl.setText(prefs.getString("playlist_url",""));
        playlistUrl.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        entry.addView(playlistUrl,new LinearLayout.LayoutParams(0,dp(48),1));
        Button load = new Button(this);
        load.setText("YENİLE");
        entry.addView(load,new LinearLayout.LayoutParams(dp(88),dp(48)));
        playlistEntry = entry;
        rootLayout.addView(entry);

        status = new TextView(this);
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(12);
        status.setPadding(dp(12),dp(3),dp(12),dp(5));
        status.setText("Kanal listesi adresini girip Yükle'ye dokunun.");
        statusView = status;
        rootLayout.addView(status);

        videoFrame = new FrameLayout(this);
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(true);
        videoFrame.addView(playerView,new FrameLayout.LayoutParams(-1,-1));

        qualityButton = new TextView(this);
        qualityButton.setText("⚙  KALİTE");
        qualityButton.setTextColor(Color.WHITE);
        qualityButton.setTextSize(12);
        qualityButton.setTypeface(Typeface.DEFAULT_BOLD);
        qualityButton.setGravity(Gravity.CENTER);
        qualityButton.setPadding(dp(12),dp(7),dp(12),dp(7));
        GradientDrawable qualityBg = new GradientDrawable();
        qualityBg.setColor(0xCC101722);
        qualityBg.setCornerRadius(dp(8));
        qualityButton.setBackground(qualityBg);
        FrameLayout.LayoutParams qualityLp = new FrameLayout.LayoutParams(-2,dp(38),Gravity.TOP | Gravity.RIGHT);
        qualityLp.setMargins(0,dp(8),dp(8),0);
        videoFrame.addView(qualityButton,qualityLp);

        fullscreenButton = new TextView(this);
        fullscreenButton.setText("⛶ TAM EKRAN");
        fullscreenButton.setTextColor(Color.WHITE);
        fullscreenButton.setTextSize(12);
        fullscreenButton.setTypeface(Typeface.DEFAULT_BOLD);
        fullscreenButton.setGravity(Gravity.CENTER);
        fullscreenButton.setPadding(dp(12),dp(7),dp(12),dp(7));
        GradientDrawable fullscreenBg = new GradientDrawable();
        fullscreenBg.setColor(0xCC101722);
        fullscreenBg.setCornerRadius(dp(8));
        fullscreenButton.setBackground(fullscreenBg);
        FrameLayout.LayoutParams fullscreenLp = new FrameLayout.LayoutParams(-2,dp(38),Gravity.BOTTOM | Gravity.RIGHT);
        fullscreenLp.setMargins(0,0,dp(8),dp(8));
        videoFrame.addView(fullscreenButton,fullscreenLp);
        fullscreenButton.setOnClickListener(v -> toggleFullscreen());

        overlayPanel = new LinearLayout(this);
        overlayPanel.setOrientation(LinearLayout.VERTICAL);
        overlayPanel.setPadding(dp(5),dp(5),dp(5),dp(5));
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(0xB8101722);
        panelBg.setCornerRadius(dp(10));
        overlayPanel.setBackground(panelBg);

        overlayToggle = new TextView(this);
        overlayToggle.setText("☰  KANALLAR");
        overlayToggle.setTextColor(Color.WHITE);
        overlayToggle.setTextSize(13);
        overlayToggle.setTypeface(Typeface.DEFAULT_BOLD);
        overlayToggle.setGravity(Gravity.CENTER_VERTICAL);
        overlayToggle.setPadding(dp(10),0,dp(8),0);
        overlayToggle.setBackgroundColor(0x553A4655);
        overlayPanel.addView(overlayToggle,new LinearLayout.LayoutParams(-1,dp(38)));

        channelScroll = new ScrollView(this);
        channelScroll.setFillViewport(false);
        channelScroll.setSmoothScrollingEnabled(true);
        channelScroll.setVerticalScrollBarEnabled(true);
        channelScroll.setScrollbarFadingEnabled(false);
        channelScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        channelItems = new LinearLayout(this);
        channelItems.setOrientation(LinearLayout.VERTICAL);
        channelScroll.addView(channelItems, new ScrollView.LayoutParams(-1, -2));
        overlayPanel.addView(channelScroll,new LinearLayout.LayoutParams(-1,0,1));

        FrameLayout.LayoutParams overlayLp = new FrameLayout.LayoutParams(dp(174),dp(300),Gravity.TOP | Gravity.LEFT);
        overlayLp.setMargins(dp(8),dp(8),0,0);
        videoFrame.addView(overlayPanel,overlayLp);
        updateChannelPanelSize();
        rootLayout.addView(videoFrame,new LinearLayout.LayoutParams(-1,0,1));

        nowPlaying = new TextView(this);
        nowPlaying.setTextColor(Color.WHITE);
        nowPlaying.setTextSize(13);
        nowPlaying.setPadding(dp(12),dp(7),dp(12),dp(7));
        nowPlaying.setText("Şu anda oynatılan: -");
        nowPlayingView = nowPlaying;
        rootLayout.addView(nowPlaying);

        setContentView(rootLayout);
        load.setOnClickListener(v -> {
            String value = playlistUrl.getText().toString().trim();
            loadPlaylist("Yerleşik Türkiye kanal listesi".equals(value) ? DEFAULT_PLAYLIST_URL : value);
        });
        qualityButton.setOnClickListener(v -> showQualityDialog());
        overlayToggle.setOnClickListener(v -> {
            overlayVisible = !overlayVisible;
            channelScroll.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            overlayToggle.setText(overlayVisible ? "☰  KANALLAR" : "☰  LİSTEYİ AÇ");
        });

        String saved = prefs.getString("playlist_url","");
        if (saved.isEmpty() || saved.startsWith("https://raw.githubusercontent.com/ersindede04-cmyk/canli-tv-apk-recovery/")) {
            saved = DEFAULT_PLAYLIST_URL;
        }
        playlistUrl.setText(DEFAULT_PLAYLIST_URL.equals(saved) ? "Yerleşik Türkiye kanal listesi" : saved);
        if (!saved.isEmpty()) loadPlaylist(saved);
    }

    private void toggleFullscreen() {
        fullscreen = !fullscreen;
        int immersiveFlags = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        getWindow().getDecorView().setSystemUiVisibility(fullscreen ? immersiveFlags : View.SYSTEM_UI_FLAG_VISIBLE);
        titleView.setVisibility(fullscreen ? View.GONE : View.VISIBLE);
        playlistEntry.setVisibility(fullscreen ? View.GONE : View.VISIBLE);
        statusView.setVisibility(fullscreen ? View.GONE : View.VISIBLE);
        nowPlayingView.setVisibility(fullscreen ? View.GONE : View.VISIBLE);
        fullscreenButton.setText(fullscreen ? "⤢ TAM EKRANDAN ÇIK" : "⛶ TAM EKRAN");
        setRequestedOrientation(fullscreen ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
    }

    private void updateChannelPanelSize() {
        if (overlayPanel == null || videoFrame == null) return;
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        boolean tabletLike = Math.min(metrics.widthPixels, metrics.heightPixels) / metrics.density >= 600f;
        boolean landscape = metrics.widthPixels > metrics.heightPixels;
        int panelWidth = dp(tabletLike ? (landscape ? 238 : 220) : 174);
        int panelHeight = dp(tabletLike ? (landscape ? 390 : 440) : (landscape ? 260 : 300));
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) overlayPanel.getLayoutParams();
        lp.width = Math.min(panelWidth, Math.max(dp(140), metrics.widthPixels - dp(24)));
        lp.height = Math.min(panelHeight, Math.max(dp(180), metrics.heightPixels - dp(180)));
        overlayPanel.setLayoutParams(lp);
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        videoFrame.post(this::updateChannelPanelSize);
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void loadPlaylist(String address) {
        boolean bundled = DEFAULT_PLAYLIST_URL.equals(address);
        if (!bundled && !(address.startsWith("https://") || address.startsWith("http://"))) {
            status.setText("Geçerli bir HTTP veya HTTPS M3U adresi girin.");
            return;
        }
        prefs.edit().putString("playlist_url",address).apply();
        status.setText("Kanal listesi yükleniyor...");
        io.execute(() -> {
            ArrayList<Channel> found = new ArrayList<>();
            HttpURLConnection connection = null;
            try {
                BufferedReader reader;
                if (bundled) {
                    reader = new BufferedReader(new InputStreamReader(getAssets().open("channels-tr.m3u"), "UTF-8"));
                } else {
                    URL listUrl = new URL(address);
                    connection = (HttpURLConnection) listUrl.openConnection();
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(25000);
                    connection.setRequestProperty("User-Agent","CanliTVIndependent/1.1");
                    int response = connection.getResponseCode();
                    if (response < 200 || response >= 300) throw new Exception("HTTP " + response);
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream(),"UTF-8"));
                }
                String line, name = "Kanal", group = "", logo = "";
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("#EXTINF")) {
                        int comma = line.lastIndexOf(',');
                        name = comma >= 0 ? line.substring(comma+1).trim() : "Kanal";
                        group = attribute(line,"group-title");
                        logo = attribute(line,"tvg-logo");
                    } else if (!line.isEmpty() && !line.startsWith("#")) {
                        try {
                            String stream = URI.create(address).resolve(line).toString();
                            if (stream.startsWith("http://") || stream.startsWith("https://")) {
                                found.add(new Channel(name,stream,group,logo));
                            }
                        } catch (Exception ignored) { }
                        name = "Kanal"; group = ""; logo = "";
                    }
                }
                reader.close();
                int refreshedLinks = 0;
                if (bundled) {
                    // Önce daha önce başarıyla alınmış adresleri uygula; internet yoksa bunlar çevrimdışı önbellek görevi görür.
                    for (Channel c : found) {
                        String cached = prefs.getString("link_" + normalizeChannelName(c.name), "");
                        if (cached.startsWith("https://") && isTrustedStreamHost(cached)) c.url = cached;
                    }
                    try {
                        ArrayList<Channel> remote = fetchRemoteCandidates();
                        for (Channel candidate : remote) {
                            String key = normalizeChannelName(candidate.name);
                            if (key.isEmpty() || key.contains("sozcutv")) continue; // upstream Sözcü TV kaydı ATV yayınına eşleşiyor.
                            for (Channel current : found) {
                                if (key.equals(normalizeChannelName(current.name)) && !candidate.url.equals(current.url)) {
                                    current.url = candidate.url;
                                    prefs.edit().putString("link_" + key, candidate.url).apply();
                                    refreshedLinks++;
                                    break;
                                }
                            }
                        }
                    } catch (Exception ignored) { }
                }
                final int updatedCount = refreshedLinks;
                runOnUiThread(() -> {
                    channels.clear();
                    channels.addAll(found);
                    selectedChannel = -1;
                    renderChannels();
                    status.setText(channels.size() + " kanal yüklendi. " +
                        (updatedCount > 0 ? updatedCount + " yayın adresi yenilendi." : "Adres güncellemesi kontrol edildi."));
                });
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Liste yüklenemedi: " + e.getMessage()));
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private ArrayList<Channel> fetchRemoteCandidates() throws Exception {
        ArrayList<Channel> result = new ArrayList<>();
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(REMOTE_SOURCE_URL).openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(15000);
            connection.setRequestProperty("User-Agent", "CanliTVIndependent/1.4");
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("Kaynak HTTP " + code);
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
            String line, name = "Kanal", group = "", logo = "";
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#EXTINF")) {
                    int comma = line.lastIndexOf(',');
                    name = comma >= 0 ? line.substring(comma + 1).trim() : "Kanal";
                    group = attribute(line, "group-title");
                    logo = attribute(line, "tvg-logo");
                } else if (!line.isEmpty() && !line.startsWith("#")) {
                    try {
                        String stream = URI.create(REMOTE_SOURCE_URL).resolve(line).toString();
                        if (stream.startsWith("https://") && isTrustedStreamHost(stream)
                                && !name.toLowerCase(Locale.forLanguageTag("tr-TR")).contains("sözcü")) {
                            result.add(new Channel(name, stream, group, logo));
                        }
                    } catch (Exception ignored) { }
                    name = "Kanal"; group = ""; logo = "";
                }
            }
            reader.close();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return result;
    }

    private boolean isTrustedStreamHost(String address) {
        try {
            String host = new URL(address).getHost().toLowerCase(Locale.US);
            String[] allowed = {
                "medya.trt.com.tr", "daioncdn.net", "ercdn.net", "mncdn.com",
                "yayin.com.tr", "tgrthaber.com", "duhnet.tv", "powerapp.com.tr",
                "cine1.com.tr", "tjk.org", "taksimbilisim.com", "artidijitalmedya.com",
                "ensonhaber.com", "tv42.com.tr", "yoltv.com", "ekoturk.net",
                "bikanal.com", "edessatv.com", "castpin.com", "rocketcdn.com",
                "radyotelekomtv.com", "radyotelekom.com"
            };
            for (String suffix : allowed) if (host.equals(suffix) || host.endsWith("." + suffix)) return true;
        } catch (Exception ignored) { }
        return false;
    }

    private String normalizeChannelName(String name) {
        if (name == null) return "";
        String value = name.toLowerCase(Locale.forLanguageTag("tr-TR"))
            .replaceAll("\\s*\\([^)]*\\)", "")
            .replaceAll("\\s+(sd|hd|uhd|1080p|720p|576p|480p|360p)$", "")
            .replaceAll("[^\\p{L}\\p{N}]", "");
        return value;
    }

    private void repairCurrentChannel() {
        if (repairingPlayback || selectedChannel < 0 || selectedChannel >= channels.size()) return;
        final int index = selectedChannel;
        final Channel current = channels.get(index);
        repairingPlayback = true;
        runOnUiThread(() -> status.setText(current.name + " yayını açılamadı. Yeni adres aranıyor..."));
        io.execute(() -> {
            String replacement = null;
            try {
                String key = normalizeChannelName(current.name);
                for (Channel candidate : fetchRemoteCandidates()) {
                    if (key.equals(normalizeChannelName(candidate.name)) && !candidate.url.equals(current.url)) {
                        replacement = candidate.url;
                        break;
                    }
                }
            } catch (Exception ignored) { }
            final String newUrl = replacement;
            runOnUiThread(() -> {
                repairingPlayback = false;
                if (newUrl != null && index < channels.size() && channels.get(index) == current) {
                    current.url = newUrl;
                    prefs.edit().putString("link_" + normalizeChannelName(current.name), newUrl).apply();
                    status.setText(current.name + " için yeni adres bulundu, tekrar deneniyor...");
                    player.setMediaItem(MediaItem.fromUri(newUrl));
                    player.prepare();
                    player.play();
                } else {
                    status.setText(current.name + " için kaynakta yeni adres bulunamadı. Daha sonra yeniden deneyin.");
                }
            });
        });
    }

    private String attribute(String line, String key) {
        Matcher matcher = Pattern.compile(key + "=\"([^\"]*)\"",Pattern.CASE_INSENSITIVE).matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }

    private void renderChannels() {
        channelItems.removeAllViews();
        String lastGroup = null;
        for (int i=0; i<channels.size(); i++) {
            final int index = i;
            Channel channel = channels.get(i);
            String group = channel.group == null ? "" : channel.group.trim();
            if (!group.isEmpty() && !group.equals(lastGroup)) {
                TextView heading = new TextView(this);
                heading.setText(group.toUpperCase(Locale.forLanguageTag("tr-TR")));
                heading.setTextColor(0xFFFFD36A);
                heading.setTextSize(10);
                heading.setTypeface(Typeface.DEFAULT_BOLD);
                heading.setPadding(dp(8),dp(8),dp(4),dp(3));
                channelItems.addView(heading);
                lastGroup = group;
            }
            TextView item = new TextView(this);
            item.setText(channel.name);
            item.setTextColor(Color.WHITE);
            item.setTextSize(12);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setMaxLines(2);
            item.setPadding(dp(9),dp(7),dp(5),dp(7));
            item.setBackgroundColor(index == selectedChannel ? 0xAA315B80 : 0x33202B39);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,dp(39));
            lp.setMargins(0,dp(2),0,dp(2));
            channelItems.addView(item,lp);
            item.setOnClickListener(v -> play(index));
        }
    }


    private void showQualityDialog() {
        ArrayList<VideoChoice> choices = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        labels.add("Otomatik (önerilen)");
        Tracks tracks = player.getCurrentTracks();
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() != C.TRACK_TYPE_VIDEO) continue;
            for (int i = 0; i < group.length; i++) {
                if (!group.isTrackSupported(i)) continue;
                androidx.media3.common.Format format = group.getTrackFormat(i);
                if (format.height <= 0) continue;
                String label = format.height + "p";
                if (format.height == 240) label += " · en düşük veri";
                else if (format.height == 360) label += " · düşük veri";
                if (format.width > 0) label += " (" + format.width + "×" + format.height + ")";
                if (format.bitrate > 0) label += " · " + Math.round(format.bitrate / 1000f) + " kbps";
                choices.add(new VideoChoice(group, i, label));
                labels.add(label);
            }
        }
        if (choices.isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("Görüntü kalitesi")
                .setMessage("Bu yayın çözünürlük seçeneklerini henüz bildirmedi. Yayın otomatik kalitede oynatılıyor olabilir.")
                .setPositiveButton("Tamam", null)
                .show();
            return;
        }
        String[] options = labels.toArray(new String[0]);
        new AlertDialog.Builder(this)
            .setTitle("Görüntü kalitesi")
            .setItems(options, (dialog, which) -> {
                if (which == 0) {
                    player.setTrackSelectionParameters(
                        player.getTrackSelectionParameters().buildUpon()
                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                            .build());
                    qualityButton.setText("⚙  OTOMATİK");
                } else {
                    VideoChoice choice = choices.get(which - 1);
                    player.setTrackSelectionParameters(
                        player.getTrackSelectionParameters().buildUpon()
                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                            .setOverrideForType(new TrackSelectionOverride(
                                choice.group.getMediaTrackGroup(), choice.trackIndex))
                            .build());
                    qualityButton.setText("⚙  " + choice.label);
                }
            })
            .setNegativeButton("Kapat", null)
            .show();
    }

    private void play(int index) {
        if (index < 0 || index >= channels.size()) return;
        Channel channel = channels.get(index);
        selectedChannel = index;
        repairingPlayback = false;
        renderChannels();
        nowPlaying.setText("Şu anda oynatılan: " + channel.name);
        status.setText("Yayın açılıyor...");
        try {
            if (player == null) throw new IllegalStateException("Oynatıcı hazır değil.");
            player.stop();
            player.clearMediaItems();
            player.setTrackSelectionParameters(
                player.getTrackSelectionParameters().buildUpon()
                    .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                    .build());
            qualityButton.setText("⚙  KALİTE");
            player.setMediaItem(MediaItem.fromUri(channel.url));
            player.prepare();
            player.play();
            // Kanal listesinden ilk seçimde otomatik tam ekrana geç; sonraki kanal seçimlerinde
            // zaten tam ekrandaysa görünümü ve kanal panelini koru.
            if (!fullscreen) toggleFullscreen();
        } catch (Exception ex) {
            android.util.Log.e("CanliTV", "Channel start failed: " + channel.name, ex);
            status.setText("Kanal başlatılamadı: " + ex.getClass().getSimpleName()
                + (ex.getMessage() == null ? "" : " · " + ex.getMessage()));
            Toast.makeText(this, "Yayın başlatılamadı. Başka bir kanal deneyin.", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onStop() {
        super.onStop();
        if (player != null) player.pause();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (player != null) player.release();
        io.shutdownNow();
    }
}