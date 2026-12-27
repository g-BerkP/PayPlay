PayPlay - Dijital Oyun Satış Platformu
BMT-209 Nesne Yönelimli Programlama Dönem Projesi (2026-2027 Güz)
=====================================================================

Sunum videosu (YouTube, liste dışı): (teslim paketindeki README dosyasında)
GitHub deposu: https://github.com/g-BerkP/PayPlay

1) GEREKENLER
- Java: JDK 21 veya üstü. Proje JDK 27 ile yazıldı, Java 21 hedefiyle derleniyor.
- IntelliJ IDEA. Maven, IntelliJ'in içinde hazır geliyor.
- İnternet: ilk açılışta Maven kütüphaneleri indirir.
    JavaFX 21.0.13 (grafik arayüz)
    PostgreSQL JDBC 42.7.15 (veritabanı)
- PostgreSQL (isteğe bağlı): kurulu değilse program sadece dosyalarla çalışır.

2) INTELLIJ IDEA İLE ÇALIŞTIRMA
1. File > Open ile proje klasörünü (pom.xml'in olduğu klasör) açın.
2. Sağ altta "Load Maven Project" çıkarsa tıklayın.
3. File > Project Structure > SDK kısmında JDK 21 veya üstü seçili olmalı.
4. Sağ üstteki çalıştırma listesinden seçip Run'a basın:
     PayPlay            -> JavaFX penceresi açılır (normal kullanım)
     PayPlay (Konsol)   -> konsol menüsü açılır (Scanner ile, müşteri işlemleri)
   Listede bu ayarlar yoksa PayPlayApp sınıfını açıp main metodunun yanındaki
   yeşil oka basın. Konsol için Run > Edit Configurations > Program arguments
   kutusuna konsol yazın.
   Bu ayarlarda çalışma klasörü proje klasörüdür. Veriler data/ klasöründe.

Ana sınıf: com.payplay.app.PayPlayApp
- Parametresiz çalışınca JavaFX açılır.
- "konsol" parametresiyle çalışınca konsol menüsü açılır.

3) KOMUT SATIRINDAN DERLEME VE ÇALIŞTIRMA (Maven kuruluysa)
Komutları pom.xml'in olduğu klasörde yazın. data klasörü de orada olmalı.
  mvn compile                             -> derleme
  mvn javafx:run                          -> JavaFX uygulaması
  mvn javafx:run -Djavafx.args=konsol     -> konsol menüsü

4) KULLANIM
- İlk açılışta hazır müşteri hesabı yok. Giriş ekranındaki "Kayıt Ol" sekmesinden
  hesap oluşturun. Yeni hesaba 100 TL hediye bakiye yüklenir.
- Yönetici hesabı:  kullanıcı adı: admin   şifre: admin123
- Oyunlar bakiyeden alınır. Bakiye, Hesabım sekmesinden kredi kartıyla yüklenir.
- Test kredi kartı: 4111 1111 1111 1111 (16 rakam), son kullanma tarihi ileri bir tarih (ör: 08/2028)
- Kupon kodları:
    PAYPLAY10  %10 indirim
    FLASH30    %30 indirim, sadece 5 kullanımlık
    YAZ2026    süresi geçmiş kupon (hata mesajını görmek için)
- Müşteri ekranındaki sekmeler:
    Mağaza: arama, kategori/tür/fiyat filtresi, sıralama, kuponla satın alma, istek listesine ekleme
    Kütüphanem: indirme (thread ile ilerleme çubuğu), oynama, iade talebi
    İstek Listem
    Yorumlar: puan ve yorum
    Hesabım: kartla bakiye yükleme, Premium üyelik
- Yönetici ekranındaki sekmeler:
    Oyunlar: ekleme (erken erişim seçeneğiyle), fiyat/indirim güncelleme, silme
    İade Talepleri
    Raporlar: tür x ay satış tablosu, toplam ciro, en çok satan, PostgreSQL raporu
    Kuponlar: liste ve yeni kupon
    Kullanıcılar: kilit açma
- Şifre 3 kez yanlış girilirse müşteri hesabı kilitlenir. Kilit dosyaya kaydedilir,
  program kapatılınca kalkmaz. Kilidi yönetici açar. Yönetici hesabı 5 yanlışta
  kilitlenir, bu kilit program yeniden açılınca kalkar (başka yönetici yok).
- İade şartı: satın aldıktan sonra 14 gün içinde ve 2 saatten az oynanmış olmalı.
  Yönetici onaylarken bu şart tekrar kontrol edilir.

5) VERİ DOSYALARI (data klasörü)
- Kayıtlar: games.txt, users.txt, library.txt, wishlist.txt, reviews.txt,
  coupons.txt, refunds.txt
- Her satır bir kayıt, alanlar | ile ayrılır. # ile başlayan satırlar açıklamadır.
- Program açılınca bu dosyalar okunur. Her işlemden sonra, dakikada bir
  (otomatik kayıt thread'i) ve program kapanırken tekrar yazılır.
- Verileri ilk hâline döndürmek için programı kapatın ve data klasörünü teslim
  zip'inden yeniden çıkarın. Projeyi GitHub'dan indirdiyseniz:  git checkout -- data
- Oyun listesindeki oyunlar gerçek oyunlardır. Fiyatlar örnek amaçlıdır.

6) POSTGRESQL (BONUS, İSTEĞE BAĞLI)
- Bağlantı bilgileri DatabaseManager sınıfında yazılı:
    jdbc:postgresql://localhost:5432/payplay   kullanıcı: payplay   şifre: payplay
- Veritabanı ve kullanıcıyı oluşturmak için (psql ile):
    CREATE ROLE payplay LOGIN PASSWORD 'payplay';
    CREATE DATABASE payplay OWNER payplay;
- Tablolar (games, sales) program açılırken otomatik oluşturulur. Oyunlar ve
  satışlar her kayıtta veritabanına da yazılır.
- Yönetici ekranı > Raporlar > "PostgreSQL raporu (JOIN + GROUP BY)" düğmesi en çok satan oyunları
  SQL (JOIN, GROUP BY) ile gösterir.
- Veritabanı yoksa program sadece dosyalarla çalışır.

7) NOTLAR
- JDK 22 ve üstünde JavaFX konsola "WARNING: ... restricted method" ve
  "sun.misc.Unsafe" uyarıları yazabilir. Bunlar zararsızdır, programı etkilemez.
  Hazır çalıştırma ayarlarına --enable-native-access=ALL-UNNAMED eklendi.
- Paketler:
    app         main sınıfı ve konsol menüsü
    gui         JavaFX ekranları
    model       varlık sınıfları
    interfaces  interface'ler
    service     iş mantığı ve Singleton depo
    data        dosya ve veritabanı işlemleri
    threads     thread sınıfları
    exception   özel exception sınıfları
    util        yardımcı sınıflar
