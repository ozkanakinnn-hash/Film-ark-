# Firebase Planı — Arkadaşlarla Film Gecesi ve Topluluk

Karar: arka uç **Firebase** (3 Aralık 2026). Bu belge kod yazılmadan önceki teknik plandır.
Hiçbir özellik sahte veriyle "çalışıyormuş gibi" gösterilmeyecek; Firebase projesi bağlanana kadar
Topluluk görüntüleme modunda, Film Gecesi kapalı kalır.

---

## 1. Senin yapman gerekenler (bir kez)

1. https://console.firebase.google.com → yeni proje: **Ne İzlesek** (Google Analytics: **kapalı**).
2. Android uygulaması ekle: paket adı **`com.ozkanakin.neizlesek`**.
   - SHA-1: Play Console → Uygulama bütünlüğü → Uygulama imzalama anahtarı sertifikası (Google Sign-In ve App Check için).
3. `google-services.json` dosyasını indir ve bana gönder (repo'da `app/` altına konur; gizli anahtar
   içermez ama herkese açık depoya koymak istemezsen GitHub Actions secret'ı olarak da eklenebilir).
4. Konsolda aç: **Authentication** (Anonim + Google), **Firestore** (bölge: `europe-west3` Frankfurt),
   **App Check** (Play Integrity).
5. **Plan: mevcut ücretsiz Spark planı kullanılır, Blaze'e geçilmez.** Bu yüzden Cloud Functions YOK;
   sunucu işleri aşağıdaki gibi güvenlik kuralları + istemci + GitHub Actions ile yapılır (haber uygulamasındaki
   RSS botuyla aynı yöntem). İleride Blaze'e geçilirse aynı mantık Functions'a taşınabilir.

### Mevcut Firebase projesi (`haber-68a3c`) kullanılabilir mi?
Evet, aynı projeye ikinci bir Android uygulaması eklenebilir. Ancak bir projede tek varsayılan Firestore veritabanı ve
tek güvenlik kuralı dosyası olur; iki uygulamanın kuralları aynı dosyada birleşmek zorunda kalır, kotalar da paylaşılır.
**Önerim: Spark planında yeni ve ücretsiz bir proje (`ne-izlesek`)**. Yine de mevcut projeyi istersen kurallar
`rooms/`, `topics/`, `reports/`, `users/` yollarıyla haber koleksiyonlarından ayrılır ve tek dosyada yazılır.

---

## 2. Mimari

| Parça | Kullanım |
|---|---|
| Firebase Auth | Film Gecesi: **anonim giriş** (hesap açmadan). Topluluk: **Google ile giriş** zorunlu (moderasyon için kimlik) |
| Cloud Firestore | Odalar, oylar, konular, yorumlar, şikâyetler |
| App Check (Play Integrity) | Yalnız gerçek uygulamadan istek |
| Güvenlik kuralları | Kazananın geçerliliği, kişi başı oy/film sınırı, şikâyet sayacı (+1, kişi başı bir kez) |
| GitHub Actions (zamanlanmış) | Süresi dolan odaları silme (servis hesabı anahtarı repo secret'ı olarak) |
| Remote Config (isteğe bağlı) | Topluluğu uzaktan aç/kapat |

Uygulama içinde: `data/remote/` altında `FilmNightRepository`, `CommunityRepository` arayüzleri;
Firebase'e bağımlı kod yalnız bu katmanda (iş mantığı ve UI Firebase'i doğrudan görmez → iOS'ta
aynı arayüz GitLive Firebase KMP ile uygulanabilir).

---

## 3. Arkadaşlarla Film Gecesi (Öncelik 2)

Akış: Oda oluştur → 6 haneli kod + paylaşım bağlantısı → arkadaşlar katılır → herkes havuza 1–3 film ekler →
oylama (her kişi 3 oy ya da VS turnuvası) → ortak kazanan → çark animasyonu herkeste aynı sonuçla.

```
rooms/{roomCode}
  hostUid, createdAt, expiresAt (24 saat), status: lobby|voting|done, winnerId
  members/{uid}: displayName (takma ad), joinedAt
  pool/{movieId}: addedBy, addedAt          // yalnız katalogdaki id'ler
  votes/{uid}: movieIds[] (≤3)
```

- Kazanan Functions olmadan belirlenir: oylama bitince oda sahibi `winnerId`'yi yazar; kural, yazılan filmin
  `pool` içinde olmasını ve durumun `voting → done` geçişini zorunlu kılar. Hesap herkeste aynıdır (en çok oy,
  eşitlikte film id'sine göre sabit sıra), böylece her üye sonucu kendisi doğrulayabilir. Çark animasyonu bu sonuca
  göre çizilir (mevcut kural: animasyon her zaman gerçek kazananla aynı).
- Oda 24 saat sonra GitHub Actions işiyle silinir; o zamana kadar `expiresAt` geçmiş odalar uygulamada gösterilmez. Kişisel veri: yalnız takma ad.
- Güvenlik kuralı özeti: yalnız üyeler okur; herkes yalnız kendi `votes/{uid}` belgesini yazar;
  `pool` ekleme oda `lobby` durumundayken ve kişi başı ≤3.

## 4. Topluluk (eski Forum)

App Store kılavuzu 1.2 ve Play UGC politikası için yayına çıkmadan ÖNCE şunlar zorunlu:
- Google ile giriş, kullanım koşulları onayı
- Her gönderi/yorumda **Şikâyet et** ve **Kullanıcıyı engelle**
- Küfür/spoiler filtresi (istemcide), şikâyet eşiğinde otomatik gizleme: `posts/{id}/reports/{uid}` (kişi başı bir) +
  kuralla yalnız +1 artabilen `reportCount`; 3 ve üstü gizlenir
- Uygulama içi iletişim adresi, moderatör paneli (Firestore konsolu ya da basit yönetici ekranı)

```
topics/{topicId}: title, category, createdBy, createdAt, postCount
topics/{topicId}/posts/{postId}: uid, text (≤1000), spoiler: bool, createdAt, hidden: bool
reports/{reportId}: targetPath, reporterUid, reason, createdAt
users/{uid}: displayName, blockedUids[]
```

## 5. Gizlilik ve mağaza güncellemeleri

- `PRIVACY.md`: Film Gecesi'nde takma ad + anonim kimlik; Toplulukta Google hesabı adı ve gönderiler;
  saklama süreleri (oda 24 saat, gönderi silinene kadar); silme talebi yolu.
- Play **Veri güvenliği** formu ve App Store **gizlilik etiketi** güncellenir (`ios/AppStore/`).
- Karar geçmişi, notlar ve yedek dosyaları **hiçbir zaman** sunucuya gönderilmez (mevcut kural).
- Reklam/analitik SDK'sı eklenmez.

## 6. Uygulama sırası

1. `google-services.json` + bağımlılıklar (BOM 34.x: auth, firestore, appcheck-playintegrity) — APK boyutu ölçülür.
2. Film Gecesi: oda oluştur/katıl, havuz, oylama, kazanan (kurallarla doğrulanır), Robolectric + Firestore emülatör testleri.
3. Topluluk: giriş, okuma, yazma + şikâyet/engelleme/filtre; moderasyon hazır olmadan yazma açılmaz.
4. Gizlilik metinleri ve mağaza formları.
