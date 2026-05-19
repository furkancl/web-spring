# Gazi BnB — Backend

Gazi BnB tatil rezervasyon platformunun Spring Boot tabanlı backend servisi. Kullanıcı yönetimi, JWT doğrulama, ilan oluşturma (resim DB'de saklanır), rezervasyon ve favori işlemlerini sağlar.

> Frontend repo: [gazi-bnb (React)](https://github.com/atillaertas1/gazi-bnb)

> Bu monorepo yapısında frontend klasörü: `../frontend`

---

## Hızlı Başlangıç

### Gereksinimler

| Araç | Sürüm |
|------|-------|
| Java JDK | 21+ |
| Maven | wrapper var (`./mvnw`), kurulum gerekmez |
| PostgreSQL | 14+ |

### 1) Veritabanını hazırla

PostgreSQL'de boş bir veritabanı oluştur (varsayılan adı `airbnb`):

```sql
CREATE DATABASE airbnb;
```

### 2) Bağlantı ayarları

Veritabanı ayarları env değişkenleriyle override edilebilir. Varsayılanlar `src/main/resources/application.properties` içinde:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/airbnb}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME:postgres}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD:}
```

Windows PowerShell’de şifreyi terminalden vererek çalıştırmak için:

```powershell
$env:SPRING_DATASOURCE_PASSWORD="KENDI_SIFREN"
./mvnw.cmd spring-boot:run
```

Alternatif (daha kalıcı): `application-local.properties` ile **local profile** kullan.

- [src/main/resources/application-local.properties.example](src/main/resources/application-local.properties.example) dosyasını kopyalayıp `application-local.properties` yap
- Kendi Postgres ayarlarını oraya yaz
- Profile’ı aktif ederek çalıştır:

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
./mvnw.cmd spring-boot:run
```

> Tablolar Hibernate tarafından otomatik oluşturulur (`spring.jpa.hibernate.ddl-auto=update`). Manuel SQL çalıştırmana gerek yok.

### 3) Çalıştır

```bash
./mvnw spring-boot:run
```

Windows için:

```bat
mvnw.cmd spring-boot:run
```

Servis `http://localhost:8080` üzerinde dinler. İlk açılışta tablolar oluşur.

### 4) Build (jar üretmek için)

```bash
./mvnw clean package -DskipTests
java -jar target/vacation-booking-system-0.0.1-SNAPSHOT.jar
```

---

## Önemli Yapılandırma Notları

| Property | Açıklama | Varsayılan |
|----------|----------|------------|
| `app.jwt.secret` | JWT imzalama anahtarı (Base64, en az 32 byte) | Geliştirme için sabit |
| `app.jwt.expiration-ms` | Token ömrü (ms) | `7200000` (2 saat) |
| `spring.servlet.multipart.max-file-size` | Yüklenebilir maksimum resim boyutu | `10MB` |

**Üretime alırken `app.jwt.secret`'i environment variable ile geç:**

```bash
APP_JWT_SECRET=$(openssl rand -base64 48) ./mvnw spring-boot:run
```

---

## Mimari

```
src/main/java/com/shadowfax/vacationbookingsystem/
├── VacationBookingSystemApplication.java   # Giriş noktası
├── controller/                             # REST endpoint'ler
│   ├── UserController.java
│   ├── ListingController.java
│   ├── ReservationController.java
│   └── UserFavoriteController.java
├── service/                                # İş kuralları
│   ├── UserService.java
│   ├── ListingService.java
│   ├── ReservationService.java
│   ├── UserFavoriteService.java
│   ├── UserDetailsImp.java                 # Spring Security için kullanıcı yükleme
│   └── JWTService.java                     # Token üretimi / doğrulama
├── repository/                             # Spring Data JPA
├── model/                                  # JPA entity'ler
│   ├── User.java
│   ├── Listing.java                        # Resim DB'de (bytea, lazy)
│   ├── Reservation.java
│   ├── UserFavorite.java
│   ├── Location.java                       # @Embeddable
│   └── UserPrincipal.java                  # UserDetails impl
├── security/
│   ├── SecurityConfig.java                 # JWT filter chain, CORS, public route'lar
│   └── JwtFilter.java                      # Her istekte token doğrulama
└── serializer/
    └── BlobSerializer.java
```

### Veri Modeli

| Tablo | Açıklama |
|-------|----------|
| `users` | Kullanıcı kayıtları, BCrypt'li şifre |
| `listings` | İlanlar; resim `image_data` (BYTEA) ve `image_content_type` kolonlarında |
| `reservations` | Rezervasyonlar; userId + listingId |
| `user_favorites` | Kullanıcı favorileri |

Tüm tablolarda `created_at` ve `updated_at` Hibernate `@CreationTimestamp` / `@UpdateTimestamp` ile otomatik yönetilir.

---

## API Referansı

Tüm endpoint'ler `http://localhost:8080` ön ekiyledir. Yetki gerektiren çağrılarda header:

```
Authorization: Bearer <jwt-token>
```

### Kimlik Doğrulama

| Metod | Path | Açıklama | Yetki |
|-------|------|----------|-------|
| POST | `/api/users/register` | Yeni kullanıcı kaydı | Public |
| POST | `/api/users/login` | Login, JWT token döner | Public |
| GET  | `/api/users/current` | Oturum açan kullanıcı bilgisi | Auth |
| GET  | `/api/users/{userId}` | Belirli kullanıcı | Auth |
| PUT  | `/api/users/{userId}` | Kullanıcı güncelle | Auth |
| DELETE | `/api/users/{userId}` | Kullanıcı sil | Auth |

**Örnek register:**

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"ali","email":"ali@example.com","password":"strongpass"}'
```

**Örnek login (yanıt: token string):**

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"ali","password":"strongpass"}'
```

### İlanlar

| Metod | Path | Açıklama | Yetki |
|-------|------|----------|-------|
| GET    | `/api/listings` | Tüm ilanlar | Public |
| GET    | `/api/listings/{id}` | Tek ilan | Public |
| GET    | `/api/listings/{id}/image` | İlanın resmi (binary) | Public |
| GET    | `/api/listings/user/{userId}` | Kullanıcının ilanları | Public |
| POST   | `/api/listings` | İlan oluştur (multipart) | Auth |
| PUT    | `/api/listings/{id}` | İlan güncelle | Auth |
| DELETE | `/api/listings/{id}` | İlan sil | Auth |

**İlan oluşturma (multipart):**

```bash
curl -X POST http://localhost:8080/api/listings \
  -H "Authorization: Bearer $TOKEN" \
  -F 'listing={"title":"Bodrum Villa","description":"Deniz manzaralı","category":"Beach","roomCount":3,"bathroomCount":2,"guestCount":6,"location":{"value":"TR","latitude":"37","longitude":"27"},"userId":1,"price":2500};type=application/json' \
  -F "imageFile=@./villa.jpg"
```

> Resim alanı opsiyoneldir; gönderilmezse ilan resimsiz oluşur.

### Rezervasyonlar

| Metod | Path | Açıklama | Yetki |
|-------|------|----------|-------|
| POST   | `/api/reservations` | Rezervasyon oluştur | Auth |
| GET    | `/api/reservations` | Tüm rezervasyonlar | Auth |
| GET    | `/api/reservations/{id}` | Tek rezervasyon | Auth |
| GET    | `/api/reservations/user/{userId}` | Kullanıcının rezervasyonları | Auth |
| GET    | `/api/reservations/listing/{listingId}` | İlanın rezervasyonları | Auth |
| PUT    | `/api/reservations/{id}` | Güncelle | Auth |
| DELETE | `/api/reservations/{id}` | İptal et | Auth |

### Favoriler

| Metod | Path | Açıklama | Yetki |
|-------|------|----------|-------|
| POST   | `/api/users/favorites/addFavorite` | Favori ekle | Auth |
| GET    | `/api/users/favorites/user/{userId}` | Kullanıcının favorileri | Auth |
| GET    | `/api/users/favorites/{userId}/{listingId}` | Belirli favori | Auth |
| DELETE | `/api/users/favorites/remove/{userId}/{listingId}` | Favori çıkar | Auth |

---

## Güvenlik

- **JWT (HS256)** — `JWTService` üretir, `JwtFilter` her istekte doğrular.
- **BCrypt (strength 12)** — Şifreler asla düz metin saklanmaz.
- **CORS** — Sadece `http://localhost:3000` izinli (frontend dev portu). Üretimde `SecurityConfig.corsConfigurationSource()` içinde değiştir.
- **Stateless** — Session tutulmaz; her istek token taşımalı.

---

## Yaygın Sorunlar

**`could not extract ResultSet`** — DB şeması güncel değil. `ddl-auto=update` çalıştırması için backend'i yeniden başlat.

**Login dönüyor ama korumalı endpoint'ler 401 veriyor** — Token süresi (2 saat) dolmuş olabilir. Yeniden login ol.

**CORS hatası** — Frontend `localhost:3000` dışında bir portta çalışıyor. `SecurityConfig` içindeki `setAllowedOrigins`'a portu ekle.

**Büyük resim yüklenemiyor** — `spring.servlet.multipart.max-file-size` ve `max-request-size`'ı artır.

---

## Geliştirme İpuçları

- DB query'lerini görmek için `application.properties` içinde `spring.jpa.show-sql=true` zaten açık.
- Spring Boot DevTools dahil — kaynak değişince otomatik yeniden başlatır.
- Lombok kullanılıyor, IDE'nde plugin'i kurmalısın (IntelliJ: bundled, VS Code: "Lombok Annotations Support" eklentisi).

---

## Lisans / Katkı

Bu proje akademik bir Gazi Üniversitesi web geliştirme dersi projesidir.
