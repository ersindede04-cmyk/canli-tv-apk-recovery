import fs from "node:fs";
import { spawn } from "node:child_process";

const playlistPath = "independent-player/app/src/main/assets/channels-tr.m3u";
const activityPath = "independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java";
const outputDir = "stream-audit-results";
fs.mkdirSync(outputDir, { recursive: true });
const playlist = fs.readFileSync(playlistPath, "utf8");
const activity = fs.readFileSync(activityPath, "utf8");
const entries = [];
let current = null;

for (const raw of playlist.split(/\r?\n/)) {
  const line = raw.trim();
  if (line.startsWith("#EXTINF")) {
    const comma = line.indexOf(",");
    current = { channel: comma >= 0 ? line.slice(comma + 1).trim() : "Kanal", kind: "Ana kaynak", label: "" };
  } else if (line && !line.startsWith("#") && current) {
    if (/^https?:\/\//i.test(line)) entries.push({ ...current, url: line });
    current = null;
  }
}
const channelPattern = /addChannelIfMissing\(list,\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"\s*\);/g;
for (const match of activity.matchAll(channelPattern)) {
  entries.push({ channel: match[1], label: "", kind: "Umay ek kanal", url: match[2] });
}
const gunesPattern = /addGunesChannel\(list,\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"\s*\);/g;
for (const match of activity.matchAll(gunesPattern)) {
  entries.push({ channel: match[1], label: "", kind: "Güneş TV kaynağı", url: match[2] });
}
const variantPattern = /addVariant\(list,\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)"\s*\);/g;
for (const match of activity.matchAll(variantPattern)) {
  entries.push({ channel: match[1], label: match[2], kind: "Alternatif kalite kaynağı", url: match[3] });
}
// One-off user-supplied candidates: audit only; never import these into the app automatically.
const candidateFile = ".github/scripts/user-candidate-streams.txt";
if (fs.existsSync(candidateFile)) {
  for (const raw of fs.readFileSync(candidateFile, "utf8").split(/\r?\n/)) {
    const line = raw.trim();
    if (!line || (line.startsWith("#") && !line.startsWith("#SOURCE|"))) continue;
    const [type, ...parts] = line.replace(/^#SOURCE\|/, "SOURCE|").split("|");
    if (type === "DIRECT" && parts.length >= 2) {
      const channel = parts[0].trim();
      const url = parts[1].trim();
      const userAgent = parts[2]?.trim() || ""; // Optional per-source User-Agent from the candidate file.
      if (/^https?:\/\//i.test(url)) entries.push({ channel, label: "", kind: "Gönderilen doğrudan aday", url, user_agent: userAgent });
    } else if (type === "SOURCE" && parts.length >= 2) {
      const sourceName = parts[0].trim();
      const sourceUrl = parts.slice(1).join("|").trim();
      try {
        const response = await fetch(sourceUrl, {
          headers: { "user-agent": "CanliTVStreamAudit/1.0" },
          signal: AbortSignal.timeout(18000)
        });
        if (!response.ok) throw new Error("HTTP " + response.status);
        const body = (await response.text()).slice(0, 12000000);
        let sourceChannel = sourceName;
        for (const rawLine of body.split(/\r?\n/)) {
          const candidateLine = rawLine.trim();
          if (candidateLine.startsWith("#EXTINF")) {
            const comma = candidateLine.indexOf(",");
            sourceChannel = comma >= 0 ? candidateLine.slice(comma + 1).trim() : sourceName;
          } else if (candidateLine && !candidateLine.startsWith("#") && /^https?:\/\//i.test(candidateLine)) {
            entries.push({ channel: sourceChannel || sourceName, label: "", kind: "Gönderilen liste: " + sourceName, url: candidateLine });
            sourceChannel = sourceName;
          }
        }
        console.log("Aday liste alındı: " + sourceName);
      } catch (error) {
        console.log("Aday liste alınamadı: " + sourceName + " — " + error.message);
      }
    }
  }
}
// Never probe Tele1 (permanent exclusion) or TRT Belgesel (user-confirmed working source).
// An empty PROBE_CHANNELS value means a full audit of the remaining channels.
const normalizeFilter = value => value.toLocaleLowerCase("tr-TR").normalize("NFD").replace(/[\u0300-\u036f]/g, "").replace(/ı/g, "i");
const excludedFromAudit = item => {
  const key = normalizeFilter(item.channel).replace(/[^a-z0-9]/g, "");
  return key.startsWith("tele1") || key.includes("trtbelgesel");
};
const eligibleEntries = entries.filter(item => !excludedFromAudit(item));

// Keep the quality scan focused on channels that actually exist in the app.
// Candidate playlists may contain thousands of unrelated international channels.
const appChannelKeys = new Set();
let appChannelName = "";
for (const raw of playlist.split(/\r?\n/)) {
  const line = raw.trim();
  if (line.startsWith("#EXTINF")) {
    const comma = line.indexOf(",");
    appChannelName = comma >= 0 ? line.slice(comma + 1).trim() : "";
    if (appChannelName) appChannelKeys.add(normalizeChannelKey(appChannelName));
  }
}
// Explicitly audit the cinema/sports entries from the user-provided rideordie16 list,
// even when they are not yet part of the installed app playlist.
for (const name of ["CINE5 TV", "beIN SPORTS HABER"]) appChannelKeys.add(normalizeChannelKey(name));
for (const pattern of [
  /addChannelIfMissing\(list,\s*"([^"]+)"/g,
  /addGunesChannel\(list,\s*"([^"]+)"/g,
  /addVariant\(list,\s*"([^"]+)"/g
]) {
  for (const match of activity.matchAll(pattern)) appChannelKeys.add(normalizeChannelKey(match[1]));
}
function normalizeChannelKey(value) {
  let key = normalizeFilter(String(value || "").replace(/\([^)]*\)/g, ""))
    .replace(/\b(sd|hd|uhd|360p|480p|576p|720p|1080p|1440p|2160p|backup|yedek|alternatif)\b/g, " ")
    .replace(/[^a-z0-9]/g, "");
  const aliases = {
    sozcutelevizyonu:"sozcutv", sozcu:"sozcutv", szctv:"sozcutv",
    tv2:"teve2", nowtv:"now", htspor:"htsportv", haberturktv:"haberturk",
    trteba:"trtebaortaokul", powerturk:"powerturktv", benguturktv:"benguturk",
    tlctr:"tlc", tlctv:"tlc", dmaxtr:"dmax"
  };
  return aliases[key] || key;
}
const appChannelEntries = eligibleEntries.filter(item => appChannelKeys.has(normalizeChannelKey(item.channel)));
const filterTokens = (process.env.PROBE_CHANNELS || "").split(",").map(value => normalizeFilter(value.trim())).filter(Boolean);
const auditEntries = filterTokens.length
  ? appChannelEntries.filter(item => filterTokens.some(token => normalizeFilter(item.channel).includes(token)))
  : appChannelEntries;
// Focused news-channel runs keep the CNN Türk, Sözcü TV and EKOTÜRK variant matrix quick to inspect.
// CNN Türk, Sözcü TV ve Ekotürk için HLS master içindeki gerçek kalite varyantlarını
// ayrı ayrı çözümleyip FFprobe ile denetle. Ana playlist adresi de ayrıca test edilir.
const masterCandidates = [...new Map(auditEntries
  .filter(item => /\.m3u8(?:[?#]|$)/i.test(item.url))
  .map(item => [item.channel + "\n" + item.url, item])).values()];
const masterExpansionNotes = [];
let masterCursor = 0;
async function expandMasterWorker() {
  while (true) {
    const index = masterCursor++;
    if (index >= masterCandidates.length) return;
    const item = masterCandidates[index];
    try {
      const response = await fetch(item.url, {
        headers: {
          "user-agent": item.user_agent || "CanliTVStreamAudit/1.0",
          "accept": "application/vnd.apple.mpegurl,application/x-mpegURL,*/*"
        },
        signal: AbortSignal.timeout(9000)
      });
      if (!response.ok) throw new Error("HTTP " + response.status);
      const body = (await response.text()).slice(0, 1000000);
      if (!body.includes("#EXTM3U")) throw new Error("HLS manifest değil");
      const rows = body.split(/\\r?\\n/);
      for (let i = 0; i < rows.length; i++) {
        const line = rows[i].trim();
        if (!line.startsWith("#EXT-X-STREAM-INF:")) continue;
        let uri = "";
        for (let j = i + 1; j < rows.length; j++) {
          const candidate = rows[j].trim();
          if (candidate && !candidate.startsWith("#")) { uri = candidate; break; }
        }
        if (!uri) continue;
        const height = Number((line.match(/RESOLUTION=\\d+x(\\d+)/i) || [])[1] || 0);
        const quality = height ? height + "p" : "HLS varyantı";
        const variantUrl = new URL(uri, item.url).toString();
        auditEntries.push({
          channel: item.channel,
          label: quality,
          kind: "HLS master kalite varyantı",
          url: variantUrl,
          user_agent: item.user_agent || ""
        });
      }
      masterExpansionNotes.push(item.channel + ": master incelendi");
    } catch (error) {
      masterExpansionNotes.push(item.channel + ": master varyantları okunamadı — " + error.message);
    }
  }
}
await Promise.all(Array.from({ length: Math.min(8, masterCandidates.length) }, () => expandMasterWorker()));
console.log("HLS kalite taraması: " + masterExpansionNotes.join(" | "));
// Includes the adaptive Sözcü TV BluTV master endpoint in the channel-specific candidate set.
const unique = [...new Map(auditEntries.map(item => [item.channel + "\n" + item.url, item])).values()];
const timeoutMs = Math.max(5000, Number(process.env.PROBE_TIMEOUT_SECONDS || 14) * 1000);
const concurrency = Math.max(1, Math.min(8, Number(process.env.PROBE_CONCURRENCY || 4)));
let cursor = 0;
const results = new Array(unique.length);

function probe(item) {
  return new Promise(resolve => {
    const args = ["-v","error","-user_agent",item.user_agent || "CanliTVStreamAudit/1.0","-rw_timeout","9000000",
      "-analyzeduration","1000000","-probesize","1000000","-read_intervals","%+4",
      "-show_entries","stream=codec_type,codec_name,width,height,bit_rate","-of","json",item.url];
    let stdout = "", stderr = "", timedOut = false, settled = false;
    const child = spawn("ffprobe", args, { stdio: ["ignore","pipe","pipe"] });
    const timer = setTimeout(() => { timedOut = true; child.kill("SIGKILL"); }, timeoutMs);
    child.stdout.on("data", chunk => { if (stdout.length < 200000) stdout += chunk.toString(); });
    child.stderr.on("data", chunk => { if (stderr.length < 8000) stderr += chunk.toString(); });
    child.on("error", error => finish(null, error));
    child.on("close", code => finish(code, null));
    function finish(code, spawnError) {
      if (settled) return;
      settled = true;
      clearTimeout(timer);
      let parsed = {};
      try { parsed = JSON.parse(stdout || "{}"); } catch {}
      const streams = Array.isArray(parsed.streams) ? parsed.streams : [];
      const video = streams.find(stream => stream.codec_type === "video");
      const audio = streams.find(stream => stream.codec_type === "audio");
      let status = "BAŞARISIZ";
      if (!timedOut && !spawnError && code === 0 && video) status = "ÇALIŞIYOR";
      else if (!timedOut && !spawnError && code === 0 && audio) status = "YALNIZCA SES";
      else if (timedOut) status = "ZAMAN AŞIMI";
      const height = video?.height || null;
      const labelHeight = Number((item.label || "").match(/(\d{3,4})p/i)?.[1] || 0);
      resolve({
        channel:item.channel, kind:item.kind, expected_quality:item.label || "", status,
        video_codec:video?.codec_name || "", audio_codec:audio?.codec_name || "",
        width:video?.width || null, height, actual_quality:height ? height + "p" : "",
        label_mismatch:Boolean(labelHeight && height && Math.abs(labelHeight-height)>80),
        url:item.url,
        error:(spawnError || (timedOut ? new Error("Zaman aşımı") : code !== 0 ? new Error(stderr.trim() || "ffprobe exit " + code) : null))?.message || ""
      });
    }
  });
}
async function worker() {
  while (true) {
    const index = cursor++;
    if (index >= unique.length) return;
    results[index] = await probe(unique[index]);
    const done = results.filter(Boolean).length;
    if (done % 10 === 0 || done === unique.length) console.log("Kontrol: " + done + "/" + unique.length);
  }
}
await Promise.all(Array.from({ length:concurrency }, () => worker()));
const summary = {
  generated_at:new Date().toISOString(), total:results.length,
  working:results.filter(x=>x.status==="ÇALIŞIYOR").length,
  audio_only:results.filter(x=>x.status==="YALNIZCA SES").length,
  timed_out:results.filter(x=>x.status==="ZAMAN AŞIMI").length,
  failed:results.filter(x=>x.status==="BAŞARISIZ").length,
  quality_label_mismatches:results.filter(x=>x.label_mismatch).length,
  note:"Kısa FFprobe kontrolü erişilebilir medya akışını ve bildirilen çözünürlüğü sınar; uzun süreli kararlılığı veya Android cihazında oynatılabilirliği tek başına kanıtlamaz."
};
fs.writeFileSync(outputDir + "/report.json", JSON.stringify({summary,results}, null, 2));
const columns=["channel","kind","expected_quality","status","video_codec","audio_codec","width","height","actual_quality","label_mismatch","url","error"];
const csvCell=value=>'"'+String(value??"").replaceAll('"','""')+'"';
fs.writeFileSync(outputDir + "/report.csv", [columns.join(","),...results.map(row=>columns.map(col=>csvCell(row[col])).join(","))].join("\n"));
const md=["# Canlı TV yayın denetimi","",
  "- Tarih: "+summary.generated_at,"- Denetlenen kaynak: "+summary.total,
  "- Çalışıyor: "+summary.working,"- Yalnızca ses: "+summary.audio_only,
  "- Zaman aşımı: "+summary.timed_out,"- Başarısız: "+summary.failed,
  "- Etiket/gerçek çözünürlük uyuşmazlığı: "+summary.quality_label_mismatches,"",
  summary.note,"","| Kanal | Kaynak | Sonuç | Çözünürlük |","|---|---|---|---|",
  ...results.map(row=>"| "+row.channel.replaceAll("|","/")+" | "+row.kind+(row.expected_quality?" ("+row.expected_quality+")":"")+" | "+row.status+" | "+(row.actual_quality||"Belirlenemedi")+" |")];
fs.writeFileSync(outputDir + "/report.md", md.join("\n"));
console.log(JSON.stringify(summary,null,2));
