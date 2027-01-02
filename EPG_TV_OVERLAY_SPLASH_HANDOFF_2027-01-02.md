# Umut TV — EPG / TV kumanda arayüzü / açılış görseli devri
Tarih: 2027-01-02
Dal: feature/tivimate-interface-redesign
Paket: com.canlitv.independent
Mevcut sürüm yapılandırması: 1.8.81 / versionCode 105 (henüz değiştirilmedi)

## Bu oturumda kaynakta yapılan gerçek değişiklikler

### EPG
- EPG kimliği karşılaştırması artık M3U'daki `@SD`, `@HD`, `@FHD` gibi kalite eklerini temizleyerek FreeEPG kanal kimliğiyle karşılaştırıyor.
- Kimlik karşılaştırması büyük/küçük harf ve noktalama farklarına dayanıklı kanonik biçim üzerinden yapılıyor.
- Aynı kanonik kimliğe sahip kalite varyantlarının program kayıtları birleştiriliyor ve mükerrer program aralıkları ayıklanıyor.
- `tvg-id` bulunmayan kanallar için XMLTV `display-name` eşleştirmesi kullanılıyor; aynı görünen ada birden fazla kanal bağlıysa güncel/sonraki programı bulunan ve daha dolu rehber kaydı tercih ediliyor.
- Yaygın ad farkları için eşleştirme normalizasyonu genişletildi: Habertürk TV/Habertürk, Bengü Türk/Bengütürk TV, Spacetoon/Spacetoon Turkey, TRT EBA varyantı vb.
- EPG indirildikten sonra uygulama loguna gerçek kapsam sayıları yazılıyor: feed program kanalı sayısı, uygulama kanal sayısı, güncel/sonraki program eşleşmesi olan kanal sayısı ve şu anda programı bulunan kanal sayısı.
- Gerçek program kaydı bulunmayan kanala sahte program adı veya saat yazılmayacak. Mevcut “ŞİMDİ YAYINDA” geri dönüşü korunuyor.

### TV Box kanal geçişi / D-pad
- CH+/CH− ile kanal geçişinde alt kanal/EPG şeridi dışındaki köşe kontrolleri, kategori başlığı, oynatıcı kontrolleri ve yan panel gizleniyor.
- Gizlenen kontrollerin D-pad odağı alması engelleniyor.
- Kanal açılışındaki `showPlayerOverlays()` çağrısının zap-only görünümünü bozması engellendi.
- Sağ yön tuşuyla kontroller açıldığında D-pad odaklanabilirliği geri veriliyor.
- Kontroller zaman aşımıyla kapandığında TV Box temiz zap görünümüne dönüyor.
- Sol yön tuşuyla kanal çekmecesi açma akışı korunuyor.

## Açılış görseli — henüz tamamlanmadı
Kullanıcının istediği görsel, metalik 3D U/oynat simgesi, mavi-mor neon yörünge, Dünya/uzay arka planı ve “UMUT TV” yazısı olan daha önce onaylanmış yatay/dikey uyumlu görseldir. Bu oturumda Library ve konuşma dosyaları tarandı; tam bu görselin ikili dosyası bulunamadı. Bulunan `Neon Mavi Canlı TV Yayını.png` farklı, dikey CANLI TV afişidir ve onaylı UMUT TV uzay görselinin yerine kullanılmamalıdır. Mevcut Canvas SplashView da onaylı görselin birebir karşılığı değildir.
- Tam görsel dosyası yeniden erişilebilir olduğunda, dosya pikselleri değiştirilmeden drawable/asset olarak eklenecek.
- SplashView Canvas çizimi kaldırılıp aynı bitmap/image resource kullanılacak.
- TV Box yatay, tablet yatay/dikey ve telefon dikey ekranlarında kırpmadan fitCenter/letterbox yaklaşımı uygulanacak.
- Görsel entegrasyonu yapılmadan splash tamamlandı denmeyecek.

## Derleme ve test
- Bu değişiklikler için GitHub Actions APK derlemesi tetiklendi. En son kaynak değişiklikleri: EPG eşleştirme, EPG kapsam logu, TV zap-only overlay/focus yönetimi.
- Build run sonucu ve APK artifact'i henüz doğrulanmış değil. En son run, branch'in güncel HEAD commit'i üzerinden kontrol edilmeli.
- Derleme başarısı gerçek X96 Max / Android 9 kumanda testi yerine geçmez.
- EPG için cihaz testinde Star TV ve Show TV referans olarak korunmalı; TRT Haber, A Haber, A Para, NTV, Kanal D, ATV, TRT Çocuk, TRT Haber, Habertürk, Bengü Türk, CNBC-e, Haber Global, FB TV, Çiftçi TV, TRT World, TRT Genç, İlke TV ve Spacetoon gibi feed kataloğunda bulunan kanallar ayrıca denenmeli.
- FreeEPG'de gerçek program kaydı olmayan kanallar için veri uydurulmayacak. Uygulamanın logundaki eşleşme sayısı ile FreeEPG kanal kataloğunun gerçek kapsamı ayrı raporlanacak.

## Korunacak sınırlar
- Kanal sırası, kategori üyeliği, yayın URL'leri, alternatif yayınlar, Media3/ExoPlayer ve mevcut mobil/tablet yerleşimleri bu iş kapsamında gereksiz yere değiştirilmemeli.
- Sadece istenen TV Box zap görünümü ve onaylı görsel entegrasyonu yapılmalı.
