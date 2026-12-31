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
