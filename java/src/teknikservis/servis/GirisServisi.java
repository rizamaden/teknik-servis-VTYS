package teknikservis.servis;

import teknikservis.veri.KullaniciDeposu;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

public class GirisServisi {
    private final KullaniciDeposu depo = new KullaniciDeposu();

    public Oturum girisYap(String kullaniciAdi, String sifre) {
        Tablo t = depo.bul(kullaniciAdi.trim(), sifre);
        if (t.bosMu()) {
            throw new ServisHatasi("Kullanıcı adı veya şifre yanlış.");
        }
        String rol = (String) t.deger(0, 2);
        Integer kisiId = null;
        if (rol.equals("MUSTERI")) {
            kisiId = (Integer) t.deger(0, 3);
        } else if (rol.equals("TEKNISYEN")) {
            kisiId = (Integer) t.deger(0, 4);
        }
        if (kisiId == null && !rol.equals("YONETICI")) {
            throw new ServisHatasi("Bu hesap bir müşteriye veya teknisyene bağlı değil.");
        }
        return new Oturum(t.sayi(0, 0), (String) t.deger(0, 1), rol, kisiId);
    }

    public void sifreDegistir(Oturum oturum, String eski, String yeni, String yeniTekrar) {
        Kontrol.sifre(yeni);
        if (!yeni.equals(yeniTekrar)) {
            throw new ServisHatasi("Yeni şifreler aynı değil.");
        }
        if (depo.sifreDegistir(oturum.kullaniciId(), eski, yeni) == 0) {
            throw new ServisHatasi("Eski şifre yanlış.");
        }
    }
}
