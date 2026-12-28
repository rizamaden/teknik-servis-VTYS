package teknikservis.veri;

import java.sql.Timestamp;

public class RaporDeposu {

    public Tablo durumaGore() {
        return Veritabani.sorgula("""
                SELECT d.durum_adi AS "Durum", COUNT(k.kayit_id) AS "Kayıt sayısı"
                FROM servis_durumlari d LEFT JOIN servis_kayitlari k ON d.durum_id = k.durum_id
                GROUP BY d.durum_adi, d.sira ORDER BY d.sira""");
    }

    public Tablo markayaGore() {
        return Veritabani.sorgula("""
                SELECT marka AS "Marka", COUNT(*) AS "Servise geliş", SUM(toplam_ucret) AS "Toplam (TL)"
                FROM v_servis_ozeti GROUP BY marka ORDER BY COUNT(*) DESC, marka""");
    }

    /** Cursor kullanan fonksiyonu çağırır. */
    public Tablo teknisyeneGore() {
        return Veritabani.sorgula("""
                SELECT teknisyen AS "Teknisyen", kayit_sayisi AS "Kayıt sayısı", toplam_ucret AS "Toplam (TL)"
                FROM teknisyen_raporu()""");
    }

    /** Ortalama kayıt ücretinden pahalı kayıtlar (alt sorgu). */
    public Tablo ortalamaninUstu() {
        return Veritabani.sorgula("""
                SELECT kayit_id AS "Kayıt no", musteri AS "Müşteri", cihaz AS "Cihaz", toplam_ucret AS "Ücret (TL)"
                FROM v_servis_ozeti
                WHERE toplam_ucret > (SELECT AVG(toplam_ucret) FROM v_servis_ozeti)
                ORDER BY toplam_ucret DESC""");
    }

    /** baslangic dahil, bitis hariç. */
    public Tablo gelir(Timestamp baslangic, Timestamp bitis) {
        return Veritabani.sorgula("""
                SELECT m.ad || ' ' || m.soyad AS "Müşteri", COUNT(*) AS "İşlem sayısı", SUM(i.ucret) AS "Toplam (TL)"
                FROM servis_islemleri i
                     JOIN servis_kayitlari k ON i.kayit_id = k.kayit_id
                     JOIN cihazlar c ON k.cihaz_id = c.cihaz_id
                     JOIN musteriler m ON c.musteri_id = m.musteri_id
                WHERE i.islem_tarihi >= ? AND i.islem_tarihi < ?
                GROUP BY m.musteri_id, m.ad, m.soyad
                ORDER BY SUM(i.ucret) DESC""", baslangic, bitis);
    }
}
