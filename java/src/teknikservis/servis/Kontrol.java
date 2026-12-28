package teknikservis.servis;

import java.math.BigDecimal;
import teknikservis.veri.ServisHatasi;

/** Formdan gelen değerlerin ortak denetimleri. */
class Kontrol {

    static String zorunlu(String deger, String alan) {
        if (deger == null || deger.isBlank()) {
            throw new ServisHatasi(alan + " boş bırakılamaz.");
        }
        return deger.trim();
    }

    /** Boş metni NULL yapar. */
    static String istege(String deger) {
        return deger == null || deger.isBlank() ? null : deger.trim();
    }

    static String telefon(String deger) {
        String t = zorunlu(deger, "Telefon");
        if (!t.matches("[0-9 +()-]{7,20}")) {
            throw new ServisHatasi("Telefon yalnız rakam, boşluk ve + ( ) - içerebilir, en az 7 karakter olmalı.");
        }
        return t;
    }

    static BigDecimal ucret(String deger) {
        String t = zorunlu(deger, "Ücret");
        if (!t.matches("[0-9]{1,8}([.,][0-9]{1,2})?")) {
            throw new ServisHatasi("Ücret 1250 veya 1250,50 biçiminde yazılmalı, eksi olamaz.");
        }
        return new BigDecimal(t.replace(',', '.'));
    }

    static void sifre(String deger) {
        if (deger == null || deger.length() < 6 || deger.length() > 50) {
            throw new ServisHatasi("Şifre 6-50 karakter olmalı.");
        }
    }

    /** UPDATE veya DELETE hiçbir satırı etkilemediyse kayıt başkası tarafından silinmiştir. */
    static void bulundu(int satirSayisi) {
        if (satirSayisi == 0) {
            throw new ServisHatasi("Kayıt bulunamadı. Listeyi yenileyin.");
        }
    }
}
