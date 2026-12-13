package com.ytmlegacy.android.yt;

import java.util.ArrayList;
import java.util.List;

/** A parsed browse or search answer. */
public final class Page {

    /** A group of items with an optional title. */
    public static final class Section {
        public static final int LIST = 0;
        public static final int CAROUSEL = 1;
        /** Genre / navigation buttons. */
        public static final int TILES = 2;

        public String title = "";
        public int style = LIST;
        public final List<Item> items = new ArrayList<Item>();
        /** "More" target, may be empty. */
        public String moreBrowseId = "";
        public String moreParams = "";
        /** Continuation of this section's list, may be empty. */
        public String continuation = "";
        /** True when the continuation is sent as ?ctoken= (old style), false for a body token. */
        public boolean legacyContinuation;
    }

    public String title = "";
    public String subtitle = "";
    public String secondSubtitle = "";
    public String thumb = "";
    public String description = "";
    /** Artist of an album page, if linked. */
    public String artist = "";
    public String artistId = "";
    /** Playlist id that plays the page (album OLAK…, playlist PL…/RD…). */
    public String playlistId = "";
    /** Artist "shuffle"/"radio" playlist ids from the header buttons. */
    public String shufflePlaylistId = "";
    public String radioPlaylistId = "";
    public String radioVideoId = "";
    public final List<Section> sections = new ArrayList<Section>();

    /** The section holding the main track list (playlist/album/search), or null. */
    public Section mainList() {
        Section best = null;
        for (Section s : sections) {
            if (s.style != Section.LIST) continue;
            if (best == null || s.items.size() > best.items.size()
                    || (s.continuation.length() > 0 && best.continuation.length() == 0)) {
                best = s;
            }
        }
        return best;
    }

    /** Every playable song on the page, in order. */
    public List<Song> songs() {
        List<Song> out = new ArrayList<Song>();
        for (Section s : sections) {
            if (s.style != Section.LIST) continue;
            for (Item i : s.items) if (i.song != null) out.add(i.song);
        }
        return out;
    }

    /**
     * Groups {@link Item#VIDEO} results from untitled search lists into a dedicated "Videos"
     * section with a "More" target (or attaches the target to an existing Videos shelf).
     * Returns true when the page has a dedicated video section.
     */
    public boolean organizeVideoSection(String title, String moreBrowseId) {
        for (Section s : sections) {
            if (s.title.length() == 0 || s.items.isEmpty()) continue;
            boolean allVideos = true;
            for (Item i : s.items) {
                if (i.type != Item.VIDEO) {
                    allVideos = false;
                    break;
                }
            }
            if (allVideos && (s.title.equalsIgnoreCase(title) || s.items.size() > 1)) {
                if (s.moreBrowseId.length() == 0 && moreBrowseId != null && moreBrowseId.length() > 0) {
                    s.moreBrowseId = moreBrowseId;
                }
                return true;
            }
        }
        List<Item> videos = new ArrayList<Item>();
        java.util.Iterator<Section> sit = sections.iterator();
        while (sit.hasNext()) {
            Section s = sit.next();
            if (s.title.length() > 0 || s.style != Section.LIST) continue;
            java.util.Iterator<Item> it = s.items.iterator();
            while (it.hasNext()) {
                Item item = it.next();
                if (item.type == Item.VIDEO && item.song != null) {
                    videos.add(item);
                    it.remove();
                }
            }
            if (s.items.isEmpty() && s.continuation.length() == 0) sit.remove();
        }
        if (videos.isEmpty()) return false;
        Section videoSection = new Section();
        videoSection.title = title;
        videoSection.style = Section.LIST;
        videoSection.moreBrowseId = moreBrowseId == null ? "" : moreBrowseId;
        videoSection.items.addAll(videos);
        sections.add(videoSection);
        return true;
    }

    /** Appends up to {@code limit} playable items from a video search page as a Videos section. */
    public void appendVideoResults(Page videoPage, String title, String moreBrowseId, int limit) {
        if (videoPage == null || limit <= 0) return;
        Section vMain = videoPage.mainList();
        if (vMain == null || vMain.items.isEmpty()) return;
        java.util.Set<String> seen = new java.util.HashSet<String>();
        for (Section s : sections) {
            for (Item i : s.items) {
                if (i.song != null && i.song.videoId.length() > 0) seen.add(i.song.videoId);
            }
        }
        Section videoSection = new Section();
        videoSection.title = title;
        videoSection.style = Section.LIST;
        videoSection.moreBrowseId = moreBrowseId == null ? "" : moreBrowseId;
        for (Item it : vMain.items) {
            if (videoSection.items.size() >= limit) break;
            if (it.song == null || it.song.videoId.length() == 0) continue;
            if (seen.add(it.song.videoId)) videoSection.items.add(it);
        }
        if (!videoSection.items.isEmpty()) sections.add(videoSection);
    }
}
