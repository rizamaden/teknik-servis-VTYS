package teknikservis.veri;

import java.sql.Connection;
import java.sql.SQLException;

public class TeknisyenDeposu {

    public Tablo listele(String arama) {
        String kalip = "%" + arama + "%";
        return Veritabani.sorgula("""
                SELECT t.teknisyen_id AS "No", t.ad AS "Ad", t.soyad AS "Soyad", t.telefon AS "Telefon",
                       t.uzmanlik AS "Uzmanlık", k.kullanici_adi AS "Giriş hesabı"
                FROM teknisyenler t LEFT JOIN kullanicilar k ON t.kullanici_id = k.kullanici_id
                WHERE t.ad || ' ' || t.soyad ILIKE ? OR t.telefon LIKE ? OR t.uzmanlik ILIKE ?
                ORDER BY t.ad, t.soyad""", kalip, kalip, kalip);
    }

    public void ekle(String ad, String soyad, String telefon, String uzmanlik) {
        Veritabani.guncelle("INSERT INTO teknisyenler (ad, soyad, telefon, uzmanlik) VALUES (?, ?, ?, ?)",
                ad, soyad, telefon, uzmanlik);
    }

    public int guncelle(int id, String ad, String soyad, String telefon, String uzmanlik) {
        return Veritabani.guncelle(
                "UPDATE teknisyenler SET ad = ?, soyad = ?, telefon = ?, uzmanlik = ? WHERE teknisyen_id = ?",
                ad, soyad, telefon, uzmanlik, id);
    }

    public int sil(Connection b, int id) throws SQLException {
        return Veritabani.guncelle(b, "DELETE FROM teknisyenler WHERE teknisyen_id = ?", id);
    }

    public Tablo hesap(Connection b, int id) throws SQLException {
        return Veritabani.sorgula(b, "SELECT kullanici_id FROM teknisyenler WHERE teknisyen_id = ?", id);
    }

    public int hesapBagla(Connection b, int id, int kullaniciId) throws SQLException {
        return Veritabani.guncelle(b,
                "UPDATE teknisyenler SET kullanici_id = ? WHERE teknisyen_id = ? AND kullanici_id IS NULL",
                kullaniciId, id);
    }
}
