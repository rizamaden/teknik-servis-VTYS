package teknikservis.veri;

import java.math.BigDecimal;

/** Servis kayıtları, işlemleri ve durum geçmişi. */
public class KayitDeposu {

    private static final String LISTE = """
            SELECT kayit_id AS "No", musteri AS "Müşteri", cihaz AS "Cihaz", ariza_aciklamasi AS "Arıza",
                   teknisyen AS "Teknisyen", durum_adi AS "Durum", teslim_alinma AS "Teslim alınma",
                   toplam_ucret AS "Ücret (TL)"
            FROM v_servis_ozeti
            WHERE (musteri ILIKE ? OR cihaz ILIKE ? OR ariza_aciklamasi ILIKE ?) AND durum_adi LIKE ?
            """;

    /** durum olarak "%" verilirse bütün durumlar gelir. */
    public Tablo listele(String arama, String durum) {
        String k = "%" + arama + "%";
        return Veritabani.sorgula(LISTE + " ORDER BY kayit_id DESC", k, k, k, durum);
    }

    public Tablo musterininKayitlari(int musteriId, String arama, String durum) {
        String k = "%" + arama + "%";
        return Veritabani.sorgula(LISTE + " AND musteri_id = ? ORDER BY kayit_id DESC", k, k, k, durum, musteriId);
    }

    public Tablo teknisyeninKayitlari(int teknisyenId, String arama, String durum) {
        String k = "%" + arama + "%";
        return Veritabani.sorgula(LISTE + " AND teknisyen_id = ? ORDER BY kayit_id DESC",
                k, k, k, durum, teknisyenId);
    }

    public Tablo bul(int kayitId) {
        return Veritabani.sorgula("""
                SELECT musteri_id, teknisyen_id, durum_adi, ariza_aciklamasi, musteri, cihaz, toplam_ucret
                FROM v_servis_ozeti WHERE kayit_id = ?""", kayitId);
    }

    /** Saklı prosedürü çağırır; INOUT parametre yeni kayıt numarasını getirir. */
    public int ac(int cihazId, String ariza, Integer teknisyenId) {
        return Veritabani.sorgula("CALL servis_kaydi_ac(?, ?, ?, NULL)", cihazId, ariza, teknisyenId).sayi(0, 0);
    }

    public int guncelle(int kayitId, String ariza, Integer teknisyenId) {
        return Veritabani.guncelle(
                "UPDATE servis_kayitlari SET ariza_aciklamasi = ?, teknisyen_id = ? WHERE kayit_id = ?",
                ariza, teknisyenId, kayitId);
    }

    public int sil(int kayitId) {
        return Veritabani.guncelle("DELETE FROM servis_kayitlari WHERE kayit_id = ?", kayitId);
    }

    /** Geçmişe yazma işini trigger yapar. */
    public int durumDegistir(int kayitId, int durumId) {
        return Veritabani.guncelle("UPDATE servis_kayitlari SET durum_id = ? WHERE kayit_id = ?", durumId, kayitId);
    }

    public Tablo durumlar() {
        return Veritabani.sorgula("SELECT durum_id, durum_adi FROM servis_durumlari ORDER BY sira");
    }

    public Tablo gecmis(int kayitId) {
        return Veritabani.sorgula("""
                SELECT e.durum_adi AS "Eski durum", y.durum_adi AS "Yeni durum", g.degisim_zamani AS "Zaman"
                FROM durum_gecmisi g
                     LEFT JOIN servis_durumlari e ON g.eski_durum_id = e.durum_id
                     JOIN servis_durumlari y ON g.yeni_durum_id = y.durum_id
                WHERE g.kayit_id = ? ORDER BY g.gecmis_id""", kayitId);
    }

    public Tablo islemler(int kayitId) {
        return Veritabani.sorgula("""
                SELECT i.islem_id AS "No", i.aciklama AS "Yapılan iş", i.ucret AS "Ücret (TL)",
                       t.ad || ' ' || t.soyad AS "Teknisyen", i.islem_tarihi AS "Tarih"
                FROM servis_islemleri i LEFT JOIN teknisyenler t ON i.teknisyen_id = t.teknisyen_id
                WHERE i.kayit_id = ? ORDER BY i.islem_id""", kayitId);
    }

    public void islemEkle(int kayitId, Integer teknisyenId, String aciklama, BigDecimal ucret) {
        Veritabani.guncelle(
                "INSERT INTO servis_islemleri (kayit_id, teknisyen_id, aciklama, ucret) VALUES (?, ?, ?, ?)",
                kayitId, teknisyenId, aciklama, ucret);
    }

    public int islemGuncelle(int kayitId, int islemId, String aciklama, BigDecimal ucret) {
        return Veritabani.guncelle(
                "UPDATE servis_islemleri SET aciklama = ?, ucret = ? WHERE islem_id = ? AND kayit_id = ?",
                aciklama, ucret, islemId, kayitId);
    }

    public int islemSil(int kayitId, int islemId) {
        return Veritabani.guncelle("DELETE FROM servis_islemleri WHERE islem_id = ? AND kayit_id = ?",
                islemId, kayitId);
    }
}
