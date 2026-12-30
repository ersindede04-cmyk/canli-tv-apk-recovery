# CANLI TV geliştirme yedek indeksi

Güncelleme: 2026-12-30

## GitHub deposu
- https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
- Ana dal: `main`
- Bağımsız uygulama geliştirme dalı: `release-1.8.5-thematic-channels`
- Diğer dal: `independent-android-player`

## Kalıcı oturum belgeleri
- `NEXT_SESSION_HANDOFF.md`: Yeni oturumda ilk okunacak, iki projeyi ayıran devam talimatları.
- `DEVELOPMENT_BACKUP_INDEX.md`: Bu indeks.
- `RECOVERY_STATUS.md`: Eski 3.2 APK kurtarma iş akışı ve önceki durum kaydı. Bu dosyanın eski bölümleri tarihsel kayıt niteliğindedir; en güncel sonuçlar devir belgesindedir.
- `.github/workflows/apk-recovery.yml`: 3.2 APK parçalarını birleştirme, APKTool/JADX kurtarma ve APK denemesi workflow'u.
- `input/README.md`: Büyük APK'nın parçalara ayrılmış girdi düzeni.

## APK ve Actions kayıtları
| Çalışma | Workflow run | Artifact ID | Sonuç |
|---|---:|---:|---|
| Bağımsız Canlı TV 1.8.6 | 52803258687 | 18261878898 | Başarılı build |
| 3.2 kaynak kurtarma | 52674285629 | 18208442892 | Kaynak kurtarma ve debug APK çıktıları |
| Bağımsız akış denetimi | 52803162249 | Sonuç teyit edilecek | Önceki oturumda çalışıyordu |
| Bağımsız akış denetimi | 52803258484 | Job 163445923983 | Önceki oturumda çalışıyordu |

## Bağımsız 1.8.6 APK
- Dosya: `CanliTV-1.8.6.apk`
- Boyut: 4,874,232 bayt
- SHA-256: `0e197124fbe6288227cc2ccc61cf53f5dc35bc436650000f9f974b649e1e6e2c`
- Package: `com.canlitv.independent`
- versionName/versionCode: `1.8.6 / 30`
- Önceki sohbet çalışma alanındaki yol: `/mnt/data/CanliTV-1.8.6.apk`

## Eski 3.2 kurtarma
- Orijinal APK SHA-256: `eee97a187ca90bf41e8ac0c3e158a454efe359ccae6afea239c3dd0278da703f`
- Kurtarma arşivi: `CANLI-TV-3.2-kaynak-ve-apk.zip` (279 MB)
- Universal debug APK: `CANLI-TV-3.2-universal-debug.apk` (20,595,108 bayt)
- Universal debug SHA-256: `f8d857e5f7cf21194ed6099808e99d6e764ae49797dd66236364698f9b7a4932`
- Not: debug imza orijinal imza değildir; gerçek cihaz testi yapılmamıştır.
- Not: Decompile çıktısı orijinal Android Studio/Gradle projesi değildir.

## Yedekleme politikası
- Her yeni özellik/onarım ayrı ve açıklayıcı commit.
- Her sürümde APK metadata + SHA-256 + Actions run/artifact ID.
- Son oturumda alınan kararlar ve kalan işler `NEXT_SESSION_HANDOFF.md` içine yazılır.
- APK ve büyük ZIP dosyaları repo içine değil, Actions artifact olarak saklanır.
- Secret/credential/keystore dosyaları commit edilmez.
