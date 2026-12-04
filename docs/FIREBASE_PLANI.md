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
5. Ücretsiz Spark planı başlangıç için yeterli; Cloud Functions için **Blaze** (kullandıkça öde) gerekir —
   aylık bütçe uyarısı (ör. 5 $) kurulmalı.

---

## 2. Mimari

| Parça | Kullanım |
|---|---|
| Firebase Auth | Film Gecesi: **anonim giriş** (hesap açmadan). Topluluk: **Google ile giriş** zorunlu (moderasyon için kimlik) |
| Cloud Firestore | Odalar, oylar, konular, yorumlar, şikâyetler |
| App Check (Play Integrity) | Yalnız gerçek uygulamadan istek |
| Cloud Functions | Oda süresi dolunca silme, kazananı hesaplama, şikâyet sayısı eşiğinde gizleme |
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

- Kazanan **sunucuda** (Cloud Function) hesaplanır; çark animasyonu bu sonuca göre çizilir (mevcut kural:
  animasyon her zaman gerçek kazananla aynı).
- Oda 24 saat sonra otomatik silinir. Kişisel veri: yalnız takma ad.
- Güvenlik kuralı özeti: yalnız üyeler okur; herkes yalnız kendi `votes/{uid}` belgesini yazar;
  `pool` ekleme oda `lobby` durumundayken ve kişi başı ≤3.

## 4. Topluluk (eski Forum)

App Store kılavuzu 1.2 ve Play UGC politikası için yayına çıkmadan ÖNCE şunlar zorunlu:
- Google ile giriş, kullanım koşulları onayı
- Her gönderi/yorumda **Şikâyet et** ve **Kullanıcıyı engelle**
- Küfür/spoiler filtresi (istemci + Cloud Function), şikâyet eşiğinde otomatik gizleme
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
2. Film Gecesi: oda oluştur/katıl, havuz, oylama, kazanan (Functions), Robolectric + Firestore emülatör testleri.
3. Topluluk: giriş, okuma, yazma + şikâyet/engelleme/filtre; moderasyon hazır olmadan yazma açılmaz.
4. Gizlilik metinleri ve mağaza formları.
