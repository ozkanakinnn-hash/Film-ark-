# Kurtarma kaydı — "Noir Sinema 2.0" tasarımından önceki duruma dönüş

Yeni tasarım uygulanmadan önceki uygulama, GitHub'da ayrı bir dalda saklanıyor:

- **Dal:** `kurtarma/tasarim-oncesi`
- **Commit:** `1c221a0` ("Slim CLAUDE.md to cut per-turn context…", 29 Kasım 2026'daki `main`)

Bu dal silinmediği sürece eski tasarım her zaman geri getirilebilir.

## Claude'a nasıl söylenir
"Tasarımı kurtarma kaydına geri döndür" demen yeterli. Claude şunlardan birini yapar:

1. **Tamamen geri dönmek (önerilen, geçmişi korur):** yeni tasarım commit'lerini `git revert` ile geri alan
   yeni bir commit oluşturur. Katalog güncellemeleri gibi sonradan gelen başka değişiklikler kaybolmaz.
2. **Yalnızca arayüz dosyalarını eski haline getirmek:**
   `git checkout kurtarma/tasarim-oncesi -- app/src/main/java/com/example/ui app/src/main/java/com/example/MainActivity.kt app/src/test`
   ve `app/src/main/res/font` klasörünü silmek.

## Elle (bilgisayarında)
```bash
git fetch origin kurtarma/tasarim-oncesi
git diff origin/kurtarma/tasarim-oncesi -- app/src/main   # neler değişmiş, bak
git checkout -b eski-tasarim origin/kurtarma/tasarim-oncesi   # eski hali ayrı dalda aç
```

Not: `versionCode`/uygulama kimliği bu tasarım değişikliğinde değişmedi; geri dönüş mağaza sürümünü etkilemez.

## Telefondaki sürüm (Neon Sinema öncesi)
Kullanıcının telefonundaki sürüm de ayrı bir dalda saklanıyor:

- **Dal:** `kurtarma/telefon-surumu`
- **Commit:** `92b25d2` ("Sinematik sonuç kartı…"; bilet ana sayfa, altın-kızıl palet, gömülü fragman oynatıcısı)

O hale dönmek için: "Telefon sürümüne geri döndür" demen yeterli; aynı yöntemlerle (önce `git revert`,
gerekirse yalnızca `app/src/main` dosyaları) `kurtarma/telefon-surumu` dalından geri alınır.

## Neon Sinema (Aralık 2026)
Geçerli tasarım: kullanıcının "Neon Sinema" görsel paketi (`branding/neon-paket/`). Yalnızca koyu tema,
neon fuşya / bordo / petrol palet, yeni logo ve simgeler, afişli karar çarkı. Ayrıntılar `CLAUDE.md`'de.
