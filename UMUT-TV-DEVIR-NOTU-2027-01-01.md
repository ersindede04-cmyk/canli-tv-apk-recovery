# UMUT TV — Devam / Devir Notu
Tarih: 2027-01-01

Bu dosya, UMUT TV Android uygulaması geliştirmesine başka bir ChatGPT hesabından devam edebilmek için hazırlanmıştır. Dosyayı yeni hesaba sohbet eki olarak yükleyin.

## Kullanıcının çalışma tercihleri
- Kullanıcı Android telefondan çalışıyor.
- Terminal, komut satırı, script çalıştırma, Codespaces ve karmaşık teknik işlemler istemiyor.
- APK'yı asistanın mümkün olduğunca doğrudan üretmesini, başarılı derlemeden sonra gerçek indirme bağlantısı vermesini istiyor.
- Derleme veya test yapılmadıysa yapılmış gibi söylenmemeli. APK bağlantısı uydurulmamalı.
- Kullanıcı Türkçe, doğrudan ve adım adım yönlendirme istiyor.

## Proje bilgileri
- GitHub deposu: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
- Branch: feature/tivimate-interface-redesign
- Android proje klasörü: independent-player
- Paket adı: com.canlitv.independent
- Hedef sürüm: 1.8.53
- versionCode: 77
- Ana Java dosyası: independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java
- Android ayarları: compileSdk 35, targetSdk 35, minSdk 23, Android Gradle Plugin 8.7.3, Java 17, Gradle 8.9.

## 1.8.53 için eklenenler (henüz derlenip doğrulanmadı)
- Android TV Box tam ekran oynatmada DPAD_UP önceki kanala, DPAD_DOWN sonraki kanala geçecek şekilde bağlam duyarlı tuş davranışı.
- Program+ / Program− tuşlarıyla kanal değiştirme.
- Normal menü, kategori ve kanal listesi gezinmesinin korunması.
- Açılış logosunun yatay/dikey ekranlara uygun, modern UMUT TV tasarımıyla yenilenmesi.
- Media3 Android 9 tamponlama ayarlarının iyileştirilmesi.
- Mobil, tablet ve Android TV Box uyumluluğunun korunması hedefleniyor.

## GitHub Actions derleme sorunu
- Workflow: .github/workflows/independent-apk.yml
- Workflow ID: 473869714
- Son bilinen run: 53107671019 (run #407), attempt 2 de başarısız.
- Job ID: 164478242462.
- Job hiçbir adıma başlamadan başarısız olmuş; adım listesi boş (steps: []). APK artifact oluşmamış.
- Önceki bazı run'lar da aynı şekilde runner/job başlamadan başarısız olmuş.
- Bu nedenle eldeki kanıt kaynak kodda Gradle hatası olduğunu göstermiyor; GitHub Actions çalıştırma altyapısı sorunu olasılığı daha yüksek.
- Eski başarılı sürüm 1.8.48 / versionCode 72'dir. Bu sürüm 1.8.53 diye sunulmamalı.

## Yeni alternatif: Codemagic
- 2027-01-01 tarihinde GitHub branch'ine Codemagic yapılandırması eklendi.
- Dosya: codemagic.yaml
- Dosya bağlantısı: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/blob/feature/tivimate-interface-redesign/codemagic.yaml
- Bu yapılandırma UMUT TV 1.8.53 debug APK derlemesini, paket/sürüm doğrulamasını ve artifact olarak dışa aktarmayı tanımlar.
- Eklenen commit: 01897c3631ad951f6e5f65cfc0b667405fb6e348
- Yapılandırma dosyası GitHub üzerinden tekrar okunarak doğrulandı.
- Henüz Codemagic üzerinde gerçek derleme çalıştırılmadı; dolayısıyla APK oluşmuş değil.

## Codemagic'te devam adımları
1. Kullanıcı Codemagic kayıt/giriş ekranında.
2. Codemagic hesabını oluşturup GitHub bağlantısı kurmalı.
3. Yalnızca canli-tv-apk-recovery deposuna erişim izni vermeyi tercih etmeli; gereksiz tüm depolara erişim vermemeli.
4. Codemagic projesi oluştururken GitHub deposu olarak ersindede04-cmyk/canli-tv-apk-recovery seçilmeli.
5. Branch olarak feature/tivimate-interface-redesign seçilmeli.
6. Codemagic YAML yapılandırmasını algılaması ve umut-tv-android-debug workflow'unu göstermesi beklenir.
7. Derleme başlatılmalı. Başarılı olursa artifact listesinden .apk dosyası indirilir.
8. Kullanıcı ekran görüntüsü gönderirse hangi seçeneğe basacağı / hangi metni yazacağı Türkçe ve basitçe anlatılmalı. Kullanıcıya terminal komutu yazdırılmamalı.

## Önceki başarılı derleme referansı
- UMUT TV v1.8.48, versionCode 72.
- GitHub Actions run ID: 53102865802.
- Artifact ID: 18386923237.
- SHA256: 9f02441a99e2bb282a971b9393814d834b9c992ac47886ebb83d31f5245c742d.
- Bu eski sürüm yalnızca referanstır; kullanıcı özellikle istemedikçe güncel APK diye önerilmemeli.

## Uygulama geliştirme notları
- Hedef cihazlar: X96 Max Plus Android 9 TV Box, tablet ve Android telefon.
- Bilinen sorun: 3–4 kanal değişiminden sonra Android ana ekrana atma; kanal geçişleri 5–6 saniye sürebiliyor ve siyah ekran görülebiliyor. Logcat/test verisi henüz yok.
- YouTube kanalları: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET. TLC/DMAX ölçeklemesinde farklılıklar var; tam ekranda sol kenarda küçük boşluk ve DMAX'te merkezleme farkı gözlenmiş. Keyfi piksel kaydırması yapmadan aspect ratio/fit davranışı incelenmeli.
- 33 kanal logosu; kanal adları hemen görünmeli, logolar arka planda yüklenmeli, seçilen satır anında vurgulanmalı.
- Açılışta kategori listesi ve kanal sayıları gecikiyor. İstenen: kategori yapısını hemen gösterme, son başarılı liste/sayıları önbellekten açma, arka planda yenileme ve sayıları yumuşak güncelleme.
- EPG açılış durumları: “ŞİMDİ YAYINDA – Kanal seçin”; “Türkiye EPG verisi yükleniyor”; “EPG hazır – Kanal seçin”.

## Devam ederken önemli kural
Önce Codemagic ekranındaki mevcut adımı kullanıcı ekran görüntüsünden tespit et. Kullanıcıya tek seferde yalnızca o ekranda yapması gereken işlemi söyle. Derleme başarılı olmadan APK indirme bağlantısı verme.

## Ek — X96 Plus / Amlogic TV Box geri bildirimi ve kaynak düzeltmeleri
- Kullanıcı X96 Plus (Amlogic) üzerinde kanal geçişlerinde çökme ve Program +/- ile görünür liste sırasından sapma bildirdi.
- Kaynakta görünür liste kategori sıralaması ile ham kanal dizisi farklıydı. Kumanda geçişi artık görünür sıralama, kategori, favoriler ve arama filtresiyle aynı listeyi kullanır. Kanal + sonraki, kanal - önceki; medya ileri/geri de aynı yönde eşlendi.
- WebView renderer sonlanmasında eski/yok olmuş oynatıcıyı yeniden kullanmamak ve yerel oynatıcı görünürlüğünü geri yüklemek için koruma eklendi. Bu, çökme nedeninin kesin teşhisi veya çözümünün doğrulanması değildir.
- Değişiklikler 1.8.53 / 77 hedef dalında. Henüz derlenmedi, X96 Plus üzerinde test edilmedi. Codemagic ile derleme ve cihaz testi bekleniyor. Çökme sürerse cihaz hata kaydı veya kullanıcı gözlemiyle araştırılmalı.
