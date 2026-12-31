# UMUT TV — Yapılacaklar Listesi

Son güncelleme: 31.12.2026 (TV kumanda görevleri eklendi)
Depo: ersindede04-cmyk/canli-tv-apk-recovery
Çalışma dalı: feature/tivimate-interface-redesign

Bu dosya, açık geliştirme, doğrulama ve teslimat işlerinin tek kayıt noktasıdır. Tamamlanmamış işler tamamlandı olarak işaretlenmemelidir.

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

## Öncelik 2 — APK ve kaynak ZIP teslimatı (yeni build tetiklendi, sonuç bekleniyor)
- [ ] GitHub Actions runner/hesap engelini çözümle; son build run 52931038359 (#285) ve 52931045052 (#286) job adımları başlamadan başarısız oldu; artifact yok.
- [ ] APK build öncesi `independent-player/app/build.gradle` içindeki versionName değerini 1.8.36'dan 1.8.37'ye düzelt; workflow 1.8.37 bekliyor. Bu uyuşmazlık build doğrulamasını kesin olarak başarısız kılar.
- [ ] Actions annotation'ındaki recent account payments kısıtlamasını GitHub Billing/Support üzerinden netleştir. $0 billable usage tek başına borç kanıtı değildir; YAML değişikliği hesap kısıtını çözmez.
- [ ] GitHub Actions ücretsiz kullanım hakkının 1 Ocak 2027'de yenilenmesini bekle; yenilenme doğrulanmadan gereksiz workflow denemesi yapma.
- [ ] Runner açıldığında APK workflow'unu çalıştır.
- [ ] APK package=com.canlitv.independent, versionName=1.8.34, versionCode=58 doğrula.
- [ ] APK SHA-256 ve artifact bağlantısını kaydet.
- [ ] Tam kaynak ZIP artifact'ı üret ve indirilebilirliğini doğrula.
- [ ] Yeni APK ve kaynak ZIP teslimat bilgilerini handoff, durum ve yedek indeksine ekle.
Durum: 1.8.34/code58 için doğrulanmış APK veya artifact yok.

## Öncelik 3 — YouTube uygulama içi oynatma
- [ ] TLC, DMAX, CNN Türk, Sözcü TV ve YouTube alternatiflerinde siyah ekran/oynatılmıyor sorununu teşhis et.
- [ ] Harici tarayıcıya veya YouTube uygulamasına yönlendirmeyi çözüm olarak kullanma.
- [ ] Kullanıcının örnek uygulama adını/Play Store bağlantısını veya APK'sını sağlayınca teknik player yaklaşımını incele.
- [ ] YouTube embed/oynatıcı koşullarını ve hata callback'lerini doğrula; politika veya erişim kısıtlarını aşmaya çalışma.
- [ ] Gerçek cihazda görüntü ve ses oynatımını doğrula. Kalite menüsünün görünmesi başarı değildir.
- [ ] `YOUTUBE.md` dosyasındaki teşhis planını, cihaz/Android WebView matrisi ve her denemenin ses-görüntü sonucuyla güncel tut.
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
- 31.12.2026 07:18 UTC itibarıyla kanal yönetimi kaynak kodu commit edildi; 1.8.35 / versionCode 59 için APK + kaynak ZIP workflow'u güncellendi. Workflow run 52922357009 ilk denemede runner/başlangıç aşamasında başarısız oldu; başarısız job yeniden çalıştırıldı ve 2. deneme şu an queued. Henüz artifact yok.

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


## YouTube siyah ekran / yalnızca ses hatası (yeni gözlem)
- [ ] TLC ve DMAX canlı yayınlarında bazı denemelerde ses geliyor ancak görüntü siyah kalıyor. Bu, yayın sayfası/akışının kısmen açıldığını; sorunun video yüzeyi, WebView/Chromium donanım hızlandırması veya codec çözümleme tarafında olabileceğini düşündürüyor.
- [ ] YouTube hata ayıklamasında ses ve görüntü durumunu ayrı kaydet: WebView console, media playback, render-process, video surface ve cihaz WebView/Android sürümü.
- [ ] HLS/Media3 oynatımını değiştirmeden YouTube WebView için kontrollü test matrisi oluştur; yalnızca testle doğrulanan değişiklikleri koru.
- [ ] Gerekirse Umay Multi TV referans APK'sındaki YouTube oynatıcı yaklaşımını incele; mevcut uygulamaya doğrudan kopyalamadan lisans/uyumluluk denetimi yap.


## APK derleme engeli: 31.12.2026 07:20 UTC
- Sürüm hedefi: 1.8.35 / versionCode 59.
- Build workflow run: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/actions/runs/52922357009
- Attempt 1 ve attempt 2 failure; artifact yok. Job `steps: null`, job log endpoint'i 404 döndürüyor. Bu, Gradle/Java derleme adımlarına ulaşılmadan önce runner/Actions tahsis aşamasında kesildiğine işaret ediyor.
- Aynı dakikada kaynak commitleriyle tetiklenen diğer workflow'lar da hemen failure oldu. Önceki hesap kullanım kontrolünde Free plan included compute $12/$12 görünmüştü; özel depoda aylık dahilî Actions compute sınırının dolması olası engel. Kesin hata mesajı GitHub job loglarında bulunmadığından kök neden kesin olarak doğrulanmış değil.
- Bu oturumdaki container'da Java 21 var; Gradle ve Android SDK yok. Bu yüzden yerel APK derlemesi de yapılamadı.
- Çözüm: GitHub Actions included compute yenilenince yeniden derle; veya kullanıcı GitHub Actions budget/paid usage ayarından ek kullanım izni verirse yeniden çalıştır. Depoyu public yapma; kullanıcı izni yok.


## KESİNLİKLE YAPILMASI GEREKENLER — TV kumandası / gerçek kanal deneyimi (31.12.2026)
Bu bölüm önceki yapılacakların üzerine eklenmiştir; hiçbir eski açık işin yerine geçmez. Maddeler APK ve gerçek cihaz testleriyle doğrulanana kadar açık kalacaktır.

- [x] CH+/CH-, Page Up/Down, medya ileri/geri ve tam ekran TV modunda D-pad yukarı/aşağı ile kanal değiştirme kaynak koduna eklendi (commit 7d57177; sonraki kaynak commitleriyle korunuyor).
- [x] Sayı tuşları 0-9 ve NUMPAD 0-9 ile kanal numarası girme kaynak koduna eklendi. Örnek: 1 ardından 2, 1,2 saniyelik giriş aralığında 12. kanalı seçer. OK/Enter bekleyen sayıyı anında onaylar (commit b0831af).
- [ ] Sayısal seçimin kanal sırasıyla doğru eşleştiğini doğrula. Kullanıcıya görünen aktif liste, kategori filtresi, gizlenen kanallar ve özel sıralama dikkate alınmalı; ekrandaki 12 numara gerçekten ekrandaki 12. kanal olmalı. Gerekirse sabit M3U indeksine değil, o anda kullanıcıya gösterilen kanal sırasına bağla.
- [ ] Kanal numarası + kanal adı içeren kısa OSD bilgi bandı ekle. Kanal değişince görünmeli, birkaç saniye sonra kaybolmalı; yayın görüntüsünü gereksiz kapatmamalı.
- [ ] Rakam girişinde 1,2 saniyelik çok haneli giriş aralığını TV Box üzerinde test et; kumanda gecikmesine göre gerekirse ayarlanabilir yap. 1 gibi tek haneli kanalların açılması ile 12 gibi çok haneli numaraların girilmesi çakışmamalı.
- [ ] Rakam girişini kanal listesi/kategori/gizli kanal/özel kanal düzeniyle tutarlı hale getir; geçersiz numara ve boş liste durumlarında uygulama çökmeden anlaşılır geri bildirim ver.
- [ ] CH+/CH-, D-pad yukarı/aşağı, sayı tuşları ve OK/Enter davranışlarının birbirini bozmadan çalıştığını test et. Kanal çekmecesi açıkken yön tuşlarıyla seçim, kapalıyken hızlı kanal değiştirme davranışı korunmalı.
- [ ] Gerçek Android TV Box ve fiziksel kumandada tüm tuşları test et; kullanılan cihaz modeli, Android sürümü ve tuş davranışlarını SESSION_LOG.md'ye kaydet.
- [ ] Telefon ve tablette mevcut dokunmatik kanal seçimini bozmadığını doğrula.
- [ ] GitHub Actions ücretsiz kullanım hakkının yenilendiğini Billing ekranından doğrulamadan build denemesi yapma. Yenilenme doğrulanınca önce versionName uyuşmazlığını düzelt, sonra 1.8.37 / versionCode 61 APK ve tam kaynak ZIP üret.
- [ ] Derleme sonrası package, versionName, versionCode, APK boyutu ve SHA-256 değerini doğrula; artifact indirme bağlantılarını kaydet.
- [ ] APK fiziksel TV Box üzerinde test edilmeden bu bölümdeki kaynak kodu maddelerini tamamlanmış kabul etme.

Güncel kaynak hedefi: **1.8.37 / versionCode 61**. Sayısal kumanda ve kanal geçişi kaynak kodunda bulunuyor; derleme ve fiziksel cihaz doğrulaması henüz yapılmadı.


## Yeni geliştirme — Tam ekranda kategori şeridi (31.12.2026)
- [x] Tam ekran kanal çekmecesinin açma tutamacı sağ kenardan sol kenara taşındı.
- [x] Telefon/tablette sol kenar tutamacına sağa kaydırma veya dokunma ile tam ekrandan çıkmadan kategori/kanal panelini açma eklendi.
- [x] Menü açıldığında kategori akordiyonu otomatik genişletiliyor; Haber, Ulusal, Çizgi Film, Belgesel ve mevcut diğer kategoriler yatay şeritte erişilebilir.
- [x] Android TV Box'ta DPAD_LEFT ile paneli açma; kategori öğelerine odaklanma ve DPAD_DOWN ile kanal listesine geçme eklendi.
- [x] Kategori odaktayken OK/Enter tuşunun kanal oynatma kestirmesi tarafından yutulması engellendi; kategori öğesi kendi tıklama davranışını alır.
- [ ] TV Box fiziksel kumandasında kategori şeridinde sağ/sol, OK, aşağı ve kanal satırında seçim davranışını doğrula.
- [ ] Telefon/tablette sol kenardan sağa kaydırma hareketini farklı ekran boyutlarında doğrula; player dokunmatik kontrolleriyle çakışma olmadığını test et.
- [ ] Kategori seçimi sonrası doğru kanal gruplarının geldiğini ve kanal seçildiğinde tam ekranın korunarak yayının değiştiğini cihazda doğrula.
- [ ] APK derlemesi ve cihaz testi yapılmadan bu özellik tamamlanmış kabul edilmemeli.

Kaynak commitleri: `e092f53` (sol kenar swipe + otomatik kategori açılışı), `27376b9` (kategori OK/Enter), `5a6caa6` (D-pad ile kanal listesine geçiş).

## TV Box kategori navigasyonu düzeltmesi (31.12.2026)
- [x] TV Box cihazı yanlışlıkla telefon/tablet olarak algılansa bile fullscreen D-pad olayından kumanda kullanımını algıla.
- [x] Tam ekranda DPAD_LEFT ile kategori/kanal panelini açmayı TV UI mode algısından bağımsız hale getir.
- [x] Kumanda ile açılan panelde kategori öğelerine odak ver; odak yatay şeritte ilerlerken HorizontalScrollView ilgili kategoriyi görünür alana kaydırsın.
- [x] Kategori chip'leri ve sol kenar açma tutamacı D-pad erişimi için focusable.
- [x] DPAD_DOWN ile kategori şeridinden ilk kanal satırına geçişi koru.
- [ ] Farklı Android TV Box modellerinde DPAD_LEFT, DPAD_RIGHT, DPAD_DOWN, OK/Enter ve Back davranışını fiziksel cihazda doğrula.
- [ ] Bazı kumandalarda DPAD_LEFT yerine MENU/INFO/DPAD_CENTER kullanılıyorsa alternatif açma kısayolu ekleme ihtiyacını cihaz testine göre değerlendir.
- [ ] APK derlemesi ve fiziksel test yapılmadan tamamlandı kabul etme.

Kaynak commit: `a764962fb35ac8baee1c37b78b9d8166853211f4`.