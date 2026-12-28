package teknikservis.servis;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import teknikservis.veri.RaporDeposu;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/** Raporlar yalnız yöneticiye açıktır. */
public class RaporServisi {
    public static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private final Oturum oturum;
    private final RaporDeposu depo = new RaporDeposu();

    public RaporServisi(Oturum oturum) {
        this.oturum = oturum;
    }

    public Tablo durumaGore() {
        oturum.yoneticiIste();
        return depo.durumaGore();
    }

    public Tablo markayaGore() {
        oturum.yoneticiIste();
        return depo.markayaGore();
    }

    public Tablo teknisyeneGore() {
        oturum.yoneticiIste();
        return depo.teknisyeneGore();
    }

    public Tablo ortalamaninUstu() {
        oturum.yoneticiIste();
        return depo.ortalamaninUstu();
    }

    /** İki tarih de dahildir. */
    public Tablo gelir(String baslangic, String bitis) {
        oturum.yoneticiIste();
        try {
            LocalDate b = LocalDate.parse(baslangic.trim(), TARIH);
            LocalDate s = LocalDate.parse(bitis.trim(), TARIH);
            if (b.isAfter(s)) {
                throw new ServisHatasi("Başlangıç tarihi bitişten sonra olamaz.");
            }
            return depo.gelir(Timestamp.valueOf(b.atStartOfDay()), Timestamp.valueOf(s.plusDays(1).atStartOfDay()));
        } catch (DateTimeParseException e) {
            throw new ServisHatasi("Tarih GG.AA.YYYY biçiminde olmalı, örneğin 28.12.2026.");
        }
    }
}
