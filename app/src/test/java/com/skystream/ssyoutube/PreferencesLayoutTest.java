package com.skystream.ssyoutube;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class PreferencesLayoutTest {
    private static final String ANDROID = "http://schemas.android.com/apk/res/android";

    @Test
    public void settingsButtonStartsVisibleAboveWebContent() throws Exception {
        Document layout = resource("layout/activity_main.xml");
        Element button = byId(layout, "settings_button");
        Element webView = byId(layout, "webview");
        assertEquals(layout.getDocumentElement(), button.getParentNode());
        assertEquals(webView.getParentNode(), button.getParentNode());
        assertTrue((webView.compareDocumentPosition(button)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertEquals("@string/settings", button.getAttributeNS(ANDROID, "contentDescription"));
        assertEquals("@drawable/ic_settings", button.getAttributeNS(ANDROID, "src"));
        assertEquals("48dp", button.getAttributeNS(ANDROID, "layout_width"));
        assertEquals("48dp", button.getAttributeNS(ANDROID, "layout_height"));
        for (Node node = button; node instanceof Element; node = node.getParentNode()) {
            String visibility = ((Element) node).getAttributeNS(ANDROID, "visibility");
            assertTrue(visibility.isEmpty() || "visible".equals(visibility));
        }
    }

    @Test
    public void defaultLanguageIsALabeledDropdownAboveAppearance() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        assertDropdown(layout, "language_spinner", "@array/language_options");
        Element language = byId(layout, "language_spinner");
        Element theme = byId(layout, "theme_spinner");
        assertEquals(language.getParentNode().getParentNode(),
                theme.getParentNode().getParentNode());
        assertTrue((language.compareDocumentPosition(theme)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        NodeList labels = ((Element) language.getParentNode()).getElementsByTagName("TextView");
        assertEquals("@string/default_language",
                ((Element) labels.item(0)).getAttributeNS(ANDROID, "text"));
    }

    @Test
    public void languageLabelsMatchStablePreferenceCodesWithEnglishFirst() throws Exception {
        String[] codes = {"en", "ar", "bn", "zh", "nl", "fr", "de", "gu", "hi", "id",
                "it", "ja", "kn", "ko", "ml", "mr", "pl", "pt", "pa", "ru", "es", "ta",
                "te", "th", "tr", "uk", "ur", "vi"};
        assertOptions(resource("values/strings.xml"), "language_options",
                "English", "Arabic", "Bengali", "Chinese", "Dutch", "French", "German",
                "Gujarati", "Hindi", "Indonesian", "Italian", "Japanese", "Kannada", "Korean",
                "Malayalam", "Marathi", "Polish", "Portuguese", "Punjabi", "Russian", "Spanish",
                "Tamil", "Telugu", "Thai", "Turkish", "Ukrainian", "Urdu", "Vietnamese");
        for (int index = 0; index < codes.length; index++) {
            assertEquals(codes[index], Preferences.languageAt(index));
            assertEquals(index, Preferences.languageIndex(codes[index]));
        }
        assertEquals(Preferences.DEFAULT_LANGUAGE, Preferences.languageAt(codes.length));
    }

    @Test
    public void appearanceAndSiteModeUseLabeledDropdowns() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        assertDropdown(layout, "theme_spinner", "@array/theme_options");
        assertDropdown(layout, "site_mode_spinner", "@array/site_mode_options");
        assertEquals(0, layout.getElementsByTagName("RadioGroup").getLength());
    }

    @Test
    public void fullscreenOrientationSettingIsAvailableOutsideCollapsedSections() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element toggle = byId(layout, "fullscreen_landscape_toggle");
        assertEquals("Switch", toggle.getTagName());
        assertEquals("@string/fullscreen_landscape", toggle.getAttributeNS(ANDROID, "text"));
        assertEquals("48dp", toggle.getAttributeNS(ANDROID, "minHeight"));
        for (Node node = toggle; node instanceof Element; node = node.getParentNode()) {
            assertFalse("gone".equals(((Element) node).getAttributeNS(ANDROID, "visibility")));
        }
    }

    @Test
    public void dropdownOptionsKeepTheirSelectionOrder() throws Exception {
        Document strings = resource("values/strings.xml");
        assertOptions(strings, "theme_options",
                "@string/theme_system", "@string/theme_light", "@string/theme_dark");
        assertOptions(strings, "site_mode_options",
                "@string/site_mode_mobile", "@string/site_mode_desktop");
    }

    @Test
    public void headerKeepsTitleLeftAndCompactUpdateControlsRight() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element title = byId(layout, "preferences_title");
        Element button = byId(layout, "check_updates_button");
        Element version = byId(layout, "app_version");
        assertHorizontalRow(title, button);
        assertHorizontalRow(button, version);
        Element header = (Element) title.getParentNode();
        assertEquals(layout.getDocumentElement(), header.getParentNode());
        assertEquals("match_parent", header.getAttributeNS(ANDROID, "layout_width"));
        assertEquals("@string/preferences", title.getAttributeNS(ANDROID, "text"));
        assertEquals("start", title.getAttributeNS(ANDROID, "gravity"));
        assertEquals("0dp", title.getAttributeNS(ANDROID, "layout_width"));
        assertEquals("1", title.getAttributeNS(ANDROID, "layout_weight"));
        assertEquals("wrap_content", button.getAttributeNS(ANDROID, "layout_width"));
        assertFalse(button.hasAttributeNS(ANDROID, "layout_weight"));
        assertEquals("0dp", button.getAttributeNS(ANDROID, "minWidth"));
        assertEquals("48dp", button.getAttributeNS(ANDROID, "minHeight"));
        assertEquals("false", button.getAttributeNS(ANDROID, "textAllCaps"));
        assertEquals("wrap_content", version.getAttributeNS(ANDROID, "layout_width"));
        assertFalse(version.hasAttributeNS(ANDROID, "layout_weight"));
    }

    @Test
    public void updateProgressIsInlineBelowHeaderAndHiddenWhenIdle() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element panel = byId(layout, "update_progress_panel");
        Element status = byId(layout, "update_download_status");
        Element progress = byId(layout, "update_download_progress");
        Element bytes = byId(layout, "update_download_bytes");
        assertEquals(layout.getDocumentElement(), panel.getParentNode());
        assertEquals("gone", panel.getAttributeNS(ANDROID, "visibility"));
        assertEquals("vertical", panel.getAttributeNS(ANDROID, "orientation"));
        assertEquals("match_parent", panel.getAttributeNS(ANDROID, "layout_width"));
        assertEquals(panel, status.getParentNode());
        assertEquals(panel, progress.getParentNode());
        assertEquals(panel, bytes.getParentNode());
        assertTrue((byId(layout, "check_updates_button").compareDocumentPosition(panel)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertTrue((status.compareDocumentPosition(progress)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertTrue((progress.compareDocumentPosition(bytes)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertEquals("ProgressBar", progress.getTagName());
        assertEquals("?android:attr/progressBarStyleHorizontal", progress.getAttribute("style"));
        assertEquals("match_parent", progress.getAttributeNS(ANDROID, "layout_width"));
        assertEquals("false", progress.getAttributeNS(ANDROID, "indeterminate"));
        assertEquals("100", progress.getAttributeNS(ANDROID, "max"));
        assertEquals("@string/updates_download_progress",
                progress.getAttributeNS(ANDROID, "contentDescription"));
        assertEquals("polite", status.getAttributeNS(ANDROID, "accessibilityLiveRegion"));
    }

    @Test
    public void musicServerUsesCompactShadedHorizontalControls() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element panel = byId(layout, "music_server_panel");
        Element login = byId(layout, "music_login");
        Element playlist = byId(layout, "music_send_playlist");
        Element media = byId(layout, "music_send_media");
        assertEquals("@drawable/bg_music_server", panel.getAttributeNS(ANDROID, "background"));
        assertHorizontalRow(login, playlist);
        assertHorizontalRow(playlist, media);
        assertHorizontalRow(media, byId(layout, "music_forget"));
        for (Element button : new Element[] {login, playlist, media}) {
            assertEquals("0dp", button.getAttributeNS(ANDROID, "layout_width"));
            assertEquals("1", button.getAttributeNS(ANDROID, "layout_weight"));
            assertEquals("48dp", button.getAttributeNS(ANDROID, "minHeight"));
            assertEquals("false", button.getAttributeNS(ANDROID, "textAllCaps"));
        }
        assertEquals("gone", playlist.getAttributeNS(ANDROID, "visibility"));
        assertEquals("gone", media.getAttributeNS(ANDROID, "visibility"));
        assertFalse(isInside(panel, byId(layout, "advanced_settings")));
        assertEquals("polite", byId(layout, "music_status")
                .getAttributeNS(ANDROID, "accessibilityLiveRegion"));
        Document background = resource("drawable/bg_music_server.xml");
        assertEquals(1, background.getElementsByTagName("solid").getLength());
        assertEquals(1, background.getElementsByTagName("stroke").getLength());
    }

    @Test
    public void navigationKeepsButtonsWithoutHeading() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        NodeList labels = layout.getElementsByTagName("TextView");
        for (int i = 0; i < labels.getLength(); i++) {
            Element label = (Element) labels.item(i);
            assertFalse("@string/navigation".equals(label.getAttributeNS(ANDROID, "text")));
        }
        Element navigation = byId(layout, "navigation_bar");
        for (String id : new String[] {"back_button", "forward_button", "refresh_button",
                "home_button"}) {
            assertTrue(isInside(byId(layout, id), navigation));
        }
    }

    @Test
    public void advancedSettingsStartCollapsedAndContainOnlyAdvancedControls() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element advanced = byId(layout, "advanced_settings");
        assertEquals("gone", advanced.getAttributeNS(ANDROID, "visibility"));
        assertEquals("Button", byId(layout, "advanced_toggle").getTagName());
        assertEquals("@string/expand_advanced",
                byId(layout, "advanced_toggle").getAttributeNS(ANDROID, "contentDescription"));
        for (String id : new String[] {"supported_links_button", "logging_toggle",
                "view_logs_button", "share_log_button", "clear_log_button", "stats_for_nerds_toggle"}) {
            assertTrue(id + " must be inside Advanced", isInside(byId(layout, id), advanced));
        }
        for (String id : new String[] {"language_spinner", "theme_spinner", "site_mode_spinner",
                "related_videos_toggle", "header_toggle", "playback_engine_spinner", "check_updates_button",
                "navigation_bar"}) {
            assertFalse(id + " must stay outside Advanced", isInside(byId(layout, id), advanced));
        }
    }

    @Test
    public void adBlockerSectionStartsCollapsedAndContainsPlaybackAndAdblocking() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element section = byId(layout, "adblocker_section");
        assertEquals("gone", section.getAttributeNS(ANDROID, "visibility"));
        Element expander = byId(layout, "adblocker_section_toggle");
        assertEquals("Button", expander.getTagName());
        assertEquals("@string/adblocker_settings_collapsed",
                expander.getAttributeNS(ANDROID, "text"));
        assertEquals("@string/expand_adblocker_settings",
                expander.getAttributeNS(ANDROID, "contentDescription"));
        assertEquals("48dp", expander.getAttributeNS(ANDROID, "minHeight"));
        Element toggle = byId(layout, "playback_engine_spinner");
        assertEquals("Spinner", toggle.getTagName());
        assertEquals("@array/playback_engine_options", toggle.getAttributeNS(ANDROID, "entries"));
        assertEquals("48dp", toggle.getAttributeNS(ANDROID, "minHeight"));
        assertTrue(isInside(toggle, section));
        assertTrue(isInside(byId(layout, "adblocking_toggle"), section));
        assertFalse(isInside(section, byId(layout, "advanced_settings")));
    }

    @Test
    public void pageElementSectionStartsCollapsedWithAccessibleExpander() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element section = byId(layout, "page_element_settings");
        Element expander = byId(layout, "page_element_section_toggle");
        assertEquals("gone", section.getAttributeNS(ANDROID, "visibility"));
        assertEquals("Button", expander.getTagName());
        assertEquals(section.getParentNode(), expander.getParentNode());
        assertTrue((expander.compareDocumentPosition(section)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        assertEquals("@string/block_page_elements_collapsed",
                expander.getAttributeNS(ANDROID, "text"));
        assertEquals("@string/expand_block_page_elements",
                expander.getAttributeNS(ANDROID, "contentDescription"));
        assertEquals("48dp", expander.getAttributeNS(ANDROID, "minHeight"));
        assertEquals("false", expander.getAttributeNS(ANDROID, "textAllCaps"));
        for (Node node = expander; node instanceof Element; node = node.getParentNode()) {
            String visibility = ((Element) node).getAttributeNS(ANDROID, "visibility");
            assertTrue(visibility.isEmpty() || "visible".equals(visibility));
        }
        NodeList labels = layout.getElementsByTagName("TextView");
        int summaries = 0;
        for (int i = 0; i < labels.getLength(); i++) {
            Element label = (Element) labels.item(i);
            if ("@string/block_page_elements_summary".equals(
                    label.getAttributeNS(ANDROID, "text"))) {
                assertEquals(section, label.getParentNode());
                summaries++;
            }
        }
        assertEquals(1, summaries);
    }

    @Test
    public void allBravePageElementSwitchesAreIndependentlyAccessible() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element section = byId(layout, "page_element_settings");
        assertEquals(9, section.getElementsByTagName("Switch").getLength());
        assertFalse(isInside(section, byId(layout, "adblocker_section")));
        assertFalse(isInside(section, byId(layout, "adblocking_settings")));
        assertFalse(isInside(section, byId(layout, "advanced_settings")));
        Element background = byId(layout, "background_audio_toggle");
        assertEquals(section, background.getParentNode());
        assertEquals("@string/enable_background_audio", background.getAttributeNS(ANDROID, "text"));
        assertTrue(Preferences.DEFAULT_BACKGROUND_AUDIO);
        for (PageElementBlockingScript.Option option : PageElementBlockingScript.Option.values()) {
            Element toggle = byId(layout, option.preferenceKey);
            assertEquals(section, toggle.getParentNode());
            assertEquals("Switch", toggle.getTagName());
            assertEquals(option.preferenceKey, toggle.getAttributeNS(ANDROID, "tag"));
            assertEquals("@string/" + option.preferenceKey,
                    toggle.getAttributeNS(ANDROID, "text"));
            assertEquals("48dp", toggle.getAttributeNS(ANDROID, "minHeight"));
            for (Node node = toggle; node instanceof Element; node = node.getParentNode()) {
                String visibility = ((Element) node).getAttributeNS(ANDROID, "visibility");
                if (node == section) {
                    assertEquals("gone", visibility);
                } else {
                    assertTrue(visibility.isEmpty() || "visible".equals(visibility));
                }
            }
        }
    }

    @Test
    public void adblockingHasAHiddenPanelBelowPlaybackOutsideAdvancedSettings() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element panel = byId(layout, "adblocking_settings");
        Element toggle = byId(layout, "adblocking_toggle");
        assertEquals("gone", panel.getAttributeNS(ANDROID, "visibility"));
        assertEquals(panel, toggle.getParentNode());
        assertEquals("Switch", toggle.getTagName());
        assertEquals("@string/enable_adblocking", toggle.getAttributeNS(ANDROID, "text"));
        assertEquals("48dp", toggle.getAttributeNS(ANDROID, "minHeight"));
        assertFalse(isInside(panel, byId(layout, "advanced_settings")));
        assertEquals(byId(layout, "playback_engine_spinner").getParentNode(), panel.getParentNode());
        assertTrue((byId(layout, "playback_engine_spinner").compareDocumentPosition(panel)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
    }

    @Test
    public void patchedAdblockingIsIndependentlyAvailableInsideTheAdblockingPanel() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element toggle = byId(layout, "patched_adblocking_toggle");
        assertEquals(byId(layout, "adblocking_settings"), toggle.getParentNode());
        assertEquals("Switch", toggle.getTagName());
        assertEquals("@string/patched_adblocking", toggle.getAttributeNS(ANDROID, "text"));
        assertEquals("48dp", toggle.getAttributeNS(ANDROID, "minHeight"));
        assertFalse("false".equals(toggle.getAttributeNS(ANDROID, "enabled")));
        assertTrue((byId(layout, "adblocking_toggle").compareDocumentPosition(toggle)
                & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
        NodeList strings = resource("values/strings.xml").getElementsByTagName("string");
        boolean found = false;
        for (int i = 0; i < strings.getLength(); i++) {
            Element string = (Element) strings.item(i);
            if ("patched_adblocking".equals(string.getAttribute("name"))) {
                assertEquals("Patched AdBlocking", string.getTextContent());
                found = true;
            }
        }
        assertTrue(found);
    }

    @Test
    public void hideRelatedVideosIsVisibleWithoutHeading() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element toggle = byId(layout, "related_videos_toggle");
        assertEquals("ToggleButton", toggle.getTagName());
        assertEquals("@string/hide_related", toggle.getAttributeNS(ANDROID, "textOn"));
        assertEquals("@string/hide_related", toggle.getAttributeNS(ANDROID, "textOff"));
        for (Node node = toggle; node instanceof Element; node = node.getParentNode()) {
            String visibility = ((Element) node).getAttributeNS(ANDROID, "visibility");
            assertTrue(visibility.isEmpty() || "visible".equals(visibility));
        }
        NodeList labels = layout.getElementsByTagName("TextView");
        for (int i = 0; i < labels.getLength(); i++) {
            Element label = (Element) labels.item(i);
            assertFalse("@string/related_videos".equals(label.getAttributeNS(ANDROID, "text")));
        }
    }

    @Test
    public void visibilityButtonsShareAnAlwaysVisibleRow() throws Exception {
        Document layout = resource("layout/dialog_preferences.xml");
        Element related = byId(layout, "related_videos_toggle");
        Element header = byId(layout, "header_toggle");
        assertHorizontalRow(related, header);
        assertEquals("ToggleButton", header.getTagName());
        assertEquals("@string/hide_header", header.getAttributeNS(ANDROID, "textOn"));
        assertEquals("@string/hide_header", header.getAttributeNS(ANDROID, "textOff"));
        for (Element button : new Element[] {related, header}) {
            assertEquals("0dp", button.getAttributeNS(ANDROID, "layout_width"));
            assertEquals("1", button.getAttributeNS(ANDROID, "layout_weight"));
            assertEquals("48dp", button.getAttributeNS(ANDROID, "minHeight"));
            assertEquals("false", button.getAttributeNS(ANDROID, "textAllCaps"));
            for (Node node = button; node instanceof Element; node = node.getParentNode()) {
                String visibility = ((Element) node).getAttributeNS(ANDROID, "visibility");
                assertTrue(visibility.isEmpty() || "visible".equals(visibility));
            }
        }
    }

    private static boolean isInside(Node node, Element parent) {
        for (; node != null; node = node.getParentNode()) {
            if (node == parent) {
                return true;
            }
        }
        return false;
    }

    private static Document resource(String path) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        return factory.newDocumentBuilder().parse(new File("src/main/res", path));
    }

    private static Element byId(Document document, String id) {
        NodeList elements = document.getElementsByTagName("*");
        for (int i = 0; i < elements.getLength(); i++) {
            Element element = (Element) elements.item(i);
            if (("@+id/" + id).equals(element.getAttributeNS(ANDROID, "id"))
                    || ("@id/" + id).equals(element.getAttributeNS(ANDROID, "id"))) {
                return element;
            }
        }
        throw new AssertionError("Missing view: " + id);
    }

    private static void assertDropdown(Document layout, String id, String entries) {
        Element spinner = byId(layout, id);
        assertEquals("Spinner", spinner.getTagName());
        assertEquals("dropdown", spinner.getAttributeNS(ANDROID, "spinnerMode"));
        assertEquals(entries, spinner.getAttributeNS(ANDROID, "entries"));
        Element label = null;
        NodeList labels = layout.getElementsByTagName("TextView");
        for (int i = 0; i < labels.getLength(); i++) {
            Element candidate = (Element) labels.item(i);
            if (("@+id/" + id).equals(candidate.getAttributeNS(ANDROID, "labelFor"))) {
                label = candidate;
            }
        }
        assertNotNull("Missing dropdown label: " + id, label);
        assertHorizontalRow(label, spinner);
        assertEquals("48dp", spinner.getAttributeNS(ANDROID, "minHeight"));
    }

    private static void assertHorizontalRow(Element left, Element right) {
        Element row = (Element) left.getParentNode();
        assertEquals(row, right.getParentNode());
        assertEquals("LinearLayout", row.getTagName());
        assertEquals("horizontal", row.getAttributeNS(ANDROID, "orientation"));
        assertEquals("center_vertical", row.getAttributeNS(ANDROID, "gravity"));
        assertTrue((left.compareDocumentPosition(right) & Node.DOCUMENT_POSITION_FOLLOWING) != 0);
    }

    private static void assertOptions(Document strings, String name, String... expected) {
        NodeList arrays = strings.getElementsByTagName("string-array");
        for (int i = 0; i < arrays.getLength(); i++) {
            Element array = (Element) arrays.item(i);
            if (name.equals(array.getAttribute("name"))) {
                NodeList items = array.getElementsByTagName("item");
                assertEquals(expected.length, items.getLength());
                for (int j = 0; j < expected.length; j++) {
                    assertEquals(expected[j], items.item(j).getTextContent());
                }
                return;
            }
        }
        throw new AssertionError("Missing options: " + name);
    }
}
