# Devir notu — Noir Sinema 2.0 tasarımını telefon sürümüne taşıma (2 Aralık 2026)

> **DURUM (2 Aralık 2026, gece): TAMAMLANDI.** Aşağıdaki 7 adım uygulandı ve ardından kullanıcının isteğiyle
> tasarım **"Neon Sinema"** paketine (`branding/neon-paket/`) geçirildi: yalnızca koyu tema, neon fuşya/bordo/petrol
> palet, yeni logo/simge/açılış ekranı, afişli karar çarkı, glow/zoom/parallax/ışık patlaması efektleri.
> Noir 2.0'ın ana sayfa DÜZENİ korunuyor; RENK ve MARKA artık Neon Sinema. Güncel kurallar: `CLAUDE.md`.
> Bu not geçmiş kaydı olarak duruyor.

Bu not, yarım kalan işi yeni bir oturumda sürdürmek için yazıldı. Önce bunu oku, sonra "Kalan adımlar"a geç.

## Kullanıcının verdiği kararlar (değiştirme)
1. Tasarım dili **Noir Sinema 2.0** olacak. Mockup: `branding/yeni-tasarim/tasarim-v2.html` ve `v2-*.png`
   (yalnızca `ccr-b7740440-2g58b3` dalında var).
2. Temel, kullanıcının telefonundaki sürüm: `ccr-86f8678f-sm26xa` dalı. 35 commit; ana dala hiç birleşmemiş.
   - Alt menüdeki 5 sekme (Ana Sayfa, Yakında, Popüler, Diziler, Forum) KALACAK.
   - Sonuç kartı, veto mührü, hazır çarklar, onboarding ve ayarlar KALACAK.
3. **Ana sayfa**, benim tasarladığım Noir 2.0 düzeninde olacak. Kullanıcı: "Ana sayfa senin tasarladığın şekliyle kalabilir."
   - Sıra: üst çubuk (arama, ayarlar, profil) → "Bu akşam ne izlesek?" → Tümü/Film/Dizi çipleri
     → "Seçimi çarka bırak" kartı (Çevir) → Öne çıkanlar → Sana Özel → Başka yollar → Geçmişte ne seçtik?
   - "Başka yollar" satırları: VS Düello, Popüler filmler çarkı, Popüler diziler çarkı, Bunu Niye İzledim?,
     Özel çark listeleri, Seçim istatistiklerin.
   - Telefon sürümündeki bilet kahraman alanı, sinemaskop kartları ve hazır liste kartı ana sayfadan kalktı.
     Ana sayfada yerinde dönen çark da artık yok.
4. **Fragman YouTube'da açılacak** (`ACTION_VIEW`). Gömülü oynatıcı (`TrailerPlayerActivity`) kaldırıldı.
   `PRIVACY.md`'deki fragman metni ana daldaki haline döndürüldü.
5. APK oluşturma, kullanıcı istemedikçe yapılmaz. Kod değiştirmeden önce görsel göstermek istenebilir.

## Dallar
| Dal | Ne |
|---|---|
| `kurtarma/tasarim-oncesi` | Ana dal `1c221a0`: tasarımdan önceki durum |
| `kurtarma/telefon-surumu` | `92b25d2`: telefondaki sürüm, olduğu gibi |
| `ccr-b7740440-2g58b3` | Bu oturumun geliştirme dalı (gönderildi). Ana dala dayanan Noir 2.0 uygulaması `2e7045e`, mockuplar |
| `noir-on-phone` (YEREL, gönderilmedi) | Telefon sürümü + `origin/main` birleşimi (`8373f35`) + yarım kalan Noir 2.0 taşıması (WIP commit) |

`noir-on-phone`'daki birleştirme çakışmaları telefon sürümü lehine çözüldü. Katalog `shared/` modülünde,
`catalog/catalog.json` telefon sürümünün dosyası.

## noir-on-phone'da yapılanlar
- Tema: palet v2, Inter / Inter Display (`res/font`, Latin+Türkçe alt küme, lisans `docs/licenses/`), şekiller,
  çark dilimleri (iki noir ton, kazanan altın, sol yarı yazıları düz). `NoirComponents.kt` (+ `danger` kızıl düğme).
- Alt menü: `MainBottomBar` → `NoirBottomBar` görünümü; 5 sekme ve `bottom_nav_*` etiketleri korundu.
- Ana sayfa: `2e7045e`'deki `HomeScreen.kt` alındı, telefon parametreleri eklendi. MainActivity'den
  `contentKindFilter` geçiriliyor. Çevir düğmesinin etiketi `home_spin_filters_button`. Derleniyor.
- Öne çıkanlar şeridi, Yakında/Popüler/Diziler/Forum (`DiscoverScreens.kt`): emoji yok, sade başlık ve kartlar.
- Çark ekranı: `2e7045e` tasarımı + telefon eklemeleri (WorstWheelHeader, RezaletMeter, `showRatings`,
  kızıl "Kendi isteğinle çevir", veto mührü, RevealActions, `contentNoun`/`kindNoun`).
- Sonuç kartı (`ResultCardScene.kt`): Inter Display başlık; İzlenecek altın, Veto ve Paylaş koyu cam (köşe 18).
- Fragman: `TrailerButton` (altın "Fragmanı izle", `ACTION_VIEW`), `TrailerPlayerActivity` ve manifest
  kaydı silindi. Yeni test: `TrailerLauncherRobolectricTest`.

## Kalan adımlar
1. **Derle:** `LC_ALL=C.UTF-8 ./gradlew :app:compileDebugKotlin`. Fragman değişikliklerinden sonra henüz derlenmedi.
2. **`ExampleRobolectricTest.kt`'yi güncelle.** Önceki denemede bu değişiklik reddedildi, yani UYGULANMADI:
   - `home_ticket_duel` (2 yer) yerine: `home_screen_list` → `performScrollToNode(hasTestTag("compare_mode_button"))`,
     ardından `compare_mode_button` tıklaması.
   - "home ticket opens quick filter…" testi: `home_spin_filters_button` filtreyi açar, `compare_mode_button` COMPARE'ı açar.
   - "home smart wheels row…" testi: `home_smart_wheel_<id>` satırları var; `_title` etiketi artık yok;
     `home_worst_wheel_card` tıklanınca `spin_wheel_button` görünür.
   - "home ready lists stay collapsed…" testi: özellik ana sayfadan kalktı. Bunun yerine Tümü/Film/Dizi çip testi
     (`home_kind_chip_series` / `home_kind_chip_movies` → `vm.contentKindFilter`).
   - "home ticket wheel spins in place…" testi: filtre → çark → çevir akışıyla `reveal_watch_button`;
     İzlenecekler → profilde izlendi.
   - Ayrıca `"Karar Çarkını Çevir"` metin araması ana sayfada artık yok: `Seçimi çarka bırak` olmalı.
   - Bir test de hâlâ `Seçilen Film Vurgulandı` metnini bekliyor; artık rozet metni `Seçilen:`.
   - Küçük test ekranında aşağıda kalan öğeler için `performScrollTo()` yerine liste üzerinden `performScrollToNode` kullan.
3. **Kullanılmayan kodu temizle:** `HomeTicketHero.kt`, `WheelAndListsCard.kt`, `CinemaScopeWheelCard`,
   `WorstWheelCard`, `GoldPill`, `FilmReelWheel`. Önce testlerden ve ViewModel'den (`homeWheelMovies`,
   `onHomeWheelStopped`, `homeRevealMovie`, MainActivity'deki ana sayfa sonuç kaplaması) kullanımını kontrol et.
4. **Testleri çalıştır:** `LC_ALL=C.UTF-8 ./gradlew :app:testDebugUnitTest` ve `:shared:jvmTest`, ardından `:app:lintDebug`.
5. **Görsel kontrol:** geçici `app/src/test/java/com/example/ZzDesignShotTest.kt` → `app/build/design-shots/*.png`.
   Ana sayfa, Yakında, Popüler, Forum, çark ve sonuç kartının görüntülerini kullanıcıya gönder. Sonra testi SİL.
6. **Belgeler:** `CLAUDE.md` şu an telefon sürümünün (uzun) metni ve eski bilgiler içeriyor. Güncellenecekler:
   bilet ana sayfa, gömülü fragman, serif başlıklar → Noir 2.0, `NoirComponents`, fragman = `ACTION_VIEW`.
   Ayrıca `docs/KURTARMA.md`'yi `2e7045e`'den al ve `kurtarma/telefon-surumu` dalını ekle. `docs/ARCHITECTURE.md`
   ana daldan geldi ve telefon sürümüne göre eski.
7. **Gönder:** `noir-on-phone`'u geliştirme dalı `ccr-b7740440-2g58b3`'e birleştir. Çakışmada `noir-on-phone`
   sürümü geçerli; ağaç `noir-on-phone` ile aynı olmalı. Sonra `git push -u origin ccr-b7740440-2g58b3`.
   Force push YOK. PR yalnızca kullanıcı isterse.

## Ortam
- Bulut ortamı **Film-ark-** olmalı (Maven aynası `maven-central.storage-download.googleapis.com` gerekli).
- Android SDK: `/opt/android-sdk` (`local.properties` `sdk.dir=/opt/android-sdk`), `debug.keystore` repo kökünde.
- Gradle init betiği `~/.gradle/init.d/central-mirror.gradle`: ayna YALNIZCA `settingsEvaluated` içinde ve
  `remove` + `addFirst` ile başa eklenir. `allprojects { repositories }` bu projede hata verir.
- Yeni makinede bunlar yoksa CLAUDE.md'deki "First-time setup" adımlarını uygula.

## Bekleyen soru
Tasarım dersleri `Butcee/.claude/skills/android-compose-app/SKILL.md` becerisine eklenecekti. Başka depoya
gönderim izin sistemince reddedildi. Kullanıcı "beceriye kaydet" derse yapılacak.
