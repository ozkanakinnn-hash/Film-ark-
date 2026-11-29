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
