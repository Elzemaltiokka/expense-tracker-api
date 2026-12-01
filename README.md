# Gider Takip API

Harcamaları başlık, tutar, kategori ve tarih bilgileriyle kaydeden, listeleyen, güncelleyen ve silen bir REST API. Spring Boot ile geliştirdiğim ilk backend projesi.

## Kullanılan Teknolojiler

- Java 21
- Spring Boot 4.1 (Web MVC, Data JPA, Validation)
- MySQL 8
- Lombok, Maven
- JUnit 5, Mockito, H2 (testler için)

## Özellikler

- Harcama ekleme, listeleme, güncelleme ve silme (CRUD)
- Kategoriye ve tarih aralığına göre filtreleme
- Toplam harcama tutarını hesaplama
- Tutarlar her zaman 2 ondalık basamakla döner (ör. `1000.00`), başlık ve kategorideki baştaki/sondaki boşluklar temizlenir
- Gelen verinin doğrulanması: boş alan, sıfır/negatif tutar, gelecek tarih ya da 1900-01-01'den eski tarih, en fazla 2 ondalık basamaklı tutar, başlık (100) ve kategori (50) için karakter sınırı
- Anlaşılır hata yanıtları (400, 404, 405, 406, 415, 500) ve hangi alanın hatalı olduğu bilgisi; eksik parametre, yanlış formatta tarih/id, desteklenmeyen metot, JSON olmayan gövde, olmayan bir adres ya da beklenmeyen bir hata (ör. veritabanına ulaşılamaması) için de aynı formatta JSON yanıt
- Katmanlı mimari: Controller → Service → Repository → Entity

## Proje Yapısı

```
demo/src/main/java/com/example/demo
├── controller/   ExpenseController        → HTTP isteklerini karşılar
├── service/      ExpenseService           → iş kuralları
├── repository/   ExpenseRepository        → veritabanı erişimi (Spring Data JPA)
├── entity/       Expense                  → veritabanı tablosu ve doğrulama kuralları
├── validation/   MinDate, MinDateValidator → tarih için en eski sınır kuralı
└── exception/    ExpenseNotFoundException, GlobalExceptionHandler → hata yönetimi
```

## Kurulum ve Çalıştırma

Java 21 (veya üstü) ve MySQL 8 kurulu olmalı. Maven kurmaya gerek yok, proje içindeki `mvnw` kullanılır.

```bash
git clone https://github.com/Elzemaltiokka/expense-tracker-api.git
cd expense-tracker-api
```

IntelliJ IDEA ile açarken `demo` klasörünü (pom.xml'in olduğu klasör) seçin.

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

Uygulama `http://localhost:8080` adresinde çalışır.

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

```bash
cd demo
./mvnw test      # Windows (PowerShell): .\mvnw.cmd test
```
