import fs from "node:fs";

const playlistPath = "independent-player/app/src/main/assets/channels-tr.m3u";
const activityPath = "independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java";
const outputDir = "logo-audit-results";
fs.mkdirSync(outputDir, { recursive: true });
const playlist = fs.readFileSync(playlistPath, "utf8");
const activity = fs.readFileSync(activityPath, "utf8");

function normalize(value) {
  let key = String(value || "").toLocaleLowerCase("tr-TR")
    .replace(/[ıİ]/g, "i").replace(/ğ/g, "g").replace(/ü/g, "u")
    .replace(/ş/g, "s").replace(/ö/g, "o").replace(/ç/g, "c")
    .replace(/\s*\([^)]*\)/g, "")
    .replace(/\s+(sd|hd|uhd|1080p|720p|576p|480p|360p)$/i, "")
    .replace(/[^a-z0-9]/g, "");
  const aliases = {
    sozcutelevizyonu:"sozcutv", sozcu:"sozcutv", szctv:"sozcutv",
    tv2:"teve2", teve:"teve2", nowtv:"now", "360tv":"360",
    benguturktv:"benguturk", haberturktv:"haberturk",
    kanal8:"kanal8", tv8:"kanal8", kanal85:"kanal85",
    tv85:"kanal85", tv8bucuk:"kanal85", a2tv:"a2",
    kozatvsd:"kozatv", turkhabertv:"turkhaber",
    haber61:"haber61tv"
  };
  return aliases[key] || key;
}

const logoMap = new Map();
for (const match of activity.matchAll(/case\s+"([^"]+)"\s*:\s*return\s+"([^"]+)"/g)) {
  logoMap.set(match[1], match[2]);
}
const channels = new Map();
let current = null;
for (const raw of playlist.split(/\r?\n/)) {
  const line = raw.trim();
  if (line.startsWith("#EXTINF")) {
    const comma = line.indexOf(",");
    const name = comma >= 0 ? line.slice(comma + 1).trim() : "Kanal";
    const logo = (line.match(/tvg-logo="([^"]*)"/i) || [])[1] || "";
    channels.set(normalize(name), { name, logo, origin:"M3U" });
  }
}
const dynamicNames = new Set();
for (const match of activity.matchAll(/addChannelIfMissing\(list,\s*"([^"]+)"/g)) dynamicNames.add(match[1]);
for (const match of activity.matchAll(/setYouTubeOnlyPrimary\(list,\s*"([^"]+)"/g)) dynamicNames.add(match[1]);
for (const name of dynamicNames) {
  const key = normalize(name);
  const existing = channels.get(key);
  const mapped = logoMap.get(key) || "";
  if (!existing) channels.set(key, { name, logo:mapped, origin:"Java dynamic" });
  else if (!existing.logo && mapped) existing.logo = mapped;
}

const items = [...channels.values()];
const missing = items.filter(item => !item.logo);
const unique = [...new Map(items.filter(item => item.logo).map(item => [item.logo, {
  url:item.logo, channels:[item.name], origin:item.origin
}])).values()];
for (const item of unique) {
  item.channels = items.filter(channel => channel.logo === item.url).map(channel => channel.name);
}

function inspectImage(bytes, contentType) {
  if (bytes.length >= 8 && bytes[0]===0x89 && bytes[1]===0x50 && bytes[2]===0x4e && bytes[3]===0x47) return "PNG";
  if (bytes.length >= 3 && bytes[0]===0xff && bytes[1]===0xd8 && bytes[2]===0xff) return "JPEG";
  if (bytes.length >= 6 && String.fromCharCode(...bytes.slice(0,3))==="GIF") return "GIF";
  if (bytes.length >= 12 && String.fromCharCode(...bytes.slice(0,4))==="RIFF" && String.fromCharCode(...bytes.slice(8,12))==="WEBP") return "WEBP";
  if (bytes.length >= 2 && bytes[0]===0x42 && bytes[1]===0x4d) return "BMP";
  const text = new TextDecoder().decode(bytes).trimStart().toLowerCase();
  if (text.startsWith("<svg") || (text.startsWith("<?xml") && text.includes("<svg"))) return "SVG";
  if (/image\/(avif|heic|heif|jxl)/i.test(contentType)) return "IMAGE_MIME";
  return "";
}

async function probe(item) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 12000);
  try {
    const response = await fetch(item.url, {
      method:"GET",
      headers:{
        "user-agent":"UMUT-TV-LogoAudit/1.0",
        "accept":"image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8",
        "range":"bytes=0-32767"
      },
      signal:controller.signal,
      redirect:"follow"
    });
    const contentType = response.headers.get("content-type") || "";
    let chunks=[], total=0;
    if (response.body) {
      const reader=response.body.getReader();
      while(total<32768) {
        const {done,value}=await reader.read();
        if(done)break;
        const part=value.subarray(0,32768-total);
        chunks.push(part); total+=part.length;
        if(total>=32768)break;
      }
      try { await reader.cancel(); } catch {}
    }
    const bytes=new Uint8Array(total);
    let offset=0;
    for(const chunk of chunks){bytes.set(chunk,offset);offset+=chunk.length;}
    const format=inspectImage(bytes,contentType);
    let status="OK";
    if(!response.ok)status="HTTP_ERROR";
    else if(!/^image\//i.test(contentType) && !format)status="NON_IMAGE";
    else if(!format)status="UNKNOWN_IMAGE_FORMAT";
    return {
      channels:item.channels.join("; "),url:item.url,status,http_status:response.status,
      content_type:contentType,format,bytes_read:total,
      note:status==="OK"?"HTTP and image bytes verified":""
    };
  } catch(error) {
    return {
      channels:item.channels.join("; "),url:item.url,
      status:error.name==="AbortError"?"TIMEOUT":"FETCH_ERROR",
      http_status:"",content_type:"",format:"",bytes_read:0,note:error.message
    };
  } finally { clearTimeout(timer); }
}

let cursor=0;
const results=new Array(unique.length);
const concurrency=6;
async function worker(){
  while(true){
    const index=cursor++;
    if(index>=unique.length)return;
    results[index]=await probe(unique[index]);
    const done=results.filter(Boolean).length;
    if(done%10===0||done===unique.length)console.log("Logo kontrolü "+done+"/"+unique.length);
  }
}
await Promise.all(Array.from({length:Math.min(concurrency,unique.length)},()=>worker()));

const summary={
  generated_at:new Date().toISOString(),
  runtime_channel_count:items.length,
  channels_with_logo:items.length-missing.length,
  channels_missing_logo:missing.length,
  unique_logo_urls:unique.length,
  urls_ok:results.filter(x=>x.status==="OK").length,
  urls_http_error:results.filter(x=>x.status==="HTTP_ERROR").length,
  urls_non_image:results.filter(x=>x.status==="NON_IMAGE"||x.status==="UNKNOWN_IMAGE_FORMAT").length,
  urls_timeout:results.filter(x=>x.status==="TIMEOUT").length,
  urls_fetch_error:results.filter(x=>x.status==="FETCH_ERROR").length,
  note:"Bu denetim HTTP erişimini ve görsel baytlarını kontrol eder; logonun doğru kanala ait olduğunu görsel olarak kanıtlamaz."
};
fs.writeFileSync(outputDir+"/report.json",JSON.stringify({summary,missing,results},null,2));
const cols=["channels","status","http_status","content_type","format","bytes_read","url","note"];
const cell=value=>'"'+String(value??"").replaceAll('"','""')+'"';
fs.writeFileSync(outputDir+"/report.csv",[cols.join(","),...results.map(row=>cols.map(col=>cell(row[col])).join(","))].join("\n"));
const md=[
  "# UMUT TV logo URL denetimi","",
  "- Runtime katalog kanal sayısı: "+summary.runtime_channel_count,
  "- Logo atanmış: "+summary.channels_with_logo,
  "- Logosuz dinamik/katalog kanalı: "+summary.channels_missing_logo,
  "- Benzersiz logo URL: "+summary.unique_logo_urls,
  "- Görsel baytları doğrulandı: "+summary.urls_ok,
  "- HTTP hatası: "+summary.urls_http_error,
  "- Görsel olmayan/formatı tanınmayan: "+summary.urls_non_image,
  "- Zaman aşımı: "+summary.urls_timeout,
  "- Diğer bağlantı hatası: "+summary.urls_fetch_error,"",
  summary.note,"",
  "## Logo atanmamış kanallar","",
  ...(missing.length?missing.map(item=>"- "+item.name+" ("+item.origin+")"):["- Yok"]),
  "","## URL sonuçları","","| Kanal | Sonuç | MIME | Format | HTTP |","|---|---|---|---|---|",
  ...results.map(row=>"| "+row.channels.replaceAll("|","/")+" | "+row.status+" | "+row.content_type+" | "+row.format+" | "+row.http_status+" |")
];
fs.writeFileSync(outputDir+"/report.md",md.join("\n"));
console.log(JSON.stringify(summary,null,2));
