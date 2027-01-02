# UMUT TV 1.8.88 – Başarılı Çalışma Kaydı ve Yeni Referans

**Tarih:** 2 Ocak 2027  
**Sürüm:** 1.8.88  
**Version Code:** 112  
**Paket:** `com.canlitv.independent`  
**Dal:** `feature/tivimate-interface-redesign`

## 1. Sonuç ve kullanıcı doğrulaması

UMUT TV 1.8.88 sürümünde yapılan ekran ölçeklendirme düzenlemesi, kullanıcı tarafından HONOR 400 cihazında kontrol edildi ve çok olumlu değerlendirildi.

Kullanıcının doğrudan geri bildirimi:

> “Ekran orantılama mükemmel olmuş bu kadar beklemiyordum.”

Bu geri bildirim, 1.8.88'in ekran ölçeklendirmesi açısından başarılı olduğunu gösteren gerçek cihaz kullanım sonucudur. Bu nedenle **1.8.88, ekran ölçeklendirmesi için yeni başarılı referans sürümüdür.**

## 2. Korunacak ekran davranışları

- 1.8.76 sürümünde başarılı bulunan dikey ve yatay video ölçeklendirme davranışı korunmalı.
- Dikey ve yatay kullanımda görüntü gereksiz kenar boşlukları bırakmadan ekrana doğru oturmalı.
- Sonraki sürümlerde düzeltilen dikey menü üst konumu korunmalı; menü metinleri ve kontroller Android durum çubuğu/batarya simgeleriyle çakışmamalı.
- Menü için ayrılan üst boşluk, video alanının ölçümünü veya tam ekran ölçeklendirmesini bozmamalı.
- Yeni geliştirmelerde bu davranışlar geriye dönük test edilmeli. Başarılı ölçeklendirme yeniden bozulmamalı.

## 3. 1.8.88 derleme ve teslimat kaydı

GitHub Actions çalışması başarıyla tamamlandı:

- **Workflow run:** [53303694710](https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/actions/runs/53303694710)
- **Sonuç:** `completed / success`
- **Commit:** `f1ccdefd6009b0cde051a95015a976de9ae9afaa`
- **Commit mesajı:** Improve Turkish EPG broadcaster alias normalization
- **APK artifact:** `UMUT-TV-debug-APK-v1.8.88-code112`
- **Kaynak artifact:** `UMUT-TV-source-v1.8.88-code112`

GitHub Actions kayıtlarında APK ve kaynak ZIP artifact'larının ikisi de mevcut ve süresi dolmamış olarak doğrulandı. Bu kayıt derlemenin başarıyla tamamlandığını doğrular; gerçek cihaz geri bildirimi ise yukarıdaki ekran ölçeklendirme değerlendirmesidir.

## 4. EPG durumu – henüz kullanıcı tarafından test edilmedi

1.8.88 kapsamında Türk yayıncı adları için EPG alias normalizasyonu üzerinde çalışma yapıldı. Ancak kullanıcı, bu sürümün EPG bilgisini henüz kontrol etmediğini belirtti.

Bu nedenle aşağıdaki noktalar **henüz doğrulanmış kabul edilmemelidir**:

- NOW, ATV, Kanal D, Show TV, Star TV, TRT 1 ve TV8 gibi kanallarda doğru program eşleşmesi.
- Alt bilgi şeridinde mevcut program adı, saatleri, açıklaması ve sonraki program bilgilerinin doğru görünmesi.
- EPG verisi sonradan yüklendiğinde bilgi şeridinin güncellenmesi.
- EPG'siz görünen kanalların gerçekten veri içermemesi ile kanal eşleştirme hatalarının birbirinden ayrılması.

EPG değerlendirmesi, kullanıcı cihazında yapılacak sonraki testten sonra ayrıca kaydedilmelidir. Derlemenin başarılı olması, EPG'nin cihazda doğru görüntülendiğinin kanıtı değildir.

## 5. Açılış ekranı

Önceki çalışmada hazırlanan cihaz türüne uygun UMUT TV açılış görselleri kullanıcı tarafından başarılı bulunmuştu. Açılış ekranı bu sürümde tamamlanmış kabul edilen görsel iyileştirmeler arasındadır. Sonraki düzenlemelerde mevcut başarılı görünüm korunmalıdır.

## 6. Sonraki geliştirmeler için bağlayıcı notlar

1. 1.8.88 ekran ölçeklendirmesi referans alınmalı.
2. 1.8.76'nın başarılı görüntü oturtma davranışı ile sonraki sürümlerde düzeltilen menü üst boşluğu birlikte korunmalı.
3. Ekran ölçeklendirmesine dokunan her değişiklik dikey ve yatay kullanım açısından ayrı değerlendirilmelidir.
4. EPG test edilmeden EPG tarafı tamamlandı veya doğrulandı olarak işaretlenmemelidir.
5. Çalışan TV Box, kumanda, oynatıcı, kanal/kategori ve açılış ekranı özellikleri gereksiz yere değiştirilmemelidir.
6. Yeni APK teslim edilmeden önce GitHub Actions sonucu ve APK/kaynak artifact'ları kontrol edilmelidir.
7. Gerçek cihaz testi ile CI derleme doğrulaması ayrı kayıtlar olarak tutulmalıdır.

---

**Durum özeti:** 1.8.88 derlemesi GitHub Actions üzerinde başarılıdır. Ekran ölçeklendirmesi kullanıcı tarafından gerçek cihazda başarılı bulunmuştur. EPG testi beklemektedir.