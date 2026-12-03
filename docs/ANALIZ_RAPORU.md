# Ne İzlesek? — Mevcut Durum Analizi ve Dönüşüm Planı

Tarih: 3 Aralık 2026 · Dal: `noir-on-phone` (= `ccr-b7740440-2g58b3`, son commit 29f110f)
Bu rapor kodu değiştirmeden hazırlandı. Rakamlar doğrudan koddan sayıldı.

---

## 1. Kısa özet

Uygulamanın çekirdeği sağlam: karar çarkı doğru çalışıyor (iğnenin durduğu dilim her zaman seçilen film),
VS düellosu, veto, İzlenecekler, yedekleme ve haftalık katalog güncellemesi var. 106 test ve lint temiz.

Asıl sorunlar **görsel değil yapısal**:

1. **Aynı bilgi 3 yerde:** istatistikler Profil + Geçmiş + İstatistik ekranlarında ayrı ayrı.
2. **Profil ekranı aşırı yüklü** (1.416 satır): izlenenler, favoriler, İzlenecekler, notlar, widget, kayıtlı
   kararlar, istatistik — hepsi tek kaydırmada.
3. **Filtre ekranı çok uzun:** 12 ayrı filtre grubu, "Hızlı" ve "Gelişmiş" iki sekme, ayrı bir ekran.
4. **Ana sayfada tekrar:** "Öne Çıkanlar" = Popüler sekmesinin ilk filmleri; "Şu An Popüler" / "Popüler
   Diziler" çarkları da yine aynı listeler.
5. **Tasarım dili kodda sabitlenmemiş:** 460 yerde elle yazılmış yazı boyutu (28 farklı değer), 333 yerde elle
   yazılmış renk (210 farklı değer), 21 farklı köşe yuvarlaklığı.
6. **Forum içi boş:** 6 başlık "Yakında" etiketiyle duruyor; konu açılamıyor.

---

## 2. Mevcut mimari

| Katman | Durum |
|---|---|
| Dil / UI | Kotlin + Jetpack Compose, tek Activity, `Screen` enum ile durum tabanlı gezinme (15 ekran) |
| Durum | `DecisionViewModel` (958 satır, 88 fonksiyon/akış) — her şeyi tek ViewModel yönetiyor |
| Veritabanı | Room v5 (`watched_movies`, `custom_wheel_lists`, `saved_decisions`), 1→5 migrasyonlar |
| Tercihler | SharedPreferences: tema, hareket, zevk profili (veto türleri), İzlenecekler, favoriler, ilk kullanım |
| Katalog | 53 elle seçilmiş + 400 üretilmiş film + 200 dizi (TMDB). Haftalık `catalog.json` (GitHub), ETag, doğrulama, yerel yedek |
| Afişler | Yalnız `image.tmdb.org`; APK'da anahtar yok. Coil (bellek+disk önbellek), boyutlu istek (w92/w342/w780) |
| Paylaşım KMP | `:shared` modülü (model, katalog, örnekleme, arama) iOS'a hazır; iOS uygulama hedefi yok |
| Sunucu | **Yok.** Hesap, oda, forum için arka uç bulunmuyor |

### Ekranlar ve gezinme
- **Alt menü (5):** Ana Sayfa · Yakında · Popüler · Diziler · Forum
- **Ana sayfadan açılanlar:** Filtre → Çark, VS Düello, Özel Listeler, Geçmiş, İstatistik, Profil, Ayarlar, Arama
- **Katmanlar:** Sonuç kartı (tür sahnesi), film detayı, paylaşım menüsü, 9:16 hikâye (FLEX)

### Çalışan ve korunacak iş mantığı
- **Çark:** `WheelPoolSampler` 12 dilim örnekler (zevk ağırlıklı), kazanan çizilen dilimlerden seçilir, açı aynı.
- **Veto:** türü zevk profiline yazar → sonraki çarklarda ağırlık düşer; çarkta veto hakkı sınırlı.
- **İzlenecekler:** SharedPreferences; Profil'de "İzledim"e taşıma.
- **VS:** 5 tur, seri sayacı, kilit (hemen şampiyon yap), tür filtresi, şampiyon hikâye kartı (1080×1920 PNG).
- **Yedek:** JSON dışa/içe aktarma, birleştirerek geri yükleme.

---

## 3. Sorun listesi (öncelik sırasıyla)

### A. Tekrarlanan içerik ve özellikler
| Tekrar | Nerede | Öneri |
|---|---|---|
| Tür istatistik paneli | Profil, Geçmiş, İstatistik | Yalnız **Sinema Günlüğüm → İstatistik** sekmesinde |
| İzleme grafiği | Profil, İstatistik | Aynı yere |
| Popüler filmler | Öne Çıkanlar, Popüler sekmesi, "Şu An Popüler" çarkı | Ana sayfada yalnız 6–8 seçilmiş film + "Tümü →" Popüler sekmesine |
| Paylaşım yolları | Paylaşım menüsü, FLEX, şampiyon kartı, poster PNG | Tek "Paylaş" menüsü, içinde "Hikâye kartı" seçeneği (kısmen var) |
| Kayıtlı kararlar | Ana sayfa altı, Geçmiş, Profil | Ana sayfada en fazla 3 son karar; tamamı Günlük'te |

### B. Kalabalık ekranlar
- **Ana sayfa:** 9 bölüm (selam, tür çipleri, çark kartı, Öne Çıkanlar, Sana Özel, 5 "Başka yollar" satırı, Geçmiş).
- **Filtre:** ruh hâli, tür, platform, yıl, puan, ses (dublaj/altyazı), içerik türü, kült kategori, özel listeler,
  akıllı çarklar, hızlı/gelişmiş sekmeler. İlk kez açan biri için çok fazla.
- **Profil:** 1.416 satırlık tek ekran.

### C. Eksikler (isteğinle karşılaştırınca)
- Film detayında **"İzledim"** ve **"Benzer filmler"** yok (`SimilarMoviesSection` yalnız çark sonucunda kullanılıyor).
- VS'de **kazanan animasyonu** zayıf (şampiyon kartı direkt geliyor).
- Yükleme/boş/hata ekranları her listede ayrı ayrı ve tutarsız.
- Paletteki **koyu bordo #401020** henüz yok; slogan "Karar verme. Eğlenceyi başlat." hiçbir yerde yok.

### D. Kullanılmayan / gereksiz kod
- `BlurredPosterBackdrop`: son revizyonda (tam ekran afiş) kullanım dışı kaldı.
- `GenrePosterCard`: 4 stil var, yalnız `neonbilet` kullanılıyor (diğer 3'ü yalnız gradle ayarıyla).
- `CinematicRevealEffects.kt` (669 satır): yalnız küçük bir başlık bandı ve tür eşleme için kullanılıyor;
  asıl sahne `GenreRevealOverlay` + `ResultCardScene`'de. Sadeleştirilebilir.
- Alt menüde "Forum" içerik vermiyor (görüntüleme bile değil, yalnız başlık listesi).

### E. Teknik borç
- Tek dev ViewModel → yeni özellikler eklendikçe büyüyecek. Ekran başına küçük ViewModel'lere bölünmeli
  (iş mantığı değişmeden, yalnız taşıma).
- Tasarım ölçüleri sabit değil (bkz. özet 5). Önce **tasarım belirteçleri** gerekli, yoksa her ekran yine
  farklı görünür.

---

## 4. Önerilen yeni yapı

### Alt menü (5 sekme korunur)
**Ana Sayfa · Yakında · Popüler · Diziler · Topluluk** ("Forum" → "Topluluk" önerilir)

### Ana sayfa (yeni sıra, 7 bölüm)
1. Logo + profil simgesi (arama ve ayarlar profil menüsüne)
2. "Bu gece ne izlesek?" + slogan
3. **Büyük karar çarkı** (ana sayfada canlı, posterli; "Çevir" → filtre alt paneli)
4. **Sana Özel** (büyük yatay posterler)
5. **Keşfet / Oyunlar:** Film Kaydırmaca (VS) · Bunu Niye İzledim? · Özel çarklarım
   (· Arkadaşlarla Film Gecesi — arka uç hazır olunca)
6. **Popüler'den seçmeler** (6–8 film, coverflow) + "Tümü →"
7. **İzlenecekler** veya son kararlar (en fazla 3)

Kaldırılacak/taşınacak: tür çipleri (filtre paneline), istatistik girişi (Günlük'e), akıllı popüler çarklar
(Keşfet altında tek satır).

### Sinema Günlüğüm (Profil yerine)
Sekmeler: **İzlenecekler · İzlediklerim (puan + not) · Favoriler · Geçmiş kararlar · İstatistik**
Veto listesi ve ayarlar sağ üst menüde. Mevcut veriler aynen kullanılır, yalnız sunum değişir.

### İlk kullanım (3 kısa adım)
1. Film mi, dizi mi, ikisi mi?
2. Sevdiğin 3 tür (büyük ikonlu kartlar)
3. Kullandığın platformlar
→ Seçimler çark havuzunun varsayılanı olur. "Daha önce izlediklerini seç" ekranı isteğe bağlı olarak
Ayarlar'a taşınır. Ruh hâli, dublaj/altyazı, yıl, puan → filtre panelinde "Daha fazla".

### Karar çarkı
- Filtre ekranı yerine **alt panel**: üstte 3 hızlı seçim (tür, platform, süre), altında "Daha fazla filtre".
- Çark, sonuç kartı, veto, algoritma aynen korunur.

### Film detayı
Büyük afiş + **İzledim** + **Benzer filmler** eklenir; Veto, İzleneceklerime Ekle, Paylaş, Fragman kalır.

### Tasarım sistemi (Aşama 2)
- `NeonTokens`: renk (palet + #401020), 6 yazı ölçeği, 4 köşe değeri (8/14/18/28), 3 boşluk ölçüsü,
  3 animasyon süresi (180/300/450 ms), 3 afiş boyutu.
- Ortak bileşenler: `NeonButton` (birincil/ikincil/tehlike), `PosterCard`, `SectionHeader`, `EmptyState`,
  `ErrorState`, `LoadingState`, `GlassPanel` (kontrollü).
- Neon ışıma yalnız birincil eylem ve seçili öğede.

---

## 5. Sunucu gerektiren özellikler — teknik gereksinimler

Sahte veriyle gösterilmeyecek. Hepsi için önce senin kararın gerekiyor.

| Özellik | Gerekenler | Tahmini iş |
|---|---|---|
| **Film Savaşı** (Öncelik 1) | Sunucu gerekmez — mevcut VS'nin turnuva hâli (4/8/16 film, eleme ağacı, final, paylaşım kartı) | Küçük–orta, hemen yapılabilir |
| **Arkadaşlarla Film Gecesi** (Öncelik 2) | Arka uç (Firebase/Supabase), anonim veya hesaplı giriş, oda kodu + davet bağlantısı, gerçek zamanlı oylama, oda süresi dolunca silme, PRIVACY.md + Play veri güvenliği formu güncellemesi | Büyük. Not: eski "Ortak Oda" sunucusuz olduğu için kaldırılmıştı |
| **Akıllı Öneri** (Öncelik 3) | Sunucu gerekmez: ruh hâli + tür + zevk profili → mevcut katalogdan eşleşme | Orta |
| **Sinema Günlüğüm** (Öncelik 4) | Sunucu gerekmez; Room'a "kullanıcı puanı" alanı (v6 migrasyonu, veri kaybı yok) | Orta |
| **Paylaşılabilir sonuçlar** (Öncelik 5) | Sunucu gerekmez; mevcut PNG üreticileri ortak şablona alınır | Küçük–orta |
| **Topluluk** | Arka uç + moderasyon (şikâyet, engelleme, filtre, iletişim — App Store 1.2) | Büyük; şimdilik görüntüleme modunda kalmalı |

---

## 6. Uygulama planı

| Aşama | İçerik | Risk |
|---|---|---|
| 1 | Bu rapor | — |
| 2 | Tasarım belirteçleri + ortak bileşenler; ekranlar bunlara taşınır (görünüm aynı kalır) | Düşük |
| 3 | Yeni ana sayfa + 3 adımlı ilk kullanım | Orta (testler güncellenir) |
| 4 | Film detayı (İzledim, Benzer filmler) + afiş sisteminin kalan ekranları (Yakında, Sana Özel, arama, Günlük) | Düşük |
| 5 | Çark filtre alt paneli + Film Savaşı turnuvası + kazanan animasyonu | Orta |
| 6 | Sinema Günlüğüm (Profil+Geçmiş+İstatistik birleşimi), Popüler/Yakında/Diziler/Topluluk düzeni | Orta |
| 7 | Film Gecesi ve Topluluk için arka uç tasarım belgesi (karar sonrası) | — |
| 8 | Tüm testler, lint, düşük cihaz performansı, erişilebilirlik, ekran görüntüleri, APK | — |

Her aşama ayrı commit; her aşamadan önce geri dönüş noktası (etiket). Veritabanı sıfırlanmaz,
migrasyonlar yalnız ekleme yapar.

---

## 7. Senden karar bekleyenler

1. **Film detayı afişi:** Son isteğinle afiş kartı kenardan kenara kaplıyor. Yeni metinde "arkasında bulanık
   versiyonu + ince neon çerçeve" var. Hangisi? (Öneri: tam genişlik afiş kalsın, bulanık arka plan yalnız
   afişin altındaki bilgi alanında atmosfer olarak.)
2. **Forum → Topluluk** adı değişsin mi?
3. **Film Gecesi / Topluluk için arka uç:** Firebase mi, Supabase mi, yoksa şimdilik ertelensin mi?
   (Hesap ve gizlilik metni değişikliği gerektirir.)
4. **İlk kullanım:** "İzlediklerini seç" ekranı tamamen Ayarlar'a mı taşınsın, yoksa 3 adımdan sonra isteğe
   bağlı 4. adım olarak mı kalsın?
5. Referans tasarım görseli bu mesajda gelmedi; elimdeki `branding/neon-paket/` panolarını esas alıyorum.
   Yeni bir görsel varsa gönder.
