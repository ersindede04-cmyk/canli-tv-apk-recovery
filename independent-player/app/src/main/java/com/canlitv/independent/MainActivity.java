package com.canlitv.independent;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.content.Intent;
import android.app.AlertDialog;
import android.webkit.WebChromeClient;
import android.webkit.CookieManager;
import android.webkit.WebViewClient;
import android.webkit.WebView;
import android.webkit.WebSettings;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.LinearGradient;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.util.LruCache;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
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
import java.util.Collections;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    private static final String DEFAULT_PLAYLIST_URL = "builtin://channels-tr.m3u";
    private static final String REMOTE_SOURCE_URL = "https://raw.githubusercontent.com/alpayaydemir-ui/tv-kanal-listesi/main/turkiye-ucretsiz.m3u";
    private boolean repairingPlayback = false;
    // Art arda kanal geçişlerinde eski yayınların hata/kurtarma callback'lerini geçersiz kılar.
    private volatile long playbackGeneration = 0L;
    // Son oynatma adımını Java hata kaydına ekle; cihaz uygulamayı ana ekrana atarsa teşhise yardımcı olur.
    private volatile String lastPlaybackAction = "app-start";
    private volatile long lastPlaybackStartAtMs = 0L;
    private long lastUnknownRemoteToastAtMs = 0L;
    // Program/Channel +/- tuşlarını kısa aralıkta birleştirerek decoder'a art arda yük bindirme.
    private final Handler remoteChannelSwitchHandler = new Handler();
    private Runnable pendingRemoteChannelSwitch;
    private int pendingRemoteChannelIndex = -1;
    // S905X3 / Android 9 cihazlarda her tuş tekrarında decoder'ı yeniden başlatma.
    // Kısa aralıklı basışları tek kanal geçişinde birleştir.
    private static final long REMOTE_CHANNEL_SWITCH_DEBOUNCE_MS = 500L;
    private long lastRemoteRepeatAtMs = 0L;
    private static final long REMOTE_REPEAT_INTERVAL_MS = 650L;
    private final Handler controlsHandler = new Handler();
    private Runnable hidePlayerOverlays;

    static class VideoChoice {
        Tracks.Group group;
        int trackIndex;
        String label;
        VideoChoice(Tracks.Group g, int i, String l) { group=g; trackIndex=i; label=l; }
    }

    static class StreamVariant {
        String label, url;
        boolean youtube;
        StreamVariant(String l, String u) { label=l; url=u; youtube=false; }
        StreamVariant(String l, String u, boolean y) { label=l; url=u; youtube=y; }
    }

    static class Channel {
        String name, url, group, logo, tvgId = "";
        ArrayList<StreamVariant> variants = new ArrayList<>();
        Channel(String n, String u, String g, String l) { name=n; url=u; group=g; logo=l; }
    }

    private final ArrayList<Channel> channels = new ArrayList<>();
    private ExoPlayer player;
    private DefaultTrackSelector trackSelector;
    private PlayerView playerView;
    private WebView youtubeWebView;
    private boolean youtubePlaybackActive = false;
    private View youtubeCustomFullscreenView;
    private WebChromeClient.CustomViewCallback youtubeCustomViewCallback;
    // YouTube kendi tam ekran video katmanını decor üzerine eklediğinde,
    // kanal çekmecesi ve sol kenar tutamacı da bu katmanın üzerinde kalmalıdır.
    private ViewGroup youtubeOverlayOriginalParent;
    private ViewGroup.LayoutParams youtubeOverlayOriginalPanelParams;
    private ViewGroup.LayoutParams youtubeOverlayOriginalEdgeParams;
    private int youtubePreviousSystemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE;
    private LinearLayout channelItems, overlayPanel, rootLayout, contentLayout;
    private FrameLayout videoFrame;
    private View titleView, playlistEntry, statusView, nowPlayingView;
    private TextView fullscreenButton, orientationButton, channelEdgeToggle, screenModeButton, epgButton;
    private boolean manualOrientationSet = false;
    private boolean manualLandscape = false;
    private boolean fullscreen = false;
    private int screenMode = 0; // 0=smart auto, 1=crop, 2=stretch, 3=fit
    private EditText playlistUrl;
    private TextView status, nowPlaying, overlayToggle, qualityButton, favoriteToggle;
    private final Set<String> favorites = new HashSet<>();
    private final Set<String> attemptedPlaybackUrls = Collections.synchronizedSet(new HashSet<>());
    private boolean showingFavorites = false;
    private String channelSearchQuery = "";
    private String selectedHomeCategory = "";
    private boolean homeScreenActive = false;
    private boolean homeDashboardPending = false;
    private boolean categoryTransitionInProgress = false;
    private boolean homeCategoryTransitionPending = false;
    // A category tap received during another transition must not be lost after its chip highlight changes.
    private String pendingOverlayCategory = null;
    // Ulusal/Haber listeleri düşük güçlü TV kutularında 15'erli gruplar halinde oluşturulur.
    private static final int CHANNEL_BATCH_SIZE = 15;
    private ArrayList<Integer> progressiveRenderOrder = new ArrayList<>();
    private int progressiveRenderPosition = 0;
    private String progressiveLastGroup = null;
    private boolean progressiveRenderEnabled = false;
    // 1.8.74: category batch rendering is generation-scoped and lifecycle-guarded.
    private boolean progressiveBatchPending = false;
    // Invalidates delayed batch/logo callbacks whenever a category is switched.
    private int channelRenderGeneration = 0;
    private ScrollView channelScroll;
    private LinearLayout categoryStrip;
    private HorizontalScrollView categoryHorizontalScroll;
    private LinearLayout categoryAccordionHeader;
    private TextView categoryAccordionArrow;
    private boolean categoryAccordionExpanded = false;
    private int selectedCategoryChipIndex = -1;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final ExecutorService channelLogoExecutor = Executors.newFixedThreadPool(2);
    // Düşük RAM'li Android TV Box cihazlarında logo bitmap'lerinin belleği sınırsız büyütmesini önle.
    private int logoCacheBudgetBytes = 2 * 1024 * 1024;
    private final LruCache<String, Bitmap> channelLogoCache = new LruCache<String, Bitmap>(2 * 1024 * 1024) {
        @Override protected int sizeOf(String key, Bitmap value) {
            return value == null || value.isRecycled() ? 0 : Math.max(1, value.getByteCount());
        }
    };
    private final Set<String> channelLogoFailures = Collections.synchronizedSet(new HashSet<>());
    private final Map<String, Integer> channelLogoRetryCounts = Collections.synchronizedMap(new HashMap<>());
    private final Map<String, ArrayList<LogoTarget>> channelLogoWaiters = Collections.synchronizedMap(new HashMap<>());
    // Aynı ImageView için aynı logo isteğinin kaydırma olaylarıyla tekrar tekrar kuyruğa girmesini önle.
    private final Set<ImageView> channelLogoInFlight = Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<ImageView, Boolean>());
    private static final class LogoTarget {
        final ImageView image; final TextView fallback; final Channel channel;
        LogoTarget(ImageView image, TextView fallback, Channel channel) {
            this.image=image; this.fallback=fallback; this.channel=channel;
        }
    }
    private final Handler channelLogoHandler = new Handler();
    private Runnable channelLogoScheduleRunnable;
    private View channelLogoOverlay;
    private Runnable hideChannelLogoOverlay;
    private int selectedChannel = -1;
    private boolean overlayVisible = true;
    private boolean tvLayoutActive = false;
    private boolean quickChannelGesture = false;
    private boolean quickChannelHoldTriggered = false;
    private float quickChannelLastY = 0f;
    private float quickChannelDownX = 0f;
    private float quickChannelDownY = 0f;
    private final Handler quickChannelHandler = new Handler();
    private final Handler channelOverlayAutoHideHandler = new Handler();
    private Runnable channelOverlayAutoHideRunnable;
    private static final long CHANNEL_OVERLAY_AUTO_HIDE_MS = 8000L;
    private Runnable quickChannelHoldRunnable;
    private float edgeSwipeStartX = 0f;
    private boolean edgeSwipeOpened = false;
    // Bazı Android TV Box cihazları TV UI mode veya dokunmatik donanım
    // bilgisini doğru bildirmez. Gerçek D-pad olayı gelince kumanda modunu algıla.
    private boolean remoteNavigationActive = false;
    private volatile boolean playlistLoading = false;
    private SharedPreferences prefs;
    private volatile EpgGuide epgGuide;
    private volatile boolean epgLoading = false;

    // Sayısal kanal seçimi: çok haneli numaralar için kısa giriş aralığı.
    private final StringBuilder remoteChannelDigits = new StringBuilder();
    private final Handler remoteChannelHandler = new Handler();
    private Runnable remoteChannelCommit;

    private void commitRemoteChannelNumber() {
        if (remoteChannelCommit != null) remoteChannelHandler.removeCallbacks(remoteChannelCommit);
        remoteChannelCommit = null;
        if (remoteChannelDigits.length() == 0) return;
        String entered = remoteChannelDigits.toString();
        remoteChannelDigits.setLength(0);
        try {
            int channelNumber = Integer.parseInt(entered);
            if (channelNumber >= 1 && channelNumber <= channels.size()) {
                play(channelNumber - 1);
            } else {
                Toast.makeText(this, "Kanal numarası bulunamadı: " + entered, Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException ignored) {
            Toast.makeText(this, "Geçersiz kanal numarası", Toast.LENGTH_SHORT).show();
        }
    }

    private void queueRemoteChannelDigit(int digit) {
        if (channels.isEmpty()) return;
        if (remoteChannelDigits.length() >= 3) remoteChannelDigits.setLength(0);
        remoteChannelDigits.append(digit);
        if (remoteChannelCommit != null) remoteChannelHandler.removeCallbacks(remoteChannelCommit);
        remoteChannelCommit = this::commitRemoteChannelNumber;
        remoteChannelHandler.postDelayed(remoteChannelCommit, 1200);
    }

    // TV kumandalarında kanal tuşları ve oynatıcı kapalıyken yön tuşlarıyla
    // listedeki bir önceki/sonraki kanala anında geç.
    // CH+/CH- sırasında ekranda yalnızca alt kanal/EPG şeridi kalır.
    // D-pad ile sol kanal alanı veya sağ kontrol alanına gidildiğinde ilgili kontroller açılır.
    private boolean remoteZapOnlyMode = false;
    private void showZapOnlyMode() {
        remoteZapOnlyMode = true;
        if (hidePlayerOverlays != null) controlsHandler.removeCallbacks(hidePlayerOverlays);
        hidePlayerOverlays = null;
        View[] controls = { qualityButton, fullscreenButton, orientationButton, screenModeButton,
                epgButton, channelEdgeToggle, categoryHorizontalScroll, categoryAccordionHeader,
                statusView, nowPlayingView, titleView, playlistEntry };
        for (View control : controls) {
            if (control != null) {
                control.setVisibility(View.GONE);
                control.setFocusable(false);
                control.setFocusableInTouchMode(false);
            }
        }
        if (overlayPanel != null) overlayPanel.setVisibility(View.GONE);
        overlayVisible = false;
        quickChannelHoldTriggered = false;
        cancelChannelOverlayAutoHide();
    }

    private void showDirectionalControls() {
        remoteZapOnlyMode = false;
        if (fullscreen && !overlayVisible) showPlayerOverlays();
    }

    private void changeChannelByRemote(int direction) {
        ArrayList<Integer> order = visibleChannelOrder();
        if (order.isEmpty()) return;
        int current = pendingRemoteChannelIndex >= 0 ? pendingRemoteChannelIndex : selectedChannel;
        int position = order.indexOf(current);
        int nextPosition = position < 0 ? (direction > 0 ? 0 : order.size() - 1)
                : (position + direction + order.size()) % order.size();
        pendingRemoteChannelIndex = order.get(nextPosition);
        quickChannelHoldTriggered = false;
        if (fullscreen && overlayVisible) hideQuickChannelOverlay();
        if (fullscreen) showZapOnlyMode();
        if (pendingRemoteChannelSwitch != null) remoteChannelSwitchHandler.removeCallbacks(pendingRemoteChannelSwitch);
        pendingRemoteChannelSwitch = () -> {
            int target = pendingRemoteChannelIndex;
            pendingRemoteChannelIndex = -1;
            pendingRemoteChannelSwitch = null;
            if (!isFinishing() && !isDestroyed() && visibleChannelOrder().contains(target)) play(target);
        };
        remoteChannelSwitchHandler.postDelayed(pendingRemoteChannelSwitch, REMOTE_CHANNEL_SWITCH_DEBOUNCE_MS);
    }

    @Override public boolean dispatchKeyEvent(android.view.KeyEvent event) {
        // MX3 ve benzeri HID kumandalarda basili tutulan onay tusunu tekrar isleme.
        // Yon tuslarinin tekrar davranisi korunur.
        int inputKey = event.getKeyCode();
        boolean confirmKey = inputKey == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                || inputKey == android.view.KeyEvent.KEYCODE_ENTER
                || inputKey == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
                || inputKey == android.view.KeyEvent.KEYCODE_BUTTON_A;
        if (confirmKey && event.getAction() == android.view.KeyEvent.ACTION_DOWN
                && event.getRepeatCount() > 0) return true;
        if (event.getAction() == android.view.KeyEvent.ACTION_DOWN) {
            android.util.Log.i("CanliTV-REMOTE", "keyCode=" + event.getKeyCode()
                + " scanCode=" + event.getScanCode() + " deviceId=" + event.getDeviceId()
                + " repeat=" + event.getRepeatCount() + " fullscreen=" + fullscreen
                + " drawer=" + overlayVisible + " drawerFocusMode=" + quickChannelHoldTriggered
                + " focus=" + (getCurrentFocus() == null ? "none" : getCurrentFocus().getClass().getSimpleName()));
        }
        if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() > 0) {
            int key = event.getKeyCode();
            int repeatDirection = 0;
            // Basılı tutulan yön tuşları kanal çekmecesi açıkken liste odağını
            // hareket ettirmeli; yalnızca tam ekran video alanında kanal değiştirir.
            if (fullscreen && !overlayVisible && !quickChannelHoldTriggered) {
                if (key == android.view.KeyEvent.KEYCODE_DPAD_UP) repeatDirection = 1;
                else if (key == android.view.KeyEvent.KEYCODE_DPAD_DOWN) repeatDirection = -1;
            }
            if (key == android.view.KeyEvent.KEYCODE_CHANNEL_UP
                    || key == android.view.KeyEvent.KEYCODE_PAGE_UP
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_NEXT
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) repeatDirection = 1;
            if (key == android.view.KeyEvent.KEYCODE_CHANNEL_DOWN
                    || key == android.view.KeyEvent.KEYCODE_PAGE_DOWN
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_REWIND) repeatDirection = -1;
            if (repeatDirection != 0) {
                long eventTime = event.getEventTime();
                if (eventTime - lastRemoteRepeatAtMs >= REMOTE_REPEAT_INTERVAL_MS) {
                    lastRemoteRepeatAtMs = eventTime;
                    changeChannelByRemote(repeatDirection);
                }
                return true;
            }
        }
        if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            int key = event.getKeyCode();
            View focusedForCategory = getCurrentFocus();
            boolean categoryChipFocused = isCategoryChip(focusedForCategory);
            if (fullscreen && quickChannelHoldTriggered && categoryChipFocused
                    && (key == android.view.KeyEvent.KEYCODE_DPAD_LEFT || key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
                moveCategoryFocus(key == android.view.KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
            if ((tvLayoutActive || remoteNavigationActive) && categoryChipFocused && !fullscreen
                    && (key == android.view.KeyEvent.KEYCODE_DPAD_LEFT || key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
                moveCategoryFocus(key == android.view.KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
            if ((tvLayoutActive || remoteNavigationActive) && focusedForCategory == categoryAccordionHeader
                    && key == android.view.KeyEvent.KEYCODE_DPAD_DOWN) {
                if (!categoryAccordionExpanded) {
                    categoryAccordionExpanded = true;
                    updateCategoryAccordionVisibility();
                }
                focusFirstCategoryChip();
                return true;
            }
            if ((tvLayoutActive || remoteNavigationActive) && categoryChipFocused
                    && key == android.view.KeyEvent.KEYCODE_DPAD_DOWN) {
                focusFirstChannelRow();
                return true;
            }
            if ((tvLayoutActive || remoteNavigationActive) && categoryChipFocused
                    && key == android.view.KeyEvent.KEYCODE_DPAD_UP) {
                if (categoryAccordionHeader != null) categoryAccordionHeader.requestFocus();
                return true;
            }
            if ((tvLayoutActive || remoteNavigationActive) && focusedForCategory != null
                    && channelItems != null && focusedForCategory.getParent() == channelItems
                    && key == android.view.KeyEvent.KEYCODE_DPAD_UP && channelItems.getChildCount() > 0
                    && focusedForCategory == channelItems.getChildAt(0)) {
                if (categoryAccordionHeader != null) categoryAccordionHeader.requestFocus();
                return true;
            }
            if (key == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                    || key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT
                    || key == android.view.KeyEvent.KEYCODE_DPAD_UP
                    || key == android.view.KeyEvent.KEYCODE_DPAD_DOWN
                    || key == android.view.KeyEvent.KEYCODE_DPAD_CENTER) {
                remoteNavigationActive = true;
            }
            if (tvLayoutActive && isUnmappedRemoteKey(key) && event.getRepeatCount() == 0) {
                long now = android.os.SystemClock.elapsedRealtime();
                if (now - lastUnknownRemoteToastAtMs > 900L) {
                    lastUnknownRemoteToastAtMs = now;
                    Toast.makeText(this, "Kumanda tuşu: kod " + key + " · scan " + event.getScanCode(), Toast.LENGTH_SHORT).show();
                }
            }
            if ((key == android.view.KeyEvent.KEYCODE_DPAD_CENTER || key == android.view.KeyEvent.KEYCODE_ENTER)
                    && remoteChannelDigits.length() > 0) {
                commitRemoteChannelNumber();
                return true;
            }

            // Tam ekran yayında OK tuşu, gizli oynatıcı menüsünü kısa süreli açar.
            // Mevcut kanal çekmecesi/kanal satırı odağı varsa normal OK davranışı korunur.
            boolean remoteConfirm = key == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                    || key == android.view.KeyEvent.KEYCODE_ENTER
                    || key == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
                    || key == android.view.KeyEvent.KEYCODE_BUTTON_A;
            if (remoteConfirm && fullscreen && !overlayVisible && remoteZapOnlyMode
                    && !youtubePlaybackActive && findChannelRowForView(focusedForCategory) == null
                    && !categoryChipFocused) {
                remoteZapOnlyMode = false;
                showPlayerOverlays();
                return true;
            }
            // Bazı Android TV Box kumandaları OK tuşunu standart View
            // click mekanizmasına iletmiyor. Odaktaki kanal satırını açıkça
            // tıklatarak DPAD_CENTER / ENTER / NUMPAD_ENTER / BUTTON_A
            // tuşlarının kanal açmasını garanti altına al.
            if ((key == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                    || key == android.view.KeyEvent.KEYCODE_ENTER
                    || key == android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
                    || key == android.view.KeyEvent.KEYCODE_BUTTON_A)) {
                // Some Android 9 TV-box remotes do not dispatch the normal click
                // callback for category chips. Commit the focused chip explicitly.
                if (categoryChipFocused) {
                    focusedForCategory.performClick();
                    return true;
                }
                View focusedChannelRow = findChannelRowForView(focusedForCategory);
                if (focusedChannelRow != null) {
                    focusedChannelRow.performClick();
                    return true;
                }
            }
            // Sayı tuşları: 12 girildiğinde 12. kanal açılır. Tek haneli giriş
            // 1,2 saniye sonra tamamlanır; çok haneli girişte süre her basışta yenilenir.
            if (key >= android.view.KeyEvent.KEYCODE_0 && key <= android.view.KeyEvent.KEYCODE_9) {
                queueRemoteChannelDigit(key - android.view.KeyEvent.KEYCODE_0);
                return true;
            }
            if (key >= android.view.KeyEvent.KEYCODE_NUMPAD_0 && key <= android.view.KeyEvent.KEYCODE_NUMPAD_9) {
                queueRemoteChannelDigit(key - android.view.KeyEvent.KEYCODE_NUMPAD_0);
                return true;
            }
            // TV Box ana oynatıcı düzeninde kanal satırları arasında Android'in
            // varsayılan focus-finder algoritmasına güvenme. Çok satırlı listelerde
            // (Haber/Ulusal gibi) başlık ve logo alt görünümleri odağı şaşırtabilir.
            // Görünür kanal indeksleri üzerinden deterministik gezin.
            if (tvLayoutActive && !fullscreen
                    && findChannelRowForView(focusedForCategory) != null
                    && (key == android.view.KeyEvent.KEYCODE_DPAD_UP
                        || key == android.view.KeyEvent.KEYCODE_DPAD_DOWN)) {
                moveChannelRowFocus(key == android.view.KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1);
                return true;
            }
            // TV Box playback ekranında DPAD_UP/DOWN kanal değiştirir.
            // Menü, kategori ve kanal çekmecesi odağındayken mevcut yön gezinmesi korunur.
            if ((key == android.view.KeyEvent.KEYCODE_DPAD_UP || key == android.view.KeyEvent.KEYCODE_DPAD_DOWN)
                    && !channels.isEmpty()
                    && ((fullscreen && !overlayVisible && !quickChannelHoldTriggered)
                        || (!fullscreen && focusedForCategory == playerView))) {
                // Fullscreen playback: UP is Program+, DOWN is Program-.
                // This remains active while player controls are visible; only the open
                // channel drawer keeps D-pad navigation for category/channel selection.
                android.util.Log.i("CanliTV", "Remote DPAD channel "
                    + (key == android.view.KeyEvent.KEYCODE_DPAD_UP ? "next" : "previous"));
                changeChannelByRemote(key == android.view.KeyEvent.KEYCODE_DPAD_UP ? 1 : -1);
                return true;
            }
            // PROGRAM+/PROGRAM- (Android KEYCODE_CHANNEL_UP/DOWN), Page Up/Down ve medya ileri/geri tuşları.
            // Farklı TV Box kumandaları Program+/− tuşlarını farklı Android kodlarıyla gönderebilir.
            // Olası kanal ve medya gezinme kodlarını tek noktada karşıla.
            if (key == android.view.KeyEvent.KEYCODE_CHANNEL_UP
                    || key == android.view.KeyEvent.KEYCODE_PAGE_UP
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_NEXT
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD) {
                android.util.Log.i("CanliTV", "Remote channel next keyCode=" + key);
                changeChannelByRemote(1);
                return true;
            }
            if (key == android.view.KeyEvent.KEYCODE_CHANNEL_DOWN
                    || key == android.view.KeyEvent.KEYCODE_PAGE_DOWN
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS
                    || key == android.view.KeyEvent.KEYCODE_MEDIA_REWIND) {
                android.util.Log.i("CanliTV", "Remote channel previous keyCode=" + key);
                changeChannelByRemote(-1);
                return true;
            }
            if (fullscreen && key == android.view.KeyEvent.KEYCODE_DPAD_LEFT && !overlayVisible) {
                showQuickChannelOverlay();
                return true;
            }
            if (fullscreen && key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT
                    && !overlayVisible && remoteZapOnlyMode) {
                showDirectionalControls();
                return true;
            }
            // DPAD yukarı/aşağı artık kanal değiştirmez; yalnızca açık hızlı kanal
            // çekmecesinde liste seçimini hareket ettirir. Normal gezinme Android'e bırakılır.
            if (fullscreen && (tvLayoutActive || remoteNavigationActive)
                    && quickChannelHoldTriggered
                    && isCategoryChip(getCurrentFocus())
                    && (key == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                        || key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT)) {
                moveCategoryFocus(key == android.view.KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1);
                return true;
            }
            if (fullscreen && (tvLayoutActive || remoteNavigationActive)
                    && quickChannelHoldTriggered
                    && (key == android.view.KeyEvent.KEYCODE_DPAD_UP || key == android.view.KeyEvent.KEYCODE_DPAD_DOWN)) {
                View focusedForNavigation = getCurrentFocus();
                int direction = key == android.view.KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1;
                if (focusedForNavigation == categoryAccordionHeader) {
                    if (direction > 0) {
                        if (!categoryAccordionExpanded) {
                            categoryAccordionExpanded = true;
                            updateCategoryAccordionVisibility();
                        }
                        focusFirstCategoryChip();
                    }
                    return true;
                }
                if (isCategoryChip(focusedForNavigation)) {
                    if (direction > 0) focusFirstChannelRow();
                    else if (categoryAccordionHeader != null) categoryAccordionHeader.requestFocus();
                    return true;
                }
                moveChannelRowFocus(direction);
                return true;
            }
            if (fullscreen && tvLayoutActive && key == android.view.KeyEvent.KEYCODE_BACK && quickChannelHoldTriggered) {
                quickChannelHoldTriggered = false;
                hideQuickChannelOverlay();
                return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        // IPTV oynatımı sırasında ekranın zaman aşımıyla kararmasını/uykuya geçmesini engelle.
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(Color.rgb(10,15,23));
        getWindow().setNavigationBarColor(Color.BLACK);
        installCrashReporter();
        prefs = getSharedPreferences("canlitv_settings", MODE_PRIVATE);
        favorites.addAll(prefs.getStringSet("favorite_channels", new HashSet<>()));
        trackSelector = new DefaultTrackSelector(this);
        // X96 Max+ Android 9 cihazları çoğunlukla 32-bit Android çalıştırır.
        // Fiziksel RAM 4 GB olsa bile uygulamanın kullanılabilir Java heap'i daha düşüktür;
        // logo önbelleğini cihaz RAM'ine değil gerçek uygulama heap sınırına göre ayarla.
        long appHeapBytes = Runtime.getRuntime().maxMemory();
        logoCacheBudgetBytes = (int) Math.max(2L * 1024 * 1024,
                Math.min(8L * 1024 * 1024, appHeapBytes / 32L));
        channelLogoCache.resize(logoCacheBudgetBytes);
        logDeviceProfile();
        // Android 9 / Amlogic S905X3 için kontrollü tampon: 10 sn başlangıç, 30 sn üst sınır.
        // Daha büyük tamponlar 32-bit uygulama heap'ini ve donanım decoder yüzeylerini gereksiz zorlamasın.
        androidx.media3.exoplayer.LoadControl tvBoxLoadControl =
            new androidx.media3.exoplayer.DefaultLoadControl.Builder()
                .setBufferDurationsMs(8000, 25000, 1000, 2000)
                .build();
        // Decoder başlangıç hatasında daha düşük öncelikli uyumlu codec'e geçişe izin ver.
        // Bu seçenek çalışma sırasında oluşan native codec çökmelerini tek başına engellemez.
        DefaultRenderersFactory renderersFactory = new DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true);
        player = new ExoPlayer.Builder(this)
            .setRenderersFactory(renderersFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(tvBoxLoadControl)
            .build();
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int playbackState) {
                android.util.Log.i("UmutTV-Playback", "stage=state-changed state=" + playbackState
                        + " channel=" + selectedChannel + " action=" + lastPlaybackAction);
            }
            @Override public void onRenderedFirstFrame() {
                long startupMs = lastPlaybackStartAtMs > 0L
                        ? android.os.SystemClock.elapsedRealtime() - lastPlaybackStartAtMs : -1L;
                android.util.Log.i("UmutTV-Playback", "stage=first-frame channel=" + selectedChannel
                        + " startupMs=" + startupMs + " action=" + lastPlaybackAction);
            }
            @Override public void onTracksChanged(Tracks tracks) {
                runOnUiThread(() -> {
                    applyPreferredQuality();
                    updateQualityButton();
                });
            }
            @Override public void onVideoSizeChanged(androidx.media3.common.VideoSize videoSize) {
                android.util.Log.i("UmutTV-Playback", "stage=video-size channel=" + selectedChannel
                        + " width=" + videoSize.width + " height=" + videoSize.height
                        + " pixelRatio=" + videoSize.pixelWidthHeightRatio);
                runOnUiThread(() -> updateQualityButton());
            }
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                android.util.Log.i("UmutTV-Playback", "stage=is-playing value=" + isPlaying
                        + " channel=" + selectedChannel + " state="
                        + (player == null ? -1 : player.getPlaybackState()));
            }
            @Override public void onPlayerError(androidx.media3.common.PlaybackException error) {
                // Kanal değişiminden önceki yayının gecikmiş hata callback'i yeni kanalı
                // kurtarma döngüsüne sokmasın.
                if (player == null || player.getPlayerError() != error) {
                    android.util.Log.w("CanliTV", "Stale playback error ignored: " + error.getErrorCodeName());
                    return;
                }
                android.util.Log.e("CanliTV", "Playback error: " + error.getErrorCodeName(), error);
                runOnUiThread(() -> {
                    if (player == null || player.getPlayerError() != error) return;
                    status.setText("Yayın hatası: " + error.getErrorCodeName() + ". Alternatif adres kontrol ediliyor...");
                    try {
                        repairCurrentChannel();
                    } catch (Exception ex) {
                        android.util.Log.e("CanliTV", "Repair start failed", ex);
                        status.setText("Yayın açılamadı: " + ex.getMessage());
                    }
                });
            }
        });

        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        applyPhoneTopSystemInset(rootLayout);
        rootLayout.setBackgroundColor(Color.rgb(10,15,23));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(16),dp(5),dp(16),dp(5));
        topBar.setBackground(metallicSurface(14, false));
        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("UMUT TV");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setLetterSpacing(0.08f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        TextView tagline = new TextView(this);
        tagline.setText("TÜRKİYE’NİN DİJİTAL EKRANI");
        tagline.setTextColor(0xFF8FA7BE);
        tagline.setTextSize(8);
        tagline.setLetterSpacing(0.12f);
        brand.addView(title);
        brand.addView(tagline);
        topBar.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView homeButton = new TextView(this);
        homeButton.setText("⌂");
        homeButton.setTextColor(Color.WHITE);
        homeButton.setTextSize(23);
        homeButton.setGravity(Gravity.CENTER);
        homeButton.setContentDescription("Kategori ana menüsüne dön");
        homeButton.setBackground(rounded(0xFF26384D,dp(10)));
        LinearLayout.LayoutParams homeLp = new LinearLayout.LayoutParams(dp(42),dp(38));
        homeLp.setMargins(0,0,dp(9),0);
        topBar.addView(homeButton,homeLp);
        homeButton.setOnClickListener(v -> showHomeDashboard());
        TextView liveBadge = new TextView(this);
        liveBadge.setText("●  CANLI");
        liveBadge.setTextColor(Color.WHITE);
        liveBadge.setTextSize(10);
        liveBadge.setTypeface(Typeface.DEFAULT_BOLD);
        liveBadge.setGravity(Gravity.CENTER);
        liveBadge.setPadding(dp(12),dp(7),dp(12),dp(7));
        liveBadge.setBackground(rounded(0xFFE94F64,dp(18)));
        topBar.addView(liveBadge);
        View exitButton = new PowerIconView();
        GradientDrawable exitBg = new GradientDrawable();
        exitBg.setShape(GradientDrawable.OVAL);
        exitBg.setColor(0xFF17283B);
        exitBg.setStroke(dp(1), 0x8855CFC9);
        exitButton.setBackground(exitBg);
        exitButton.setElevation(dp(5));
        exitButton.setContentDescription("Uygulamadan çıkış");
        exitButton.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Uygulamadan çık")
            .setMessage("Umut TV uygulamasını kapatmak istiyor musunuz?")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Çıkış", (dialog, which) -> {
                if (player != null) {
                    player.stop();
                    player.release();
                    player = null;
                }
                finish();
            }).show());
        LinearLayout.LayoutParams exitLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        exitLp.setMargins(dp(10), 0, 0, 0);
        topBar.addView(exitButton, exitLp);
        titleView = topBar;
        rootLayout.addView(topBar,new LinearLayout.LayoutParams(-1,dp(58)));

        LinearLayout entry = new LinearLayout(this);
        entry.setGravity(Gravity.CENTER_VERTICAL);
        entry.setPadding(dp(10),dp(5),dp(10),dp(5));
        entry.setBackground(metallicSurface(12, false));
        playlistUrl = new EditText(this);
        playlistUrl.setSingleLine(true);
        playlistUrl.setTextColor(Color.WHITE);
        playlistUrl.setTextSize(12);
        playlistUrl.setPadding(dp(13),0,dp(10),0);
        playlistUrl.setBackground(rounded(0xFF202E40,dp(10)));
        playlistUrl.setHintTextColor(0xFF91A4B8);
        playlistUrl.setHint("M3U / M3U8 liste adresi");
        playlistUrl.setText(prefs.getString("playlist_url",""));
        playlistUrl.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        entry.addView(playlistUrl,new LinearLayout.LayoutParams(0,dp(48),1));
        TextView load = new TextView(this);
        load.setText("↻  YENİLE");
        load.setTextColor(Color.WHITE);
        load.setTextSize(11);
        load.setTypeface(Typeface.DEFAULT_BOLD);
        load.setGravity(Gravity.CENTER);
        load.setBackground(rounded(0xFF0C9F9A,dp(10)));
        LinearLayout.LayoutParams loadLp = new LinearLayout.LayoutParams(dp(92),dp(44));
        loadLp.setMargins(dp(7),0,0,0);
        entry.addView(load,loadLp);
        playlistEntry = entry;
        rootLayout.addView(entry);

        status = new TextView(this);
        status.setTextColor(0xFF91A4B8);
        status.setTextSize(10);
        status.setPadding(dp(14),dp(5),dp(12),dp(6));
        status.setBackgroundColor(0xFF111C2B);
        status.setText("Kanal listesi adresini girip Yükle'ye dokunun.");
        statusView = status;
        rootLayout.addView(status);

        videoFrame = new FrameLayout(this);
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        // Kanal değişiminde önceki kanalın karesi yeni kanalın görüntüsüymüş gibi kalmasın.
        // Yeni yayın ilk karesini üretirken shutter temizlenir; gerçek video akışı ayrıca izlenir.
        playerView.setKeepContentOnPlayerReset(false);
        playerView.setShutterBackgroundColor(Color.TRANSPARENT);
        screenMode = prefs.getInt("screen_mode", 0);
        applyScreenMode(screenMode);
        playerView.setUseController(true);
        playerView.setControllerShowTimeoutMs(3800);
        playerView.setControllerHideOnTouch(true);
        videoFrame.addView(playerView,new FrameLayout.LayoutParams(-1,-1));
        // Re-evaluate the video viewport after Android has measured the real player
        // bounds. Some phones report portrait DisplayMetrics briefly after rotation;
        // using the measured viewport prevents a 16:9 picture floating inside a wide
        // landscape screen with unused top and side margins.
        playerView.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                applyScreenMode(screenMode);
            }
        });
        playerView.post(() -> applyScreenMode(screenMode));

        qualityButton = new TextView(this);
        qualityButton.setText("◉  ÇÖZÜNÜRLÜK");
        qualityButton.setTextColor(Color.WHITE);
        qualityButton.setTextSize(12);
        qualityButton.setTypeface(Typeface.DEFAULT_BOLD);
        qualityButton.setGravity(Gravity.CENTER);
        qualityButton.setPadding(dp(12),dp(7),dp(12),dp(7));
        GradientDrawable qualityBg = metallicSurface(10, false);
        qualityButton.setBackground(qualityBg);
        FrameLayout.LayoutParams qualityLp = new FrameLayout.LayoutParams(-2,dp(38),Gravity.TOP | Gravity.RIGHT);
        qualityLp.setMargins(0,dp(8),dp(8),0);
        qualityButton.setFocusable(true);
        qualityButton.setFocusableInTouchMode(false);
        videoFrame.addView(qualityButton,qualityLp);

        fullscreenButton = new TextView(this);
        fullscreenButton.setText("⛶");
        fullscreenButton.setTextColor(0xFFF2FBFF);
        fullscreenButton.setTextSize(27);
        fullscreenButton.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        fullscreenButton.setGravity(Gravity.CENTER);
        fullscreenButton.setContentDescription("Tam ekranı aç");
        fullscreenButton.setPadding(dp(4),dp(2),dp(4),dp(2));
        GradientDrawable fullscreenBg = metallicSurface(12, false);
        fullscreenButton.setBackground(fullscreenBg);
        fullscreenButton.setElevation(dp(8));
        FrameLayout.LayoutParams fullscreenLp = new FrameLayout.LayoutParams(dp(46),dp(42),Gravity.BOTTOM | Gravity.RIGHT);
        fullscreenLp.setMargins(0,0,dp(8),dp(8));
        fullscreenButton.setFocusable(true);
        fullscreenButton.setFocusableInTouchMode(false);
        videoFrame.addView(fullscreenButton,fullscreenLp);
        fullscreenButton.setOnClickListener(v -> { showPlayerOverlays(); toggleFullscreen(); });

        orientationButton = new TextView(this);
        orientationButton.setText("▭");
        orientationButton.setContentDescription("Yatay ekrana geç");
        orientationButton.setTextColor(0xFFF2FBFF);
        orientationButton.setTextSize(23);
        orientationButton.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        orientationButton.setGravity(Gravity.CENTER);
        orientationButton.setPadding(dp(7),dp(5),dp(7),dp(5));
        orientationButton.setBackground(createPremiumEdgeControlBackground(false));
        orientationButton.setElevation(dp(10));
        orientationButton.setMinWidth(dp(52));
        FrameLayout.LayoutParams orientationLp = new FrameLayout.LayoutParams(dp(52),dp(66),Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        orientationLp.setMargins(0,0,dp(7),0);
        orientationButton.setFocusable(true);
        orientationButton.setFocusableInTouchMode(false);
        videoFrame.addView(orientationButton,orientationLp);
        orientationButton.setOnClickListener(v -> {
            showPlayerOverlays();
            manualOrientationSet = true;
            manualLandscape = !manualLandscape;
            int requested = manualLandscape ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            setRequestedOrientation(requested);
            orientationButton.setText(manualLandscape ? "▯" : "▭");
            orientationButton.setContentDescription(manualLandscape ? "Dikey ekrana geç" : "Yatay ekrana geç");
            orientationButton.animate().scaleX(0.92f).scaleY(0.92f).setDuration(75)
                .withEndAction(() -> orientationButton.animate().scaleX(1f).scaleY(1f).setDuration(110).start()).start();
        });

        overlayPanel = new LinearLayout(this);
        overlayPanel.setOrientation(LinearLayout.VERTICAL);
        overlayPanel.setPadding(dp(7),dp(7),dp(7),dp(7));
        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(0xA8111C2B);
        panelBg.setCornerRadius(dp(14));
        panelBg.setStroke(dp(1),0x8844D8D0);
        overlayPanel.setBackground(panelBg);

        // Tam ekran kanal çekmecesi için açılır/kapanır kategori akordiyonu.
        categoryAccordionHeader = new LinearLayout(this);
        categoryAccordionHeader.setOrientation(LinearLayout.HORIZONTAL);
        categoryAccordionHeader.setGravity(Gravity.CENTER_VERTICAL);
        categoryAccordionHeader.setPadding(dp(8),dp(2),dp(8),dp(2));
        categoryAccordionHeader.setBackground(metallicSurface(9, false));
        TextView categoryAccordionTitle = new TextView(this);
        categoryAccordionTitle.setText("KANAL KATEGORİLERİ");
        categoryAccordionTitle.setTextColor(0xFFEAF6FF);
        categoryAccordionTitle.setTextSize(10);
        categoryAccordionTitle.setTypeface(Typeface.DEFAULT_BOLD);
        categoryAccordionHeader.addView(categoryAccordionTitle,new LinearLayout.LayoutParams(0,dp(34),1));
        categoryAccordionArrow = new TextView(this);
        categoryAccordionArrow.setText("▸");
        categoryAccordionArrow.setTextColor(0xFF72E2D5);
        categoryAccordionArrow.setTextSize(23);
        categoryAccordionArrow.setGravity(Gravity.CENTER);
        categoryAccordionArrow.setContentDescription("Kanal kategorilerini aç");
        categoryAccordionHeader.addView(categoryAccordionArrow,new LinearLayout.LayoutParams(dp(38),dp(34)));
        overlayPanel.addView(categoryAccordionHeader,new LinearLayout.LayoutParams(-1,dp(38)));
        categoryAccordionHeader.setFocusable(true);
        categoryAccordionHeader.setFocusableInTouchMode(false);
        categoryAccordionHeader.setOnClickListener(v -> toggleCategoryAccordion());

        categoryHorizontalScroll = new HorizontalScrollView(this);
        categoryHorizontalScroll.setHorizontalScrollBarEnabled(false);
        categoryHorizontalScroll.setFillViewport(false);
        categoryHorizontalScroll.setSmoothScrollingEnabled(true);
        categoryHorizontalScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        categoryHorizontalScroll.setFocusable(false);
        categoryHorizontalScroll.setContentDescription("Yatay kaydırarak kanal kategorilerini gezin");
        categoryStrip = new LinearLayout(this);
        categoryStrip.setOrientation(LinearLayout.HORIZONTAL);
        categoryStrip.setGravity(Gravity.CENTER_VERTICAL);
        categoryStrip.setPadding(0,dp(5),0,dp(6));
        String[][] quickCategories = {
            {"Ana Menü","⌂"},{"Favoriler","★"},{"Haber","▤"},
            {"Çizgi Film","▶"},{"Ulusal","▣"},{"Müzik","♫"},{"Belgesel","◉"},
            {"Spor","⚽"},{"Sinema","🎬"},{"Yerel","⌖"},{"Ekonomi","₺"},
            {"Kültür ve Sanat","✦"},{"Eğlence","★"},{"Eğitim ve Kamu","▧"},
            {"Yaşam","⌂"},{"Dini","☾"},{"Tüm Kanallar","▦"}
        };
        for (String[] item : quickCategories) {
            final String categoryName = item[0];
            TextView chip = new TextView(this);
            chip.setText(item[1] + "  " + categoryName);
            chip.setTextColor(0xFFF2FAFF);
            chip.setTextSize(10);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setGravity(Gravity.CENTER);
            chip.setSingleLine(true);
            chip.setElevation(dp(2));
            chip.setFocusable(true);
            chip.setFocusableInTouchMode(false);
            chip.setOnFocusChangeListener((view, hasFocus) -> {
                if (hasFocus) {
                    android.view.ViewParent parent = categoryStrip.getParent();
                    if (parent instanceof HorizontalScrollView) {
                        ((HorizontalScrollView) parent).smoothScrollTo(Math.max(0, chip.getLeft() - dp(18)), 0);
                    }
                    // Focus is navigation only. It must not change the active category.
                    chip.setBackground(categoryChipBackground(true));
                    refreshCategoryChipSelection();
                } else {
                    chip.setBackground(categoryChipBackground(selectedCategoryChipIndex == categoryStrip.indexOfChild(chip)));
                }
            });
            chip.setPadding(dp(10),dp(7),dp(10),dp(7));
            chip.setBackground(rounded(0xFF26384D,dp(10)));
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(-2,dp(34));
            chipLp.setMargins(0,0,dp(6),0);
            categoryStrip.addView(chip,chipLp);
            chip.setOnClickListener(v -> {
                android.util.Log.i("UmutTV-Category", "chipClick category=" + categoryName
                        + ", chipIndex=" + categoryStrip.indexOfChild(chip));
                if ("Ana Menü".equals(categoryName)) {
                    categoryAccordionExpanded = false;
                    updateCategoryAccordionVisibility();
                    showHomeDashboard();
                } else {
                    applyOverlayCategory(categoryName);
                }
            });
        }
        categoryHorizontalScroll.addView(categoryStrip,new HorizontalScrollView.LayoutParams(-2,-2));
        categoryHorizontalScroll.setOnTouchListener((v, event) -> {
            // Yatay kaydırma kategori şeridinde kalır; dokunma oynatıcı kontrollerinin zaman aşımını yeniler.
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                showPlayerOverlays();
                if (v.getParent() != null) v.getParent().requestDisallowInterceptTouchEvent(true);
            }
            return false;
        });
        categoryHorizontalScroll.setBackground(metallicSurface(10, false));
        categoryHorizontalScroll.setPadding(dp(5),dp(3),dp(5),dp(3));
        categoryHorizontalScroll.setVisibility(View.GONE);
        overlayPanel.addView(categoryHorizontalScroll,new LinearLayout.LayoutParams(-1,dp(0)));
        // Başlık için tek tıklama dinleyicisi kullanılır; toggleCategoryAccordion()
        // kumanda odağını da doğru biçimde ilk kategori düğmesine taşır.

        LinearLayout channelHeader = new LinearLayout(this);
        channelHeader.setGravity(Gravity.CENTER_VERTICAL);
        channelHeader.setOrientation(LinearLayout.HORIZONTAL);
        overlayToggle = new TextView(this);
        overlayToggle.setText("▤  " + visibleChannelOrder().size());
        overlayToggle.setTextColor(Color.WHITE);
        overlayToggle.setTextSize(12);
        overlayToggle.setTypeface(Typeface.DEFAULT_BOLD);
        overlayToggle.setGravity(Gravity.CENTER);
        overlayToggle.setBackground(metallicSurface(10, false));
        overlayToggle.setFocusable(true);
        overlayToggle.setFocusableInTouchMode(false);
        channelHeader.addView(overlayToggle,new LinearLayout.LayoutParams(0,dp(40),1));
        favoriteToggle = new TextView(this);
        favoriteToggle.setText("★");
        favoriteToggle.setTextColor(0xFFFFD36A);
        favoriteToggle.setTextSize(19);
        favoriteToggle.setGravity(Gravity.CENTER);
        favoriteToggle.setBackground(metallicSurface(10, false));
        LinearLayout.LayoutParams favHeadLp = new LinearLayout.LayoutParams(dp(42),dp(40));
        favHeadLp.setMargins(dp(5),0,0,0);
        favoriteToggle.setFocusable(true);
        favoriteToggle.setFocusableInTouchMode(false);
        channelHeader.addView(favoriteToggle,favHeadLp);
        TextView searchHead = new TextView(this);
        searchHead.setText("⌕");
        searchHead.setTextColor(Color.WHITE);
        searchHead.setTextSize(21);
        searchHead.setGravity(Gravity.CENTER);
        searchHead.setBackground(metallicSurface(10, false));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(dp(40),dp(40));
        searchLp.setMargins(dp(5),0,0,0);
        searchHead.setFocusable(true);
        searchHead.setFocusableInTouchMode(false);
        channelHeader.addView(searchHead,searchLp);
        searchHead.setOnClickListener(v -> {
            EditText query = new EditText(this);
            query.setSingleLine(true);
            query.setText(channelSearchQuery);
            query.setHint("Kanal ara...");
            new AlertDialog.Builder(this).setTitle("Kanal ara")
                .setView(query)
                .setPositiveButton("Ara", (dialog, which) -> {
                    channelSearchQuery = query.getText().toString().trim();
                    showingFavorites = false;
                    favoriteToggle.setText("☆");
                    renderChannels();
                })
                .setNeutralButton("Temizle", (dialog, which) -> {
                    channelSearchQuery = "";
                    renderChannels();
                })
                .setNegativeButton("Kapat", null).show();
        });
        TextView guideHead = new TextView(this);
        guideHead.setText("▦");
        guideHead.setTextColor(Color.WHITE);
        guideHead.setTextSize(18);
        guideHead.setGravity(Gravity.CENTER);
        guideHead.setContentDescription("Program rehberi");
        guideHead.setBackground(metallicSurface(10, false));
        LinearLayout.LayoutParams guideLp = new LinearLayout.LayoutParams(dp(36),dp(40));
        guideLp.setMargins(dp(4),0,0,0);
        guideHead.setFocusable(true);
        guideHead.setFocusableInTouchMode(false);
        channelHeader.addView(guideHead,guideLp);
        guideHead.setOnClickListener(v -> {
            if (selectedChannel >= 0 && selectedChannel < channels.size()) showEpgDialog(channels.get(selectedChannel));
            else Toast.makeText(this, "Önce bir kanal seçin.", Toast.LENGTH_SHORT).show();
        });

        TextView settingsHead = new TextView(this);
        settingsHead.setText("⚙");
        settingsHead.setTextColor(Color.WHITE);
        settingsHead.setTextSize(18);
        settingsHead.setGravity(Gravity.CENTER);
        settingsHead.setContentDescription("Oynatıcı ayarları");
        settingsHead.setBackground(metallicSurface(10, false));
        LinearLayout.LayoutParams settingsLp = new LinearLayout.LayoutParams(dp(36),dp(40));
        settingsLp.setMargins(dp(4),0,0,0);
        settingsHead.setFocusable(true);
        settingsHead.setFocusableInTouchMode(false);
        channelHeader.addView(settingsHead,settingsLp);
        settingsHead.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Hızlı oynatıcı ayarları")
            .setItems(new String[]{"Görüntü kalitesi", "Ekran oranı", "Tam ekran", "Program rehberi"}, (dialog, which) -> {
                if (which == 0) showQualityDialog();
                else if (which == 1) showScreenModeDialog();
                else if (which == 2) toggleFullscreen();
                else if (selectedChannel >= 0 && selectedChannel < channels.size()) showEpgDialog(channels.get(selectedChannel));
            }).show());

        overlayPanel.addView(channelHeader,new LinearLayout.LayoutParams(-1,dp(44)));

        channelScroll = new ScrollView(this);
        channelScroll.setFillViewport(false);
        channelScroll.setSmoothScrollingEnabled(true);
        channelScroll.setVerticalScrollBarEnabled(true);
        channelScroll.setScrollbarFadingEnabled(false);
        channelScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        channelScroll.setOnScrollChangeListener((View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) -> scheduleVisibleChannelLogos());
        channelItems = new LinearLayout(this);
        channelItems.setOrientation(LinearLayout.VERTICAL);
        channelScroll.addView(channelItems, new ScrollView.LayoutParams(-1, -2));
        overlayPanel.addView(channelScroll,new LinearLayout.LayoutParams(-1,0,1));

        FrameLayout.LayoutParams overlayLp = new FrameLayout.LayoutParams(dp(174),dp(300),Gravity.TOP | Gravity.LEFT);
        overlayLp.setMargins(dp(8),dp(8),0,0);
        videoFrame.addView(overlayPanel,overlayLp);
        updateChannelPanelSize();

        // Yatay player görünümünde kanal panelini gizleyen, kenardan tekrar açan tutamak.
        channelEdgeToggle = new TextView(this);
        channelEdgeToggle.setText("▤");
        channelEdgeToggle.setTextColor(0xFFF3FCFF);
        channelEdgeToggle.setTextSize(22);
        channelEdgeToggle.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        channelEdgeToggle.setGravity(Gravity.CENTER);
        channelEdgeToggle.setBackground(createPremiumEdgeControlBackground(true));
        channelEdgeToggle.setElevation(dp(10));
        FrameLayout.LayoutParams edgeLp = new FrameLayout.LayoutParams(dp(54),dp(124),Gravity.LEFT | Gravity.CENTER_VERTICAL);
        edgeLp.setMargins(0,0,0,0);
        videoFrame.addView(channelEdgeToggle,edgeLp);
        channelEdgeToggle.setContentDescription("Tam ekran kanal listesini aç");
        channelEdgeToggle.setFocusable(true);
        channelEdgeToggle.setFocusableInTouchMode(false);
        channelEdgeToggle.setOnTouchListener((v, event) -> {
            if (!fullscreen || overlayVisible) return false;
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    edgeSwipeStartX = event.getX();
                    edgeSwipeOpened = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!edgeSwipeOpened && event.getX() - edgeSwipeStartX >= dp(24)) {
                        edgeSwipeOpened = true;
                        showQuickChannelOverlay();
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!edgeSwipeOpened) showQuickChannelOverlay();
                    return true;
            }
            return true;
        });
        channelEdgeToggle.setOnClickListener(v -> {
            if (fullscreen) {
                if (overlayVisible) {
                    quickChannelHoldTriggered = false;
                    hideQuickChannelOverlay();
                } else {
                    quickChannelHoldTriggered = true;
                    showQuickChannelOverlay();
                }
                channelEdgeToggle.setText(overlayVisible ? "‹" : "▤");
            channelEdgeToggle.setContentDescription(overlayVisible ? "Kanal panelini kapat" : "Kanal panelini aç");
                channelEdgeToggle.bringToFront();
                return;
            }
            overlayVisible = !overlayVisible;
            overlayPanel.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            channelScroll.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            channelEdgeToggle.setText(overlayVisible ? "‹" : "▤");
            channelEdgeToggle.setContentDescription(overlayVisible ? "Kanal panelini kapat" : "Kanal panelini aç");
        });

        contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.HORIZONTAL);
        contentLayout.addView(videoFrame,new LinearLayout.LayoutParams(-1,-1));
        rootLayout.addView(contentLayout,new LinearLayout.LayoutParams(-1,0,1));
        adaptResponsiveLayout();

        nowPlaying = new TextView(this);
        nowPlaying.setTextColor(0xFFEAF6FF);
        nowPlaying.setTextSize(12);
        nowPlaying.setTypeface(Typeface.DEFAULT_BOLD);
        nowPlaying.setPadding(dp(15),dp(10),dp(12),dp(10));
        nowPlaying.setBackground(metallicSurface(8, false));
        nowPlaying.setText("●  ŞİMDİ YAYINDA   Kanal seçin");
        nowPlayingView = nowPlaying;
        rootLayout.addView(nowPlaying);
        nowPlaying.setFocusable(true);
        nowPlaying.setOnClickListener(v -> {
            if (selectedChannel >= 0 && selectedChannel < channels.size()) showEpgDialog(channels.get(selectedChannel));
            else Toast.makeText(this, "Önce bir kanal seçin.", Toast.LENGTH_SHORT).show();
        });

        showSplashThenOpenPlayer();
        showPreviousCrashReport();
        load.setOnClickListener(v -> {
            String value = playlistUrl.getText().toString().trim();
            loadPlaylist("Yerleşik Türkiye kanal listesi".equals(value) ? DEFAULT_PLAYLIST_URL : value);
        });
        screenModeButton = new TextView(this);
        screenModeButton.setText("▣  EKRAN");
        screenModeButton.setTextColor(Color.WHITE);
        screenModeButton.setTextSize(11);
        screenModeButton.setTypeface(Typeface.DEFAULT_BOLD);
        screenModeButton.setGravity(Gravity.CENTER);
        screenModeButton.setPadding(dp(10),dp(7),dp(10),dp(7));
        screenModeButton.setBackground(metallicSurface(10, false));
        FrameLayout.LayoutParams screenModeLp = new FrameLayout.LayoutParams(-2,dp(38),Gravity.TOP | Gravity.LEFT);
        screenModeLp.setMargins(dp(8),dp(8),0,0);
        screenModeButton.setFocusable(true);
        screenModeButton.setFocusableInTouchMode(false);
        videoFrame.addView(screenModeButton,screenModeLp);
        screenModeButton.setOnClickListener(v -> { showPlayerOverlays(); showScreenModeDialog(); });
        applyScreenMode(screenMode);

        epgButton = new TextView(this);
        epgButton.setText("▦  REHBER");
        epgButton.setTextColor(Color.WHITE);
        epgButton.setTextSize(11);
        epgButton.setTypeface(Typeface.DEFAULT_BOLD);
        epgButton.setGravity(Gravity.CENTER);
        epgButton.setPadding(dp(10),dp(7),dp(10),dp(7));
        epgButton.setBackground(metallicSurface(10, false));
        epgButton.setFocusable(true);
        epgButton.setFocusableInTouchMode(false);
        FrameLayout.LayoutParams epgLp = new FrameLayout.LayoutParams(-2,dp(38),Gravity.TOP | Gravity.LEFT);
        // Dar telefon ekranlarında üst sol EKRAN ve REHBER kontrolleri aynı satırda
        // sağdaki çözünürlük düğmesiyle çakışmasın; REHBER'i ikinci satıra al.
        float viewportWidthDp = getResources().getDisplayMetrics().widthPixels
                / getResources().getDisplayMetrics().density;
        if (viewportWidthDp < 420f) epgLp.setMargins(dp(8),dp(52),0,0);
        else epgLp.setMargins(dp(112),dp(8),0,0);
        videoFrame.addView(epgButton,epgLp);
        epgButton.setOnClickListener(v -> {
            showPlayerOverlays();
            if (selectedChannel >= 0 && selectedChannel < channels.size()) showEpgDialog(channels.get(selectedChannel));
            else Toast.makeText(this, "Önce bir kanal seçin.", Toast.LENGTH_SHORT).show();
        });
        // Video alanı tablet/TV'de ekranın tamamını kaplamayabilir. Kontrolleri
        // cihaz ekranı yerine gerçek videoFrame genişliğine göre yeniden yerleştir.
        videoFrame.addOnLayoutChangeListener((view, left, top, right, bottom,
                oldLeft, oldTop, oldRight, oldBottom) -> positionPlayerOverlayControls());
        videoFrame.post(this::positionPlayerOverlayControls);

        qualityButton.setOnClickListener(v -> { showPlayerOverlays(); showQualityDialog(); });
        // Kanal menüsü artık video yüzeyindeki uzun basma hareketini ele geçirmez.
        // Liste kendi ScrollView hareketini yönetir; satıra ayrı dokunuş kanal seçer.
        playerView.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                showPlayerOverlays();
                // Tam ekranda çekmece dışındaki görüntü alanına dokunmak listeyi kapatır.
                // Çekmecenin içindeki dokunuşlar ScrollView/satır tıklamasına bırakılır.
                if (fullscreen && overlayVisible) {
                    quickChannelHoldTriggered = false;
                    hideQuickChannelOverlay();
                }
            }
            return false;
        });
        videoFrame.setOnClickListener(v -> showPlayerOverlays());
        showPlayerOverlays();
        overlayToggle.setOnClickListener(v -> {
            overlayVisible = !overlayVisible;
            channelScroll.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            if (overlayVisible) updateChannelCountHeader();
            else overlayToggle.setText("▤");
        });
        favoriteToggle.setOnClickListener(v -> {
            showingFavorites = !showingFavorites;
            if (showingFavorites) channelSearchQuery = "";
            favoriteToggle.setText(showingFavorites ? "★" : "☆");
            favoriteToggle.setTextColor(showingFavorites ? 0xFFFFD36A : Color.WHITE);
            renderChannels();
        });

        String saved = prefs.getString("playlist_url","");
        if (saved.isEmpty() || saved.startsWith("https://raw.githubusercontent.com/ersindede04-cmyk/canli-tv-apk-recovery/")) {
            saved = DEFAULT_PLAYLIST_URL;
        }
        playlistUrl.setText(DEFAULT_PLAYLIST_URL.equals(saved) ? "Yerleşik Türkiye kanal listesi" : saved);
        if (!saved.isEmpty()) loadPlaylist(saved);
    }


    // 1.6.6: Tam ekran açılış: CANLI TV marka işareti, yayın açılırken kısa süre gösterilir.
    private void showSplashThenOpenPlayer() {
        homeDashboardPending = true;
        final int immersive = View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        getWindow().getDecorView().setSystemUiVisibility(immersive);
        setContentView(new SplashView());
        new Handler().postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
            homeDashboardPending = false;
            if (!homeScreenActive) showHomeDashboard();
        }, 1700L);
    }

    private final class SplashView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        SplashView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            final float w=getWidth(), h=getHeight(), cx=w*.5f, cy=h*.5f;
            final float unit=Math.min(w,h);
            final boolean landscape=w>h*1.15f;
            c.drawColor(0xFF030817);
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(0,0,w,h,
                new int[]{0xFF071B4B,0xFF050D27,0xFF020611},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            p.setShader(new RadialGradient(cx,cy,Math.max(w,h)*.68f,
                new int[]{0x4430AFFF,0x18205BBD,0x00020817},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);

            // Cinematic broadcast atmosphere: soft star field, radial light and a luminous horizon.
            p.setStyle(Paint.Style.FILL);
            p.setShader(new RadialGradient(cx,cy+unit*.12f,unit*.78f,
                new int[]{0x3320AFFF,0x16205DCE,0x00020A1C},null,Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);
            for (int row=0;row<7;row++) {
                for (int col=0;col<13;col++) {
                    float dx=w*(.08f+col*.07f)+(row%2)*unit*.012f;
                    float dy=h*(.22f+row*.075f);
                    float radius=Math.max((float)dp(1),unit*(.0014f+(col%3)*.00045f));
                    p.setColor((col+row)%4==0?0x6675DFFF:0x334D9DDA);
                    c.drawCircle(dx,dy,radius,p);
                }
            }
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(dp(1),unit*.0022f));
            p.setColor(0x4438CFFF);
            c.drawArc(new RectF(-w*.32f,h*.70f,w*1.32f,h*1.22f),190,160,false,p);
            p.setShader(new LinearGradient(0,h*.78f,w,h*.94f,
                new int[]{0x00006BFF,0xAA087BFF,0xCC00DFFF,0x00006BFF},null,Shader.TileMode.CLAMP));
            p.setStrokeWidth(Math.max(dp(2),unit*.004f));
            c.drawArc(new RectF(-w*.16f,h*.72f,w*1.16f,h*1.18f),195,150,false,p);
            p.setShader(null); p.setStyle(Paint.Style.FILL);

            // Sculpted metallic U/play emblem. The open U silhouette replaces the generic app tile.
            final float iconSize=unit*(landscape?.49f:.46f);
            final float ix=landscape?cx-iconSize*.78f:cx;
            final float iy=landscape?cy:cy-unit*.19f;
            Path uMark=new Path();
            uMark.moveTo(ix-iconSize*.30f,iy-iconSize*.37f);
            uMark.lineTo(ix-iconSize*.30f,iy+iconSize*.12f);
            uMark.quadTo(ix-iconSize*.30f,iy+iconSize*.40f,ix,iy+iconSize*.40f);
            uMark.quadTo(ix+iconSize*.30f,iy+iconSize*.40f,ix+iconSize*.30f,iy+iconSize*.12f);
            uMark.lineTo(ix+iconSize*.30f,iy-iconSize*.37f);
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND); p.setStrokeWidth(iconSize*.105f);
            p.setShadowLayer(unit*.035f,0,unit*.012f,0xCC087BFF);
            p.setShader(new LinearGradient(ix-iconSize*.34f,iy-iconSize*.4f,
                ix+iconSize*.34f,iy+iconSize*.4f,
                new int[]{0xFFFFFFFF,0xFFB9D7F2,0xFF6C9AC8,0xFFEAF8FF},null,Shader.TileMode.CLAMP));
            c.drawPath(uMark,p); p.setShader(null); p.clearShadowLayer();
            Path play=new Path();
            play.moveTo(ix-iconSize*.075f,iy-iconSize*.16f);
            play.lineTo(ix+iconSize*.19f,iy);
            play.lineTo(ix-iconSize*.075f,iy+iconSize*.16f);
            play.close();
            p.setStyle(Paint.Style.FILL);
            p.setShader(new LinearGradient(ix,iy-iconSize*.18f,ix,iy+iconSize*.18f,
                new int[]{0xFFFFFFFF,0xFFBCEBFF},null,Shader.TileMode.CLAMP));
            c.drawPath(play,p); p.setShader(null);

            // Sweeping orbital highlight.
            p.setStyle(Paint.Style.STROKE); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(Math.max(dp(3),iconSize*.045f));
            p.setShadowLayer(unit*.018f,0,0,0xCC00BFFF);
            p.setShader(new LinearGradient(cx-iconSize,iy+iconSize*.30f,cx+iconSize,iy-iconSize*.12f,
                new int[]{0xFFB900FF,0xFF087BFF,0xFF00F1FF},null,Shader.TileMode.CLAMP));
            c.save(); c.rotate(-13,ix,iy);
            c.drawOval(new RectF(ix-iconSize*.69f,iy-iconSize*.22f,ix+iconSize*.69f,iy+iconSize*.36f),p);
            c.restore(); p.setShader(null); p.clearShadowLayer(); p.setStyle(Paint.Style.FILL);

            final float textCx=landscape?cx+iconSize*.48f:cx;
            final float titleY=landscape?cy+unit*.045f:iy+iconSize*.72f;
            final float titleSize=unit*(landscape?.112f:.105f);
            p.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD_ITALIC));
            p.setTextSize(titleSize); p.setTextAlign(Paint.Align.LEFT);
            final float umutWidth=p.measureText("UMUT");
            final float tvWidth=p.measureText("TV");
            final float total=umutWidth+tvWidth+titleSize*.13f;
            final float brandLeft=textCx-total*.5f;
            p.setShadowLayer(unit*.012f,0,unit*.006f,0xAA168BFF);
            p.setShader(new LinearGradient(0,titleY-titleSize,0,titleY,
                new int[]{0xFFFFFFFF,0xFFB7D9F5,0xFF6D91B9},null,Shader.TileMode.CLAMP));
            c.drawText("UMUT",brandLeft,titleY,p); p.setShader(null);
            p.setShader(new LinearGradient(0,titleY-titleSize,0,titleY,
                new int[]{0xFF8FFFFF,0xFF00D9FF,0xFF0879FF},null,Shader.TileMode.CLAMP));
            c.drawText("TV",brandLeft+umutWidth+titleSize*.13f,titleY,p);
            p.setShader(null); p.clearShadowLayer();

            final float lineY=titleY+unit*(landscape?.075f:.065f);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(dp(1),unit*.0025f));
            p.setShader(new LinearGradient(cx-unit*.42f,lineY,cx+unit*.42f,lineY,
                new int[]{0x0000CFFF,0xFF00DFFF,0xFF168BFF,0x0000CFFF},null,Shader.TileMode.CLAMP));
            c.drawLine(cx-unit*.42f,lineY,cx+unit*.42f,lineY,p); p.setShader(null);
            p.setStyle(Paint.Style.FILL); p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
            p.setTextSize(unit*(landscape?.027f:.026f));
            p.setColor(0xFFE5F5FF);
            c.drawText("TÜRKİYE’NİN EN İYİ DİJİTAL EKRANI",textCx,
                lineY+unit*(landscape?.060f:.055f),p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(Math.max(dp(1),unit*.002f));
            p.setColor(0x5531BFFF);
            c.drawArc(new RectF(-w*.30f,h*.70f,w*1.30f,h*1.20f),190,155,false,p);
            c.drawArc(new RectF(-w*.30f,-h*.20f,w*1.30f,h*.30f),15,155,false,p);
            p.setStyle(Paint.Style.FILL);
        }
    }

    private android.graphics.drawable.Drawable categoryChipBackground(boolean focused) {
        android.graphics.drawable.GradientDrawable bg = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                focused
                    ? new int[]{0xFF9BDDE0,0xFF477B89,0xFF24495D,0xFF132B3A}
                    : new int[]{0xFF718895,0xFF3B5364,0xFF1A2A3B,0xFF101923});
        bg.setCornerRadius(dp(11));
        bg.setStroke(dp(focused ? 2 : 1), focused ? 0xFF91F0E8 : 0xFF526D7D);
        return bg;
    }

    private boolean isCategoryChip(View view) {
        return view != null && categoryStrip != null && view.getParent() == categoryStrip;
    }

    private void moveCategoryFocus(int direction) {
        if (categoryStrip == null || categoryStrip.getChildCount() == 0) return;
        View focused = getCurrentFocus();
        int index = categoryStrip.indexOfChild(focused);
        if (index < 0) index = selectedCategoryChipIndex >= 0 ? selectedCategoryChipIndex : 0;
        int next = Math.max(0, Math.min(categoryStrip.getChildCount() - 1, index + direction));
        View target = categoryStrip.getChildAt(next);
        if (target != null) {
            target.requestFocus();
            // Keep the active category index unchanged until OK/Enter confirms the chip.
            if (categoryHorizontalScroll != null) {
                int left = target.getLeft() - dp(18);
                int right = target.getRight() + dp(18);
                int visibleLeft = categoryHorizontalScroll.getScrollX();
                int visibleRight = visibleLeft + categoryHorizontalScroll.getWidth();
                if (left < visibleLeft) categoryHorizontalScroll.smoothScrollTo(Math.max(0, left), 0);
                else if (right > visibleRight) categoryHorizontalScroll.smoothScrollTo(Math.max(0, right - categoryHorizontalScroll.getWidth()), 0);
            }
            refreshCategoryChipSelection();
        }
    }

    private void focusFirstCategoryChip() {
        if (categoryStrip == null || categoryStrip.getChildCount() == 0) return;
        View first = categoryStrip.getChildAt(0);
        if (first != null) first.requestFocus();
        if (categoryHorizontalScroll != null) categoryHorizontalScroll.smoothScrollTo(0, 0);
        refreshCategoryChipSelection();
    }

    private View findChannelRowForView(View candidate) {
        View current = candidate;
        while (current != null && current.getParent() != channelItems) {
            android.view.ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return current != null && current.getParent() == channelItems
                && current.getTag() instanceof Integer ? current : null;
    }

    private void focusFirstChannelRow() {
        if (channelItems == null) return;
        for (int i=0;i<channelItems.getChildCount();i++) {
            View candidate = channelItems.getChildAt(i);
            if (candidate.getTag() instanceof Integer && candidate.isFocusable()
                    && candidate.getVisibility() == View.VISIBLE) {
                candidate.requestFocus();
                if (channelScroll != null) channelScroll.post(() ->
                        channelScroll.smoothScrollTo(0, Math.max(0, candidate.getTop() - dp(70))));
                return;
            }
        }
    }

    private void moveChannelRowFocus(int direction) {
        if (channelItems == null) return;
        View currentRow = findChannelRowForView(getCurrentFocus());
        ArrayList<Integer> visible = visibleChannelOrder();
        if (visible.isEmpty()) return;
        int currentIndex = currentRow != null && currentRow.getTag() instanceof Integer
                ? (Integer) currentRow.getTag() : selectedChannel;
        int position = visible.indexOf(currentIndex);
        if (direction < 0 && position == 0 && categoryAccordionHeader != null) {
            categoryAccordionHeader.requestFocus();
            return;
        }
        int nextPosition = position < 0 ? (direction > 0 ? 0 : visible.size() - 1)
                : Math.max(0, Math.min(visible.size() - 1, position + direction));
        View target = findChannelRow(visible.get(nextPosition));
        if (target != null) {
            target.requestFocus();
            if (channelScroll != null) {
                int scrollTop = channelScroll.getScrollY();
                int viewportBottom = scrollTop + channelScroll.getHeight();
                if (target.getTop() < scrollTop + dp(48)) {
                    channelScroll.smoothScrollTo(0, Math.max(0, target.getTop() - dp(70)));
                } else if (target.getBottom() > viewportBottom - dp(36)) {
                    channelScroll.smoothScrollTo(0, Math.max(0,
                            target.getBottom() - channelScroll.getHeight() + dp(36)));
                }
            }
        }
    }

    private boolean isUnmappedRemoteKey(int key) {
        return key != android.view.KeyEvent.KEYCODE_DPAD_UP
                && key != android.view.KeyEvent.KEYCODE_DPAD_DOWN
                && key != android.view.KeyEvent.KEYCODE_DPAD_LEFT
                && key != android.view.KeyEvent.KEYCODE_DPAD_RIGHT
                && key != android.view.KeyEvent.KEYCODE_DPAD_CENTER
                && key != android.view.KeyEvent.KEYCODE_ENTER
                && key != android.view.KeyEvent.KEYCODE_NUMPAD_ENTER
                && key != android.view.KeyEvent.KEYCODE_BUTTON_A
                && key != android.view.KeyEvent.KEYCODE_BACK
                && key != android.view.KeyEvent.KEYCODE_VOLUME_UP
                && key != android.view.KeyEvent.KEYCODE_VOLUME_DOWN
                && key != android.view.KeyEvent.KEYCODE_CHANNEL_UP
                && key != android.view.KeyEvent.KEYCODE_CHANNEL_DOWN
                && key != android.view.KeyEvent.KEYCODE_PAGE_UP
                && key != android.view.KeyEvent.KEYCODE_PAGE_DOWN
                && key != android.view.KeyEvent.KEYCODE_MEDIA_NEXT
                && key != android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS
                && key != android.view.KeyEvent.KEYCODE_MEDIA_FAST_FORWARD
                && key != android.view.KeyEvent.KEYCODE_MEDIA_REWIND;
    }

    private void refreshCategoryChipSelection() {
        if (categoryStrip == null) return;
        for (int i=0;i<categoryStrip.getChildCount();i++) {
            View child = categoryStrip.getChildAt(i);
            boolean active = i == selectedCategoryChipIndex || child.hasFocus();
            child.setBackground(categoryChipBackground(active));
            if (child instanceof TextView) ((TextView) child).setTextColor(active ? Color.WHITE : 0xFFF2FAFF);
        }
    }

    private void toggleCategoryAccordion() {
        categoryAccordionExpanded = !categoryAccordionExpanded;
        updateCategoryAccordionVisibility();
        if (categoryAccordionExpanded && (tvLayoutActive || remoteNavigationActive)) focusFirstCategoryChip();
    }

    private void updateCategoryAccordionVisibility() {
        if (categoryAccordionArrow != null) {
            categoryAccordionArrow.setText(categoryAccordionExpanded ? "▾" : "▸");
            categoryAccordionArrow.setContentDescription(categoryAccordionExpanded
                ? "Kanal kategorilerini daralt" : "Kanal kategorilerini aç");
        }
        if (categoryStrip != null && categoryStrip.getParent() instanceof android.view.ViewGroup) {
            android.view.ViewGroup parent = (android.view.ViewGroup) categoryStrip.getParent();
            parent.setVisibility(categoryAccordionExpanded ? View.VISIBLE : View.GONE);
            android.view.ViewGroup.LayoutParams lp = parent.getLayoutParams();
            lp.height = categoryAccordionExpanded ? dp(45) : dp(0);
            parent.setLayoutParams(lp);
        }
        if (overlayPanel != null) overlayPanel.requestLayout();
    }

    private void applyOverlayCategory(String category) {
        if (categoryTransitionInProgress || homeCategoryTransitionPending) {
            pendingOverlayCategory = category;
            android.util.Log.i("UmutTV-Category", "transitionQueued=" + category
                    + ", active=" + categoryTransitionInProgress
                    + ", homePending=" + homeCategoryTransitionPending);
            return;
        }
        categoryTransitionInProgress = true;
        long transitionStartedAt = android.os.SystemClock.elapsedRealtime();
        android.util.Log.i("UmutTV-Category", "transitionStart from=" + selectedHomeCategory + " to=" + category);
        try {
        selectedHomeCategory = ("Tüm Kanallar".equals(category) || "Favoriler".equals(category)) ? "" : category;
        showingFavorites = "Favoriler".equals(category);
        if (categoryStrip != null) {
            for (int i=0;i<categoryStrip.getChildCount();i++) {
                View child = categoryStrip.getChildAt(i);
                if (child instanceof TextView) {
                    String label = ((TextView) child).getText().toString();
                    int split = label.indexOf("  ");
                    if (category.equals(split >= 0 ? label.substring(split + 2) : label)) {
                        selectedCategoryChipIndex = i;
                        break;
                    }
                }
            }
            refreshCategoryChipSelection();
        }
        channelSearchQuery = "";
        homeScreenActive = false;
        if (favoriteToggle != null) {
            favoriteToggle.setText(showingFavorites ? "★" : "☆");
            favoriteToggle.setTextColor(showingFavorites ? 0xFFFFD36A : Color.WHITE);
        }
        // Kategori seçimi tek kaynak: önce filtre durumunu belirle, sonra listeyi
        // bu filtreye göre yeniden çiz. Eski kategoriye ait satırlar ekranda kalmasın.
        final String appliedCategory = selectedHomeCategory;
        renderChannels();
        overlayVisible = true;
        if (overlayPanel != null) overlayPanel.setVisibility(View.VISIBLE);
        if (channelScroll != null) channelScroll.setVisibility(View.VISIBLE);
        int actualCount = progressiveRenderOrder.size();
        updateChannelCountHeader(actualCount);
        android.util.Log.i("UmutTV-Category", "filterApplied=" + appliedCategory
                + ", listChildren=" + (channelItems == null ? -1 : channelItems.getChildCount())
                + ", visibleCount=" + actualCount + ", totalChannels=" + channels.size());
        if (status != null) status.setText(category + " · " + actualCount + " kanal");
        updateCategoryNowPlaying();
        android.util.Log.i("UmutTV-Category", "overlayCategory=" + category
                + ", visibleCount=" + actualCount + ", totalChannels=" + channels.size()
                + ", transitionMs=" + (android.os.SystemClock.elapsedRealtime() - transitionStartedAt));
        } catch (RuntimeException ex) {
            // Bir kategori satırı/filtre işlemi beklenmedik hata verirse tüm uygulamayı
            // kapatmak yerine hatayı kaydet ve geçiş kilidini finally bloğunda temizle.
            android.util.Log.e("UmutTV-Category", "Overlay category transition failed: " + category, ex);
            if (status != null) status.setText(category + " açılamadı · hata kaydedildi");
            Toast.makeText(this, "Kategori açılamadı. Hata kaydedildi.", Toast.LENGTH_LONG).show();
        } finally {
            categoryTransitionInProgress = false;
            final String queuedCategory = pendingOverlayCategory;
            pendingOverlayCategory = null;
            if (queuedCategory != null && !queuedCategory.equals(category)) {
                // Run after the current view-tree update. The last user selection wins.
                if (rootLayout != null) rootLayout.post(() -> {
                    if (!isFinishing() && !isDestroyed()) applyOverlayCategory(queuedCategory);
                });
            }
        }
    }

    private void updateCategoryNowPlaying() {
        if (nowPlaying == null) return;
        if (selectedChannel >= 0 && selectedChannel < channels.size()) {
            Channel current = channels.get(selectedChannel);
            // Önceki ekrandan kalan kanal seçimi, başka kategoriye girildiğinde
            // kategoriye ait olmayan EPG/şimdi oynuyor bilgisini ekranda tutmasın.
            if (selectedHomeCategory.isEmpty() || belongsToCategory(current, selectedHomeCategory)) return;
        }
        if (!selectedHomeCategory.isEmpty()) {
            nowPlaying.setText("●  " + selectedHomeCategory.toUpperCase(Locale.forLanguageTag("tr-TR"))
                    + "   " + visibleChannelOrder().size() + " kanal · Kanal seçin");
        } else if (homeScreenActive) {
            nowPlaying.setText("●  PROGRAM REHBERİ   EPG hazır · Kategori seçin");
        }
    }

    private void showQuickChannelOverlay() {
        if (!fullscreen || overlayPanel == null || channelScroll == null) return;
        overlayPanel.setBackground(rounded(0xD9101928,dp(16)));
        overlayPanel.setVisibility(View.VISIBLE);
        overlayPanel.setAlpha(0f);
        overlayPanel.animate().alpha(1f).setDuration(140).start();
        overlayVisible = true;
        if (selectedChannel >= 0 && selectedChannel < channels.size()) {
            View target = findChannelRow(selectedChannel);
            if (target != null) channelScroll.post(() -> channelScroll.smoothScrollTo(0, Math.max(0,target.getTop()-dp(110))));
        }
        quickChannelHoldTriggered = true;
        scheduleChannelOverlayAutoHide();
        // Kullanıcı listede gezinirken süre son dokunuştan itibaren yeniden başlasın.
        channelScroll.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN || event.getAction() == MotionEvent.ACTION_MOVE) {
                scheduleChannelOverlayAutoHide();
            }
            return false;
        });
        // Kategori şeridi kanal çekmecesi açıldığında otomatik genişletilmez.
        // Kullanıcı kategori başlığına basarsa açılır; video alanı korunur.
        categoryAccordionExpanded = false;
        updateCategoryAccordionVisibility();
        showPlayerOverlays();
        // Kategori şeridi tam ekranda da gizli sekme olarak kalır.
        // Kumandada kullanıcı önce kategori başlığına odaklanıp DOWN ile açar.
        // Açık çekmecede başlangıç odağı ilk kanal satırı olsun; kategoriler için UP ile başlığa çıkılır.
        if (tvLayoutActive || remoteNavigationActive) focusFirstChannelRow();
        if (channelEdgeToggle != null) {
            channelEdgeToggle.setText("‹");
            channelEdgeToggle.setContentDescription("Kanal panelini kapat");
            channelEdgeToggle.bringToFront();
        }

        status.setText("KATEGORİ SEÇ  ·  Haber, Ulusal, Çizgi Film veya Belgesel");
    }

    private void scheduleChannelOverlayAutoHide() {
        if (channelOverlayAutoHideRunnable != null) channelOverlayAutoHideHandler.removeCallbacks(channelOverlayAutoHideRunnable);
        if (!youtubePlaybackActive || !fullscreen || !overlayVisible) return;
        channelOverlayAutoHideRunnable = () -> {
            if (youtubePlaybackActive && fullscreen && overlayVisible) hideQuickChannelOverlay();
        };
        channelOverlayAutoHideHandler.postDelayed(channelOverlayAutoHideRunnable, CHANNEL_OVERLAY_AUTO_HIDE_MS);
    }

    private void cancelChannelOverlayAutoHide() {
        if (channelOverlayAutoHideRunnable != null) channelOverlayAutoHideHandler.removeCallbacks(channelOverlayAutoHideRunnable);
        channelOverlayAutoHideRunnable = null;
    }

    private View findChannelRow(int channelIndex) {
        if (channelItems == null || channelIndex < 0 || channelIndex >= channels.size()) return null;
        String targetName = channels.get(channelIndex).name;
        for (int i=0;i<channelItems.getChildCount();i++) {
            View v=channelItems.getChildAt(i);
            if (v instanceof LinearLayout) {
                Object tag=v.getTag();
                if (tag instanceof Integer && ((Integer)tag)==channelIndex) return v;
            }
        }
        return null;
    }

    private void updateQuickChannelSelectionFromViewport() {
        int index=getQuickChannelSelectionFromViewport();
        if (index>=0 && index<channels.size()) {
            selectedChannel=index;
            renderQuickSelectionOnly(index);
        }
    }

    private void renderQuickSelectionOnly(int index) {
        if (channelItems == null) return;
        for (int i=0;i<channelItems.getChildCount();i++) {
            View v=channelItems.getChildAt(i);
            if (!(v instanceof LinearLayout) || !(v.getTag() instanceof Integer)) continue;
            int channelIndex=(Integer)v.getTag();
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(channelIndex==index?0xEE087F8C:0xCC26384D);
            bg.setCornerRadius(dp(13));
            bg.setStroke(dp(channelIndex==index?2:1),channelIndex==index?0xFFFFD36A:0x334DD8D0);
            v.setBackground(bg);
        }
    }

    private int getQuickChannelSelectionFromViewport() {
        if (channelItems==null || channelScroll==null || channels.isEmpty()) return -1;
        int center=channelScroll.getScrollY()+channelScroll.getHeight()/2;
        int best=-1, distance=Integer.MAX_VALUE;
        for (int i=0;i<channelItems.getChildCount();i++) {
            View v=channelItems.getChildAt(i);
            if (!(v.getTag() instanceof Integer)) continue;
            int d=Math.abs((v.getTop()+v.getBottom())/2-center);
            if(d<distance){distance=d;best=(Integer)v.getTag();}
        }
        return best;
    }

    private void hideQuickChannelOverlay() {
        cancelChannelOverlayAutoHide();
        if (overlayPanel!=null) {
            overlayPanel.animate().cancel();
            overlayPanel.setAlpha(1f);
            overlayPanel.setVisibility(View.GONE);
        }
        overlayVisible=false;
        quickChannelHoldTriggered = false;
        if (channelEdgeToggle != null) {
            channelEdgeToggle.setText("▤");
            channelEdgeToggle.setContentDescription("Kanal panelini aç");
            if (youtubePlaybackActive && fullscreen) {
                // YouTube drawer is closed; do not leave its edge handle floating
                // indefinitely. A tap on the video reveals it again.
                channelEdgeToggle.setVisibility(View.GONE);
            } else if (youtubePlaybackActive) {
                channelEdgeToggle.setVisibility(View.VISIBLE);
                channelEdgeToggle.bringToFront();
            }
        }
        if (fullscreen && !youtubePlaybackActive) showPlayerOverlays();
    }

    private void toggleFullscreen() {
        fullscreen = !fullscreen;
        categoryAccordionExpanded = false;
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
        fullscreenButton.setText(fullscreen ? "⤡" : "⛶");
        fullscreenButton.setContentDescription(fullscreen ? "Tam ekrandan çık" : "Tam ekranı aç");
        int orientation = manualOrientationSet
            ? (manualLandscape ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
            : (fullscreen
                ? (youtubePlaybackActive ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                         : ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR)
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        // TV kutularında ekran zaten yataydır. Oynatma sırasında ROM'un
        // Activity yönünü yeniden yapılandırmasını tetikleme.
        if (!tvLayoutActive && !isTelevisionDevice()) {
            setRequestedOrientation(orientation);
        }
        adaptResponsiveLayout();
    }

    private boolean isTelevisionDevice() {
        android.app.UiModeManager uiMode =
            (android.app.UiModeManager) getSystemService(UI_MODE_SERVICE);
        boolean televisionMode = uiMode != null
            && uiMode.getCurrentModeType() == android.content.res.Configuration.UI_MODE_TYPE_TELEVISION;
        boolean noTouchscreen = !getPackageManager().hasSystemFeature(
            android.content.pm.PackageManager.FEATURE_TOUCHSCREEN);
        return televisionMode || noTouchscreen;
    }

    private void adaptResponsiveLayout() {
        if (overlayPanel == null || videoFrame == null || contentLayout == null) return;
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        boolean tabletLike = Math.min(metrics.widthPixels, metrics.heightPixels) / metrics.density >= 600f;
        boolean landscape = metrics.widthPixels > metrics.heightPixels;
        tvLayoutActive = isTelevisionDevice();

        // Önce mevcut ebeveynlerden ayır; yön değişiminde çift ebeveyn oluşmasını önle.
        if (overlayPanel.getParent() instanceof android.view.ViewGroup) {
            ((android.view.ViewGroup) overlayPanel.getParent()).removeView(overlayPanel);
        }
        if (videoFrame.getParent() instanceof android.view.ViewGroup) {
            ((android.view.ViewGroup) videoFrame.getParent()).removeView(videoFrame);
        }
        contentLayout.removeAllViews();

        // Fullscreen must bypass the TV/tablet sidebar and use the entire window.
        if (fullscreen) {
            contentLayout.setOrientation(LinearLayout.HORIZONTAL);
            // Kategori şeridi video üstüne taşınmaz; eski gizli/açılır panel
            // mantığı korunur. Böylece tam ekran video alanı daralmaz.
            if (categoryHorizontalScroll != null && categoryHorizontalScroll.getParent() == videoFrame) {
                videoFrame.removeView(categoryHorizontalScroll);
                overlayPanel.addView(categoryHorizontalScroll, 1,
                        new LinearLayout.LayoutParams(-1, dp(0)));
            }
            if (categoryAccordionHeader != null) categoryAccordionHeader.setVisibility(View.VISIBLE);
            categoryAccordionExpanded = false;
            updateCategoryAccordionVisibility();
            contentLayout.addView(videoFrame, new LinearLayout.LayoutParams(-1, -1));
            // Tam ekranda kanal çekmecesi gizli başlar; sol kenardaki tek dokunuş tutamacı açar.
            overlayPanel.setPadding(dp(10),dp(10),dp(10),dp(10));
            overlayPanel.setBackground(rounded(0xD9101928,dp(16)));
            FrameLayout.LayoutParams quickLp = new FrameLayout.LayoutParams(dp(tabletLike ? 320 : 236),-1,Gravity.LEFT | Gravity.CENTER_VERTICAL);
            quickLp.setMargins(dp(8),dp(10),0,dp(10));
            videoFrame.addView(overlayPanel,quickLp);
            overlayPanel.setVisibility(View.GONE);
            overlayPanel.setAlpha(1f);
            overlayVisible = false;
            quickChannelHoldTriggered = false;
            if (channelEdgeToggle != null) {
                channelEdgeToggle.setVisibility(View.VISIBLE);
                channelEdgeToggle.setText("▤");
                channelEdgeToggle.setContentDescription("Tam ekran kanal listesini aç");
                FrameLayout.LayoutParams edge = (FrameLayout.LayoutParams) channelEdgeToggle.getLayoutParams();
                edge.gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
                edge.setMargins(0,0,0,0);
                channelEdgeToggle.setLayoutParams(edge);
                channelEdgeToggle.bringToFront();
            }
            if (screenModeButton != null) {
                // TV Box'ta ekran modu kumandayla her zaman erişilebilir kalır.
                screenModeButton.setVisibility((youtubePlaybackActive && !tvLayoutActive) ? View.GONE : View.VISIBLE);
                if (tvLayoutActive) { screenModeButton.setFocusable(true); screenModeButton.setFocusableInTouchMode(false); }
            }
            // YouTube/official live pages need the native rotation control too;
            // changing Activity orientation lets WebView relayout the publisher player.
            if (orientationButton != null) orientationButton.setVisibility(
                    youtubePlaybackActive && !tvLayoutActive ? View.VISIBLE : View.GONE);
            if (youtubePlaybackActive) {
                qualityButton.setVisibility(View.GONE);
                if (epgButton != null) epgButton.setVisibility(View.GONE);
                // hideYouTubeAppChrome kanal tutamacını erişilebilir bırakır;
                // YouTube oynatımı sırasında yalnızca yayın kontrolleri gizlenir.
                if (overlayPanel != null) overlayPanel.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
                fullscreenButton.setVisibility(View.GONE);
                hideYouTubeAppChrome();
            }
            return;
        }

        if (categoryHorizontalScroll != null && categoryHorizontalScroll.getParent() == videoFrame) {
            videoFrame.removeView(categoryHorizontalScroll);
            overlayPanel.addView(categoryHorizontalScroll, 1, new LinearLayout.LayoutParams(-1, dp(0)));
        }
        if (categoryAccordionHeader != null) categoryAccordionHeader.setVisibility(View.VISIBLE);
        updateCategoryAccordionVisibility();

        if (tvLayoutActive) {
            // Android TV / TV Box: solda sabit kanal rehberi, sağda geniş yayın alanı.
            // Dokunmatik telefon düzenine dokunulmaz; TV kumandasıyla kanal satırları seçilebilir.
            contentLayout.setOrientation(LinearLayout.HORIZONTAL);
            overlayPanel.setPadding(dp(12),dp(12),dp(12),dp(12));
            overlayPanel.setBackground(rounded(0xFF111C2B,dp(12)));
            contentLayout.addView(overlayPanel,new LinearLayout.LayoutParams(dp(286),-1));
            LinearLayout.LayoutParams playerLp = new LinearLayout.LayoutParams(0,-1,1f);
            playerLp.setMargins(dp(8),dp(8),dp(8),dp(8));
            contentLayout.addView(videoFrame,playerLp);
            overlayVisible = true;
            overlayPanel.setVisibility(View.VISIBLE);
            channelScroll.setVisibility(View.VISIBLE);
            overlayToggle.setText("KANALLAR  ·  " + visibleChannelOrder().size());
            overlayToggle.setTextSize(15);
            playlistEntry.setVisibility(View.GONE);
            statusView.setVisibility(View.VISIBLE);
            status.setTextSize(11);
            if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.GONE);
            if (orientationButton != null) orientationButton.setVisibility(View.GONE);
            if (screenModeButton != null) {
                // TV Box kumandasıyla görüntü modu video alanından erişilebilir kalmalı.
                screenModeButton.setVisibility(View.VISIBLE);
                screenModeButton.setFocusable(true);
                screenModeButton.setFocusableInTouchMode(false);
                screenModeButton.bringToFront();
            }
            // TV kumandasıyla kanal listesi başlığı ve oynatıcı kontrolleri de odak alabilir.
            View header = overlayPanel.getChildAt(0);
            if (header instanceof android.view.ViewGroup) {
                android.view.ViewGroup headerGroup = (android.view.ViewGroup) header;
                for (int i=0;i<headerGroup.getChildCount();i++) {
                    View control=headerGroup.getChildAt(i);
                    control.setFocusable(true);
                    control.setFocusableInTouchMode(false);
                }
            }
            overlayPanel.setFocusable(false);
            channelScroll.setFocusable(false);
            if (channelItems.getChildCount() > 0) {
                channelItems.post(() -> {
                    // selectedChannel, kanallar dizisinin indeksidir; başlık
                    // satırları nedeniyle channelItems çocuk indeksiyle aynı değildir.
                    View selectedRow = findChannelRow(selectedChannel);
                    if (selectedRow != null && selectedRow.isShown() && selectedRow.isFocusable()
                            && selectedRow.requestFocus()) return;
                    for (int i=0;i<channelItems.getChildCount();i++) {
                        View item=channelItems.getChildAt(i);
                        if (item.getTag() instanceof Integer && item.isShown() && item.isFocusable()
                                && item.requestFocus()) break;
                    }
                });
            }
        } else if (tabletLike && landscape) {
            // Tablet yatay: solda bağımsız kanal sütunu, sağda geniş yayın.
            contentLayout.setOrientation(LinearLayout.HORIZONTAL);
            overlayPanel.setPadding(dp(10),dp(10),dp(10),dp(10));
            overlayPanel.setBackground(rounded(0xA8111C2B,dp(14)));
            contentLayout.addView(overlayPanel,new LinearLayout.LayoutParams(dp(270),-1));
            contentLayout.addView(videoFrame,new LinearLayout.LayoutParams(0,-1,1));
            overlayToggle.setText("▤  " + visibleChannelOrder().size());
            playlistEntry.setVisibility(View.VISIBLE);
            if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.VISIBLE);
        } else if (tabletLike) {
            // Tablet dikey: üstte geniş video, altta kanal alanı.
            contentLayout.setOrientation(LinearLayout.VERTICAL);
            overlayPanel.setPadding(dp(10),dp(8),dp(10),dp(8));
            overlayPanel.setBackground(rounded(0xA8111C2B,dp(14)));
            contentLayout.addView(videoFrame,new LinearLayout.LayoutParams(-1,0,1));
            contentLayout.addView(overlayPanel,new LinearLayout.LayoutParams(-1,dp(220)));
            overlayToggle.setText("▤  KANALLAR  ·  " + visibleChannelOrder().size());
            playlistEntry.setVisibility(View.VISIBLE);
            if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.VISIBLE);
        } else {
            // Telefon: video tam alanı kullanır, kanal listesi video üzerinde açılır.
            contentLayout.setOrientation(LinearLayout.HORIZONTAL);
            contentLayout.addView(videoFrame,new LinearLayout.LayoutParams(-1,-1));
            overlayPanel.setPadding(dp(7),dp(7),dp(7),dp(7));
            overlayPanel.setBackground(rounded(0xA8111C2B,dp(14)));
            FrameLayout.LayoutParams overlayLp = new FrameLayout.LayoutParams(dp(174),dp(300),Gravity.TOP | Gravity.LEFT);
            overlayLp.setMargins(dp(8),dp(8),0,0);
            videoFrame.addView(overlayPanel,overlayLp);
            updateChannelPanelSize();
            playlistEntry.setVisibility(View.VISIBLE);
            if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.VISIBLE);
        }
        boolean phoneLandscape = !tvLayoutActive && !tabletLike && landscape;
        if (!tvLayoutActive) {
            overlayVisible = !phoneLandscape;
            overlayPanel.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            channelScroll.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
            if (channelEdgeToggle != null) {
                channelEdgeToggle.setVisibility(View.VISIBLE);
                channelEdgeToggle.setText(overlayVisible ? "‹" : "▤");
            channelEdgeToggle.setContentDescription(overlayVisible ? "Kanal panelini kapat" : "Kanal panelini aç");
                FrameLayout.LayoutParams edge = (FrameLayout.LayoutParams) channelEdgeToggle.getLayoutParams();
                edge.gravity = Gravity.RIGHT | Gravity.CENTER_VERTICAL;
                edge.setMargins(0,0,dp(8),0);
                channelEdgeToggle.setLayoutParams(edge);
            }
        }
    }

    private void positionPlayerOverlayControls() {
        if (videoFrame == null || screenModeButton == null || epgButton == null || qualityButton == null) return;
        int frameWidth = videoFrame.getWidth();
        if (frameWidth <= 0) return;

        int screenWidth = Math.max(screenModeButton.getMeasuredWidth(), dp(92));
        int guideWidth = Math.max(epgButton.getMeasuredWidth(), dp(92));
        int qualityWidth = Math.max(qualityButton.getMeasuredWidth(), dp(118));
        int firstRowGuideLeft = screenModeButton.getLeft() + screenWidth + dp(8);
        int rightReserved = qualityWidth + dp(20);
        boolean fitsFirstRow = firstRowGuideLeft + guideWidth + rightReserved <= frameWidth;

        FrameLayout.LayoutParams guideLp = (FrameLayout.LayoutParams) epgButton.getLayoutParams();
        int guideLeft = fitsFirstRow ? firstRowGuideLeft : dp(8);
        boolean categoryBarVisible = fullscreen && categoryHorizontalScroll != null
                && categoryHorizontalScroll.getVisibility() == View.VISIBLE;
        int guideTop = fitsFirstRow ? dp(8) : (categoryBarVisible ? dp(102) : dp(52));
        if (guideLp.leftMargin != guideLeft || guideLp.topMargin != guideTop) {
            guideLp.gravity = Gravity.TOP | Gravity.LEFT;
            guideLp.setMargins(guideLeft, guideTop, 0, 0);
            epgButton.setLayoutParams(guideLp);
        }
    }

    private void updateChannelPanelSize() {
        if (overlayPanel == null || videoFrame == null || overlayPanel.getParent() != videoFrame) return;
        android.util.DisplayMetrics metrics = getResources().getDisplayMetrics();
        boolean landscape = metrics.widthPixels > metrics.heightPixels;
        float density = metrics.density;
        int widthDp = Math.round(metrics.widthPixels / density);
        int heightDp = Math.round(metrics.heightPixels / density);
        // Keep the channel drawer readable on phones without covering the entire picture.
        int panelWidth = Math.max(190, Math.min(300, Math.round(widthDp * (landscape ? 0.46f : 0.70f))));
        int panelHeight = Math.max(180, Math.min(420, Math.round(heightDp * (landscape ? 0.72f : 0.55f))));
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) overlayPanel.getLayoutParams();
        lp.width = dp(Math.min(panelWidth, Math.max(170, widthDp - 24)));
        lp.height = dp(Math.min(panelHeight, Math.max(180, heightDp - 100)));
        overlayPanel.setLayoutParams(lp);
    }

    @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        contentLayout.post(() -> {
            adaptResponsiveLayout();
            // Recalculate the actual measured video viewport after rotation/reparenting.
            if (playerView != null) playerView.post(() -> applyScreenMode(screenMode));
        });
    }

    private android.graphics.drawable.Drawable createPremiumEdgeControlBackground(boolean channelControl) {
        android.graphics.drawable.GradientDrawable normal = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            channelControl ? new int[]{0xE61A5266,0xD90B263A} : new int[]{0xE62B4055,0xD9112234});
        normal.setCornerRadius(dp(15));
        normal.setStroke(dp(1), channelControl ? 0xAA62E8F0 : 0x9976C9E2);
        android.graphics.drawable.GradientDrawable pressed = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xF02B91A5,0xE91B4D70});
        pressed.setCornerRadius(dp(15));
        pressed.setStroke(dp(2),0xFF9AF7FF);
        android.graphics.drawable.GradientDrawable focused = new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xEF246D82,0xE51B3C59});
        focused.setCornerRadius(dp(15));
        focused.setStroke(dp(2),0xFFB2F8FF);
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        states.addState(new int[]{android.R.attr.state_pressed},pressed);
        states.addState(new int[]{android.R.attr.state_focused},focused);
        states.addState(new int[]{},normal);
        return states;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        return shape;
    }

    private GradientDrawable metallicSurface(int radiusDp, boolean focused) {
        int[] shades = focused
                ? new int[]{0xFF8ED9DF, 0xFF456D7F, 0xFF20394D, 0xFF101C2A}
                : new int[]{0xFF7F929D, 0xFF435A69, 0xFF26394A, 0xFF111C29};
        GradientDrawable surface = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, shades);
        surface.setCornerRadius(dp(radiusDp));
        surface.setStroke(dp(focused ? 2 : 1), focused ? 0xFF91F0E8 : 0xFF718D9B);
        surface.setDither(true);
        return surface;
    }

    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    // Kalıcı kanal kara listesi: Tele1 ve kullanıcı talebiyle Dream Türk hiçbir kaynak/varyanttan alınmaz.
    private boolean isExcludedChannelName(String name) {
        String key = normalizeChannelName(name == null ? "" : name);
        return key.startsWith("tele1") || key.startsWith("dreamturk");
    }

    // Son başarılı kanal kataloğunu cihazda sakla; sonraki açılışta ağ beklemeden anında göster.
    private static final String PREF_CHANNEL_SNAPSHOT = "channel_snapshot_v1";

    private void saveChannelSnapshotToCache(ArrayList<Channel> list) {
        try {
            org.json.JSONArray array = new org.json.JSONArray();
            for (Channel channel : list) {
                if (channel == null || channel.name == null || channel.url == null) continue;
                org.json.JSONObject item = new org.json.JSONObject();
                item.put("name", channel.name);
                item.put("url", channel.url);
                item.put("group", channel.group == null ? "" : channel.group);
                item.put("logo", channel.logo == null ? "" : channel.logo);
                item.put("tvgId", channel.tvgId == null ? "" : channel.tvgId);
                org.json.JSONArray variants = new org.json.JSONArray();
                for (StreamVariant variant : channel.variants) {
                    if (variant == null || variant.url == null) continue;
                    org.json.JSONObject v = new org.json.JSONObject();
                    v.put("label", variant.label == null ? "" : variant.label);
                    v.put("url", variant.url);
                    v.put("youtube", variant.youtube);
                    variants.put(v);
                }
                item.put("variants", variants);
                array.put(item);
            }
            prefs.edit().putString(PREF_CHANNEL_SNAPSHOT, array.toString()).apply();
            android.util.Log.i("UmutTV-Startup", "Channel snapshot cached: " + array.length());
        } catch (Exception error) {
            android.util.Log.w("UmutTV-Startup", "Channel snapshot save failed", error);
        }
    }

    private boolean restoreChannelSnapshotFromCache() {
        String json = prefs.getString(PREF_CHANNEL_SNAPSHOT, "");
        if (json == null || json.isEmpty()) return false;
        try {
            org.json.JSONArray array = new org.json.JSONArray(json);
            ArrayList<Channel> cached = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                String name = item.optString("name", "");
                String url = item.optString("url", "");
                if (name.isEmpty() || isExcludedChannelName(name)
                        || !(url.startsWith("http://") || url.startsWith("https://"))) continue;
                Channel channel = new Channel(name, url, item.optString("group", ""), item.optString("logo", ""));
                channel.tvgId = item.optString("tvgId", "");
                org.json.JSONArray variants = item.optJSONArray("variants");
                if (variants != null) {
                    for (int v = 0; v < variants.length(); v++) {
                        org.json.JSONObject variant = variants.optJSONObject(v);
                        if (variant == null) continue;
                        String variantUrl = variant.optString("url", "");
                        if (variantUrl.startsWith("http://") || variantUrl.startsWith("https://")) {
                            channel.variants.add(new StreamVariant(variant.optString("label", "Alternatif"),
                                    variantUrl, variant.optBoolean("youtube", false)));
                        }
                    }
                }
                cached.add(channel);
            }
            if (cached.isEmpty()) return false;
            channels.clear();
            channels.addAll(cached);
            selectedChannel = -1;
            if (!homeScreenActive && !homeDashboardPending) renderChannels();
            status.setText(channels.size() + " kanal hazır · liste arka planda güncelleniyor...");
            android.util.Log.i("UmutTV-Startup", "Channel snapshot restored instantly: " + channels.size());
            return true;
        } catch (Exception error) {
            android.util.Log.w("UmutTV-Startup", "Channel snapshot restore failed", error);
            return false;
        }
    }

    private void loadPlaylist(String address) {
        boolean bundled = DEFAULT_PLAYLIST_URL.equals(address);
        if (!bundled && !(address.startsWith("https://") || address.startsWith("http://"))) {
            status.setText("Geçerli bir HTTP veya HTTPS M3U adresi girin.");
            return;
        }
        prefs.edit().putString("playlist_url",address).apply();
        boolean restoredFromCache = bundled && !channels.isEmpty();
        if (bundled && channels.isEmpty()) restoredFromCache = restoreChannelSnapshotFromCache();
        playlistLoading = true;
        status.setText(restoredFromCache
                ? channels.size() + " kanal hazır · güncel liste arka planda kontrol ediliyor..."
                : "Yerleşik kanal listesi hazırlanıyor...");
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
                String line, name = "Kanal", group = "", logo = "", tvgId = "";
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("#EXTINF")) {
                        int comma = line.indexOf(',');
                        name = comma >= 0 ? line.substring(comma+1).trim() : "Kanal";
                        group = attribute(line,"group-title");
                        logo = attribute(line,"tvg-logo");
                        tvgId = attribute(line,"tvg-id");
                    } else if (!line.isEmpty() && !line.startsWith("#")) {
                        try {
                            String stream = URI.create(address).resolve(line).toString();
                            String channelKey = normalizeChannelName(name);
                            // Kullanıcının kaldırılmasını istediği kanallar hiçbir M3U kaynağından içeri alınmaz.
                            if (isExcludedChannelName(name) || channelKey.equals("lifetv") || channelKey.equals("meltemtv")) continue;
                            // M3U kaynağında DMAX adıyla yanlışlıkla TLC akışı eşleştirilmişti.
                            if (channelKey.equals("dmax") && stream.toLowerCase(Locale.US).contains("/tlc/")) continue;
                            if (channelKey.equals("tlc") && stream.toLowerCase(Locale.US).contains("/dmax/")) continue;
                            if (stream.startsWith("http://") || stream.startsWith("https://")) {
                                Channel parsedChannel = new Channel(name,stream,group,logo);
                                parsedChannel.tvgId = tvgId;
                                found.add(parsedChannel);
                            }
                        } catch (Exception ignored) { }
                        name = "Kanal"; group = ""; logo = ""; tvgId = "";
                    }
                }
                reader.close();

                // İlk ekranı uzak yayın adresi kontrolünden bağımsız hazırla.
                // Yerel M3U ayrıştırılır ayrıştırılmaz kategoriler ve kanal sayıları gösterilir;
                // yavaş ağdaki uzak kaynak yenilemesi arka planda devam eder.
                if (bundled && !found.isEmpty()) {
                    addUmayPublicChannels(found);
                    addGunesPublicChannels(found);
                    normalizeAndGroupChannels(found);
                    applyPreferredDirectSources(found);
                    applyUserChannelPreferences(found);
                    ArrayList<Channel> firstPaint = new ArrayList<>(found.size());
                    for (Channel source : found) {
                        Channel copy = new Channel(source.name, source.url, source.group, source.logo);
                        copy.tvgId = source.tvgId;
                        copy.variants.addAll(source.variants);
                        firstPaint.add(copy);
                    }
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        channels.clear();
                        channels.addAll(firstPaint);
                        selectedChannel = -1;
                        if (homeScreenActive || homeDashboardPending) {
                            homeDashboardPending = false;
                            showHomeDashboard();
                        } else renderChannels();
                        status.setText(channels.size() + " kanal hazır · yayın adresleri güncelleniyor...");
                    });
                }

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
                addPublishedQualityVariants(found);
                addOfficialYouTubeAlternatives(found);
                // Bundled additions are already present before first paint.
                normalizeAndGroupChannels(found);
                applyPreferredDirectSources(found);
                applyUserChannelPreferences(found);
                final int updatedCount = refreshedLinks;
                if (bundled) saveChannelSnapshotToCache(found);
                runOnUiThread(() -> {
                    playlistLoading = false;
                    String selectedKey = selectedChannel >= 0 && selectedChannel < channels.size()
                            ? normalizeChannelName(channels.get(selectedChannel).name) : "";
                    channels.clear();
                    channels.addAll(found);
                    selectedChannel = -1;
                    if (!selectedKey.isEmpty()) {
                        for (int i = 0; i < channels.size(); i++) {
                            if (selectedKey.equals(normalizeChannelName(channels.get(i).name))) {
                                selectedChannel = i;
                                break;
                            }
                        }
                    }
                    if (homeScreenActive || homeDashboardPending) {
                        homeDashboardPending = false;
                        showHomeDashboard();
                    } else renderChannels();
                    status.setText(channels.size() + " kanal yüklendi. " +
                        (updatedCount > 0 ? updatedCount + " yayın adresi yenilendi." : "Adres güncellemesi kontrol edildi."));
                    loadEpg();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    playlistLoading = false;
                    status.setText("Liste yüklenemedi: " + e.getMessage());
                    if (homeScreenActive || homeDashboardPending) {
                        homeDashboardPending = false;
                        showHomeDashboard();
                    } else renderChannels();
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    // Merge duplicate channel records and canonicalize categories before rendering.
    // This keeps a category in one contiguous section even when an M3U interleaves groups.
    private void normalizeAndGroupChannels(ArrayList<Channel> list) {
        // Son güvenlik katmanı: herhangi bir ekleme/uzak kaynak Tele1'i yeniden sokamaz.
        for (int i = list.size() - 1; i >= 0; i--) {
            if (isExcludedChannelName(list.get(i).name)) list.remove(i);
        }
        ArrayList<Channel> merged = new ArrayList<>();
        for (Channel incoming : list) {
            if (incoming == null || incoming.name == null || incoming.name.trim().isEmpty()
                    || incoming.url == null || incoming.url.trim().isEmpty()) continue;
            incoming.group = canonicalChannelGroup(incoming.name, incoming.group);
            String key = normalizeChannelName(incoming.name);
            Channel existing = null;
            for (Channel item : merged) {
                if (key.equals(normalizeChannelName(item.name))) { existing = item; break; }
            }
            if (existing == null) { merged.add(incoming); continue; }
            if ((existing.logo == null || existing.logo.isEmpty()) && incoming.logo != null) existing.logo = incoming.logo;
            if (!existing.url.equals(incoming.url)) {
                boolean duplicate = false;
                for (StreamVariant v : existing.variants) if (v.url.equals(incoming.url)) { duplicate = true; break; }
                if (!duplicate && isTrustedStreamHost(incoming.url)) existing.variants.add(new StreamVariant("Diğer kaynak", incoming.url));
            }
            for (StreamVariant v : incoming.variants) {
                boolean duplicate = existing.url.equals(v.url);
                for (StreamVariant old : existing.variants) if (old.url.equals(v.url)) { duplicate = true; break; }
                if (!duplicate) existing.variants.add(v);
            }
            if (channelGroupRank(incoming.group) < channelGroupRank(existing.group)) existing.group = incoming.group;
        }
        merged.sort((a, b) -> {
            int rank = Integer.compare(channelGroupRank(a.group), channelGroupRank(b.group));
            return rank != 0 ? rank : safeText(a.group).compareToIgnoreCase(safeText(b.group));
        });
        list.clear();
        list.addAll(merged);
    }

    // CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET için resmî YouTube canlı bağlantısı kullan.
    // Bu altı kanalın önceki çalışmayan kaynakları temizlenir; oynatma uygulama içi WebView'da yapılır.
    private void applyPreferredDirectSources(ArrayList<Channel> list) {
        setYouTubeOnlyPrimary(list, "CNN Türk", "Haber",
                "https://www.youtube.com/channel/UCV6zcRug6Hqp1UX_FdyUeBg/live");
        setYouTubeOnlyPrimary(list, "Sözcü TV", "Haber",
                "https://www.youtube.com/channel/UCOulx_rep5O4i9y6AyDqVvw/live");
        setYouTubeOnlyPrimary(list, "TLC", "Belgesel",
                "https://www.youtube.com/channel/UCFRlf6tcfcWl1R1yQvR1IrA/live");
        setYouTubeOnlyPrimary(list, "DMAX", "Belgesel",
                "https://www.youtube.com/channel/UCuEgo07zsZr_FTcNTETRS5Q/live");
        setYouTubeOnlyPrimary(list, "Akit TV", "Haber",
                "https://www.youtube.com/channel/UCbaLyHJp6S9Lsj6oT9aJsQw/live");
        setYouTubeOnlyPrimary(list, "TVNET", "Haber",
                "https://www.youtube.com/channel/UC8rh34IlJTN0lDZlTwzWzjg/live");

        // ATV: uzak M3U ve eski önbellek ana adresi sessizce değiştiremesin.
        // 1080p mevcut tercih olarak sabitlenir; bulunan güvenilir başka adresler alternatif kalır.
        // 1080p/720p adreslerinin cihazda çalıştığı henüz doğrulanmış değildir.
        for (Channel c : list) {
            String key = normalizeChannelName(c.name);
            if (key.equals("atv")) {
                String primary = "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_1080p.m3u8";
                String previous = c.url;
                if (previous != null && !previous.equals(primary) && isTrustedStreamHost(previous)) {
                    addDirectBackup(c, "Uzak M3U alternatifi", previous);
                }
                c.url = primary;
                addDirectBackup(c, "ATV 720p", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_720p.m3u8");
                continue;
            }
            if (!key.equals("tv100")) continue;
            String primary = "https://tv.ensonhaber.com/tv100/tv100.m3u8";
            String previous = c.url;
            c.url = primary;
            if (previous != null && !previous.equals(primary)) addDirectBackup(c, "Önceki kaynak", previous);
            addDirectBackup(c, "TV100 360p", "https://tv.ensonhaber.com/tv100/tv100_360p.m3u8");
            addDirectBackup(c, "TV100 720p", "https://tv.ensonhaber.com/tv100/tv100_720p.m3u8");
            addDirectBackup(c, "TV100 1080p", "https://tv.ensonhaber.com/tv100/tv100_1080p.m3u8");
        }
    }

    private void setYouTubeOnlyPrimary(ArrayList<Channel> list, String displayName,
                                       String group, String youtubeUrl) {
        String key = normalizeChannelName(displayName);
        Channel target = null;
        for (int i = list.size() - 1; i >= 0; i--) {
            Channel channel = list.get(i);
            String existingKey = normalizeChannelName(channel.name);
            boolean matches = key.equals(existingKey)
                    || existingKey.startsWith(key)
                    || (key.equals("sozcutv") && existingKey.startsWith("sozcu"))
                    || (key.equals("cnnturk") && existingKey.startsWith("cnnturk"));
            if (!matches) continue;
            if (target == null) {
                target = channel;
            } else {
                // Aynı kanalın farklı eski adlarla gelen kopyalarını da kaldır.
                list.remove(i);
            }
        }
        if (target == null) {
            target = new Channel(displayName, youtubeUrl, group, "");
            list.add(target);
        }
        target.name = displayName;
        target.url = youtubeUrl;
        target.group = group;
        if (target.logo == null || target.logo.isEmpty()) target.logo = channelLogoForName(displayName);
        target.variants.clear();
    }

    // Yerleşik M3U dışında çalışma anında eklenen ulusal/haber kanalları için logo eşleştirmeleri.
    // Kaynaklar: yayıncı/kurumsal logo varlıkları, Wikimedia Commons ve kamuya açık kanal logo katalogları.
    private String channelLogoForName(String channelName) {
        String key = normalizeChannelName(channelName);
        switch (key) {
            case "trtspor": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/trt-spor-tr.png";
            case "trtsporyildiz": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/trt-spor-yildiz-tr.png";
            case "tjktv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/tjk-tv-tr.png";
            case "tjktv2": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/tjk-tv-tr.png";
            case "trtdiyanetcocuk": return "https://upload.wikimedia.org/wikipedia/commons/a/af/TRT_Diyanet_%C3%87ocuk_logo.png";
            case "hunattv": return "https://raw.githubusercontent.com/falsisdev/anthology/main/assets/canli/hunattv.png";
            case "kaytv": return "https://raw.githubusercontent.com/falsisdev/anthology/main/assets/canli/kayserikaytv.png";
            case "sunrtv": return "https://raw.githubusercontent.com/falsisdev/anthology/main/assets/canli/sunrtv.png";
            case "tontv": return "https://raw.githubusercontent.com/falsisdev/anthology/main/assets/canli/tontv.png";
            case "minikago": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/minika-go-tr.png";
            case "trtebalise": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/eba-tv-lise-tr.png";
            case "brtv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/brtv-tr.png";
            case "kanal15": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kanal-15-tr.png";
            case "kanal26": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kanal-26-tr.png";
            case "kanal58": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kanal-58-tr.png";
            case "kanalfirat": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kanal-firat-tr.png";
            case "kanalv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kanal-v-tr.png";
            case "kentturk": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/kent-turk-tr.png";
            case "mavikaradeniztv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/mavi-karadeniz-tr.png";
            case "mercantv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/mercan-tv-tr.png";
            case "trtarabi": return "https://raw.githubusercontent.com/tv-logo/tv-logos/refs/heads/main/countries/turkey/trt-arabi-tr.png";
            case "denizpostasitv": return "https://yerelmedya.tv/logosTV/denizpostasitv.png";
            case "ertv": return "https://i.imgur.com/VDGEPrD.png";
            case "tv41": return "https://i.imgur.com/6T472LM.png";
            case "dmax": return "https://i.ibb.co/QQQR6VK/dmax.png";
            case "tlc": return "https://i.ibb.co/Z1vHy41/tlc.png";
            case "trt1": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/trt-1-tr.png";
            case "trt2": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/trt-2-tr.png";
            case "now": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/now-tr.png";
            case "kanal7": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/kanal-7-tr.png";
            case "kanal8": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/tv8-tr.png";
            case "kanal85": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/tv85-tr.png";
            case "teve2": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/teve2-tr.png";
            case "a2": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/a2-tr.png";
            case "showturk": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/show-turk-tr.png";
            case "cnnturk": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/cnn-turk-tr.png";
            case "sozcutv": return "https://i.imgur.com/BxpdvsG.png";
            case "tvnet": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/tvnet-tr.png";
            case "akittv": return "https://raw.githubusercontent.com/tv-logo/tv-logos/main/countries/turkey/akit-tv-tr.png";
            case "haber61tv": return "https://i.imgur.com/2a2XUKl.png";
            case "olayturktv": return "https://i.imgur.com/e9ca6gc.png";
            default: return "";
        }
    }

    private void addDirectBackup(Channel c, String label, String url) {
        if (url.equals(c.url)) return;
        for (StreamVariant v : c.variants) if (url.equals(v.url)) return;
        c.variants.add(new StreamVariant(label, url, url.contains("youtube.com/") || url.contains("youtu.be/")));
    }

    private String canonicalChannelGroup(String channelName, String sourceGroup) {
        String group = normalizeChannelName(sourceGroup);
        String name = normalizeChannelName(channelName);
        // Dini yayınlar, kaynak M3U'da farklı gruplarda görünse bile tek kategoride toplanır.
        if (name.equals("on4tv") || name.equals("kanal12") || name.equals("kudustv")
                || name.equals("alzahratvturkce") || name.equals("alzahratv")
                || name.equals("alzahraturktv") || name.equals("zehratv")) return "Dini";
        if (name.equals("trtebaortaokul") || name.equals("trtebailkokul") || name.equals("trtebalise")
                || name.equals("trtgenc") || name.equals("tbmmtv")) return "Eğitim ve Kamu";
        if (name.equals("ulusalkanal") || name.equals("ulusal")) return "Ulusal";
        // Kaynakların Türkçe/İngilizce kategori adlarını tek, sabit uygulama başlıklarına indir.
        if (isLocalChannel(name)) return "Yerel";
        if (group.contains("haber") || group.equals("news") || group.contains("newschannel") || isNewsChannel(name)) return "Haber";
        if (group.contains("cocuk") || group.contains("cartoon") || group.contains("animation")
                || group.contains("kids") || group.contains("children")
                || name.contains("minikacocuk") || name.contains("minikago") || name.contains("trtcocuk")
                || name.contains("trtdiyanetcocuk") || name.contains("spacetoon") || name.equals("zaroktv")) return "Çizgi Film";
        if (group.contains("belgesel") || group.contains("documentary") || group.contains("docu")
                || name.equals("dmax") || name.equals("tlc") || name.contains("trtbelgesel") || name.equals("cgtn")) return "Belgesel";
        if (group.contains("muzik") || group.contains("music") || group.contains("musical")
                || name.contains("trtmuzik") || name.contains("dreamturk") || name.contains("powerturk")
                || name.equals("powertv") || name.contains("number1") || name.contains("kralpop") || name.contains("knmusictv")) return "Müzik";
        if (group.contains("spor") || group.contains("sport") || isSportsChannel(name)) return "Spor";
        if (group.contains("sinema") || group.contains("movie") || group.contains("film") || group.contains("cinema") || group.contains("yesilcam")) return "Sinema";
        if (group.contains("yerel") || group.contains("local") || group.contains("regional") || isLocalChannel(name)) return "Yerel";
        if (group.contains("ulusal") || group.contains("national") || group.contains("general") || group.equals("turkey")) return "Ulusal";
        if (group.contains("egitim") || group.contains("education") || group.contains("kamu")) return "Eğitim ve Kamu";
        if (group.contains("kultur") || group.contains("culture") || group.contains("sanat") || name.equals("trtarabi") || name.equals("trtkurdi")) return "Kültür ve Sanat";
        if (group.contains("yasam") || group.contains("lifestyle") || group.contains("tarim")) return "Yaşam";
        if (group.contains("eglence") || group.contains("entertainment")) return "Eğlence";
        if (group.contains("dini") || group.contains("religion") || group.contains("religious")) return "Dini";
        if (group.contains("ekonomi") || group.contains("business") || group.contains("finance")) return "Ekonomi";
        if (group.contains("bilim") || group.contains("science")) return "Bilim";
        if (group.contains("genel")) return "Ulusal";
        if (group.isEmpty()) {
            if (name.contains("trtbelgesel") || name.contains("cgtn")) return "Belgesel";
            if (name.contains("trtmuzik") || name.contains("dreamturk") || name.contains("powerturk")
                    || name.contains("number1") || name.contains("kralpop")) return "Müzik";
            if (name.contains("trtspor") || name.contains("aspor") || name.contains("htspor")
                    || name.contains("tjk") || name.contains("fbtv")) return "Spor";
            if (name.contains("trt1") || name.contains("kanald") || name.contains("showtv")
                    || name.equals("atv") || name.contains("startv") || name.contains("nowtv")
                    || name.contains("tv8") || name.contains("teve2")) return "Ulusal";
        }
        // Kaynaktan gelen her serbest grup adını yeni başlık yapma; sınıflanamayanlar tek "Diğer" altında toplanır.
        return "Diğer";
    }

    private boolean isNewsChannel(String name) {
        return (name.equals("trthaber") || name.equals("cnnturk") || name.equals("ntv")
                || name.equals("ahaber") || name.equals("haberturk") || name.equals("halktv")
                || name.equals("tgrthaber") || name.equals("24tv") || name.equals("360")
                || name.equals("apara") || name.equals("bloomberght") || name.equals("ekoturk")
                || name.equals("finansturktv") || name.equals("flashhabertv") || name.equals("turkhabertv")
                || name.equals("tvnet") || name.equals("ekoltv")
                || name.equals("haberglobal") || name.equals("ilketv") || name.equals("cnbce")
                || name.equals("tv100") || name.equals("benguturk") || name.equals("gzt") || name.equals("akittv")
                || name.equals("haber61tv") || name.equals("olayturktv") || name.equals("dhahaber")
                || name.equals("sozcutv") || name.equals("sozcutelevizyonu") || name.equals("kozatv"));
    }

    private boolean isSportsChannel(String name) {
        return name.contains("spor") || name.equals("tjk") || name.equals("tjktv") || name.equals("fbtv");
    }

    private boolean isLocalChannel(String name) {
        return name.equals("aksutv") || name.equals("altastv") || name.equals("kayitv")
                || name.equals("astvturkiye") || name.equals("astv") || name.equals("alanyapostatv")
                || name.equals("alanyatv") || name.equals("anadolunettv") || name.equals("as tv")
                || name.equals("brtv") || name.equals("denizpostasitv") || name.equals("ertv")
                || name.equals("erzurumwebtv") || name.equals("hunattv") || name.equals("kanal15")
                || name.equals("kanal26") || name.equals("kanal3") || name.equals("kanal58")
                || name.equals("kanalfirat") || name.equals("kanalv") || name.equals("kaytv")
                || name.equals("kentturk") || name.equals("mavikaradeniztv") || name.equals("mercantv")
                || name.equals("sunrtv") || name.equals("tontv") || name.equals("tv41")
                || name.equals("tv1") || name.equals("tv264") || name.equals("tv42")
                || name.equals("kocaelitv") || name.equals("konyaolaytv")
                || name.equals("meltemtv") || name.equals("mturktv") || name.equals("obbtv")
                || name.equals("on4tv") || name.equals("tempotv") || name.equals("urfanatiktv")
                || name.equals("van65tv") || name.equals("vuslattv") || name.equals("yoltv");
    }

    private int channelGroupRank(String group) {
        String value = normalizeChannelName(group);
        if (value.equals("haber")) return 0;
        if (value.equals("ulusal")) return 1;
        if (value.equals("spor")) return 2;
        if (value.equals("cizgifilm")) return 3;
        if (value.equals("muzik")) return 4;
        if (value.equals("belgesel")) return 5;
        if (value.equals("sinema")) return 6;
        if (value.equals("yerel")) return 7;
        if (value.equals("egitimvekamu")) return 8;
        if (value.equals("kulturvesanat")) return 9;
        if (value.equals("yasam")) return 10;
        if (value.equals("eglence")) return 11;
        if (value.equals("dini")) return 12;
        if (value.equals("ekonomi")) return 13;
        if (value.equals("bilim")) return 14;
        if (value.equals("genel")) return 1;
        if (value.equals("diger")) return 16;
        return 16;
    }

    private String safeText(String value) { return value == null ? "" : value; }

    // 1.7.0: Public GitHub M3U listelerinde bulunan, yayıncı/CDN alan adlarındaki sabit kalite akışları.
    // Ana master.m3u8 adresi otomatik kalite için korunur; bunlar isteğe bağlı alternatiflerdir.
    private void addPublishedQualityVariants(ArrayList<Channel> list) {
        // 30.12.2026 FFprobe denetiminde 403/401/404 dönen sabit alternatifler kaldırıldı.
        // Zaman aşımı olan kaynaklar geçici olabileceği için otomatik silinmedi.
        // Sabit kalite adresleri yalnızca topluluk M3U listelerinde yayımlanan varyantlar bulunduğunda eklenir.
        addVariant(list, "TRT Haber", "360p", "https://tv-trthaber.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Haber", "720p", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Haber", "480p", "https://tv-trthaber.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Haber", "1080p", "https://tv-trthaber.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "Habertürk", "Alternatif", "https://tv.ensonhaber.com/haberturk/haberturk.m3u8");
        addVariant(list, "TRT Müzik", "360p", "https://tv-trtmuzik.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Müzik", "720p", "https://tv-trtmuzik.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Türk", "360p", "https://tv-trtturk.medya.trt.com.tr/master_360.m3u8");

        addVariant(list, "Halk TV SD", "720p", "https://halktv-live.daioncdn.net/halktv/halktv_720p.m3u8");
        addVariant(list, "A Haber", "720p", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/ahaber/ahaber_720p.m3u8");
        addVariant(list, "Kanal D", "720p", "https://demiroren.daioncdn.net/kanald/kanald_720p.m3u8?app=kanald_web&ce=3");





        addVariant(list, "Bloomberg HT", "720p", "https://ciner.daioncdn.net/bloomberght/bloomberght_720p.m3u8");

        addVariant(list, "Bengü Türk", "720p", "https://tv.ensonhaber.com/benguturk/benguturk_720p.m3u8");
        
        // 31.12.2026 toplu M3U denetimi: TV100 master içinden FFprobe ile doğrulanan sabit kalite seçenekleri.
        addVariant(list, "TV100", "360p", "https://tv.ensonhaber.com/tv100/tv100_360p.m3u8");
        addVariant(list, "TV100", "720p", "https://tv.ensonhaber.com/tv100/tv100_720p.m3u8");
        addVariant(list, "TV100", "1080p", "https://tv.ensonhaber.com/tv100/tv100_1080p.m3u8");

        addVariant(list, "24 TV", "480p", "https://kanal24-live.lg.mncdn.com/kanal24_turkmedya/live_480p1250000kbps/index.m3u8");

        addVariant(list, "360", "480p", "https://360tv-live.lg.mncdn.com/tv360_turkmedya/live_480p1250000kbps/index.m3u8");
        
        // EKOTÜRK resmi master akışından 30.12.2026 tarihinde FFprobe ile doğrulanan düşük bant genişliği varyantları.
        addVariant(list, "Ekotürk", "320p · düşük veri", "https://cdn.ekoturk.net/hls/320p.m3u8");
        addVariant(list, "Ekotürk", "240p · çok düşük veri", "https://cdn.ekoturk.net/hls/240p.m3u8");
    }

    // Resmî kanalların herkese açık YouTube canlı sekmeleri ikinci kaynak olarak sunulur.
    // Bunlar HLS değildir; seçildiğinde YouTube uygulaması veya uyumlu tarayıcı açılır.
    private void addOfficialYouTubeAlternatives(ArrayList<Channel> list) {
        // Yayıncıların resmî YouTube canlı sayfaları alternatif kaynak olarak saklanır.
        // CNN Türk ve Koza TV'nin mevcut M3U/HLS adresleri ana yayın olarak korunur.
        addYouTubeVariant(list, "CNN Türk", "https://www.youtube.com/@cnnturk/live");
        addYouTubeVariant(list, "Koza TV SD", "https://www.youtube.com/@KozaTv/live");
        addYouTubeVariant(list, "Sözcü TV", "https://www.youtube.com/@Sozcutelevizyonu/live");
        boolean hasSozcu = false;
        for (Channel channel : list) {
            String key = normalizeChannelName(channel.name);
            if (key.equals("kozatv")) channel.group = "Haber";
            if (key.equals("sozcutelevizyonu") || key.equals("sozcutv")) hasSozcu = true;
        }
        // Sözcü TV için M3U/HLS kaydı yoksa resmî YouTube sayfası son seçenek olarak eklenir.
        if (!hasSozcu) list.add(new Channel("Sözcü TV",
            "https://www.youtube.com/@Sozcutelevizyonu/live", "Haber", ""));
        addYouTubeVariant(list, "TRT Haber", "https://www.youtube.com/channel/UCBgTP2LOFVPmq15W-RH-WXA/live");
        addYouTubeVariant(list, "NTV", "https://www.youtube.com/channel/UC9TDTjbOjFB9jADmPhSAPsw/live");
        addYouTubeVariant(list, "A Haber", "https://www.youtube.com/channel/UCKQhfw-lzz0uKnE1fY1PsAA/live");
        addYouTubeVariant(list, "Habertürk", "https://www.youtube.com/channel/UCn6dNfiRE_Xunu7iMyvD7AA/live");
        addYouTubeVariant(list, "Halk TV", "https://www.youtube.com/@Halktvkanali/live");
        addYouTubeVariant(list, "Haber Global", "https://www.youtube.com/@haberglobal/live");
        addYouTubeVariant(list, "Bloomberg HT", "https://www.youtube.com/@bloomberght/live");
        addYouTubeVariant(list, "TV100", "https://www.youtube.com/@tv100/live");
        addYouTubeVariant(list, "TV Net", "https://www.youtube.com/@TVNET/live");
        // NOW resmi hesabı; mevcut HLS ana yayın olarak kalır, YouTube yalnızca alternatif olur.
        addYouTubeVariant(list, "NOW", "https://www.youtube.com/@nowtvturkiye/live");
        setKudusTvSources(list);
    }

    private void setYouTubePrimary(ArrayList<Channel> list, String displayName, String youtubeUrl) {
        String key = normalizeChannelName(displayName);
        for (Channel channel : list) {
            if (!key.equals(normalizeChannelName(channel.name))) continue;
            // Mevcut yayıncı/CDN bağlantısını kaybetme; YouTube ana kaynak, HLS ise yedek kalsın.
            if (channel.url != null && !channel.url.equals(youtubeUrl)
                    && isTrustedStreamHost(channel.url)) {
                boolean duplicate = false;
                for (StreamVariant v : channel.variants) if (channel.url.equals(v.url)) duplicate = true;
                if (!duplicate) channel.variants.add(new StreamVariant("HLS yedek", channel.url));
            }
            channel.name = displayName;
            channel.url = youtubeUrl;
            channel.group = "Haber";
            return;
        }
        list.add(new Channel(displayName, youtubeUrl, "Haber", ""));
    }

    private void addYouTubeVariant(ArrayList<Channel> list, String channelName, String url) {
        String key = normalizeChannelName(channelName);
        for (Channel channel : list) {
            if (normalizeChannelName(channel.name).equals(key)) {
                boolean duplicate = false;
                for (StreamVariant variant : channel.variants) {
                    if (variant.url.equals(url)) { duplicate = true; break; }
                }
                if (!duplicate) channel.variants.add(new StreamVariant("YouTube", url, true));
                return;
            }
        }
    }

    // Kudüs TV'nin iki çalışmayan HLS kaynağı yerine resmî canlı sayfası kullanılır.
    // YouTube hesabı yalnızca yedek seçenek olarak tutulur.
    private void setKudusTvSources(ArrayList<Channel> list) {
        String key = normalizeChannelName("Kudüs TV");
        for (Channel channel : list) {
            if (!normalizeChannelName(channel.name).equals(key)) continue;
            channel.url = "https://www.kudustv.com.tr/canli-yayin";
            channel.variants.clear();
            channel.variants.add(new StreamVariant("Resmî YouTube yedek hesabı",
                "https://www.youtube.com/@kudustvmedya/live", true));
            channel.group = "Dini";
            return;
        }
        Channel channel = new Channel("Kudüs TV",
            "https://www.kudustv.com.tr/canli-yayin", "Dini", "");
        channel.variants.add(new StreamVariant("Resmî YouTube yedek hesabı",
            "https://www.youtube.com/@kudustvmedya/live", true));
        list.add(channel);
    }

    private void addVariant(ArrayList<Channel> list, String channelName, String label, String url) {
        String key = normalizeChannelName(channelName);
        for (Channel channel : list) {
            if (normalizeChannelName(channel.name).equals(key) && isTrustedStreamHost(url)) {
                boolean duplicate = channel.url.equals(url);
                for (StreamVariant v : channel.variants) if (v.url.equals(url)) duplicate = true;
                if (!duplicate) {
                    String resolvedLabel = label;
                    Matcher quality = Pattern.compile("(?:_|/)(360|480|576|720|1080|1440|2160)(?:p)?[./?]", Pattern.CASE_INSENSITIVE).matcher(url);
                    if (quality.find()) resolvedLabel = quality.group(1) + "p";
                    channel.variants.add(new StreamVariant(resolvedLabel, url));
                }
                return;
            }
        }
    }

    private void addChannelIfMissing(ArrayList<Channel> list, String name, String url, String group) {
        if (name == null || url == null || !url.startsWith("https://") || !isTrustedStreamHost(url)) return;
        String key = normalizeChannelName(name);
        for (Channel channel : list) {
            if (key.equals(normalizeChannelName(channel.name))) {
                if (channel.logo == null || channel.logo.isEmpty()) channel.logo = channelLogoForName(name);
                addVariant(list, name, "Umay alternatif", url);
                return;
            }
        }
        list.add(new Channel(name, url, group, channelLogoForName(name)));
    }

    // Umay APK's checked Turkish list and its public backup URL map.
    // Only HTTPS streams on the app's existing trusted publisher/CDN allowlist are admitted.
    private void addUmayPublicChannels(ArrayList<Channel> list) {
        // Eksik ulusal kanallar: birden fazla güncel açık M3U kaynağında tekrarlanan, HTTPS yayıncı/CDN akışları.
        // Bu adresler kaynak düzeyinde adaydır; gerçek oynatma uygulama cihazında ayrıca test edilmelidir.
        addChannelIfMissing(list, "NOW", "https://uycyyuuzyh.turknet.ercdn.net/nphindgytw/nowtv/nowtv.m3u8", "Ulusal");
        addChannelIfMissing(list, "TV 8", "https://tv8.daioncdn.net/tv8/tv8.m3u8?app=7ddc255a-ef47-4e81-ab14-c0e5f2949788", "Ulusal");
        addChannelIfMissing(list, "Kanal 7", "https://kanal7-live.daioncdn.net/kanal7/kanal7.m3u8", "Ulusal");
        addChannelIfMissing(list, "Teve2", "https://live.duhnet.tv/S2/HLS_LIVE/teve2np/track_4_1000/playlist.m3u8", "Ulusal");
        addChannelIfMissing(list, "A2 TV", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/a2tv/a2tv.m3u8", "Ulusal");
        addChannelIfMissing(list, "TV 8.5", "https://tv8.daioncdn.net/tv8bucuk/tv8bucuk_1080p.m3u8?app=tv8bucuk_web&ce=3", "Ulusal");
        addChannelIfMissing(list, "TRT 1", "https://tv-trt1.medya.trt.com.tr/master_720.m3u8", "Ulusal");
        addChannelIfMissing(list, "TRT 2", "https://tv-trt2.medya.trt.com.tr/master_720.m3u8", "Kültür ve Sanat");
        addChannelIfMissing(list, "TRT Spor", "https://tv-trtspor1.medya.trt.com.tr/master_720.m3u8", "Spor");
        addChannelIfMissing(list, "TRT Spor Yıldız", "https://tv-trtspor2.medya.trt.com.tr/master_720.m3u8", "Spor");
        // İlave eksik ulusal, haber, spor ve çocuk kanalları; yayın adaylarıdır, cihazda oynatma testi gerekir.
        addChannelIfMissing(list, "TJK TV", "https://tjktv-live.tjk.org/tjktv.m3u8", "Spor");
        addChannelIfMissing(list, "TJK TV 2", "https://tjktv-live.tjk.org/tjktv2/tjktv2.m3u8", "Spor");
        addChannelIfMissing(list, "Minika GO", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago/minikago.m3u8", "Çizgi Film");
        addChannelIfMissing(list, "Show Türk", "https://mn-nl.mncdn.com/blutv_showturk2/live.m3u8", "Ulusal");
        addChannelIfMissing(list, "TRT EBA Lise", "https://tv-e-okul02.medya.trt.com.tr/master.m3u8", "Eğitim ve Kamu");


        addChannelIfMissing(list, "BRTV", "https://live.artidijitalmedya.com/artidijital_brtv/brtv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Deniz Postası TV", "https://live.artidijitalmedya.com/artidijital_denizpostasi/denizpostasi/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "ERTV", "https://live.artidijitalmedya.com/artidijital_ertv_new/ertv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Haber61 TV", "https://cdn-haber61tv.yayin.com.tr/haber61tv/smil:haber61tv.smil/index.m3u8", "Haber");
        addChannelIfMissing(list, "Hunat TV", "https://live.artidijitalmedya.com/artidijital_hunattv/hunattv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kanal 15", "https://live.artidijitalmedya.com/artidijital_kanal15/kanal15/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kanal 26", "https://live.artidijitalmedya.com/artidijital_kanal26/kanal26/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kanal 58", "https://live.artidijitalmedya.com/artidijital_kanal58/kanal58/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kanal Fırat", "https://live.artidijitalmedya.com/artidijital_kanalfirat/kanalfirat/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kanal V", "https://live.artidijitalmedya.com/artidijital_kanalv/kanalv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kay TV", "https://live.artidijitalmedya.com/artidijital_kaytv/kaytv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Kent Türk", "https://live.artidijitalmedya.com/artidijital_kentturktv/kentturktv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Mavi Karadeniz TV", "https://live.artidijitalmedya.com/artidijital_mavikaradeniz/mavikaradeniz/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Mercan TV", "https://live.artidijitalmedya.com/artidijital_mercantv/mercantv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "Olay Türk TV", "https://live.artidijitalmedya.com/artidijital_olayturk/olayturk/playlist.m3u8", "Haber");
        addChannelIfMissing(list, "Sun RTV", "https://live.artidijitalmedya.com/artidijital_sunrtv/sunrtv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "TRT Belgesel", "https://tv-trtbelgesel.medya.trt.com.tr/master.m3u8", "Belgesel");
        addVariant(list, "TRT Belgesel", "TRT DAI yedek", "https://tv-trtbelgesel-dai.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Belgesel", "TRT 720p yedek", "https://tv-trtbelgesel.medya.trt.com.tr/master_720.m3u8");
        addChannelIfMissing(list, "Ton TV", "https://live.artidijitalmedya.com/artidijital_tontv/tontv/playlist.m3u8", "Yerel");
        addChannelIfMissing(list, "TRT Arabi", "https://tv-trtarabi.medya.trt.com.tr/master.m3u8", "Kültür ve Sanat");
        addChannelIfMissing(list, "TRT Diyanet Çocuk", "https://tv-trtdiyanetcocuk.medya.trt.com.tr/master.m3u8", "Çizgi Film");
        addChannelIfMissing(list, "TRT Kurdî", "https://tv-trtkurdi.medya.trt.com.tr/master.m3u8", "Kültür ve Sanat");
        addChannelIfMissing(list, "TV 41", "https://live.artidijitalmedya.com/artidijital_tv41/tv41/playlist.m3u8", "Yerel");

        addVariant(list, "4U TV", "Umay alternatif", "https://hls.4utv.live/hls/stream.m3u8");
        addVariant(list, "A Haber", "Umay alternatif", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/ahaber/ahaber.m3u8");
        addVariant(list, "Aksu TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_aksutv/aksutv/playlist.m3u8");
        addVariant(list, "Anadolu Net TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_anadolunet/anadolunet/playlist.m3u8");
        addVariant(list, "AS TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_astv/astv/playlist.m3u8");
        addVariant(list, "ATV", "Umay alternatif", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_720p.m3u8");
        addVariant(list, "ATV Alanya", "Umay alternatif", "https://cdn-alanyatv.yayin.com.tr/alanyatv/alanyatv/playlist.m3u8");
        addVariant(list, "Bengü Türk", "Umay alternatif", "https://tv.ensonhaber.com/benguturk/benguturk.m3u8");
        addVariant(list, "Bi Kanal", "Umay alternatif", "https://bikanal-live.ercdn.net/bikanal/bikanal.m3u8");
        addVariant(list, "Çiftçi TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_ciftcitv/ciftcitv/playlist.m3u8");
        addVariant(list, "CNBC-E", "Umay alternatif", "https://hnpsechtsc.turknet.ercdn.net/xpnvudnlsv/cnbc-e/cnbc-e.m3u8");
        addVariant(list, "Diyar TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_diyartv/diyartv/playlist.m3u8");
        addVariant(list, "Dost TV", "Umay alternatif", "https://dost.stream.emsal.im/tv/live.m3u8");
        addVariant(list, "Dream Türk", "Umay alternatif", "https://live.duhnet.tv/S2/HLS_LIVE/dreamturknp/playlist.m3u8");
        addVariant(list, "Edessa TV", "Umay alternatif", "https://canli.edessatv.com/hls/stream.m3u8");
        addVariant(list, "Ekotürk", "Umay alternatif", "https://cdn.ekoturk.net/hls/master.m3u8");
        addVariant(list, "ES TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_estv/estv/playlist.m3u8");
        addVariant(list, "ETV Kayseri", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_etv/etv/playlist.m3u8");
        addVariant(list, "Euro D", "Umay alternatif", "https://live.duhnet.tv/S2/HLS_LIVE/eurodnp/playlist.m3u8");
        addVariant(list, "Grand Cinema", "Umay alternatif", "https://gcinemahls.wns.live/hls/stream.m3u8");
        addVariant(list, "Haber Global", "Umay alternatif", "https://tv.ensonhaber.com/haberglobal/haberglobal.m3u8");
        addVariant(list, "Habertürk", "Umay alternatif", "https://tv.ensonhaber.com/haberturk/haberturk.m3u8");
        addVariant(list, "Halk TV", "Umay alternatif", "https://halktv-live.daioncdn.net/halktv/halktv.m3u8");
        addVariant(list, "HTSpor TV", "Umay alternatif", "https://ciner.daioncdn.net/ht-spor/ht-spor.m3u8?app=web");
        addVariant(list, "İlke TV", "Umay alternatif", "https://stream.ilketv.com.tr/hls/ilkecanli.m3u8");
        addVariant(list, "Kanal 12", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_kanal12/kanal12/playlist.m3u8");
        addVariant(list, "Kanal 23", "Umay alternatif", "https://cdn-kanal23.yayin.com.tr/kanal23/index.m3u8");
        addVariant(list, "Kanal D", "Umay alternatif", "https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3");
        addVariant(list, "Kocaeli TV", "Umay alternatif", "https://edge.taksimbilisim.com/kocaelitv/bant1/playlist.m3u8");
        addVariant(list, "Konya Olay TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_konyaolaytv/konyaolaytv/playlist.m3u8");
        addVariant(list, "Minika Çocuk", "Umay alternatif", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/minikago_cocuk/minikago_cocuk.m3u8");
        addVariant(list, "NTV", "Umay alternatif", "https://dogus.daioncdn.net/ntv/ntv.m3u8?app=ntv_web");
        addVariant(list, "NTV", "Umay alternatif", "https://dogus.daioncdn.net/ntv/ntv.m3u8");
        addVariant(list, "Pati TV", "Umay alternatif", "https://patitv.radyotelekomtv.com:3958/live/patitvlive.m3u8");
        addVariant(list, "Power Dance", "Umay alternatif", "https://livetv.powerapp.com.tr/dance/dance.smil/playlist.m3u8");
        addVariant(list, "Power Love", "Umay alternatif", "https://livetv.powerapp.com.tr/plove/love.smil/playlist.m3u8");
        addVariant(list, "PowerTurk Akustik", "Umay alternatif", "https://livetv.powerapp.com.tr/pturkakustik/akustik.smil/playlist.m3u8");
        addVariant(list, "PowerTurk Slow", "Umay alternatif", "https://livetv.powerapp.com.tr/pturkslow/slow.smil/playlist.m3u8");
        addVariant(list, "PowerTurk Taptaze", "Umay alternatif", "https://livetv.powerapp.com.tr/pturktaptaze/taptaze.smil/playlist.m3u8");
        addVariant(list, "PowerTurk TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_powerturktv/powerturktv/playlist.m3u8");
        addVariant(list, "Power TV", "Umay alternatif", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlist.m3u8");
        addVariant(list, "Power TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_powertv/powertv/playlist.m3u8");
        addVariant(list, "Sat 7 Türk", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_sat7turk/sat7turk/playlist.m3u8");
        addVariant(list, "Sercem TV", "Umay alternatif", "https://canli.sercemtv.com.tr/hls/0/stream.m3u8");
        addVariant(list, "Show TV", "Umay alternatif", "https://ciner.daioncdn.net/showtv/showtv.m3u8?ce=3&app=4bc856ef-4c68-4a94-bc87-37dfaaa66558");
        addVariant(list, "Star TV", "Umay alternatif", "https://dogus.daioncdn.net/startv/startv_720p.m3u8?app=a20ac41e-bdc3-4aa1-934d-26b484480ac9&ce=3&sid=8l4w3lst4co5");
        addVariant(list, "Star TV", "Umay alternatif", "https://dogus.daioncdn.net/startv/startv_720p.m3u8?ce=3&app=a20ac41e-bdc3-4aa1-934d-26b484480ac9");
        addVariant(list, "TBMM TV", "Umay alternatif", "https://meclistv-live.ercdn.net/meclistv/meclistv.m3u8");
        addVariant(list, "Tempo TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_tempotv/tempotv/playlist.m3u8");
        addVariant(list, "Teve2", "Umay alternatif", "https://live.duhnet.tv/S2/HLS_LIVE/teve2np/track_4_1000/playlist.m3u8");
        addVariant(list, "TGRT Haber", "Umay alternatif", "https://canli.tgrthaber.com/tgrt.m3u8");
        addVariant(list, "Tivi 6", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_tivi6/tivi6/playlist.m3u8");
        addVariant(list, "TRT Avaz", "Umay alternatif", "https://tv-trtavaz.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Çocuk", "Umay alternatif", "https://tv-trtcocuk.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Genç", "Umay alternatif", "https://tv-trtgenc.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Haber", "Umay alternatif", "https://tv-trthaber.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Müzik", "Umay alternatif", "https://tv-trtmuzik.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT Türk", "Umay alternatif", "https://tv-trtturk.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TRT World", "Umay alternatif", "https://tv-trtworld.medya.trt.com.tr/master.m3u8");
        addVariant(list, "Urfa Natik TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_urfanatiktv/urfanatiktv/playlist.m3u8");
        addVariant(list, "Van 65 TV", "Umay alternatif", "https://live.artidijitalmedya.com/artidijital_van65/van65/playlist.m3u8");
        addVariant(list, "Vav TV", "Umay alternatif", "https://playlist.fasttvcdn.com/pl/rfrk9821hdy9dayo8wfyha/kltr-sanat-tv/playlist.m3u8");
        addVariant(list, "YOL TV", "Umay alternatif", "https://live.yoltv.com/hls/stream.m3u8");

        addVariant(list, "TRT Haber", "Yedek yayın", "https://tv-trthaber.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Haber", "Yedek yayın", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Haber", "Yedek yayın", "https://tv-trthaber.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Haber", "Yedek yayın", "https://tv-trthaber.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Avaz", "Yedek yayın", "https://tv-trtavaz.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Avaz", "Yedek yayın", "https://tv-trtavaz.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Avaz", "Yedek yayın", "https://tv-trtavaz.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Avaz", "Yedek yayın", "https://tv-trtavaz.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "Power TV", "Yedek yayın", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlist_480.m3u8");
        addVariant(list, "Power TV", "Yedek yayın", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlist_360.m3u8");
        addVariant(list, "Power TV", "Yedek yayın", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlist_1080.m3u8");
        addVariant(list, "Power TV", "Yedek yayın", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlist_720.m3u8");
        addVariant(list, "TRT EBA Ortaokul", "Yedek yayın", "https://tv-e-okul01.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Genç", "Yedek yayın", "https://tv-trtgenc.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Genç", "Yedek yayın", "https://tv-trtgenc.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Genç", "Yedek yayın", "https://tv-trtgenc.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Genç", "Yedek yayın", "https://tv-trtgenc.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Kurdî", "Yedek yayın", "https://tv-trtkurdi.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Kurdî", "Yedek yayın", "https://tv-trtkurdi.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Kurdî", "Yedek yayın", "https://tv-trtkurdi.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Kurdî", "Yedek yayın", "https://tv-trtkurdi.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Müzik", "Yedek yayın", "https://tv-trtmuzik.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Müzik", "Yedek yayın", "https://tv-trtmuzik.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Müzik", "Yedek yayın", "https://tv-trtmuzik.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Müzik", "Yedek yayın", "https://tv-trtmuzik.medya.trt.com.tr/master_360.m3u8");
        addVariant(list, "TRT Türk", "Yedek yayın", "https://tv-trtturk.medya.trt.com.tr/master_1080.m3u8");
        addVariant(list, "TRT Türk", "Yedek yayın", "https://tv-trtturk.medya.trt.com.tr/master_720.m3u8");
        addVariant(list, "TRT Türk", "Yedek yayın", "https://tv-trtturk.medya.trt.com.tr/master_480.m3u8");
        addVariant(list, "TRT Türk", "Yedek yayın", "https://tv-trtturk.medya.trt.com.tr/master_360.m3u8");

        // FFprobe zaman aşımına uğrayan 22 adres: silinmez, ana kaynakların arkasında
        // aynı kanalın son sıra deneme alternatifi olarak tutulur.
        addVariant(list, "A Para", "Son sıra test alternatifi", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/apara/apara.m3u8");
        addVariant(list, "TV8", "Son sıra test alternatifi", "https://tv8.daioncdn.net/tv8/tv8.m3u8?app=7ddc255a-ef47-4e81-ab14-c0e5f2949788&ce=3");
        addVariant(list, "Kanal 7", "Son sıra test alternatifi", "https://kanal7-live.daioncdn.net/kanal7/kanal7.m3u8");
        addVariant(list, "NOW", "Son sıra test alternatifi", "https://uycyyuuzyh.turknet.ercdn.net/nphindgytw/nowtv/nowtv.m3u8");
        addVariant(list, "TJK TV", "Son sıra test alternatifi", "https://tjktv-live.tjk.org/tjktv.m3u8");
        addVariant(list, "A2TV", "Son sıra test alternatifi", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/a2tv/a2tv.m3u8");
        addVariant(list, "Show Turk", "Son sıra test alternatifi", "https://rmtftbjlne.turknet.ercdn.net/bpeytmnqyp/showturk/showturk.m3u8");
        addVariant(list, "Teve2", "Son sıra test alternatifi", "https://ackaxsqacw.turknet.ercdn.net/ozfkfbbjba/teve2/teve2.m3u8");
        addVariant(list, "TRT EBA Lise", "Son sıra test alternatifi", "https://tv-e-okul02.medya.trt.com.tr/master.m3u8");
        addVariant(list, "TV8,5", "Son sıra test alternatifi", "https://tv8.daioncdn.net/tv8bucuk/tv8bucuk_1080p.m3u8?app=tv8bucuk_web&ce=3");
        addVariant(list, "TV8", "Son sıra test alternatifi", "https://tv8.daioncdn.net/tv8/tv8_1080p.m3u8?&sid=79924vxc2fp5&app=7ddc255a-ef47-4e81-ab14-c0e5f2949788&ce=3");
        addVariant(list, "TV8.5", "Son sıra test alternatifi", "https://tv8.daioncdn.net/tv8bucuk/tv8bucuk_1080p.m3u8?&sid=79928ef2mqp9&app=bf58ab52-4865-4c81-b223-26b41009801e&ce=3");
        addVariant(list, "TRT 1", "Son sıra test alternatifi", "https://trt.daioncdn.net/trt-1/master.m3u8?app=web");
        addVariant(list, "TRT SPOR", "Son sıra test alternatifi", "https://trt.daioncdn.net/trtspor/master_1080p.m3u8?&sid=7990pkt0m3yd&app=71ff325a-50b6-48f4-8a67-3daa89386c24&ce=2");
        addVariant(list, "TRT SPOR YILDIZ", "Son sıra test alternatifi", "https://trt.daioncdn.net/trtspor-yildiz/master_1080p.m3u8?platform=trtspor&sid=7i9gjvz1c1wm&app=6d14425d-4281-477b-8b74-49c40e4aa8b8&ce=2");
        addVariant(list, "A SPOR", "Son sıra test alternatifi", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/aspor/aspor.m3u8");
        addVariant(list, "KANAL 7", "Son sıra test alternatifi", "https://kanal7.daioncdn.net/kanal7/kanal7_1080p.m3u8?&sid=798fsk97cfv5&app=f99587ad-1637-494d-8255-da35b09d17a1&ce=3");
        addVariant(list, "NOW TV", "Son sıra test alternatifi", "https://uycyyuuzyh.turknet.ercdn.net/nphindgytw/nowtv/nowtv.m3u8");
        addVariant(list, "Kanal D", "Son sıra test alternatifi", "https://ackaxsqacw.turknet.ercdn.net/ozfkfbbjba/kanald/kanald.m3u8");
        addVariant(list, "Show TV", "Son sıra test alternatifi", "https://rmtftbjlne.turknet.ercdn.net/bpeytmnqyp/showtv/showtv.m3u8");
        addVariant(list, "TRT Spor Yıldız", "Son sıra test alternatifi", "https://trt.daioncdn.net/trtspor-yildiz/master.m3u8?app=web&platform=trtspor");
        addVariant(list, "TRT EBA Lise", "Son sıra test alternatifi", "https://tv-e-okul02.medya.trt.com.tr/master_720.m3u8");
    }

    private void addGunesChannel(ArrayList<Channel> list, String name, String url, String group) {
        if (name == null || url == null || !url.startsWith("https://") || !isTrustedStreamHost(url)) return;
        String key = normalizeChannelName(name);
        for (Channel channel : list) {
            if (key.equals(normalizeChannelName(channel.name))) {
                addVariant(list, name, "Güneş TV alternatifi", url);
                return;
            }
        }
        list.add(new Channel(name, url, group, ""));
    }

    // Public HTTPS entries from the channel manifest referenced by Güneş TV.
    // Only its primary public URL field is imported; private portal/MAC URLs in "urls" are excluded.
    private void addGunesPublicChannels(ArrayList<Channel> list) {
        addGunesChannel(list, "KANAL D", "https://demiroren.daioncdn.net/kanald/kanald.m3u8?app=kanald_web&ce=3", "Ulusal");
        addGunesChannel(list, "ATV", "https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_1080p.m3u8", "Ulusal");
        addGunesChannel(list, "STAR TV", "https://dogus.daioncdn.net/startv/startv_720p.m3u8?&sid=7982pzka0gvp&app=a20ac41e-bdc3-4aa1-934d-26b484480ac9&ce=3", "Ulusal");
        addGunesChannel(list, "HALK TV", "https://halktv.daioncdn.net/halktv/halktv_1080p.m3u8?sid=798fhlczp48c&app=c86957d3-74a7-44da-9ad2-dc358c769609&ce=3", "Haber");
        addGunesChannel(list, "TRT EBA", "https://tv-e-okul01.medya.trt.com.tr/master_720.m3u8", "Ulusal");
        addGunesChannel(list, "TRT HABER", "https://tv-trthaber.medya.trt.com.tr/master_720.m3u8", "Haber");
        addGunesChannel(list, "TRT MÜZİK", "https://tv-trtmuzik.medya.trt.com.tr/master_720.m3u8", "Müzik");
        addGunesChannel(list, "TRT TÜRK", "https://tv-trtturk.medya.trt.com.tr/master_720.m3u8", "Ulusal");
        addGunesChannel(list, "TRT ÇOCUK", "https://tv-trtcocuk.medya.trt.com.tr/master_720.m3u8", "Çocuk");
        addGunesChannel(list, "EKOL TV", "https://ekoltv-live.ercdn.net/ekoltv/ekoltv_1080p.m3u8", "Ulusal");
        addGunesChannel(list, "HABERTÜRK", "https://ciner.daioncdn.net/haberturktv/haberturktv_1080p.m3u8?sid=798fdlc3d64d&app=c98ab0b0-50cc-495b-bb37-778e91f5ff5b&ce=3", "Haber");
        addGunesChannel(list, "MAVİ KARADENİZ", "https://live.artidijitalmedya.com/artidijital_mavikaradeniz/mavikaradeniz/playlist.m3u8", "Ulusal");
        addGunesChannel(list, "NTV", "https://dogus.daioncdn.net/ntv/ntv.m3u8?app=7c4bb802-0c41-409e-8cd2-799984995694", "Haber");
        addGunesChannel(list, "POWER LOVE", "https://listen.powerapp.com.tr/plove/love.smil/playlist.m3u8", "Müzik");
        addGunesChannel(list, "POWER DANCE", "https://listen.powerapp.com.tr/dance/dance.smil/playlist.m3u8", "Müzik");
        addGunesChannel(list, "POWER HİTS", "https://livetv.powerapp.com.tr/powerTV/powerhd.smil/playlists.m3u8", "Müzik");
        addGunesChannel(list, "POWERTÜRK AKUSTİK", "https://listen.powerapp.com.tr/pturkakustik/akustik.smil/playlist.m3u8", "Müzik");
        addGunesChannel(list, "POWERTÜRK SLOW", "https://listen.powerapp.com.tr/pturkslow/slow.smil/playlist.m3u8", "Müzik");
        addGunesChannel(list, "POWERTÜRK", "https://livetv.powerapp.com.tr/powerturkTV/powerturkhd.smil/playlists.m3u8", "Müzik");
        addGunesChannel(list, "POWERTÜRK TAPTAZE", "https://listen.powerapp.com.tr/pturktaptaze/taptaze.smil/playlist.m3u8", "Müzik");
        addGunesChannel(list, "TEVE 2", "https://demiroren.daioncdn.net/teve2/teve2_1080p.m3u8?&sid=79g13gdxxsc7&app=6aab838a-437e-4a1b-bbd0-e30f79cdbbbd&ce=3", "Ulusal");
        addGunesChannel(list, "HT SPOR", "https://ciner-live.ercdn.net/htspor/htspor.m3u8", "Spor");
        addGunesChannel(list, "TRT GENÇ", "https://tv-trtgenc.medya.trt.com.tr/master.m3u8", "Ulusal");
        addGunesChannel(list, "TYT TÜRK", "https://tytturk-live.ercdn.net/tytturk/tytturk.m3u8", "Haber");
        addGunesChannel(list, "CNBC-e", "https://hnpsechtsc.turknet.ercdn.net/xpnvudnlsv/cnbc-e/cnbc-e.m3u8", "Haber");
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
                    int comma = line.indexOf(',');
                    name = comma >= 0 ? line.substring(comma + 1).trim() : "Kanal";
                    group = attribute(line, "group-title");
                    logo = attribute(line, "tvg-logo");
                } else if (!line.isEmpty() && !line.startsWith("#")) {
                    try {
                        String stream = URI.create(REMOTE_SOURCE_URL).resolve(line).toString();
                        String channelKey = normalizeChannelName(name);
                        if (!isExcludedChannelName(name) && !channelKey.equals("lifetv") && !channelKey.equals("meltemtv")
                                && stream.startsWith("https://") && isTrustedStreamHost(stream)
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
        // Playlist taramasında erişilebilirliği doğrulanan iki belirli akışa dar kapsamlı izin.
        if ("http://85.117.61.84/cnnturk/index.m3u8".equalsIgnoreCase(address)) return true;
        try {
            String host = new URL(address).getHost().toLowerCase(Locale.US);
            String[] allowed = {
                "medya.trt.com.tr", "daioncdn.net", "ercdn.net", "mncdn.com",
                "yayin.com.tr", "tgrthaber.com", "duhnet.tv", "powerapp.com.tr",
                "cine1.com.tr", "tjk.org", "taksimbilisim.com", "artidijitalmedya.com",
                "ensonhaber.com", "tv42.com.tr", "yoltv.com", "ekoturk.net",
                "bikanal.com", "edessatv.com", "castpin.com", "rocketcdn.com",
                "radyotelekomtv.com", "radyotelekom.com", "ilketv.com.tr", "spacetoongo.com", "4utv.live", "al-zahratv.com", "emsal.im", "sercemtv.com.tr", "fasttvcdn.com", "wns.live", "cgtn.com", "haber100.com", "tvcdn.net"
            };
            for (String suffix : allowed) if (host.equals(suffix) || host.endsWith("." + suffix)) return true;
        } catch (Exception ignored) { }
        return false;
    }

    private static String normalizeChannelName(String name) {
        if (name == null) return "";
        String value = name.toLowerCase(Locale.forLanguageTag("tr-TR"))
            .replace('ı','i').replace('ğ','g').replace('ü','u')
            .replace('ş','s').replace('ö','o').replace('ç','c')
            .replaceAll("\\s*\\([^)]*\\)", "")
            .replaceAll("\\s+(sd|hd|uhd|1080p|720p|576p|480p|360p)$", "")
            .replaceAll("[^a-z0-9]", "");
        if (value.equals("sozcutelevizyonu") || value.equals("sozcu") || value.equals("szctv")) return "sozcutv";
        if (value.equals("tv2") || value.equals("teve2") || value.equals("teve")) return "teve2";
        if (value.equals("360tv")) return "360";
        if (value.equals("mavikaradeniz")) return "mavikaradeniztv";
        if (value.equals("htspor")) return "htsportv";
        if (value.equals("nowtv") || value.equals("now")) return "now";
        if (value.equals("powerturk")) return "powerturktv";
        if (value.equals("benguturktv") || value.equals("benguturk")) return "benguturk";
        if (value.equals("haberturktv") || value.equals("haberturk")) return "haberturk";
        if (value.equals("trteba")) return "trtebaortaokul";
        if (value.equals("kanal85") || value.equals("tv85") || value.equals("tv8bucuk")) return "kanal85";
        if (value.equals("kanal8") || value.equals("tv8")) return "kanal8";
        if (value.equals("a2tv")) return "a2";
        if (value.equals("kozatvsd")) return "kozatv";
        if (value.equals("turkhabertv")) return "turkhaber";
        if (value.equals("showturk")) return "showturk";
        if (value.equals("eurod")) return "eurod";
        if (value.equals("4utv")) return "4utv";
        if (value.equals("tytturk") || value.equals("tyttv")) return "tytturk";
        if (value.equals("haber61") || value.equals("haber61tv")) return "haber61tv";
        return value;
    }

    private void repairCurrentChannel() {
        if (repairingPlayback || selectedChannel < 0 || selectedChannel >= channels.size()) return;
        final long generation = playbackGeneration;
        final int index = selectedChannel;
        final Channel current = channels.get(index);
        final StreamVariant[] youtubeFallback = new StreamVariant[1];
        // Bu kurtarma denemesinin URL geçmişi, kullanıcı yeni kanala geçtiğinde temizlenen
        // ortak kümeye bağlı olmamalı; her deneme kendi yerel kümesini kullanır.
        final Set<String> attemptedForRepair = new HashSet<>();
        if (current.url != null) attemptedForRepair.add(current.url);
        repairingPlayback = true;
        status.setText(current.name + " yayını açılamadı. Kayıtlı alternatifler deneniyor...");
        io.execute(() -> {
            String replacement = null;
            for (StreamVariant variant : current.variants) {
                if (generation != playbackGeneration) return;
                if (variant == null || variant.url == null || variant.url.isEmpty()) continue;
                if (variant.youtube) {
                    if (youtubeFallback[0] == null) youtubeFallback[0] = variant;
                    continue;
                }
                if (attemptedForRepair.add(variant.url)) {
                    replacement = variant.url;
                    break;
                }
            }
            if (replacement == null && generation == playbackGeneration) {
                try {
                    String key = normalizeChannelName(current.name);
                    for (Channel candidate : fetchRemoteCandidates()) {
                        if (generation != playbackGeneration) return;
                        if (key.equals(normalizeChannelName(candidate.name))
                                && candidate.url != null && !candidate.url.isEmpty()
                                && attemptedForRepair.add(candidate.url)) {
                            replacement = candidate.url;
                            break;
                        }
                    }
                } catch (Exception error) {
                    android.util.Log.w("CanliTV", "Alternative stream lookup failed", error);
                }
            }
            final String newUrl = replacement;
            runOnUiThread(() -> {
                // Eski kanalın gecikmiş kurtarma işlemi yeni seçilen kanala dokunamaz.
                if (generation != playbackGeneration || isFinishing() || isDestroyed()) return;
                repairingPlayback = false;
                if (player == null) return;
                if (newUrl != null && index < channels.size() && channels.get(index) == current) {
                    current.url = newUrl;
                    attemptedPlaybackUrls.add(newUrl);
                    prefs.edit().putString("link_" + normalizeChannelName(current.name), newUrl).apply();
                    status.setText(current.name + " için alternatif bulundu, tekrar deneniyor...");
                    try {
                        lastPlaybackAction = "repair-alternative:" + current.name;
                        startStreamSafely(current.name, newUrl);
                    } catch (Exception startError) {
                        lastPlaybackAction = "repair-start-failed:" + current.name;
                        android.util.Log.e("UmutTV-Playback", "Alternative stream start failed", startError);
                        status.setText(current.name + " alternatifi başlatılamadı.");
                    }
                } else if (youtubeFallback[0] != null && index == selectedChannel && channels.get(index) == current) {
                    StreamVariant fallback = youtubeFallback[0];
                    status.setText(current.name + " için HLS alternatifi bulunamadı; resmî YouTube yayını hazır.");
                    new AlertDialog.Builder(this)
                        .setTitle(current.name + " · alternatif yayın")
                        .setMessage("Doğrudan oynatılabilir başka bir M3U/HLS adresi bulunamadı. Resmî YouTube canlı yayınına geçmek ister misiniz?")
                        .setPositiveButton("Uygulama içinde aç", (dialog, which) -> {
                            if (generation != playbackGeneration) return;
                            if (!playYouTubeInApp(current.name, fallback.url)) {
                                status.setText("YouTube yayını uygulama içinde başlatılamadı.");
                            }
                        })
                        .setNegativeButton("Kapat", null)
                        .show();
                } else {
                    status.setText(current.name + " için denenmemiş başka yayın adresi bulunamadı.");
                }
            });
        });
    }

    private String attribute(String line, String key) {
        Matcher matcher = Pattern.compile(key + "=\"([^\"]*)\"",Pattern.CASE_INSENSITIVE).matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }


    private String groupForChannel(Channel channel) {
        return channel == null || channel.group == null ? "" : channel.group.trim();
    }

    // Finans yayınları Haber kategorisinde kalırken Ekonomi altında da görünür.
    private boolean isEconomyChannel(Channel channel) {
        if (channel == null || channel.name == null) return false;
        String name = normalizeChannelName(channel.name);
        return name.equals("cnbce") || name.equals("bloomberght")
            || name.equals("ekoturk") || name.equals("finansturktv")
            || name.equals("apara");
    }

    private boolean belongsToCategory(Channel channel, String category) {
        if (channel == null || category == null) return false;
        // Ulusal/Haber üyeliği yalnızca M3U group-title alanına bağlı olmamalı:
        // bazı doğru kanallar kaynak listede Genel veya başka grupta etiketlenmiş.
        if ("Ulusal".equalsIgnoreCase(category) || "Haber".equalsIgnoreCase(category)) {
            return fixedCategoryRank(category, channel.name) != Integer.MAX_VALUE;
        }
        return category.equals(groupForChannel(channel))
            || ("Ekonomi".equals(category) && isEconomyChannel(channel));
    }


    private boolean validHttpUrl(String value) {
        if (value == null) return false;
        try {
            String scheme = android.net.Uri.parse(value.trim()).getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (Exception e) { return false; }
    }

    private ArrayList<Channel> getCustomChannels() {
        ArrayList<Channel> result = new ArrayList<>();
        try {
            org.json.JSONArray array = new org.json.JSONArray(prefs.getString("custom_channels", "[]"));
            for (int i=0;i<array.length();i++) {
                org.json.JSONObject o = array.optJSONObject(i);
                if (o == null) continue;
                String name=o.optString("name","").trim(), url=o.optString("url","").trim();
                if (!name.isEmpty() && validHttpUrl(url) && !isExcludedChannelName(name))
                    result.add(new Channel(name,url,o.optString("group","Kişisel"),o.optString("logo","")));
            }
        } catch (Exception e) { android.util.Log.w("CanliTV","Custom channel read failed",e); }
        return result;
    }

    private void saveCustomChannels(ArrayList<Channel> list) {
        org.json.JSONArray array = new org.json.JSONArray();
        for (Channel c:list) {
            if (c==null || c.name==null || c.name.trim().isEmpty() || !validHttpUrl(c.url)) continue;
            org.json.JSONObject o = new org.json.JSONObject();
            try { o.put("name",c.name); o.put("url",c.url); o.put("group",c.group==null?"Kişisel":c.group); o.put("logo",c.logo==null?"":c.logo); array.put(o); }
            catch (Exception ignored) { }
        }
        prefs.edit().putString("custom_channels",array.toString()).apply();
    }

    private void applyUserChannelPreferences(ArrayList<Channel> list) {
        Set<String> hidden = prefs.getStringSet("hidden_channels", new HashSet<>());
        if (hidden != null) {
            for (int i=list.size()-1;i>=0;i--) if (hidden.contains(normalizeChannelName(list.get(i).name))) list.remove(i);
        }
        for (Channel custom:getCustomChannels()) {
            String key=normalizeChannelName(custom.name);
            boolean duplicate=false;
            for (Channel current:list) {
                if (key.equals(normalizeChannelName(current.name))) {
                    duplicate=true;
                    if (!current.url.equals(custom.url)) {
                        boolean variantExists=false;
                        for (StreamVariant v:current.variants) if (custom.url.equals(v.url)) variantExists=true;
                        if (!variantExists) current.variants.add(new StreamVariant("Kişisel alternatif",custom.url));
                    }
                    break;
                }
            }
            if (!duplicate) list.add(custom);
        }
        final Map<String,Integer> order = new HashMap<>();
        final Map<String,Integer> groupOrder = new HashMap<>();
        String[] saved=prefs.getString("channel_order","").split("\\n");
        for (int i=0;i<saved.length;i++) if (!saved[i].isEmpty()) order.put(saved[i],i);
        for (Channel c:list) {
            String group=c.group==null?"":c.group;
            if (!groupOrder.containsKey(group)) groupOrder.put(group,groupOrder.size());
        }
        // Keep category blocks contiguous and preserve their established order.
        list.sort((a,b)->{
            String ga=a.group==null?"":a.group, gb=b.group==null?"":b.group;
            int groupCompare=Integer.compare(groupOrder.getOrDefault(ga,Integer.MAX_VALUE),groupOrder.getOrDefault(gb,Integer.MAX_VALUE));
            if (groupCompare!=0) return groupCompare;
            return Integer.compare(order.getOrDefault(normalizeChannelName(a.name),Integer.MAX_VALUE),
                    order.getOrDefault(normalizeChannelName(b.name),Integer.MAX_VALUE));
        });
    }

    private void saveUserChannelOrder() {
        StringBuilder b=new StringBuilder();
        for (Channel c:channels) b.append(normalizeChannelName(c.name)).append('\n');
        prefs.edit().putString("channel_order",b.toString()).apply();
    }

    private void refreshUserChannelView() {
        renderChannels();
        if (homeScreenActive) showHomeDashboard();
    }

    private void showChannelManagementDialog() {
        String[] actions={"Kanalları sırala veya kaldır","M3U/M3U8 listesinden içe aktar","Tek kanal ekle"};
        new AlertDialog.Builder(this).setTitle("Kanal Yönetimi").setItems(actions,(d,w)->{
            if (w==0) showManagedChannelList();
            else if (w==1) showM3uImportPrompt();
            else showAddChannelPrompt();
        }).setNegativeButton("Kapat",null).show();
    }

    private void showManagedChannelList() {
        String[] names=new String[channels.size()];
        for(int i=0;i<channels.size();i++) names[i]=channels.get(i).name;
        new AlertDialog.Builder(this).setTitle("Kanal seç").setItems(names,(d,index)->{
            if(index<0||index>=channels.size()) return;
            Channel c=channels.get(index);
            String[] actions={"Yukarı taşı","Aşağı taşı","Kanallardan kaldır"};
            new AlertDialog.Builder(this).setTitle(c.name).setItems(actions,(x,action)->{
                if(action<2) {
                    int target=action==0?index-1:index+1;
                    if(target<0||target>=channels.size()) return;
                    String currentGroup=channels.get(index).group==null?"":channels.get(index).group;
                    String targetGroup=channels.get(target).group==null?"":channels.get(target).group;
                    if(!currentGroup.equals(targetGroup)) {
                        Toast.makeText(this,"Sıralama aynı kategori içinde yapılır.",Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Collections.swap(channels,index,target);
                    saveUserChannelOrder();
                    refreshUserChannelView();
                    showManagedChannelList();
                } else {
                    new AlertDialog.Builder(this).setTitle("Kanalı kaldır")
                        .setMessage(c.name+" listeden kaldırılsın mı? Yenilemede geri gelmeyecek.")
                        .setNegativeButton("Vazgeç",null).setPositiveButton("Kaldır",(q,z)->{
                            String key=normalizeChannelName(c.name);
                            Set<String> hidden=new HashSet<>(prefs.getStringSet("hidden_channels",new HashSet<>()));
                            hidden.add(key); prefs.edit().putStringSet("hidden_channels",hidden).apply();
                            ArrayList<Channel> custom=getCustomChannels();
                            for(int k=custom.size()-1;k>=0;k--) if(key.equals(normalizeChannelName(custom.get(k).name))) custom.remove(k);
                            saveCustomChannels(custom);
                            channels.remove(index);
                            if(selectedChannel==index) selectedChannel=-1; else if(selectedChannel>index) selectedChannel--;
                            saveUserChannelOrder(); refreshUserChannelView();
                        }).show();
                }
            }).setNegativeButton("Geri",(x,y)->showManagedChannelList()).show();
        }).setNegativeButton("Kapat",null).show();
    }

    private void showAddChannelPrompt() {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16),dp(6),dp(16),0);
        EditText name=new EditText(this); name.setHint("Kanal adı");
        EditText url=new EditText(this); url.setHint("HTTP/HTTPS yayın adresi"); url.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        EditText group=new EditText(this); group.setHint("Kategori (isteğe bağlı)");
        EditText logo=new EditText(this); logo.setHint("Logo URL (isteğe bağlı)");
        box.addView(name); box.addView(url); box.addView(group); box.addView(logo);
        new AlertDialog.Builder(this).setTitle("Tek kanal ekle").setView(box).setNegativeButton("İptal",null)
            .setPositiveButton("Ekle",(d,w)->{
                String n=name.getText().toString().trim(),u=url.getText().toString().trim();
                if(n.isEmpty()||!validHttpUrl(u)){Toast.makeText(this,"Kanal adı ve geçerli HTTP/HTTPS adresi gerekli.",Toast.LENGTH_LONG).show();return;}
                addCustomChannelRecord(new Channel(n,u,group.getText().toString().trim().isEmpty()?"Kişisel":group.getText().toString().trim(),logo.getText().toString().trim()));
            }).show();
    }

    private void addCustomChannelRecord(Channel channel) {
        String key=normalizeChannelName(channel.name);
        ArrayList<Channel> custom=getCustomChannels();
        for(Channel c:custom) if(key.equals(normalizeChannelName(c.name)) && channel.url.equals(c.url)) {
            Toast.makeText(this,"Bu kanal ve adres zaten kayıtlı.",Toast.LENGTH_SHORT).show(); return;
        }
        custom.add(channel); saveCustomChannels(custom);
        Set<String> hidden=new HashSet<>(prefs.getStringSet("hidden_channels",new HashSet<>()));
        hidden.remove(key); prefs.edit().putStringSet("hidden_channels",hidden).apply();
        ArrayList<Channel> merged=new ArrayList<>(channels);
        applyUserChannelPreferences(merged);
        channels.clear(); channels.addAll(merged); saveUserChannelOrder(); refreshUserChannelView();
        Toast.makeText(this,"Kanal eklendi.",Toast.LENGTH_SHORT).show();
    }

    private void showM3uImportPrompt() {
        EditText address=new EditText(this); address.setSingleLine(true); address.setHint("https://site/kanallar.m3u");
        address.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        new AlertDialog.Builder(this).setTitle("M3U/M3U8 içe aktar")
            .setMessage("Liste indirilir ve eklemeden önce önizlenir.")
            .setView(address).setNegativeButton("İptal",null).setPositiveButton("Listeyi getir",(d,w)->{
                String source=address.getText().toString().trim();
                if(!validHttpUrl(source)){Toast.makeText(this,"HTTP/HTTPS adresi girin.",Toast.LENGTH_LONG).show();return;}
                status.setText("M3U listesi okunuyor...");
                io.execute(()->{
                    try {
                        ArrayList<Channel> preview=downloadUserM3u(source);
                        runOnUiThread(()->showUserM3uPreview(preview));
                    } catch(Exception e) {
                        runOnUiThread(()->new AlertDialog.Builder(this).setTitle("Liste okunamadı")
                            .setMessage(e.getMessage()==null?"M3U listesi alınamadı.":e.getMessage()).setPositiveButton("Tamam",null).show());
                    }
                });
            }).show();
    }

    private ArrayList<Channel> downloadUserM3u(String source) throws Exception {
        ArrayList<Channel> result=new ArrayList<>();
        HttpURLConnection conn=(HttpURLConnection)new URL(source).openConnection();
        conn.setConnectTimeout(12000); conn.setReadTimeout(20000); conn.setRequestProperty("User-Agent","CanliTVIndependent/1.1");
        try {
            int code=conn.getResponseCode(); if(code<200||code>=300) throw new Exception("HTTP "+code);
            BufferedReader reader=new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"));
            try {
                String line,name="",group="Kişisel",logo=""; int size=0;
                while((line=reader.readLine())!=null) {
                    size+=line.length(); if(size>2000000) throw new Exception("M3U listesi çok büyük.");
                    line=line.trim();
                    if(line.startsWith("#EXTINF")) {
                        int comma=line.indexOf(','); name=comma>=0?line.substring(comma+1).trim():"";
                        group=attribute(line,"group-title"); if(group.isEmpty()) group="Kişisel"; logo=attribute(line,"tvg-logo");
                    } else if(!line.isEmpty()&&!line.startsWith("#")) {
                        String u=URI.create(source).resolve(line).toString();
                        if(!name.isEmpty()&&validHttpUrl(u)&&!isExcludedChannelName(name)) result.add(new Channel(name,u,group,logo));
                        name="";
                        if(result.size()>=1000) break;
                    }
                }
            } finally { reader.close(); }
        } finally { conn.disconnect(); }
        if(result.isEmpty() && source.toLowerCase(Locale.US).endsWith(".m3u8")) {
            String host=new URL(source).getHost(); result.add(new Channel(host==null?"İçe aktarılan kanal":host,source,"Kişisel",""));
        }
        if(result.isEmpty()) throw new Exception("İçe aktarılabilir kanal bulunamadı.");
        return result;
    }

    private void showUserM3uPreview(ArrayList<Channel> preview) {
        String[] labels=new String[preview.size()]; boolean[] checked=new boolean[preview.size()];
        for(int i=0;i<preview.size();i++){labels[i]=preview.get(i).name+" · "+preview.get(i).group;checked[i]=true;}
        new AlertDialog.Builder(this).setTitle("İçe aktarılacak kanalları seç")
            .setMultiChoiceItems(labels,checked,(d,which,on)->checked[which]=on)
            .setNegativeButton("İptal",null).setPositiveButton("Seçilenleri ekle",(d,w)->{
                int added=0;
                for(int i=0;i<preview.size();i++) if(checked[i]) {
                    Channel candidate=preview.get(i); String key=normalizeChannelName(candidate.name);
                    boolean duplicate=false;
                    for(Channel existing:getCustomChannels()) if(key.equals(normalizeChannelName(existing.name))&&candidate.url.equals(existing.url)) duplicate=true;
                    if(!duplicate){addCustomChannelRecord(candidate);added++;}
                }
                Toast.makeText(this,added+" kanal eklendi.",Toast.LENGTH_LONG).show();
            }).show();
    }

    private void showHomeDashboard() {
        homeScreenActive = true;
        View dashboard = buildHomeDashboard();
        setContentView(dashboard);
        applyPhoneTopSystemInset(dashboard);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
    }

    // Android 15+ edge-to-edge windows can place the app header underneath the
    // status icons. Apply the real top system inset on phones only; TV Box layout
    // and its remote-control geometry remain unchanged.
    private void applyPhoneTopSystemInset(View target) {
        if (target == null || isTelevisionDevice()) return;
        final int baseLeft = target.getPaddingLeft();
        final int baseTop = target.getPaddingTop();
        final int baseRight = target.getPaddingRight();
        final int baseBottom = target.getPaddingBottom();
        int statusBarHeight = 0;
        int statusBarResource = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (statusBarResource > 0) statusBarHeight = getResources().getDimensionPixelSize(statusBarResource);
        final int fallbackTopInset = statusBarHeight;
        target.setOnApplyWindowInsetsListener((view, insets) -> {
            int topInset = Math.max(fallbackTopInset, insets.getSystemWindowInsetTop());
            view.setPadding(baseLeft, baseTop + topInset, baseRight, baseBottom);
            return insets;
        });
        target.requestApplyInsets();
    }

    // Dokunma ve kumanda seçimi için kabartmalı yüzey + ripple efekti.
    private RippleDrawable createPressableSurface(int radius, boolean highlighted) {
        int[] colors = highlighted ? new int[]{0xFF397F8A,0xFF24596B,0xFF15394B} : new int[]{0xFF40596B,0xFF263B4E,0xFF152434};
        GradientDrawable surface = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, colors);
        surface.setCornerRadius(dp(radius));
        surface.setStroke(dp(highlighted ? 2 : 1), highlighted ? 0xFF8BEDE5 : 0x665D8295);
        GradientDrawable mask = new GradientDrawable(); mask.setColor(Color.WHITE); mask.setCornerRadius(dp(radius));
        return new RippleDrawable(ColorStateList.valueOf(0x66E8FFFF), surface, mask);
    }

    // Kategori simgeleri emoji yerine Canvas ile çizilir; çözünürlükten bağımsız nettir.
    private final class CategoryIconView extends View {
        private final String category; private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int ink = 0xFFF2FBFF;
        CategoryIconView(String category) { super(MainActivity.this); this.category=category; setContentDescription(category + " simgesi"); }
        private void line(Canvas c,float x1,float y1,float x2,float y2,float w) { paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(w); paint.setStrokeCap(Paint.Cap.ROUND); c.drawLine(x1,y1,x2,y2,paint); paint.setStyle(Paint.Style.FILL); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); float sc=Math.min(getWidth(),getHeight())/48f; canvas.save(); canvas.translate((getWidth()-48*sc)/2f,(getHeight()-48*sc)/2f); canvas.scale(sc,sc); paint.setColor(ink);
            if ("Ulusal".equals(category)) {
                paint.setColor(0xFFE5394B); canvas.drawRoundRect(5,11,43,37,3,3,paint); paint.setColor(Color.WHITE); canvas.drawCircle(20,24,8,paint); paint.setColor(0xFFE5394B); canvas.drawCircle(23,22,7,paint);
                Path st=new Path(); for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float r=i%2==0?5.2f:2.3f;float x=33+(float)Math.cos(a)*r,y=24+(float)Math.sin(a)*r;if(i==0)st.moveTo(x,y);else st.lineTo(x,y);} st.close(); paint.setColor(Color.WHITE); canvas.drawPath(st,paint);
            } else if ("Spor".equals(category)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.2f); canvas.drawCircle(24,24,17,paint); paint.setStyle(Paint.Style.FILL); Path p=new Path(); for(int i=0;i<5;i++){double a=-Math.PI/2+i*2*Math.PI/5;float x=24+(float)Math.cos(a)*7,y=24+(float)Math.sin(a)*7;if(i==0)p.moveTo(x,y);else p.lineTo(x,y);} p.close(); canvas.drawPath(p,paint);
                for(int i=0;i<5;i++){double a=-Math.PI/2+i*2*Math.PI/5;line(canvas,24+(float)Math.cos(a)*7,24+(float)Math.sin(a)*7,24+(float)Math.cos(a)*16,24+(float)Math.sin(a)*16,1.8f);}
            } else if ("Sinema".equals(category)) {
                Path p=new Path(); p.moveTo(7,16);p.lineTo(41,16);p.lineTo(45,8);p.lineTo(11,8);p.close();canvas.drawPath(p,paint); line(canvas,7,18,41,18,2.2f);line(canvas,9,19,9,39,2.2f);line(canvas,9,39,41,39,2.2f);line(canvas,41,19,41,39,2.2f);line(canvas,17,9,13,16,2);line(canvas,29,9,25,16,2);line(canvas,41,9,37,16,2);
            } else if ("Haber".equals(category)) {
                canvas.drawRoundRect(9,7,39,41,3,3,paint);line(canvas,15,15,33,15,2.2f);line(canvas,15,21,33,21,2.2f);line(canvas,15,27,33,27,2.2f);line(canvas,15,33,27,33,2.2f);
            } else if ("Belgesel".equals(category)) {
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);canvas.drawCircle(22,22,13,paint);paint.setStyle(Paint.Style.FILL);canvas.drawCircle(22,22,4,paint);line(canvas,32,32,41,41,3);
            } else if ("Çizgi Film".equals(category)) {
                Path p=new Path();p.moveTo(15,9);p.lineTo(39,24);p.lineTo(15,39);p.close();canvas.drawPath(p,paint);
            } else if ("Müzik".equals(category)) {
                Path p=new Path();p.moveTo(28,10);p.lineTo(28,32);p.cubicTo(28,42,12,42,14,33);p.cubicTo(15,27,22,27,25,30);p.lineTo(25,13);p.lineTo(39,10);p.lineTo(39,15);p.close();canvas.drawPath(p,paint);
            } else if ("Favoriler".equals(category) || "Kültür ve Sanat".equals(category) || "Eğlence".equals(category)) {
                Path p=new Path();for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float r=i%2==0?18:8;float x=24+(float)Math.cos(a)*r,y=24+(float)Math.sin(a)*r;if(i==0)p.moveTo(x,y);else p.lineTo(x,y);}p.close();canvas.drawPath(p,paint);
            } else if ("Yerel".equals(category)) {
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);canvas.drawCircle(24,20,12,paint);paint.setStyle(Paint.Style.FILL);canvas.drawCircle(24,20,4,paint);Path p=new Path();p.moveTo(14,28);p.lineTo(24,43);p.lineTo(34,28);canvas.drawPath(p,paint);
            } else if ("Ekonomi".equals(category)) {
                paint.setTextSize(34);paint.setTypeface(Typeface.DEFAULT_BOLD);canvas.drawText("₺",12,36,paint);
            } else if ("Eğitim ve Kamu".equals(category)) {
                Path p=new Path();p.moveTo(6,17);p.lineTo(24,7);p.lineTo(42,17);p.close();canvas.drawPath(p,paint);line(canvas,9,20,39,20,2.5f);for(int x=13;x<=35;x+=11)line(canvas,x,22,x,37,3);line(canvas,7,40,41,40,2.5f);
            } else if ("Yaşam".equals(category)) {
                Path p=new Path();p.moveTo(6,22);p.lineTo(24,7);p.lineTo(42,22);p.lineTo(37,22);p.lineTo(37,40);p.lineTo(11,40);p.lineTo(11,22);p.close();canvas.drawPath(p,paint);line(canvas,24,40,24,28,2.5f);
            } else if ("Dini".equals(category)) {
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(4);canvas.drawCircle(24,23,15,paint);paint.setStyle(Paint.Style.FILL);paint.setColor(0xFF25485B);canvas.drawCircle(31,17,13,paint);
            } else { line(canvas,8,14,40,14,2.5f);line(canvas,8,24,40,24,2.5f);line(canvas,8,34,40,34,2.5f); }
            canvas.restore();
        }
    }
    private View buildHomeDashboard() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(0xFF0A0F17);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(22),dp(24),dp(22),dp(20));
        header.setBackground(metallicSurface(18, false));
        TextView brand = new TextView(this);
        brand.setText("UMUT TV");
        brand.setTextColor(Color.WHITE);
        brand.setTextSize(25);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setLetterSpacing(0.08f);
        LinearLayout headerTop = new LinearLayout(this);
        headerTop.setOrientation(LinearLayout.HORIZONTAL);
        headerTop.setGravity(Gravity.CENTER_VERTICAL);
        headerTop.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        View homeExitButton = new PowerIconView();
        homeExitButton.setContentDescription("Uygulamadan çıkış");
        GradientDrawable homeExitBg = new GradientDrawable();
        homeExitBg.setShape(GradientDrawable.OVAL);
        homeExitBg.setColor(0xFF17283B);
        homeExitBg.setStroke(dp(1), 0x8855CFC9);
        homeExitButton.setBackground(homeExitBg);
        homeExitButton.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Uygulamadan çık")
            .setMessage("Umut TV uygulamasını kapatmak istiyor musunuz?")
            .setNegativeButton("Vazgeç", null)
            .setPositiveButton("Çıkış", (dialog, which) -> {
                if (player != null) {
                    player.stop();
                    player.release();
                    player = null;
                }
                finish();
            }).show());
        headerTop.addView(homeExitButton, new LinearLayout.LayoutParams(dp(42), dp(42)));
        header.addView(headerTop, new LinearLayout.LayoutParams(-1, -2));
        TextView welcome = new TextView(this);
        welcome.setText("Ne izlemek istersin?");
        welcome.setTextColor(0xFFEAF6FF);
        welcome.setTextSize(20);
        welcome.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams welcomeLp = new LinearLayout.LayoutParams(-1,-2);
        welcomeLp.topMargin = dp(14);
        header.addView(welcome,welcomeLp);
        TextView sub = new TextView(this);
        sub.setText("Bir kategori seç, o bölümün kanalları açılsın.");
        sub.setTextColor(0xFF9DB2C8);
        sub.setTextSize(12);
        header.addView(sub);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1,-2);
        headerLp.setMargins(dp(14),dp(14),dp(14),dp(12));
        page.addView(header,headerLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14),dp(2),dp(14),dp(22));

        String[][] categories = {
            {"Ulusal","","Ulusal televizyon kanalları"},
            {"Haber","","Haber ve gündem"},
            {"Belgesel","","Belgesel ve keşif"},
            {"Çizgi Film","","Çocuk ve çizgi film"},
            {"Müzik","","Müzik kanalları"},
            {"Spor","","Spor yayınları"},
            {"Favoriler","","Kaydettiğin kanallar"},
            {"Sinema","","Film kanalları"},
            {"Yerel","","Şehir ve bölge kanalları"},
            {"Kültür ve Sanat","","Kültür, sanat ve yaşam"},
            {"Ekonomi","","Ekonomi ve finans"},
            {"Eğlence","","Eğlence kanalları"},
            {"Eğitim ve Kamu","","Eğitim ve kamu yayınları"},
            {"Yaşam","","Yaşam ve hobi"},
            {"Dini","","Dini yayınlar"},
            {"Tüm Kanallar","","Bütün yayınlar"}
        };
        int columns = getResources().getConfiguration().screenWidthDp >= 900 ? 4 : getResources().getConfiguration().screenWidthDp >= 600 ? 3 : 2;
        for (int i=0;i<categories.length;i+=columns) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int j=i;j<Math.min(i+columns,categories.length);j++) {
                final String category = categories[j][0];
                int count = 0;
                if ("Tüm Kanallar".equals(category)) count = channels.size();
                else if ("Favoriler".equals(category)) {
                    for (Channel c : channels) if (favorites.contains(normalizeChannelName(c.name))) count++;
                } else {
                    for (Channel c : channels) if (belongsToCategory(c, category)) count++;
                }
                final int categoryCount = count;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(dp(14),dp(13),dp(10),dp(13));
                card.setBackground(createPressableSurface(15, false));
                card.setFocusable(true);
                card.setFocusableInTouchMode(false);
                CategoryIconView icon = new CategoryIconView(category);
                android.graphics.drawable.GradientDrawable iconPlate = new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.TL_BR,
                        new int[]{0xFFD4E0E5,0xFF718B9A,0xFF25485B,0xFF102538});
                iconPlate.setCornerRadius(dp(12));
                iconPlate.setStroke(dp(1),0xFF9BC5D0);
                icon.setBackground(iconPlate);
                card.addView(icon,new LinearLayout.LayoutParams(dp(42),dp(40)));
                TextView label = new TextView(this);
                label.setText(category);
                label.setTextColor(Color.WHITE);
                label.setTextSize(14);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-1,-2);
                labelLp.topMargin = dp(7);
                card.addView(label,labelLp);
                TextView description = new TextView(this);
                description.setText(categories[j][2] + " · " + (channels.isEmpty() && playlistLoading ? "Yükleniyor..." : categoryCount + " kanal"));
                description.setTextColor(0xFF9FB3C7);
                description.setTextSize(10);
                LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1,-2);
                descLp.topMargin = dp(3);
                card.addView(description,descLp);
                card.setOnFocusChangeListener((v,focused) -> {
                    v.setBackground(createPressableSurface(15, focused));
                    v.setScaleX(focused ? 1.025f : 1f); v.setScaleY(focused ? 1.025f : 1f); v.setElevation(dp(focused ? 12 : 4));
                });
                card.setOnClickListener(v -> {
                    // TV Box'ta ana menü tıklama callback'i içinden video/kanal
                    // hiyerarşisini anında taşımak bazı Android 9 ROM'larında
                    // kararsızlık yaratabilir. Önce oynatıcı ekranını bağla, ardından
                    // bir sonraki UI döngüsünde kategori geçişini tek sefer yap.
                    if (homeCategoryTransitionPending || categoryTransitionInProgress) return;
                    homeCategoryTransitionPending = true;
                    android.util.Log.i("UmutTV-Category", "homeTapBegin=" + category
                            + ", tv=" + tvLayoutActive + ", fullscreen=" + fullscreen);
                    setContentView(rootLayout);
                    homeScreenActive = false;
                    rootLayout.post(() -> {
                        try {
                            if (isFinishing() || isDestroyed()) return;
                            android.util.Log.i("UmutTV-Category", "layoutBegin=" + category);
                            adaptResponsiveLayout();
                            android.util.Log.i("UmutTV-Category", "layoutReady=" + category
                                    + ", tv=" + tvLayoutActive);
                            // applyOverlayCategory kendi kilidini yönetir. Önceki kod
                            // aynı kilidi burada da açtığı için metot erken dönüyor,
                            // seçilen kategori uygulanmadan eski liste ekranda kalıyordu.
                            homeCategoryTransitionPending = false;
                            applyOverlayCategory(category);
                            if (overlayPanel != null) overlayPanel.setVisibility(View.VISIBLE);
                            if (channelScroll != null) channelScroll.setVisibility(View.VISIBLE);
                            overlayVisible = true;
                            int actualCount = progressiveRenderOrder.size();
                            updateChannelCountHeader(actualCount);
                            android.util.Log.i("UmutTV-Category", "homeTapDone=" + category
                                    + ", cardCount=" + categoryCount + ", renderedCount=" + actualCount
                                    + ", childCount=" + (channelItems == null ? -1 : channelItems.getChildCount()));
                            if (status != null) status.setText(category + " · " + actualCount + " kanal");
                            updateCategoryNowPlaying();
                        } catch (RuntimeException ex) {
                            android.util.Log.e("UmutTV-Category", "Category transition failed: " + category, ex);
                            Toast.makeText(MainActivity.this,
                                    "Kategori açılamadı. Hata kaydı oluşturuldu.", Toast.LENGTH_LONG).show();
                        } finally {
                            // Kategori geçiş kilidinin tek sahibi applyOverlayCategory'dir.
                            // Burada tekrar temizlemek, bekleyen geçişi yarış durumuna sokuyordu.
                            homeCategoryTransitionPending = false;
                        }
                    });
                });
                LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(0,dp(116),1);
                cardLp.setMargins(dp(4),0,dp(4),dp(9));
                row.addView(card,cardLp);
            }
            for (int k=Math.min(columns,categories.length-i);k<columns;k++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams blank = new LinearLayout.LayoutParams(0,dp(116),1);
                blank.setMargins(dp(4),0,dp(4),dp(9));
                row.addView(spacer,blank);
            }
            content.addView(row,new LinearLayout.LayoutParams(-1,-2));
        }
        TextView refresh = new TextView(this);
        refresh.setText("↻  Kanal listesini yenile");
        refresh.setTextColor(0xFF75DED4);
        refresh.setTextSize(12);
        refresh.setGravity(Gravity.CENTER);
        refresh.setPadding(dp(12),dp(13),dp(12),dp(13));
        refresh.setBackground(metallicSurface(12, false));
        refresh.setFocusable(true);
        refresh.setOnClickListener(v -> {
            homeScreenActive = false;
            setContentView(rootLayout);
            if (playlistUrl != null) loadPlaylist("Yerleşik Türkiye kanal listesi".equals(playlistUrl.getText().toString().trim()) ? DEFAULT_PLAYLIST_URL : playlistUrl.getText().toString().trim());
        });
        content.addView(refresh,new LinearLayout.LayoutParams(-1,-2));
        TextView manage = new TextView(this);
        manage.setText("☷  Kanal Yönetimi");
        manage.setTextColor(Color.WHITE);
        manage.setTextSize(13);
        manage.setTypeface(Typeface.DEFAULT_BOLD);
        manage.setGravity(Gravity.CENTER);
        manage.setPadding(dp(12),dp(15),dp(12),dp(15));
        manage.setBackground(metallicSurface(12, false));
        manage.setFocusable(true);
        manage.setOnClickListener(v -> showChannelManagementDialog());
        LinearLayout.LayoutParams manageLp = new LinearLayout.LayoutParams(-1,-2);
        manageLp.topMargin = dp(8);
        content.addView(manage,manageLp);
        scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView footer = new TextView(this);
        footer.setText("Umut TV Tüm Hakları Saklıdır © 2027");
        footer.setTextColor(0xFF71869B);
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(dp(8),dp(10),dp(8),dp(12));
        page.addView(footer);
        TextView about = new TextView(this);
        about.setText("ⓘ  Hakkında · Sürüm " + BuildConfig.VERSION_NAME);
        about.setTextColor(0xFF9FB3C7);
        about.setTextSize(11);
        about.setGravity(Gravity.CENTER);
        about.setPadding(dp(12),dp(10),dp(12),dp(14));
        about.setFocusable(true);
        about.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Umut TV")
            .setMessage("Sürüm: " + BuildConfig.VERSION_NAME
                + "\\nPaket: " + getPackageName()
                + "\\nUmut TV Tüm Hakları Saklıdır © 2027")
            .setPositiveButton("Kapat", null)
            .show());
        page.addView(about);
        return page;
    }

    @Override public void onBackPressed() {
        // YouTube WebView önce kapatılır. WebView'in kendi sayfa geçmişi
        // uygulamanın geri davranışını ele geçirip kullanıcıyı sayfada kilitlemesin.
        if (youtubeWebView != null) {
            stopYouTubeWebView();
            showPlayerOverlays();
            status.setText("YouTube oynatma ekranından çıkıldı.");
            return;
        }
        // Geri sırası: açık tam ekran kanal çekmecesi, tam ekran oynatıcı,
        // ardından kategori/oynatıcı ekranından ana panele dönüş.
        if (fullscreen && overlayVisible) {
            quickChannelHoldTriggered = false;
            hideQuickChannelOverlay();
            return;
        }
        if (fullscreen) {
            toggleFullscreen();
            return;
        }
        if (!homeScreenActive) {
            showHomeDashboard();
            return;
        }
        super.onBackPressed();
    }

    private static final String[] ULUSAL_CHANNEL_ORDER = {
        "TRT 1","TRT 2","ATV","Kanal D","Star TV","Show TV","Now TV","Kanal 7",
        "Kanal 8","Kanal 8.5","Teve 2","A2","Show Türk","Beyaz TV","Euro D",
        "4u TV","Tyt Türk","Sat 7 Türk"
    };
    private static final String[] HABER_CHANNEL_ORDER = {
        "TRT Haber","CNN Türk","Haber Türk","NTV","TV100","Haber Global","Ekol TV",
        "Koza TV","Sözcü TV","TGRT Haber","A Haber","24 TV","360 TV","Ekotürk",
        "Flash Haber TV","Finans Türk TV","Bloomberg HT","Türk Haber TV","GZT",
        "Bengütürk TV","İlke TV","CNBC-e","TVNET","A Para","Akit TV","Haber 61 TV","Olay Türk TV"
    };

    // Sabit kategori sırası yalnızca kişisel sıralaması bulunmayan kanallar için
    // yedek düzendir. Her karşılaştırmada 18/27 ismi tekrar normalize etmek yerine
    // haritalar bir kez hazırlanır.
    private static Map<String,Integer> buildCategoryRankMap(String[] names) {
        Map<String,Integer> ranks = new HashMap<>();
        for (int i=0;i<names.length;i++) ranks.put(normalizeChannelName(names[i]), i);
        return Collections.unmodifiableMap(ranks);
    }
    private static final Map<String,Integer> ULUSAL_CATEGORY_RANKS = buildCategoryRankMap(ULUSAL_CHANNEL_ORDER);
    private static final Map<String,Integer> HABER_CATEGORY_RANKS = buildCategoryRankMap(HABER_CHANNEL_ORDER);

    private int fixedCategoryRank(String category, String channelName) {
        String key = normalizeChannelName(channelName);
        Map<String,Integer> ranks = "Ulusal".equalsIgnoreCase(category) ? ULUSAL_CATEGORY_RANKS
                : ("Haber".equalsIgnoreCase(category) ? HABER_CATEGORY_RANKS : null);
        return ranks == null ? Integer.MAX_VALUE : ranks.getOrDefault(key, Integer.MAX_VALUE);
    }

    private void auditFixedCategoryOrder(String category) {
        String[] expected = "Ulusal".equalsIgnoreCase(category) ? ULUSAL_CHANNEL_ORDER : HABER_CHANNEL_ORDER;
        Set<String> present = new HashSet<>();
        for (Channel channel : channels) if (belongsToCategory(channel, category)) present.add(normalizeChannelName(channel.name));
        ArrayList<String> missing = new ArrayList<>();
        for (String name : expected) if (!present.contains(normalizeChannelName(name))) missing.add(name);
        if (!missing.isEmpty()) android.util.Log.w("UmutTV-OrderAudit", category + " kategorisinde katalogda bulunmayan kanallar: " + missing);
        else android.util.Log.i("UmutTV-OrderAudit", category + " kesin sıra denetimi: " + expected.length + " kanal bulundu.");
    }

    // Liste sanallaştırması: yalnızca ekranda görünen satırlar ve küçük bir ileri/geri tamponu logo ister.
    private void scheduleVisibleChannelLogos() {
        if (channelLogoScheduleRunnable != null) channelLogoHandler.removeCallbacks(channelLogoScheduleRunnable);
        channelLogoScheduleRunnable = this::loadVisibleChannelLogos;
        channelLogoHandler.postDelayed(channelLogoScheduleRunnable, 90L);
    }

    private void loadVisibleChannelLogos() {
        if (homeScreenActive || channelScroll == null || channelItems == null
                || channelScroll.getVisibility() != View.VISIBLE || channelScroll.getHeight() <= 0) return;
        int prefetch = dp(150);
        int visibleTop = Math.max(0, channelScroll.getScrollY() - prefetch);
        int visibleBottom = channelScroll.getScrollY() + channelScroll.getHeight() + prefetch;
        int requested = 0;
        for (int i = 0; i < channelItems.getChildCount(); i++) {
            View row = channelItems.getChildAt(i);
            if (!(row instanceof LinearLayout) || !(row.getTag() instanceof Integer)) continue;
            if (row.getBottom() < visibleTop) continue;
            if (row.getTop() > visibleBottom) break;
            if (((ViewGroup) row).getChildCount() == 0) continue;
            View logoContainer = ((ViewGroup) row).getChildAt(0);
            if (!(logoContainer instanceof FrameLayout)) continue;
            FrameLayout frame = (FrameLayout) logoContainer;
            if (frame.getChildCount() < 2) continue;
            View fallbackView = frame.getChildAt(0);
            View imageView = frame.getChildAt(1);
            if (!(fallbackView instanceof TextView) || !(imageView instanceof ImageView)) continue;
            int channelIndex = (Integer) row.getTag();
            if (channelIndex < 0 || channelIndex >= channels.size()) continue;
            ImageView image = (ImageView) imageView;
            if (image.getVisibility() == View.VISIBLE && image.getDrawable() != null) continue;
            loadChannelLogo(image, (TextView) fallbackView, channels.get(channelIndex));
            requested++;
        }
        android.util.Log.d("UmutTV-Logo", "Visible logo window: requested=" + requested
                + ", rows=" + channelItems.getChildCount() + ", scrollY=" + channelScroll.getScrollY());
        if (progressiveRenderEnabled && channelScroll.getScrollY() + channelScroll.getHeight()
                >= channelItems.getHeight() - dp(220)) appendNextChannelBatch();
    }

    private void loadChannelLogo(ImageView target, TextView fallback, Channel channel) {
        String logoUrl = channel == null || channel.logo == null ? "" : channel.logo.trim();
        fallback.setVisibility(View.VISIBLE);
        if (logoUrl.isEmpty() || !(logoUrl.startsWith("https://") || logoUrl.startsWith("http://"))) {
            target.setVisibility(View.GONE);
            return;
        }
        target.setTag(logoUrl);
        Bitmap cached = channelLogoCache.get(logoUrl);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            target.setVisibility(View.VISIBLE);
            fallback.setVisibility(View.GONE);
            return;
        }
        target.setVisibility(View.GONE);
        if (channelLogoFailures.contains(logoUrl)) return;
        if (!channelLogoInFlight.add(target)) return;
        synchronized (channelLogoWaiters) {
            ArrayList<LogoTarget> waiting = channelLogoWaiters.get(logoUrl);
            if (waiting != null) {
                waiting.add(new LogoTarget(target,fallback,channel));
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(new LogoTarget(target,fallback,channel));
            channelLogoWaiters.put(logoUrl,waiting);
        }
        channelLogoExecutor.execute(() -> {
            Bitmap decoded = null;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(logoUrl).openConnection();
                connection.setConnectTimeout(4500);
                connection.setReadTimeout(5500);
                connection.setInstanceFollowRedirects(true);
                connection.setRequestProperty("User-Agent", "UmutTV/1.8 Android");
                connection.connect();
                if (connection.getResponseCode() >= 200 && connection.getResponseCode() < 300) {
                    try (java.io.InputStream input = connection.getInputStream();
                         java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream()) {
                        byte[] buffer = new byte[8192];
                        int read;
                        int total = 0;
                        while ((read = input.read(buffer)) != -1 && total < 2 * 1024 * 1024) {
                            output.write(buffer, 0, read);
                            total += read;
                        }
                        byte[] bytes = output.toByteArray();
                        android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
                        bounds.inJustDecodeBounds = true;
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
                        int sample = 1;
                        while (bounds.outWidth / sample > 216 || bounds.outHeight / sample > 168) sample *= 2;
                        android.graphics.BitmapFactory.Options options = new android.graphics.BitmapFactory.Options();
                        options.inSampleSize = sample;
                        options.inPreferredConfig = Bitmap.Config.RGB_565;
                        decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (connection != null) connection.disconnect();
            }
            ArrayList<LogoTarget> waiting;
            synchronized (channelLogoWaiters) { waiting = channelLogoWaiters.remove(logoUrl); }
            if (waiting != null) for (LogoTarget item : waiting) channelLogoInFlight.remove(item.image);
            if (decoded != null) {
                channelLogoCache.put(logoUrl, decoded);
                channelLogoRetryCounts.remove(logoUrl);
                channelLogoFailures.remove(logoUrl);
            } else {
                int attempts;
                synchronized (channelLogoRetryCounts) {
                    attempts = channelLogoRetryCounts.getOrDefault(logoUrl, 0) + 1;
                    channelLogoRetryCounts.put(logoUrl, attempts);
                }
                android.util.Log.w("UmutTV-Logo", "Logo yüklenemedi (deneme "
                        + attempts + "): " + logoUrl);
                if (attempts >= 3) {
                    channelLogoFailures.add(logoUrl);
                } else if (waiting != null) {
                    final ArrayList<LogoTarget> retryTargets = new ArrayList<>(waiting);
                    channelLogoHandler.postDelayed(() -> {
                        channelLogoFailures.remove(logoUrl);
                        for (LogoTarget item : retryTargets) {
                            if (logoUrl.equals(item.image.getTag())) {
                                loadChannelLogo(item.image, item.fallback, item.channel);
                            }
                        }
                    }, 1200L * attempts);
                }
            }
            Bitmap result = decoded;
            if (waiting != null) runOnUiThread(() -> {
                for (LogoTarget item : waiting) {
                    if (logoUrl.equals(item.image.getTag())) {
                        if (result != null) {
                            item.image.setImageBitmap(result);
                            item.image.setVisibility(View.VISIBLE);
                            item.fallback.setVisibility(View.GONE);
                        } else {
                            item.image.setVisibility(View.GONE);
                            item.fallback.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
        });
    }

    private void showChannelLogoOverlay(Channel channel) {
        if (videoFrame == null || channel == null) return;
        if (channelLogoOverlay != null) videoFrame.removeView(channelLogoOverlay);

        // Premium channel-zap strip: transparent logo, no nested logo tile.
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(18),dp(9),dp(22),dp(9));
        android.graphics.drawable.GradientDrawable surface =
                new android.graphics.drawable.GradientDrawable(
                    android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{0xEE06152B,0xE9163150,0xEE06152B});
        surface.setCornerRadius(dp(16));
        surface.setStroke(dp(1),0x6638CFFF);
        strip.setBackground(surface);
        strip.setElevation(dp(16));

        FrameLayout logoStage = new FrameLayout(this);
        TextView fallback = new TextView(this);
        fallback.setText(channelInitials(channel.name));
        fallback.setTextColor(0xFF9DEEFF);
        fallback.setTextSize(17);
        fallback.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
        fallback.setGravity(Gravity.CENTER);
        logoStage.addView(fallback,new FrameLayout.LayoutParams(dp(76),dp(54)));
        ImageView image = new ImageView(this);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setAdjustViewBounds(true);
        image.setPadding(0,0,0,0);
        logoStage.addView(image,new FrameLayout.LayoutParams(dp(76),dp(54)));
        loadChannelLogo(image,fallback,channel);
        strip.addView(logoStage,new LinearLayout.LayoutParams(dp(76),dp(54)));

        View separator = new View(this);
        separator.setBackgroundColor(0xFF16CFFF);
        LinearLayout.LayoutParams sepLp=new LinearLayout.LayoutParams(dp(2),dp(38));
        sepLp.setMargins(dp(10),0,dp(13),0);
        strip.addView(separator,sepLp);

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setGravity(Gravity.CENTER_VERTICAL);
        TextView name = new TextView(this);
        name.setText(channel.name);
        name.setTextColor(Color.WHITE);
        name.setTextSize(17);
        name.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD));
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        EpgGuide.Programme[] zapProgrammes = epgGuide == null
                ? new EpgGuide.Programme[0] : epgGuide.forChannel(channel.name, channel.tvgId);
        EpgGuide.Programme currentProgramme = zapProgrammes.length > 0 ? zapProgrammes[0] : null;
        EpgGuide.Programme nextProgramme = zapProgrammes.length > 1 ? zapProgrammes[1] : null;
        TextView live = new TextView(this);
        String liveText = "●  ŞİMDİ YAYINDA";
        if (currentProgramme != null) {
            liveText += "  ·  " + EpgGuide.formatTime(currentProgramme.startMillis)
                    + "–" + EpgGuide.formatTime(currentProgramme.endMillis);
        }
        live.setText(liveText);
        live.setTextColor(0xFF45DFFF);
        live.setTextSize(9);
        live.setTypeface(Typeface.DEFAULT_BOLD);
        live.setLetterSpacing(.06f);
        live.setMaxLines(1);
        live.setEllipsize(android.text.TextUtils.TruncateAt.END);
        details.addView(name,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams liveLp=new LinearLayout.LayoutParams(-1,-2);
        liveLp.topMargin=dp(2);
        details.addView(live,liveLp);
        if (currentProgramme != null) {
            TextView programmeTitle = new TextView(this);
            programmeTitle.setText(currentProgramme.title);
            programmeTitle.setTextColor(0xFFF1F8FF);
            programmeTitle.setTextSize(11);
            programmeTitle.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            programmeTitle.setMaxLines(1);
            programmeTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams programmeLp=new LinearLayout.LayoutParams(-1,-2);
            programmeLp.topMargin=dp(1);
            details.addView(programmeTitle,programmeLp);
        } else if (epgLoading) {
            TextView programmeStatus = new TextView(this);
            programmeStatus.setText("Program bilgisi güncelleniyor");
            programmeStatus.setTextColor(0xFFB5C9DC);
            programmeStatus.setTextSize(10);
            details.addView(programmeStatus,new LinearLayout.LayoutParams(-1,-2));
        }
        if (nextProgramme != null) {
            TextView next = new TextView(this);
            next.setText("SONRA  " + EpgGuide.formatTime(nextProgramme.startMillis) + "  " + nextProgramme.title);
            next.setTextColor(0xFFB5C9DC);
            next.setTextSize(9);
            next.setMaxLines(1);
            next.setEllipsize(android.text.TextUtils.TruncateAt.END);
            details.addView(next,new LinearLayout.LayoutParams(-1,-2));
        }
        strip.addView(details,new LinearLayout.LayoutParams(0,-2,1f));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1,dp(82),
                Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        lp.setMargins(dp(14),0,dp(14),dp(16));
        videoFrame.addView(strip,lp);
        channelLogoOverlay=strip;
        strip.setAlpha(0f);
        strip.setTranslationY(dp(14));
        strip.animate().alpha(1f).translationY(0f).setDuration(260).start();

        if (hideChannelLogoOverlay != null) channelLogoHandler.removeCallbacks(hideChannelLogoOverlay);
        hideChannelLogoOverlay = () -> {
            if (channelLogoOverlay == strip) {
                strip.animate().alpha(0f).translationY(dp(10)).setDuration(220).withEndAction(() -> {
                    if (videoFrame != null && strip.getParent() == videoFrame) videoFrame.removeView(strip);
                    if (channelLogoOverlay == strip) channelLogoOverlay=null;
                }).start();
            }
        };
        channelLogoHandler.postDelayed(hideChannelLogoOverlay,3000);
    }

    private String channelInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "TV";
        String[] words=name.trim().split("\\s+");
        String value=words.length>1 ? words[0].substring(0,1)+words[1].substring(0,1)
                : name.trim().substring(0,Math.min(2,name.trim().length()));
        return value.toUpperCase(Locale.forLanguageTag("tr-TR"));
    }

    // Single source of truth for the visible list and remote channel stepping.
    private ArrayList<Integer> visibleChannelOrder() {
        ArrayList<Integer> visible = new ArrayList<>();
        final String category = selectedHomeCategory;
        final boolean personalOrderCategory = !showingFavorites
                && ("Ulusal".equalsIgnoreCase(category) || "Haber".equalsIgnoreCase(category));
        final Map<String,Integer> savedOrder = new HashMap<>();
        if (personalOrderCategory && prefs != null) {
            String[] saved = prefs.getString("channel_order", "").split("\\n");
            for (int i=0;i<saved.length;i++) if (!saved[i].isEmpty()) savedOrder.put(saved[i], i);
        }
        final Map<Integer,Integer> sortRanks = personalOrderCategory ? new HashMap<>() : null;
        final String search = channelSearchQuery.toLowerCase(Locale.forLanguageTag("tr-TR"));

        // Önce kategori üyeliğini belirle. Ulusal/Haber dışındaki kanallar
        // hiçbir sıralama işlemine sokulmaz; yalnızca ilgili kategori dizilir.
        for (int index=0;index<channels.size();index++) {
            Channel channel = channels.get(index);
            String key = normalizeChannelName(channel.name);
            if (showingFavorites && !favorites.contains(key)) continue;
            if (!category.isEmpty() && !belongsToCategory(channel, category)) continue;
            if (!search.isEmpty() && !channel.name.toLowerCase(Locale.forLanguageTag("tr-TR")).contains(search)) continue;
            visible.add(index);
            if (personalOrderCategory) {
                int fallbackRank = savedOrder.size() + fixedCategoryRank(category, channel.name);
                sortRanks.put(index, savedOrder.getOrDefault(key, fallbackRank));
            }
        }

        // Kullanıcının Kanal Yönetimi'nde kaydettiği sıra önceliklidir.
        // Kişisel sırada bulunmayan yeni kanallar sabit varsayılan sırayı izler.
        // Collections/TimSort kararlı olduğundan eşit sıralar mevcut katalog
        // sırasını korur; kategori dışındaki kayıtlar karşılaştırılmaz.
        if (personalOrderCategory) {
            visible.sort((left,right) -> Integer.compare(sortRanks.get(left), sortRanks.get(right)));
        }
        return visible;
    }

    private void renderChannels() {
        renderChannelBatch(true, 0);
    }

    // One source of truth for the count shown in the channel drawer.
    // It reflects the active category/favorites/search filter, not the raw playlist size.
    private void updateChannelCountHeader() {
        updateChannelCountHeader(visibleChannelOrder().size());
    }

    private void updateChannelCountHeader(int count) {
        if (overlayToggle == null) return;
        overlayToggle.setText("▤  " + count);
        overlayToggle.setContentDescription(count + " kanal gösteriliyor");
    }

    private void appendNextChannelBatch() {
        if (!progressiveRenderEnabled || progressiveBatchPending
                || progressiveRenderPosition >= progressiveRenderOrder.size()
                || channelItems == null || isFinishing() || isDestroyed()) return;
        progressiveBatchPending = true;
        final int expectedGeneration = channelRenderGeneration;
        channelItems.post(() -> {
            if (expectedGeneration != channelRenderGeneration) return;
            progressiveBatchPending = false;
            if (!isFinishing() && !isDestroyed()
                    && progressiveRenderPosition < progressiveRenderOrder.size()) {
                renderChannelBatch(false, CHANNEL_BATCH_SIZE);
            }
        });
    }

    private void renderChannelBatch(boolean reset, int maxRows) {
        if (channelItems == null || isFinishing() || isDestroyed()) {
            android.util.Log.w("UmutTV-Category", "renderSkipped: channel view unavailable");
            return;
        }
        // Kategori düğmesi/başlığı odaktayken satırları yenilemek bu odağı
        // çalmamalı; aksi halde sonraki yön tuşları kategori şeridine ulaşmaz.
        View focusBeforeRender = getCurrentFocus();
        final boolean preserveCategoryFocus = focusBeforeRender == categoryAccordionHeader
                || isCategoryChip(focusBeforeRender);
        if (reset) {
            channelRenderGeneration++;
            progressiveBatchPending = false;
            if (channelLogoScheduleRunnable != null) channelLogoHandler.removeCallbacks(channelLogoScheduleRunnable);
            channelLogoScheduleRunnable = null;
            channelLogoWaiters.clear();
            channelLogoInFlight.clear();
            if (pendingRemoteChannelSwitch != null) remoteChannelSwitchHandler.removeCallbacks(pendingRemoteChannelSwitch);
            pendingRemoteChannelSwitch = null;
            pendingRemoteChannelIndex = -1;
            channelItems.removeAllViews();
            progressiveRenderOrder = visibleChannelOrder();
            progressiveRenderPosition = 0;
            progressiveLastGroup = null;
            // X96 Max / Android 9 TV Box'larda hiçbir kategori onlarca satırı
            // tek UI döngüsünde oluşturmamalı. Tüm listeler aynı küçük batch
            // mekanizmasını kullanır; katalog verisi yeniden yüklenmez.
            progressiveRenderEnabled = true;
        }
        String lastGroup = progressiveLastGroup;
        int shown = 0;
        ArrayList<Integer> renderOrder = progressiveRenderOrder;
        int startPosition = progressiveRenderPosition;
        // Ulusal/Haber ilk çizimde de gerçek parça boyutunu kullanmalı.
        // Önceki maxRows=0 yolu tüm satırları tek UI döngüsünde kurup TV Box'ı kilitleyebiliyordu.
        int endPosition = progressiveRenderEnabled
                ? Math.min(renderOrder.size(), startPosition + (maxRows > 0 ? maxRows : CHANNEL_BATCH_SIZE))
                : (maxRows > 0 ? Math.min(renderOrder.size(), startPosition + maxRows) : renderOrder.size());
        final int batchGeneration = channelRenderGeneration;
        long renderStartedAt = android.os.SystemClock.elapsedRealtime();
        for (int position=startPosition; position<endPosition; position++) {
            // Liste yenilenirken kaynak indeksleri geçersiz kaldıysa eski satırı atla.
            final int index = renderOrder.get(position);
            if (index < 0 || index >= channels.size()) {
                android.util.Log.w("UmutTV-Category", "stale channel index skipped=" + index
                        + ", generation=" + batchGeneration);
                continue;
            }
            Channel channel = channels.get(index);
            String favoriteKey = normalizeChannelName(channel.name);
            boolean isFavorite = favorites.contains(favoriteKey);
            // progressiveRenderOrder zaten aktif kategori/favori/arama filtresinden
            // geçmiş sabit bir anlık görüntüdür; her batch satırını yeniden filtreleme.
            String group = ("Ulusal".equalsIgnoreCase(selectedHomeCategory) || "Haber".equalsIgnoreCase(selectedHomeCategory))
                    ? selectedHomeCategory : (channel.group == null ? "" : channel.group.trim());
            if (!showingFavorites && !group.isEmpty() && !group.equals(lastGroup)) {
                TextView heading = new TextView(this);
                heading.setText(group.toUpperCase(Locale.forLanguageTag("tr-TR")));
                heading.setTextColor(0xFFFFD36A);
                heading.setTextSize(tvLayoutActive ? 12 : 10);
                heading.setTypeface(Typeface.DEFAULT_BOLD);
                heading.setPadding(dp(8),dp(9),dp(4),dp(4));
                channelItems.addView(heading);
                lastGroup = group;
            }
            LinearLayout tile = new LinearLayout(this);
            tile.setOrientation(LinearLayout.HORIZONTAL);
            tile.setGravity(Gravity.CENTER_VERTICAL);
            tile.setPadding(dp(8),dp(4),dp(7),dp(4));
            GradientDrawable tileBg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    index == selectedChannel
                        ? new int[]{0xFF8AC8CE,0xFF356C7C,0xFF1C4053,0xFF102433}
                        : new int[]{0xFF718895,0xFF3B5364,0xFF1A2A3B,0xFF101923});
            tileBg.setCornerRadius(dp(13));
            tileBg.setStroke(dp(index == selectedChannel ? 2 : 1),
                    index == selectedChannel ? 0xFF91F0E8 : 0xFF526D7D);
            GradientDrawable tileMask = new GradientDrawable(); tileMask.setColor(Color.WHITE); tileMask.setCornerRadius(dp(13));
            tile.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66E8FFFF), tileBg, tileMask));
            tile.setTag(index);
            FrameLayout logoFrame = new FrameLayout(this);
            logoFrame.setBackground(metallicSurface(9, index == selectedChannel));
            TextView logoFallback = new TextView(this);
            logoFallback.setText(channelInitials(channel.name));
            logoFallback.setTextColor(index == selectedChannel ? 0xFF062D36 : 0xFFB8F4EE);
            logoFallback.setTextSize(tvLayoutActive ? 12 : 10);
            logoFallback.setTypeface(Typeface.DEFAULT_BOLD);
            logoFallback.setGravity(Gravity.CENTER);
            logoFrame.addView(logoFallback,new FrameLayout.LayoutParams(-1,-1));
            ImageView logo = new ImageView(this);
            logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            logo.setPadding(dp(3),dp(3),dp(3),dp(3));
            logoFrame.addView(logo,new FrameLayout.LayoutParams(-1,-1));
            // Logo indirmeyi burada başlatma: yalnızca görünür ve yakındaki satırlar yüklenecek.
            tile.addView(logoFrame,new LinearLayout.LayoutParams(dp(42),dp(38)));
            TextView name = new TextView(this);
            name.setText(channel.name);
            name.setTextColor(Color.WHITE);
            name.setTextSize(tvLayoutActive ? 15 : 12);
            name.setTypeface(index == selectedChannel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            name.setGravity(Gravity.CENTER_VERTICAL);
            name.setMaxLines(2);
            name.setPadding(dp(9),0,dp(2),0);
            tile.addView(name,new LinearLayout.LayoutParams(0,-1,1));
            TextView star = new TextView(this);
            star.setText(isFavorite ? "★" : "☆");
            star.setTextColor(isFavorite ? 0xFFFFD36A : 0xFF9FB2C4);
            star.setTextSize(tvLayoutActive ? 22 : 19);
            star.setGravity(Gravity.CENTER);
            tile.addView(star,new LinearLayout.LayoutParams(dp(27),-1));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,dp(tvLayoutActive ? 58 : 48));
            lp.setMargins(0,dp(tvLayoutActive ? 4 : 3),0,dp(tvLayoutActive ? 4 : 3));
            channelItems.addView(tile,lp);
            // Android TV / TV Box: channel rows must be reachable with a D-pad remote.
            tile.setFocusable(true);
            tile.setFocusableInTouchMode(false);
            tile.setClickable(true);
            tile.setContentDescription(channel.name + " kanalını oynat");
            final int rowPosition = position;
            tile.setOnFocusChangeListener((view, hasFocus) -> {
                if (hasFocus && progressiveRenderEnabled
                        && rowPosition >= progressiveRenderPosition - 3) appendNextChannelBatch();
                if (hasFocus && youtubePlaybackActive && overlayVisible) scheduleChannelOverlayAutoHide();
                GradientDrawable focusedBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                        hasFocus ? new int[]{0xFF478F99,0xFF24596B,0xFF15394B} : (index == selectedChannel ? new int[]{0xFF8AC8CE,0xFF356C7C,0xFF1C4053} : new int[]{0xFF40596B,0xFF263B4E,0xFF152434}));
                focusedBg.setCornerRadius(dp(13));
                focusedBg.setStroke(dp(hasFocus ? 3 : 1), hasFocus ? 0xFFFFD36A : (index == selectedChannel ? 0xFF65E8DC : 0x665D8295));
                GradientDrawable focusMask = new GradientDrawable(); focusMask.setColor(Color.WHITE); focusMask.setCornerRadius(dp(13));
                view.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66E8FFFF), focusedBg, focusMask));
                view.setScaleX(hasFocus ? 1.015f : 1f); view.setScaleY(hasFocus ? 1.015f : 1f); view.setElevation(dp(hasFocus ? 12 : 3));
                if (hasFocus && channelScroll != null) {
                    int scrollTop = channelScroll.getScrollY();
                    int viewportBottom = scrollTop + channelScroll.getHeight();
                    int tileTop = tile.getTop();
                    int tileBottom = tile.getBottom();
                    // Görünür satıra her odak değişiminde animasyon başlatma;
                    // yalnızca satır ekran dışına çıkıyorsa kaydır.
                    if (tileTop < scrollTop + dp(48)) {
                        channelScroll.smoothScrollTo(0, Math.max(0, tileTop - dp(70)));
                    } else if (tileBottom > viewportBottom - dp(36)) {
                        channelScroll.smoothScrollTo(0, Math.max(0, tileBottom - channelScroll.getHeight() + dp(36)));
                    }
                }
            });
            tile.setOnClickListener(v -> {
                if (fullscreen) {
                    quickChannelHoldTriggered = false;
                    hideQuickChannelOverlay();
                }
                play(index);
            });
            star.setFocusable(false);
            star.setFocusableInTouchMode(false);
            star.setContentDescription(channel.name + " favorilere ekle veya çıkar");
            star.setOnClickListener(v -> {
                String key = normalizeChannelName(channel.name);
                if (favorites.contains(key)) favorites.remove(key); else favorites.add(key);
                prefs.edit().putStringSet("favorite_channels",new HashSet<>(favorites)).apply();
                renderChannels();
            });
            shown++;
        }

        progressiveRenderPosition = endPosition;
        progressiveLastGroup = lastGroup;
        android.util.Log.i("UmutTV-Category", "batch category=" + selectedHomeCategory
                + ", added=" + shown + ", rendered=" + progressiveRenderPosition
                + "/" + renderOrder.size() + ", durationMs="
                + (android.os.SystemClock.elapsedRealtime() - renderStartedAt)
                + ", heapUsedMB=" + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)));
        if (shown == 0 && reset) {
            TextView empty = new TextView(this);
            String emptyMessage = playlistLoading
                    ? "Kanal listesi yükleniyor, lütfen bekleyin..."
                    : !channelSearchQuery.isEmpty() ? "Aramanızla eşleşen kanal bulunamadı."
                    : showingFavorites ? "Henüz favori kanal eklenmedi. ☆ işaretine dokunarak kanal ekleyin."
                    : "Bu kategoride gösterilecek kanal bulunamadı.";
            empty.setText(emptyMessage);
            empty.setTextColor(0xFFB7C7D5);
            empty.setTextSize(11);
            empty.setPadding(dp(8),dp(14),dp(8),dp(14));
            channelItems.addView(empty);
        }
        else if (reset && (tvLayoutActive || remoteNavigationActive) && channelItems.findFocus() == null
                && !preserveCategoryFocus) {
            // Liste ilk kez yüklendiğinde TV kumandasının odağını ilk seçilebilir kanala ver.
            channelItems.post(() -> {
                for (int i=0;i<channelItems.getChildCount();i++) {
                    View item=channelItems.getChildAt(i);
                    if (item.isFocusable()) { item.requestFocus(); break; }
                }
            });
        }
        updateChannelCountHeader();
        channelItems.post(() -> {
            if (batchGeneration != channelRenderGeneration) return;
            if (!isFinishing() && !isDestroyed()) {
                scheduleVisibleChannelLogos();
                if (progressiveRenderEnabled && channelScroll != null
                        && channelScroll.getHeight() > 0
                        && channelScroll.getScrollY() + channelScroll.getHeight()
                            >= channelItems.getHeight() - dp(220)) appendNextChannelBatch();
            }
        });
    }


    // Four persistent display modes. AUTO is aspect-ratio aware: it fills compact
    // phone landscape viewports without stretching, while preserving the full frame elsewhere.
    // Existing preference values 0..2 retain their previous meaning.
    private void applyScreenMode(int mode) {
        screenMode = Math.max(0, Math.min(3, mode));
        android.util.DisplayMetrics display = getResources().getDisplayMetrics();
        int viewportWidth = playerView != null && playerView.getWidth() > 0
                ? playerView.getWidth() : display.widthPixels;
        int viewportHeight = playerView != null && playerView.getHeight() > 0
                ? playerView.getHeight() : display.heightPixels;
        boolean compactPhoneLandscape = !isTelevisionDevice()
                && Math.min(viewportWidth, viewportHeight) / display.density < 600f
                && viewportWidth > viewportHeight;

        if (playerView != null) {
            int resizeMode;
            switch (screenMode) {
                case 1:
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM;
                    break;
                case 2:
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL;
                    break;
                case 3:
                    resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT;
                    break;
                case 0:
                default:
                    resizeMode = compactPhoneLandscape
                            ? androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            : androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT;
                    break;
            }
            playerView.setResizeMode(resizeMode);
            playerView.setKeepContentOnPlayerReset(false);
        }
        if (screenModeButton != null) {
            String label;
            switch (screenMode) {
                case 1: label = "▣  KIRP"; break;
                case 2: label = "▣  ESNET"; break;
                case 3: label = "▣  SIĞDIR"; break;
                default: label = compactPhoneLandscape ? "▣  AKILLI YATAY" : "▣  OTOMATİK"; break;
            }
            screenModeButton.setText(label);
            screenModeButton.setContentDescription("Görüntü boyutlandırma: " + label);
        }
        if (youtubeWebView != null) applyYouTubeVideoScale();
        if (prefs != null) prefs.edit().putInt("screen_mode", screenMode).apply();
    }

    // Apply the same AUTO / FIT / CROP / STRETCH preference to publisher video elements in WebView.
    private void applyYouTubeVideoScale() {
        if (youtubeWebView == null) return;
        android.util.DisplayMetrics display = getResources().getDisplayMetrics();
        int width = youtubeWebView.getWidth() > 0 ? youtubeWebView.getWidth() : display.widthPixels;
        int height = youtubeWebView.getHeight() > 0 ? youtubeWebView.getHeight() : display.heightPixels;
        boolean compactPhoneLandscape = !isTelevisionDevice()
                && Math.min(width, height) / display.density < 600f && width > height;
        final String objectFit = screenMode == 1 ? "cover"
                : screenMode == 2 ? "fill"
                : screenMode == 0 && compactPhoneLandscape ? "cover" : "contain";
        final String script = "(function(){"
                + "var fit='" + objectFit + "';"
                + "function apply(){try{document.querySelectorAll('video').forEach(function(v){"
                + "v.style.setProperty('object-fit',fit,'important');"
                + "});}catch(e){}}"
                + "apply();"
                + "if(window.__umutTvScaleObserver){window.__umutTvScaleObserver.disconnect();}"
                + "if(document.documentElement){window.__umutTvScaleObserver=new MutationObserver(apply);"
                + "window.__umutTvScaleObserver.observe(document.documentElement,{childList:true,subtree:true});}"
                + "})();";
        youtubeWebView.evaluateJavascript(script, null);
    }

    private void showScreenModeDialog() {
        final String[] modes = {
                "Akıllı · yatay telefonda ekranı doldur, diğerinde sığdır",
                "Kırp · oranı koruyarak ekranı doldur",
                "Esnet · görüntüyü tüm alana yay (oran değişebilir)",
                "Sığdır · görüntünün tamamını göster"
        };
        new AlertDialog.Builder(this)
            .setTitle("Görüntü boyutlandırma")
            .setSingleChoiceItems(modes, screenMode, (dialog, which) -> {
                applyScreenMode(which);
                dialog.dismiss();
            })
            .setNegativeButton("Kapat", null)
            .show();
    }

    // Kullanıcının kalite tercihi kanal değişse ve uygulama yeniden açılsa da korunur.
    // 0 = otomatik; diğer değerler hedef dikey çözünürlüktür.
    private int preferredVideoHeight() {
        return prefs == null ? 0 : prefs.getInt("preferred_video_height", 0);
    }

    private String qualityName(int height) {
        if (height <= 0) return "OTOMATİK";
        return height + "p";
    }

    private void applyPreferredQuality() {
        if (player == null || prefs == null) return;
        int target = preferredVideoHeight();
        androidx.media3.common.TrackSelectionParameters.Builder builder =
            player.getTrackSelectionParameters().buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                .setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE);
        if (target <= 0) {
            player.setTrackSelectionParameters(builder.build());
            return;
        }

        Tracks tracks = player.getCurrentTracks();
        Tracks.Group bestGroup = null;
        int bestIndex = -1;
        int bestHeight = Integer.MAX_VALUE;
        int highestBelow = -1;
        Tracks.Group lowerGroup = null;
        int lowerIndex = -1;

        // Önce seçilen çözünürlüğü bul; yoksa veri tasarrufu için alt kaliteyi seç.
        // Örn. 360p yoksa mevcut en yüksek alt çözünürlüğü kullan.
        for (Tracks.Group group : tracks.getGroups()) {
            if (group.getType() != C.TRACK_TYPE_VIDEO) continue;
            for (int i = 0; i < group.length; i++) {
                if (!group.isTrackSupported(i)) continue;
                int height = group.getTrackFormat(i).height;
                if (height <= 0) continue;
                if (height == target && height < bestHeight) {
                    bestHeight = height;
                    bestGroup = group;
                    bestIndex = i;
                } else if (height < target && height > highestBelow) {
                    highestBelow = height;
                    lowerGroup = group;
                    lowerIndex = i;
                }
            }
        }

        // Hedef bulunamazsa mevcut en yüksek alt çözünürlüğü kullan.
        if (bestGroup == null && lowerGroup != null) {
            bestGroup = lowerGroup;
            bestIndex = lowerIndex;
            bestHeight = highestBelow;
        }
        if (bestGroup == null || bestIndex < 0) return;

        // Zaten seçiliyse tekrar seçim yapıp oynatımı döngüye sokma.
        if (bestGroup.isTrackSelected(bestIndex)) return;
        builder.setOverrideForType(new TrackSelectionOverride(
            bestGroup.getMediaTrackGroup(), bestIndex));
        player.setTrackSelectionParameters(builder.build());
    }

    private void updateQualityButton() {
        if (qualityButton == null || player == null) return;
        int preferred = preferredVideoHeight();
        if (preferred > 0) {
            int actual = player.getVideoSize().height;
            qualityButton.setText("⚙  " + preferred + "p"
                + (actual > 0 && actual != preferred ? " · " + actual + "p" : ""));
            return;
        }
        androidx.media3.common.VideoSize size = player.getVideoSize();
        qualityButton.setText(size.height > 0 ? "⚙  " + size.height + "p" : "⚙  OTOMATİK");
    }

    private void showQualityDialog() {
        final int[] heights = {0, 240, 360, 480, 576, 720, 1080, 1440, 2160};
        ArrayList<String> labels = new ArrayList<>();
        labels.add("Otomatik · yayın kendi kalitesini seçsin");
        labels.add("240p");
        labels.add("360p · Veri tasarrufu");
        labels.add("480p");
        labels.add("576p");
        labels.add("720p · HD");
        labels.add("1080p · Full HD");
        labels.add("1440p · QHD");
        labels.add("2160p · 4K");

        Channel current = selectedChannel >= 0 && selectedChannel < channels.size()
            ? channels.get(selectedChannel) : null;
        int variantStart = labels.size();
        if (current != null && !current.variants.isEmpty()) {
            labels.add("────────  ALTERNATİF YAYINLAR  ────────");
            for (StreamVariant variant : current.variants) {
                labels.add(variant.youtube ? "YouTube · ikinci kaynak" : variant.label + " · alternatif yayın");
            }
        }

        int selected = 0;
        int savedHeight = preferredVideoHeight();
        for (int i = 0; i < heights.length; i++) if (heights[i] == savedHeight) selected = i;
        new AlertDialog.Builder(this).setTitle("Genel görüntü kalitesi")
            .setSingleChoiceItems(labels.toArray(new String[0]), selected, (dialog, which) -> {
                if (which < heights.length) {
                    int chosenHeight = heights[which];
                    prefs.edit().putInt("preferred_video_height", chosenHeight).apply();
                    if (player != null) {
                        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                            .setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE).build());
                        applyPreferredQuality();
                    }
                    qualityButton.setText("⚙  " + qualityName(chosenHeight));
                    Toast.makeText(this, chosenHeight == 0
                        ? "Otomatik kalite seçildi."
                        : chosenHeight + "p tercihi tüm kanallar için kaydedildi.",
                        Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    return;
                }
                if (current == null || which <= variantStart) return;
                StreamVariant variant = current.variants.get(which - variantStart - 1);
                if (variant.youtube) {
                    if (player != null) player.pause();
                    if (playYouTubeInApp(current.name, variant.url)) {
                        showPlayerOverlays();
                        if (!fullscreen) toggleFullscreen();
                    } else {
                        status.setText("Bu kanalın uygulama içi YouTube oynatıcı kimliği bulunamadı.");
                    }
                } else {
                    if (player != null) {
                        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
                            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
                            .setMaxVideoSize(Integer.MAX_VALUE, Integer.MAX_VALUE).build());
                        player.setMediaItem(MediaItem.fromUri(variant.url));
                        player.prepare();
                        player.play();
                    }
                    status.setText(current.name + " alternatif kaynağı açılıyor. Kayıtlı kalite tercihi korunacak.");
                }
                dialog.dismiss();
            }).setNegativeButton("Kapat", null).show();
    }

    private void hideYouTubeAppChrome() {
        // YouTube araç çubukları videonun üstünde kalmasın; ancak kanal çekmecesi
        // tutamacı daima erişilebilir olsun. Çekmece yalnızca açıldığında görünür.
        // Görüntü ölçeklendirme seçeneği YouTube tabanlı altı kanalda da erişilebilir kalsın.
        // YouTube'un kendi araç çubuklarını gizle; fakat uygulamanın kanal çekmecesi
        // açıkken kategori akordiyonu kullanılabilir kalmalı. Önceki sürüm bu iki
        // görünümü koşulsuz GONE yaptığı için YouTube tam ekranında kategori seçilemiyordu.
        View[] chrome = { qualityButton, epgButton,
                statusView, nowPlayingView, titleView, playlistEntry };
        for (View item : chrome) if (item != null) item.setVisibility(View.GONE);
        if (categoryAccordionHeader != null) {
            categoryAccordionHeader.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
        }
        if (categoryHorizontalScroll != null) {
            categoryHorizontalScroll.setVisibility(
                    overlayVisible && categoryAccordionExpanded ? View.VISIBLE : View.GONE);
        }
        if (channelEdgeToggle != null) {
            channelEdgeToggle.setVisibility(View.VISIBLE);
            channelEdgeToggle.setText(overlayVisible ? "‹" : "▤");
            channelEdgeToggle.setContentDescription(overlayVisible ? "Kanal panelini kapat" : "Kanal panelini aç");
            channelEdgeToggle.bringToFront();
        }
        if (overlayPanel != null) overlayPanel.setVisibility(overlayVisible ? View.VISIBLE : View.GONE);
    }

    private void showPlayerOverlays() {
        if (qualityButton == null || fullscreenButton == null) return;
        // A channel zap must remain in the clean lower-strip-only state even when
        // play() starts the next stream and asks to refresh player overlays.
        if (remoteZapOnlyMode && fullscreen && !overlayVisible && !youtubePlaybackActive) {
            showZapOnlyMode();
            return;
        }
        if (youtubePlaybackActive) {
            // YouTube kontrollerini gizle; kanal tutamacı gerektiğinde açılabilsin
            // ve çekmece tüm resmî canlı kanallarda aynı şekilde otomatik kapansın.
            hideYouTubeAppChrome();
            if (orientationButton != null && !tvLayoutActive) orientationButton.setVisibility(View.VISIBLE);
            if (screenModeButton != null) {
                screenModeButton.setVisibility(View.VISIBLE);
                screenModeButton.setAlpha(1f);
                screenModeButton.bringToFront();
            }
            fullscreenButton.setVisibility(View.VISIBLE);
            fullscreenButton.setAlpha(1f);
            if (hidePlayerOverlays != null) controlsHandler.removeCallbacks(hidePlayerOverlays);
            hidePlayerOverlays = () -> {
                if (fullscreenButton != null) fullscreenButton.setVisibility(View.GONE);
                if (screenModeButton != null && !tvLayoutActive) screenModeButton.setVisibility(View.GONE);
                if (screenModeButton != null && tvLayoutActive) {
                    screenModeButton.setVisibility(View.VISIBLE);
                    screenModeButton.setFocusable(true);
                    screenModeButton.setFocusableInTouchMode(false);
                }
                if (channelEdgeToggle != null && fullscreen && !overlayVisible) {
                    channelEdgeToggle.setVisibility(View.GONE);
                }
            };
            controlsHandler.postDelayed(hidePlayerOverlays, 3500);
            return;
        }
        qualityButton.setVisibility(View.VISIBLE);
        fullscreenButton.setVisibility(View.VISIBLE);
        if (orientationButton != null) orientationButton.setVisibility(View.VISIBLE);
        if (screenModeButton != null) screenModeButton.setVisibility(View.VISIBLE);
        if (epgButton != null) epgButton.setVisibility(View.VISIBLE);
        if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.VISIBLE);
        View[] focusableControls = { qualityButton, fullscreenButton, orientationButton,
                screenModeButton, epgButton, channelEdgeToggle };
        for (View control : focusableControls) {
            if (control != null) {
                control.setFocusable(true);
                control.setFocusableInTouchMode(false);
            }
        }
        if (categoryAccordionHeader != null && categoryAccordionHeader.getVisibility() == View.VISIBLE) {
            categoryAccordionHeader.setFocusable(true);
            categoryAccordionHeader.setFocusableInTouchMode(false);
        }
        qualityButton.setAlpha(1f);
        fullscreenButton.setAlpha(1f);
        if (orientationButton != null) orientationButton.setAlpha(1f);
        if (screenModeButton != null) screenModeButton.setAlpha(1f);
        if (epgButton != null) epgButton.setAlpha(1f);
        if (channelEdgeToggle != null) channelEdgeToggle.setAlpha(1f);
        if (fullscreen && !youtubePlaybackActive && categoryHorizontalScroll != null && categoryAccordionExpanded) {
            categoryHorizontalScroll.setVisibility(View.VISIBLE);
        }
        if (hidePlayerOverlays != null) controlsHandler.removeCallbacks(hidePlayerOverlays);
        hidePlayerOverlays = () -> {
            if (qualityButton != null) qualityButton.setVisibility(View.GONE);
            if (categoryHorizontalScroll != null && !overlayVisible) {
                categoryHorizontalScroll.setVisibility(View.GONE);
                positionPlayerOverlayControls();
            }
            if (fullscreenButton != null) fullscreenButton.setVisibility(View.GONE);
            if (orientationButton != null) orientationButton.setVisibility(View.GONE);
            if (screenModeButton != null) screenModeButton.setVisibility(View.GONE);
            if (epgButton != null) epgButton.setVisibility(View.GONE);
            if (channelEdgeToggle != null) channelEdgeToggle.setVisibility(View.GONE);
            if (fullscreen && (tvLayoutActive || remoteNavigationActive) && !overlayVisible) {
                showZapOnlyMode();
            }
        };
        controlsHandler.postDelayed(hidePlayerOverlays, 4500);
    }

    private void loadEpg() {
        if (epgLoading || isFinishing() || isDestroyed() || io.isShutdown()) return;
        epgLoading = true;
        if (nowPlaying != null) nowPlaying.setText("●  PROGRAM REHBERİ   Türkiye EPG verisi yükleniyor...");
        try {
            io.execute(() -> {
                try {
                    EpgGuide loaded = EpgGuide.download();
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        epgGuide = loaded;
                        epgLoading = false;
                        int matchedChannels = 0;
                        int currentProgrammeCount = 0;
                        StringBuilder unmatchedChannels = new StringBuilder();
                        for (Channel item : channels) {
                            EpgGuide.Programme[] available = loaded.forChannel(item.name, item.tvgId);
                            if (available.length > 0) {
                                matchedChannels++;
                                if (available[0] != null) currentProgrammeCount++;
                            } else if (unmatchedChannels.length() < 1200) {
                                if (unmatchedChannels.length() > 0) unmatchedChannels.append(" | ");
                                unmatchedChannels.append(item.name).append("[")
                                        .append(item.tvgId == null ? "" : item.tvgId).append("]");
                            }
                        }
                        android.util.Log.i("CanliTV-EPG", "feedChannels=" + loaded.getProgrammeChannelCount()
                                + " playlistChannels=" + channels.size()
                                + " matchedCurrentOrNext=" + matchedChannels
                                + " currentProgramme=" + currentProgrammeCount
                                + " unmatched=" + unmatchedChannels);
                        if (selectedChannel >= 0 && selectedChannel < channels.size()) {
                            Channel activeChannel = channels.get(selectedChannel);
                            updateNowPlayingForChannel(activeChannel);
                            // EPG may finish downloading after the first zap strip was drawn.
                            // Refresh that strip once so TV Box users see the newly loaded programme.
                            if (fullscreen && tvLayoutActive && !overlayVisible && !youtubePlaybackActive) {
                                showChannelLogoOverlay(activeChannel);
                            }
                        } else if (!selectedHomeCategory.isEmpty()) {
                            updateCategoryNowPlaying();
                        } else if (nowPlaying != null) {
                            nowPlaying.setText("●  PROGRAM REHBERİ   EPG hazır · Kategori seçin");
                        }
                    });
                } catch (Exception error) {
                    android.util.Log.w("CanliTV", "EPG load failed", error);
                    runOnUiThread(() -> {
                        if (isFinishing() || isDestroyed()) return;
                        epgLoading = false;
                        if (selectedChannel >= 0 && selectedChannel < channels.size()) {
                            updateNowPlayingForChannel(channels.get(selectedChannel));
                        } else if (!selectedHomeCategory.isEmpty()) {
                            updateCategoryNowPlaying();
                        } else if (nowPlaying != null) {
                            nowPlaying.setText("●  PROGRAM REHBERİ   Rehber şu anda alınamadı");
                        }
                    });
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException rejected) {
            // Activity destruction may shut down the shared IO executor after a
            // playlist callback was queued but before its EPG follow-up executes.
            epgLoading = false;
            android.util.Log.i("CanliTV", "EPG task skipped: IO executor already stopped", rejected);
        }
    }

    private void updateNowPlayingForChannel(Channel channel) {
        if (channel == null) return;
        if (epgGuide == null) {
            nowPlaying.setText("●  ŞİMDİ YAYINDA   " + channel.name);
            return;
        }
        EpgGuide.Programme[] items = epgGuide.forChannel(channel.name, channel.tvgId);
        EpgGuide.Programme current = items.length > 0 ? items[0] : null;
        EpgGuide.Programme next = items.length > 1 ? items[1] : null;
        StringBuilder text = new StringBuilder("●  ŞİMDİ YAYINDA   ").append(channel.name);
        if (current != null) {
            text.append("\nŞİMDİ  ").append(EpgGuide.formatTime(current.startMillis)).append("–")
                    .append(EpgGuide.formatTime(current.endMillis)).append("  ").append(current.title);
        }
        if (next != null) text.append("\nSONRA  ").append(EpgGuide.formatTime(next.startMillis)).append("  ").append(next.title);
        nowPlaying.setText(text.toString());
    }

    private void showEpgDialog(Channel channel) {
        if (epgGuide == null) {
            new AlertDialog.Builder(this).setTitle(channel.name + " · Program rehberi")
                    .setMessage(epgLoading ? "Türkiye program rehberi yükleniyor. Biraz sonra tekrar deneyin."
                            : "Bu kanal için şu anda eşleşen EPG kaydı bulunamadı.")
                    .setPositiveButton("Tamam", null).show();
            return;
        }
        EpgGuide.Programme[] items = epgGuide.forChannel(channel.name, channel.tvgId);
        StringBuilder message = new StringBuilder();
        if (items.length > 0 && items[0] != null) {
            EpgGuide.Programme p = items[0];
            message.append("ŞİMDİ  ").append(EpgGuide.formatTime(p.startMillis)).append("–")
                    .append(EpgGuide.formatTime(p.endMillis)).append("\n").append(p.title);
            if (!p.description.isEmpty()) message.append("\n").append(p.description);
        } else message.append("Şu anki program bilgisi bulunamadı.");
        if (items.length > 1 && items[1] != null) {
            EpgGuide.Programme p = items[1];
            message.append("\n\nSONRA  ").append(EpgGuide.formatTime(p.startMillis)).append("–")
                    .append(EpgGuide.formatTime(p.endMillis)).append("\n").append(p.title);
            if (!p.description.isEmpty()) message.append("\n").append(p.description);
        }
        new AlertDialog.Builder(this).setTitle(channel.name + " · Program rehberi")
                .setMessage(message.toString()).setPositiveButton("Kapat", null).show();
    }

    // YouTube Data API ile kanaldaki aktif canlı videoyu bul, resmî IFrame oynatıcıda aç.
    // YouTube yayınlarını harici tarayıcıya göndermeden uygulamanın video alanında aç.
    // YouTube'un canlı yayın gömme izni vermediği durumlarda WebView hata gösterebilir;
    // ancak normal HLS kanalları Media3 üzerinde çalışmaya devam eder.
    // YouTube canlı yayın sayfasını tarayıcıya çıkmadan uygulama içindeki WebView'da aç.
    // Kanalın kendi /live sayfası kullanılır; böylece YouTube'un kalite ve oynatma kontrolleri korunur.
    private boolean playYouTubeInApp(String channelName, String youtubeUrl) {
        if (youtubeUrl == null || youtubeUrl.trim().isEmpty()) return false;
        try {
            String liveUrl;
            String channelKey = normalizeChannelName(channelName);
            if (youtubeUrl.contains("kudustv.com.tr/canli-yayin")) {
                liveUrl = "https://www.kudustv.com.tr/canli-yayin";
            } else if ((channelKey.equals("cnnturk") || channelKey.equals("sozcutv")
                    || channelKey.equals("tlc") || channelKey.equals("dmax")
                    || channelKey.equals("akittv") || channelKey.equals("tvnet"))
                    && youtubeUrl.contains("youtube.com/")
                    && youtubeUrl.contains("/live")) {
                // Altı resmî canlı kanal aynı /live WebView yolunu kullanır.
                // Ölçeklendirme, tam ekran ve uygulama içi kanal çekmecesi davranışı ortaktır.
                // live_stream?channel= ile yayın kimliği tahmin edilmez.
                liveUrl = youtubeUrl;
            } else {
                // Diğer çalışan kanalların mevcut YouTube oynatma yolu korunur.
                String channelId = youtubeChannelId(channelName, youtubeUrl);
                if (channelId != null && !channelId.isEmpty()) {
                    // Kanalın normal YouTube sayfasını açıp yönlendirmeye güvenmek yerine
                    // doğrudan resmî canlı yayın embed oynatıcısını yükle.
                    liveUrl = "https://www.youtube.com/embed/live_stream?channel="
                            + android.net.Uri.encode(channelId)
                            + "&autoplay=1&playsinline=1&controls=1&rel=0&enablejsapi=1";
                } else {
                    // Kimliği bilinmeyen resmî @handle için güvenli kanal sayfası yedeği.
                    Matcher handle = Pattern.compile("youtube\\.com/@([A-Za-z0-9._-]+)").matcher(youtubeUrl);
                    if (!handle.find()) {
                        status.setText("Bu kanalın yayın adresi çözümlenemedi.");
                        return false;
                    }
                    liveUrl = "https://www.youtube.com/@" + handle.group(1) + "/live";
                }
            }
            if (player != null) player.pause();
            stopYouTubeWebView();
            final WebView webView = new WebView(this);
            youtubeWebView = webView;
            WebSettings settings = webView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setMediaPlaybackRequiresUserGesture(false);
            settings.setLoadWithOverviewMode(true);
            settings.setUseWideViewPort(true);
            settings.setSupportZoom(false);
            settings.setJavaScriptCanOpenWindowsAutomatically(false);
            settings.setSupportMultipleWindows(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            // WebView'in standart kullanıcı aracısını koru. Kimlik taklidi yapmadan
            // resmî gömülü oynatıcı koşullarında çalış.
            CookieManager cookies = CookieManager.getInstance();
            cookies.setAcceptCookie(true);
            cookies.setAcceptThirdPartyCookies(webView, true);
            webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            webView.setBackgroundColor(Color.BLACK);
            webView.setWebViewClient(new WebViewClient() {
                @Override public boolean shouldOverrideUrlLoading(WebView view, android.webkit.WebResourceRequest request) {
                    return routeYouTubeNavigation(view, request.getUrl().toString());
                }
                @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return routeYouTubeNavigation(view, url);
                }
                @Override public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    android.util.Log.i("CanliTV", "YouTube page loaded: " + url);
                    if (youtubePlaybackActive) {
                        applyYouTubeVideoScale();
                        // Re-arm the short-lived native controls after WebView navigation;
                        // stale YouTube page callbacks must not leave the drawer handle stuck.
                        showPlayerOverlays();
                        if (fullscreenButton != null) fullscreenButton.setVisibility(View.GONE);
                        if (screenModeButton != null) {
                            // TV Box'ta uzaktan kumandayla FIT/CROP/STRETCH erişimi korunur.
                            screenModeButton.setVisibility(tvLayoutActive || !fullscreen ? View.VISIBLE : View.GONE);
                            if (tvLayoutActive) {
                                screenModeButton.setFocusable(true);
                                screenModeButton.setFocusableInTouchMode(false);
                                screenModeButton.bringToFront();
                            }
                        }
                    }
                }
                @Override public void onReceivedHttpError(WebView view, android.webkit.WebResourceRequest request,
                        android.webkit.WebResourceResponse response) {
                    super.onReceivedHttpError(view, request, response);
                    if (request.isForMainFrame()) {
                        android.util.Log.e("CanliTV", "YouTube main-frame HTTP error: "
                                + response.getStatusCode() + " " + request.getUrl());
                        status.setText("YouTube sayfası HTTP " + response.getStatusCode()
                                + " hatası verdi.");
                    }
                }
                @Override public void onReceivedSslError(WebView view,
                        android.webkit.SslErrorHandler handler, android.net.http.SslError error) {
                    handler.cancel();
                    android.util.Log.e("CanliTV", "YouTube SSL error: " + error);
                    status.setText("YouTube güvenli bağlantısı doğrulanamadı.");
                }
                @Override public void onReceivedError(WebView view, android.webkit.WebResourceRequest request,
                        android.webkit.WebResourceError error) {
                    super.onReceivedError(view, request, error);
                    if (request.isForMainFrame()) {
                        android.util.Log.e("CanliTV", "YouTube page error: " + error.getDescription());
                        status.setText("YouTube sayfası yüklenemedi. İnternet veya WebView sürümünü kontrol edin.");
                    }
                }
                @Override public boolean onRenderProcessGone(WebView view, android.webkit.RenderProcessGoneDetail detail) {
                    android.util.Log.e("CanliTV", "YouTube WebView renderer exited");
                    // A dead renderer must not be navigated or reused. Ignore callbacks
                    // from an older WebView after a channel switch.
                    if (view != youtubeWebView) {
                        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
                        view.destroy();
                        return true;
                    }
                    if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
                    youtubeWebView = null;
                    view.destroy();
                    stopYouTubeWebView();
                    status.setText("YouTube oynatıcı motoru kapandı. Kanalı yeniden açın.");
                    return true;
                }
            });
            webView.setWebChromeClient(new WebChromeClient() {
                @Override public void onShowCustomView(View view, CustomViewCallback callback) {
                    if (youtubeCustomFullscreenView != null) {
                        callback.onCustomViewHidden();
                        return;
                    }
                    youtubeCustomFullscreenView = view;
                    youtubeCustomViewCallback = callback;
                    youtubePreviousSystemUiVisibility = getWindow().getDecorView().getSystemUiVisibility();
                    FrameLayout decor = (FrameLayout) getWindow().getDecorView();
                    view.setBackgroundColor(Color.BLACK);
                    decor.addView(view, new FrameLayout.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
                    view.setKeepScreenOn(true);
                    // YouTube özel tam ekran görünümü yerel kanal kontrollerini örtmesin.
                    attachChannelControlsAboveYouTubeFullscreen(decor);
                    decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
                    hideYouTubeAppChrome();
                }
                @Override public void onHideCustomView() {
                    exitYouTubeCustomFullscreen();
                }
                @Override public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                    String consoleText = message.message() == null ? "" : message.message();
                    String lowerConsole = consoleText.toLowerCase(Locale.ROOT);
                    if (lowerConsole.contains("error") || lowerConsole.contains("153")
                            || lowerConsole.contains("150") || lowerConsole.contains("101")) {
                        android.util.Log.e("CanliTV-YouTube", "Player diagnostic: " + consoleText
                                + " @" + message.sourceId() + ":" + message.lineNumber());
                        if (lowerConsole.contains("153")) {
                            status.setText("YouTube oynatıcı uygulama kimliğini doğrulayamadı (153).");
                        } else if (lowerConsole.contains("101") || lowerConsole.contains("150")) {
                            status.setText("YouTube bu yayının uygulama içinde gömülmesine izin vermiyor.");
                        }
                    } else {
                        android.util.Log.d("CanliTV-YouTube", consoleText + " @"
                                + message.sourceId() + ":" + message.lineNumber());
                    }
                    return true;
                }
            });
            youtubePlaybackActive = true;
            // Enter YouTube with the drawer closed. Its native edge handle is shown
            // briefly by showPlayerOverlays(), then hidden until the video is tapped.
            overlayVisible = false;
            if (overlayPanel != null) {
                overlayPanel.animate().cancel();
                overlayPanel.setAlpha(1f);
                overlayPanel.setVisibility(View.GONE);
            }
            if (channelScroll != null) channelScroll.setVisibility(View.GONE);
            videoFrame.addView(webView, 0, new FrameLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT));
            if (playerView != null) playerView.setVisibility(View.GONE);
            webView.setOnTouchListener((view, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) showPlayerOverlays();
                return false;
            });
            loadYouTubeUrl(webView, liveUrl);
            showPlayerOverlays();
            status.setText("YouTube canlı yayını uygulama içinde açılıyor: " + channelName);
            return true;
        } catch (Exception error) {
            android.util.Log.e("CanliTV", "Could not open YouTube live page: " + channelName, error);
            status.setText("YouTube yayını uygulama içinde açılamadı.");
            Toast.makeText(this, "YouTube yayını uygulama içinde açılamadı.", Toast.LENGTH_LONG).show();
            return false;
        }
    }

    private void exitYouTubeCustomFullscreen() {
        if (youtubeCustomFullscreenView == null) return;
        FrameLayout decor = (FrameLayout) getWindow().getDecorView();
        try { decor.removeView(youtubeCustomFullscreenView); } catch (Exception ignored) { }
        youtubeCustomFullscreenView = null;
        restoreChannelControlsAfterYouTubeFullscreen(decor);
        if (youtubeCustomViewCallback != null) {
            try { youtubeCustomViewCallback.onCustomViewHidden(); } catch (Exception ignored) { }
            youtubeCustomViewCallback = null;
        }
        decor.setSystemUiVisibility(youtubePreviousSystemUiVisibility);
        if (youtubePlaybackActive) hideYouTubeAppChrome();
    }

    private void attachChannelControlsAboveYouTubeFullscreen(FrameLayout decor) {
        if (decor == null || videoFrame == null) return;
        if (youtubeOverlayOriginalParent == null) {
            if (overlayPanel != null && overlayPanel.getParent() instanceof ViewGroup) {
                youtubeOverlayOriginalParent = (ViewGroup) overlayPanel.getParent();
                youtubeOverlayOriginalPanelParams = overlayPanel.getLayoutParams();
            } else if (channelEdgeToggle != null
                    && channelEdgeToggle.getParent() instanceof ViewGroup) {
                youtubeOverlayOriginalParent = (ViewGroup) channelEdgeToggle.getParent();
            }
            if (channelEdgeToggle != null && channelEdgeToggle.getParent() instanceof ViewGroup) {
                youtubeOverlayOriginalEdgeParams = channelEdgeToggle.getLayoutParams();
            }
        }
        if (overlayPanel != null && overlayPanel.getParent() == videoFrame) {
            android.view.ViewGroup.LayoutParams source = overlayPanel.getLayoutParams();
            FrameLayout.LayoutParams target = source instanceof FrameLayout.LayoutParams
                    ? new FrameLayout.LayoutParams((FrameLayout.LayoutParams) source)
                    : new FrameLayout.LayoutParams(dp(236),
                            ViewGroup.LayoutParams.MATCH_PARENT, Gravity.LEFT | Gravity.CENTER_VERTICAL);
            videoFrame.removeView(overlayPanel);
            decor.addView(overlayPanel, target);
        }
        if (channelEdgeToggle != null && channelEdgeToggle.getParent() == videoFrame) {
            android.view.ViewGroup.LayoutParams source = channelEdgeToggle.getLayoutParams();
            FrameLayout.LayoutParams target = source instanceof FrameLayout.LayoutParams
                    ? new FrameLayout.LayoutParams((FrameLayout.LayoutParams) source)
                    : new FrameLayout.LayoutParams(dp(54), dp(124), Gravity.LEFT | Gravity.CENTER_VERTICAL);
            videoFrame.removeView(channelEdgeToggle);
            decor.addView(channelEdgeToggle, target);
        }
        if (overlayPanel != null) {
            overlayPanel.setElevation(dp(30));
            overlayPanel.bringToFront();
        }
        if (channelEdgeToggle != null) {
            channelEdgeToggle.setElevation(dp(32));
            channelEdgeToggle.bringToFront();
            channelEdgeToggle.setVisibility(View.VISIBLE);
        }
    }

    private void restoreChannelControlsAfterYouTubeFullscreen(FrameLayout decor) {
        if (youtubeOverlayOriginalParent == null) return;
        if (overlayPanel != null && overlayPanel.getParent() == decor) {
            decor.removeView(overlayPanel);
            if (youtubeOverlayOriginalPanelParams != null) {
                youtubeOverlayOriginalParent.addView(overlayPanel, youtubeOverlayOriginalPanelParams);
            } else {
                youtubeOverlayOriginalParent.addView(overlayPanel);
            }
        }
        if (channelEdgeToggle != null && channelEdgeToggle.getParent() == decor) {
            decor.removeView(channelEdgeToggle);
            if (youtubeOverlayOriginalEdgeParams != null) {
                youtubeOverlayOriginalParent.addView(channelEdgeToggle, youtubeOverlayOriginalEdgeParams);
            } else {
                youtubeOverlayOriginalParent.addView(channelEdgeToggle);
            }
        }
        if (overlayPanel != null) overlayPanel.setElevation(dp(8));
        if (channelEdgeToggle != null) channelEdgeToggle.setElevation(dp(10));
        youtubeOverlayOriginalParent = null;
        youtubeOverlayOriginalPanelParams = null;
        youtubeOverlayOriginalEdgeParams = null;
    }

    // Android WebView varsayılan olarak HTTP Referer göndermez. YouTube'un
    // gömülü oynatıcısı uygulama istemcisini tanıyabilsin diye resmî paket kimliğini
    // HTTPS origin olarak ilet; kullanıcı aracısını taklit etme.
    private void loadYouTubeUrl(WebView view, String url) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Referer", "https://" + getPackageName() + "/");
        view.loadUrl(url, headers);
    }

    // YouTube /live önce normal watch sayfasına yönlenebilir. Bu sayfayı
    // göstermek yerine aynı video kimliğini yalnızca gömülü oynatıcıda aç.
    // Böylece ana sayfa, öneri akışı ve normal watch sayfası arayüzü yüklenmez.
    private boolean routeYouTubeNavigation(WebView view, String url) {
        if (url == null) return false;
        try {
            android.net.Uri uri = android.net.Uri.parse(url);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
            String path = uri.getPath() == null ? "" : uri.getPath();
            if (host.equals("www.youtube.com") || host.equals("m.youtube.com")
                    || host.equals("youtube.com")) {
                String videoId = null;
                if (path.equals("/watch")) {
                    videoId = uri.getQueryParameter("v");
                } else if (path.matches("/live/[A-Za-z0-9_-]{11}")) {
                    videoId = path.substring("/live/".length());
                }
                if (videoId != null && videoId.matches("[A-Za-z0-9_-]{11}")) {
                    String embedUrl = "https://www.youtube.com/embed/" + videoId
                            + "?autoplay=1&playsinline=1&controls=1&rel=0&enablejsapi=1";
                    loadYouTubeUrl(view, embedUrl);
                    return true;
                }
            }
            // Resmî kanal /live giriş sayfası JS yönlendirmesi yapabilsin; diğer
            // YouTube ana sayfa/arama/öneri sayfalarına geçişi engelle.
            boolean officialLiveLanding = path.matches("/@[^/]+/live")
                    || path.matches("/channel/UC[A-Za-z0-9_-]{20,}/live");
            if (host.endsWith("youtube.com") && !path.startsWith("/embed/")
                    && !officialLiveLanding) {
                return true;
            }
        } catch (Exception error) {
            android.util.Log.w("CanliTV", "YouTube navigation rejected: " + url, error);
            return true;
        }
        return false;
    }

    private void stopYouTubeWebView() {
        exitYouTubeCustomFullscreen();
        cancelChannelOverlayAutoHide();
        youtubePlaybackActive = false;

        // YouTube modunda gizlenen uygulama kategori kontrollerini normal oynatıcıya
        // dönerken açıkça geri yükle. Bu işlem WebView zaten kapanmış olsa da yapılmalı.
        if (categoryAccordionHeader != null) {
            categoryAccordionHeader.setVisibility(View.VISIBLE);
        }
        updateCategoryAccordionVisibility();

        if (youtubeWebView == null) {
            if (playerView != null) playerView.setVisibility(View.VISIBLE);
            return;
        }
        try {
            youtubeWebView.stopLoading();
            youtubeWebView.loadUrl("about:blank");
            videoFrame.removeView(youtubeWebView);
            youtubeWebView.destroy();
        } catch (Exception ignored) { }
        youtubeWebView = null;
        if (playerView != null) playerView.setVisibility(View.VISIBLE);
    }

    private String youtubeChannelId(String channelName, String youtubeUrl) {
        String key = normalizeChannelName(channelName);
        if (key.equals("cnnturk")) return "UCV6zcRug6Hqp1UX_FdyUeBg";
        if (key.equals("sozcutv") || key.equals("sozcutelevizyonu")) return "UCOulx_rep5O4i9y6AyDqVvw";
        if (key.equals("tlc")) return "UCFRlf6tcfcWl1R1yQvR1IrA";
        if (key.equals("dmax")) return "UCuEgo07zsZr_FTcNTETRS5Q";
        if (key.equals("akittv")) return "UCbaLyHJp6S9Lsj6oT9aJsQw";
        if (key.equals("tvnet")) return "UC8rh34IlJTN0lDZlTwzWzjg";
        if (key.equals("trthaber")) return "UCBgTP2LOFVPmq15W-RH-WXA";
        if (key.equals("ntv")) return "UC9TDTjbOjFB9jADmPhSAPsw";
        if (key.equals("ahaber")) return "UCKQhfw-lzz0uKnE1fY1PsAA";
        if (key.equals("haberturk")) return "UCn6dNfiRE_Xunu7iMyvD7AA";
        if (youtubeUrl != null) {
            Matcher matcher = Pattern.compile("/channel/(UC[A-Za-z0-9_-]{20,})").matcher(youtubeUrl);
            if (matcher.find()) return matcher.group(1);
        }
        return "";
    }

    private void addYouTubeBackup(Channel channel, String label, String channelId) {
        if (channel == null || channelId == null || channelId.isEmpty()) return;
        String url = "https://www.youtube.com/channel/" + channelId + "/live";
        for (StreamVariant variant : channel.variants) {
            if (variant.youtube && url.equals(variant.url)) return;
        }
        channel.variants.add(new StreamVariant(label + " · uygulama içi", url, true));
    }

    // Android 9 / Amlogic cihazlarda kanal değişiminden önce önceki MediaCodec
    // oturumunu durdurup medya öğelerini temizle; ardından yeni yayını tek sırada başlat.
    private void startStreamSafely(String channelName, String streamUrl) {
        if (player == null) throw new IllegalStateException("Oynatıcı hazır değil.");
        lastPlaybackStartAtMs = android.os.SystemClock.elapsedRealtime();
        lastPlaybackAction = "stop-old-player:" + channelName;
        android.util.Log.i("UmutTV-Playback", "stage=stop-old-player channel=" + channelName
                + " state=" + player.getPlaybackState() + " isPlaying=" + player.isPlaying());
        player.stop();
        player.clearMediaItems();
        lastPlaybackAction = "set-media-item:" + channelName;
        player.setMediaItem(MediaItem.fromUri(streamUrl));
        if (qualityButton != null) qualityButton.setText("⚙  " + qualityName(preferredVideoHeight()));
        lastPlaybackAction = "prepare:" + channelName;
        player.prepare();
        lastPlaybackAction = "play:" + channelName;
        player.play();
        android.util.Log.i("UmutTV-Playback", "stage=play-requested channel=" + channelName
                + " state=" + player.getPlaybackState());
    }

    private void play(int index) {
        if (index < 0 || index >= channels.size()) return;
        Channel channel = channels.get(index);
        lastPlaybackAction = "channel-selected:" + channel.name;
        android.util.Log.i("UmutTV-Playback", "stage=channel-selected index=" + index
                + " name=" + channel.name + " urlType="
                + (channel.url == null ? "null" : (channel.url.contains("youtube.com") || channel.url.contains("youtu.be") ? "youtube" : "direct")));
        // Her kumanda geçişi yeni bir oynatma oturumu başlatır; önceki hata kurtarma
        // işlemlerinin geç gelen sonuçları bu oturumu değiştiremez.
        playbackGeneration++;
        selectedChannel = index;
        repairingPlayback = false;
        attemptedPlaybackUrls.clear();
        if (channel.url != null) attemptedPlaybackUrls.add(channel.url);
        // Kanal geçişinde 100+ satırı ve logoları yeniden üretme; yalnızca
        // mevcut satırların seçili durumunu güncelle. Bu, özellikle düşük
        // güçlü Android TV kutularında ana iş parçacığı yükünü azaltır.
        try {
            renderQuickSelectionOnly(index);
            updateNowPlayingForChannel(channel);
            showChannelLogoOverlay(channel);
            if (status != null) status.setText("Yayın açılıyor...");
        } catch (RuntimeException ex) {
            android.util.Log.e("UmutTV-Playback", "Channel UI preparation failed: " + channel.name, ex);
            Toast.makeText(this, "Kanal bilgileri gösterilemedi.", Toast.LENGTH_SHORT).show();
        }
        if (channel.url != null && (channel.url.contains("youtube.com/") || channel.url.contains("youtu.be/") || channel.url.contains("kudustv.com.tr/canli-yayin"))) {
            // WebView yayınına geçerken önceki MediaCodec oturumunu da serbest bırak.
            if (player != null) {
                lastPlaybackAction = "switch-to-youtube:" + channel.name;
                player.stop();
                player.clearMediaItems();
            }
            if (playYouTubeInApp(channel.name, channel.url)) {
                showPlayerOverlays();
                if (!fullscreen) toggleFullscreen();
            } else {
                status.setText("Bu kanalın YouTube yayını uygulama içinde açılamadı; harici tarayıcıya yönlendirme yapılmadı.");
            }
            return;
        }
        stopYouTubeWebView();
        try {
            startStreamSafely(channel.name, channel.url);
            showPlayerOverlays();
            // Kanal listesinden ilk seçimde otomatik tam ekrana geç; sonraki kanal seçimlerinde
            // zaten tam ekrandaysa görünümü ve kanal panelini koru.
            if (!fullscreen) toggleFullscreen();
        } catch (Exception ex) {
            lastPlaybackAction = "start-failed:" + channel.name + ":" + ex.getClass().getSimpleName();
            android.util.Log.e("CanliTV", "Channel start failed: " + channel.name, ex);
            status.setText("Kanal başlatılamadı: " + ex.getClass().getSimpleName()
                + (ex.getMessage() == null ? "" : " · " + ex.getMessage()));
            Toast.makeText(this, "Yayın başlatılamadı. Başka bir kanal deneyin.", Toast.LENGTH_LONG).show();
        }
    }

    private void logDeviceProfile() {
        try {
            android.app.ActivityManager.MemoryInfo memory = new android.app.ActivityManager.MemoryInfo();
            ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(memory);
            android.util.Log.i("UmutTV-Hardware",
                    "model=" + android.os.Build.MODEL
                    + ", manufacturer=" + android.os.Build.MANUFACTURER
                    + ", hardware=" + android.os.Build.HARDWARE
                    + ", device=" + android.os.Build.DEVICE
                    + ", product=" + android.os.Build.PRODUCT
                    + ", android=" + android.os.Build.VERSION.RELEASE
                    + ", sdk=" + android.os.Build.VERSION.SDK_INT
                    + ", abis=" + java.util.Arrays.toString(android.os.Build.SUPPORTED_ABIS)
                    + ", totalRamMB=" + (memory.totalMem / (1024 * 1024))
                    + ", freeRamMB=" + (memory.availMem / (1024 * 1024))
                    + ", appMaxHeapMB=" + (Runtime.getRuntime().maxMemory() / (1024 * 1024))
                    + ", logoCacheMB=" + (logoCacheBudgetBytes / (1024 * 1024)));
        } catch (Exception ex) {
            android.util.Log.w("UmutTV-Hardware", "Device profile could not be read", ex);
        }
    }

    // Java tarafında beklenmedik kapanma olursa bir sonraki açılışta nedeni göstermek için kayıt tut.
    private void installCrashReporter() {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try {
                java.io.File report = new java.io.File(getFilesDir(), "umut-tv-crash.txt");
                try (java.io.PrintWriter out = new java.io.PrintWriter(
                        new java.io.OutputStreamWriter(new java.io.FileOutputStream(report, false),
                                java.nio.charset.StandardCharsets.UTF_8))) {
                    out.println("Umut TV beklenmedik kapanma kaydı");
                    out.println("Saat: " + new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT)
                            .format(new java.util.Date()));
                    out.println("Android: " + android.os.Build.VERSION.RELEASE
                            + " / SDK " + android.os.Build.VERSION.SDK_INT);
                    out.println("Cihaz: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL);
                    out.println("Donanım: " + android.os.Build.HARDWARE + " / " + android.os.Build.DEVICE
                            + " / " + android.os.Build.PRODUCT);
                    out.println("ABI: " + java.util.Arrays.toString(android.os.Build.SUPPORTED_ABIS));
                    out.println("Uygulama azami heap: " + (Runtime.getRuntime().maxMemory() / (1024 * 1024)) + " MB");
                    android.app.ActivityManager.MemoryInfo memory = new android.app.ActivityManager.MemoryInfo();
                    ((android.app.ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(memory);
                    out.println("Sistem boş RAM: " + (memory.availMem / (1024 * 1024)) + " MB"
                            + " / düşük bellek: " + memory.lowMemory);
                    out.println("Son oynatma adımı: " + lastPlaybackAction);
                    out.println("Thread: " + thread.getName());
                    error.printStackTrace(out);
                }
            } catch (Throwable ignored) { }
            if (previous != null) previous.uncaughtException(thread, error);
            else android.os.Process.killProcess(android.os.Process.myPid());
        });
    }

    private void showPreviousCrashReport() {
        java.io.File report = new java.io.File(getFilesDir(), "umut-tv-crash.txt");
        if (!report.isFile()) return;
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(report.toPath());
            String details = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
            if (details.length() > 7000) details = details.substring(0, 7000);
            final String reportText = details;
            new android.app.AlertDialog.Builder(this)
                .setTitle("Önceki kapanma kaydı")
                .setMessage("Umut TV beklenmedik şekilde kapanmış. Bu kayıt sorunun kaynağını bulmamıza yardımcı olacak.\n\n"
                        + reportText)
                .setPositiveButton("Kaydı kopyala", (dialog, which) -> {
                    android.content.ClipboardManager clipboard =
                        (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Umut TV hata kaydı", reportText));
                    Toast.makeText(this, "Hata kaydı panoya kopyalandı.", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Kapat", null)
                .show();
        } catch (Exception ex) {
            android.util.Log.e("UmutTV-CrashReport", "Önceki kapanma kaydı okunamadı", ex);
        }
    }

    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        android.util.Log.w("UmutTV-Memory", "onTrimMemory level=" + level
                + ", logoCache=" + channelLogoCache.size() + " bytes");
        if (level >= TRIM_MEMORY_RUNNING_LOW)
            channelLogoCache.trimToSize(Math.max(1024 * 1024, logoCacheBudgetBytes / 2));
        if (level >= TRIM_MEMORY_BACKGROUND) channelLogoCache.evictAll();
    }

    @Override protected void onStop() {
        super.onStop();
        if (player != null) {
            android.util.Log.i("UmutTV-Lifecycle", "onStop: playback paused, channel="
                    + selectedChannel + ", state=" + player.getPlaybackState()
                    + ", isPlaying=" + player.isPlaying());
            player.pause();
        }
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        cancelChannelOverlayAutoHide();
        if (pendingRemoteChannelSwitch != null) remoteChannelSwitchHandler.removeCallbacks(pendingRemoteChannelSwitch);
        pendingRemoteChannelSwitch = null;
        pendingRemoteChannelIndex = -1;
        stopYouTubeWebView();
        if (player != null) {
            android.util.Log.i("UmutTV-Lifecycle", "onDestroy: releasing player");
            player.release();
            player = null;
        }
        io.shutdownNow();
        channelLogoExecutor.shutdownNow();
    }

    // Unicode güç glifi bazı cihaz fontlarında görünmediğinden simgeyi Canvas ile çiz.
    private final class PowerIconView extends View {
        private final Paint iconPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        PowerIconView() { super(MainActivity.this); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float cx=getWidth()*0.5f, cy=getHeight()*0.5f;
            float radius=Math.min(getWidth(),getHeight())*0.235f;
            iconPaint.setStyle(Paint.Style.STROKE);
            iconPaint.setStrokeWidth(getResources().getDisplayMetrics().density * 2.2f);
            iconPaint.setStrokeCap(Paint.Cap.ROUND);
            iconPaint.setColor(0xFFFF8B91);
            canvas.drawArc(new RectF(cx-radius,cy-radius,cx+radius,cy+radius),135f,270f,false,iconPaint);
            canvas.drawLine(cx,cy-radius-dp(5),cx,cy+dp(1),iconPaint);
        }
    }
}