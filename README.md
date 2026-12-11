# Gider Takip API

Harcamaları başlık, tutar, kategori ve tarih bilgileriyle kaydeden, listeleyen, güncelleyen ve silen bir REST API. Spring Boot ile geliştirdiğim ilk backend projesi.

API'yi kullanan bir web arayüzü (`http://localhost:8080`) ve endpointleri tarayıcıdan denemek için Swagger sayfası (`http://localhost:8080/swagger-ui.html`) da var.

**Canlı demo:** [elzemaltiokka.github.io/expense-tracker-api](https://elzemaltiokka.github.io/expense-tracker-api/). Sunucu olmadan çalışan bu sürümde API tarayıcıda taklit edilir; örnek veriler ve eklenen harcamalar yalnızca ziyaretçinin tarayıcısında saklanır.

![Web arayüzü](docs/ekran-goruntusu.png)

## Kullanılan Teknolojiler

- Java 21
- Spring Boot 4.1 (Web MVC, Data JPA, Validation)
- MySQL 8
- Lombok, Maven
- springdoc-openapi (Swagger arayüzü)
- HTML, CSS, JavaScript (web arayüzü, ek kütüphane yok)
- JUnit 5, Mockito, H2 (testler için)

## Özellikler

- Harcama ekleme, listeleme, güncelleme ve silme (CRUD)
- Kategoriye ve tarih aralığına göre filtreleme
- Toplam harcama tutarını hesaplama
- Tutarlar her zaman 2 ondalık basamakla döner (ör. `1000.00`), başlık ve kategorideki baştaki/sondaki boşluklar temizlenir
- Gelen verinin doğrulanması: boş alan, sıfır/negatif tutar, gelecek tarih ya da 1900-01-01'den eski tarih, en fazla 2 ondalık basamaklı tutar, başlık (100) ve kategori (50) için karakter sınırı
- Anlaşılır hata yanıtları (400, 404, 405, 406, 415, 500) ve hangi alanın hatalı olduğu bilgisi; eksik parametre, yanlış formatta tarih/id, desteklenmeyen metot, JSON olmayan gövde, olmayan bir adres ya da beklenmeyen bir hata (ör. veritabanına ulaşılamaması) için de aynı formatta JSON yanıt
- Katmanlı mimari: Controller → Service → Repository → Entity
- Web arayüzü: bu ayın toplamı ve ay içi birikimli harcama çizgisi (bütçe belirlenirse bütçe temposuyla birlikte), tarayıcıda saklanan aylık bütçe ve kalan tutar, geçen ay / günlük ortalama / toplam özetleri, 6 ya da 12 aylık harcama grafiği, kategori dağılımı, gün gün tutarları gösteren aylık harcama takvimi ve haftanın günlerine göre dağılım, aranabilir ve sıralanabilir harcama tablosu
- Grafikteki bir aya, takvimdeki bir güne ya da bir kategoriye tıklayınca tablo ona göre süzülür; etkin filtreler etiket olarak görünür ve tek tıkla kaldırılır
- Harcama ekleme/düzenleme/silme (silme geri alınabilir), API'nin hata mesajları ilgili alanın altında gösterilir, tablo CSV olarak indirilebilir
- Klavye kısayolları: `N` yeni harcama, `/` arama, `?` kısayol listesi; takvimde ok tuşlarıyla gezinme; mobil görünüm desteklenir
- Swagger: tüm endpointler Türkçe açıklamalarıyla listelenir ve "Try it out" ile denenebilir

## Proje Yapısı

```
demo/src/main/java/com/example/demo
├── controller/   ExpenseController        → HTTP isteklerini karşılar
├── service/      ExpenseService           → iş kuralları
├── repository/   ExpenseRepository        → veritabanı erişimi (Spring Data JPA)
├── entity/       Expense                  → veritabanı tablosu ve doğrulama kuralları
├── validation/   MinDate, MinDateValidator → tarih için en eski sınır kuralı
├── exception/    ExpenseNotFoundException, GlobalExceptionHandler → hata yönetimi
└── config/       OpenApiConfig            → Swagger sayfasının başlığı ve açıklaması

demo/src/main/resources/static/index.html  → web arayüzü (ana sayfa, GitHub Pages'te demo modu)
.github/workflows/pages.yml                → demo sitesini GitHub Pages'te yayınlar
```

## Kurulum ve Çalıştırma

Java 21 (veya üstü) ve MySQL 8 kurulu olmalı. Maven kurmaya gerek yok, proje içindeki `mvnw` kullanılır.

```bash
git clone https://github.com/Elzemaltiokka/expense-tracker-api.git
cd expense-tracker-api
```

IntelliJ IDEA ile açarken `demo` klasörünü (pom.xml'in olduğu klasör) seçin. File → Project Structure → Project → SDK olarak Java 21 seçili olmalı; daha yeni bir JDK (ör. 27) ile Lombok derleme sırasında `ExceptionInInitializerError` verebiliyor.

1. MySQL'in çalıştığından emin olun. `expense_tracker_db` veritabanı yoksa uygulama ilk açılışta kendisi oluşturur.
2. Veritabanı şifresi koda yazılmaz, `DB_PASSWORD` ortam değişkeninden okunur:
   - **IntelliJ IDEA:** Run → Edit Configurations → Environment variables alanına `DB_PASSWORD=şifreniz` yazın.
   - **PowerShell:** `$env:DB_PASSWORD="şifreniz"` (sadece o terminal penceresi için geçerlidir)
   - **Linux / macOS:** `export DB_PASSWORD=şifreniz`
   - İsteğe bağlı: `DB_URL` ve `DB_USERNAME` (varsayılan kullanıcı `root`).
3. Uygulamayı başlatın:

```bash
cd demo
./mvnw spring-boot:run      # Windows (PowerShell): .\mvnw.cmd spring-boot:run
```

Uygulama açıldıktan sonra:

- Web arayüzü: `http://localhost:8080`
- Swagger: `http://localhost:8080/swagger-ui.html`
- API: `http://localhost:8080/api/expenses`

## Canlı demo (GitHub Pages)

`master` dalına yapılan her push'ta `.github/workflows/pages.yml` web arayüzünü GitHub Pages'te yayınlar. Sayfa `github.io` adresinde açıldığında demo moduna geçer: aynı REST API'yi (adresler, doğrulama kuralları ve hata mesajları) tarayıcıda taklit eder ve verileri `localStorage`'da tutar. Demo modu yerelde de denenebilir: `http://localhost:8080/?demo`

İlk yayın için bir kez: **Settings → Pages → Build and deployment → Source: GitHub Actions**.

## Endpointler

| Metot  | Adres                                                         | Açıklama                          |
|--------|---------------------------------------------------------------|-----------------------------------|
| GET    | `/api/expenses`                                               | Tüm harcamalar                    |
| GET    | `/api/expenses?kategori=Market`                               | Kategoriye göre harcamalar        |
| GET    | `/api/expenses/{id}`                                          | Tek harcama                       |
| GET    | `/api/expenses/tarih-araligi?baslangic=2026-11-01&bitis=2026-11-30` | İki tarih arasındaki harcamalar |
| GET    | `/api/expenses/toplam`                                        | Toplam harcama tutarı             |
| POST   | `/api/expenses`                                               | Yeni harcama ekler (201)          |
| PUT    | `/api/expenses/{id}`                                          | Harcamayı günceller               |
| DELETE | `/api/expenses/{id}`                                          | Harcamayı siler (204)             |

### Örnek istek

`POST /api/expenses`

```json
{
  "baslik": "Market alışverişi",
  "miktar": 250.50,
  "kategori": "Market",
  "tarih": "2026-11-20"
}
```

### Örnek hata yanıtı

Eksik veya hatalı bilgi gönderildiğinde `400 Bad Request` döner:

```json
{
  "zaman": "2026-11-20T14:32:10",
  "durum": 400,
  "mesaj": "Gönderilen bilgiler geçersiz",
  "hatalar": {
    "baslik": "Başlık boş olamaz",
    "miktar": "Miktar sıfırdan büyük olmalı"
  }
}
```

## Testler

Testler MySQL gerektirmez, bellekte çalışan H2 veritabanını kullanır:

- `ExpenseServiceTest` ve `ExpenseControllerTest`: iş kuralları ve HTTP yanıtları (Mockito ile)
- `ExpenseRepositoryTest`: kategori, tarih aralığı ve toplam sorguları H2 üzerinde
- `ExpenseApiIntegrationTest`: ekle → listele → güncelle → sil akışının uçtan uca denenmesi
- `WebArayuzVeSwaggerTest`: ana sayfanın, Swagger sayfasının ve API tanımının açılması

```bash
cd demo
./mvnw test      # Windows (PowerShell): .\mvnw.cmd test
```
