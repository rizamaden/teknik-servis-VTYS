-- Fonksiyon, prosedür, trigger ve görünüm

-- 1) FONKSİYON: bir kaydın toplam ücreti. Toplam saklanmaz, hesaplanır.
CREATE OR REPLACE FUNCTION servis_toplam_ucret(p_kayit_id INT)
RETURNS DECIMAL
LANGUAGE plpgsql
AS $$
DECLARE
    toplam DECIMAL(12,2);
BEGIN
    SELECT SUM(ucret) INTO toplam
    FROM servis_islemleri
    WHERE kayit_id = p_kayit_id;

    IF toplam IS NULL THEN      -- hiç işlem yoksa SUM null döner
        RETURN 0;
    END IF;
    RETURN toplam;
END;
$$;

-- 2) PROSEDÜR: yeni servis kaydı açar, numarasını INOUT parametreyle verir.
CREATE OR REPLACE PROCEDURE servis_kaydi_ac(
    p_cihaz_id      INT,
    p_ariza         VARCHAR,
    p_teknisyen_id  INT,
    INOUT p_kayit_id INT DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_cihaz_id  INT;
    v_durum_id  INT;
    acik_sayisi INT;
BEGIN
    -- Cihaz satırı kilitlenir: aynı cihaza aynı anda ikinci kayıt açılamaz.
    SELECT cihaz_id INTO v_cihaz_id
    FROM cihazlar
    WHERE cihaz_id = p_cihaz_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Cihaz bulunamadı.';
    END IF;

    SELECT COUNT(*) INTO acik_sayisi
    FROM servis_kayitlari k JOIN servis_durumlari d ON k.durum_id = d.durum_id
    WHERE k.cihaz_id = p_cihaz_id AND d.durum_adi <> 'Teslim Edildi';

    IF acik_sayisi > 0 THEN
        RAISE EXCEPTION 'Bu cihazın zaten açık bir servis kaydı var.';
    END IF;

    SELECT durum_id INTO v_durum_id
    FROM servis_durumlari
    WHERE durum_adi = 'Bekliyor';

    INSERT INTO servis_kayitlari (cihaz_id, teknisyen_id, durum_id, ariza_aciklamasi)
    VALUES (p_cihaz_id, p_teknisyen_id, v_durum_id, p_ariza);

    -- Cihaz kilitli olduğu için en büyük numara az önce eklenen kayıttır.
    SELECT MAX(kayit_id) INTO p_kayit_id
    FROM servis_kayitlari
    WHERE cihaz_id = p_cihaz_id;
END;
$$;

-- 3) TRIGGER: kayıt açılınca geçmişin ilk satırını yazar.
CREATE OR REPLACE FUNCTION fn_ilk_durum()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO durum_gecmisi (kayit_id, eski_durum_id, yeni_durum_id, degisim_zamani)
    VALUES (NEW.kayit_id, NULL, NEW.durum_id, NEW.teslim_alinma);
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_ilk_durum
AFTER INSERT ON servis_kayitlari
FOR EACH ROW
EXECUTE FUNCTION fn_ilk_durum();

-- 4) TRIGGER: durum değişince eski ve yeni durumu geçmişe yazar.
CREATE OR REPLACE FUNCTION fn_durum_degisti()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
BEGIN
    IF NEW.durum_id <> OLD.durum_id THEN
        INSERT INTO durum_gecmisi (kayit_id, eski_durum_id, yeni_durum_id)
        VALUES (NEW.kayit_id, OLD.durum_id, NEW.durum_id);
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_durum_degisti
AFTER UPDATE OF durum_id ON servis_kayitlari
FOR EACH ROW
EXECUTE FUNCTION fn_durum_degisti();

-- 5) TRIGGER: teslim edilmiş kaydın durumu değiştirilemez.
CREATE OR REPLACE FUNCTION fn_teslim_kilidi()
RETURNS TRIGGER
LANGUAGE plpgsql
AS $$
DECLARE
    eski_ad servis_durumlari.durum_adi%TYPE;
BEGIN
    SELECT durum_adi INTO eski_ad
    FROM servis_durumlari
    WHERE durum_id = OLD.durum_id;

    IF eski_ad = 'Teslim Edildi' AND NEW.durum_id <> OLD.durum_id THEN
        RAISE EXCEPTION 'Teslim edilmiş kaydın durumu değiştirilemez.';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER trg_teslim_kilidi
BEFORE UPDATE OF durum_id ON servis_kayitlari
FOR EACH ROW
EXECUTE FUNCTION fn_teslim_kilidi();

-- 6) CURSOR: her teknisyenin kayıt sayısı ve yaptığı işlerin toplam ücreti.
CREATE OR REPLACE FUNCTION teknisyen_raporu(
    OUT teknisyen     VARCHAR,
    OUT kayit_sayisi  INT,
    OUT toplam_ucret  DECIMAL
)
RETURNS SETOF RECORD
LANGUAGE plpgsql
AS $$
DECLARE
    tek_cursor CURSOR FOR
        SELECT teknisyen_id, ad, soyad FROM teknisyenler ORDER BY ad, soyad;
    satir RECORD;
BEGIN
    OPEN tek_cursor;
    LOOP
        FETCH NEXT FROM tek_cursor INTO satir;
        EXIT WHEN NOT FOUND;

        teknisyen = satir.ad || ' ' || satir.soyad;

        SELECT COUNT(*) INTO kayit_sayisi
        FROM servis_kayitlari k
        WHERE k.teknisyen_id = satir.teknisyen_id;

        SELECT SUM(i.ucret) INTO toplam_ucret
        FROM servis_islemleri i
        WHERE i.teknisyen_id = satir.teknisyen_id;

        IF toplam_ucret IS NULL THEN
            toplam_ucret = 0;
        END IF;

        RETURN NEXT;
    END LOOP;
    CLOSE tek_cursor;
END;
$$;

-- 7) GÖRÜNÜM: listeler ve raporlar bunu okur.
CREATE VIEW v_servis_ozeti AS
SELECT k.kayit_id,
       k.cihaz_id,
       c.musteri_id,
       k.teknisyen_id,
       m.ad || ' ' || m.soyad AS musteri,
       cm.marka || ' ' || cm.model_adi AS cihaz,
       cm.marka,
       k.ariza_aciklamasi,
       t.ad || ' ' || t.soyad AS teknisyen,
       d.durum_adi,
       d.sira,
       k.teslim_alinma,
       servis_toplam_ucret(k.kayit_id) AS toplam_ucret
FROM servis_kayitlari k
     JOIN cihazlar c ON k.cihaz_id = c.cihaz_id
     JOIN musteriler m ON c.musteri_id = m.musteri_id
     JOIN cihaz_modelleri cm ON c.model_id = cm.model_id
     JOIN servis_durumlari d ON k.durum_id = d.durum_id
     LEFT JOIN teknisyenler t ON k.teknisyen_id = t.teknisyen_id;
