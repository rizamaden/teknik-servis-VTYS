package teknikservis.servis;

import teknikservis.veri.KayitDeposu;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/**
 * Yönetici bütün kayıtları yönetir. Teknisyen yalnız kendine atanan kaydın durumunu ve işlemlerini
 * değiştirir. Müşteri yalnız kendi kayıtlarını görür.
 */
public class KayitServisi {
    private final Oturum oturum;
    private final KayitDeposu depo = new KayitDeposu();

    public KayitServisi(Oturum oturum) {
        this.oturum = oturum;
    }

    /** durum null ise bütün durumlar listelenir. */
    public Tablo listele(String arama, String durum) {
        String d = durum == null ? "%" : durum;
        if (oturum.musteriMi()) {
            return depo.musterininKayitlari(oturum.kisiId(), arama.trim(), d);
        }
        if (oturum.teknisyenMi()) {
            return depo.teknisyeninKayitlari(oturum.kisiId(), arama.trim(), d);
        }
        return depo.listele(arama.trim(), d);
    }

    /** Sütunlar: musteri_id, teknisyen_id, durum_adi, ariza_aciklamasi, musteri, cihaz, toplam_ucret */
    public Tablo bul(int kayitId) {
        Tablo t = depo.bul(kayitId);
        if (t.bosMu()) {
            throw new ServisHatasi("Kayıt bulunamadı. Listeyi yenileyin.");
        }
        Object sahip = oturum.musteriMi() ? t.deger(0, 0) : t.deger(0, 1);
        if (!oturum.yoneticiMi() && !oturum.kisiId().equals(sahip)) {
            throw new ServisHatasi("Bu kaydı görme yetkiniz yok.");
        }
        return t;
    }

    public int ac(int cihazId, String ariza, Integer teknisyenId) {
        oturum.yoneticiIste();
        return depo.ac(cihazId, Kontrol.zorunlu(ariza, "Arıza"), teknisyenId);
    }

    public void guncelle(int kayitId, String ariza, Integer teknisyenId) {
        oturum.yoneticiIste();
        Kontrol.bulundu(depo.guncelle(kayitId, Kontrol.zorunlu(ariza, "Arıza"), teknisyenId));
    }

    public void sil(int kayitId) {
        oturum.yoneticiIste();
        Kontrol.bulundu(depo.sil(kayitId));
    }

    public Tablo durumlar() {
        return depo.durumlar();
    }

    public void durumDegistir(int kayitId, int durumId) {
        degistirilebilir(kayitId);
        Kontrol.bulundu(depo.durumDegistir(kayitId, durumId));
    }

    public Tablo gecmis(int kayitId) {
        bul(kayitId);
        return depo.gecmis(kayitId);
    }

    public Tablo islemler(int kayitId) {
        bul(kayitId);
        return depo.islemler(kayitId);
    }

    /** İşlemi giriş yapan teknisyen, yönetici giriyorsa kayda atanan teknisyen yapmış sayılır. */
    public void islemEkle(int kayitId, String aciklama, String ucret) {
        Tablo kayit = degistirilebilir(kayitId);
        depo.islemEkle(kayitId, (Integer) kayit.deger(0, 1), Kontrol.zorunlu(aciklama, "Yapılan iş"),
                Kontrol.ucret(ucret));
    }

    public void islemGuncelle(int kayitId, int islemId, String aciklama, String ucret) {
        degistirilebilir(kayitId);
        Kontrol.bulundu(depo.islemGuncelle(kayitId, islemId, Kontrol.zorunlu(aciklama, "Yapılan iş"),
                Kontrol.ucret(ucret)));
    }

    public void islemSil(int kayitId, int islemId) {
        degistirilebilir(kayitId);
        Kontrol.bulundu(depo.islemSil(kayitId, islemId));
    }

    private Tablo degistirilebilir(int kayitId) {
        if (oturum.musteriMi()) {
            throw new ServisHatasi("Bu işlem için yetkiniz yok.");
        }
        Tablo kayit = bul(kayitId);
        if ("Teslim Edildi".equals(kayit.deger(0, 2))) {
            throw new ServisHatasi("Teslim edilmiş kayıt değiştirilemez.");
        }
        return kayit;
    }
}
