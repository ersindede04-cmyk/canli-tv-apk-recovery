# UMUT TV — Yapılacaklar Listesi

Son güncelleme: 31.12.2026 (TV Box kategori kullanım deneyimi netleştirildi)
Depo: ersindede04-cmyk/canli-tv-apk-recovery
Çalışma dalı: feature/tivimate-interface-redesign

Bu dosya açık geliştirme, doğrulama ve teslimat işlerinin tek kayıt noktasıdır. Tamamlanmamış işler tamamlandı olarak işaretlenmemelidir.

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
- Güncel kaynak hedefi: 1.8.37 / versionCode 61 (APK henüz derlenmedi/doğrulanmadı)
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

Güncel kaynak hedefi: **1.8.37 / versionCode 61**. Sayısal kumanda ve kanal geçişi kaynak kodunda bulunuyor; derleme ve fiziksel cihaz doğrulaması henüz yapılmadı.

## Tam ekran kategori menüsü — TV Box kullanım deneyimi için ek gereksinimler (31.12.2026)
Bu bölüm, kullanıcının son açıklamasını netleştirir: mobilde tam ekran sırasında kategoriler arasında geçiş yapılabiliyor; Android TV Box'ta aynı kullanım deneyimi kumandayla da mümkün olmalıdır.

- [ ] TV Box tam ekran oynatıcıda kategori seçimi için kolay bulunur, her zaman erişilebilir bir sol kenar menü/tutamaç tasarla. Kullanıcı kategori değiştirmek için tam ekrandan çıkmak zorunda kalmamalı.
- [ ] Sol kenar menüsü açıldığında Haber, Ulusal, Çizgi Film, Belgesel ve mevcut tüm kategori gruplarını açık ve okunaklı biçimde göster.
- [ ] Kumandayla DPAD_LEFT/RIGHT üzerinden kategori şeridinde yatay gezinme, OK/Enter ile kategori seçme ve DPAD_DOWN ile kanal listesine geçme akışını tamamla.
- [ ] Mobildeki gibi kategoriler arasında yatay kaydırma/geçiş davranışını TV Box'ta kumandaya uyarlanmış şekilde sun; uzaktan kumandası olmayan dokunmatik TV Box cihazlarda swipe hareketini de destekle.
- [ ] Kategori değiştirildiğinde seçili kategori belirgin olsun, ilgili kanal listesi gecikmeden güncellensin ve tam ekran oynatma durumu korunsun.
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