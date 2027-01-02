# UMUT TV — EPG / TV kumanda / mobil ölçek / açılış görseli devir notu
Tarih: 2027-01-02
Dal: `feature/tivimate-interface-redesign`
Paket: `com.canlitv.independent`
Kaynakta tanımlı sürüm: 1.8.84 / versionCode 108 (final sürüm değildir)

## Bu oturumda yapılan gerçek kaynak değişiklikleri

### EPG ayrıştırma ve eşleştirme
- `EpgGuide.java`: XML kodlaması artık sabit UTF-8 varsayılmak yerine XML bildirimi üzerinden algılanıyor. Bu, Türkçe karakterlerin yanlış çözümlenmesi nedeniyle oluşabilecek kanal adı eşleşme kayıplarını azaltır.
- XMLTV zaman damgası okuyucusu boşluklu `+0300`, boşluksuz `+0300`, ISO `+03:00` ve `Z` biçimlerini destekleyecek şekilde genişletildi. Geçersiz tarih/saat verisi reddedilir.
- Türkçe harfler Unicode normalizasyonu ile sadeleştiriliyor; SD/HD/FHD ve ülke etiketi gibi son ekler eşleşme öncesi temizleniyor.
- FreeEPG adlarıyla yerel M3U etiketleri arasındaki AS TV/Bursa AS TV ve TürkHaber/TürkHaber TV varyantları için alias eklendi.
- Yerleşik `channels-tr.m3u` listesine doğrulanmış FreeEPG kimlikleri eklendi:
  - FB TV → `FBTV.tr`
  - TRT Genç → `TRTGenc.tr`
  - Spacetoon → `SpacetoonTurkey.tr`
- Kaynak dosyanın mevcut sürümünde 100 kanal girdisi var; 16 girdinin `tvg-id` alanı boştu. Bu nedenle eski “17 kanal” sayısı güncel kaynakla birebir örtüşmüyor. Boş kimlikli kanalların bir kısmı ad eşleştirmesiyle çözülebilir; FreeEPG'de hiç program verisi bulunmayan kanallar için sahte EPG üretilemez.
- EPG indirme sonrası günlük kaydına eşleşen kanal sayısı, güncel programı bulunan kanal sayısı ve eşleşmeyen kanal adları/kimlikleri yazdırılıyor.
- EPG indirmesi ilk kanal geçişinden sonra tamamlanırsa, tam ekran TV Box'ta aktif kanalın alt zap şeridi EPG bilgisiyle yenileniyor.

### Mobil yatay video ölçeklendirme
- Cihaz yönü değiştikten ve responsive yerleşim yeniden kurulduktan sonra gerçek ölçülmüş PlayerView alanına göre ekran modu yeniden uygulanıyor.
- Mevcut otomatik telefon-yatay ZOOM davranışı korunuyor. TV Box ve tablet yerleşim mantığı değiştirilmedi.
- Fiziksel telefon testi yapılmadı; kullanıcı cihazında üst boşluk sorununun giderildiği henüz doğrulanmış değil.

### TV Box kumanda davranışı
- CH+/CH− sırasında yalnızca alt kanal/EPG şeridi kalır; köşe kontrolleri ve yan panel gizlenir.
- OK/merkez tuşu gizli oynatıcı kontrollerini kısa süreli açar; 4,5 saniye sonra otomatik gizleme mantığı korunur.
- EPG yüklemesi sonradan tamamlanırsa aktif kanalın zap şeridi güncellenir.

## FreeEPG kaynak kapsamı
- FreeEPG Türkiye oynatma listesi 163 kanal gösteriyor; ülke kataloğu 445 kanal listeliyor.
- FreeEPG sayfasında ATV ve TRT Haber için EPG mevcut olarak işaretlenmiş. FB TV, TRT Genç ve Spacetoon için de kanal sayfaları EPG mevcut olarak gösteriyor.
- Katalog sayısı, uygulamadaki her kanal için o anda geçerli program bulunduğu anlamına gelmez. FreeEPG kendi sitesinde veri bütünlüğü/tamlık garantisi vermiyor.
- Uygulama EPG kaynağı: `https://free-epg.de/api/epg/tr.xml.gz`

## Commit ve derleme durumu
- EPG kodlaması/zaman damgası iyileştirmesi commit: `4139ee2d5bb6a857b93e6b1342dc52c25d92b841`
- EPG tanılama ve rotasyon sonrası ölçek yenileme commit: `b2988c984b86f1f33e0dea36ac3babfcb88bbf63`
- EPG yüklemesi sonrası TV Box zap şeridi yenileme commit: `05d18e1a8827f7e2b0832c11d5940904f55ea7a8`
- AS TV/TürkHaber alias commit: `53f590cf1c8221209072cb57251d35f3879af65d`
- FB TV/TRT Genç/Spacetoon tvg-id commit: `b92e07b4d2910a0fd62f0c2ed8ce35a48d002eaa`
- İlk derleme (commit `b2988c9...`, sürüm 1.8.84/code108) başarılı; APK ve source ZIP artifact'leri oluştu.
- En son kaynak commit'i `b92e07b...` için Android APK derlemesi çalışıyor. Bu not yazılırken tamamlanmamıştı. En son run branch'te kontrol edilmeli.
- APK, güncel son commit için başarılı derleme ve version/badging doğrulaması tamamlanmadan kullanıcıya final APK diye verilmemeli.

## Açılış görseli — halen engelli
- İstenen görsel, metalik 3D U/oynat işareti, mavi-mor neon yörünge, Dünya/uzay arka planı, UMUT TV yazısı ve yayın kategorisi simgeleri bulunan daha önce onaylanmış orijinal görseldir.
- Erişilebilir Library dosyaları ve GitHub deposundaki tüm dalların dosya ağaçları kontrol edildi; orijinal görsel dosyası bulunamadı. Kaydedilmiş referans görsel listesi de boş.
- `Neon Mavi Canlı TV Yayını.png` farklı bir eski CANLI TV afişidir; onaylı UMUT TV görseli yerine kullanılmamalı.
- Kaynakta hâlâ Canvas ile çizilen temsili `SplashView` var. Orijinal bitmap dosyası olmadan birebir entegrasyon yapılamaz; Canvas çizimi veya yeni bir yaklaşık tasarım final diye sunulmamalı.
- Görsel dosyası yeniden erişilebilir olduğunda Android drawable/asset içine değiştirilmeden eklenmeli; TV Box, tablet yatay/dikey ve telefon dikeyde kırpmadan ölçeklenmeli. Ardından splash Canvas sınıfı kaldırılmalı.

## Korunacak sınırlar
- Kanal sırası, kategori üyelikleri, yayın URL'leri, alternatif yayınlar, Media3/ExoPlayer ve TV Box D-pad davranışı istenmeyen biçimde değiştirilmemeli.
- Kullanıcının fiziksel cihaz testi yerine geçecek iddia kurulmasın.
- EPG'de gerçek veri yoksa program adı/saat uydurulmasın.


## Honor 400 yatay video ölçeklendirme — 1.8.85 / code109

- Hedef cihaz artık kullanıcının belirttiği HONOR 400. Resmî teknik sayfada 6.55 inç AMOLED ve 2736×1264 piksel standart dikdörtgen çözünürlük belirtiliyor. Uygulama sabit piksel ölçüsüne kilitlenmiyor; gerçek ölçülmüş PlayerView genişliği/yüksekliği ve dp yoğunluğu kullanılıyor.
- Görüntü boyutlandırma seçenekleri dört moda çıkarıldı:
  1. Akıllı: Kompakt telefon yatay ekranda oranı koruyarak alanı doldurur (ZOOM); diğer ekranlarda görüntünün tamamını gösterir (FIT).
  2. Kırp: Her yönde oranı koruyarak alanı doldurur (ZOOM).
  3. Esnet: Alanı tamamen doldurur (FILL); görüntü oranı değişebilir.
  4. Sığdır: Görüntünün tamamını gösterir (FIT).
- Eski tercih değerleri 0, 1 ve 2 aynı davranışı korur. Yeni 3 değeri yalnızca açık FIT seçeneğidir; kayıtlı eski ayarlar bozulmaz.
- Seçim telefonun yerel video katmanına ve WebView video katmanına uygulanır. Oryantasyon ve gerçek PlayerView ölçüsü değişince tekrar hesaplanır.
- Varsayılan mod Akıllı'dır. Honor 400 yatay kullanımında beklenen başlangıç davranışı, görüntüyü esnetmeden ekranı doldurmaktır.
- Bu değişiklikler kaynakta commit edildi ve workflow 1.8.85 / code109 olarak güncellendi. Derleme ve APK badging doğrulaması bekleniyor.
- Kullanıcının Honor 400 cihazında fiziksel test henüz yapılmadı; bu nedenle gerçek cihazda son onay kullanıcı testinden sonra verilecek.

## Açılış görseli durumu — çözülmedi
- Son erişilebilir Library/konuşma dosyası aramasında onaylanmış 3D UMUT TV görselinin orijinal PNG/JPG dosyası bulunamadı.
- Depodaki tek görsel kaynak `canli_tv_icon.xml`; onaylı 3D açılış bitmap'i yok.
- `SplashView` hâlâ Canvas ile çizilen geçici görseldir. 1.8.85 kaynak değişikliği bunu gizlemez veya değiştirmez.
- Kullanıcıdan yalnızca orijinal onaylı görsel dosyası yeniden erişilebilir olduğunda istenmeli. Başka bir görseli veya yeni çizimi aynı dosyaymış gibi koyma.
- Bu nedenle 1.8.85, Honor 400 ölçeklendirme ve görüntü modu güncellemesini içeren test adayıdır; 3D splash entegre edilmeden final olarak adlandırılmamalıdır.
