package com.canlitv.independent;

import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.zip.GZIPInputStream;

/** XMLTV reader for FreeEPG. Matches broadcaster IDs and display names robustly. */
final class EpgGuide {
    static final String FEED_URL = "https://free-epg.de/api/epg/tr.xml.gz";

    static final class Programme {
        final String channelId, title, description;
        final long startMillis, endMillis;
        Programme(String id, String title, String description, long start, long end) {
            this.channelId=id; this.title=title; this.description=description;
            this.startMillis=start; this.endMillis=end;
        }
    }

    private final Map<String, ArrayList<String>> channelIdsByName = new HashMap<>();
    private final Map<String, ArrayList<Programme>> programmesById = new HashMap<>();
    private final Map<String, ArrayList<Programme>> programmesByCanonicalId = new HashMap<>();

    static EpgGuide download() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(FEED_URL).openConnection();
        connection.setConnectTimeout(12000);
        connection.setReadTimeout(60000);
        connection.setRequestProperty("User-Agent", "CanliTV/1.8.8 (Android XMLTV)");
        connection.setRequestProperty("Accept-Encoding", "gzip");
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new Exception("EPG HTTP " + code);
            InputStream raw = connection.getInputStream();
            String encoding = connection.getContentEncoding();
            InputStream input = "gzip".equalsIgnoreCase(encoding) || FEED_URL.endsWith(".gz")
                    ? new GZIPInputStream(raw) : raw;
            try { return parse(input); } finally { input.close(); }
        } finally {
            connection.disconnect();
        }
    }

    private static EpgGuide parse(InputStream input) throws Exception {
        EpgGuide guide = new EpgGuide();
        XmlPullParser parser = Xml.newPullParser();
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false);
        // Let the XML declaration choose the encoding; hard-coding UTF-8 can corrupt legacy Turkish feeds.
        parser.setInput(input, null);
        String id = null, title = "", description = "";
        long start = 0, end = 0;
        int event = parser.getEventType();
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                String tag = parser.getName();
                if ("channel".equals(tag)) {
                    id = parser.getAttributeValue(null, "id");
                } else if ("programme".equals(tag)) {
                    id = parser.getAttributeValue(null, "channel");
                    start = parseXmltvTime(parser.getAttributeValue(null, "start"));
                    end = parseXmltvTime(parser.getAttributeValue(null, "stop"));
                    title = "";
                    description = "";
                } else if ("display-name".equals(tag) || "title".equals(tag) || "desc".equals(tag)) {
                    String value = parser.nextText().trim();
                    if ("display-name".equals(tag) && id != null && !value.isEmpty()) {
                        String key = normalize(value);
                        if (!key.isEmpty()) {
                            ArrayList<String> ids = guide.channelIdsByName.get(key);
                            if (ids == null) { ids = new ArrayList<>(); guide.channelIdsByName.put(key, ids); }
                            if (!ids.contains(id)) ids.add(id);
                        }
                    } else if ("title".equals(tag) && !value.isEmpty()) {
                        title = value;
                    } else if ("desc".equals(tag)) {
                        description = value;
                    }
                }
            } else if (event == XmlPullParser.END_TAG) {
                String endTag = parser.getName();
                if ("programme".equals(endTag) && id != null && !title.isEmpty() && end > start) {
                    ArrayList<Programme> list = guide.programmesById.get(id);
                    if (list == null) { list = new ArrayList<>(); guide.programmesById.put(id, list); }
                    if (list.size() < 160) list.add(new Programme(id, title, description, start, end));
                }
                if ("channel".equals(endTag) || "programme".equals(endTag)) id = null;
            }
            event = parser.next();
        }

        for (ArrayList<Programme> list : guide.programmesById.values()) {
            list.sort((a,b) -> Long.compare(a.startMillis,b.startMillis));
        }
        // FreeEPG IDs use the canonical form (e.g. StarTV.tr); some local M3U IDs append @SD/@HD.
        // Indexing both forms avoids losing a valid schedule solely because of a quality suffix.
        for (Map.Entry<String, ArrayList<Programme>> entry : guide.programmesById.entrySet()) {
            String key = canonicalId(entry.getKey());
            if (key.isEmpty()) continue;
            ArrayList<Programme> merged = guide.programmesByCanonicalId.get(key);
            if (merged == null) {
                merged = new ArrayList<>();
                guide.programmesByCanonicalId.put(key, merged);
            }
            for (Programme p : entry.getValue()) {
                boolean duplicate = false;
                for (Programme existing : merged) {
                    if (existing.startMillis == p.startMillis && existing.endMillis == p.endMillis
                            && existing.title.equalsIgnoreCase(p.title)) {
                        duplicate = true;
                        break;
                    }
                }
                if (!duplicate) merged.add(p);
            }
        }
        for (ArrayList<Programme> list : guide.programmesByCanonicalId.values()) {
            list.sort((a,b) -> Long.compare(a.startMillis,b.startMillis));
        }
        return guide;
    }

    int getProgrammeChannelCount() { return programmesById.size(); }

    Programme[] forChannel(String name) { return forChannel(name, ""); }

    Programme[] forChannel(String name, String tvgId) {
        String rawId = tvgId == null ? "" : tvgId.trim();
        ArrayList<Programme> list = rawId.isEmpty() ? null : programmesById.get(rawId);
        if (list == null || list.isEmpty()) {
            String canonical = canonicalId(rawId);
            list = canonical.isEmpty() ? null : programmesByCanonicalId.get(canonical);
        }
        if (list == null || list.isEmpty()) {
            list = bestNameMatch(name);
        }
        if (list == null || list.isEmpty()) return new Programme[0];
        return currentAndNext(list);
    }


    private ArrayList<Programme> bestNameMatch(String name) {
        ArrayList<String> ids = channelIdsByName.get(normalize(name));
        if (ids == null || ids.isEmpty()) return null;
        ArrayList<Programme> best = null;
        int bestScore = -1;
        long now = System.currentTimeMillis();
        for (String id : ids) {
            ArrayList<Programme> candidate = programmesById.get(id);
            if (candidate == null || candidate.isEmpty()) continue;
            int score = 0;
            for (Programme p : candidate) {
                if (p.startMillis <= now && p.endMillis > now) { score += 1000; break; }
            }
            for (Programme p : candidate) {
                if (p.startMillis > now) { score += 500; break; }
            }
            score += Math.min(candidate.size(), 100);
            if (score > bestScore) { bestScore = score; best = candidate; }
        }
        return best;
    }

    private static Programme[] currentAndNext(ArrayList<Programme> list) {
        long now = System.currentTimeMillis();
        Programme current = null, next = null;
        for (Programme p : list) {
            if (p.startMillis <= now && p.endMillis > now) current = p;
            else if (p.startMillis > now && (next == null || p.startMillis < next.startMillis)) next = p;
        }
        if (current == null && next == null) return new Programme[0];
        // Keep fixed [current, next] positions. If a feed has a gap before the
        // next programme, callers must not mistake that next item for "now".
        return new Programme[]{current, next};
    }

    static String formatTime(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("HH:mm", Locale.forLanguageTag("tr-TR")).format(new Date(millis));
    }

    private static long parseXmltvTime(String value) {
        if (value == null) return 0;
        String stamp = value.trim();
        if (stamp.length() < 14) return 0;
        try {
            SimpleDateFormat format;
            if (stamp.length() == 14) {
                format = new SimpleDateFormat("yyyyMMddHHmmss", Locale.US);
                format.setTimeZone(TimeZone.getTimeZone("UTC"));
            } else {
                // XMLTV normally uses "yyyyMMddHHmmss +0300", but some feeds omit
                // the space or use an ISO-style +03:00 offset. Accept all three.
                String compact = stamp.replaceAll("\\s+", "");
                if (compact.endsWith("Z")) {
                    format = new SimpleDateFormat("yyyyMMddHHmmss'Z'", Locale.US);
                    format.setTimeZone(TimeZone.getTimeZone("UTC"));
                } else {
                    compact = compact.replaceAll("([+-]\\d{2}):(\\d{2})$", "$1$2");
                    format = new SimpleDateFormat("yyyyMMddHHmmssZ", Locale.US);
                    stamp = compact;
                }
            }
            format.setLenient(false);
            java.text.ParsePosition position = new java.text.ParsePosition(0);
            java.util.Date parsed = format.parse(stamp, position);
            return parsed != null && position.getIndex() == stamp.length() ? parsed.getTime() : 0;
        } catch (Exception ignored) { return 0; }
    }

    private static String canonicalId(String value) {
        if (value == null) return "";
        String id = value.trim();
        int quality = id.indexOf('@');
        if (quality >= 0) id = id.substring(0, quality);
        return normalize(id);
    }

    private static String normalize(String value) {
        if (value == null) return "";
        String normalized = Normalizer.normalize(value.toLowerCase(Locale.forLanguageTag("tr-TR")),
                    Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('ı','i')
                .replaceAll("\\s*\\([^)]*\\)", "")
                .replaceAll("\\s*(sd|hd|uhd|fhd|1080p|720p|576p|480p|360p|turkiye|turkey)$", "")
                .replaceAll("[^a-z0-9]", "");
        // Common broadcaster naming variants between M3U and XMLTV display-name fields.
        if (normalized.equals("atvhd")) return "atv";
        if (normalized.equals("kanaldturkiye")) return "kanald";
        if (normalized.equals("startvhd")) return "startv";
        if (normalized.equals("showtvhd")) return "showtv";
        if (normalized.equals("tv8hd")) return "tv8";
        if (normalized.equals("trt1hd")) return "trt1";
        if (normalized.equals("ntvhd")) return "ntv";
        if (normalized.equals("tv100hd")) return "tv100";
        if (normalized.equals("cnbcehd")) return "cnbce";
        if (normalized.equals("tv2")) return "teve2";
        if (normalized.equals("360tv")) return "360";
        if (normalized.equals("mavikaradeniz")) return "mavikaradeniztv";
        if (normalized.equals("htspor")) return "htsportv";
        if (normalized.equals("nowtv") || normalized.equals("nowturkiye")) return "now";
        if (normalized.equals("powerturk")) return "powerturktv";
        if (normalized.equals("benguturktv")) return "benguturk";
        if (normalized.equals("haberturktv")) return "haberturk";
        if (normalized.equals("trteba")) return "trtebaortaokul";
        if (normalized.equals("spacetoon")) return "spacetoonturkey";
        // The local M3U uses these short labels while FreeEPG publishes the full names.
        if (normalized.equals("astv")) return "bursaastv";
        if (normalized.equals("turkhabertv")) return "turkhaber";
        if (normalized.equals("show")) return "showtv";
        if (normalized.equals("star")) return "startv";
        if (normalized.equals("a haber")) return "ahaber";
        if (normalized.equals("a spor")) return "aspor";
        if (normalized.equals("a para")) return "apara";
        if (normalized.equals("cnbce")) return "cnbce";
        if (normalized.equals("trt1")) return "trt1";
        return normalized;
    }
}
