# CANLI TV 3.2 APK kaynak kurtarma

Bu özel depo, kullanıcının sahibi olduğu CANLI TV 3.2 Android uygulamasının mevcut APK paketinden statik kaynak kurtarma, inceleme ve mümkünse yeniden derleme hazırlığı içindir.

## Mevcut durum

- Girdi APK bu sohbet çalışma alanında doğrulandı; ancak henüz deponun `input/` klasörüne aktarılmadı.
- GitHub Actions iş akışı APKTool ve JADX kurulumunu, APK/APKS/ZIP paketini seçmeyi, statik kaynak çıkarmayı ve kurtarma çıktısını artifact olarak paketlemeyi tanımlıyor.
- Kaynak çıkarma veya yeni APK derleme işlemi henüz başarıyla tamamlanmış değil.
- Ayrıntılı denetim ve devam notları: [RECOVERY_STATUS.md](RECOVERY_STATUS.md).

## Güvenlik ve kapsam

- Depo Private tutulmalıdır.
- Bu çalışma statik kaynak kurtarma ve uygulama sahibinin yetkili olduğu kod incelemesi kapsamındadır.
- Sunucu tarafındaki hesap, lisans, abonelik veya erişim kontrollerini atlatmaya yönelik değişiklik yapılmaz.
- APK'dan elde edilen kaynaklar orijinal proje kaynaklarıyla aynı kabul edilmemelidir; decompile çıktısı kayıplı ve eksik olabilir.

## İş akışı

`.github/workflows/apk-recovery.yml` dosyası GitHub Actions üzerinde Java 21, APKTool ve JADX kurulumunu yapar. APK `input/` klasörüne eklendiğinde iş akışı tetiklenir. Başarılı çalışmada kurtarma ZIP'i Actions artifact olarak yayımlanır.
