# UMUT TV — Yapılacaklar Listesi

## 2027-01-01 — YouTube'dan normal kanala dönüşte kategori kontrollerini geri yükleme (v1.8.46 / code70)

- İkinci hata: YouTube oynatımı durdurulup normal HLS/Media3 kanala geçildiğinde YouTube için gizlenen kategori başlığı/şeridi geri görünmüyordu.
- `stopYouTubeWebView()` içinde `youtubePlaybackActive=false` sonrasında kategori başlığı görünür yapılıyor ve `updateCategoryAccordionVisibility()` çağrılıyor. Bu geri yükleme WebView null olsa bile çalışır.
- Önceki YouTube tam ekran kategori menüsü düzeltmesiyle birlikte sürüm 1.8.46 / versionCode 70 olarak derlenecek. Altı YouTube yayın URL'si ve normal HLS yayın mantığı değiştirilmedi.
- Java düzeltme commit'i: `0691778a1643dde5b18a5157c21595a3e82df9a3`; Gradle: `5992e7bc07ef9c1d3debf2ce2eacaa8f41263bf4`; workflow: `5062303a3508be1f8dd767e05338c12cba1b338c`.
- Build ve gerçek cihaz testi bekliyor. Test: YouTube tam ekranda kategoriyi aç, Haber/Belgesel'den kategori değiştir, normal HLS kanala geç, kategori başlığının geri geldiğini doğrula; aynı akışı YouTube'dan başka bir YouTube kanalına ve normal kanaldan YouTube'a da dene.


## 2027-01-01 — YouTube tam ekran kategori menüsü son rötuşu (v1.8.45 / code69)

- YouTube tabanlı altı kanalda (CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET) tam ekran sol kanal çekmecesi açıkken kategori başlığı artık gizlenmeyecek.
- `hideYouTubeAppChrome()` önce `categoryAccordionHeader` ve `categoryHorizontalScroll` öğelerini koşulsuz `GONE` yapıyordu. Bu yüzden panel açılıyor olsa bile Haber/Belgesel/Spor gibi kategori seçimi kullanılamıyordu.
- Düzeltme: çekmece açıkken kategori başlığı görünür; kategori akordiyonu açılmışsa yatay kategori şeridi görünür. Çekmece kapalıyken ikisi de gizli kalır. Kategori seçimi mevcut `applyOverlayCategory()` ve `renderChannels()` akışını kullanır; YouTube yayın URL'leri, WebView oynatımı ve Media3/HLS tarafı değiştirilmedi.
- Sürüm hedefi 1.8.45 / versionCode 69. APK workflow doğrulaması ve artifact adları buna eşitlendi.
- Kaynak commit: `e470040cb92e3c63ee15ebe94a1593b5d78b1b95`; build config: `42dca82ecd153ced3dd2796718f3b0c3b0db26a2`; workflow: `381fe6c08520ad4d4e4cfbf8bd879677160ac9d5`.
- Henüz build ve gerçek cihaz testi sonucu doğrulanmadı. Telefon, tablet ve Android TV Box'ta her altı kanalda reklam öncesi/sonrası ve canlı tam ekranda panel açma, kategori açma, Haber↔Belgesel geçişi, kanal seçimi, geri tuşu ve tam ekranın korunması test edilmeli.

Son güncelleme: 01.01.2027 (YouTube tam ekran kategori menüsü düzeltmesi eklendi)
Depo: ersindede04-cmyk/canli-tv-apk-recovery
Çalışma dalı: feature/tivimate-interface-redesign

Bu dosya açık geliştirme, doğrulama ve teslimat işlerinin tek kayıt noktasıdır. Tamamlanmamış işler tamamlandı olarak işaretlenmemelidir.

## 2027-01-01 — YouTube özel tam ekran menü katmanı düzeltmesi
- [x] YouTube özel tam ekran görünümü açıldığında sol kanal tutamacı ve kanal çekmecesini Android decor katmanında YouTube görünümünün üzerine taşı.
- [x] Tam ekrandan çıkışta kontrolleri özgün videoFrame ebeveynine ve layout parametrelerine geri döndür.
- [x] Ölçeklendirme mantığına ve altı kanalın YouTube adreslerine dokunma.
- [x] v1.8.44 / code68 APK derlemesini ve paket sürümünü doğrula (Actions run 53097634019).
- [ ] Telefon, tablet ve Android TV Box üzerinde altı kanalın reklam öncesi/sonrası ve canlı yayında sol menü davranışını test et.
- [ ] TLC/DMAX görüntü hizalaması için gerçek cihaz testi yap; henüz düzeltilmiş sayma.


## Öncelik 1 — Kanal yönetimi (kaynak koduna uygulandı; build/cihaz testi bekliyor)
- [x] Ana ekrana erişilebilir Kanal Yönetimi girişi eklendi.
- [x] Aynı kategori içinde kanalları yukarı/aşağı taşıma ve kullanıcı sırasını SharedPreferences ile saklama eklendi.
- [x] Kanal kaldırma/gizleme; varsayılan veya uzak liste yenilenince geri gelmesini engelleme eklendi.
- [x] HTTP/HTTPS M3U/M3U8 URL'sini alıp listeyi önizleme ve seçili kanalları içe aktarma eklendi.
- [x] Tek kanal ekleme: ad, yayın URL'si, isteğe bağlı kategori/logo eklendi.
- [x] Yinelenen kanal kontrolü ve mevcut ana yayını ezmeden alternatif ekleme eklendi.
- [x] Özel kanallar, gizlenen kanallar ve sıra bilgisini cihazda kalıcı tutma eklendi.
- [x] M3U indirme/ayrıştırma hatasında mevcut kataloğu değiştirmeyen önizleme akışı eklendi.
- [ ] Telefon, tablet ve Android TV kumandası/D-pad ile kullanılabilirlik testi.
- [ ] TV kumandasında rakam tuşlarıyla doğrudan kanal numarası seçimini doğrula (ör. 1 ardından 2 = listedeki 12. kanal).
Teknik kabul kriterleri: CHANNEL_MANAGEMENT_SPEC.md. Kod commit'leri: 81f99c6, 27a94be, f32f7c2. Derleme henüz tamamlanmadı; tüm maddeler build ve cihaz testinden sonra ancak doğrulanmış sayılacak.

## Öncelik 2 — APK ve kaynak ZIP teslimatı
- [ ] GitHub Actions runner/hesap engelini çözümle; son build run 52931038359 (#285) ve 52931045052 (#286) job adımları başlamadan başarısız oldu; artifact yok.
- [ ] APK build öncesi `independent-player/app/build.gradle` içindeki versionName değerini 1.8.36'dan 1.8.37'ye düzelt; workflow 1.8.37 bekliyor. Bu uyuşmazlık build doğrulamasını kesin olarak başarısız kılar.
- [ ] Actions annotation'ındaki recent account payments kısıtlamasını GitHub Billing/Support üzerinden netleştir. $0 billable usage tek başına borç kanıtı değildir; YAML değişikliği hesap kısıtını çözmez.
- [ ] GitHub Actions ücretsiz kullanım hakkının yenilenmesini Billing ekranından doğrula; yenilenme doğrulanmadan gereksiz workflow denemesi yapma.
- [ ] Runner açıldığında APK workflow'unu çalıştır.
- [ ] APK package=com.canlitv.independent, versionName ve versionCode değerlerini güncel kaynak hedefiyle karşılaştırarak doğrula.
- [ ] APK SHA-256 ve artifact bağlantısını kaydet.
- [ ] Tam kaynak ZIP artifact'ı üret ve indirilebilirliğini doğrula.
- [ ] Yeni APK ve kaynak ZIP teslimat bilgilerini handoff, durum ve yedek indeksine ekle.
Durum: 1.8.37/code61 için doğrulanmış APK veya artifact yok.

## Öncelik 3 — YouTube uygulama içi oynatma (altı kanal)
- [ ] TLC, DMAX, CNN Türk, Sözcü TV, Akit TV ve TVNET YouTube yayınlarında siyah ekran/oynatılmıyor sorununu teşhis et.
- [ ] Harici tarayıcıya veya YouTube uygulamasına yönlendirmeyi çözüm olarak kullanma.
- [ ] Kullanıcının örnek uygulama adını/Play Store bağlantısını veya APK'sını sağlayınca teknik player yaklaşımını incele.
- [ ] YouTube embed/oynatıcı koşullarını ve hata callback'lerini doğrula; politika veya erişim kısıtlarını aşmaya çalışma.
- [ ] Gerçek cihazda görüntü ve ses oynatımını doğrula. Kalite menüsünün görünmesi başarı değildir.
- [ ] Altı kanalın resmî YouTube canlı bağlantıları kaynak koduna eklendi: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET. Akit TV kanal kimliği UCbaLyHJp6S9Lsj6oT9aJsQw; TVNET kanal kimliği UC8rh34IlJTN0lDZlTwzWzjg. Kaynak kodu eklentisi derleme/cihaz testi bekliyor. YouTube teşhis sonuçlarını cihaz/Android WebView bilgisi ve her denemenin ayrı ses-görüntü sonucuyla proje günlüğüne kaydet.
- [ ] Tam ekran kategori navigasyonu ile YouTube oynatma ekranının D-pad/Back davranışlarının çakışmadığını TV Box üzerinde doğrula.
Detaylı bağlam: CHATGPT_CONTINUITY.md.

## Öncelik 4 — Yayın kaynakları ve denetim
- [x] Akış denetimi run 52880410215 tamamlandı; artifact indirildi ve rapor incelendi. 1.064 kaynak: 599 çalışıyor, 39 zaman aşımı, 426 başarısız, yalnızca ses 0, çözünürlük etiketi uyuşmazlığı 0. Bu FFprobe kontrolüdür, cihaz oynatımını kanıtlamaz.
- [ ] CNN Türk, Sözcü TV, TLC ve DMAX kaynaklarını yalnızca mevcut/kullanıcı tarafından sağlanan adaylarla incele; FFprobe erişimini cihaz oynatımı olarak etiketleme.
- [ ] Kullanıcının çalıştığını bildirdiği TRT Belgesel ve TV100 kaynaklarını değiştirme.
- [ ] Tele1'i tüm listelerden ve denetimlerden hariç tut.
- [ ] Çalışan 1080p kaynakları ve mevcut 360p/480p/720p/2160p alternatiflerini koru; olmayan kaliteyi uydurma.
- [ ] NOW HLS ana kaynağı ve YouTube alternatifi ile Kudüs TV'nin kayıtlı resmi/YouTube alternatiflerini koru; canlılıklarını doğrulanmış gibi sunma.
- [ ] Kanal kaynaklarının durumunu (HTTP erişimi, manifest/FFprobe, Android cihaz oynatımı) ayrı ayrı kaydet.

## Öncelik 5 — Arayüz, cihaz desteği ve oynatıcı davranışı
- [x] Kanal satırlarında mevcut M3U tvg-logo adreslerini gösteren görsel alan ve logo yüklenirken harfli yedek eklendi.
- [x] Kanal değişiminde logo + kanal adını animasyonla gösteren, 2,8 saniye sonra kaybolan OSD eklendi.
- [x] Yerleşik 100 kanalın tamamına (ilk 67 + eksik 33) tvg-logo URL'si eklendi; 33 eksik kanal için yayıncı sayfaları, Commons, tv-logo/tv-logos ve yayın listelerinde eşleşen görseller kullanıldı. URL erişilebilirliği ve gerçek cihaz render testi hâlâ yapılmalı.
- [x] Logo yükleyicide 2 MB indirme sınırı, 216×168'e küçültülmüş bitmap, URL bazlı bellek önbelleği, eşzamanlı istek engeli ve başarısız URL önbelleği eklendi.
- [ ] Logo görsellerinin erişilebilirliği, yavaş ağ ve gerçek cihaz render davranışını test et.
- [ ] Ana ekran/oynatıcıdaki çakışan ikon ve sembollerin telefon, tablet ve TV Box çözünürlüklerinde yerleşim denetimini tamamla. Dar ekranda EKRAN/REHBER düğmeleri artık dikey ayrılıyor; saha testi gerekli.
- [ ] OSD'nin kanal çekmecesi, tam ekran kontrolleri, YouTube WebView ve yatay/dikey yön değişiminde çakışmadığını doğrula.

- [ ] Telefon, tablet ve Android TV Box için portre/yatay yerleşimi kontrol et.
- [ ] Android TV kumanda odağı ve D-pad ile gezinmeyi kontrol et.
- [ ] CH+/CH-, Page Up/Down ve D-pad yukarı/aşağı ile kanal değiştirmeyi fiziksel TV Box kumandasında doğrula.
- [ ] Sayısal kanal seçimini fiziksel kumandada doğrula: 12 yazıldığında listedeki 12. kanal açılmalı; tek haneli numara zaman aşımıyla, OK/Enter ile de onaylanabilmeli.
- [ ] Kanal değişiminde ekranda kanal numarası ve kanal adını birlikte gösteren kısa bilgi bandı (OSD) ekle/doğrula; numaralandırma, ekranda görünen kanal sırasıyla birebir eşleşmeli.
- [ ] Rakam tuşlarının farklı TV Box/Android TV kumandalarında gönderdiği KeyEvent kodlarını test et; desteklenmeyen tuş eşlemelerini cihaz kaydıyla düzelt.
- [ ] Oynatıcı kontrollerinin görünme/gizlenme, tam ekran ve ekran yönü davranışlarını denetle.
- [ ] Kullanıcının seçtiği yayın kalitesinin kanal değişiminde ve uygulama yeniden açıldığında korunmasını doğrula.
- [ ] Kategori menüsü, tüm kanallara dönüş ve alternatif yayınların kanal altında gruplanmasını koru.
- [ ] EPG/kanal rehberi varsa mevcut davranışını denetle; çalıştığı kanıtlanmayan veriyi vaat etme.
- [ ] Kullanılmayan/ölü bağlantıları yalnızca aktif işlevi olmadığı ve başka özelliği bozmadığı doğrulanınca kaldır.

## Öncelik 6 — Proje bakımı ve oturumlar arası teslim
- [ ] Her kaynak değişikliğini küçük, açıklayıcı commit ile kaydet.
- [ ] Her kod değişikliğinde derleme ve uygun otomatik kontrolleri çalıştır; cihaz testini ayrı kaydet.
- [ ] README, CHATGPT_CONTINUITY, NEXT_SESSION_HANDOFF, SESSION_LOG, PROJECT_STATUS ve DEVELOPMENT_BACKUP_INDEX dosyalarını gerçek sonuçlarla güncel tut.
- [ ] Repo Private kalmalı; kullanıcı onayı olmadan görünürlük, ödeme veya abonelik değiştirilmemeli.
- [ ] API anahtarı, token, parola, keystore ve özel erişim bilgilerini commit etme.

## Korunacak teknik sabitler
- Package: com.canlitv.independent
- Güncel kaynak hedefi: 1.8.39 / versionCode 63 (APK henüz derlenmedi/doğrulanmadı)
- Android proje kökü: independent-player/
- Ana kaynak: independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java
- M3U: independent-player/app/src/main/assets/channels-tr.m3u
- Aktif dal: feature/tivimate-interface-redesign
- Çalışan yayınlar ve alternatif kaynaklar korunmalı; özel kullanıcı ayarları varsayılan liste yenilemesinden bağımsız olmalı.

## Son doğrulanmış Actions durumu
- 31.12.2026 07:18 UTC itibarıyla kanal yönetimi kaynak kodu commit edildi; 1.8.35 / versionCode 59 için APK + kaynak ZIP workflow'u güncellendi. Workflow run 52922357009 ilk denemede runner/başlangıç aşamasında başarısız oldu; artifact yok.
- APK run 52890100522: job failed; artifact listesi boş.
- Runner diagnostic run 52890234577: job failed; artifact listesi boş.
- Her iki run için job adımları başlamamış. Yeni APK yok.
- Run 52880410215 akış denetimi başarılı; artifact ID 18296375447 (CANLI-TV-stream-audit), SHA-256 digest `11010c9dfa29287245b8ea6c93f25649cccb5d4f908c115cb0727ea82ccd5195`. Rapor 1.064 kaynakta 599 erişilebilir, 39 timeout, 426 başarısız sonucu verdi. Bu yalnızca FFprobe/erişim kontrolüdür.

## Devam sırası
1. Önce gerçek kaynak kodunda kanal yönetimi için mevcut yükleme, model ve SharedPreferences akışını incele.
2. Özelliği küçük, güvenli kod değişiklikleriyle uygula; çalışan yayınları koru.
3. Derleme/otomatik kontrolleri çalıştır. Runner engeli nedeniyle yapılamayan testleri açıkça belirt.
4. YouTube ve akış denetimi sorunlarını ayrı iş olarak sürdür.
5. Runner engeli çözüldüğünde APK + kaynak ZIP üret, metadata/hash/artifact doğrula.

## KESİNLİKLE YAPILMASI GEREKENLER — TV kumandası / gerçek kanal deneyimi (31.12.2026)
Bu bölüm önceki yapılacakların üzerine eklenmiştir; hiçbir eski açık işin yerine geçmez. Maddeler APK ve gerçek cihaz testleriyle doğrulanana kadar açık kalacaktır.

- [x] CH+/CH-, Page Up/Down, medya ileri/geri ve tam ekran TV modunda D-pad yukarı/aşağı ile kanal değiştirme kaynak koduna eklendi (commit 7d57177; sonraki kaynak commitleriyle korunuyor).
- [x] Sayı tuşları 0-9 ve NUMPAD 0-9 ile kanal numarası girme kaynak koduna eklendi. Örnek: 1 ardından 2, 1,2 saniyelik giriş aralığında 12. kanalı seçer. OK/Enter bekleyen sayıyı anında onaylar (commit b0831af).
- [ ] Sayısal seçimin kanal sırasıyla doğru eşleştiğini doğrula. Kullanıcıya görünen aktif liste, kategori filtresi, gizlenen kanallar ve özel sıralama dikkate alınmalı; ekrandaki 12 numara gerçekten ekrandaki 12. kanal olmalı.
- [ ] Kanal numarası + kanal adı içeren kısa OSD bilgi bandı ekle/doğrula.
- [ ] Rakam girişinde 1,2 saniyelik çok haneli giriş aralığını TV Box üzerinde test et.
- [ ] Rakam girişini kanal listesi/kategori/gizli kanal/özel kanal düzeniyle tutarlı hale getir.
- [ ] CH+/CH-, D-pad yukarı/aşağı, sayı tuşları ve OK/Enter davranışlarını birbirini bozmadan test et.
- [ ] Gerçek Android TV Box ve fiziksel kumandada tüm tuşları test et.
- [ ] Telefon ve tablette mevcut dokunmatik kanal seçimini bozmadığını doğrula.
- [ ] GitHub Actions ücretsiz kullanım hakkının yenilendiğini Billing ekranından doğrulamadan build denemesi yapma. Yenilenme doğrulanınca önce versionName uyuşmazlığını düzelt, sonra 1.8.37 / versionCode 61 APK ve tam kaynak ZIP üret.
- [ ] Derleme sonrası package, versionName, versionCode, APK boyutu ve SHA-256 değerini doğrula; artifact indirme bağlantılarını kaydet.
- [ ] APK fiziksel TV Box üzerinde test edilmeden bu bölümdeki kaynak kodu maddelerini tamamlanmış kabul etme.

Güncel kaynak hedefi: **1.8.38 / versionCode 62**. Sayısal kumanda ve kanal geçişi kaynak kodunda bulunuyor; derleme ve fiziksel cihaz doğrulaması henüz yapılmadı.

## Tam ekran kategori menüsü — TV Box kullanım deneyimi için ek gereksinimler (31.12.2026)
Bu bölüm, kullanıcının son açıklamasını netleştirir: mobilde tam ekran sırasında kategoriler arasında geçiş yapılabiliyor; Android TV Box'ta aynı kullanım deneyimi kumandayla da mümkün olmalıdır.

- [ ] TV Box tam ekran oynatıcıda kategori seçimi için kolay bulunur, her zaman erişilebilir bir sol kenar menü/tutamaç tasarla. Kullanıcı kategori değiştirmek için tam ekrandan çıkmak zorunda kalmamalı.
- [ ] Sol kenar menüsü açıldığında Haber, Ulusal, Çizgi Film, Belgesel ve mevcut tüm kategori gruplarını açık ve okunaklı biçimde göster.
- [ ] Kumandayla DPAD_LEFT/RIGHT üzerinden kategori şeridinde yatay gezinme, OK/Enter ile kategori seçme ve DPAD_DOWN ile kanal listesine geçme akışını tamamla.
- [x] Kaynak kodu: TV Box D-pad yatay kategori odağı eklendi; dokunmatik cihazlarda HorizontalScrollView yatay swipe akışı açık ve parent intercept engellendi. Gerçek cihaz doğrulaması bekliyor.
- [x] Kaynak kodu: kategori seçimi odak/selected vurgusuyla belirginleştirildi; kategori tıklaması mevcut applyOverlayCategory akışıyla kanal listesini günceller ve fullscreen durumunu korur. Gerçek cihaz doğrulaması bekliyor.
- [ ] Menü açma/kapama, kategori seçimi ve kanal seçimi için odak göstergesi büyük ekranda net, uzaktan okunabilir ve tutarlı olsun.
- [ ] Back tuşu önce açık kategori panelini kapatsın; panel kapalıysa mevcut oynatıcı/ekran geri davranışını korusun. Bu davranışı gerçek cihazda doğrula.
- [ ] Kategori paneli YouTube/WebView oynatma ekranı ve normal HLS/Media3 oynatma kontrolleriyle çakışmamalı.
- [ ] TV Box yatay ekran, farklı çözünürlük/overscan ve farklı D-pad kumanda modellerinde kullanılabilirliği doğrula.
- [ ] Telefon/tablet dokunmatik kaydırma ve mevcut tam ekran kategori geçişi bozulmamalı.
- [ ] Bu gereksinimlerin kaynak kodunda bulunması tek başına tamamlanma değildir; APK derlemesi ve fiziksel TV Box testi beklenir.

Mevcut kaynakta sol kenar paneli ve temel D-pad kategori odağı için önceki değişiklikler bulunuyor (e092f53, 27376b9, 5a6caa6, a764962). Yukarıdaki maddeler, bu tasarımın gerçek TV Box üzerinde kullanılabilir ve tamamlanmış hale getirilmesi için açık kabul kriterleridir.


## YouTube kapsam genişletmesi — Akit TV ve TVNET (31.12.2026)
- [x] Akit TV resmî YouTube kanalı canlı sayfası uygulama içi YouTube kaynak listesine eklendi (kanal ID: UCbaLyHJp6S9Lsj6oT9aJsQw).
- [x] TVNET resmî YouTube kanalı canlı sayfası uygulama içi YouTube kaynak listesine eklendi (kanal ID: UC8rh34IlJTN0lDZlTwzWzjg).
- [ ] Altı kanalın tamamında YouTube görüntü ve ses oynatımını gerçek Android telefon/TV Box üzerinde ayrı ayrı doğrula.
- [ ] Akit TV ve TVNET için YouTube açılışı, canlı yayın bulunması, WebView hata kayıtları ve siyah ekran davranışını kaydet.
- [ ] YouTube ana kaynağına geçişin mevcut HLS/Media3 kanallarını etkilemediğini doğrula.
Kaynak kodu commit: e6b335c93620922cdc5e2d790d902cfe6469896f. Bu yalnızca kaynak değişikliğidir; APK derlenmedi ve cihaz testi yapılmadı.


## Kanal iptali
- [x] Disney Channel kullanıcı kararıyla iptal edildi ve `channels-tr.m3u` listesinden kaldırıldı. Eski Disney Channel akış URL'si artık aktif kanal listesinde tutulmayacak.

## Yeni istekler / birleştirilmiş kayıt (tek giriş noktası)
Bu bölüm, kullanıcıdan gelen yeni ihtiyaçların tek birleştirilmiş backlog kaydı olarak tutulması içindir.
- Yeni talep geldiğinde önce mevcut görevlerde aynı/örtüşen kapsamı ara; varsa yeni madde açmak yerine o göreve birleştir.
- Bir talep birden fazla bileşeni etkiliyorsa tek ana görev altında alt kabul kriterleri olarak topla.
- Kodlandı, derlendi, APK'ya girdi ve gerçek cihazda doğrulandı durumlarını ayrı işaretle.
- Kullanıcı kararı, kanal kaldırma/ekleme, korunan yayınlar ve güvenlik kısıtları açıkça kaydedilsin.
- Tamamlanmayan işleri kapatma; devamlılık belgelerine yalnızca kısa durum özeti ekle.

### Bu oturumda doğrulanan son değişiklikler
- [x] Disney Channel ve M3U8 adresi channels-tr.m3u içinden kaldırıldı; başka Disney markalı kanallar otomatik olarak kaldırılmayacak.
- [ ] Bu değişikliği içeren APK üret ve kurulumda Disney Channel'ın görünmediğini doğrula.
- [ ] 1.8.37 / code61 için build öncesi versionName uyuşmazlığını düzelt; ancak GitHub Actions kotası yenilendiği Billing ekranından doğrulanmadan workflow tetikleme.

### Canlı Actions engeli
- En son APK run #292 / 52940757881: failure; job steps/logs null, artifact yok.
- #291 / 52940426272 ve #290 / 52934586190: failure; steps null, artifact yok.
- 1.8.37/code61 APK ve tam kaynak ZIP artifact'i yok.
- Kota yenilenmesi bu oturumda doğrulanamadı; yeni build başlatılmadı.

---

## KULLANICI İSTEKLERİ ANA KAYDI (2026-12-31)
Bu kayıt, kullanıcının bugüne kadar verdiği taleplerin sohbet geçmişi ile GitHub kaynak kodu/commit/dokümantasyon durumları karşılaştırılarak hazırlanmış sıralı ana listedir. **Bölüm ve madde sırası korunacaktır.** Yeni istekler ilgili mevcut maddeye eklenir; yinelenen ayrı görev açılmaz. Durumlar kaynak kodu, başarılı derleme ve gerçek cihaz doğrulamasını birbirinden ayırır.

Durum tanımları:
- **KAYNAKTA VAR:** İlgili kod veya yapılandırma GitHub dalında mevcut; APK ve cihaz doğrulaması anlamına gelmez.
- **KISMEN / İNCELEME:** Bazı parçalar var, kapsamın tamamı doğrulanmamış veya eksik.
- **AÇIK:** Yapılmamış, düzeltilmemiş ya da test edilmemiş.
- **KAYNAKTA TAMAM:** Kullanıcı kararı kaynak dosyaya işlenmiş; uygulama içi doğrulama ayrıca bekler.

### A. Kanal listesi ve yayın kaynakları
1. [KAYNAKTA VAR] Önceki sürümde bulunan 100'ün üzerindeki kanalın korunması; mevcut kanal havuzunun kaybolmaması.
2. [KAYNAKTA VAR] CNN Türk'ün eklenmesi.
3. [KISMEN / İNCELEME] Dini kanalların listede bulunması ve mevcut dini kanal kaynaklarının korunması.
4. [KISMEN / İNCELEME] Çalışmayan ve kullanılmayan bağlantıların temizlenmesi; yalnızca gerçekten kullanılmayan bağlantılar kaldırılmalı.
5. [KAYNAKTA VAR] TRT Belgesel'in mevcut yayın kaynaklarının korunması.
6. [KAYNAKTA VAR] TV100'ün mevcut yayın kaynaklarının korunması; 360p, 720p ve 1080p alternatifleri.
7. [KAYNAKTA VAR] Tele1'in kanal listelerine eklenmemesi.
8. [AÇIK / İNCELEME] Mümkün olan kanallara 360p ve 480p gibi düşük çözünürlüklü yayın alternatiflerinin eklenmesi; kaynak uydurulmaması.
9. [KISMEN / İNCELEME] Çalışan 1080p ve diğer alternatif kalite kaynaklarının korunması; kaynaklar sessizce ezilmemeli.
10. [KISMEN / İNCELEME] NOW ve Kudüs TV gibi mevcut yayın ve alternatiflerinin korunması; gerçek erişilebilirlik testi yapılmalı.
11. [KAYNAKTA TAMAM] Disney Channel ve ilgili M3U8 satırının kaldırılması. Diğer Disney markalı kanallar bu talep kapsamında otomatik kaldırılmayacak. Kaynak değişikliği commit'i: 4fbd5325464e9d41d497483a39dec531e39d6d44. APK/cihaz testi açık.

### B. YouTube canlı yayınları
1. [KAYNAKTA VAR / TEST AÇIK] CNN Türk için resmî YouTube canlı adresini kullanmak.
2. [KAYNAKTA VAR / TEST AÇIK] Sözcü TV için resmî YouTube canlı adresini kullanmak.
3. [KAYNAKTA VAR / TEST AÇIK] TLC için resmî YouTube canlı adresini kullanmak.
4. [KAYNAKTA VAR / TEST AÇIK] DMAX için resmî YouTube canlı adresini kullanmak.
5. [KAYNAKTA VAR / TEST AÇIK] Akit TV için resmî YouTube canlı adresini kullanmak.
6. [KAYNAKTA VAR / TEST AÇIK] TVNET için resmî YouTube canlı adresini kullanmak.
7. [KAYNAKTA VAR] Bu altı kanalın önceki çalışmayan kaynaklarını temizleyip YouTube'u birincil kaynak yapmak.
8. [KISMEN / TEST AÇIK] YouTube canlı yayınlarını harici tarayıcıya veya YouTube uygulamasına göndermeden uygulama içindeki WebView/video alanında açmak.
9. [AÇIK / TEST AÇIK] YouTube'un kendi kalite ve oynatma kontrollerinin kullanılabilir olmasını doğrulamak.
10. [AÇIK] TLC/DMAX ve diğer kanallarda ses duyulup görüntünün siyah kalması sorununu çözmek. Sebep henüz kanıtlanmadı; WebView video frame rendering/codec/compositing olasılıkları araştırılmalı.
11. [AÇIK] Altı kanalın tamamını Android telefonda ve Android TV Box'ta ayrı ayrı görüntü+ses testinden geçirmek.
12. [AÇIK / İNCELEME] Ana YouTube oynatma yolu dışındaki alternatif yayın hata/geri dönüş akışlarının harici ACTION_VIEW açılışı yapıp yapmadığını denetlemek. Harici yönlendirme, uygulama içi oynatma talebinin çözümü sayılmayacak.
13. [AÇIK / İNCELEME] Kaynak yorumlarında YouTube Data API/IFrame oynatıcı denirken gerçek kodun kanal /live WebView sayfası açması arasındaki dokümantasyon tutarsızlığını düzeltmek.

### C. Kanal yönetimi
1. [KAYNAKTA VAR / TEST AÇIK] Uygulama içinden kanalları sıralamak.
2. [KAYNAKTA VAR / TEST AÇIK] Kanalları aynı kategori içinde yukarı/aşağı taşımak.
3. [KAYNAKTA VAR / TEST AÇIK] Kullanıcı kanal sıralamasını kalıcı olarak saklamak.
4. [KAYNAKTA VAR / TEST AÇIK] Kanalları listeden kaldırmak/gizlemek.
5. [KAYNAKTA VAR / TEST AÇIK] Kaldırılan kanalların yenilemede geri gelmesini engellemek.
6. [KAYNAKTA VAR / TEST AÇIK] Tek kanal eklemek; HTTP/HTTPS adresini doğrulamak.
7. [KAYNAKTA VAR / TEST AÇIK] Kanal adı, kategori ve isteğe bağlı logo tanımlamak.
8. [KAYNAKTA VAR / TEST AÇIK] Uzak M3U/M3U8 adresinden kanal listesi indirmek.
9. [KAYNAKTA VAR / TEST AÇIK] İçe aktarmadan önce liste önizlemesi göstermek ve seçilen kanalları eklemek.
10. [KAYNAKTA VAR / TEST AÇIK] Aynı kanalın farklı URL'sini ana kaynağı ezmeden alternatif yayın olarak eklemek.
11. [KAYNAKTA VAR / TEST AÇIK] Aynı kanal ve aynı URL'nin yinelenen özel kayıt olarak eklenmesini engellemek.
12. [AÇIK / İNCELEME] Toplu M3U içe aktarmada gereksiz tekrarlanan UI yenileme/toast işlemlerini iyileştirmek.
13. [AÇIK / İNCELEME] URL sonunda sorgu parametresi bulunan .m3u8 adreslerinin liste/tek yayın olarak sınıflandırılmasını kontrol etmek.
14. [AÇIK / TEST AÇIK] Kanal yönetiminin telefon, tablet ve Android TV Box kumandasıyla kullanılabilirliğini doğrulamak.

### D. Tam ekran, kategoriler ve Android TV Box
1. [KAYNAKTA VAR / TEST AÇIK] Mobilde tam ekran oynatırken kategoriler arasında geçiş yapmak.
2. [KAYNAKTA VAR / TEST AÇIK] Aynı kategori geçişini Android TV Box'ta desteklemek.
3. [KAYNAKTA VAR / TEST AÇIK] Tam ekran oynatıcıda sol taraftan kolay açılabilen kategori paneli/tutamaç sunmak.
4. [KAYNAKTA VAR / TEST AÇIK] Haber, Ulusal, Çizgi Film, Belgesel ve diğer bütün mevcut kategorileri göstermek.
5. [KAYNAKTA VAR / TEST AÇIK] Kumandanın sol/sağ tuşlarıyla kategori şeridinde gezinmek.
6. [KAYNAKTA VAR / TEST AÇIK] OK/Enter ile kategori seçmek.
7. [KAYNAKTA VAR / TEST AÇIK] Aşağı tuşuyla kategori şeridinden kanal listesine geçmek.
8. [KAYNAKTA VAR / TEST AÇIK] Kategori seçildiğinde tam ekran oynatmayı kapatmamak.
9. [KAYNAKTA VAR / TEST AÇIK] Dokunmatik TV Box'ta sol kenardan kaydırma ile paneli açmak.
10. [KISMEN / TEST AÇIK] Panel açıkken Back tuşuyla önce paneli kapatmak; gerçek kumandada ve tüm odak durumlarında doğrulamak.
11. [KAYNAKTA VAR / TEST AÇIK] TV ekranında görünür ve anlaşılır odak/focus göstergesi sunmak.
12. [AÇIK / TEST AÇIK] Gerçek Android TV Box ve fiziksel kumanda üzerinde tam gezinme, odak ve Back sırası testleri.
13. [AÇIK / İNCELEME] Panel açıkken DPAD_UP/DOWN davranışının kategori seçimi ile kanal seçimini karıştırmadığını kontrol etmek.
14. [AÇIK / TEST AÇIK] Telefon ve tablet dokunmatik davranışlarının TV Box değişikliklerinden etkilenmediğini doğrulamak.
15. [YENİ İSTEK / AÇIK] Ana ekrandaki kategori kutucuklarını şu kesin sırada göster: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Bu altı kategori ilk sıralama grubudur; diğer mevcut kategoriler korunmalı ve bunların devamındaki yerleşim ayrıca düzenlenmelidir.
16. [YENİ İSTEK / AÇIK] Ana ekranın sağ üstündeki düz kırmızı daire butonunu, uluslararası standartta tanınan güç/açma-kapama simgesi (⏻) taşıyan anlaşılır bir butona dönüştür. Butonun görünümü ve gerçek açma-kapama davranışı birlikte tutarlı olmalı; yalnızca simgeyi değiştirmek yeterli değildir.
17. [KULLANICI SIRALAMASI / AÇIK] Ulusal kategorisindeki kanallar aşağıdaki kesin sırada gösterilecek:
   1. TRT 1
   2. TRT 2
   3. ATV
   4. Kanal.d
   5. Star tv
   6. Show TV
   7. Now TV
   8. Kanal 7
   9. Kanal 8
   10. Kanal 8.5
   11. Teve 2
   12. A2
   13. Show Türk
   14. Beyaz TV
   15. Euro D
   16. 4u TV
   17. Tyt Türk
   18. Sat 7 Türk
   Bu sıra yalnızca Ulusal kategorisine uygulanacak. Kullanıcının verdiği kanal adları kaynak katalogla eşleştirilirken ad varyantları kontrol edilecek; eşleşmeyen kanal varmış gibi eklenmeyecek ve diğer kategorilerin sırası değiştirilmeyecek.
18. [KULLANICI SIRALAMASI / AÇIK] Haber kategorisindeki kanallar aşağıdaki kesin sırada gösterilecek:
   1. TRT haber
   2. CNN Türk
   3. Haber Türk
   4. NTV
   5. Tv100
   6. Haber Global
   7. Ekol TV
   8. Koza TV
   9. Sözcü TV
   10. TGRT haber
   11. A haber
   12. 24 TV
   13. 360 TV
   14. Ekoturk
   15. Flash haber TV
   16. Finans Türk TV
   17. Bloomberg HT
   18. Türk haber TV
   19. GZT
   20. Bengütürk TV
   21. İlke TV
   22. CNBC-e
   23. TV Net
   24. A para
   25. Akit TV
   26. Haber 61 TV
   27. Olay Türk TV
   Bu sıra yalnızca Haber kategorisine uygulanacak. Kullanıcının verdiği kanal adları kaynak katalogla eşleştirilirken ad varyantları kontrol edilecek; eşleşmeyen kanal varmış gibi eklenmeyecek ve diğer kategorilerin sırası değiştirilmeyecek.

### E. TV kumandasıyla kanal değiştirme
1. [KAYNAKTA VAR / TEST AÇIK] CH+ ile sonraki kanala geçmek.
2. [KAYNAKTA VAR / TEST AÇIK] CH- ile önceki kanala geçmek.
3. [KAYNAKTA VAR / TEST AÇIK] Page Up/Page Down ile kanal değiştirmek.
4. [KAYNAKTA VAR / TEST AÇIK] Media Previous/Next ile kanal değiştirmek.
5. [KAYNAKTA VAR / TEST AÇIK] Tam ekranda D-pad yukarı/aşağı ile kanal değiştirmek.
6. [KAYNAKTA VAR / TEST AÇIK] Kumandadan sayısal kanal numarası girmek.
7. [KAYNAKTA VAR / TEST AÇIK] Çok haneli numara girişinde 1,2 saniyelik bekleme penceresi kullanmak.
8. [KAYNAKTA VAR / TEST AÇIK] OK/Enter ile bekleyen sayısal girişi onaylamak.
9. [AÇIK] Ekranda kanal numarası ve kanal adını gösteren OSD bilgisini eklemek/doğrulamak.
10. [AÇIK] Sayısal kanal seçimini ham channels indeksinden değil, kullanıcıya gösterilen etkin kanal sırasından yapmak; kategori filtresi, gizli kanallar, özel kanallar ve kullanıcı sıralamasıyla tutarlı hâle getirmek.
11. [AÇIK / TEST AÇIK] Gerçek fiziksel kumandada CH, Page, medya, sayı, OK ve D-pad tuşlarını test etmek.

### F. Telefon, tablet ve ekran düzeni
1. [KISMEN / TEST AÇIK] Telefonlarda portre ve yatay kullanımı desteklemek.
2. [AÇIK / TEST AÇIK] Tabletlerde portre ve yatay yerleşimleri ayrıca optimize etmek.
3. [KISMEN / TEST AÇIK] Android TV Box için geniş ekran ve kumanda odaklı arayüzü tamamlamak.
4. [KISMEN / TEST AÇIK] Tam ekranda gereksiz kontrolleri gizlemek ve gerekli kontrolleri kolay erişilebilir tutmak.
5. [KAYNAKTA VAR / TEST AÇIK] Tam ekrandan çıkmadan kanal ve kategori değiştirmek.
6. [KAYNAKTA VAR / TEST AÇIK] Alternatif yayınları aynı kanal altında gruplamak.
7. [KAYNAKTA VAR / TEST AÇIK] Aynı kanalın yinelenen isimli kayıtlarını birleştirmek/temizlemek.
8. [AÇIK / TEST AÇIK] TiviMate benzeri düzenli, anlaşılır ve kullanımı kolay canlı TV arayüzünü telefon, tablet ve TV Box'ta doğrulamak.
9. [AÇIK / TEST AÇIK] Farklı ekran oranları, çözünürlükler, overscan ve yatay/dikey yön değişimlerinde taşma/kırpılma kontrolü.

### G. Görüntü kalitesi ve oynatıcı
1. [KISMEN / TEST AÇIK] Kanalın desteklediği çözünürlük/kalite seçeneklerini sunmak.
2. [AÇIK / İNCELEME] Mümkün olan kanallara 360p ve 480p alternatiflerini eklemek; yalnız doğrulanmış kaynak kullanmak.
3. [KISMEN / TEST AÇIK] 720p, 1080p ve varsa 2160p kaynaklarını korumak.
4. [AÇIK / TEST AÇIK] Kullanıcının seçtiği kaliteyi kanal değişimlerinde korumak.
5. [AÇIK / TEST AÇIK] Uygulama yeniden açıldığında kalite tercihinin kalıcı olmasını sağlamak.
6. [KAYNAKTA VAR / TEST AÇIK] YouTube düzenlemeleri sırasında çalışan normal HLS kanallarını Media3 üzerinde korumak.
7. [AÇIK / TEST AÇIK] Video oynatma kontrollerinin, sesin, görüntünün ve kalite menüsünün desteklenen cihazlarda düzgün çalıştığını doğrulamak.
8. [AÇIK / İNCELEME] Alternatif yayınlar arasında geçiş ve başarısız kaynak sonrası geri dönüş davranışını test etmek.

### H. APK, kaynak kodu ve teslimat
1. [KAYNAKTA VAR / DERLEME AÇIK] Eksiksiz Android kaynak projesini korumak; yalnızca birkaç dosyadan oluşan eksik paket sunmamak.
2. [KAYNAKTA VAR / ARTIFACT AÇIK] Java kaynakları, M3U, görseller, AndroidManifest, Gradle ve gerekli proje dosyaları dâhil tam kaynak ZIP üretmek.
3. [KAYNAKTA VAR / TEST AÇIK] .github/workflows/independent-apk.yml konumunda eksiksiz APK build YAML'ını kullanmak.
4. [KAYNAKTA VAR / ARTIFACT AÇIK] Workflow'un APK ve tam kaynak ZIP artifact'lerini üretmesini sağlamak.
5. [AÇIK] APK package, versionName ve versionCode değerlerini doğrulamak.
6. [AÇIK] APK dosya boyutunu ve SHA-256 değerini hesaplayıp bildirmek.
7. [AÇIK] Yalnızca gerçekten oluşmuş ve erişilebilir APK ile kaynak ZIP için indirme bağlantısı sunmak.
8. [AÇIK] app/build.gradle içindeki versionName uyuşmazlığını düzeltmek: hedef 1.8.37, versionCode 61; workflow ile eşleşmeli.
9. [AÇIK / ENGEL] GitHub Actions ücretsiz dahil compute kotası yenilenmeden yeni build tetiklememek. Yenilenme Billing > Actions ekranından doğrulanmalı.
10. [AÇIK / ENGEL] Ücretli kullanım açmamak, ücretli plan/harcama başlatmamak ve depoyu public yapmamak.
11. [AÇIK] Kota yenilendiğinde önce sürüm uyuşmazlığını düzeltmek, ardından tek APK workflow çalıştırması başlatmak.
12. [AÇIK] Başarılı build sonrası job adımları, loglar ve artifact'leri incelemek; APK ve kaynak ZIP'i gerçekten doğrulamak.

### I. Güvenlik ve çalışma kuralları
1. [KURAL] GitHub deposu Private kalacak; kullanıcı izni olmadan public yapılmayacak.
2. [KURAL] Kullanıcı açıkça onaylamadan ücretli kullanım/harcama açılmayacak.
3. [KURAL] API anahtarı, parola, token ve diğer gizli bilgiler kaynak koda veya herkese açık loglara yazılmayacak.
4. [KURAL] Çalışan kanallar ve mevcut özellikler korunacak; kullanıcı kararı olmadan kaynaklar topluca silinmeyecek.
5. [KURAL] Kod değişiklikleri küçük, izlenebilir ve açıklayıcı commit'lerle kaydedilecek.
6. [KURAL] Her değişiklikten sonra uygun statik kontrol, derleme ve mümkün olan cihaz testi yapılacak.
7. [KURAL] Kodlandı, derlendi, APK'ya girdi ve gerçek cihazda doğrulandı durumları ayrı raporlanacak.
8. [KURAL] Test edilmemiş özellik tamamlandı olarak sunulmayacak.
9. [KURAL] Her oturum başında README.md, CHATGPT_CONTINUITY.md, NEXT_SESSION_HANDOFF.md, SESSION_LOG.md ve PROJECT_STATUS_AND_BACKUP_2026-12-31.md okunacak; aktif dal, HEAD, Actions ve artifact'ler canlı doğrulanacak.
10. [KURAL] Yeni kullanıcı istekleri bu ana kayıttaki ilgili maddeye birleştirilecek; yinelenen görev listeleri açılmayacak.
11. [KURAL] Kota yenilenmesi doğrulanana kadar tekrarlı Actions denemesi yapılmayacak.

### Devam için sabit başlangıç noktası
- Repo: ersindede04-cmyk/canli-tv-apk-recovery
- Branch: feature/tivimate-interface-redesign
- Son bu kayıt öncesi doğrulanmış HEAD: 1af9708edcbe9cef2c1c675210e30725fe210e44
- Paket: com.canlitv.independent
- Hedef: versionName 1.8.37 / versionCode 61
- Açık build engeli: Actions compute yenilenmesi doğrulanmadı; app/build.gradle versionName 1.8.36 olarak kalmış.
- Son APK run #292 (52940757881) başarısız; job steps/logs yok ve artifact yok. #291/#290 da başarısız.
- Sonraki işlem: önce GitHub Billing > Actions üzerinden compute yenilenmesini doğrula. Kota yenilenmemişse hiçbir build başlatma. Yenilenmişse versionName düzelt, tek workflow build al, APK ve kaynak ZIP'i doğrula.
- Bu kayıt, kullanıcı taleplerinin sıralı ana listesi olarak esas alınacaktır. Devam oturumlarında önce bu bölümü oku; talepleri yeniden kullanıcıya sordurma.



## 2026-12-31 — Umut TV ana ekran, kategori sırası ve Hakkında bölümü (yeni devam kaydı)

### Ana ekran kategori kutucukları
- [AÇIK / KODA UYGULANACAK] İlk altı kategori kutucuğu kesin olarak şu sırada gösterilecek: **Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor**.
- Diğer mevcut kategoriler silinmeyecek; bu altılıdan sonra mevcut kategori havuzunda kalacak.

### Sağ üst güç/çıkış düğmesi
- [KISMEN / GÖRSEL DÜZENLEME AÇIK] Mevcut MainActivity.java kaynak kodunda düğmenin metni zaten uluslararası güç simgesi **⏻**. Ancak arka plan hâlâ düz kırmızı daire. Kullanıcının talebi, bu alanın yalnızca kırmızı daire gibi görünmemesi; anlaşılır, standart güç simgeli, dengeli ve profesyonel bir düğme olarak tasarlanmasıdır.
- Mevcut çıkış onay davranışı korunmalı; simge/renk değişikliği gerçek işlevi bozmamalı.

### Ulusal kategori kanal sırası — kullanıcı tarafından kesinleştirildi
Aşağıdaki sıra yalnızca Ulusal kategorisine uygulanacak. Kaynak katalogdaki adlarla eşleştir; eşleşmeyen kanalı uydurarak ekleme.
1. TRT 1
2. TRT 2
3. ATV
4. Kanal.d
5. Star tv
6. Show TV
7. Now TV
8. Kanal 7
9. Kanal 8
10. Kanal 8.5
11. Teve 2
12. A2
13. Show Türk
14. Beyaz TV
15. Euro D
16. 4u TV
17. Tyt Türk
18. Sat 7 Türk

### Haber kategorisi kanal sırası — kullanıcı tarafından kesinleştirildi
Aşağıdaki sıra yalnızca Haber kategorisine uygulanacak. Kaynak katalogdaki adlarla eşleştir; eşleşmeyen kanalı uydurarak ekleme.
1. TRT haber
2. CNN Türk
3. Haber Türk
4. NTV
5. Tv100
6. Haber Global
7. Ekol TV
8. Koza TV
9. Sözcü TV
10. TGRT haber
11. A haber
12. 24 TV
13. 360 TV
14. Ekoturk
15. Flash haber TV
16. Finans Türk TV
17. Bloomberg HT
18. Türk haber TV
19. GZT
20. Bengütürk TV
21. İlke TV
22. CNBC-e
23. TV Net
24. A para
25. Akit TV
26. Haber 61 TV
27. Olay Türk TV

### Hakkında ekranı
- [AÇIK / KODA UYGULANACAK] Uygulama içinde erişilebilir bir **Hakkında** bölümü oluştur.
- [AÇIK] Uygulamanın sürüm numarasını gerçek Gradle/BuildConfig sürümünden dinamik göster; elle sabitlenmiş sürüm metni kullanma.
- [AÇIK] Telif satırını tam olarak **“Umut TV Tüm Hakları Saklıdır © 2027”** şeklinde göster.
- [AÇIK] Hakkında ekranı uygulamanın mevcut koyu tema ve marka tasarımıyla uyumlu, telefon/tablet/Android TV Box üzerinde okunabilir olmalı.
- [AÇIK / SÜRÜM UYUŞMAZLIĞI] Şu an app/build.gradle versionCode 61 ve versionName 1.8.36; APK workflow 1.8.37/code61 bekliyor. Hakkında ekranı eklenirken hedeflenen versionName 1.8.37 ile yapılandırma eşleştirilmeli. Build doğrulaması ayrı yapılmalı.

### Uygulama ve teslimat durumu
- Bu kayıt güncellemesinde Java kaynak kodu değiştirilmedi ve APK workflow'u tetiklenmedi.
- APK workflow'u independent-player/** değişikliklerinde push ile otomatik tetiklendiğinden, kaynak değişikliği öncesi GitHub Actions compute/runner uygunluğu doğrulanmalı. Kota yenilendiği doğrulanmadan kaynak dosyasına push ederek build denemesi başlatma.
- Bu maddeler kaynak koduna uygulanmış, derlenmiş veya cihazda test edilmiş olarak işaretlenmeyecek.


### D — Tam ekranda tablet ve Android TV Box kategori geçişi (kullanıcı deneyimi bildirimi, açık)
19. [KULLANICI TESTİ / AÇIK SORUN] Kullanıcı, Android TV Box ve tablette yaptığı denemelerde tam ekran oynatma sırasında kategoriler arasında kullanışlı geçiş seçeneği bulamadığını; bu geçişin yalnızca mobil sürümde kullanılabildiğini bildirdi. Kaynakta bir panel/drawer kodunun bulunması, gerçek kullanımda sorunun çözüldüğü anlamına gelmez.
20. [AÇIK / KODA UYGULANACAK] **Tablet:** Tam ekran video sırasında kolay fark edilen ve kolay açılan kategori menüsü/paneli sağlanmalı. Dokunmatik seçimle kategori değiştirilebilmeli; portre ve yatay yönlerde çalışmalı; kategori değiştirirken video alanı ve tam ekran deneyimi gereksiz yere kapanmamalı.
21. [AÇIK / İYİLEŞTİRME + GERÇEK CİHAZ TESTİ] **Android TV Box:** Tam ekran sırasında görünür/kolay keşfedilir sol kenar kontrolüyle kategori paneli açılabilmeli. Kumandanın D-pad sol/sağ tuşları kategoriler arasında gezmeli, OK seçmeli, kanal listesine geçiş anlaşılır olmalı; Back önce paneli kapatmalı; odak (focus) görünür ve kararlı olmalı; video tam ekranda kalmalı. Mevcut drawer/D-pad kodu, kullanıcının bildirdiği kullanılabilirlik sorunu giderilip cihazda doğrulanana kadar tamamlanmış sayılmayacak.
22. [REGRESYON TESTİ] Telefon sürümündeki mevcut kategori geçişi korunmalı; tablet ve TV Box iyileştirmeleri mobil davranışı bozmamalı.


### Kategori kapsamı ve çoklu kategori üyeliği — yeni kullanıcı kararı (2026-12-31)
23. [AÇIK / KODA UYGULANACAK] **Ekonomi kategorisini doldur:** Haber kategorisinde yer alan ekonomi odaklı kanalların Ekonomi kategorisinde de görünmesini sağla. Kullanıcının örnek verdiği kanallar: CNBC-e, Bloomberg HT ve Ekotürk (Eko Türk). Ekonomi kategorisinde eksik kalan ilgili kanalları da katalogdan doğrulayarak tamamla.
24. [KORUNACAK KURAL] Bu işlem kanalları Haber kategorisinden çıkarmak veya Haber listesindeki sıralamayı değiştirmek anlamına gelmez. CNBC-e, Bloomberg HT ve Ekotürk Haber kategorisindeki kesinleştirilmiş mevcut sıralarında kalmalı; aynı kanallar ayrıca Ekonomi kategorisinde de görünmeli.
25. [GENEL KATEGORİLEME KURALI] Bir kanal birden fazla kategoriye uygunsa, kullanıcı aksini istemedikçe tek kategoriye taşınıp diğerinden silinmemeli. Kategori üyeliği çoklu olabilmeli; kanalın yayın kaynağı/kimliği gereksiz kopyalanmamalı ve kategoriye özel sıralamalar birbirinden bağımsız korunmalı. Eksik kategoriler mevcut kanal kataloğu doğrulanarak doldurulmalı; hayalî kanal eklenmemeli.


### Ekonomi kategorisi — ek kanal kararı (2026-12-31)
- Ekonomi kategorisinde CNBC-e, Bloomberg HT, Ekotürk, Finans Türk ve A Para bulunmalı.
- Bu kanallar Haber kategorisindeki mevcut sıralarından çıkarılmayacak; ilgili kanallar hem Haber hem Ekonomi kategorisinde gösterilecek.
- Ekonomi kategorisi diğer ekonomi odaklı kanallarla da katalog kontrolü yapılarak tamamlanmalı. Mevcut Haber sıralaması değiştirilmeyecek.


## 2027-01-01 uygulanan kaynak güncellemeleri
- Ana ekran ilk altı kategori kullanıcının belirttiği sıraya alındı: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Favoriler bu altılıdan sonra gösterilir.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para mevcut Haber kategorilerinden çıkarılmadan Ekonomi kategorisinde de listelenecek şekilde çoklu kategori eşlemesi eklendi.
- Ana ekrana dinamik sürüm numarası gösteren Hakkında alanı ve Umut TV Tüm Hakları Saklıdır © 2027 telif satırı eklendi.
- app/build.gradle versionName 1.8.37 olarak düzeltildi; versionCode 61 korundu. APK derlemesi ve cihaz doğrulaması henüz yapılmadı.


## 2027-01-01 — Marka sloganı, ikon tasarımı ve YouTube uygulama içi akış
- Açılış ekranı sloganı kullanıcı kararıyla **“TÜRKİYE’NİN DİJİTAL EKRANI”** olarak güncellendi. Marka yazısı ve alt slogan mevcut açılış çiziminde birlikte gösteriliyor.
- Ana kategori kartlarının ikon plakaları metalik mavi/camgöbeği tonlarında, kenarlıklı ve yuvarlatılmış biçimde yenilendi. Hızlı kategori şeridindeki simgeli düğmelerin renk, kenarlık, odak ve derinlik görünümü modernleştirildi. Kategori yerleşimi ve gezinme yapısı korunmuştur.
- Launcher ikonunun eski renkli retro görünümü siyah zemin, krom TV kasası, mavi ekran, beyaz oynat simgesi ve camgöbeği yörünge çizgisiyle yenilendi.
- YouTube için HLS alternatifleri bulunamadığında açılan onay penceresindeki harici ACTION_VIEW yönlendirmesi kaldırıldı; artık mevcut uygulama içi WebView oynatım yolunu çağırıyor. WebView kullanıcı aracısı taklidi kaldırıldı; gömülü oynatıcı adresi standart youtube.com/embed biçimine alındı.
- ÖNEMLİ: YouTube siyah ekran/ses var sorunu çözülmüş kabul edilmedi. Altı kanal için gerçek cihaz testi ve resmi embed uygunluğu hâlâ gerekli. YouTube reklamları üzerinde engelleme garantisi yoktur.
- Kod commitleri: 930d051 (kategori ikonları ve uygulama içi fallback), 167abb7 (launcher ikon). Açılış sloganı ve Java derleme düzeltmeleri commit 152d0c8'de.
- APK run #297 (53064092099) önceki kaynak commit'i için son kontrolde in_progress idi. Yeni ikon commitleri sonrası oluşan workflow sonuçları ayrıca kontrol edilmeli; henüz güncel APK teslimatı veya cihaz doğrulaması yok.


## 2027-01-01 — Premium arayüz ve tam ekran kenar kontrolleri

### Kullanıcı talebi / korunacak tasarım
- Açılış ekranındaki krom-metal UMUT TV marka sunumu ve **“TÜRKİYE’NİN DİJİTAL EKRANI”** sloganı premium çizgide rafine edilecek.
- Tam ekranda sol kenardan açılan kanal panelinin mevcut saydamlığı, panel yapısı, kaydırma ile kanal seçme davranışı ve kenardan sürükleyerek açma hareketi korunacak.
- Sol kanal paneli tutamacı daha profesyonel kanal-listesi ikonu, cam/krom hissi veren kontrollü gradient, ince cyan kenarlık ve dokunma/odak geri bildirimi kazanacak.
- Sağ kenardaki ekran yönü düğmesi dikey/yatay ekranı anlatan anlaşılır simgelerle yenilenecek; mevcut yön değiştirme işlevi korunacak.
- Tam ekranda kanal temaları/kategorileri arasında üst yatay şeritle geçiş, mobildeki mevcut davranış korunarak tablet dokunmatiği ve TV Box D-pad/kumanda desteğiyle tamamlanacak. Bu gereksinim sol kanal çekmecesinden ayrı bir özelliktir.

### 2027-01-01 kaynakta uygulanan ilk görsel iyileştirme
- Splash sloganının yazı boyutu, ağırlığı, parlaklığı ve cyan alt çizgisi iyileştirildi; marka yerleşimi ve mevcut açılış süresi korunmuştur.
- Sol kenar kanal kontrolü hamburger karakterinden kanal-listesi simgesine dönüştürüldü; daha geniş/rahat dokunma yüzeyi, koyu mavi-cyan gradient, ince kenarlık, gölge ve basılı/odaklı durum stilleri eklendi.
- Sağ yön kontrolü yatay/dikey ekran simgeleriyle yenilendi; erişilebilir açıklaması ve kısa basma animasyonu eklendi.
- Kanal panelinin saydamlık değeri ve panel animasyonu değiştirilmedi; kenardan sürükleyerek açma eşiği ve mevcut kanal listesi kaydırma mantığı korundu.
- Kaynak commit: `a7819e34cffe14a990534ccedc0a550bb4bf26f3`.
- Durum: kaynak değişikliği yapıldı; APK derlemesi, gerçek cihaz görünümü ve TV Box kumanda/odak davranışı henüz doğrulanmadı.


## 2027-01-01 — Altı YouTube canlı kanalının uygulama içi oynatımı

### Kanallar ve resmî kanal kimlikleri
1. CNN Türk — `UCV6zcRug6Hqp1UX_FdyUeBg`
2. Sözcü TV — `UCOulx_rep5O4i9y6AyDqVvw`
3. TLC Türkiye — `UCFRlf6tcfcWl1R1yQvR1IrA`
4. DMAX Türkiye — `UCuEgo07zsZr_FTcNTETRS5Q`
5. Akit TV — `UCbaLyHJp6S9Lsj6oT9aJsQw`
6. TVNET — `UC8rh34IlJTN0lDZlTwzWzjg`

### Kod değişikliği
- Altı kanalın da mevcut `setYouTubeOnlyPrimary` yapılandırması korunarak YouTube kanal kimlikleri üzerinden doğrudan canlı embed URL'si oluşturuluyor: `youtube.com/embed/live_stream?channel=...`.
- Normal YouTube kanal ana sayfası/`/live` yönlendirmesine güvenme ihtiyacı kaldırıldı. Böylece ana sayfa/öneri arayüzü yerine YouTube'un resmî gömülü canlı oynatıcısı açılacak.
- Akit TV ve TVNET için `youtubeChannelId` içinde açık kimlik eşlemesi eklendi.
- Geri tuşu akışı korunuyor: YouTube WebView önce durdurulup kaldırılıyor; ardından mevcut oynatıcı/kanal arayüzü geri geliyor. Başka kanala geçerken eski WebView temizleniyor.
- YouTube için harici ACTION_VIEW yönlendirmesi eklenmedi.
- Resmî yayıncı sayfaları web araştırmasıyla kontrol edildi: CNN Türk doğrulanmış kanal; DMAX Türkiye doğrulanmış kanal; TVNET doğrulanmış kanal ve canlı yayın; TLC/DMAX resmî hesapları Warner Bros. Discovery yayıncı sayfasında listeleniyor; Akit TV kanalının doğrulanmış hesabı ve YouTube canlı yayın yaptığına ilişkin yayıncı haberi mevcut; Sözcü TV'nin resmî canlı yayın sayfası YouTube oynatıcı içeriyor.
- Not: Kanalın YouTube'da canlı yayında olması, o anda kesintisiz yayın bulunması veya her cihazda embed iznine sahip olması garanti değildir. Reklamlar YouTube tarafından gösterilebilir; engelleme vaadi yoktur.
- Kod commit: `42daaf7da6d423659f93039395cf2ad0a449e8c2`.
- Sürüm: `1.8.38`, versionCode `62`.
- Durum: kaynak güncellendi; gerçek cihazda altı kanalın görüntü/ses, geri tuşu ve ardışık kanal geçişi testleri henüz yapılmadı. Yeni APK derlemesi bekleniyor.


## 2027-01-01 — Güncel teknik durum ve doğrulama notu
- 1.8.39 / code63 APK build run #302'de Gradle assembleDebug adımı başarılıdır. İş, workflow'un metadata kontrolünde eski 1.8.37/code61 değerleri araması nedeniyle başarısız olmuştur.
- Workflow beklenen sürüm ve artifact adları 1.8.38/code62 olarak düzeltildi. Düzeltme commit: `4cca0e6ee9d85001a86ebf809d741048debe9fed`. Run #303 (`53066599794`) sonucu bekleniyor.
- YouTube siyah ekran/ses var sorunu açık. Mevcut WebView donanım hızlandırmalı; Media3 PlayerView WebView yüklenirken GONE yapılıyor. Video katmanı/SurfaceView sıralaması ve canlı yayın kimliğinin çözümü araştırılmadan rastgele rendering ayarı değiştirilmemeli.
- TLC ve DMAX ilk cihaz kabul testleridir. Görüntü ve sesin birlikte akması, Back temizliği ve ardışık kanal geçişi doğrulanmadan YouTube düzeltmesi tamamlandı sayılmayacak.


## 2027-01-01 — Altı kanalın HLS kaynaklarının kaldırılması
- Kullanıcı kararı: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET için HLS kaynakları kaldırılacak; bu altı kanal yalnızca uygulama içi YouTube kaynağıyla sunulacak.
- `channels-tr.m3u` içinden CNN Türk, Sözcü TV, TLC ve DMAX HLS kayıtları çıkarıldı.
- `MainActivity.java` içinden TVNET ve Akit TV HLS eklemeleri, DMAX/TLC doğrudan HLS kayıtları ve Güneş TV manifestinden gelen DMAX/TLC HLS kayıtları çıkarıldı.
- `setYouTubeOnlyPrimary` her altı kanalda eski kaynak/variant listesini temizleyerek YouTube URL'sini tek kaynak olarak atamaya devam ediyor. YouTube ID eşlemeleri ve uygulama içi WebView oynatma yolu korundu.
- Diğer kanalların HLS kaynaklarına dokunulmadı. Bu değişiklik henüz APK/cihaz testinden geçmedi; sonraki build'de altı kanalın kaynak listesinde HLS kalmadığı ve YouTube açılışı kontrol edilmeli.
- Kaynak commit'leri: `8c0f89a`, `ae78afb`.


## 2027-01-01 — Kullanıcının bildirdiği tamamlanmamış işler: zorunlu devam listesi

Bu bölüm, konuşulmuş fakat üründe henüz doğru uygulanmamış veya gerçek cihazda doğrulanmamış işleri tek yerde toplar. Kaynakta kısmi kod bulunması, işin tamamlandığı anlamına gelmez.

### A. Ulusal ve Haber kanal sıralaması — YÜKSEK ÖNCELİK / KAYNAKTA HATALI

**Ulusal kategorisinin kesin sırası:**
1. TRT 1
2. TRT 2
3. ATV
4. Kanal D
5. Star TV
6. Show TV
7. Now TV
8. Kanal 7
9. Kanal 8
10. Kanal 8.5
11. Teve 2
12. A2
13. Show Türk
14. Beyaz TV
15. Euro D
16. 4u TV
17. Tyt Türk
18. Sat 7 Türk

**Haber kategorisinin kesin sırası:**
1. TRT Haber
2. CNN Türk
3. Haber Türk
4. NTV
5. TV100
6. Haber Global
7. Ekol TV
8. Koza TV
9. Sözcü TV
10. TGRT Haber
11. A Haber
12. 24 TV
13. 360 TV
14. Ekotürk
15. Flash Haber TV
16. Finans Türk TV
17. Bloomberg HT
18. Türk Haber TV
19. GZT
20. Bengütürk TV
21. İlke TV
22. CNBC-e
23. TVNET
24. A Para
25. Akit TV
26. Haber 61 TV
27. Olay Türk TV

**Teknik bulgu:** MainActivity.java içindeki applyUserChannelPreferences() ilk görülen kategori gruplarını ve genel channel_order tercihini sıralıyor. Kategori filtresi daha sonra renderChannels() içinde uygulanıyor. Ulusal/Haber için bağımsız sabit sıra karşılaştırıcısı yok. Bu nedenle önceden kaydedilmiş genel sıra, kullanıcının kategoriye özel kesin sırasını bozabiliyor. Bu kök neden giderilmeli.

**Uygulama şartları:**
- Kategoriye özel sabit sıralama, kullanıcı genel sıralama tercihlerinden bağımsız çalışmalı.
- Kanal adları normalize edilerek varyantları eşleştirilmeli (ör. 360 / 360 TV, Now / NOW TV, Teve 2 / TV2, Türkçe karakterler ve yazım farkları).
- Bulunmayan kanal sessizce uydurulmamalı; eksik kanal katalogda yoksa raporlanmalı.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para Haber kategorisinde yukarıdaki sıralarında kalmalı ve ayrıca Ekonomi kategorisinde görünmeli.
- Kategori filtresi, favoriler, arama, gizlenen kanallar, kişisel kanallar ve manuel sıralama işlevleri regresyona uğramamalı.
- Uygulama yeniden başlatıldıktan sonra da iki kesin sıra korunmalı.
- Kod değişikliğinden sonra kaynak üzerinde otomatik sıra testi/denetimi yapılmalı; APK ve gerçek cihaz doğrulaması ayrıca kaydedilmeli.

### B. Premium krom-metal arayüz — YÜKSEK ÖNCELİK / HEDEF KARŞILANMADI

Kullanıcı mevcut görsel çalışmayı yetersiz buldu. Şu ana kadarki değişiklikler küçük ikon/renk rötuşlarıdır; kararlaştırılan bütünlüklü premium görünüm ortaya çıkmadı. Tamamlandı olarak işaretlenmeyecek.

İstenen tasarım dili:
- Gerçekçi krom/gümüş metal yüzeyler: belirgin metalik ton geçişleri, kenar parlamaları ve kontrollü yansımalar.
- Siyah/antrasit ana zemin; camgöbeği/mavi ışık vurguları ölçülü kullanılmalı.
- Katman, kabartma, kenar ışığı ve derinlik hissi; düz renkli kutularla yetinilmemeli.
- Açılış/splash, marka logosu, ana ekran, kategori kartları, kanal listesi, oynatıcı kontrolleri ve tam ekran paneli aynı tasarım sistemine ait görünmeli.
- Mevcut oynatma, panel saydamlığı, kaydırma, kanal değiştirme ve gezinme davranışları korunmalı.
- Telefon, tablet ve TV Box çözünürlüklerinde responsive görünüm; TV Box'ta belirgin D-pad odak/selected durumları.
- Önce gerçek mevcut ekran görüntüleri üzerinden ana ekran + oynatıcı için somut tasarım hedefi oluşturulmalı; sonra kaynakta uygulanmalı. Yalnız splash/logo iyileştirmesi tam arayüz yenilemesi sayılmaz.
- APK üzerinde gerçek ekran görüntüsü ve cihaz kontrolü olmadan görsel iş tamamlandı denmemeli.

### C. Tam ekran kategori şeridi: tablet ve TV Box — AÇIK
- Mobildeki gibi tam ekran oynatıcı üst kısmında yatay kategori şeridiyle kategoriler arasında geçiş sağlanmalı.
- Tablet: dokunmatik kaydırma ve dokunma; portre/yatay yön değişiminde doğru yerleşim.
- TV Box: D-pad ile yatay kategori gezinme, OK ile kategori seçme, sonra kanal listesine doğal geçiş; Back önce panel/şeridi kapatmalı ve oynatmayı korumalı.
- Mevcut tam ekran oynatıcı düzeni ve mobil davranış bozulmamalı.
- Daha önceki kaynak girişimleri kullanıcı tarafından yeterli bulunmadı; gerçek tablet ve TV Box testi olmadan tamamlanmış sayılmayacak.

### D. YouTube uygulama içi oynatım: siyah ekran / ses var görüntü yok — AÇIK
- Kapsam: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET.
- Bu altı kanalın HLS kaynakları Java ve M3U kaynaklarından kaldırıldı; YouTube-only kaynak kararı kaynakta uygulandı (MainActivity commitleri 8c0f89a ve ae78afb).
- Ancak YouTube WebView'de siyah/boş/donmuş görüntü ve ses sorunu çözülmüş değildir.
- Harici tarayıcı veya YouTube uygulamasına yönlendirme çözüm olarak kabul edilmeyecek; uygulama içi oynatım korunacak.
- YouTube canlı yayın ID çözümleme ve standart embed yolu, WebView/Media3 SurfaceView katman sırası, donanım hızlandırma, WebChromeClient tam ekran/video callback'leri, renderer/page hataları ve kanal değişiminde WebView temizliği kök neden olarak incelenmeli.
- YouTube reklamlarını engelleme veya her yayının embed iznine sahip olacağı garanti edilmemeli.
- İlk kabul testi TLC ve DMAX: hareketli görüntü + ses, Back ile çıkış, eski sesin durması, başka kanala geçiş ve tekrar dönüş.
- Altı kanalın tamamı fiziksel Android cihazda ayrı ayrı test edilmeli. Build başarısı veya ses gelmesi tek başına görüntü başarısı değildir.

### E. Altı kanal HLS kaldırma değişikliğinin build doğrulaması — BEKLEMEDE
- CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET HLS kaynaklarının kaldırılması kaynakta yapıldı.
- Başka kanalların HLS kaynakları değiştirilmedi.
- En kapsamlı ilgili build run #306 / ID 53067122680 (commit ae78afb) ve stream audit #182 / ID 53067122716 durumları kontrol edilmeli. Run #305 yalnız Java değişikliğini içerir.
- Build/audit sonucu, artifact ve kaynak taraması doğrulanmadan bu değişiklik APK'ya girdi denmemeli.
- Daha önce #304'te üretilen APK, altı kanalın HLS kaldırma değişikliklerini içermez; güncel APK diye sunulmamalı.
- Gereksiz yeni/parallel build tetiklenmemeli. Önce mevcut run'lar, Actions kotası ve ücretsiz kullanım durumu kontrol edilmeli. Ücretli kullanım, ödeme veya repo görünürlüğü değişikliği yapılmamalı.

### F. Kanal listesi ve yönetim regresyonları — AÇIK / TEST GEREKİYOR
- Kanal sıralama, gizleme, favoriler, kişisel kanal ekleme, M3U/M3U8 içe aktarma ve alternatif yayın ekleme davranışları korunmalı.
- Kategori sırası ile kanal sırası birbirine karıştırılmamalı; bir kanala çoklu kategori üyeliği verilebilmeli.
- .m3u8 URL son eki/sorgu parametresi ayrıştırma sorunu ve toplu içe aktarma sonrası liste yenileme/bildirim sorunu ayrıca test edilmeli.
- Kanal limitleri ve ağ zaman aşımı korumaları (2 MB / 1000 kanal, 12 sn bağlantı, 20 sn okuma) korunmalı.
- Yayın kaynağı değişikliği, kullanıcı onayı olmadan başka kanallara yayılmamalı.

### G. Tablet / TV Box / telefon uyumluluğu — AÇIK / FİZİKSEL TEST GEREKİYOR
- Portre/yatay düzen geçişi, tablet yerleşimi, TV Box D-pad odak sırası ve seçili durumları doğrulanmalı.
- TV kumandası Back, OK, yön tuşları, CH+/CH- ve sayı tuşları ile OSD davranışları mevcut gereksinimlere göre test edilmeli.
- Tam ekran kategori şeridi, sol kanal çekmecesi ve sağ yön kontrolü farklı ekran boyutlarında test edilmeli.
- Telefon davranışında gerileme olmamalı.

### H. APK ve teslimat disiplini — HER OTURUMDA ZORUNLU
- Kaynak branch/HEAD ve GitHub Actions durumunu canlı doğrula.
- Tek seferde tek gerekli APK build'i; paralel/tekrarlı build yok.
- APK ve tam kaynak ZIP artifact'leri oluşmalı; package com.canlitv.independent, versionName/versionCode, boyut ve SHA-256 doğrulanmalı.
- APK build başarısı fiziksel cihaz testinin yerine geçmez.
- Kullanıcıya yalnızca erişilebilir ve doğrulanmış indirme bağlantısı verilmeli. Private GitHub artifact URL'sinin oturum açmadan 401 dönebileceği dikkate alınmalı.
- Depo Private kalmalı; ücretli Actions kullanımı/ödeme/abonelik açılmamalı.

### Öncelik sırası
1. Ulusal ve Haber kesin kanal sıralamasını kaynakta düzelt ve otomatik denetle.
2. Mevcut Actions #305/#306 ve audit #181/#182 sonuçlarını/artifact'lerini kontrol et; altı kanal HLS kaldırma değişikliğini doğrula.
3. Premium krom-metal arayüz için somut ana ekran + oynatıcı tasarımını oluştur ve uygula.
4. Tablet/TV Box tam ekran kategori şeridini tamamla.
5. YouTube siyah ekran sorununu kök neden odaklı çöz ve altı kanalda fiziksel cihaz testi yap.
6. Kanal yönetimi, tablet/TV Box ve telefon regresyon testlerini tamamla.
7. Yalnızca gerekli değişikliklerden sonra tek APK + tam kaynak ZIP üret ve teslimat doğrula.

Bu bölümdeki hiçbir iş, yalnızca bu belgeye yazıldığı için tamamlanmış sayılmaz.


## 2027-01-01 — Ulusal/Haber kategori sıralaması kaynak düzeltmesi
- [x] `MainActivity.java` içinde Ulusal ve Haber için PROJECT_TODO kesin listeleri ayrı sabit sıralama dizileri olarak eklendi.
- [x] `renderChannels()` seçilen Ulusal/Haber kategorisinde kanal dizinlerini sabit sıraya göre gösteriyor; global `channel_order` bu iki kategori sırasını ezemiyor.
- [x] Kanal adı normalizasyonuna Kanal 8/8.5, Teve 2, NOW, Bengü Türk, Haber Türk ve ilgili varyant eşlemeleri eklendi.
- [x] Katalogda eksik kanal varsa `UmutTV-OrderAudit` etiketiyle Android loguna raporlayan çalışma zamanı denetimi eklendi.
- Commit: `57d531acd2dc3d914d60bec4ae5099deaedc0a89`.
- [ ] Kaynak otomatik sıra denetimi CI/derleme üzerinde çalıştırılmalı; eksik kanal raporu gerçek katalogla okunmalı.
- [ ] Build ve fiziksel cihazda Ulusal/Haber, favori, arama, gizleme, manuel sıralama ve yeniden başlatma regresyonları doğrulanmalı.
- Not: Bu commit yalnız kaynak kodu değişikliğidir; APK yeniden üretilmedi ve cihaz testi yapılmadı.


## 2027-01-01 — TV Box kumanda ve tablet tam ekran kategori gezinmesi kaynak iyileştirmesi
- [x] Kategori şeridi Activity alanına alındı; D-pad gezinme ve yatay kaydırma için doğrudan erişilebilir.
- [x] Tam ekran kategori paneli açıldığında kategori odağı ilk chip'e taşınıyor.
- [x] TV kumandasında DPAD_LEFT/RIGHT ile kategori chip'leri arasında kontrollü yatay odak geçişi ve otomatik yatay kaydırma eklendi.
- [x] OK/Enter mevcut chip click akışıyla kategori seçiyor; kanal listesi yenileniyor ve tam ekran oynatma korunuyor.
- [x] DPAD_DOWN kategori şeridinden ilk kanal satırına; DPAD_UP kategori şeridinden kategori başlığına ve ilk kanal satırından kategori başlığına geçiyor.
- [x] Tablet/dokunmatik TV Box için native yatay swipe korunup parent touch interception engellendi.
- [ ] Gerçek Android TV Box kumandası ve tablet üzerinde fiziksel cihaz testi.



## 2027-01-01 — Oynatıcı kontrol çakışmaları ve YouTube hata teşhisi
- [x] EKRAN/REHBER kontrol yerleşimi artık cihazın toplam genişliğine sabitlenmiyor; gerçek videoFrame genişliği ölçülerek aynı satıra sığıyorsa yan yana, sığmıyorsa ikinci satıra alınıyor.
- [x] Kanal değişim logo/ad OSD'sinin metin genişliği video alanına göre sınırlandı; alt kontrol görünürken OSD için dinamik alt boşluk ayrıldı.
- [x] YouTube WebView ana çerçeve HTTP hataları ve SSL hataları için ayrı log/status teşhisi eklendi. SSL hatasında bağlantı güvenli şekilde iptal edilir.
- Kaynak commit: `bfdc62f0ba44470346fce0fa41a5b24b5ba60e60`.
- [ ] Bu yerleşim değişikliği telefon/tablet/TV Box ekranlarında APK ve fiziksel cihaz üzerinde doğrulanmalı.
- [ ] YouTube siyah ekran sorunu çözülmüş değildir. Altı kanalın görüntü/ses oynatımı hâlâ cihazda ayrı ayrı doğrulanmalı; yeni HTTP/SSL loglarıyla kök neden kaydedilmeli.
- [ ] Yeni APK build başlatılmadı; önceki stream audit çalışması sürerken Actions kotası/build durumu korunmalı.


## 2027-01-01 — Logo yükleme ve simge tabanlı kontrol iyileştirmesi
- [x] Tam ekran kontrolündeki geniş kırmızı metin butonu küçük, koyu/yarı saydam simge kontrolüne dönüştürüldü; tam ekran durumuna göre simge ve erişilebilir açıklama değişiyor.
- [x] Üst çubuk ve ana ekrandaki çıkış kontrollerinin kırmızı dolu görünümü koyu premium yüzey + ince turkuaz kenar + kırmızı güç simgesi olarak sadeleştirildi.
- [x] Kanal logosu yüklemesinde geçici ağ/HTTP hatalarına karşı üç denemeli yeniden yükleme eklendi; başarılı logolar önbellekte tutuluyor.
- [ ] 100 kanalın logo URL'leri tek tek HTTP ve görsel içeriği açısından doğrulanmalı; M3U'da 100/100 kanalın tvg-logo alanı var olması, URL'lerin çalıştığını veya doğru logo olduğunu kanıtlamaz.
- [ ] Yeni APK telefonda ve TV Box'ta test edilmeli; logoların tamamının yüklenmesi, tam ekran simgesinin davranışı ve güç simgesinin çıkış onayı kontrol edilmeli.
- Kaynak commit: 79a2cd4 (build doğrulaması bekleniyor).


## 2027-01-01 — YouTube tam ekran katman düzeltmesi
- [x] Uygulama içi YouTube oynatımı aktifken kanal kenar tutamacı, EKRAN/REHBER, çözünürlük ve kanal paneli katmanlarını gizle.
- [x] YouTube video WebView'ini videoFrame'in tam ölçüsüne yerleştir; dokunulduğunda kısa süreli tam ekran çıkış simgesini göster.
- [ ] Android telefon, tablet ve Android TV Box üzerinde yatay/dikey ölçeklendirme ve kumanda geri tuşu testi.
- [ ] YouTube tam ekrandan çıkış ve normal HLS kanalına dönüşte katman/oynatıcı yaşam döngüsü testi.


## 2027-01-01 — Ulusal/Haber kategori üyeliği düzeltmesi (kısmi)
- [x] `belongsToCategory()` artık Ulusal/Haber için M3U `group-title` alanına tek başına güvenmiyor; kesin kanal listesinde bulunan kanalı ilgili kategoriye alıyor. Böylece NTV, Habertürk, Bengü Türk, GZT ve TYT Türk gibi yanlışlıkla Genel grubuna konmuş kanallar kategori görünümünden düşmüyor.
- [x] Ulusal/Haber kategori görünümünde kanalın hatalı kaynak grup adı yerine seçilen kategori başlığı kullanılıyor.
- Kaynak commit: `31a166bb367829bf9b0742afe389112bde69c520`.
- [ ] Yerleşik M3U kataloğunda kesin listeden bulunmayan kanallar ayrı raporlanmalı ve yalnızca doğrulanmış kaynakları bulunursa eklenmeli. Yerleşik M3U tek başına 9 Ulusal ve 6 Haber kanalını içermese de, uygulama çalışma anında `addUmayPublicChannels()` ve `setYouTubeOnlyPrimary()` ile bu kanalları ekliyor. Birleşik katalog statik kontrolünde Ulusal 18/18, Haber 27/27 bulundu; eksik kanal yok. Ağ/yayın erişilebilirliği ayrı test konusudur.
- [ ] Sıralama otomatik testi, build ve cihaz regresyonları açık. Mevcut çalışan build `31a166b` commit'ini içermiyor.


## 2027-01-01 — Ulusal/Haber tam katalog doğrulaması düzeltmesi
- Önceki M3U-only sayımı yanıltıcıydı: 100 kayıtlı yerleşik M3U, çalışma anında `addUmayPublicChannels()` ve `setYouTubeOnlyPrimary()` ile 43 dinamik kanal eklemesiyle genişletiliyor.
- Kaynak kodundaki Java normalizasyon/alias kuralları uygulanarak yapılan statik birleşik katalog testi: Ulusal 18/18 bulundu; Haber 27/27 bulundu; eksik kanal 0.
- Bu test kaynak tanımlarını simüle eder; gerçek ağ URL'sinin erişilebilirliğini veya yayın oynatımını kanıtlamaz.
- Ulusal/Haber kategori üyeliği düzeltmesi commit `31a166bb367829bf9b0742afe389112bde69c520` ile eklendi. Sonraki doğrulama: derleme, runtime `UmutTV-OrderAudit` logu ve kategori/favori/arama/gizleme regresyonu.


## 2027-01-01 — Premium krom-metal arayüz fazı 1
- [x] Ortak metalik yüzey yardımcı fonksiyonu eklendi: gümüş/çelik ton geçişi, koyu lacivert alt yüzey, ince metal kenar ve odakta turkuaz ışık vurgusu.
- [x] Oynatıcı üst çubuğu, liste giriş paneli, kategori başlığı, kanal paneli başlığı ve hızlı kontrol düğmeleri ortak yüzey diline geçirildi.
- [x] Ana ekran marka paneli, kategori kartları, kategori simge plakaları, odak durumu, yenile ve kanal yönetimi düğmeleri güncellendi.
- Kaynak commit: `71420797e892c36a830158845baa7c119096d7ab`.
- [ ] Ana ekran/oynatıcı gerçek ekran görüntüsü karşılaştırması, küçük ekran taşma testi ve tablet/TV Box odak görünümü.
- [ ] Kanal satırları, seçili kanal çerçevesi, oynatıcı alt kontrolleri ve tam ekran OSD'yi aynı krom-metal tasarım sistemine dahil et. Mevcut faz yalnız ilk tutarlı yüzey grubudur; premium arayüz tamamlanmadı.


## 2027-01-01 — Premium krom-metal arayüz fazı 2
- [x] Çözünürlük ve tam ekran kontrolleri ortak metalik yüzey sistemine geçirildi.
- [x] Şimdi yayında şeridi ve kanal değişim OSD kartı metalik yüzeyle birleştirildi.
- [x] Kanal satırları dört tonlu çelik/lacivert geçişe, seçili satırlar turkuaz-metal kenar vurgusuna geçirildi; logo plakaları da aynı yüzey dilini kullanıyor.
- Kaynak commit: `8184b6306b81f04656cdd00df04d8e27a5810705`.
- [ ] Ana ekranın tablet/TV Box geniş görünümünde kart ölçüleri, satır boşlukları ve kontrast gözle kontrol edilmeli.
- [ ] Oynatıcı katmanları ve tam ekran OSD'si gerçek cihazda doğrulanmalı; premium tasarım tamamlandı işareti için ekran görüntüsü incelemesi gerekiyor.


## 2027-01-01 — Aşama durum güncellemesi
- **1 / Ulusal-Haber sıralaması:** Kaynak üyelik düzeltmesi `31a166b`; runtime katalog simülasyonu Ulusal 18/18, Haber 27/27. Derleme ve cihaz regresyonu bekliyor.
- **2 / YouTube-only altı kanal:** `applyPreferredDirectSources()` altı kanal için `setYouTubeOnlyPrimary()` çağırıyor; bu metot URL'yi YouTube adresiyle değiştirip `variants.clear()` yapıyor. Kaynak denetimi tamam. Build run `53077236104` başarılı ama HEAD `1b2ae5e` üzerinde; `31a166b` ve sonraki UI değişikliklerini içermiyor. Stream audit `53077236111` hâlâ çalışıyor.
- **3 / Premium UI:** Faz 1 ve 2 kaynakta uygulandı; commitler `7142079`, `8184b63`. Gerçek ekran görüntüsü/cihaz doğrulaması bekliyor.
- **4 / Tablet-TV Box kategori şeridi:** Yatay scroll, chip odak geçişi, D-pad LEFT/RIGHT/UP/DOWN/OK ve kanal listesine geçiş kodu mevcut. Tam ekran panelinde kategori şeridi akordiyon olarak açılıyor. Fiziksel tablet/TV Box testleri açık.
- **5 / YouTube video:** Kullanıcının 2027-01-01 gönderdiği ekran görüntülerinde DMAX ve TLC yayınlarının görüntüsü uygulama içinde görünür durumda. Bu iki kanal için görüntü başlangıcı olumlu kanıt; ses sürekliliği, uzun süreli oynatma ve kalan dört kanal henüz ayrı ayrı doğrulanmadı.


## 2027-01-01 — Tam ekran üst kategori şeridi fazı 1
- [x] Tam ekrana girildiğinde yatay kategori şeridi artık kanal çekmecesinin içinden ayrılıp video alanının üst kısmına taşınıyor.
- [x] Kategori şeridi telefon/tablet dokunmatik kaydırmasını ve TV Box D-pad odak/OK seçimini aynı HorizontalScrollView üzerinden kullanıyor.
- [x] YouTube oynatımında uygulama kategori şeridi gizli kalıyor; YouTube içeriğinin üstüne uygulama menüsü bindirilmiyor.
- [x] Tam ekrandan çıkarken kategori şeridi tekrar kanal paneline yerleştiriliyor; rehber kontrolü şeritle çakışmayacak şekilde aşağı taşınıyor.
- [x] Şerit ve kategori odakları krom-metal görünüme geçirildi; yinelenen Belgesel ana ekran kartı kaldırıldı.
- Kaynak commitler: `dbc7f83`, `dd06f71`, `8c382f7`, `a0ae127`.
- [ ] Fiziksel tablet ve Android TV Box üzerinde kategori şeridinin D-pad, dokunmatik kaydırma, OK, Back ve tam ekran geçiş testleri.


## 2027-01-01 — Logo incelemesi ve dinamik kanal eşleştirmeleri
- [x] Kök nedenlerden biri bulundu: M3U dışından çalışma anında eklenen kanallar `new Channel(..., "")` ile boş logo alıyordu; 100/100 M3U logo alanı bulunması runtime'da tüm kanalların logolu olduğu anlamına gelmiyordu.
- [x] `channelLogoForName()` eşleştirme haritası eklendi; Ulusal/Haber listesinde dinamik eklenen TRT 1/2, NOW, Kanal 7, TV8/8.5, Teve2, A2, Show Türk, CNN Türk, Sözcü TV, TVNET, Akit TV, Haber61 TV ve Olay Türk TV için logo adresi atanıyor.
- Kaynak commit: `99155692f3d9bbdffc1556f896a50800e939d666`.
- [x] `.github/scripts/audit-logos.mjs` oluşturuldu; M3U + Java dinamik kanal kataloğunu birleştirip logo eksiklerini ve URL HTTP/MIME/görsel baytlarını raporlayacak.
- Audit script commit: `c27acc7f06269cf2c6f0971d2ef5db097f4a494f`.
- [ ] DMAX/TLC logo eşleştirmelerini de ekle; ardından audit scriptini `stream-audit.yml` içine bağla ve mevcut audit run'ları bitince bir kez çalıştır.
- [ ] URL erişimi ve kanal/logo görsel eşleşmesi doğrulanmalı. HTTP 200 tek başına doğru logo demek değildir.


## 2027-01-01 — Açılış / karşılama ekranı tasarım düzeltmesi
- [x] Uygulama ilk açıldığında görünen UMUT TV karşılama ekranı yeniden tasarlandı: TV/play simgesi ve UMUT TV wordmark ayrı dikey alanlara alındı.
- [x] Logo ve uygulama adı için ayrı yerleşim alanı, boşluk ve merkez hizası; kısa kenara göre responsive ölçek eklendi. Gerçek cihaz testi ayrıca açık.
- [x] Açılış ekranı sade premium koyu/metal görünümle yenilendi; 1,7 saniyelik açılış ve mevcut başlatma akışı korundu.
- [ ] Uygulama simgesi, splash/launch ekranı ve ilk açılan ana ekranın marka öğeleri gerçek cihaz ekran görüntüsüyle doğrulanacak.


## 2027-01-01 — Splash / logo ayrıştırma ve otomatik logo denetimi
- [x] Açılış ekranındaki özel `SplashView` marka kompozisyonu yeniden düzenlendi: TV/play simgesi ve UMUT TV wordmark ayrı dikey alanlara alındı; ölçüler ekranın kısa kenarına göre ölçekleniyor.
- [x] Logo adı ve slogan için aralıklar ayrıldı; yatay TV Box/tablet görünümünde taşma/çakışmayı azaltan responsive ölçü sistemi eklendi.
- [x] Stream audit workflow'una logo URL + MIME + image-byte denetimi eklendi; raporlar aynı artifact altında JSON/CSV/Markdown olarak saklanacak.
- Kaynak/workflow commit: beklenen.
- [ ] Workflow sonucu ve logo raporu incelenmeli; URL doğrulaması doğru logo görseli olduğunu tek başına kanıtlamaz.
- [ ] Gerçek telefon/tablet/Android TV Box ekran görüntüsüyle açılış tasarımı doğrulanmalı.


## 2027-01-01 — DMAX / TLC logo tamamlaması
- [x] YouTube-only olarak eklenen DMAX ve TLC kanallarına da kanal logosu eşleştirmesi eklendi (tv-logo/tv-logos Türkiye varlıkları).
- [ ] Logo audit raporunda bu iki URL'nin HTTP/MIME/görsel baytlarını doğrula; doğru kanal görselini gözle kontrol et.


## 2027-01-01 — YouTube overlay and final release candidate
- [x] YouTube WebView page navigation completes, native UMUT TV chrome is re-hidden to prevent EKRAN/side controls overlapping the picture.
- [x] YouTube fullscreen now requests sensor-landscape orientation when the user enters fullscreen; video remains aspect-ratio correct (no forced crop/stretch).
- [x] Release candidate version bumped to 1.8.39 / versionCode 63 for this final UI and logo pass.
- [ ] Final APK workflow must pass package/version check; verify SHA-256 and artifact download.
- [ ] Physical phone/tablet/TV Box tests still require user hardware and cannot be certified by CI.


## 2027-01-01 — Ek dinamik logo eşleştirmeleri
- [x] TRT Spor, TRT Spor Yıldız, TJK TV/2, Minika GO, TRT EBA Lise, BRTV, Kanal 15/26/58/Fırat/V, Kent Türk, Mavi Karadeniz, Mercan TV ve TRT Arabi için katalog eşleştirmeleri eklendi.
- [ ] Logo denetim raporunda kalan eksikler ve URL hataları incelenmeli; yerel kanal logolarında doğru marka eşleşmesi görsel olarak doğrulanmalı.


## 2027-01-01 — Ek doğrulanmış logo kaynakları
- [x] TJK TV/TJK TV 2 eşleştirmeleri audit aracının da okuyabileceği ayrı switch case satırlarına ayrıldı.
- [x] TRT Diyanet Çocuk, Hunat TV, Kay TV ve Sun RTV için bulunan açık logo kaynakları eklendi.
- [ ] Kalan Deniz Postası TV, ERTV, Ton TV ve TV41 için yanlış marka kullanmamak adına logo kaynağı doğrulanana kadar harfli fallback korunuyor.


## 2027-01-01 — Ton TV logo
- [x] Ton TV için eşleşen açık logo dosyası bulundu ve dinamik logo haritasına eklendi. Kay TV ve Sun RTV de açık kanal-logo deposundaki eşleşen görsellerle güncellendi.
- [ ] Son audit raporunda ERTV, Deniz Postası TV ve TV41 için doğrulanmış logo adresi bulunamazsa harfli fallback korunacak.


## 2027-01-01 — Logo denetimi sonrası URL iyileştirmesi
- [x] Denetimde erişim/HTTP hatası veren dinamik logoların çoğu, tv-logo/tv-logos Türkiye kataloğundaki mevcut dosyalara veya M3U kaynaklarında bulunan görsel URL'lerine taşındı: TRT 1/2, NOW, Kanal 7, TV8/8.5, Teve2, A2, Show Türk, CNN Türk, Sözcü TV, TVNET, Akit TV, DMAX ve TLC.
- [ ] Yeni logo audit raporunda bu adresleri yeniden kontrol et; 429/403/400 gibi sunucu kısıtlarını ölü dosya olarak yorumlama, doğru logo görselini de gözle kontrol et.


## 2027-01-01 — Son üç dinamik logo eşleştirmesi
- [x] Deniz Postası TV, ERTV ve TV 41 için kanalla eşleşen logo dosyaları bulundu ve haritaya eklendi. Böylece runtime statik katalog kontrolünde 141/141 kanala logo atanması bekleniyor.
- [ ] Logo URL denetimi bu üç yeni adresi doğrulamalı; doğru marka görseli son kontrolü yapılmalı.


## 2027-01-01 — Kullanıcı ekran görüntüsü geri bildirimi: YouTube ölçek ve kategori paneli
- [x] Hızlı kanal çekmecesi açıldığında kategori şeridinin otomatik genişlemesi kaldırıldı; kategori başlığı üzerinden isteğe bağlı açılır. TV Box/tablet fiziksel doğrulaması bekliyor.
- [ ] Gizli kategori panelinin TV Box D-pad/OK gezinmesini ve tablet yatay dokunma-kaydırma davranışını koru; telefon düzeninde regresyon oluşturma (cihaz testi bekliyor).
- [ ] Kullanıcının TLC ve DMAX ekran görüntülerinde uygulama kenar ikonlarının gizlenmesi olumlu; ancak YouTube oynatıcı görüntüsü ekran alanına tam oturmuyor ve YouTube başlık/kontrol katmanı görünüyor. WebChromeClient tam ekran custom-view yaşam döngüsünü, WebView ölçülerini, viewport ve orientation geçişini incele. Görüntüyü esnetme/kırpma yerine doğru aspect ratio ile ölçekle.
- [ ] YouTube tam ekran aç/kapat, Back, yeniden kanal seçimi ve HLS'e dönüş durumlarını telefon/tablet/TV Box ekran oranlarında doğrula. WebChromeClient custom-view tam ekran yaşam döngüsü eklendi; fiziksel doğrulama bekliyor. TLC/DMAX görüntüsü tek başına ölçek ve ses sürekliliğini kanıtlamaz.
- [x] Ana ekran ve oynatıcı çıkış düğmelerindeki font bağımlı Unicode güç karakteri, Canvas ile çizilen fonttan bağımsız güç simgesiyle değiştirildi; tıklama ve onay korundu.
- [ ] Kullanıcının ana ekran görüntüsünde alt kategori kartları ekranın altına doğru kesiliyor; ScrollView/alt gezinme/ekran inset ölçülerini telefon portre, tablet ve TV Box'ta kontrol et.
- Not: Bu kayıt yalnızca ekran görüntülerinden saptanan açık sorunları ve kabul kriterlerini listeler; henüz kod düzeltmesi veya fiziksel cihaz doğrulaması yapılmış sayılmaz.

## 2027-01-01 — Fullscreen category drawer regression correction
- User feedback: the category strip permanently appearing across the top during fullscreen was less suitable than the previous hidden-tab/drawer behavior. Preserve the hidden drawer and adapt it to tablet touch and Android TV Box remote navigation.
- Source commit `d3eb551336b3f57231ae02e28cd16d78455d30bf`: entering fullscreen now collapses the category accordion; categoryHorizontalScroll stays inside the channel drawer rather than being reparented over videoFrame; categoryAccordionHeader remains available in the drawer. Opening the hidden drawer no longer forces the category strip visible; TV/remote focus starts at the category header so DPAD_DOWN opens it, then LEFT/RIGHT moves across categories and DOWN enters channel rows.
- This is a source-code correction only. No build or physical-device verification yet. Check touch access to the category header, TV D-pad focus/Back, landscape/tablet and overscan before marking complete.
- The APK workflow run `53080440323` was triggered for parent source `99a14fa774c99d8db560655555e01b34529bb71e`, so its artifact will NOT contain this correction. Do not present that artifact as containing commit `d3eb551`.

## 2027-01-01 — Build failure diagnosed and compile fix committed
- Actions run `53080440323` (#339) failed during `:app:compileDebugJavaWithJavac`; no APK/source artifacts were uploaded. Exact compiler error: `MainActivity.java:3904` passed float `2.2f` to integer-only `dp(int)` in `PowerIconView.setStrokeWidth`.
- Fixed by using display density multiplication (`getResources().getDisplayMetrics().density * 2.2f`) in source commit `0f41764333e1e40d170f01a56efa4857822f3156`.
- This correction has not yet been built. Do not mark the power icon as compile-verified. Run one consolidated APK build after checking active workflows/quota; this build must include current branch HEAD and the fullscreen hidden-category-drawer correction.

## 2027-01-01 — CNN Türk / Sözcü TV YouTube playback fallback
- User reported DMAX and TLC play, while Sözcü TV and CNN Türk show YouTube's `Bu video kullanılamıyor` screen (uploaded screenshot). This is a playback-source/embedding issue, not the scaling issue.
- Source inspection confirms the configured official channel IDs are correct: CNN Türk `UCV6zcRug6Hqp1UX_FdyUeBg`; Sözcü `UCOulx_rep5O4i9y6AyDqVvw`. DMAX/TLC use the same `/embed/live_stream?channel=` approach and reportedly work.
- Web verification: both YouTube channel IDs resolve to the verified official channels. Sözcü's official live page `https://www.szctv.com.tr/canli-yayin-izle` exposes a YouTube player; its player link resolved to an embed URL. CNN Türk's live stream reference is `https://video.cnnturk.com/canli-yayin`.
- Source commit `e72ceeaaa199caad5fbd461ae636188d17a246eb`: route Sözcü TV and CNN Türk to their official live pages inside the existing in-app WebView instead of forcing the generic YouTube `live_stream?channel=` endpoint. Other YouTube channels (including DMAX/TLC) keep their existing route. This is a source-level fallback, not yet built or device-tested; verify that the official pages load and preserve app fullscreen/overlay handling on phone, tablet and TV Box.
- Keep YouTube scaling/fullscreen as a separate open task. Do not claim this fixes the screenshot until the new APK is installed and tested.

## 2027-01-01 — TVNET / Akit TV layout and rotation feedback
- User supplied two screenshots: TVNET live page appears as a full publisher page in portrait, with the actual 16:9 video occupying only a central band and large black areas above/below; app fullscreen sizing is not filling the screen. A second screenshot (likely Akit TV) shows a 16:9 programme player centered in a large black publisher page, with publisher-native playback controls and app overlay controls. User reports TVNET opens but fullscreen scaling is poor; app orientation/rotation buttons do not work. Akit TV is a probable additional affected channel, not yet confirmed by user.
- Diagnosis: publisher-page fallback is rendering the broadcaster's whole web page, so the publisher's own responsive CSS/player determines video size and page margins. This is distinct from native ExoPlayer aspect-ratio scaling. Do not stretch/crop blindly; investigate official direct embed/player URLs and use only publisher-authorized playback.
- Source commit `929c8f68c9369934c7ac8c66618017246d3ff240`: keep the app's native portrait/landscape toggle visible during embedded YouTube/publisher playback on phone/tablet; it is no longer hidden with the other app chrome. TV layout still hides orientation toggle because TV screens are landscape. This should allow Activity orientation change to trigger WebView re-layout; not yet built or physically verified.
- WebView fullscreen lifecycle must keep `onShowCustomView` / `onHideCustomView` paired and attach/remove the supplied view; Android/Chromium docs confirm this is the host app's responsibility. References: Android WebChromeClient API and Chromium WebView full-screen guide.
- Remaining: test TVNET and probable Akit TV on portrait/landscape, test native rotation button and WebView reflow; find whether official player exposes a direct embed URL. Avoid treating the screenshots as proof that Akit TV is confirmed or that a fix is complete.

## 2027-01-01 — User retest: TVNET and likely Akit TV
- User retested the two channels shown in the latest screenshots: tapping the player causes the device/player to rotate to landscape and both channels otherwise work. Therefore do NOT classify these channels as playback failures or broken sources.
- Remaining issue is minor fullscreen/video scaling or aspect-fit behavior after rotation. Keep the focus on sizing/layout in landscape, not replacing the stream source or changing channel routing unless later evidence requires it.
- Rotation control is now reported as working on tap for these two channels; earlier observation that rotation buttons did not work should be treated as superseded for this retest. Still verify app orientation buttons and WebView layout across phone/tablet/TV Box separately.

## 2027-01-01 — Scope narrowed to CNN Türk and Sözcü TV
- User confirmed remaining playback failures are only CNN Türk and Sözcü TV. TVNET and likely Akit TV work and rotate to landscape; their only remaining issue is minor scaling. TLC and DMAX also work; retain their existing playback route.
- Current `MainActivity.java` already routes Sözcü TV to `https://www.szctv.com.tr/canli-yayin-izle` and CNN Türk to `https://video.cnnturk.com/canli-yayin` (source commit `e72ceea`). Sözcü's official page is confirmed to contain a YouTube player; its current page exposes an embed link. Do not replace this with a guessed static video ID because live video IDs can change. CNN direct page was not accessible to the web inspection tool; keep the official URL as an unverified route until on-device testing.
- Immediate work scope: diagnose/fix only CNN Türk and Sözcü TV playback; do not disturb working DMAX, TLC, TVNET, Akit TV. After they play, return to the separate minor landscape scaling work.
- No new APK has yet been built from current HEAD. Physical-device confirmation remains outstanding.

## 2027-01-01 — CNN Türk / Sözcü TV routing bug fixed
- Critical source inspection finding: `playYouTubeInApp()` selected the official CNN/Sözcü fallback using `normalize(channelName)`, while the rest of MainActivity consistently uses `normalizeChannelName(...)`. That inconsistent call meant the special-case routing was not reliably using the project's canonical Turkish-name normalization; it is now corrected to `normalizeChannelName(channelName)` in source commit `2f11a68046073a9d96060e7fe5b3ca55c6724de2`.
- This makes the intended route selection deterministic: Sözcü TV -> `https://www.szctv.com.tr/canli-yayin-izle`; CNN Türk -> `https://video.cnnturk.com/canli-yayin`. Other YouTube channels remain on their existing embed route.
- Current live official Sözcü page confirms a YouTube video player and its current embed link resolves to a specific live-video embed; do not hardcode that ephemeral video ID. Official channel page confirms the correct verified Sözcü account. CNN official live URL is referenced as `video.cnnturk.com/canli-yayin`, but web inspection cannot access it, so it remains device-validation required.
- This is a source-level fix only; no APK built or device-tested yet. Next: run one APK build from latest branch HEAD, inspect compiler/build results, then user retests only CNN Türk and Sözcü TV. Preserve working TLC/DMAX/TVNET/Akit TV paths.

## 2027-01-01 — CNN Türk and Sözcü TV returned to the same YouTube embed path as TLC/DMAX
- User clarified the prior fix was wrong: CNN Türk and Sözcü TV opened their own publisher websites in the in-app browser instead of playing like TLC/DMAX or TVNET/Akit TV. User wants both to use the same in-app YouTube live player; no publisher-site navigation.
- Removed the special-case routes to `szctv.com.tr` and `video.cnnturk.com` from `playYouTubeInApp()` in source commit `0decb75483e0c88f560c12c4cf12611f6f9a3738`.
- Confirmed `youtubeChannelId()` already maps CNN Türk to `UCV6zcRug6Hqp1UX_FdyUeBg` and Sözcü TV to `UCOulx_rep5O4i9y6AyDqVvw`, and uses the same `https://www.youtube.com/embed/live_stream?channel=...&autoplay=1&playsinline=1&controls=1...` pattern used by TLC and DMAX. Thus both now take the common YouTube IFrame route, with no publisher site URL.
- Web evidence confirms both IDs correspond to the verified official YouTube channels and both channels currently show live content. CNN channel description explicitly identifies its 24/7 live stream. Sözcü official live page embeds a YouTube player, while its official channel lists current live content. Sources: CNN verified channel ref `turn298103youtube24`; Sözcü verified channel ref `turn298103youtube25`; Sözcü official live page `turn298103search0`; CNN channel evidence `turn298103search3`.
- Source-only change. Await APK build and then on-device user test. YouTube live_stream embed may still be refused by channel/player restrictions; do not claim playback fixed until confirmed. Preserve TLC/DMAX/TVNET/Akit routes.

## Sonraki geliştirme — Kanal listesinde seçili satır vurgusu (01.01.2027)
- [ ] Sol taraftaki kanal listesinden bir kanala tıklandığında/dokunulduğunda seçili satır anında görsel tepki vermeli.
- [ ] Seçili satır, arayüz paletine uygun koyu veya açık tonlu arka plan/renk değişimiyle diğer satırlardan net biçimde ayrılmalı.
- [ ] Kanal değişince vurgu yeni seçilen kanala taşınmalı; önceki satırın vurgusu kaldırılmalı.
- [ ] Davranış telefon, tablet ve Android TV Box'ta tutarlı olmalı. TV Box D-pad odağı ayrıca görünür kalmalı ve seçili kanal vurgusuyla karıştırılmamalı.


## 2027-01-01 — CNN Türk / Sözcü TV YouTube fallback still unavailable (user retest)
- User retested APK built from source commit `0decb75483e0c88f560c12c4cf12611f6f9a3738`: tapping CNN Türk and Sözcü TV still shows YouTube's channel/video unavailable warning. Treat the prior generic `/embed/live_stream?channel=` change as FAILED; do not repeat it or claim these channels fixed.
- Source inspection: `applyPreferredDirectSources()` calls `setYouTubeOnlyPrimary()` for both CNN Türk and Sözcü TV, which discards their previous primary variants and forces YouTube. The code has a legacy comment that CNN had an HLS address, but the old IP URL is explicitly rejected by `isInvalid...`; do not restore that stale address without verification.
- Current web evidence: CNN's verified official YouTube channel ID is correct, but a live-status tracker reports it offline since 2026-12-28; the channel page itself currently shows recent videos rather than proof of an active 24/7 live stream. Therefore channel ID correctness does not imply that YouTube's `live_stream?channel=` endpoint has an active broadcast to resolve. Cite tracker/page only as evidence of current observed status, not definitive proof of all CNN distribution.
- Sözcü's official live page identifies a YouTube player, but public channel-page snippets do not establish that an active live broadcast is available at the time of playback. Do not assume a fixed video ID; live IDs are ephemeral.
- Search surfaced possible HLS candidates on publisher/CDN-branded domains (`live.duhnet.tv` for CNN and `szctv.daioncdn.net` for Sözcü), but neither endpoint was independently verified as currently playable and authorized from the publisher's own technical documentation. Do NOT ship these or third-party proxy/relay streams until authorization and playback are confirmed.
- Next: obtain/verify the official in-app-embeddable live video IDs or official publisher HLS endpoints for each channel; use dynamic live resolution rather than hardcoded expired IDs. If no active public live stream exists, surface a truthful unavailable status rather than a broken player. Keep working TLC/DMAX/TVNET/Akit TV routes unchanged. Build a new APK only after a verified source-level fix.


## 2027-01-01 — CNN Türk / Sözcü TV: official YouTube live-route correction and v1.8.40 build
- New diagnosis: the channel IDs were correct, but playYouTubeInApp() converted CNN Türk and Sözcü TV's /live channel URLs into the generic YouTube embed/live_stream?channel= URL. That generic endpoint can fail to resolve a current/embeddable broadcast even while the publisher's official channel/live page is available.
- Source commit 8cc94b277914392134259d11e99c8717bafa5d57: CNN Türk and Sözcü TV now load their own supplied official YouTube /live URL directly; the route handler converts an actual /watch?v=VIDEO_ID or /live/VIDEO_ID redirect into /embed/VIDEO_ID. It also allows the official channel /live landing route to execute its redirect. The generic route remains for other channels only.
- Static source assertions passed: both named channels take the direct /live branch; watch/live video-ID redirects are handled; the official channel landing path is allowed; existing TLC/DMAX/Akit TV/TVNET ID mappings remain present.
- First compile of this code succeeded on workflow run 53084006872 (commit 8cc94b2), but that build was version 1.8.39/code 63 and is superseded by the version-bumped build.
- Version bumped to 1.8.40 / versionCode 64 in independent-player/app/build.gradle; workflow package/version assertion and artifact names updated. Workflow run 53084360661 (run #348, commit 922551ce3b8f45db32b8927944be61f62b385fc1) is the intended v1.8.40 build.
- Build success does not prove live video playback. No physical Android phone/tablet/TV Box playback test was possible here; user must verify CNN Türk and Sözcü TV after installing v1.8.40. Preserve working TLC/DMAX/TVNET/Akit TV routes.
- Stream health audit run 53084006866 was still in progress at the time of this note; inspect its report for official HLS candidates before considering any HLS source integration. Unverified community relays/proxies must not be shipped.


### Build result — v1.8.40
- <DONE> Android debug APK build succeeded in GitHub Actions run 53084360661 (run #348), head commit 922551ce3b8f45db32b8927944be61f62b385fc1.
- <DONE> Package/version verification passed: com.canlitv.independent, versionName 1.8.40, versionCode 64.
- APK artifact ID: 18379393245; extracted APK size 4,928,947 bytes; SHA-256 ec7b4e6b9f9bb02849b134390d3e069527553459955087645673fa3f41244e75.
- Static route assertions and build checks passed. Logo asset audit passed. Stream HLS audit run 53084006866 was still running when recorded.
- Remaining acceptance test: install v1.8.40 and confirm live audio/video for CNN Türk and Sözcü TV on the user's phone; then separately check tablet/Android TV Box behavior if needed. Build success alone is not proof of playback.


## 2027-01-01 — YouTube channel drawer accessibility + idle auto-hide
- User feedback: CNN Türk and Sözcü TV now open in-app, but the left channel menu becomes unavailable while YouTube is active. User clarified the desired behavior: menu should appear when requested, then hide itself again after a short period.
- Source change commit e252ffcae204f105e124a394bb481e6c66bf7969 keeps the left channel-drawer handle visible over the embedded YouTube player; other app chrome remains hidden. Opening the drawer exposes the channel list; after 8 seconds without interaction it closes automatically. Touch/scroll and D-pad focus activity reset the idle timer. Selecting a channel closes the drawer and switches playback.
- Follow-up source commit 939560bf8cef45d548ea7d40ef10cd820d5ac256 resets the idle timer during D-pad navigation.
- Version target bumped to 1.8.41 / versionCode 65. Build workflow now asserts and names that version. Verify the build and package before sharing.
- No physical phone/tablet/TV Box test has yet been performed. Specifically test opening the left handle during CNN/Sözcü playback, selecting another channel, and confirming the drawer hides after idle timeout.

- [x] **Six-channel YouTube player parity (1.8.42 / code 66):** CNN Türk, Sözcü TV, TLC, DMAX, Akit TV and TVNET now share the same official `/live` WebView route so the in-app fullscreen sizing and channel drawer/8-second idle auto-hide behavior are consistent. Build and device verification pending.

- Shared FIT / CROP / STRETCH setting is now exposed for YouTube WebView playback too; the selected mode is applied to the publisher's HTML video element and persisted with the existing screen-mode preference. The same control is available to all six target channels.


## 2027-01-01 — TLC / DMAX fullscreen kenar boşluğu netleştirildi
- User clarification: TLC ve DMAX'ta Sığdır/Kırp eşlemesi ters değil; tam ekran açıldığında yalnızca sol kenarda bir miktar boşluk kalıyor. Bunun dışında oynatma davranışı sorunsuz.
- Bu nedenle TLC/DMAX için ekran modu eşlemesi tersine çevrilmeyecek. Diğer dört kanalın ölçekleme davranışına dokunulmayacak.
- Düzeltme hedefi: TLC ve DMAX WebView video/player alanını yatayda doğru hizalayıp sol kenardaki boşluğu gidermek; DMAX ayrıca hem yatay hem dikey eksende tam merkezlenmeli. Çalışan yayın URL'leri ve oynatma akışı korunmalı.
- Henüz kaynak koduna hizalama düzeltmesi uygulanmadı; WebView video öğesi ve kapsayıcı ölçüleri doğrulanmadan rastgele piksel kaydırması veya genel CSS transform eklenmeyecek. Sonraki adım: yalnızca TLC/DMAX için kanal bazlı hizalama uygulamasını güvenli biçimde tasarlayıp build ile doğrulamak; fiziksel cihaz testi kullanıcıda.


## 2027-01-01 — Telefon / tablet / Android TV Box uyumluluğu zorunlu kapsam
- User explicitly requires UMUT TV to be developed and verified for Android phones, tablets, and Android TV Box devices; this is a product requirement, not an optional later polish.
- Responsive layout must adapt to available window size, aspect ratio, orientation, density and TV safe areas rather than fixed phone-sized pixel assumptions. Tablet landscape should balance video and channel drawer/layout.
- Android TV Box must support D-pad navigation, visible focus distinct from selected-channel state, OK/Back behavior, remote-friendly control sizing/spacing, and no touch-only interactions. Channel drawer, fullscreen, screen mode and exit actions must remain reachable by remote.
- TLC/DMAX fullscreen alignment must be channel-specific where needed but responsive across all three device classes; do not use a fixed horizontal offset that only fits one phone resolution.
- Add build/source checks plus a device test matrix for phone, tablet and Android TV Box. Do not mark device compatibility complete based only on a successful APK build; physical/emulator tests on each form factor remain required.


## 2027-01-01 — Android TV Box görüntü modu kumanda erişimi
- Fix commit 4c14bf5321dcd586f0a4d1bd5e4ce6ce41e737c6: TV Box'ta YouTube oynatımında ekran modu kontrolü otomatik kontrol gizleme zamanlayıcısından sonra da görünür ve odaklanabilir kalır; tam ekran yerleşimi ve sayfa yüklenmesi sırasında TV modunda gizlenmez.
- Telefon davranışı korunur: YouTube oynatımında uygulama kontrolleri gerektiğinde gizlenir; TV Box için kalıcı erişim istisnası uygulanır.
- Bu kaynak değişikliği henüz derleme ve cihaz testiyle doğrulanmadı. Yeni ücretsiz Actions APK derlemesi bekleniyor. Gerçek TV kumandasıyla odak geçişi/OK/geri ve tablet/telefon yerleşimi ayrıca denenmeli.


## 2027-01-01 — Arayüz dokunuşları ve kategori ikonları
- [x] Kanal satırlarına dokunma sırasında görünür Ripple/ışık izi ve basılma hissi ekle.
- [x] Android TV kumandası odak durumunu ayrı, belirgin çerçeve/yükselme efektiyle koru.
- [x] Ana kategori kartlarındaki metin/emoji karakterlerini konuya uygun Canvas çizimi ikonlarla değiştir: Ulusal=Türk bayrağı, Spor=futbol topu, Sinema=klaket; diğer kategoriler de kendi simgeleriyle temsil edilir.
- [ ] 1.8.44 / code68 APK derlemesini ve paket sürümünü doğrula.
- [ ] Telefon, tablet ve Android TV Box'ta dokunma, D-pad odak, ikon ölçeği ve kategori kartı yerleşimini gerçek cihazda kontrol et.


## 2027-01-01 — TV Box kumandasıyla kanal açma düzeltmesi (v1.8.47 / code71)
- Kullanıcı bildirimi: TV Box'ta kanal listesi görünür durumda, ancak kumandadan kanal üzerine gelip OK/Enter'a basınca kanal açılmıyor.
- Kaynak incelemesi: kanal satırları focusable ve click listener içeriyor; bazı Android TV Box kumandalarının OK tuşunu standart View click mekanizmasına iletmemesi ihtimaline karşı açık olay yönlendirmesi eklendi.
- dispatchKeyEvent() artık odaktaki kanal satırında DPAD_CENTER, ENTER, NUMPAD_ENTER ve BUTTON_A tuşlarını performClick() ile doğrudan çalıştırıyor. Kanal satırının Integer tag'i ve channelItems ebeveyn kontrol edilerek kategori/favori kontrollerinin tıklaması yanlışlıkla kanal açmaya dönüştürülmüyor.
- Kaynak commit: 0c7b9ba76050d152179a7b2671a51c430225d0e8.
- Sürüm 1.8.47 / versionCode 71 olarak yükseltildi; derleme workflow'u güncellendi. GitHub Actions run'ları başlatıldı; başarılı APK artifact ve paket doğrulaması henüz bekleniyor.
- Gerçek TV Box kumandasıyla OK/Enter ve kanal geçişi testi zorunlu; kod düzeltmesi cihazda doğrulanmış sayılmaz.


## 2027-01-01 — TV Box kategori yükleme ve kumanda odağı düzeltmesi
- Kullanıcı gözlemi: kategori ana menüsünden Ulusal gibi kategoriye girildiğinde ilk anda kanal sayısı 0 görünüyor; liste gecikmeli geliyor; kanal satırına kumandadan OK ile basıldığında yayın açılmıyor. EPG alanında 'Kanal seçin' metni kalıyor.
- Kök neden adayları doğrulandı: playlist arka planda asenkron yükleniyor; kanal satırı ilk odak ataması yalnızca tvLayoutActive koşuluna bağlıydı. Bazı TV Box cihazlarında TV UI modu algılanmadığı halde D-pad olayı remoteNavigationActive değerini true yapıyor. Bu durumda liste yüklendikten sonra ilk kanal satırına otomatik odak verilmemiş olabiliyordu.
- Düzeltme commit 998598f3c550955a7770fa55ba60fbf291fbcb14: ilk kanal satırı odağı tvLayoutActive OR remoteNavigationActive durumunda atanıyor; liste yüklenirken yanlış '0 kanal/favori yok' metni yerine yükleniyor durumu gösteriliyor; kategori kartları da yükleme sırasında 'Yükleniyor...' yazıyor; playlist hata durumunda ekran yeniden çiziliyor.
- Önceki commit 0c7b9ba76050d152179a7b2671a51c430225d0e8: odaktaki kanal satırına DPAD_CENTER, ENTER, NUMPAD_ENTER ve BUTTON_A açık performClick yönlendirmesi.
- Hedef sürüm 1.8.47 / code71. Actions build sonucu ve APK artifact doğrulanmalı; gerçek TV Box kumanda testi henüz yapılmadı.



## 2027-01-01 — UMUT TV v1.8.53 / code77 son doğrulama
- [x] TV Box tam ekran oynatımında DPAD_UP önceki, DPAD_DOWN sonraki kanala geçecek şekilde kaynak kodunu güncelle; menü/çekmece gezinmesini koru. Commit: `f426604b6c45dc847143cb94cfb8a76d81aa116a`.
- [x] Sürümü 1.8.53 / versionCode 77 yap. Commit: `92ee05450dce26661cc79d1715bafe51bfad5273`.
- [x] APK workflow artifact adlarını ve package/version doğrulamasını 1.8.53/code77 ile eşleştir. Commit: `24d4805e78c7b4556f79c1d367f050f54d25ae6c`.
- [ ] 1.8.53 APK ve kaynak ZIP build'i: run #402 (53104990834), attempt 4, failure; job adımları başlamadı, log URL ve artifact yok. Gradle kaynak hatası olarak sınıflandırma.
- [ ] Runner/Actions erişimi düzeldikten sonra tek build; APK package `com.canlitv.independent`, versionName 1.8.53, versionCode 77, APK boyutu ve SHA-256 doğrulaması.
- [ ] Telefon, tablet ve Android TV Box gerçek cihaz testleri; build başarısını cihaz uyumluluğu kanıtı sayma.
- [ ] Altı YouTube kanalında ses+görüntü doğrulaması; CNN Türk/Sözcü TV kaynak kullanılabilirliği, TLC/DMAX hizalaması ayrı test edilmeli.
- [ ] Kanal kategori sayıları ve kanal listesi ilk açılış gecikmesi ile EPG'nin 10–15 saniye sonraki hazır oluşunu ayrı ölç; kanal verisi ve EPG yüklemesini birbirine karıştırma.
- [ ] TV Box DPAD_UP/DOWN ve Program+/− tuşlarını fiziksel kumandada doğrula; cihazdan gelen gerçek keycode loglarıyla teyit et.

Build runner engeli sürerken tekrar tekrar workflow başlatma. Repo Private kalmalı; ücretli kullanım, ödeme veya public görünürlük değişikliği kullanıcı açıkça onaylamadıkça yapılmamalı.
