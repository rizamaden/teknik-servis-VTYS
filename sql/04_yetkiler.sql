-- Uygulama kullanıcısına yalnız gereken yetkiler verilir
GRANT SELECT, INSERT, UPDATE, DELETE
ON kullanicilar, musteriler, teknisyenler, cihaz_modelleri, cihazlar, servis_kayitlari, servis_islemleri
TO servis_app;

GRANT SELECT ON servis_durumlari, v_servis_ozeti TO servis_app;
  -- Geçmişe trigger yazar; uygulama geçmişi değiştiremez ve silemez.
GRANT SELECT, INSERT ON durum_gecmisi TO servis_app;
