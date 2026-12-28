package teknikservis.veri;

import java.sql.Connection;
import java.sql.SQLException;

public class MusteriDeposu {

    public Tablo listele(String arama) {
        String kalip = "%" + arama + "%";
        return Veritabani.sorgula("""
                SELECT m.musteri_id AS "No", m.ad AS "Ad", m.soyad AS "Soyad", m.telefon AS "Telefon",
                       m.eposta AS "E-posta", k.kullanici_adi AS "Giriş hesabı"
                FROM musteriler m LEFT JOIN kullanicilar k ON m.kullanici_id = k.kullanici_id
                WHERE m.ad || ' ' || m.soyad ILIKE ? OR m.telefon LIKE ? OR m.eposta ILIKE ?
                ORDER BY m.ad, m.soyad""", kalip, kalip, kalip);
    }

    public void ekle(String ad, String soyad, String telefon, String eposta) {
        Veritabani.guncelle("INSERT INTO musteriler (ad, soyad, telefon, eposta) VALUES (?, ?, ?, ?)",
                ad, soyad, telefon, eposta);
    }

    public int guncelle(int id, String ad, String soyad, String telefon, String eposta) {
        return Veritabani.guncelle(
                "UPDATE musteriler SET ad = ?, soyad = ?, telefon = ?, eposta = ? WHERE musteri_id = ?",
                ad, soyad, telefon, eposta, id);
    }

    public int sil(Connection b, int id) throws SQLException {
        return Veritabani.guncelle(b, "DELETE FROM musteriler WHERE musteri_id = ?", id);
    }

    public Tablo hesap(Connection b, int id) throws SQLException {
        return Veritabani.sorgula(b, "SELECT kullanici_id FROM musteriler WHERE musteri_id = ?", id);
    }

    public int hesapBagla(Connection b, int id, int kullaniciId) throws SQLException {
        return Veritabani.guncelle(b,
                "UPDATE musteriler SET kullanici_id = ? WHERE musteri_id = ? AND kullanici_id IS NULL",
                kullaniciId, id);
    }
}
