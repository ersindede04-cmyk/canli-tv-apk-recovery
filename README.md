# CANLI TV Android uygulaması — geliştirme deposu

Bu depo iki ayrı işi içerir:
1. **Bağımsız CANLI TV uygulaması:** Güncel geliştirme çalışması; telefon, tablet ve Android TV Box için uygulama içi yayın oynatma deneyimi.
2. **CANLI TV 3.2 APK kurtarma:** Eski APK'dan statik kaynak kurtarma ve inceleme. Bu, bağımsız uygulamanın kaynak projesi değildir.

## ChatGPT oturumları arasında devamlılık

Yeni bir ChatGPT oturumu veya hesapla çalışmaya devam ederken ilk olarak şu dosyalar okunmalıdır:

- [CHATGPT_CONTINUITY.md](CHATGPT_CONTINUITY.md) — projenin ana hafızası: kararlar, test sonuçları, kanal korumaları, kod konumları, mevcut sürüm ve açık işler.
- [NEXT_SESSION_HANDOFF.md](NEXT_SESSION_HANDOFF.md) — yeni oturum için kısa başlangıç talimatı.
- [SESSION_LOG.md](SESSION_LOG.md) — kronolojik oturum günlüğü.
- [DEVELOPMENT_BACKUP_INDEX.md](DEVELOPMENT_BACKUP_INDEX.md) — yedek/artifact dizini.
- [PROJECT_STATUS_AND_BACKUP_2026-12-31.md](PROJECT_STATUS_AND_BACKUP_2026-12-31.md) — güncel teknik durum, runner engeli ve sıradaki işlemler.
- [RECOVERY_STATUS.md](RECOVERY_STATUS.md) — eski 3.2 APK kurtarma geçmişi.

Yeni oturumdaki asistan kullanıcıya projeyi yeniden anlattırmamalı; önce bu belgeleri okumalı, sonra GitHub'daki güncel branch/commit ve Actions sonuçlarını doğrulamalıdır.

## Aktif bağımsız uygulama

- Aktif dal: `feature/tivimate-interface-redesign`
- Güncel kaynak hedefi: 1.8.37 (versionCode 61). Kanal yönetimi ve TV kumandası kanal seçimi kaynak koduna eklendi; APK/cihaz testleri bekliyor.
- Son sürüm için APK henüz başarıyla derlenmedi; ayrıntı için güncel durum belgesine bakın.
- Package: `com.canlitv.independent`
- Ana kaynak: `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`
- Kanal listesi: `independent-player/app/src/main/assets/channels-tr.m3u`

- Güncel kaynak hedefi: **1.8.37 / versionCode 61**, package `com.canlitv.independent`. Sayı tuşlarıyla kanal seçimi ve TV kumandası kanal geçişleri kaynak koduna eklendi; APK ve fiziksel kumanda testleri bekliyor.
- Build workflow son iki denemede runner başlangıç aşamasında başarısız oldu; artifact yok. Ayrıntı ve kritik sürüm uyuşmazlığı için `NEXT_SESSION_HANDOFF.md` ve `PROJECT_STATUS_AND_BACKUP_2026-12-31.md` dosyalarındaki 31.12.2026 canlı doğrulama ekini oku.
- Önümüzdeki build öncesi `app/build.gradle` içindeki versionName 1.8.36 → 1.8.37 olarak düzeltilmeli; workflow 1.8.37 bekliyor.

## Güvenlik ve doğrulama

- Depo Private tutulmalıdır.
- API anahtarı, token, parola, keystore veya kişisel veri commit edilmemelidir.
- Build başarısı gerçek cihazda yayın oynatmanın başarılı olduğunu kanıtlamaz. Her test seviyesi ayrı raporlanmalıdır.
- Büyük APK/ZIP dosyaları kaynak deposuna eklenmemeli; GitHub Actions artifact veya güvenli dosya alanı kullanılmalıdır.
- Eski APK'dan çıkarılan decompile kaynakları orijinal Android Studio/Gradle kaynak kodu değildir.
