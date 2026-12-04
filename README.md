# Rest Assured API Otomatik Regresyon Testi Projesi

Bu proje, **Yazılım Test Mühendisliği** dersi kapsamında **Java 17+**, **Maven**, **JUnit 5** ve **Rest Assured** kullanılarak hazırlanmış otomatik API regresyon testi otomasyon çatısıdır.

Test hedefi olarak sektörde API test otomasyonu eğitim ve portföylerinde standart kabul edilen, gerçek stateful CRUD (Oluşturma, Okuma, Güncelleme, Silme) ve token tabanlı kimlik doğrulama destekleyen **[Restful-Booker](https://restful-booker.herokuapp.com)** servisi kullanılmaktadır.

---

## Ödev Gereksinimleri Karşılama Tablosu

| Gereksinim | Projedeki Karşılığı |
|---|---|
| **Java / Maven / JUnit / Rest Assured** | `pom.xml` (Java 17+, Maven Surefire 3.5.2, JUnit 5.11.4, Rest Assured 5.5.6) |
| **HTTP Status Code Kontrolü** | Tüm testlerde `SpecFactory` ve `.statusCode(...)` ile (`200`, `201`, `403`, `404`) |
| **Response Body Değer Kontrolleri** | Hamcrest Matchers + Jackson POJO Deserialization (`assertAll`) + JSON Schema Validation |
| **X Süre Altında Cevap Kontrolü (SLA)** | Merkezi `SpecFactory` ve test bazlı `time(lessThan(...), TimeUnit.MILLISECONDS)` kontrolü |
| **GET ve POST + Request Body** | `GET /ping`, `GET /booking`, `GET /booking/{id}`, `POST /auth` (JSON body), `POST /booking` (nested JSON body) + bonus `PUT`, `PATCH`, `DELETE` |
| **Test Mühendisliği Pratikleri** | Katmanlı mimari, Service Object Pattern, Test Data Factory, veri izolasyonu ve otomatik cleanup, negatif/güvenlik testleri, Data-Driven (`@ParameterizedTest`), GitHub Actions CI |
| **Sunum Dosyası** | `docs/sunum/` klasörü |

---

## Proje Mimarisi

```text
rest-assured-regression-tests/
├── .github/workflows/
│   └── regression-tests.yml           # GitHub Actions otomatik CI/CD regresyon akışı
├── docs/sunum/                        # Sunum dosyasının (.pptx / .pdf) yükleneceği klasör
├── pom.xml                            # Maven bağımlılık ve eklenti yönetimi
└── src/test/
    ├── java/com/qa/booker/
    │   ├── base/
    │   │   └── BaseTest.java          # Global Rest Assured kurulumu ve test veri temizliği
    │   ├── client/                    # Service Object Pattern (HTTP istemcileri)
    │   │   ├── AuthClient.java
    │   │   ├── BookingClient.java
    │   │   └── HealthClient.java
    │   ├── config/
    │   │   └── ConfigManager.java     # config.properties ve -D parametre yönetimi
    │   ├── data/
    │   │   └── BookingDataFactory.java # Dinamik ve izole test verisi üretimi
    │   ├── model/                     # JSON Serialization / Deserialization POJO sınıfları
    │   │   ├── AuthRequest.java
    │   │   ├── AuthResponse.java
    │   │   ├── Booking.java
    │   │   ├── BookingDates.java
    │   │   ├── BookingIdResponse.java
    │   │   └── CreateBookingResponse.java
    │   ├── spec/
    │   │   └── SpecFactory.java       # Ortak RequestSpecification & ResponseSpecification
    │   └── tests/                     # JUnit 5 Regresyon Test Paketleri
    │       ├── HealthCheckTest.java
    │       ├── AuthTest.java
    │       ├── BookingGetTest.java
    │       ├── BookingPostTest.java
    │       └── BookingLifecycleRegressionTest.java
    └── resources/
        ├── config.properties          # Base URL, kimlik bilgileri ve SLA süresi
        ├── simplelogger.properties    # Konsol log yapılandırması
        └── schemas/                   # JSON Schema kontrat doğrulama şemaları
            ├── auth-response-schema.json
            ├── booking-schema.json
            └── create-booking-response-schema.json
```

---

## Test Senaryoları

| Test Sınıfı | HTTP Metodu & Endpoint | Kapsanan Kontroller | Etiketler |
|---|---|---|---|
| `HealthCheckTest` | `GET /ping` | `201 Created`, body `"Created"`, SLA cevap süresi | `@smoke`, `@regression` |
| `AuthTest` | `POST /auth` (JSON body) | Geçerli girişle token üretimi + JSON Schema; hatalı şifre ile `"Bad credentials"` negatif testi | `@auth`, `@regression` |
| `BookingGetTest` | `GET /booking`, `GET /booking/{id}` | Tüm kayıtları listeleme, ID ile detay + JSON Schema, query param filtreleme, olmayan ID için `404` negatif testi | `@get`, `@regression` |
| `BookingPostTest` | `POST /booking` (JSON body) | Yeni rezervasyon oluşturma + POJO eşitlik + JSON Schema + 3 veri setli `@ParameterizedTest` | `@post`, `@regression` |
| `BookingLifecycleRegressionTest` | `POST → GET → PUT → PATCH → DELETE → GET` | Uçtan uca CRUD yaşam döngüsü, yetkisiz silmede `403 Forbidden` güvenlik testi, silme sonrası `404` doğrulaması | `@e2e`, `@regression` |

---

## Kurulum ve Çalıştırma

### Gereksinimler
- **Java JDK 17** veya üzeri (JDK 21 önerilir)
- **Apache Maven 3.9+**
- İnternet bağlantısı (`https://restful-booker.herokuapp.com` erişimi için)

### Komutlar

```bash
# 1. Tüm regresyon testlerini çalıştır
mvn clean test

# 2. Yalnızca Smoke testlerini çalıştır
mvn test -Dgroups=smoke

# 3. Yalnızca Uçtan Uca (E2E) CRUD yaşam döngüsü testini çalıştır
mvn test -Dgroups=e2e

# 4. Cevap süresi SLA eşiğini çalışma zamanında değiştir (örn. 3000 ms)
mvn test -Dmax.response.time.ms=3000

# 5. Testleri çalıştırıp HTML Surefire raporu üret
mvn clean test surefire-report:report-only
```

HTML rapor şu konumda oluşturulur: `target/reports/surefire.html`

---

## Kullanılan Mühendislik Pratikleri

- **Service Object Pattern (`client/`):** HTTP istek detayları test sınıflarından ayrıştırılarak kod tekrarı önlendi.
- **Specification Pattern (`SpecFactory`):** Ortak header'lar (`Content-Type`, `Accept`), `baseUri`, status code ve SLA cevap süresi doğrulamaları merkezileştirildi.
- **POJO Serialization/Deserialization:** Ham string JSON yerine Jackson ile tip güvenli Java sınıfları kullanıldı.
- **Contract Testing (JSON Schema Validation):** API yanıtlarının yalnızca değerleri değil, veri tipleri ve zorunlu alan yapısı da doğrulandı.
- **Test İzolasyonu ve Temizlik:** Her test kendi dinamik test verisini oluşturur ve `@AfterEach` / `@AfterAll` bloklarında temizler; testler birbirine bağımlı olmadan tekrar tekrar koşulabilir.
- **CI/CD Entegrasyonu:** `.github/workflows/regression-tests.yml` dosyası ile her push'ta ve günlük zamanlanmış görevle testlerin otomatik çalışması sağlandı.
