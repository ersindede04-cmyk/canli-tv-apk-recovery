# Kanal Yönetimi Özelliği

Durum: Kanal yönetimi kodu MainActivity.java içine eklendi (commit 81f99c6, 27a94be, f32f7c2); APK derlemesi ve gerçek cihaz kabul testleri bekliyor.
Tarih: 2026-12-31

## Amaç
Uygulama içinden kanal listesini kullanıcıya göre yönetilebilir yapmak. Özellikler mevcut kanal kataloğunu ve yayın alternatiflerini bozmadan çalışmalıdır.

## Gereksinimler
1. Kanal sıralama: Her kanalı yukarı/aşağı taşıma; kullanıcı sırası uygulama kapanıp açılsa ve yerleşik M3U listesi yenilense de korunmalı.
2. Kanal kaldırma: Kullanıcı bir kanalı listeden kaldırabilmeli. Kaldırılan kanal, varsayılan M3U yenilendiğinde veya uzak aday listeleri birleştirildiğinde izinsiz geri gelmemeli. Kullanıcının daha sonra kendisi yeniden eklemesine izin verilmeli.
3. M3U içe aktarma: Kullanıcı HTTP/HTTPS M3U/M3U8 liste adresi girebilmeli. Uygulama listeyi okuyup kanalları önizlemeli; tümünü ekleme veya seçerek ekleme desteklenmeli. Var olan kanalların üzerine yazılmamalı; aynı kanal adı/akış tekrarı kontrol edilmeli.
4. Tek kanal ekleme: Kanal adı, yayın URL'si ve isteğe bağlı kategori/logo alanlarıyla doğrudan kanal eklenebilmeli.
5. Kalıcılık: Özel kanallar, gizlenen kanallar ve sıralama yerel SharedPreferences/JSON ile saklanmalı. Kullanıcı verisi yalnızca cihazda kalmalı.
6. Güvenlik/doğrulama: Yalnızca HTTP/HTTPS adresleri kabul edilmeli; boş ad/adres, bozuk M3U, yinelenen kayıt ve ağ hataları anlaşılır biçimde ele alınmalı. M3U içe aktarma kullanıcı onayıyla yapılmalı.
7. Kullanılabilirlik: Kanal Yönetimi, mevcut oynatıcı ayarları/kanal panelinden kolay erişilebilir olmalı. Telefon, tablet ve Android TV kumandasıyla kullanılabilmeli.

## Önemli teknik notlar
- Ana kaynak: `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`.
- Kanal modeli: `Channel` (name, url, group, logo, variants).
- Mevcut yerleşik liste yüklemesi `loadPlaylist()` içinde; liste her yenilendiğinde varsayılan/uzak kaynaklar birleştiriliyor ve `normalizeAndGroupChannels()` kategori sıralaması yapıyor.
- Kullanıcı sıralaması kategori normalizasyonundan sonra uygulanmalı; aksi hâlde mevcut otomatik kategori sıralaması kullanıcının sırasını ezer.
- Silinen kanal kimlikleri (normalizeChannelName) kalıcı gizleme listesinde tutulmalı ve kaynak birleştirme sonrasında uygulanmalı.
- Özel kanallar JSON olarak saklanmalı; M3U içe aktarma varsayılan listeyi değiştirmemeli, yalnızca kullanıcı kataloğuna eklemeli.
- Aynı kanal adı varsa otomatik olarak ana yayın adresini değiştirmek yerine kullanıcıya yinelenen kayıt/alternatif yayın seçeneği sunulmalı.
- Mevcut HLS yayınları, 1080p kaynaklar, StreamVariant alternatifleri ve resmi YouTube bağlantıları korunmalı.

## Kabul testleri
- Bir kanalı yukarı/aşağı taşı; uygulamayı kapat/aç; sıra aynı kalmalı.
- Bir kanalı sil; varsayılan M3U yenile; silinen kanal geri gelmemeli.
- M3U URL'si ekle; liste önizlemesi ve seçili kanalları ekleme çalışmalı.
- Tek kanal ekle; uygulamayı yeniden başlat; kanal kalmalı.
- Aynı kanalı tekrar eklemeyi dene; çoğaltma engellenmeli veya kontrollü alternatif olarak sunulmalı.
- İnternet yok/HTTP hata/bozuk M3U durumunda mevcut kanal listesi kaybolmamalı.
- Tablet ve TV Box kumandasında tüm yönetim işlemleri erişilebilir olmalı.

## Uygulama durumu
Kanal yönetimi arayüzü, yerel özel kanal kataloğu, gizleme, aynı kategori içinde sıralama, M3U önizleme ve tek kanal ekleme kaynak koda eklendi. Derleme/cihaz testleri geçmeden özellik doğrulanmış kabul edilmemelidir.