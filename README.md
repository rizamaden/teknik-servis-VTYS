# Teknik Servis Yönetim Sistemi

BMT-311 projesi. PostgreSQL ve Java (Swing masaüstü).

## Kurulum

Gerekenler: PostgreSQL 16, JDK 17 veya üstü.

1. DataGrip'te `postgres` kullanıcısıyla bağlan, `sql/00_kurulum.sql` dosyasını çalıştır (yalnız bir kez).
2. Bağlantıyı `teknik_servis` veritabanına al, `01`, `02`, `03`, `04` dosyalarını sırayla çalıştır.
3. `java/calistir.bat` dosyasına çift tıkla.

`01_tablolar.sql` projenin tablolarını silip yeniden kurar. Verileri başa döndürmek için 01-04'ü yeniden çalıştır.
PostgreSQL 5432 dışında bir porttaysa `java/ayarlar.properties` içindeki adresi değiştir.

## Deneme hesapları

| Rol | Kullanıcı adı | Şifre |
|---|---|---|
| Yönetici | `yonetici` | `yonetici123` |
| Teknisyen | `mehmet`, `zeynep` | `mehmet123`, `zeynep123` |
| Müşteri | `ali`, `ayse` | `ali123`, `ayse123` |

## İsterler

| İster | Yer |
|---|---|
| CRUD ve arama | Müşteriler, Teknisyenler, Cihazlar, Servis kayıtları sekmeleri |
| Stored procedure | `servis_kaydi_ac` |
| Trigger | `trg_ilk_durum`, `trg_durum_degisti`, `trg_teslim_kilidi` |
| Normalizasyon | `sql/01_tablolar.sql` (tablolar 3NF), anlatımı proje raporunda |
| Giriş paneli, şifre kontrolü | `GirisEkrani`, `GirisServisi` |
| Kullanıcı tipleri (3) | Yönetici, teknisyen, müşteri |
| Raporlar | Raporlar sekmesi |
