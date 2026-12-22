# CLAUDE.md

**Makara: Ne İzlesek?** — film/dizi karar uygulaması. Eski "Ne İzlesek?" Android uygulamasının yerini aldı (eski kod git geçmişinde, commit `94aba48`).

## Temel bilgiler
- Paket ve bundle kimliği `akin.ai5` (yayından sonra değişmez), Kotlin paketi `akin.makara`. Sürüm yalnızca `gradle.properties` içinde (`APP_VERSION_*`); her Play yüklemesinde kod artar.
- Compose Multiplatform: ekranların ve mantığın tamamı `shared/src/commonMain`. `app/` Android kabuğu, `iosApp/` Swift kabuğu (XcodeGen; `.xcodeproj` ve `Info.plist` depoya girmez).
- Bütün metinler `i18n/Strings.kt` içinde Türkçe + İngilizce; yeni metin iki dilde yazılır.
- Kullanıcı verisi `user.json` (`UserState`), kotlinx.serialization. Alan eklerken varsayılan değer ver, alan adını değiştirme (veri kaybı).
- Yedek `makara-backup` v1; `Backup.kt` eski `ne-izlesek-backup` dosyalarını da okur. Geri yükleme birleştirir, silmez.

## Komutlar (LC_ALL=C.UTF-8 şart: Türkçe test adları)
```bash
./gradlew :app:testCleanDebugUnitTest :app:lintCleanDebug
./gradlew :app:compileAdsDebugKotlin :shared:compileKotlinIosArm64
SHOTS=/tmp/shots SHOT_LANG=tr ./gradlew :app:testCleanDebugUnitTest --rerun --tests '*ShotsTest'   # ekran görüntüleri (--rerun şart, yoksa önbellekten gelir)
python3 tools/store_shots.py /tmp/shots                                                 # mağaza görselleri
KEYSTORE_PATH=… STORE_PASSWORD=… KEY_PASSWORD=… ./gradlew :app:bundleCleanRelease          # imzalı AAB
```
- Gradle daemon'u UTF-8 olmadan başlamışsa "Failed to create MD5 hash" hatası çıkar: `./gradlew --stop`, LC_ALL ver, `app/build/intermediates/built_in_kotlinc/cleanDebugUnitTest` klasörünü sil.
- Android SDK: `platforms;android-36.1`. Maven Central 429 verirse Google aynasını (`maven-central.storage-download.googleapis.com`) init betiğiyle öne al.
- Gerçek cihaz yerine: `android-ci.yml` yayın APK'sını emülatörde, `ios-build.yml` iPhone sürümünü simülatörde uçtan uca dener; görüntüler günlükte `IMG:` satırlarında (base64 JPEG).

## Katalog
- `tools/build_catalog.py` → `shared/src/commonMain/composeResources/files/catalog.json` (elle düzenleme). `weekly-catalog.yml` Pazartesi ve Cuma çalışır, `TMDB_TOKEN` sırrını kullanır, `check_catalog.py` geçmezse yazmaz. Uygulama dosyayı `main` dalından indirir: değişiklik main'e girmeden telefonlara ulaşmaz.
- TMDB dizilerinde korku/romantik/gerilim türü yoktur; anahtar kelimeden türetilir. Açık cinsellik ve uç şiddet (`EXPLICIT_*`) alınmaz.
- Uydurma veri yok: puan TMDB puanıdır (IMDb deme), "bu hafta konuşulan" TMDB trend listesidir. TMDB logosu ve atıf metni Ayarlar'da kalmalı, logo değiştirilmez.
- Platformlar yalnızca adla yazılır; logo ve marka rengi yok.

## Tasarım
- Renkler `ui/theme/Theme.kt`: çam yeşili zemin, makara sarısı `lamp` (ekranda tek ana eylem), domates `signal` (yalnız veto, imleç, uyarı). Açık ve koyu tema; renk sabiti yazma, `LocalPalette` kullan.
- Yazı: Sofia Sans Extra Condensed başlık, Sofia Sans metin. Emoji yok; simgeler `Icons.kt`.
- Makara (`Reel.kt`): 6 pencere, afişler alttan geçerken değişir; `SpinPlan` kazananı imlecin altına getirir. Kazanan her zaman `AppState.draw` sonucudur.
- Yeni hareket `LocalReduceMotion`'a uymalı. 320 dp genişlik + 1,3 yazı ölçeğinde (`ShotsTest.small`) taşma olmamalı.
- `testTag`'ler testlerin, emülatör denemesinin ve XCUITest'in ortak adıdır; değiştirirsen üçünü de güncelle.

## Reklam
`clean` türünde SDK yoktur (yayınlanan). `ads` türü ve `iosApp/project.ads.yml` hazırdır; açmadan önce `docs/REKLAM.md` (TMDB ticari lisansı şart). Karar anında reklam gösterilmez.

## Yayın
- Play metni `store/play/magaza-metni.md`, App Store metni `iosApp/magaza/metin.json`, web sayfaları `store/web` (yayın yeri Butcee deposu `gh-pages` dalı, `makara/` klasörü; göndermek için kullanıcı izni gerekir).
- iPhone: `ios-magaza.yml` (durum | kimlik | magaza) ve `ios-release.yml` (imzalı yükleme). İkisi de incelemeye göndermez; gönderen tek betik `asc_gonder.py` (yalnızca kullanıcı açıkça isteyince, Butcee deposundaki `makara-ios.yml` ile).
- Anahtar deposu, şifre, `.p8` depoya girmez.
