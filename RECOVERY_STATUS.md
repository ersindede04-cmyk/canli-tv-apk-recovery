# CANLI TV 3.2 - Kurtarma durumu ve devam notları

Son güncelleme: 2026-12-30

## 1. Doğrulanmış girdi

Sohbet çalışma alanında bulunan dosya:
- Dosya adı: `CANLI TV 3.2.apk+`
- Boyut: 45,659,445 bayt
- SHA-256: `eee97a187ca90bf41e8ac0c3e158a454efe359ccae6afea239c3dd0278da703f`
- ZIP bütünlük testi: başarılı
- Paket adı: `canlitvizle.turktv.mobiltvizle`
- Sürüm adı: `3.2`
- Sürüm kodu: `32`
- Minimum SDK: 24

Önceki arşiv incelemesinde paketin birden fazla APK parçası içerdiği (base APK, ARM64 ve dil/ekran yoğunluğu parçaları) ve sekiz DEX dosyası bulunduğu raporlandı. Bu ayrıntılar, APK GitHub Actions ortamına aktarılınca yeniden doğrulanmalıdır.

## 2. Depo ve iş akışı

Depo: `ersindede04-cmyk/canli-tv-apk-recovery` (Private)

Mevcut önemli dosyalar:
- `.github/workflows/apk-recovery.yml`
- `input/README.md`
- `README.md`

İş akışında tanımlanan adımlar:
1. Java 21 kurulumu.
2. Ubuntu paket yöneticisi üzerinden APKTool kurulumu.
3. JADX'ın GitHub Releases API üzerinden en güncel ZIP paketinin indirilmesi ve PATH'e eklenmesi.
4. `input/` altındaki APK/APKS/ZIP girdisinin bulunması; arşivse `base.apk` seçilmesi, yoksa ilk APK'nın seçilmesi.
5. APKTool ile manifest, kaynaklar ve smali çıktısı alınması.
6. JADX ile Java kaynaklarının çıkarılması.
7. SHA-256 ve kurtarma raporunun oluşturulması, çıktının ZIP olarak Actions artifact yüklenmesi.

Bu tanım, araçların GitHub Actions runner'ına kurulacağını ifade eder. Araçların yerel sohbet çalışma alanına kurulduğu anlamına gelmez.

## 3. Gerçekleşenler

- APK dosyası sohbet çalışma alanında bulundu ve temel dosya bütünlüğü/metadata kontrolünden geçti.
- Depodaki kurtarma iş akışı gözden geçirildi. Dosya arama adımı APK, APKS, APK+ ve ZIP uzantılarını kapsıyor.
- Depodaki `input/README.md` girdi dosyasının nereye konulacağını ve Actions artifact yolunu açıklıyor.
- GitHub Actions run ID `52663627333` için run-jobs sorgusu ve GitHub REST jobs uç noktası kontrol edildi; ikisi de sıfır job döndürdü. Bu nedenle bu çalıştırmanın hata nedeni doğrulanamadı.

## 4. Henüz yapılmayanlar / engeller

- Doğrulanmış APK henüz GitHub deposunun `input/` klasörüne yüklenmedi.
- GitHub connector üzerinden 45.6 MB ikili dosyayı doğrudan depoya aktaracak doğrulanmış bir upload işlemi mevcut araçlar arasında bulunamadı.
- Sohbet çalışma alanındaki APK üzerinde JADX/APKTool çalıştırılarak kaynak çıkarımı yapılmadı.
- GitHub Actions üzerinde başarılı bir kaynak kurtarma çalıştırması doğrulanmadı.
- Yeni APK derlenmedi ve test edilmedi.

Dosyanın sohbette mevcut olması, GitHub deposuna aktarılmış olduğu anlamına gelmez. Bu ayrım korunmalıdır.

## 5. Devam planı

1. APK'nın ikili içeriğini güvenilir bir dosya aktarım yöntemiyle deponun `input/` klasörüne koy.
2. Aktarılan dosyanın boyutunu ve SHA-256 değerini yukarıdaki doğrulanmış değerle karşılaştır.
3. GitHub Actions iş akışını çalıştır; APKTool ve JADX kurulum adımlarının başarıyla tamamlandığını loglardan doğrula.
4. APK/APKS paket yapısını ve base APK seçimini kontrol et.
5. APKTool ve JADX çıktılarının oluştuğunu doğrula; kurtarma raporunu ve artifact ZIP'i incele.
6. Decompile edilmiş kodu, kaynak dosya kaybı/obfuscation olasılığını gözeterek analiz et. Derleme için eksik Gradle proje yapısı ve bağımlılıkları ayrıca tespit edilmeli.
7. Yeni APK ancak derleme ve cihaz testi başarılı olursa teslim edildi olarak işaretlenmeli.

## 6. Teknik notlar

- APKTool ve JADX farklı işler yapar: APKTool kaynak/manifest/smali düzeyinde yeniden yapılandırma sağlar; JADX DEX bytecode'u okunabilir Java benzeri kaynaklara dönüştürür.
- JADX çıktısı birebir orijinal Java/Kotlin kaynak kodu değildir.
- Split APK paketlerinde yalnızca base APK'yı çözmek, dil/ABI/density parçalarındaki tüm kaynakları kapsamayabilir. Gerekirse her split ayrıca incelenmelidir.
- Yeniden derleme için imzalama anahtarı ve orijinal imza bilgisi ayrıca ele alınmalıdır; yeni imza orijinal imzayla aynı olmayabilir.
- Sunucu tarafı kimlik doğrulama, lisans ve abonelik denetimleri korunmalıdır.
