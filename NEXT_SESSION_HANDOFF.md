# CANLI TV - Oturum Devir ve Devam Belgesi

Son güncelleme: 2026-12-30
Depo: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery

## İlk okunacak belge
Yeni oturumda önce bu dosyayı, ardından `DEVELOPMENT_BACKUP_INDEX.md` dosyasını oku. Bu belgeler mevcut durum, doğrulanmış çıktılar, açık işler ve hangi projenin hangisi olduğunu açıklar.

## Proje ayrımı: iki ayrı çalışma

### A) Bağımsız, reklamsız Canlı TV uygulaması
- Repo: `ersindede04-cmyk/canli-tv-apk-recovery`
- Geliştirme dalı: `release-1.8.5-thematic-channels`
- Son bilinen başarılı sürüm: 1.8.6
- versionCode: 30
- applicationId: `com.canlitv.independent`
- Son bilinen başarılı workflow run: `52803258687`
- Artifact ID: `18261878898`
- APK: `CanliTV-1.8.6.apk`
- APK boyutu: 4,874,232 bayt
- SHA-256: `0e197124fbe6288227cc2ccc61cf53f5dc35bc436650000f9f974b649e1e6e2c`
- Önceki oturumda indirilen dosya: `/mnt/data/CanliTV-1.8.6.apk`
- 125 kanal ve 11 resmî YouTube alternatif bağlantısı içerdiği raporlandı.
- Telefon/tablet dokunmatik arayüzü ve Android TV için D-pad odaklı sade arayüz hedefleniyor.
- Gerçek telefon, tablet ve TV Box üzerinde fiziksel test yapıldığı doğrulanmadı.
- EPG eklenmedi; güvenilir ve kapsamlı ücretsiz kaynak doğrulanmadı.
- Akış denetimi işleri önceki oturumda devam ediyordu. Tamamlandıkları varsayılmamalı. Önceki run ID'leri: `52803162249`, `52803258484`; son denetim job ID: `163445923983`.

### B) Eski CANLI TV 3.2 APK kaynak kurtarma
- Aynı depo içinde kurtarma iş akışı ve girdi parçaları üzerinden yürütüldü.
- Orijinal paket adı: `canlitvizle.turktv.mobiltvizle`
- versionName: 3.2, versionCode: 32
- Orijinal APK SHA-256: `eee97a187ca90bf41e8ac0c3e158a454efe359ccae6afea239c3dd0278da703f`
- Kaynak kurtarma workflow run: `52674285629`
- Artifact ID: `18208442892`
- Kurtarma ZIP'i: `CANLI-TV-3.2-kaynak-ve-apk.zip` (yaklaşık 279 MB)
- ZIP içindeki genişletilmiş kurtarma paketi yaklaşık 335.6 MB.
- Çıktılarda APKTool kaynak/manifest/Smali ve JADX Java benzeri kaynak dökümleri var.
- Bu çıktı orijinal Android Studio/Gradle kaynak projesi değildir. JADX çıktısı kayıplı decompile sonucudur.
- Universal debug APK: `CANLI-TV-3.2-universal-debug.apk`
- Boyut: 20,595,108 bayt
- SHA-256: `f8d857e5f7cf21194ed6099808e99d6e764ae49797dd66236364698f9b7a4932`
- Önceki oturumdaki dosya yolu: `/mnt/data/CANLI-TV-3.2-universal-debug.apk`
- Universal APK için workflow imza doğrulamasında v2 ve v3 başarılı raporlandı.
- İmza orijinal geliştirici imzası değil; mevcut uygulamanın üzerine güncelleme garantisi yok.
- Gerçek cihaz kurulumu ve yayın oynatma testi yapılmadı.

## Eski 3.2 APK inceleme bulguları
- Google Mobile Ads, Meta Audience Network, Unity LevelPlay/IronSource ve Google IMA/VAST reklam bileşenleri tespit edildi.
- Açılışta reklam göstermeyi zorlayan bir ayar tespit edildi.
- Google Play Billing ve reklamsız/premium mekanizmaları mevcut.
- Manifestte Play lisans kontrolü ve split APK metadata'sı var.
- Android TV Leanback launcher bildirimi bulunamadı.
- Player tarafında ExoPlayer/Media3 ve IMA reklam yükleyicisi kullanımı görüldü.
- Bazı dosyalarda sunucu anahtarı/kimlik bilgisi benzeri sabitler bulundu. Değerleri hiçbir belgeye, commit'e veya kullanıcıya açık çıktıya kopyalama. Yeni uygulamaya taşımama. Gerekirse ilgili hizmet sahipliği doğrulanıp anahtar rotasyonu değerlendirilmeli.

## Ürün kararları ve gereksinimler
1. Bağımsız uygulama reklamsız olacak. Reklam SDK'sı, reklam çağrısı, reklam gösterim alanı veya reklam amaçlı izleme eklenmeyecek.
2. Yayıncıların veya resmî YouTube sayfalarının kendi reklamları uygulamanın kontrolü dışındadır; YouTube alternatifleri açıkça böyle etiketlenmeli.
3. Mevcut 1080p kaynaklar korunacak. 360p/480p/576p alternatifleri yalnızca gerçekten mevcut ve doğrulanmışsa eklenecek.
4. Kanal listesinde aynı kanal tek satır olacak; farklı çözünürlük ve kaynaklar kanalın alternatifleri olarak gruplanacak.
5. Birleşik APK telefon, tablet ve Android TV Box desteği sunmalı.
6. TV arayüzünde D-pad/uzaktan kumanda gezinmesi; mobil/tablette dokunmatik gezinme olmalı.
7. Gerçek EPG verisi yoksa yayın saati veya program adı uydurulmayacak.
8. Çalışmayan, tekrarlı veya yetkisiz bağlantılar eklenmeyecek. Akışın HTTP erişimi başarılı olması, cihazda görüntü verdiğini tek başına kanıtlamaz.
9. Eski 3.2 paketinden yalnızca hukuken ve teknik olarak uygun, reklam/lisans/kimlik doğrulama bileşenlerinden bağımsız UI ve player davranışları referans alınabilir. Eski paketi reklamsız son ürün diye sunma.

## Sonraki oturumda yapılacaklar
1. Önce GitHub deposunun güncel durumunu ve dalları kontrol et. Bu devir belgesindeki SHA/run numaralarını mevcut Actions kayıtlarıyla karşılaştır.
2. Bağımsız uygulama dalını aç; 1.8.6 sürümünün kaynak kodu ve workflow durumunu doğrula.
3. Akış denetimi run'larının sonuçlarını kontrol et; başarısız/eksik kanalları ayıkla ve her kanalın kalite alternatiflerini kanıtla.
4. Eski 3.2 kurtarma raporunu ve kodunu yalnızca referans olarak kullan; mevcut bağımsız uygulamanın çalışan özelliklerini bozma.
5. Sonraki sürüm geliştirmelerini küçük, test edilebilir commit'lere böl. Her tamamlanan aşamada kaynak, workflow, rapor ve bu devir belgesini güncelle.
6. Her APK için versionName/versionCode, package ID, SHA-256, workflow run ve artifact ID kaydet.
7. Build başarılı demek cihaz testi başarılı demek değildir. Gerçek cihaz testleri ayrı raporlanmalı.

## Güvenlik ve dosya koruma
- APK, API anahtarı, token, keystore, parola ve kişisel veri commit etme.
- Eski APK'dan çıkarılan sabit anahtarları hiçbir yerde açıkça yazma.
- Büyük ikili dosyalar GitHub kaynak deposuna zorla eklenmemeli; Actions artifact veya uygun güvenli depolama kullanılmalı.
- Var olan çalışan kaynakları silme/üzerine yazma. Önce dalı ve son commit'i doğrula.
