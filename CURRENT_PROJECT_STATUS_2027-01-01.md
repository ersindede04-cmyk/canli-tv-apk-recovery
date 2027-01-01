# UMUT TV — Güncel Proje Durumu ve Oturum Devam Dosyası

**Son güncelleme:** 2027-01-01  
**Repo:** `ersindede04-cmyk/canli-tv-apk-recovery`  
**Çalışma dalı:** `feature/tivimate-interface-redesign`  
**Paket:** `com.canlitv.independent`  
**Hedef sürüm:** **1.8.46 / versionCode 70**  
**Bu belge:** Yeni ChatGPT oturumlarında önce okunması gereken güncel durum kaydıdır.

> Bu belge kaynak kodunda yapılan değişiklikleri, kullanıcı geri bildirimlerini, bilinen sorunları, doğrulama durumunu ve kaldığımız son adımı kaydeder. Kaynak koduna commit atılmış olması, APK'nın başarıyla derlendiği veya gerçek cihazda test edildiği anlamına gelmez.

---

## 1. En son durum — 1 Ocak 2027

### Hedef sürüm 1.8.46 / Code 70

Aşağıdaki iki kategori menüsü düzeltmesi hedef sürüme işlendi:

1. **YouTube tam ekranında kategori menüsüne erişim:** YouTube oynatımı sırasında sol kanal çekmecesi açıldığında kategori başlığı görünür kalmalı; akordiyon genişletildiğinde yatay kategori şeridi de görünmelidir.
2. **YouTube'dan normal kanala dönüş:** YouTube modu kapatıldığında gizlenmiş kategori başlığı ve kategori şeridi normal oynatıcıya geri yüklenmelidir. Bu geri yükleme, WebView nesnesi zaten null olsa bile çalışmalıdır.

İkinci düzeltme `stopYouTubeWebView()` içinde şu sırayla uygulanmıştır: özel tam ekrandan çıkış, otomatik gizleme zamanlayıcısını iptal, `youtubePlaybackActive=false`, kategori başlığını görünür yapma, `updateCategoryAccordionVisibility()` çağrısı ve ancak bundan sonra WebView null kontrolü.

**İlgili kaynak commit'leri:**
- İlk kategori çekmecesi düzeltmesi: `e470040cb92e3c63ee15ebe94a1593b5d78b1b95`
- Son kategori geri yükleme düzeltmesi: `0691778a1643dde5b18a5157c21595a3e82df9a3`
- Sürüm/Gradle: `5992e7bc07ef9c1d3debf2ce2eacaa8f41263bf4`
- Build workflow: `5062303a3508be1f8dd767e05338c12cba1b338c`
- Dokümantasyon güncellemeleri: PROJECT_TODO `91a16fee42d2658d3a371f9830625793c7eaf902`; NEXT_SESSION_HANDOFF `3233a1a1327c7b8d05d0e7c56ec24807b740ba2c`; SESSION_LOG `c96ab3677fe903ce933f599d205b5799ffe7fbd1`; CHATGPT_CONTINUITY `4fa72223adac01a49e99d0f38b074c0a6b389fba`.

### APK derleme durumu

- GitHub Actions workflow run: **53099610649**, run no. **374**.
- Başlık: `Build independent APK`.
- Run sayfası: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/actions/runs/53099610649
- Head commit: `5062303a3508be1f8dd767e05338c12cba1b338c`.
- Java 17, Android SDK, Gradle 8.9 ve toolchain doğrulaması tamamlandı.
- Son gözlenen durum: **Build debug APK = in_progress**; paket/sürüm doğrulaması, kaynak ZIP ve artifact yükleme adımları henüz başlamamıştı.
- Son sorgulamada run `in_progress` idi, artifact listesi boştu ve GitHub run güncelleme zamanı 2027-01-01 06:18:26Z olarak kalmıştı.
- İş adımı 35 dakika timeout ile tanımlı. GitHub log indirme denemesi o anda 404 BlobNotFound döndürdü; bu yüzden gerçek Gradle hata satırları elde edilemedi.
- **Önemli: 1.8.46 APK'nın üretildiği, doğrulandığı veya indirilebilir olduğu henüz teyit edilmedi. APK artifact ID yoktur. Eski APK bağlantısı 1.8.46 diye paylaşılmamalıdır.**

Workflow dosyası `.github/workflows/independent-apk.yml`:
- `gradle --no-daemon --stacktrace assembleDebug`
- Çıktı beklenen yolu: `independent-player/app/build/outputs/apk/debug/app-debug.apk`
- AAPT ile `com.canlitv.independent`, versionCode `70`, versionName `1.8.46` doğrulaması.
- Artifact adı: `UMUT-TV-debug-APK-v1.8.46-code70`
- Kaynak arşivi: `UMUT-TV-source-v1.8.46-code70`

**Bir sonraki oturumda yapılacaklar:**
1. Önce bu run'ın son durumunu, job adımlarını ve artifact listesini tekrar sorgula.
2. Run hâlâ aynı adımda kalmışsa GitHub Actions sayfasını ve job loglarını yeniden incele; erişilebilir log varsa gerçek Gradle hatasını teşhis et.
3. Workflow run başarısız/timeout olmuşsa, mevcut workflow_dispatch tetikleme desteğini kullanarak veya workflow dosyasını düzelterek yeni build başlat. Sadece başarısız job rerun aracı in-progress job için uygun değildir.
4. Gerekirse build yapılandırmasını iyileştir; rastgele kaynak kodu değiştirme. Örneğin Gradle daemon kapalı, stacktrace açık, 35 dakika timeout zaten mevcut.
5. Başarılı build sonrasında package/version doğrulamasını ve artifact adını kontrol et; artifact'i indir, ZIP'ten APK'yı çıkar, dosya boyutunu ve SHA-256 değerini doğrula.
6. Yalnızca dosyanın gerçek yolu aktif çalışma ortamında doğrulandıktan sonra indirme bağlantısı ver.
7. Gerçek telefon/tablet/Android TV Box testi yapılmadıysa bunu açıkça belirt.

---

## 2. Uygulamada birikmiş geliştirmeler

### YouTube canlı yayın kanalları
Altı kanalın resmi YouTube canlı yayın sayfaları uygulama içi WebView üzerinden çalışacak şekilde ele alındı:
- CNN Türk
- Sözcü TV
- TLC
- DMAX
- Akit TV
- TVNET

Kritik koruma:
- CNN Türk ve Sözcü TV için resmi `/live` kanal adresini genel `embed/live_stream?channel=` adresine dönüştürme hatası tespit edilmişti. Düzeltme, resmi `/live` adresini WebView'e vermek ve YouTube gerçek video kimliğine yönlendirirse tam video ID'sini embed etmektir.
- Çalışan TLC, DMAX, Akit TV ve TVNET rotaları kanıt olmadan değiştirilmemeli.
- Yayınların uygulama içinde açılması isteniyor; yayıncı web sitesine yönlendirme çözüm sayılmaz.
- Kullanıcı önceki testlerde CNN Türk ve Sözcü TV'nin uygulama içinde açılmadığını bildirmişti; kaynak düzeltmesi yapıldı ancak gerçek cihazda ses/görüntü doğrulaması ayrıca gereklidir.

### Kanal çekmecesi / otomatik gizleme
- YouTube oynatımında sol kenarda kanal çekmecesi tutamacı erişilebilir kalır.
- Tutamaçla kanal listesi açılır.
- Yaklaşık 8 saniye etkileşim olmazsa çekmece kapanır.
- Dokunma/kaydırma ve D-pad odak hareketi zamanlayıcıyı yeniler.
- Kanal seçildiğinde çekmece kapanır ve seçilen kanal oynatılır.
- YouTube özel tam ekran katmanı uygulama kanal tutamacı/çekmecesini örtmesin diye özel tam ekran açılış-kapanışında bu görünümler decor ile kendi ebeveynleri arasında taşınır ve geri yerleştirilir.

### Ekran ölçeklendirme
- FIT / CROP / STRETCH (Sığdır / Kırp / Esnet) seçeneği YouTube WebView oynatımına da açıldı.
- Seçim HTML video öğesine uygulanır ve mevcut ekran modu tercihiyle saklanır.
- TLC ve DMAX için kullanıcı geri bildirimi: Sığdır/Kırp eşlemesi ters değil; tam ekranda sol tarafta az boşluk kalıyor, DMAX tam ortalanmıyor. Rastgele piksel offset veya genel CSS transform uygulanmamalı. Kanal bazlı, responsive çözüm araştırılmalı.
- Diğer dört YouTube kanalının ölçeklendirmesi bozulmamalı.

### Android TV Box
- TV Box'ta YouTube oynatımında ekran modu kontrolü otomatik kontrol gizleme sonrasında da görünür ve odaklanabilir kalacak şekilde istisna eklendi.
- D-pad odak, OK/Back, kumanda ile çekmece ve tam ekran kontrollerine erişim gereklidir.
- Odak durumu, seçili kanal durumundan ayrı görsel olarak ayırt edilmelidir.

### Arayüz / görsel kalite
- Kanal satırlarında RippleDrawable basılma/ışık izi eklendi.
- TV D-pad odak durumu ayrı çerçeve/yükselme efektiyle gösterilir.
- Ana kategori kartlarında emoji/metin yerine Canvas tabanlı çizim ikonları kullanılır. Örnekler: Ulusal Türk bayrağı, Spor futbol topu, Sinema klaket; diğer kategorilere konuya uygun ikonlar.
- Önceki tasarım hedefleri: profesyonel çıkış simgesi, kanal logoları, kanal değişiminde doğru logo gösterimi, seçili kanal satırının anında belirgin vurgulanması.
- 33 kanal logosunun tamamlanması ve doğru eşleştirilmesi takip edilmesi gereken tasarım kapsamındadır.

---

## 3. Bilinen hatalar / açık işler

| Konu | Mevcut durum | Sonraki işlem |
|---|---|---|
| YouTube tam ekranında kategori başlığı açılmıyor | Kaynak düzeltmesi 1.8.46'ya işlendi; build ve cihaz testi bekliyor | Altı kanalın her birinde sol çekmece → kategori başlığı → kategori seçimi test et |
| YouTube'dan normal kanala geçince kategori menüsü kayboluyor | `stopYouTubeWebView()` içinde görünürlük geri yükleme düzeltmesi işlendi | YouTube → normal HLS/Media3 → YouTube geçişini tekrarla |
| APK build adımında ilerleme yok | Run 53099610649 son gözlemde in_progress; log erişimi 404 verdi; artifact yok | Run/job güncel durumunu sorgula; log erişimi açılırsa Gradle hatasını bul; gerekirse workflow_dispatch ile yeniden derle |
| TLC tam ekranda sol boşluk | Kullanıcı gözlemi; henüz doğrulanmış düzeltme yok | WebView video/container ölçülerini analiz et; sabit offset kullanma |
| DMAX merkez hizası | Kullanıcı gözlemi; henüz doğrulanmış düzeltme yok | Kanal bazlı responsive yatay/dikey merkezleme |
| Telefon/tablet/TV Box uyumluluğu | Responsive ve kumanda desteği geliştirme kapsamı; gerçek cihaz kabul testi yapılmadı | Her cihaz sınıfında test matrisi |
| Altı YouTube kanalında gerçek yayın sesi/görüntüsü | Kaynak rotaları düzenlendi; son kullanıcı cihaz doğrulaması gerekli | Reklam öncesi/sonrası ve canlı yayın sırasında ses/görüntü kontrolü |
| 33 kanal logosu / dinamik logo | Önceki geliştirmeler var; tüm logo eşleştirmeleri ayrıca denetlenmeli | Eksik/yanlış logoları envanterle, kaynakları doğrula |
| Seçili kanal satırı | Anlık belirgin vurgu isteniyor | Seçili durum ve D-pad focus birbirinden ayrı kalmalı |

---

## 4. Cihaz kabul testi matrisi

### Telefon
- Altı YouTube kanalında yayın açılıyor mu (ses + görüntü)?
- Reklam öncesi, reklam sonrası ve canlı yayın esnasında sol kanal çekmecesi açılıyor mu?
- Kategori akordiyonu ve yatay kategori şeridi çalışıyor mu?
- YouTube → normal kanal → YouTube geçişinde kategori kontrolleri geri geliyor mu?
- Dikey/yatay yön değişiminde ekran taşması veya sabit boşluk var mı?

### Tablet
- Yatay ve dikey yönlerde video/çekmece oranı uygun mu?
- Kategori kartları ve kanal listesi okunabilir, dokunulabilir mi?
- YouTube özel tam ekranı doğru alanı kaplıyor mu?
- Kategori görünürlüğü geçişlerde korunuyor mu?

### Android TV Box
- D-pad ile kanal tutamacı, çekmece, kategori akordiyonu ve kanal satırları erişilebilir mi?
- Odak vurgusu görünür ve seçili kanal vurgusundan farklı mı?
- OK/Back ve tam ekran geçişleri doğru mu?
- Ekran modu kontrolü otomatik gizlemeden sonra da erişilebilir mi?

**Build başarısı cihaz uyumluluğunu kanıtlamaz.** Gerçek cihaz/emülatör testleri kullanıcı tarafından yapılmalı ve sonuçları bu dosyaya eklenmelidir.

---

## 5. Sürüm geçmişi / bağlam

- v1.8.40 / code64: CNN Türk ve Sözcü TV resmi YouTube /live rota düzeltmesi; build run 53084360661 başarılıydı (önceki dönem). Bu, 1.8.46'nın yerine geçmez.
- v1.8.41 / code65: YouTube kanal çekmecesi tutamacı ve 8 saniye otomatik gizleme.
- v1.8.42 / code66: Altı YouTube kanalında ortak WebView /live davranışı; YouTube için FIT/CROP/STRETCH.
- v1.8.43 / code67: YouTube özel tam ekranında kanal tutamacı/çekmece katmanını üstte tutma düzeltmesi.
- v1.8.44 / code68: Kanal satırlarında Ripple ve D-pad odak efekti; Canvas kategori ikonları.
- v1.8.45 / code69: YouTube tam ekranında sol çekmece açıkken kategori başlığı/şeridini görünür tutma.
- **v1.8.46 / code70:** v1.8.45 kategori çekmecesi düzeltmesi + YouTube'dan normal kanala dönüşte kategori görünürlüğünü geri yükleme. APK build henüz doğrulanmadı.

---

## 6. Oturum devam kuralı

Yeni oturum açıldığında:
1. Önce bu dosyayı oku.
2. Ardından `NEXT_SESSION_HANDOFF.md`, `PROJECT_TODO.md`, `SESSION_LOG.md` ve `CHATGPT_CONTINUITY.md` dosyalarındaki daha eski ayrıntıları incele.
3. GitHub Actions run 53099610649 ve branch'in güncel HEAD durumunu kontrol et; bu dosyadaki build durumu eski kalmış olabilir.
4. Kullanıcıya tamamlanmamış işi tamamlanmış gibi anlatma.
5. Yeni hata veya kullanıcı testi sonucu geldiğinde bu dosyayı, SESSION_LOG ve NEXT_SESSION_HANDOFF dosyalarını güncelle.
6. Her APK paylaşımından önce build sonucu, package/version, artifact ve indirilen dosya doğrulamasını yap.
7. Çalışan altı YouTube kanal rotasını ve normal Media3/HLS oynatımı gereksiz yere değiştirme.

**En son kaldığımız iş:** 1.8.46 / Code 70 için GitHub Actions build adımının neden ilerlemediğini tespit edip APK'yı başarıyla oluşturmak, paket/sürümünü doğrulamak ve artifact indirme bağlantısını sağlamak.
