package teknikservis.veri;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.Properties;

/** Bağlantıyı açar ve SQL çalıştırır. Değerler her zaman ? parametresiyle gönderilir. */
public class Veritabani {

    /** Tek hareket (transaction) içinde yapılacak işler. */
    public interface Hareket {
        void calis(Connection baglanti) throws SQLException;
    }

    public static Tablo sorgula(String sql, Object... degerler) {
        try (Connection b = baglan()) {
            return sorgula(b, sql, degerler);
        } catch (SQLException e) {
            throw cevir(e);
        }
    }

    public static Tablo sorgula(Connection b, String sql, Object... degerler) throws SQLException {
        try (PreparedStatement komut = hazirla(b, sql, degerler); ResultSet sonuc = komut.executeQuery()) {
            Tablo tablo = new Tablo();
            ResultSetMetaData bilgi = sonuc.getMetaData();
            int sutunSayisi = bilgi.getColumnCount();
            for (int i = 1; i <= sutunSayisi; i++) {
                tablo.sutunlar.add(bilgi.getColumnLabel(i));
            }
            while (sonuc.next()) {
                Object[] satir = new Object[sutunSayisi];
                for (int i = 1; i <= sutunSayisi; i++) {
                    satir[i - 1] = sonuc.getObject(i);
                }
                tablo.satirlar.add(satir);
            }
            return tablo;
        }
    }

    /** INSERT, UPDATE, DELETE. Etkilenen satır sayısını döndürür. */
    public static int guncelle(String sql, Object... degerler) {
        try (Connection b = baglan()) {
            return guncelle(b, sql, degerler);
        } catch (SQLException e) {
            throw cevir(e);
        }
    }

    public static int guncelle(Connection b, String sql, Object... degerler) throws SQLException {
        try (PreparedStatement komut = hazirla(b, sql, degerler)) {
            return komut.executeUpdate();
        }
    }

    /** İşlerin hepsi olursa COMMIT, biri hata verirse ROLLBACK (atomsallık). */
    public static void hareket(Hareket isler) {
        try (Connection b = baglan()) {
            b.setAutoCommit(false);
            try {
                isler.calis(b);
                b.commit();
            } catch (SQLException | RuntimeException e) {
                b.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw cevir(e);
        }
    }

    private static PreparedStatement hazirla(Connection b, String sql, Object... degerler) throws SQLException {
        PreparedStatement komut = b.prepareStatement(sql);
        for (int i = 0; i < degerler.length; i++) {
            komut.setObject(i + 1, degerler[i]);
        }
        return komut;
    }

    private static Connection baglan() throws SQLException {
        Properties ayarlar = new Properties();
        try (InputStream dosya = new FileInputStream("ayarlar.properties")) {
            ayarlar.load(dosya);
        } catch (IOException e) {
            throw new ServisHatasi("ayarlar.properties okunamadı. Program java klasöründen çalıştırılmalı.");
        }
        return DriverManager.getConnection(ayarlar.getProperty("adres"),
                ayarlar.getProperty("kullanici"), ayarlar.getProperty("sifre"));
    }

    /** PostgreSQL hata kodunu anlaşılır mesaja çevirir. */
    private static ServisHatasi cevir(SQLException e) {
        String kod = e.getSQLState() == null ? "" : e.getSQLState();
        switch (kod) {
            case "P0001":   // prosedür veya trigger içindeki RAISE EXCEPTION
                String ilkSatir = e.getMessage().split("\n")[0];
                return new ServisHatasi(ilkSatir.substring(ilkSatir.indexOf(':') + 1).trim());
            case "23503":
                return new ServisHatasi("Bu kayda bağlı başka kayıtlar var ya da seçilen kayıt artık yok.");
            case "23505":
                return new ServisHatasi("Aynı bilgi zaten kayıtlı.");
            case "23514":
                return new ServisHatasi("Girilen değer izin verilen aralıkta değil.");
            case "22001":
                return new ServisHatasi("Girilen metin çok uzun.");
            case "28P01":
                return new ServisHatasi("Veritabanı kullanıcı adı veya şifresi yanlış (ayarlar.properties).");
            case "3D000":
                return new ServisHatasi("teknik_servis veritabanı yok. Önce sql klasöründeki dosyaları çalıştırın.");
            default:
                if (kod.startsWith("08")) {
                    return new ServisHatasi(kod.equals("08001") && e.getMessage().contains("No suitable driver")
                            ? "PostgreSQL sürücüsü bulunamadı (lib/postgresql.jar)."
                            : "Veritabanına bağlanılamadı. PostgreSQL çalışıyor mu?");
                }
                return new ServisHatasi("Veritabanı hatası: " + e.getMessage());
        }
    }
}
