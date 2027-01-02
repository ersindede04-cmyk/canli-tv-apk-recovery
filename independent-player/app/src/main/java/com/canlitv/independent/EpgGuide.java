package com.canlitv.independent;

import android.util.Xml;
import org.xmlpull.v1.XmlPullParser;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.zip.GZIPInputStream;

/** XMLTV reader for the public Turkish FreeEPG feed. Matching is exact after normalization. */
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

    private final Map<String, String> channelIdByName = new HashMap<>();
    private final Map<String, ArrayList<Programme>> programmesById = new HashMap<>();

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
        parser.setInput(input, "UTF-8");
        String tag = null, id = null, title = "", description = "";
        long start = 0, end = 0;
        int event = parser.getEventType();
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                tag = parser.getName();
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
                            String previousId = guide.channelIdByName.get(key);
                            if (previousId == null) guide.channelIdByName.put(key, id);
                            else if (!previousId.equals(id)) guide.channelIdByName.put(key, "");
                        }
                    } else if ("title".equals(tag)) title = value;
                    else if ("desc".equals(tag)) description = value;
                }
            } else if (event == XmlPullParser.END_TAG) {
                String endTag = parser.getName();
                if ("programme".equals(endTag) && id != null && !title.isEmpty() && end > start) {
                    ArrayList<Programme> list = guide.programmesById.get(id);
                    if (list == null) { list = new ArrayList<>(); guide.programmesById.put(id, list); }
                    if (list.size() < 80) list.add(new Programme(id, title, description, start, end));
                }
                if ("channel".equals(endTag) || "programme".equals(endTag)) id = null;
                tag = null;
            }
            event = parser.next();
        }
        for (ArrayList<Programme> list : guide.programmesById.values()) {
            list.sort((a,b) -> Long.compare(a.startMillis,b.startMillis));
        }
        return guide;
    }

    Programme[] forChannel(String name) { return forChannel(name, ""); }

    Programme[] forChannel(String name, String tvgId) {
        String id = tvgId == null ? "" : tvgId.trim();
        ArrayList<Programme> list = id.isEmpty() ? null : programmesById.get(id);
        if (list == null || list.isEmpty()) {
            id = channelIdByName.get(normalize(name));
            list = id == null ? null : programmesById.get(id);
        }
        if (list == null || list.isEmpty()) return new Programme[0];
        long now = System.currentTimeMillis();
        Programme current = null, next = null;
        for (Programme p : list) {
            if (p.startMillis <= now && p.endMillis > now) current = p;
            else if (p.startMillis > now && (next == null || p.startMillis < next.startMillis)) next = p;
        }
        if (current == null && next == null) return new Programme[0];
        return new Programme[]{current, next};
    }

    static String formatTime(long millis) {
        if (millis <= 0) return "";
        return new SimpleDateFormat("HH:mm", Locale.forLanguageTag("tr-TR")).format(new Date(millis));
    }

    private static long parseXmltvTime(String value) {
        if (value == null || value.length() < 14) return 0;
        try {
            String pattern = value.length() > 14 ? "yyyyMMddHHmmss Z" : "yyyyMMddHHmmss";
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            if (value.length() == 14) format.setTimeZone(TimeZone.getTimeZone("UTC"));
            return format.parse(value).getTime();
        } catch (Exception ignored) { return 0; }
    }

    private static String normalize(String value) {
        if (value == null) return "";
        String normalized = value.toLowerCase(Locale.forLanguageTag("tr-TR"))
                .replace('ı','i').replace('ğ','g').replace('ü','u')
                .replace('ş','s').replace('ö','o').replace('ç','c')
                .replaceAll("\\s*\\([^)]*\\)", "")
                .replaceAll("\\s+(sd|hd|uhd|fhd|1080p|720p|576p|480p|360p)$", "")
                .replaceAll("[^a-z0-9]", "");
        if (normalized.equals("tv2")) return "teve2";
        if (normalized.equals("360tv")) return "360";
        if (normalized.equals("mavikaradeniz")) return "mavikaradeniztv";
        if (normalized.equals("htspor")) return "htsportv";
        if (normalized.equals("nowtv")) return "now";
        if (normalized.equals("powerturk")) return "powerturktv";
        if (normalized.equals("benguturktv")) return "benguturk";
        if (normalized.equals("haberturktv")) return "haberturk";
        if (normalized.equals("trteba")) return "trtebaortaokul";
        return normalized;
    }
}
