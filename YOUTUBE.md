# YouTube uygulama içi oynatma — teşhis ve yapılacaklar

Son güncelleme: 31.12.2026
Depo: `ersindede04-cmyk/canli-tv-apk-recovery`
Dal: `feature/tivimate-interface-redesign`

## Amaç

TLC, DMAX, CNN Türk ve Sözcü TV canlı yayınlarını uygulama içinde oynatmak. Harici tarayıcıya veya YouTube uygulamasına yönlendirme kalıcı çözüm olarak kabul edilmez. YouTube kalite menüsünün görünmesi tek başına başarılı oynatma sayılmaz; gerçek görüntü ve ses birlikte doğrulanmalıdır.

## Bilinen gözlemler

- TLC ve DMAX denemelerinin bazılarında ses geliyor ancak video siyah kalıyor.
- YouTube arayüzü ve kalite seçenekleri görüntülenebiliyor; buna rağmen video karesi ekrana gelmeyebiliyor.
- Kök neden henüz kanıtlanmadı. Olası inceleme alanları WebView/Chromium video yüzeyi, donanım hızlandırma, codec çözümleme ve cihazın Android System WebView sürümüdür.
- Mevcut WebView ayarlarının bulunması sorunun çözüldüğünü kanıtlamaz.
- HLS/Media3 oynatma hattı bu teşhis sırasında değiştirilmemelidir.

## Uygulama içi canlı yayın adresleri

| Kanal | YouTube canlı yayın adresi |
|---|---|
| TLC | https://www.youtube.com/channel/UCFRlf6tcfcWl1R1yQvR1IrA/live |
| DMAX | https://www.youtube.com/channel/UCuEgo07zsZr_FTcNTETRS5Q/live |
| CNN Türk | https://www.youtube.com/channel/UCV6zcRug6Hqp1UX_FdyUeBg/live |
| Sözcü TV | https://www.youtube.com/channel/UCOulx_rep5O4i9y6AyDqVvw/live |

## Teşhis planı

- [ ] WebView console mesajlarını ve JavaScript hatalarını kaydet.
- [ ] WebChromeClient medya/console callback'lerini, WebView render-process kaybını ve ilgili hata callback'lerini kaydet.
- [ ] Ses ve görüntü durumunu birbirinden bağımsız kaydet: ses başladı mı, video frame geldi mi, siyah ekran devam etti mi?
- [ ] Android System WebView ve Chrome sürümlerini, Android sürümünü, cihaz modelini ve GPU bilgisini test kaydına ekle.
- [ ] Donanım hızlandırma ve video surface davranışını kontrollü karşılaştır; tek seferde yalnızca bir değişkeni değiştir.
- [ ] TLC, DMAX, CNN Türk ve Sözcü TV adreslerini aynı cihaz/aynı uygulama sürümünde ayrı ayrı dene.
- [ ] Telefon, tablet ve Android TV Box sonuçlarını ayrı kaydet.
- [ ] Tam ekran kategori paneli ve TV kumandası D-pad/Back davranışlarının YouTube oynatma ekranıyla çakışmadığını doğrula.
- [ ] Gerekirse Umay Multi TV referans APK'sının YouTube oynatıcı yaklaşımını teknik olarak incele; kodu doğrudan kopyalama, lisans ve uyumluluğu değerlendir.
- [ ] Gerçek cihazda ses ve görüntünün birlikte çalıştığını doğrula; doğrulanmayan yöntemi çözüm olarak işaretleme.

## Test kayıt şablonu

Her test için şu bilgileri yaz:

- Tarih / saat:
- Uygulama sürümü ve commit:
- Cihaz modeli:
- Android sürümü:
- Android System WebView / Chrome sürümü:
- Kanal:
- Yayın adresi:
- Ses: başladı / başlamadı
- Görüntü: geldi / siyah / takılıyor
- Kalite menüsü: var / yok
- WebView console veya render hatası:
- Kullanılan tek değişken / yapılan değişiklik:
- Sonuç ve tekrar edilebilirlik:

## Korunacak sınırlar

- HLS/Media3 oynatım kodunu YouTube teşhisi için değiştirme.
- Harici tarayıcı veya YouTube uygulamasına yönlendirmeyi başarı olarak sayma.
- YouTube oynatma erişim/politika kısıtlarını aşmaya çalışma.
- API anahtarları, oturum çerezleri, token veya kişisel erişim bilgilerini depoya commit etme.
- Fiziksel cihaz testi olmadan YouTube oynatımını tamamlandı olarak işaretleme.

## Güncel durum

YouTube siyah ekran / yalnızca ses sorunu açık. Henüz kök neden doğrulanmadı ve gerçek cihazda başarılı ses+görüntü testi kaydı bulunmuyor.
