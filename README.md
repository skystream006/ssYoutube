# ssYouTube

An Android app that uses the YouTube website for browsing and offers embedded mpv
or adaptive Media3/ExoPlayer playback with NewPipeExtractor. The browsing session stays signed in;
playback extraction is separate and anonymous.

## Features

- **YouTube mobile only** – loads `https://m.youtube.com/` with a mobile user agent.
  Links to other sites are blocked from opening outside the app (`SiteScope`), while
  YouTube and the Google sign-in domains stay in-app.
- **YouTube link handling** – the app can be selected as the default handler for
  YouTube web links and opens incoming YouTube links directly in the WebView.
  In Preferences, tap **Set as default for YouTube links** to open Android's supported-link
  settings for ssYouTube (or app info on older devices). Enable **Open supported links**
  and select the YouTube addresses if shown. Android requires user confirmation; the app
  cannot change these defaults itself. If another app still opens the links, clear its
  link defaults first.
- **Persistent sign-in** – cookies are accepted (including third-party cookies needed by
  the Google account flow) and flushed to disk on pause, and DOM storage is enabled, so
  the session survives app restarts.
- **Preferences** – a floating settings button is available on every page in mobile
  and desktop modes, including during fullscreen playback and above the miniplayer.
  Hold it continuously for **3 seconds** to hide it for **5 seconds**, after which it
  reappears automatically. Normal taps still open/close Preferences; releasing early
  opens/closes the panel, while dragging outside the button or interrupting the touch
  cancels the hold. The remaining hidden time survives activity recreation.
  It opens a preferences dialog with icon buttons for
  back/forward/reload/home navigation, plus **Default language** above **Appearance**,
  the theme (system/light/dark) and the site mode
  (mobile or desktop, `Preferences`), mirroring a browser's "desktop site" toggle.
  Default language starts as **English** and is saved across app restarts. New video loads,
  retries, and restored playback use it for extraction and prefer matching audio tracks
  (including regional variants); manifest playback uses the same audio-language preference.
  If that language is unavailable, playback falls back to the original or available audio.
  This does not translate videos or change the app UI; changing it does not interrupt a
  video that is already playing.
  **Ad-Blocker Settings** starts collapsed each time Preferences opens. Expand it for
  **Playback engine**, **Enable adblocking**, and **Patched AdBlocking**.
  **Playback engine** offers **YouTube web player**, **mpv** and
  **ExoPlayer (adaptive, default)**, saved across restarts. Without a saved choice,
  ExoPlayer is selected. Existing engine choices are preserved, and explicitly saved
  legacy mpv-on/off choices migrate to mpv/web respectively. Switching stops native playback (including
  the miniplayer and pending extraction), releases the old engine, and reloads the page.
  The web player's fullscreen button expands video inside the app and hides system bars;
  Android Back exits fullscreen before navigating. Preferences remains available above
  fullscreen video.
  **Enable adblocking** is available only with the web player and starts off. The choice is
  saved across restarts. Either native engine disables adblocking and hides its controls,
  without forgetting that choice; returning to the web player restores it. Changing adblocking reloads the
  current page so disabling it removes that option's filters from the document;
  independently enabled patched filtering remains active.
  This is a lightweight, bundled rule-based engine, not uBlock Origin or a full
  EasyList/Adblock Plus implementation. It blocks selected advertising requests and hides
  page ad containers. A bundled YouTube script also removes known pre-roll, mid-roll and
  post-roll ad scheduling from player data before the web player consumes it, filters
  explicitly marked Shorts ad entries, and clicks available skip buttons in an ad-playing
  player as a fallback. It does not bypass anti-adblock checks or remove creator sponsorships.
  YouTube changes and server-stitched ads can still defeat these filters.
  **Patched AdBlocking** is a separate, default-off switch, available with the web player.
  It works independently of **Enable adblocking** and extends the shared player-data
  filtering to text responses, feed/search ad components, merchandise and product panels,
  identified Premium promotions, shopping end cards, and paid-promotion labels.
  Its reversible UI fallback also dismisses supported ad popups through their close buttons.
  Either switch can be used alone or both can be enabled together. Both choices are saved,
  temporarily inactive with either native engine, and changing either reloads the page.
  This is a ReVanced-inspired WebView adaptation, not a YouTube APK patcher;
  it does not download or install another app.
  **Hide related videos** and **Hide header** are independent button toggles on the same
  row, always available regardless of site mode or page. **Hide header** hides the desktop
  masthead or mobile header bar and collapses its reserved vertical space. Both choices
  are saved and reapplied after navigation or reloads; toggle them off to restore the
  hidden elements and their spacing.
  **Block Page elements** provides eight independent YouTube filters and an
  **Enable Background Audio** switch, described below.
  These page customizations remain active with every player and with adblocking off.
  Back and forward behave like a browser's buttons: repeated history entries for the same
  page (created by the YouTube single page app) are skipped so every press changes page
  (`NavigationHistory`).
- **In-app updates** – on launch, checks this repository's latest GitHub Release and
  announces newer versions without downloading. In Preferences, **Check for updates**
  reports when the app is current, or downloads a newer APK to app-private cache and opens
  Android's installer. While downloading, Preferences shows an inline progress bar and
  downloaded/total KB, using the release asset size even if the HTTP response omits its
  length. Progress stays current when you reopen Preferences or recreate the activity;
  it disappears when the update finishes or fails. Android 8+ may first ask you to allow
  installs from ssYouTube; return to the app to continue. Installation always requires
  Android's confirmation.
  Downloads are checked for the expected version, a higher Android version code, matching
  package name and signing certificate. Network/release failures can be retried in Preferences.
  Only **Manual APK Release** publishes GitHub Releases for in-app updates;
  automatic main-branch and pull-request builds upload workflow artifacts, not releases.
- **Music server** – the compact, shaded row in Preferences connects to
  [ssYTDLP_Server](https://github.com/skystream006/ssYTDLP_Server).
  Tap **Login to Music Server**, enter the server's configured HTTPS passkey origin
  (including its port), and authorize with your passkey in your external browser.
  Return to ssYouTube after approval; your YouTube sign-in is not shared with the server.
  Use an existing approved server account and a certificate trusted by both Android
  and the browser. Cleartext HTTP and certificate-validation bypasses are not supported.
  Browser login uses the server's `com.ssytdlp.app:/oauth/callback` redirect, a random
  state and S256 PKCE. If Android asks which app should handle the return link,
  choose ssYouTube; the server uses a shared private-use scheme, not a verified app link.
  Pending login details and the resulting session are encrypted
  using Android Keystore and excluded from backup. Sessions survive app restarts;
  expired or revoked sessions require a new login. Retry or cancel an unfinished login
  from the same row. The × button forgets the local session, not the browser's login;
  it does not revoke the session on the server.
  After login, **Send playlist** submits the current page URL to `POST /api/jobs`
  as a video job; this button is hidden unless the page has a nonempty `list` parameter.
  **Send media** removes playlist parameters before submitting just the current video
  (including Shorts). When browsing elsewhere with a native miniplayer, it sends that
  player's video instead. It is disabled when no media is selected.
  Both actions show success/failure inline and disable repeat submissions while busy.
  On a network failure, check the server's job list before retrying: the request may
  have arrived even when its response did not.
- **Native video playback** – with **mpv** or **ExoPlayer** selected, watch links, live-video links,
  embedded-video links and `youtu.be` links open in the selected embedded player.
  mpv uses the same `loadfile` network-URL operation as mpv-android's **Open URL**.
  No external player app is launched or required.
  NewPipeExtractor resolves the media directly, off the UI thread, without a third-party
  extraction proxy. A YouTube watch/share URL is a webpage, not a media stream: mpv-android's
  Open URL does not replace this extraction step. Media3 supplies shared controls for
  both engines and also performs decoding/network playback when ExoPlayer is selected.
  The native player provides
  play/pause, seeking, fullscreen, a miniplayer, and explicit retry after extraction/playback
  failures. Timestamp links are supported. **Enable Background Audio** is on by default:
  switching apps or turning the screen off keeps audio playing. Turning it off restores
  pausing when leaving the activity. Closing
  the player cancels pending extraction, and destroying the activity releases its resources.
  The same native player is used across fullscreen and miniplayer transitions.
  mpv's stream selection remains unchanged, supporting progressive video, separate video/audio
  tracks and available HLS/DASH manifests; it does not automatically change quality with bandwidth.
  Neither engine has a manual quality selector.
  In mpv, separate audio is appended with `change-list audio-files append` after
  initialization and before `loadfile`; CLI-only list suffixes are not libmpv option names.
  Each selected video gets its own mpv handle; fullscreen/miniplayer transitions retain
  that handle and only change its surface size. Closing or replacing a video destroys its
  handle, and callbacks from that handle cannot update the replacement.
  Startup reads only playback fields after NewPipe's page fetch, not the full `StreamInfo`
  metadata/related-item aggregation. Live playback tries HLS, then DASH, before building
  direct-stream lists; mpv on-demand playback only reads manifests if direct streams are unavailable.
  If a matching separate audio track is needed, an equally compatible, equal-resolution
  video-only stream avoids downloading unused muxed audio without reducing frame rate.
  Resolution and language preferences are unchanged. mpv starts without forced initial
  cache filling and resumes cache stalls
  after 0.5 seconds of buffered media (rather than the upstream 1-second refill threshold),
  while retaining automatic buffering and the 64 MiB forward/16 MiB backward cache limits.
  This shorter refill can cause more frequent stalls on marginal connections; it does not
  increase network throughput or skip format probing, TLS verification, or required extraction
  requests. End-to-end startup time still depends on YouTube, the connection and the device.
- **Adaptive ExoPlayer** – the default engine provides segment-based quality changes up to
  1080p. Select it in **Preferences → Ad-Blocker Settings → Playback engine →
  ExoPlayer (adaptive, default)**. It prefers available
  HLS/DASH manifests. For on-demand videos without a manifest, it builds an in-memory static
  DASH manifest from NewPipe's video-only formats, real initialization/index byte ranges,
  codec/bitrate metadata and the preferred separate audio track. ExoPlayer reads the indexes
  and requests media segments; it does not replace whole video URLs when changing quality.
  Incompatible codec families stay in separate adaptation sets.
  A conservative initial bandwidth estimate starts with a smaller representation when available.
  Media3 then uses measured throughput and buffered duration to increase/decrease quality,
  retaining its normal hysteresis to avoid repeated switching. Startup needs 750 ms of buffer,
  rebuffering needs 2.5 seconds, and forward buffering targets 15–50 seconds within a 64 MiB
  allocation target. This does not guarantee stall-free playback on an insufficient connection.
  When no usable adaptive ladder is available, a playable fixed stream remains available;
  the toolbar says **ExoPlayer (fixed quality)** when selected tracks cannot adapt.
  Both native engines share language preferences, timestamps, retry, gestures, fullscreen,
  miniplayer, background audio and watch-history handling. Live manifests keep live-edge startup.
- **Shorts in the WebView** – direct `/shorts` pages stay on YouTube's web player, including
  incoming Shorts links and single-page navigation. Entering Shorts closes any native
  playback so the two players do not play together.
- **Browsing WebView** – the site remains available for search, channels, comments,
  and account interactions. Turn off **Block YouTube distracting elements** to show
  comments, video info and sign-in/menu controls. With either native engine, outside Shorts, web media
  playback and previews are disabled,
  including after single-page navigation. Web player containers, placeholders, and their
  reserved height are collapsed in mobile and desktop layouts outside Shorts, leaving the
  native player as the only video area on those pages. Only validated
  YouTube main-frame navigation can select native playback; sign-in pages do not receive
  the playback bridge. With either native engine, adblocking is entirely inactive, including on
  Shorts, so feed ads and shopping promotions may appear; **Block Page elements** is
  independent and still applies. With the web player selected, optional
  adblocking filters WebView requests (and service-worker requests where supported) and
  applies cosmetic styles and video-ad filtering only on supported HTTPS YouTube pages.
  Google sign-in pages, main-frame navigation, native extraction and media transport
  are not filtered.
- **Playback limitations** – extracting a content stream avoids the web player's ad
  scheduling; it does not guarantee that YouTube will always supply a playable stream.
  YouTube changes, region restrictions, bot checks, and unavailable videos can prevent
  extraction. Signed-in cookies are never passed to the extractor: private, purchased,
  members-only, or age-restricted content may not play even when accessible in the website.
  Website playlist autoplay and web-player-specific controls are not provided by the native player.
  There is no automatic fallback to YouTube's web player for native playback; select
  **YouTube web player** in Preferences to switch manually. Shorts and web playback use
  the website's playback behavior; optional adblocking does not guarantee ad-free playback.
  Creator-embedded sponsorships
  are part of the video and are not removed.
  Extracted URLs are restricted to HTTPS YouTube/Googlevideo hosts before opening.
  For mpv, libmpv/FFmpeg handles media redirects and manifest requests, rather than the former Java
  media transport: its protocol allowlist excludes directly opened local files and cleartext
  HTTP URLs, but native redirects do not apply the extractor's per-redirect HTTPS/host
  policy or response-size limits.
  TLS verification uses the library's bundled CA certificates. Browser cookies, user
  configuration/scripts, external URL extractors and mpv URL-bearing logs are disabled.
  ExoPlayer uses an isolated, cookie-free OkHttp client with normal platform TLS verification.
  Manifests, media segments, index/initialization ranges, encryption keys and each redirect
  are checked against the HTTPS YouTube/Googlevideo allowlist before connecting.
  Credentials are removed, redirects are bounded, and signed media URLs/manifests stay in memory.
- **Native watch history** – ExoPlayer and mpv automatically send watched videos and their
  playback timestamps to the account signed in through the browsing WebView.
  While playing, native position, duration, and observed watched
  ranges are reported to YouTube approximately every 10 seconds, with a final best-effort
  update on pause, close, or video change. A final timestamp is sent even if the last watched
  range was already reported; seeking while paused updates the resume position without claiming
  the skipped section was watched. Seeking, buffering, and paused time are not counted as watched
  ranges. Requests use the matching video's page-provided playback/watchtime URLs and the
  WebView's signed-in session; account cookies and tracking tokens never enter the extractor
  or native media transport and are not logged or persisted by this feature.
  Reports wait up to 30 seconds for matching page metadata, including fresh responses after
  single-page navigation. Failed requests retry up to three attempts within that window,
  retaining watched ranges and the newest timestamp; failures emit content-free diagnostics.
  Same-page miniplayer browsing can continue reporting only with a previously validated
  video context and unchanged account context. Reloads, missing/stale page metadata, account
  changes, network failures, and YouTube's history settings can prevent synchronization.
  These are undocumented YouTube endpoints: saving history/resume position is best-effort,
  not guaranteed, particularly for live/DVR timelines.
- **Optional Playables blocking** – Playables shelves, cards and navigation entries are
  hidden by default. Turn off **Block YouTube Playables** to restore them immediately.
- **No Posts shelf** – the "Posts" section is removed from the home page as it appears.
- **Subscriber counts** – a page injection loads each video card channel's public subscriber
  count and displays it beside the channel avatar. Comment authors are skipped and the
  lookups are queued a few at a time so they never crowd out the page's own requests.
- **Stats for nerds** – an optional, touch-through overlay in Preferences shows app-process
  memory (PSS), app-UID download/upload rates per second, and app data plus cache storage,
  matching ssMusic's diagnostics. Memory and network refresh about once a second while
  the activity is visible; storage is scanned off the UI thread about every 30 seconds,
  including internal, device-protected and external app directories without double counting.
  Measurements start with “Measuring…” and unsupported values show “Unavailable.”
  Separate WebView renderer memory/traffic may not be included. YouTube's own playback
  statistics panel is not used by the native player.
- **Debug logging** – disabled by default and enabled in Preferences. Activity, navigation,
  settings and WebView failures are recorded to logcat and app-private rotating files
  (512 KiB each, one backup). Routine events include their caller; errors and crashes
  include stack frames without exception messages. URLs retain only their web origin,
  excluding credentials, paths, queries and fragments. Files are excluded from Android
  backup. **Share log** exports the current and previous logs through a temporary read-only
  FileProvider grant; **Clear log** deletes both logs and the export. Disabling stops new
  logging but retains existing files and lets queued entries finish. Logging is best effort:
  a bounded queue drops entries under heavy load. Review logs before sharing; copies
  already shared with other apps cannot be recalled.
- **Player presentation** – native controls switch between fullscreen and a compact
  miniplayer in both mobile and desktop browsing modes. Tap the video to toggle controls;
  double-tap its left/right side to seek back/forward 10 seconds. Swipe up to enter
  fullscreen, and down to exit fullscreen or minimize a docked player. Tap or swipe up on
  the miniplayer to expand it; swipe down to dismiss it. Buttons and the seek bar remain
  available, including for accessibility. Gestures resize the same native player; there
  is no second-WebView miniplayer.
- **Foldables** – fold/unfold posture changes (`screenLayout`, `smallestScreenSize`,
  `density`) are handled by the activity instead of recreating it, so the page and native
  playback survive folding. The cleanup injections never touch the
  comments section, which on large screens is rendered inside an engagement panel that looks
  like the shelves they remove.

## Project layout

```
app/src/main/java/com/skystream/ssyoutube/
  MainActivity.java   Browsing WebView, trusted playback routing, native player presentation
  WebAdBlocker.java   Optional WebView/service-worker filtering and cosmetic-script lifecycle
  AdBlockEngine.java  Immutable scoped network, exception and cosmetic rules (pure Java)
  AdBlockingScript.java  Idempotent YouTube-only stylesheet injection
  PageElementBlockingScript.java  Independent filter choices and script configuration
  BackgroundAudioScript.java  Scoped web background-audio lifecycle commands
  BackgroundPlaybackState.java  Bounded idle protection across autoplay transitions
  BackgroundPlaybackService.java  Foreground media notification and CPU wake-lock ownership
  PlaybackWebView.java  Window visibility while background audio is protected
  SettingsButtonHold.java  Three-second hold and five-second hide timing
  NativePlayerView.java     Controls, lifecycle and extraction coordination
  MpvPlayer.java              Embedded libmpv and Media3 controls/timeline adapter
  MpvPlaybackRequest.java     Validated network-URL commands and restricted mpv options
  PlaybackEngine.java         Saved web/mpv/ExoPlayer choice and legacy preference migration
  ExoPlayback.java            Adaptive Media3 engine and DASH/HLS/progressive media sources
  AdaptiveDashManifest.java   In-memory DASH quality ladders using real YouTube byte-range indexes
  NativeMediaHttp.java        Anonymous, allowlisted ExoPlayer transport including redirects
  NativeStreamExtractor.java  NewPipeExtractor media selection
  ExtractorDownloader.java    Bounded HTTPS extraction requests without browser cookies
  PlaybackRequest.java        Validated video links and timestamps (pure Java, unit tested)
  NativePlaybackScript.java   Web media suppression and same-page navigation notifications
  NativeNetworkPolicy.java    Extractor HTTPS/redirect and anonymous-cookie restrictions
  NativePlaybackState.java    Playback intent and lifecycle state (pure Java, unit tested)
  NativePlayerGestures.java   Native tap/swipe decisions and seek bounds (pure Java, unit tested)
  NativeWatchHistoryState.java  Observed playback ranges and ten-second reporting cadence
  NativeWatchHistoryScript.java  Page-scoped, best-effort YouTube history reporting
  SiteScope.java      Which URLs stay inside the app (pure Java, unit tested)
  Preferences.java    Theme/site-mode values, user agents, home URLs (pure Java, unit tested)
  NavigationHistory.java  Browser-like back/forward step calculation (pure Java, unit tested)
  MusicServer.java    Lifecycle-aware browser login and music job coordination
  MusicServerProtocol.java  PKCE, callback validation and playlist/media URL selection
  MusicServerClient.java    Bounded HTTPS token exchange and video job submission
  MusicServerStore.java     Keystore-protected, backup-excluded login/session storage
  MusicServerCallbackActivity.java  Routes browser returns to the existing app task
  StatsMonitor.java  Lifecycle-aware background resource sampling
  StatsValues.java   Network rates and safe storage traversal (pure Java, unit tested)
  Logger.java        Opt-in asynchronous logging, sharing and clearing
  LogFormat.java     Privacy-conscious diagnostic formatting (pure Java, unit tested)
  LogStore.java      Bounded rotation and export snapshots (pure Java, unit tested)
app/src/test/java/... JUnit coverage for URL routing, page scripts, preferences and app services
```

### Bundled adblocking rules

`app/src/main/res/raw/adblocking_rules.txt` is an app-maintained, versioned rule resource,
loaded off the UI thread when either adblocking option is first enabled. No filter lists or
executable scripts are downloaded. There are no proxy requests, certificate changes,
or additional permissions/runtime dependencies. The bundled `youtube_video_adblock.js`
is loaded with the rules and installed at document start. Allowed requests remain with
WebView's normal networking;
blocked requests receive an empty, non-cacheable response. No browsing URLs or cookies
are logged or persisted by the engine.

Rules use `action|domain|value`, with blank lines and `#` comments ignored:

- `block` / `allow`: the value is a literal, case-sensitive URL path prefix. Domains
  match themselves and subdomains at a dot boundary, never URL/query substrings.
  Allow rules take precedence regardless of order.
- `hide`: the value is an ordinary CSS selector, scoped to that document domain.
  The stylesheet follows dynamically inserted elements and is repaired after navigation.

This intentionally small format is **not** ABP/uBO filter syntax. Only bundled rules
are accepted; rule updates ship with app updates. Keep player/media, account, thumbnail,
comment and watch-history endpoints working, and add regression coverage when changing
rules. No broad Googlevideo blocking is performed. Video-ad filtering operates on
in-page initial player data, parsed player-response envelopes, and JSON results from
YouTube's player/playlist/Shorts APIs. It removes known ad-scheduling fields, not content
stream URLs, captions, live metadata, account details or watch-history reporting. Requests
are not replayed and response status/headers remain unchanged. The skip fallback acts only
on a visible, enabled skip button inside a player with an explicit ad-playing state; it
never seeks, accelerates, mutes or starts the content video. Hooks and timers are removed
when both adblocking options are disabled; the existing reload clears already-filtered
page data.

Document-start injection and service-worker interception depend on WebView support; page
callbacks provide late video-ad and cosmetic filtering when document-start injection is
unavailable. Late injection may miss an ad already scheduled by the player. WebView does
not expose every redirect, cached response or media request to interception.

### Patched AdBlocking

Select **YouTube web player**, then turn on **Patched AdBlocking** inside
**Ad-Blocker Settings**. **Enable adblocking** is independent: either switch works
on its own, and both can be enabled together. Turning one off leaves the other active
without changing its saved choice. Turn both off to disable all adblocking.

ReVanced's [patch anatomy](https://github.com/ReVanced/revanced-patcher/blob/main/docs/3_1_patch_anatomy.md)
describes matching APK methods, merging DEX extensions and inserting calls into native
code. The supplied `revanced-patches-main.zip` was extracted and its actual YouTube
patches and extensions reviewed (SHA-256:
`55699733ac87894348c9f50b56e404e4e8bcbac31c4b292b900322197b5d499a`).
Inside the archive, `patches/api/patches.api` contains exported JVM signatures, not the
implementations. The relevant implementations are:

- `patches/src/main/kotlin/app/revanced/patches/youtube/ad/video/VideoAdsPatch.kt`
  and its fingerprints: intercept the native ad-loading decision.
- `patches/src/main/kotlin/app/revanced/patches/youtube/ad/general/HideAdsPatch.kt`:
  wire component, shopping, engagement-panel and fullscreen-ad hooks.
- `extensions/youtube/src/main/java/app/revanced/extension/youtube/patches/litho/AdsFilter.java`:
  classify advertising and shopping components, guard Premium banners, identify store
  images and popup panels, and preserve ordinary video/comment components.
- The adjacent `LayoutComponentsFilter.java` and `ShortsFilter.java`:
  identify paid-promotion disclosures.

ssYouTube contains neither the YouTube APK's classes
nor its Litho/protobuf UI pipeline. An APK from APKMirror would not provide patch targets
inside this WebView app. No APK, ReVanced code, patch bundle or DEX extension is imported;
this independently authored implementation adapts the compatible behavior to browser
response data and DOM elements. It does not execute the archive or copy its native
implementations, and does not claim parity with the native patch set.

Both options share the existing scheduling/Shorts filters and guarded skip fallback,
using a single set of hooks when both are enabled. Only **Enable adblocking** activates
the bundled rule-based network engine and its cosmetic stylesheet. Patched mode has its
own removable UI stylesheet; patched-only filtering does not intercept network or
service-worker requests. Patched mode additionally processes
`Response.text()` and completed text-mode XHR reads before the site's parser consumes them, including callers
that cached the original JSON parser. It handles the supported player/next/reel APIs and
adds browse/search response filtering. Initial page data and recognized API response
envelopes are filtered along known rendering paths, removing only explicit advertising
renderer types (including wrapped rich-grid cards), not videos whose titles mention ads.
Organic cards, continuation tokens, account data, comments, playback errors, streams,
captions, playlists and watch-history data are retained.

The archive-informed additions cover these web equivalents:

| Native concept | Patched WebView behavior |
| --- | --- |
| Merchandise and shopping components | Remove explicit merchandise shelves/product lists and identified product engagement panels. |
| Premium promotion guard | Filter supported promo renderers only with a typed `SPunlimited` browse endpoint or an HTTPS gstatic growth-promo image. The DOM fallback also recognizes a same-origin `/premium` link inside a supported promo renderer. Ordinary/Doodle banners and title-only matches remain. |
| Player popup panels | Omit identified `PAproduct` shopping and `jumpahead` promotional panels, without removing comment, chapter or transcript panels. |
| End-screen store banners | Remove website-style end cards with trusted gstatic shopping images; keep ordinary video, channel, playlist and website cards. |
| Paid-promotion disclosures | Hide explicit paid-content overlay data/elements. This does **not** remove creator-sponsored segments or modify the video timeline. |
| Fullscreen/overlay ads | Omit explicit ad-interstitial popup actions before rendering. For existing ad dialogs, click only a visible, enabled, specifically identifiable close control; retry no more than once per button every five seconds. |

UI fallback markers are recomputed by the existing heartbeat, including for recycled
nodes, and removed with their owned stylesheet on stop. Nodes and original inline
styles are never deleted or rewritten. Modal contents are not merely hidden, since that
can strand a backdrop or focus trap; the site's close handler must dismiss the ad.
Unsupported dialogs remain intact with a content-free diagnostic. Account, consent,
playback-error and anti-adblock dialogs are not bypassed.

Native-only DEX fingerprints, Litho/protobuf interception, Android window manipulation
and native client-context spoofing (including `Android Automotive`) are not transplanted
into browser requests. Native identifiers without a confirmed web equivalent, such as
self-sponsor CTA shelves, are not treated as arbitrary text/element matches. Movie
purchase filtering is not enabled. The native Shorts OS-name helper is not assumed to be
active; web Shorts filtering continues to require explicit ad markers.

Requests are never replayed, proxied or modified. Response status, headers, native body
consumption and parsing failures remain browser-owned. Text rewriting is limited to
5,000,000 characters, preserves anti-XSSI prefixes and returns unchanged text when no ad
field was removed. Component traversal is bounded, cycle-safe and skips oversized arrays;
unrecognized formats are not guessed. Hooks apply only to supported HTTPS YouTube
top-level documents; changing either switch or selecting a native engine stops the old hooks and
reloads all frames with the remaining enabled filters. Pending response processing
from an old configuration is inactive.
If document-start injection is unavailable, the app warns that late filtering may miss
ads. Fixed, content-free console diagnostics identify skipped patches.

These are client-side response patches, not anti-adblock, account, DRM or server-stitched-ad
bypasses. Encoded/protobuf responses, new renderer schemas and changes to YouTube's player
can defeat them. Executable fixtures verify the supported shapes and browser contracts;
they do not establish ad-free playback against every live YouTube rollout.

## App icons

`file_00000000c28481f6bff0eb7c51226dbd.png` is the source artwork for the launcher
and monochrome icons. `@mipmap/ic_launcher` supplies density-specific legacy icons,
adaptive icons on Android 8+, and a monochrome layer for Android 13+ themed icons.
The full-color launcher artwork uses metallic silver-gradient `ssYT` lettering
and a play symbol, with the dark pink frame and filmstrip on a black background.
The adaptive foreground and monochrome artwork fill the launcher's visible area
without an extra inset. Only Android's off-screen adaptive-icon buffer remains;
the launcher still applies its circle, squircle, or other shape mask.

`@drawable/ic_notification` provides 24 dp small-notification icons at mdpi through
xxxhdpi, derived from the same artwork as white shapes on a transparent background
(not an opaque grayscale image). Use it for notification small icons rather than
the full-color launcher icon. Background audio's media notification uses this icon.
The WebView's light/dark header logos are separate and unchanged.

## Block Page elements

Tap **Block Page elements** in Preferences to expand or collapse its description and
controls. The section starts collapsed each time Preferences opens; collapsing it
does not change saved choices or stop filtering or background audio.

Preferences includes all seven **Block YouTube …** options from Brave's Android media
settings, plus a separate end-video filter and background audio, with these defaults:

| Option | Default | Hidden page elements |
| --- | --- | --- |
| Block YouTube Shorts | Off | Shorts shelves, cards, navigation entries and tabs |
| Block YouTube Playables | On | Playables shelves, game cards and navigation entries |
| Block YouTube recommended content | Off | Up next, end-screen recommendation grids and the empty-feed search nudge; not the home feed or playlist controls |
| Block YouTube distracting elements | Off | Sign-in/menu controls, comment sections/previews and video information |
| Block YouTube thumbnails | Off | Video/Shorts thumbnails and feed previews; not channel avatars or the playing video |
| Block YouTube auto-dubbed videos | On | Video cards with an auto-dubbed badge |
| Block YouTube members-only videos | On | Video cards with members-only badges |
| YouTube end video elements blocker | On | Clickable end-video overlays (`.ytp-ce-element` and `.ytp-ce-element-show`), independently of recommended content |
| Enable Background Audio | On | Not a filter: allows native and web audio to continue when switching apps or locking the screen |

Choices persist across restarts, site-mode changes and activity recreation. They apply
on mobile and desktop YouTube pages, including dynamically loaded content and single-page
navigation. Changes update a removable stylesheet and app-owned DOM markers immediately,
without reloading or deleting page content. Disabling an option restores its elements;
another enabled option (including the existing **Hide related videos** or **Hide header**)
may still hide overlapping content.

The eight blockers are cosmetic page filters, not access restrictions: direct Shorts/video links still
work. They do not change audio-track selection, native extraction, network requests,
account cookies, or web-player APIs. Auto-dubbed and members-only recognition depends on
YouTube exposing a badge (English labels, the French members-only label, or the structural
members-only badge). Translated/unmarked cards and future YouTube layout changes can
prevent matching. Sign-in pages and subframes are not modified.

The option inventory and behavior were checked against Brave's
[Android media preferences](https://github.com/brave/brave-core/blob/master/android/java/brave-res/xml/media_preferences.xml)
and its [filter-list catalog](https://github.com/brave/adblock-resources/blob/master/filter_lists/list_catalog.json).
The `brave-browser` repository directs source development to `brave-core`. This is an
independent WebView implementation of the page-element controls, not Brave's adblock engine
or its player-response scriptlets. YouTube quick search is not included.

### Background audio

**Enable Background Audio** is saved independently of the playback engine and adblocking. It supports
mpv, ExoPlayer and YouTube's web player (including direct Shorts). While playback is
active or loading, an Android foreground media service supplies a media notification and
a CPU wake lock; the notification/media controls can pause audio or reopen the existing
page without reloading it. A bounded, 30-second idle grace period bridges autoplay/page
transitions. Pausing from the notification, disabling background audio, closing the app,
or removing its task stops that protection and releases the wake lock. The service does
not restart itself or retain an activity, media URL, or account credentials.

Native playback retains its player and in-flight extraction in the background, with normal
audio-focus/headphone handling and best-effort watch-history updates. The screen is not
kept on in the background. For web playback, a scoped, reversible script hides background
visibility changes from YouTube and refreshes its existing activity timestamp only while
audio is playing. It never calls `play()` to reverse a user/notification pause. Disabling
the option restores page visibility behavior; leaving the app then pauses playback.
Modern WebViews report play/pause events through an origin-checked main-frame bridge;
older providers use polling. WebView or Android service failures are surfaced and playback
is not allowed to continue unprotected in the background.

Activity destruction releases the player, browser and service; this is not a separate
player that survives closing the app. Android battery restrictions, process termination,
YouTube changes and older WebView providers can still interrupt background audio.

## Build and test

Requires JDK 17 and the Android SDK (compileSdk 34); minSdk is 21.
Dependencies resolve from Google Maven, Maven Central, and a restricted JitPack repository
for NewPipeExtractor and its nanojson dependency. Network access to these repositories
is required for a fresh build.

The upstream mpv-android app is not an importable AAR. The pinned
[`mpv-android-lib:0.1.12`](https://github.com/abdallahmehiz/mpv-android/tree/v0.1.12)
library packages its mpv-android-based JNI wrapper, libmpv/FFmpeg, CA bundle and native
dependencies for `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64`. These are resolved from
Maven Central at build time, not downloaded as executable code at runtime. This library
preserves API 21 support without changing the app's SDK requirements; it increases APK size.
Kotlin coroutines are explicitly included because the wrapper uses them internally.
When updating the library, update the versioned CA cache filename in `MpvPlayer` too.
ExoPlayer, DASH/HLS support, its OkHttp data source and the shared controls use the same
Media3 version. Robolectric tests exercise the real Media3 manifest parser, source factories,
player configuration and adaptive selection against controlled bandwidth/buffer inputs.

```bash
./gradlew assembleDebug   # build the APK
./gradlew test            # run the JVM unit tests
./gradlew lintDebug       # Android lint
```

The video-ad JUnit test executes the actual bundled JavaScript using Node.js's built-in
test runner (Node 18+; no npm packages). It skips that executable test if Node is absent.
To run those fixtures directly: `node --test app/src/test/js/youtube_video_adblock.test.cjs`.
Fixtures cover both implementations, initial/SPA player responses, playlists, live metadata,
Shorts, browse/search continuations, JSON/XHR/Response behavior, text-size limits, anti-XSSI,
origin checks, mode changes, hook removal, and guarded skipping. They do not substitute
for testing against YouTube's changing live site.

`NativeWatchHistoryScriptTest` exports the shipped history bridge and runs it with Node 18+
through `./gradlew :app:testDebugUnitTest --tests '*NativeWatchHistory*Test'`. These executable
fixtures cover video/timestamp requests, late and stale metadata, single-page navigation,
account changes, final reports and bounded retries. The executable test skips if Node is
missing; the Java state tests also cover pause/seek timestamps without fabricated watch time.

Page-element fixtures use Node 18+ and Chrome/Chromium (no npm dependencies):
`node --test app/src/test/js/youtube_page_elements.test.cjs`. Set `CHROME_BIN` if the browser
is not on PATH. They exercise the bundled script against a real DOM/CSS engine, covering
all eight filters, restoration, mobile/desktop renderers, dynamic/recycled content,
navigation, origin/frame boundaries, background visibility/pausing and preservation of
network and media-play APIs. They also check patched adblocking against Chromium's native
Response body consumption, clones, parsing errors, XHR text getters and hook restoration. The JVM
suite invokes these fixtures too; they explicitly skip if Node or Chrome is missing.
Layout and preference tests verify the nine controls, their defaults, persistence wiring,
the service manifest and the collapsed **Block Page elements** and **Ad-Blocker Settings**
groups. Pure-Java tests cover
native background lifecycle decisions, autoplay grace deadlines and the exact
three-/five-second button deadlines.

On a device, verify both new sections in light/dark themes and small/landscape layouts,
expand/collapse Block Page elements and Ad-Blocker Settings, reopen Preferences, and check
every choice after an app restart and a site-mode change. Confirm page-element blocking remains active with
either native engine and adblocking off; disable distracting elements when checking comments and login.
With the web player, compare basic-only, patched-only, both-on and both-off combinations on watch
pages, playlists, Shorts, home/search continuations and live streams. Verify signed-in controls, captions, seeking
and watch history still work, switch implementations during playback, and confirm the
saved choices return after temporarily selecting either native engine. Disabling either adblocking switch
must leave the other switch enabled and working.
Check native and web audio with the screen locked and another app foregrounded, notification
pause/reopen, headphone removal and audio-focus loss, pending extraction, autoplay, ended/
failed playback, disabling background audio, and removing the app from Recents. Check the
hold gesture during normal, fullscreen and miniplayer playback, including movement,
multitouch, cancellation, recreation and the button's automatic return.

Device verification should cover muxed/adaptive audio and video, live HLS/DASH, timestamp
links, seek/replay, rapid video changes, pause/resume, audio-focus/headphone interruptions,
fullscreen/miniplayer resizing, activity recreation, network failure/retry and close while
loading. Verify all three engine choices persist after restart/recreation, preserve the
legacy mpv-on/off choice on upgrade, stop a playing/loading miniplayer when switched,
restore web playback on mobile/desktop and resume native routing when selected.
For ExoPlayer, throttle bandwidth low → high → low on a multi-quality DASH/HLS video and verify
resolution changes without timeline resets or overlapping audio. Check the indexed VOD path
as well as remote manifests and the visibly labelled fixed-quality fallback. Check audio language,
both live-edge startup and explicit timestamp/retry positions. Native rendering/decoding and ABI compatibility
cannot be verified by JVM tests alone.

For loading-time comparisons, use the same video, device and network before/after the change.
Measure tap-to-first-frame separately for cold/warm starts, timestamp seeks and live HLS/DASH;
also check stall frequency on a throttled connection, not just how quickly the spinner disappears.
Playback extraction fixtures assert the exact field-read order and live short circuit without
network requests; they do not establish an end-to-end speedup on a device.

With the web player, verify the adblocking toggle persists after restart and works on mobile,
desktop, Shorts, reloads, and single-page navigation. Select either native engine while adblocking is
enabled: its entire settings row must disappear and filtering must stop, including on
Shorts. Return to the web player and verify the saved choice is restored. Also check sign-in,
normal playback, comments, thumbnails, watch history and the app logo with filtering on
and off; disabling filtering must restore the unmodified page after the reload.
With adblocking on, also verify pre-roll and mid-roll videos, a second video reached through
SPA navigation, playlist autoplay and Shorts. Confirm video-ad filtering stops with either native
engine and that normal seeking, playback speed, captions and live streams remain intact.

For Music Server, device-check browser authorization, cancellation/retry, return after
activity/process recreation, persistence after restart, and expired/revoked logins.
Verify playlist versus single-media jobs, Shorts and miniplayer selection, and the
compact row in light/dark themes at narrow widths and large font sizes. Android
Keystore and browser/passkey interaction require device testing.
Credential files use AES-GCM with a fresh Keystore-wrapped key per write: RSA-OAEP
on Android 6+, or RSA PKCS#1 wrapping on Android 5, whose Keystore cannot decrypt
OAEP. The versioned legacy format remains readable after an OS upgrade. CodeQL
flags that compatibility path; it only decrypts app-private, backup-excluded
files, never remote ciphertext, and exposes no padding-error oracle.

### Third-party licensing

Controls and adaptive ExoPlayer playback use [AndroidX Media3](https://github.com/androidx/media)
and [OkHttp](https://github.com/square/okhttp) (Apache-2.0).
mpv playback uses [mpv-android-lib](https://github.com/abdallahmehiz/mpv-android) (MIT wrapper,
derived from [mpv-android](https://github.com/mpv-android/mpv-android)), its GPL-enabled
libmpv/FFmpeg native stack, and
[NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) (GPL-3.0-or-later).
The wrapper's MIT license does not relicense the native libraries. GPL obligations
apply when distributing the combined app: provide the
app's complete corresponding source, a copy of the [GPL](https://www.gnu.org/licenses/gpl-3.0.txt),
applicable license notices, and GPL-compatible
distribution terms. Check the pinned dependencies' licenses before publishing APKs;
adding a dependency does not itself grant rights to redistribute unrelated code.
No upstream extractor or mpv implementation is copied into this repository; implementations
are supplied by dependencies. Preserve their license notices and provide corresponding
source, including the native library sources/build inputs, when distributing APKs.

Merging a pull request does not publish a GitHub Release. To publish manually,
open **Actions → Manual APK Release → Run workflow** and select
**main**. This separate, manual-only workflow builds the latest `main` commit.
Versions are derived from Git history, so nothing is bumped or committed: with `N` first-parent
commits on `HEAD`, `versionCode` is `N + 1` and `versionName` is `1.0.NN` (e.g. `v1.0.01`,
zero-padded to at least two digits). Builds therefore require full history
(`git fetch --unshallow`).
It runs the tests, builds with the same signing key as the normal APK workflow,
and uploads the APK as a workflow artifact. If the version's GitHub Release does
not exist, it publishes one as the latest release for in-app updates; existing
releases and their assets are left unchanged. Runs on other branches are skipped.
