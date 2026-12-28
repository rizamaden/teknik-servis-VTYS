package teknikservis.servis;

import teknikservis.veri.CihazDeposu;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/** Yönetici bütün cihazları yönetir, müşteri yalnız kendi cihazlarını görür. */
public class CihazServisi {
    private final Oturum oturum;
    private final CihazDeposu depo = new CihazDeposu();

    public CihazServisi(Oturum oturum) {
        this.oturum = oturum;
    }

    public Tablo listele(String arama) {
        if (oturum.musteriMi()) {
            return depo.musterininCihazlari(oturum.kisiId(), arama.trim());
        }
        oturum.yoneticiIste();
        return depo.listele(arama.trim());
    }

    public Tablo bul(int cihazId) {
        oturum.yoneticiIste();
        Tablo t = depo.bul(cihazId);
        if (t.bosMu()) {
            throw new ServisHatasi("Cihaz bulunamadı. Listeyi yenileyin.");
        }
        return t;
    }

    public void ekle(int musteriId, int modelId, String seriNo) {
        oturum.yoneticiIste();
        depo.ekle(musteriId, modelId, Kontrol.istege(seriNo));
    }

    public void guncelle(int cihazId, int musteriId, int modelId, String seriNo) {
        oturum.yoneticiIste();
        Kontrol.bulundu(depo.guncelle(cihazId, musteriId, modelId, Kontrol.istege(seriNo)));
    }

    public void sil(int cihazId) {
        oturum.yoneticiIste();
        Kontrol.bulundu(depo.sil(cihazId));
    }

    public Tablo modeller() {
        oturum.yoneticiIste();
        return depo.modeller();
    }

    public void modelEkle(String marka, String modelAdi, String tur) {
        oturum.yoneticiIste();
        depo.modelEkle(Kontrol.zorunlu(marka, "Marka"), Kontrol.zorunlu(modelAdi, "Model"),
                Kontrol.zorunlu(tur, "Tür"));
    }
}
