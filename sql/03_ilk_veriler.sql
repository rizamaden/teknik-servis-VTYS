-- İlk verilerin yüklenmesi. Kişiler ve şifreler uydurmadır, yalnız deneme içindir.
-- Tablolar yeni oluşturulduğu için IDENTITY numaraları 1'den başlar.

INSERT INTO servis_durumlari (durum_adi, sira) VALUES
('Bekliyor', 1), ('İnceleniyor', 2), ('Tamir Ediliyor', 3), ('Tamamlandı', 4), ('Teslim Edildi', 5);

INSERT INTO kullanicilar (kullanici_adi, sifre, rol) VALUES
('yonetici', 'yonetici123', 'YONETICI'),
('mehmet', 'mehmet123', 'TEKNISYEN'),
('zeynep', 'zeynep123', 'TEKNISYEN'),
('ali', 'ali123', 'MUSTERI'),
('ayse', 'ayse123', 'MUSTERI');

INSERT INTO teknisyenler (kullanici_id, ad, soyad, telefon, uzmanlik) VALUES
(2, 'Mehmet', 'Demir', '0500 000 00 01', 'Bilgisayar'),
(3, 'Zeynep', 'Kaya', '0500 000 00 02', 'Telefon');

INSERT INTO musteriler (kullanici_id, ad, soyad, telefon, eposta) VALUES
(4, 'Ali', 'Yılmaz', '0500 000 00 03', 'ali@example.com'),
(5, 'Ayşe', 'Çelik', '0500 000 00 04', 'ayse@example.com'),
(NULL, 'Hasan', 'Şahin', '0500 000 00 05', NULL);

INSERT INTO cihaz_modelleri (marka, model_adi, tur) VALUES
('Lenovo', 'ThinkPad E14', 'Dizüstü'),
('Samsung', 'Galaxy S21', 'Telefon'),
('Apple', 'iPhone 13', 'Telefon'),
('HP', 'LaserJet M110', 'Yazıcı');

INSERT INTO cihazlar (musteri_id, model_id, seri_no) VALUES
(1, 1, 'LN-1001'), (1, 2, 'SM-2001'), (2, 3, 'AP-3001'), (3, 4, NULL);

CALL servis_kaydi_ac(1, 'Bilgisayar açılmıyor', 1);
CALL servis_kaydi_ac(2, 'Ekran kırık', 2);
CALL servis_kaydi_ac(3, 'Batarya çabuk bitiyor', 2);
CALL servis_kaydi_ac(4, 'Kağıt sıkıştırıyor', NULL);

-- Durum değişikliklerini trigger geçmişe yazar.
UPDATE servis_kayitlari SET durum_id = 2 WHERE kayit_id IN (1, 2);
UPDATE servis_kayitlari SET durum_id = 3 WHERE kayit_id = 2;
UPDATE servis_kayitlari SET durum_id = 4 WHERE kayit_id = 2;
UPDATE servis_kayitlari SET durum_id = 5 WHERE kayit_id = 2;

INSERT INTO servis_islemleri (kayit_id, teknisyen_id, aciklama, ucret) VALUES
(1, 1, 'Arıza tespiti', 250.00),
(2, 2, 'Ekran değişimi', 3200.00),
(2, 2, 'Ekran koruyucu takıldı', 150.00);
