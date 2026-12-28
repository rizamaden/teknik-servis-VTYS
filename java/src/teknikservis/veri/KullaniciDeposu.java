package teknikservis.veri;

import java.sql.Connection;
import java.sql.SQLException;

public class KullaniciDeposu {

    public Tablo bul(String kullaniciAdi, String sifre) {
        return Veritabani.sorgula("""
                SELECT k.kullanici_id, k.kullanici_adi, k.rol, m.musteri_id, t.teknisyen_id
                FROM kullanicilar k
                     LEFT JOIN musteriler m ON k.kullanici_id = m.kullanici_id
                     LEFT JOIN teknisyenler t ON k.kullanici_id = t.kullanici_id
                WHERE k.kullanici_adi = ? AND k.sifre = ?""", kullaniciAdi, sifre);
    }

    public int sifreDegistir(int kullaniciId, String eski, String yeni) {
        return Veritabani.guncelle(
                "UPDATE kullanicilar SET sifre = ? WHERE kullanici_id = ? AND sifre = ?", yeni, kullaniciId, eski);
    }

    /** Hesabı ekler ve numarasını döndürür. Çağıranın hareketi içinde çalışır. */
    public int ekle(Connection b, String kullaniciAdi, String sifre, String rol) throws SQLException {
        Veritabani.guncelle(b, "INSERT INTO kullanicilar (kullanici_adi, sifre, rol) VALUES (?, ?, ?)",
                kullaniciAdi, sifre, rol);
        return Veritabani.sorgula(b, "SELECT kullanici_id FROM kullanicilar WHERE kullanici_adi = ?",
                kullaniciAdi).sayi(0, 0);
    }

    public void sil(Connection b, int kullaniciId) throws SQLException {
        Veritabani.guncelle(b, "DELETE FROM kullanicilar WHERE kullanici_id = ?", kullaniciId);
    }
}
