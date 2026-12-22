# Reklamları açma

Şu anki yayında reklam SDK'sı uygulamaya hiç girmez. Banner, yerel ve geçiş reklamı kodu hazırdır.

## Önce yapılması gerekenler
1. **TMDB ticari lisansı.** Ücretsiz TMDB anahtarı yalnızca ticari olmayan kullanım içindir; reklamlı uygulama ticari sayılır (themoviedb.org, API, ticari kullanım başvurusu). JustWatch verisi de TMDB üzerinden aynı koşula bağlıdır.
2. AdMob'da Android ve iPhone uygulamalarını ayrı ayrı oluştur; her biri için banner, yerel ve geçiş birimi aç.
3. AdMob, Gizlilik ve mesajlaşma bölümünde GDPR onay mesajını yayımla (kod UMP formunu gösterir).
4. `PRIVACY.md` ve `store/web`, Play Veri güvenliği formu, App Store App Privacy ve `iosApp/iosApp/PrivacyInfo.xcprivacy` dosyasını güncelle.
5. Geliştirici sitesinin köküne `app-ads.txt` koy.

## Android
`gradle.properties` içindeki dört `ADMOB_*` değerini doldur, sonra `./gradlew :app:bundleAdsRelease`. Değer boşsa derleme durur. `adsDebug` her zaman Google'ın test reklamlarını gösterir; kendi reklamına dokunma.

## iPhone
`iosApp/project.ads.yml` içindeki TEST kimliklerini gerçekleriyle değiştir, `xcodegen generate --spec project.ads.yml`. `ios-release.yml` içindeki `xcodegen generate` satırına da aynı `--spec` eklenir. IDFA istenmez.

## Yerleşim kuralları (kodda)
- Banner: Defter sekmesinin altında. Yerel: Keşfet'te her üç rafta bir, "Reklam" etiketiyle.
- Geçiş: yalnızca sekme değişince, Makara sekmesine geçerken asla. Açılıştan 3 dk sonra, en az 10 dk arayla, oturumda en çok 2, ilk iki karardan önce hiç (`InterstitialGate`).
- Makara, sonuç, düello ve eşleşme ekranlarında reklam yoktur.
- `UserState.adsRemoved` doğruysa hiçbiri gösterilmez. Reklamla birlikte tek seferlik "Reklamsız" satın alma eklenmesi önerilir; satın alma kodu henüz yoktur.
