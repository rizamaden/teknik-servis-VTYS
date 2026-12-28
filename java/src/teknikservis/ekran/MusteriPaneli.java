package teknikservis.ekran;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import teknikservis.servis.MusteriServisi;
import teknikservis.servis.Oturum;
import teknikservis.veri.Tablo;

class MusteriPaneli extends ListePaneli {
    private final MusteriServisi servis;

    MusteriPaneli(Oturum oturum) {
        servis = new MusteriServisi(oturum);
        dugmeEkle("Yeni müşteri", () -> formAc(null));
        dugmeEkle("Düzenle", () -> formAc(tablo.seciliId()));
        dugmeEkle("Sil", this::sil);
        dugmeEkle("Giriş hesabı aç", this::hesapAc);
    }

    @Override
    protected Tablo getir(String aranan) {
        return servis.listele(aranan);
    }

    /** id null ise ekleme, değilse güncelleme formu. */
    private void formAc(Integer id) {
        JTextField ad = new JTextField(22);
        JTextField soyad = new JTextField();
        JTextField telefon = new JTextField();
        JTextField eposta = new JTextField();
        if (id != null) {
            ad.setText((String) tablo.secili(1));
            soyad.setText((String) tablo.secili(2));
            telefon.setText((String) tablo.secili(3));
            eposta.setText((String) tablo.secili(4));
        }
        Pencere.formGoster(this, id == null ? "Yeni müşteri" : "Müşteriyi düzenle",
                Pencere.form("Ad", ad, "Soyad", soyad, "Telefon", telefon, "E-posta", eposta), () -> {
                    if (id == null) {
                        servis.ekle(ad.getText(), soyad.getText(), telefon.getText(), eposta.getText());
                    } else {
                        servis.guncelle(id, ad.getText(), soyad.getText(), telefon.getText(), eposta.getText());
                    }
                    yenile();
                });
    }

    private void sil() {
        int id = tablo.seciliId();
        if (Pencere.onay(this, tablo.secili(1) + " " + tablo.secili(2) + " silinsin mi?")) {
            servis.sil(id);
            yenile();
        }
    }

    private void hesapAc() {
        int id = tablo.seciliId();
        JTextField kullaniciAdi = new JTextField(18);
        JPasswordField sifre = new JPasswordField();
        Pencere.formGoster(this, "Giriş hesabı aç",
                Pencere.form("Kullanıcı adı", kullaniciAdi, "Şifre", sifre), () -> {
                    servis.hesapAc(id, kullaniciAdi.getText(), new String(sifre.getPassword()));
                    yenile();
                });
    }
}
