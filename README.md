# Makara: Ne İzlesek?

Bu akşam ne izleneceğine karar veren film ve dizi makarası. Android ve iPhone, Türkçe ve İngilizce, tek kod (Kotlin, Compose Multiplatform).

- **Makara:** cümleyi doldur, çevir, bir veto hakkın var.
- **Birlikte:** sekiz adaylı düello ya da tek telefonda iki kişilik eşleşme.
- **Keşfet:** haftanın konuşulanları, vizyon, yakında, platformlar, arama.
- **Defter:** izlenecekler, izlenenler, yıldız, not, karar geçmişi, listeler, özet, yedek.

Hesap, reklam ve takip yoktur. Bkz. [PRIVACY.md](PRIVACY.md).

## Derleme
```bash
./gradlew :app:assembleCleanDebug          # Android deneme sürümü
./gradlew :app:testCleanDebugUnitTest      # testler
cd iosApp && xcodegen generate             # iPhone projesi (macOS)
```

Katalog `tools/build_catalog.py` ile TMDB'den üretilir ve GitHub Actions'ta haftada iki kez yenilenir. Uygulamada TMDB anahtarı yoktur.

This product uses the TMDB API but is not endorsed or certified by TMDB. Platform bilgisi JustWatch'tan gelir. Platform adları sahiplerinin markalarıdır; uygulamanın onlarla bağlantısı yoktur. Yazı tipi: Sofia Sans (SIL OFL, `docs/licenses`).
