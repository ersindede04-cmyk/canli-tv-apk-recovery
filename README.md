# CANLI TV Android uygulaması ve APK kurtarma deposu

Bu depo iki ayrı çalışmayı barındırır. Birbirine karıştırılmamalıdır:

1. **Bağımsız reklamsız Canlı TV uygulaması:** `release-1.8.5-thematic-channels` dalında geliştirilen, telefon/tablet/Android TV Box hedefli uygulama. Son bilinen başarılı APK 1.8.6'dır.
2. **Eski CANLI TV 3.2 APK kurtarma çalışması:** `main` dalındaki APKTool/JADX iş akışıyla eski APK'nın statik olarak incelenmesi ve yeniden derleme denemesidir. Bu çalışma orijinal Android Studio/Gradle kaynak projesini geri getirmiş sayılmaz.

## Yeni oturumda devam
İlk olarak [NEXT_SESSION_HANDOFF.md](NEXT_SESSION_HANDOFF.md) ve [DEVELOPMENT_BACKUP_INDEX.md](DEVELOPMENT_BACKUP_INDEX.md) belgelerini oku. Bu belgelerde mevcut sürümler, doğrulanmış APK hash'leri, workflow/artifact numaraları, ürün kararları ve sonraki işler bulunur.

## Temel ürün kuralları
- Bağımsız uygulama reklamsız kalmalı; reklam SDK'ları eklenmemeli.
- 1080p kaynaklar korunmalı; düşük çözünürlüklü alternatifler yalnızca doğrulanmışsa eklenmeli.
- Telefon, tablet ve Android TV Box desteği tek uygulamada sürdürülmeli.
- Yayıncı/YouTube tarafındaki reklamlar uygulama içi reklam olarak değerlendirilmemeli; YouTube alternatifi açıkça belirtilmeli.
- EPG verisi doğrulanmadıkça program adı/saat uydurulmamalı.
- Build başarısı, fiziksel cihaz testi başarısı olarak sunulmamalı.

## Dosya güvenliği
Repo içine API anahtarı, token, keystore, parola veya kişisel veri ekleme. Büyük APK/ZIP dosyaları GitHub Actions artifact olarak saklanmalı. Decompile edilmiş kod orijinal kaynak kodu değildir.

