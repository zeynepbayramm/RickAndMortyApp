# Rick and Morty App

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore-DD2C00?logo=firebase&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-24-35D66F)

Rick and Morty evrenindeki karakterleri keşfetmek için geliştirilmiş, Kotlin ve Jetpack Compose ile yazılmış bir Android uygulaması. Her karakter, dokununca arkasını dönen bir "Portal License" kartında gösterilir. Kullanıcılar hesap açıp favorilerini ve profillerini saklayabilir.

[Ekran görüntüleri](#ekran-görüntüleri) · [Özellikler](#özellikler) · [Teknolojiler](#teknolojiler) · [Mimari](#mimari) · [Teknik ayrıntılar](#teknik-ayrıntılar) · [Testler](#testler) · [Kurulum](#kurulum)

## Ekran görüntüleri

| Ana sayfa | Karakter listesi | Kartın arka yüzü |
|:---:|:---:|:---:|
| <img src="screenshots/home.png" width="230" alt="Ana sayfa"> | <img src="screenshots/characters.png" width="230" alt="Karakter listesi"> | <img src="screenshots/card-details.png" width="230" alt="Kartın arka yüzü"> |

| Favoriler | Profil | Avatar seçimi |
|:---:|:---:|:---:|
| <img src="screenshots/favorites.png" width="230" alt="Favoriler"> | <img src="screenshots/profile.png" width="230" alt="Profil"> | <img src="screenshots/edit-profile.png" width="230" alt="Avatar seçimi"> |

## Özellikler

**Karakterler**
- Liste aşağı kaydırıldıkça sonraki sayfa kendiliğinden yüklenir.
- Arama doğrudan API üzerinden yapılır ve yazma bitince başlar.
- Karta dokununca 3D animasyonla arka yüzü açılır; tür, köken ve konum bilgileri görünür.
- Yükleme, boş sonuç ve hata durumlarının ayrı ekranları vardır. Hatada tekrar denenebilir.

**Hesap ve profil**
- E-posta ve şifreyle ya da Google hesabıyla giriş yapılır.
- Kayıt sırasında şifre kuralları yazdıkça işaretlenir.
- Kullanıcı adı ve karakter avatarı seçilebilir.

**Favoriler**
- Favoriler hesaba kaydedilir ve değişiklikler ekrana anında yansır.
- Kalp simgesi beklemeden değişir, kayıt başarısız olursa eski hâline döner.

## Teknolojiler

| Alan | Kullanılan |
|---|---|
| Dil | Kotlin |
| Arayüz | Jetpack Compose, Material 3 |
| Mimari | MVVM, ViewModel, StateFlow |
| Asenkron işlemler | Kotlin Coroutines, Flow |
| Ağ | Retrofit, OkHttp, Gson |
| Görseller | Coil 3 |
| Kimlik doğrulama | Firebase Authentication, Credential Manager |
| Veri saklama | Cloud Firestore |
| Hata takibi | Firebase Crashlytics |
| Test | JUnit 4, kotlinx-coroutines-test |

## Mimari

Uygulama MVVM yapısını izler. Ekranlar yalnızca ViewModel'in sunduğu durumu gösterir; ağ ve Firebase işlemleri kendi sınıflarında kalır.

```mermaid
flowchart LR
    UI["Compose ekranları"] -->|kullanıcı işlemleri| VM["ViewModel"]
    VM -->|UI durumu| UI
    VM --> API["CharacterApi<br/>(Retrofit)"]
    VM --> REPO["Repository sınıfları"]
    UI -->|giriş ve kayıt| AUTH["AuthRepository"]
    REPO --> AUTH
    API --> RM["Rick and Morty API"]
    AUTH --> FA["Firebase Auth"]
    REPO --> FS["Cloud Firestore"]
```

```text
com.example.rickandmortyapp
├── api          Retrofit arayüzü ve OkHttp istemcisi
├── auth         Giriş, kayıt ve şifre kuralları
├── favorites    Favorilerin Firestore'da saklanması
├── model        API ve favori modelleri
├── profile      Profil bilgileri ve avatar listesi
├── ui           Compose ekranları ve tema
├── viewmodel    CharacterViewModel, ProfileViewModel
└── MainActivity.kt
```

## Teknik ayrıntılar

**Arama.** Kullanıcı yazarken her harf için istek gönderilmez. `debounce` ile 500 ms beklenir, yeni bir harf girildiğinde süren istek iptal edilir. Böylece geç gelen eski bir cevap yeni sonuçların üzerine yazılamaz.

**Sayfalama.** Listenin sonuna yaklaşınca sıradaki sayfa istenir. Sayfa yüklenemezse mevcut liste ekranda kalır ve yalnızca o sayfa yeniden denenir.

**3D kart.** Dönüş `graphicsLayer` içindeki `rotationY` ve `cameraDistance` ile yapılır. Kart 90 dereceye geldiğinde ön ve arka yüz değişir, bu sayede yazılar ters görünmez.

**Oturum durumu.** Firebase'in oturum dinleyicisi `callbackFlow` ile Flow'a çevrilir. Profil ve favoriler bu akışa bağlıdır; hesap değişince veriler de değişir.

**Veri güvenliği.** Firestore kuralları her kullanıcıya yalnızca kendi profilini ve favorilerini açar. Kurallar [`firestore.rules`](firestore.rules) dosyasındadır.

## Testler

`CharacterViewModel` için 11 birim testi vardır. Testler sahte bir API ile çalışır, internet bağlantısı gerektirmez. Aramanın gecikmeli başlaması, eski isteklerin iptali, sayfalama ve hata sonrası yeniden deneme davranışlarını denetler.

```bash
./gradlew testDebugUnitTest
```

## Kurulum

**Gerekenler:** Android Studio, JDK 21 ve ücretsiz bir Firebase projesi.

1. Projeyi indirin:

   ```bash
   git clone https://github.com/zeynepbayramm/RickAndMortyApp.git
   ```

2. [Firebase konsolunda](https://console.firebase.google.com) `com.example.rickandmortyapp` paket adıyla bir Android uygulaması oluşturun. Google ile giriş için bilgisayarınızın SHA-1 kodunu da ekleyin. Kodu şu komutla görebilirsiniz:

   ```bash
   ./gradlew signingReport
   ```

3. Authentication bölümünde **Email/Password** ve **Google** girişini etkinleştirin.
4. Firestore veritabanı oluşturun ve `firestore.rules` içindeki kuralları yayımlayın.
5. `google-services.json` dosyasını indirip `app/` klasörüne koyun.
6. Projeyi Android Studio'da açıp çalıştırın.

`google-services.json` depoya eklenmemiştir. 2. ve 5. adımlar tamamlanmadan proje derlenmez.

## Sırada ne var?

- Hilt ile bağımlılık yönetimi
- Room ile karakterleri çevrimdışı görüntüleme
- GitHub Actions ile testleri her commit'te çalıştırma

## Kaynak

Karakter bilgileri ve görselleri [Rick and Morty API](https://rickandmortyapi.com) üzerinden alınır. Bu, öğrenme amacıyla geliştirilmiş, resmî olmayan bir hayran projesidir. Rick and Morty'nin tüm hakları sahiplerine aittir.
