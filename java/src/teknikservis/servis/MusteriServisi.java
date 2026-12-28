package teknikservis.servis;

import teknikservis.veri.KullaniciDeposu;
import teknikservis.veri.MusteriDeposu;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;
import teknikservis.veri.Veritabani;

/** Müşteri işlemleri. Hepsi yalnız yöneticiye açıktır. */
public class MusteriServisi {
    private final Oturum oturum;
    private final MusteriDeposu depo = new MusteriDeposu();
    private final KullaniciDeposu hesaplar = new KullaniciDeposu();

    public MusteriServisi(Oturum oturum) {
        this.oturum = oturum;
    }

    public Tablo listele(String arama) {
        oturum.yoneticiIste();
        return depo.listele(arama.trim());
    }

    public void ekle(String ad, String soyad, String telefon, String eposta) {
        oturum.yoneticiIste();
        depo.ekle(Kontrol.zorunlu(ad, "Ad"), Kontrol.zorunlu(soyad, "Soyad"),
                Kontrol.telefon(telefon), Kontrol.istege(eposta));
    }

    public void guncelle(int id, String ad, String soyad, String telefon, String eposta) {
        oturum.yoneticiIste();
        Kontrol.bulundu(depo.guncelle(id, Kontrol.zorunlu(ad, "Ad"), Kontrol.zorunlu(soyad, "Soyad"),
                Kontrol.telefon(telefon), Kontrol.istege(eposta)));
    }

    /** Müşteri ve varsa giriş hesabı tek harekette silinir. */
    public void sil(int id) {
        oturum.yoneticiIste();
        Veritabani.hareket(b -> {
            Tablo hesap = depo.hesap(b, id);
            Kontrol.bulundu(depo.sil(b, id));
            if (!hesap.bosMu() && hesap.deger(0, 0) != null) {
                hesaplar.sil(b, hesap.sayi(0, 0));
            }
        });
    }

    public void hesapAc(int id, String kullaniciAdi, String sifre) {
        oturum.yoneticiIste();
        String ad = Kontrol.zorunlu(kullaniciAdi, "Kullanıcı adı");
        Kontrol.sifre(sifre);
        Veritabani.hareket(b -> {
            int kullaniciId = hesaplar.ekle(b, ad, sifre, "MUSTERI");
            if (depo.hesapBagla(b, id, kullaniciId) == 0) {
                throw new ServisHatasi("Bu kişinin zaten bir giriş hesabı var.");
            }
        });
    }
}
