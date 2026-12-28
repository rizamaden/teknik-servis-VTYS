package teknikservis.ekran;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import teknikservis.servis.CihazServisi;
import teknikservis.servis.KayitServisi;
import teknikservis.servis.Oturum;
import teknikservis.servis.TeknisyenServisi;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/** Servis kayıtları. Listeyi ve düğmeleri role göre gösterir. */
class KayitPaneli extends ListePaneli {
    private final Oturum oturum;
    private final KayitServisi servis;
    private final JComboBox<Secenek> durum;

    KayitPaneli(Oturum oturum) {
        this.oturum = oturum;
        servis = new KayitServisi(oturum);
        durum = Secenek.liste(servis.durumlar(), "Hepsi");
        durum.addActionListener(olay -> Pencere.dene(this, this::yenile));
        ustSatir.add(new JLabel("Durum:"));
        ustSatir.add(durum);
        dugmeEkle("Ayrıntı", this::ayrinti);
        if (oturum.yoneticiMi()) {
            dugmeEkle("Yeni kayıt", this::ac);
            dugmeEkle("Düzenle", this::duzenle);
            dugmeEkle("Sil", this::sil);
        }
    }

    @Override
    protected Tablo getir(String aranan) {
        Secenek secilen = (Secenek) durum.getSelectedItem();
        return servis.listele(aranan, secilen.id() == null ? null : secilen.ad());
    }

    private void ayrinti() {
        new KayitDetayPenceresi(SwingUtilities.getWindowAncestor(this), oturum, tablo.seciliId()).setVisible(true);
        yenile();
    }

    private void ac() {
        Tablo cihazTablosu = new Tablo();
        for (Object[] c : new CihazServisi(oturum).listele("").satirlar) {
            cihazTablosu.satirlar.add(new Object[] {c[0], c[0] + " - " + c[1] + ", " + c[2] + " " + c[3]});
        }
        JComboBox<Secenek> cihaz = Secenek.liste(cihazTablosu, null);
        JComboBox<Secenek> teknisyen = teknisyenListesi();
        JTextArea ariza = new JTextArea(4, 28);
        Pencere.formGoster(this, "Yeni servis kaydı",
                Pencere.form("Cihaz", cihaz, "Teknisyen", teknisyen, "Arıza", new JScrollPane(ariza)), () -> {
                    if (Secenek.secilen(cihaz) == null) {
                        throw new ServisHatasi("Önce bir cihaz ekleyin.");
                    }
                    servis.ac(Secenek.secilen(cihaz), ariza.getText(), Secenek.secilen(teknisyen));
                    yenile();
                });
    }

    private void duzenle() {
        int id = tablo.seciliId();
        Tablo kayit = servis.bul(id);
        JComboBox<Secenek> teknisyen = teknisyenListesi();
        Secenek.sec(teknisyen, kayit.deger(0, 1));
        JTextArea ariza = new JTextArea((String) kayit.deger(0, 3), 4, 28);
        Pencere.formGoster(this, "Kaydı düzenle",
                Pencere.form("Teknisyen", teknisyen, "Arıza", new JScrollPane(ariza)), () -> {
                    servis.guncelle(id, ariza.getText(), Secenek.secilen(teknisyen));
                    yenile();
                });
    }

    private JComboBox<Secenek> teknisyenListesi() {
        return CihazPaneli.kisiListesi(new TeknisyenServisi(oturum).listele(""), "Atanmadı");
    }

    private void sil() {
        int id = tablo.seciliId();
        if (Pencere.onay(this, id + " numaralı kayıt, işlemleri ve geçmişiyle silinsin mi?")) {
            servis.sil(id);
            yenile();
        }
    }
}
