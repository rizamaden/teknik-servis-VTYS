-- teknik_servis veritabanında çalıştırılır.
-- DİKKAT: Baştaki DROP komutları bu projenin eski tablolarını ve verisini siler.

DROP VIEW IF EXISTS v_servis_ozeti;
DROP TABLE IF EXISTS durum_gecmisi;
DROP TABLE IF EXISTS servis_islemleri;
DROP TABLE IF EXISTS servis_kayitlari;
DROP TABLE IF EXISTS servis_durumlari;
DROP TABLE IF EXISTS cihazlar;
DROP TABLE IF EXISTS cihaz_modelleri;
DROP TABLE IF EXISTS teknisyenler;
DROP TABLE IF EXISTS musteriler;
DROP TABLE IF EXISTS kullanicilar;

CREATE TABLE kullanicilar (
    kullanici_id   INT GENERATED ALWAYS AS IDENTITY,
    kullanici_adi  VARCHAR(50) NOT NULL UNIQUE,
    sifre          VARCHAR(50) NOT NULL,
    rol            VARCHAR(10) NOT NULL CHECK (rol IN ('YONETICI', 'TEKNISYEN', 'MUSTERI')),
    PRIMARY KEY (kullanici_id)
);

CREATE TABLE musteriler (
    musteri_id    INT GENERATED ALWAYS AS IDENTITY,
    kullanici_id  INT UNIQUE,                    -- giriş hesabı yoksa NULL
    ad            VARCHAR(50) NOT NULL,
    soyad         VARCHAR(50) NOT NULL,
    telefon       VARCHAR(20) NOT NULL,
    eposta        VARCHAR(100),
    PRIMARY KEY (musteri_id),
    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar ON DELETE SET NULL
);

CREATE TABLE teknisyenler (
    teknisyen_id  INT GENERATED ALWAYS AS IDENTITY,
    kullanici_id  INT UNIQUE,
    ad            VARCHAR(50) NOT NULL,
    soyad         VARCHAR(50) NOT NULL,
    telefon       VARCHAR(20) NOT NULL,
    uzmanlik      VARCHAR(50),
    PRIMARY KEY (teknisyen_id),
    FOREIGN KEY (kullanici_id) REFERENCES kullanicilar ON DELETE SET NULL
);

-- Tür, (marka, model) ikilisine bağlıdır; cihazlar içinde dursaydı 3NF bozulurdu.
CREATE TABLE cihaz_modelleri (
    model_id   INT GENERATED ALWAYS AS IDENTITY,
    marka      VARCHAR(50) NOT NULL,
    model_adi  VARCHAR(100) NOT NULL,
    tur        VARCHAR(30) NOT NULL,
    PRIMARY KEY (model_id),
    UNIQUE (marka, model_adi)
);

CREATE TABLE cihazlar (
    cihaz_id    INT GENERATED ALWAYS AS IDENTITY,
    musteri_id  INT NOT NULL,
    model_id    INT NOT NULL,
    seri_no     VARCHAR(50),                     -- okunamıyorsa NULL
    PRIMARY KEY (cihaz_id),
    UNIQUE (model_id, seri_no),
    FOREIGN KEY (musteri_id) REFERENCES musteriler ON DELETE NO ACTION,
    FOREIGN KEY (model_id) REFERENCES cihaz_modelleri ON DELETE NO ACTION
);

CREATE TABLE servis_durumlari (
    durum_id   INT GENERATED ALWAYS AS IDENTITY,
    durum_adi  VARCHAR(30) NOT NULL UNIQUE,
    sira       SMALLINT NOT NULL UNIQUE,
    PRIMARY KEY (durum_id)
);

CREATE TABLE servis_kayitlari (
    kayit_id          INT GENERATED ALWAYS AS IDENTITY,
    cihaz_id          INT NOT NULL,
    teknisyen_id      INT,                       -- henüz atanmadıysa NULL
    durum_id          INT NOT NULL,
    ariza_aciklamasi  VARCHAR(500) NOT NULL,
    teslim_alinma     TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (kayit_id),
    FOREIGN KEY (cihaz_id) REFERENCES cihazlar ON DELETE NO ACTION,
    FOREIGN KEY (teknisyen_id) REFERENCES teknisyenler ON DELETE SET NULL,
    FOREIGN KEY (durum_id) REFERENCES servis_durumlari ON DELETE NO ACTION
);

CREATE TABLE servis_islemleri (
    islem_id      INT GENERATED ALWAYS AS IDENTITY,
    kayit_id      INT NOT NULL,
    teknisyen_id  INT,                           -- işlemi yapan; teknisyen silinirse NULL
    aciklama      VARCHAR(500) NOT NULL,
    ucret         DECIMAL(10,2) NOT NULL CHECK (ucret >= 0),
    islem_tarihi  TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (islem_id),
    FOREIGN KEY (kayit_id) REFERENCES servis_kayitlari ON DELETE CASCADE,
    FOREIGN KEY (teknisyen_id) REFERENCES teknisyenler ON DELETE SET NULL
);

CREATE TABLE durum_gecmisi (
    gecmis_id       INT GENERATED ALWAYS AS IDENTITY,
    kayit_id        INT NOT NULL,
    eski_durum_id   INT,                         -- ilk satırda NULL
    yeni_durum_id   INT NOT NULL,
    degisim_zamani  TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (gecmis_id),
    FOREIGN KEY (kayit_id) REFERENCES servis_kayitlari ON DELETE CASCADE,
    FOREIGN KEY (eski_durum_id) REFERENCES servis_durumlari ON DELETE NO ACTION,
    FOREIGN KEY (yeni_durum_id) REFERENCES servis_durumlari ON DELETE NO ACTION
);

-- Sık erişilen FK'lara ikincil indeks
CREATE INDEX ix_cihaz_musteri ON cihazlar (musteri_id);
CREATE INDEX ix_kayit_cihaz ON servis_kayitlari (cihaz_id);
CREATE INDEX ix_kayit_teknisyen ON servis_kayitlari (teknisyen_id);
CREATE INDEX ix_kayit_durum ON servis_kayitlari (durum_id);
CREATE INDEX ix_islem_kayit ON servis_islemleri (kayit_id);
CREATE INDEX ix_gecmis_kayit ON durum_gecmisi (kayit_id);
