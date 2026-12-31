# DEVELOPMENT_BACKUP_INDEX.md — CANLI TV proje yedek dizini

Son güncelleme: 2026-12-31
Depo: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
Aktif geliştirme dalı: `feature/tivimate-interface-redesign`
Son bilinen HEAD (31.12.2026): `b8da27207f06238f8712d067b20f965b380312e8` — yeni oturumda tekrar doğrula.

## ChatGPT'nin kaldığı yerden devam etmesi için

- **`CHATGPT_CONTINUITY.md`**: Tek ana hafıza belgesi. Projenin amacı, kullanıcı kararları, kesin kanal korumaları, cihaz testleri, YouTube sorunu, kod konumları, sürüm ve açık işler.
- **`NEXT_SESSION_HANDOFF.md`**: Yeni ChatGPT oturumunda ilk yapılacaklar ve kısa devir talimatı.
- **`SESSION_LOG.md`**: Tarihli işlem günlüğü; her oturum sonunda ek kayıt.
- **`DEVELOPMENT_BACKUP_INDEX.md`**: Bu dosya; yedeklerin ve kayıtların haritası.
- **`RECOVERY_STATUS.md`**: Eski CANLI TV 3.2 APK kurtarma çalışmasının tarihsel durumu. Bağımsız 1.8.x uygulama ile karıştırma.
- `.github/workflows/`: Build ve stream audit iş akışları.
- Ana uygulama kaynakları: `independent-player/`.

## Aktif proje — bağımsız uygulama

| Alan | Değer |
|---|---|
| Sürüm | 1.8.28 |
| versionCode | 52 |
| Package | `com.canlitv.independent` |
| Dal | `feature/tivimate-interface-redesign` |
| Son bilinen commit | `b8da27207f06238f8712d067b20f965b380312e8` |
| Ana Java | `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java` |
| M3U | `independent-player/app/src/main/assets/channels-tr.m3u` |

## APK build kayıtları

| Sürüm | Workflow run | Artifact ID | SHA-256 APK |
|---|---:|---:|---|
| 1.8.34 (58) | Henüz başarılı değil | Yok | APK yok |
| 1.8.28 (52) — tarihsel | 52880410246 | 18293329986 | `06521b32429a392d3b035fb38f6369a991df50b2ddb3f942f5df5b55f36d05cf` |
| 1.8.6 (30) — eski | 52803258687 | 18261878898 | `0e197124fbe6288227cc2ccc61cf53f5dc35bc436650000f9f974b649e1e6e2c` |

1.8.28 artifact ZIP SHA-256: `19db6ddaa103def889a0231da8efa276f3f85525c99886f6b68440ce2f63f324`.

## Açık stream audit

- Run ID: `52880410215`
- Run #: 146
- Son kaydedilen durum: `in_progress`
- Job ID: `163707454847`
- Sonuç ve artifact yeni oturumda kontrol edilmeli.

## Tarihsel 3.2 APK kurtarma

- Workflow run: `52674285629`
- Artifact ID: `18208442892`
- Orijinal APK SHA-256: `eee97a187ca90bf41e8ac0c3e158a454efe359ccae6afea239c3dd0278da703f`
- Universal debug APK SHA-256: `f8d857e5f7cf21194ed6099808e99d6e764ae49797dd66236364698f9b7a4932`
- Bu, orijinal Android Studio projesi değildir; JADX çıktısı decompile edilmiş Java benzeri kaynaklardır.
- Ayrıntılar `RECOVERY_STATUS.md` ve `CHATGPT_CONTINUITY.md` içinde.

## Yedekleme disiplini

1. Her oturum sonunda `SESSION_LOG.md` dosyasına tarihli kayıt ekle.
2. Önemli kullanıcı kararları veya yeni doğrulanmış teknik bulgular varsa `CHATGPT_CONTINUITY.md` güncelle.
3. Sonraki oturumun ilk adımlarını `NEXT_SESSION_HANDOFF.md` içinde güncelle.
4. Yeni build'de sürüm, versionCode, commit, run ID, artifact ID, APK boyutu ve SHA-256 kaydet.
5. Build sonucu ile gerçek cihaz testi sonucunu birbirinden ayır.
6. Secret, token, keystore, parola veya özel erişim anahtarlarını bu dosyalara yazma.
7. Eski kayıtları silme; tarihsel bilgiler yeni durumla çelişiyorsa eski satırı “tarihsel” olarak işaretle.


## 2026-12-31 güncellemesi — v1.8.34 ve runner engeli

- Güncel proje durumu: `PROJECT_STATUS_AND_BACKUP_2026-12-31.md`.
- Güncel devir talimatı: `NEXT_SESSION_HANDOFF.md`.
- Güncel kronoloji: `SESSION_LOG.md`.
- Güncel ana hafıza: `CHATGPT_CONTINUITY.md`.
- Sürüm: 1.8.34 / versionCode 58 / package `com.canlitv.independent`.
- Son bilinen HEAD: `b8da27207f06238f8712d067b20f965b380312e8` (oturum başında doğrula).
- APK build workflow run `52890100522` (#275) ve runner diagnostic run `52890234577` job adımlarına başlamadan başarısız oldu.
- Billing ekranında $0 billable usage, $12/$12 compute kotası kullanımı görüldü. Runner annotation son hesap ödemeleriyle ilgili kısıt bildirdi; kesin kök neden henüz doğrulanmadı.
- 1.8.34 için başarılı APK/artifact bulunmuyor. Eski 1.8.28 APK kaydı yalnızca tarihsel referanstır.
- Kota yenilendikten sonra build yeniden denenmeli. Aynı hata sürerse GitHub Billing/Support incelenmeli.


## DEVAM NOKTASI — 31.12.2026 SON DOĞRULAMA (ÖNCEKİ ÇELİŞKİLİ KAYITLARIN YERİNE)

Bu bölüm, aşağıdaki eski sürüm/commit notlarıyla çelişirse esas alınmalıdır.

- Aktif dal: `feature/tivimate-interface-redesign`.
- Son doğrulanmış kaynak commit: `767db53627c2032170a18c4c92112476751be9fa` (31.12.2026, “build: verify v1.8.35 and upload source archive”).
- Kaynak sürümü: **1.8.35**, versionCode **59**, package **com.canlitv.independent**.
- Android proje kökü: `independent-player/`.
- Kanal yönetimi kodu MainActivity.java'ya eklendi: aynı kategori içinde sıralama, kalıcı gizleme/kaldırma, özel kanal ekleme, M3U/M3U8 önizleme ve seçili içe aktarma. Bu kod henüz Gradle ile başarılı derlenmiş veya gerçek cihazda doğrulanmış değildir.
- Build workflow: `.github/workflows/independent-apk.yml`. APK yanında tam kaynak ZIP artifact'i de üretmek üzere ayarlanmıştır.
- Son build run: [52922357009](https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/actions/runs/52922357009), run #280, attempt 2, **completed/failure**. APK veya kaynak ZIP artifact'i oluşmadı. Job adımları başlamadan runner tahsisi aşamasında durduğu için Gradle derleme hatası olarak yorumlanmamalıdır.
- Önceki run #280 attempt 1 de başarısızdı. Aynı workflow'u kota/runner engeli devam ederken tekrar tekrar başlatma.
- GitHub Free hesapta önceki Billing ekranında dahil Actions compute kotası 12/12 USD kullanılmış, billable usage 0 USD görünmüştü. Bu, ücretli borç olduğunu tek başına göstermez. Kota yenileme tarihi takvim ayının 1'i varsayılmamalı; GitHub Billing döneminden kontrol edilmeli.
- Depo PRIVATE kalmalı. Public yapma, ücretli kullanım açma veya ödeme yapma.
- YouTube TLC/DMAX ses verip siyah görüntü gösterebiliyor; kök neden çözülmedi. WebView/codec/render teşhisi açık. HLS/Media3 akışlarını değiştirme.
- Sonraki oturumda önce bu belgeleri oku, branch HEAD ve Actions durumunu canlı doğrula. Kota/runner izin verdiğinde aynı 1.8.35 workflow'unu yeniden çalıştır; başarılıysa APK ve kaynak ZIP artifact'lerini indir, package/version ve SHA-256 doğrula. Build olmadan APK teslim edildi deme.
- Kullanıcıya geçmişi tekrar anlattırma. Kanal yönetimi kodunu ve tüm commitleri koruyarak buradan devam et.


## 2026-12-31 canlı doğrulama — v1.8.37 hedefi
- Aktif dal: `feature/tivimate-interface-redesign`.
- Bu kontrolün başındaki HEAD: `f833c4a450a402ad58b697f58453182801e829c0`; doğrulama ve dokümantasyon commitleri sonrasında branch HEAD yeniden kontrol edilmelidir.
- Kaynak özellik commit'i: `b0831af44d9bcde41cf698057e3d7696bc3f9573`; versionCode 61 commit'i: `e3664a6dcd9875c8616adce1614173ec9fc799c9`; workflow commit'i: `608ee7b4d53bd16b21d32e60cbef9f2058a000f7`.
- Build run #285 `52931038359` ve #286 `52931045052`: failure; job adımları yok (`steps: null`), log URL yok, artifact listeleri boş.
- Güncel APK/source ZIP artifact'i bulunmuyor. Önceki sürüm artifact'leri güncel 1.8.37 teslimatı değildir.
- Build öncesi kritik düzeltme: `app/build.gradle` versionName hâlâ `1.8.36`, workflow ise `1.8.37` doğruluyor. Kota/runner yenilenince ilk iş bunu düzeltmek.
- GitHub repo API yanıtında `private: true`. Gizlilik korunuyor.
