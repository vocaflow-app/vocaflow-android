# VocaFlow Android Widget

Bu ayrı Android widget projesi, yüklediğin `app.js` içindeki 1000 kelimeyi `words.json` dosyasına aktardı. Mevcut PWA dosyalarını değiştirmez.

- Mor/Aurora tasarımlı kompakt kelime kartı
- İngilizce kelime ve Türkçe anlam
- Hoparlör düğmesiyle İngilizce seslendirme
- Saatlik kelime güncellemesi
- Kelimeye dokununca mevcut VocaFlow PWA adresini açar

## APK oluşturma
Bu ZIP kaynak projedir, henüz kurulabilir APK değildir. ZIP'i GitHub deposuna `VocaFlow-Widget-Android` klasörü olarak ekle. İçindeki GitHub Actions iş akışı APK'yı bulutta oluşturacak. GitHub'da Actions sekmesinden tamamlanan çalışmanın `VocaFlowWidget-debug-apk` artifact dosyasını indirip telefona kurabilirsin.

Kurulumdan sonra ana ekranda boş alana uzun bas > Widget'lar > VocaFlow Widget. Kartı yaklaşık 2×2 boyutuna getir.

**Önemli:** PWA'n ve 1000 kelimelik `app.js` dosyan korunur; bu widget ayrı bir Android uygulaması olarak kurulur.
