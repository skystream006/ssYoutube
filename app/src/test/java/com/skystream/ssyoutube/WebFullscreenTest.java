package com.skystream.ssyoutube;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class WebFullscreenTest {
    private MainActivity activity;
    private FrameLayout root;
    private PlaybackWebView webView;
    private NativePlayerView nativePlayer;
    private ImageButton settings;
    private TextView stats;
    private WebChromeClient chrome;
    private SharedPreferences prefs;

    @Before
    public void setUp() {
        // Attach without onCreate: these tests must not start update checks or extraction.
        activity = Robolectric.buildActivity(MainActivity.class).get();
        prefs = activity.getSharedPreferences("ssyoutube_prefs", Context.MODE_PRIVATE);
        prefs.edit().clear().commit();
        ReflectionHelpers.setField(activity, "prefs", prefs);
        root = new FrameLayout(activity);
        webView = new PlaybackWebView(activity, null);
        nativePlayer = new NativePlayerView(activity, PlaybackEngine.EXOPLAYER,
                new NativePlayerView.Listener() {
                    @Override public void onClose() { }
                    @Override public void onMinimize() { }
                    @Override public void onToggleFullscreen() { }
                });
        settings = new ImageButton(activity);
        stats = new TextView(activity);
        for (View view : new View[] {webView, nativePlayer, stats, settings}) {
            root.addView(view, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        ReflectionHelpers.setField(activity, "rootContainer", root);
        ReflectionHelpers.setField(activity, "webView", webView);
        ReflectionHelpers.setField(activity, "nativePlayer", nativePlayer);
        ReflectionHelpers.setField(activity, "settingsButton", settings);
        ReflectionHelpers.setField(activity, "statsOverlay", stats);
        chrome = activity.new YouTubeWebChromeClient();
    }

    @After
    public void tearDown() {
        chrome.onHideCustomView();
        nativePlayer.release();
        webView.destroy();
    }

    @Test
    public void fullscreenSurvivesRelayoutAndRestoresBrowsingAndSystemBars() {
        View decor = activity.getWindow().getDecorView();
        int originalUi = View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        decor.setSystemUiVisibility(originalUi);
        View video = new FrameLayout(activity);
        int[] hidden = {0};
        chrome.onShowCustomView(video, () -> hidden[0]++);

        assertSame(root, video.getParent());
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, video.getLayoutParams().width);
        assertEquals(ViewGroup.LayoutParams.MATCH_PARENT, video.getLayoutParams().height);
        assertEquals(View.INVISIBLE, webView.getVisibility());
        assertTrue((decor.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_FULLSCREEN) != 0);
        assertTrue((decor.getSystemUiVisibility() & View.SYSTEM_UI_FLAG_HIDE_NAVIGATION) != 0);
        ReflectionHelpers.callInstanceMethod(activity, "updatePlayerLayout");
        assertEquals(View.INVISIBLE, webView.getVisibility());
        assertTrue(root.indexOfChild(video) > root.indexOfChild(nativePlayer));
        assertTrue(root.indexOfChild(settings) > root.indexOfChild(video));
        assertTrue(root.indexOfChild(stats) > root.indexOfChild(video));

        chrome.onHideCustomView();
        chrome.onHideCustomView();
        assertNull(video.getParent());
        assertEquals(View.VISIBLE, webView.getVisibility());
        assertEquals(originalUi, decor.getSystemUiVisibility());
        assertEquals(1, hidden[0]);
    }

    @Test
    public void duplicateRequestIsRejectedAndBackExitsOnlyTheActiveView() {
        View video = new FrameLayout(activity);
        View duplicate = new FrameLayout(activity);
        int[] hidden = {0, 0};
        chrome.onShowCustomView(video, () -> hidden[0]++);
        chrome.onShowCustomView(duplicate, () -> hidden[1]++);
        assertSame(root, video.getParent());
        assertNull(duplicate.getParent());
        assertEquals(0, hidden[0]);
        assertEquals(1, hidden[1]);

        assertTrue(activity.onKeyDown(KeyEvent.KEYCODE_BACK,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
        assertEquals(1, hidden[0]);
        assertNull(video.getParent());
        assertEquals(View.VISIBLE, webView.getVisibility());
    }

    @Test
    public void nativeFullscreenAndDestructionDoNotAcceptWebFullscreen() {
        int[] hidden = {0};
        View video = new FrameLayout(activity);
        chrome.onShowCustomView(video, () -> hidden[0]++);
        ReflectionHelpers.callInstanceMethod(activity, "setPlayerFullscreen",
                ReflectionHelpers.ClassParameter.from(boolean.class, true));
        assertNull(video.getParent());
        assertEquals(1, hidden[0]);
        View rejected = new FrameLayout(activity);
        chrome.onShowCustomView(rejected, () -> hidden[0]++);
        assertNull(rejected.getParent());
        assertEquals(2, hidden[0]);
        ReflectionHelpers.callInstanceMethod(activity, "setPlayerFullscreen",
                ReflectionHelpers.ClassParameter.from(boolean.class, false));
        ReflectionHelpers.setField(activity, "destroying", true);
        chrome.onShowCustomView(rejected, () -> hidden[0]++);
        assertNull(rejected.getParent());
        assertEquals(3, hidden[0]);
    }

    @Test
    public void webFullscreenDefaultsToLandscapeAndRestoresPreviousOrientation() {
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_USER);
        chrome.onShowCustomView(new FrameLayout(activity), () -> { });
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                activity.getRequestedOrientation());
        chrome.onHideCustomView();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_FULL_USER,
                activity.getRequestedOrientation());
    }

    @Test
    public void savedSettingChangesActiveWebFullscreenWithoutLosingExitOrientation() {
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        setLandscape(false);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
                activity.getRequestedOrientation());
        assertFalse(prefs.getBoolean("fullscreen_landscape_enabled", true));
        chrome.onShowCustomView(new FrameLayout(activity), () -> { });
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED, activity.getRequestedOrientation());
        setLandscape(true);
        assertTrue(prefs.getBoolean("fullscreen_landscape_enabled", false));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                activity.getRequestedOrientation());
        setLandscape(false);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED, activity.getRequestedOrientation());
        chrome.onHideCustomView();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
                activity.getRequestedOrientation());
    }

    @Test
    public void nativeFullscreenUsesSameSettingAcrossWebToNativeTransition() {
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT);
        chrome.onShowCustomView(new FrameLayout(activity), () -> { });
        setNativeFullscreen(true);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                activity.getRequestedOrientation());
        setLandscape(false);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED, activity.getRequestedOrientation());
        setNativeFullscreen(false);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT,
                activity.getRequestedOrientation());
        setNativeFullscreen(true);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED, activity.getRequestedOrientation());
        setLandscape(true);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
                activity.getRequestedOrientation());
        setNativeFullscreen(false);
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT,
                activity.getRequestedOrientation());
    }

    private void setLandscape(boolean enabled) {
        ReflectionHelpers.callInstanceMethod(activity, "setFullscreenLandscapeEnabled",
                ReflectionHelpers.ClassParameter.from(boolean.class, enabled));
    }

    @Test
    public void disabledSettingLocksEitherStartingOrientationAndRestoresItOnExit() {
        setLandscape(false);
        for (int orientation : new int[] {ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}) {
            activity.setRequestedOrientation(orientation);
            chrome.onShowCustomView(new FrameLayout(activity), () -> { });
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED,
                    activity.getRequestedOrientation());
            chrome.onHideCustomView();
            assertEquals(orientation, activity.getRequestedOrientation());
            setNativeFullscreen(true);
            assertEquals(ActivityInfo.SCREEN_ORIENTATION_LOCKED,
                    activity.getRequestedOrientation());
            setNativeFullscreen(false);
            assertEquals(orientation, activity.getRequestedOrientation());
        }
    }

    private void setNativeFullscreen(boolean fullscreen) {
        ReflectionHelpers.callInstanceMethod(activity, "setPlayerFullscreen",
                ReflectionHelpers.ClassParameter.from(boolean.class, fullscreen));
    }
}
