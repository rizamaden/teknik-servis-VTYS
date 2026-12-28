package teknikservis.ekran;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import teknikservis.servis.CihazServisi;
import teknikservis.servis.MusteriServisi;
import teknikservis.servis.Oturum;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/** Yöneticiye ekleme, düzenleme ve silme; müşteriye yalnız kendi cihazlarının listesi. */
class CihazPaneli extends ListePaneli {
    private final CihazServisi servis;
    private final MusteriServisi musteriler;

    CihazPaneli(Oturum oturum) {
        servis = new CihazServisi(oturum);
        musteriler = new MusteriServisi(oturum);
        if (oturum.yoneticiMi()) {
            dugmeEkle("Yeni cihaz", () -> formAc(null));
            dugmeEkle("Düzenle", () -> formAc(tablo.seciliId()));
            dugmeEkle("Sil", this::sil);
            dugmeEkle("Yeni model", this::modelEkle);
        }
    }

    @Override
    protected Tablo getir(String aranan) {
        return servis.listele(aranan);
    }

    private void formAc(Integer id) {
        JComboBox<Secenek> musteri = kisiListesi(musteriler.listele(""), null);
        JComboBox<Secenek> model = Secenek.liste(servis.modeller(), null);
        JTextField seriNo = new JTextField(22);
        if (id != null) {
            Tablo cihaz = servis.bul(id);
            Secenek.sec(musteri, cihaz.deger(0, 0));
            Secenek.sec(model, cihaz.deger(0, 1));
            seriNo.setText((String) cihaz.deger(0, 2));
        }
        Pencere.formGoster(this, id == null ? "Yeni cihaz" : "Cihazı düzenle",
                Pencere.form("Müşteri", musteri, "Model", model, "Seri no (yoksa boş)", seriNo), () -> {
                    if (Secenek.secilen(musteri) == null || Secenek.secilen(model) == null) {
                        throw new ServisHatasi("Müşteri ve model seçilmeli. Önce onları ekleyin.");
                    }
                    if (id == null) {
                        servis.ekle(Secenek.secilen(musteri), Secenek.secilen(model), seriNo.getText());
                    } else {
                        servis.guncelle(id, Secenek.secilen(musteri), Secenek.secilen(model), seriNo.getText());
                    }
                    yenile();
                });
    }

    /** Müşteri veya teknisyen listesini (No, Ad, Soyad, Telefon ...) açılır listeye çevirir. */
    static JComboBox<Secenek> kisiListesi(Tablo kisiler, String bosSecenek) {
        Tablo iki = new Tablo();
        for (Object[] k : kisiler.satirlar) {
            iki.satirlar.add(new Object[] {k[0], k[1] + " " + k[2] + " (" + k[3] + ")"});
        }
        return Secenek.liste(iki, bosSecenek);
    }

    private void sil() {
        int id = tablo.seciliId();
        if (Pencere.onay(this, id + " numaralı cihaz silinsin mi?")) {
            servis.sil(id);
            yenile();
        }
    }

    private void modelEkle() {
        JTextField marka = new JTextField(22);
        JTextField model = new JTextField();
        JTextField tur = new JTextField();
        Pencere.formGoster(this, "Yeni model", Pencere.form("Marka", marka, "Model", model, "Tür", tur),
                () -> servis.modelEkle(marka.getText(), model.getText(), tur.getText()));
    }
}
