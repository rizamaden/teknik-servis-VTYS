package teknikservis.ekran;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import teknikservis.servis.KayitServisi;
import teknikservis.servis.Oturum;
import teknikservis.veri.Tablo;

/** Bir kaydın durumu, yapılan işlemleri ve durum geçmişi. */
class KayitDetayPenceresi extends JDialog {
    private final KayitServisi servis;
    private final int kayitId;
    private final JLabel baslik = new JLabel();
    private final VeriTablosu islemler = new VeriTablosu();
    private final VeriTablosu gecmis = new VeriTablosu();

    KayitDetayPenceresi(Window ust, Oturum oturum, int kayitId) {
        super(ust, "Servis kaydı " + kayitId, Dialog.ModalityType.APPLICATION_MODAL);
        this.servis = new KayitServisi(oturum);
        this.kayitId = kayitId;

        JPanel islemPaneli = new JPanel(new BorderLayout());
        islemPaneli.setBorder(BorderFactory.createTitledBorder("Yapılan işlemler"));
        islemPaneli.add(new JScrollPane(islemler));
        JPanel gecmisPaneli = new JPanel(new BorderLayout());
        gecmisPaneli.setBorder(BorderFactory.createTitledBorder("Durum geçmişi"));
        gecmisPaneli.add(new JScrollPane(gecmis));

        JPanel ust2 = new JPanel(new BorderLayout());
        ust2.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        ust2.add(baslik, BorderLayout.CENTER);

        if (!oturum.musteriMi()) {
            JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.LEFT));
            dugmeler.add(Pencere.dugme("İşlem ekle", () -> islemFormu(null)));
            dugmeler.add(Pencere.dugme("İşlemi düzenle", () -> islemFormu(islemler.seciliId())));
            dugmeler.add(Pencere.dugme("İşlemi sil", this::islemSil));
            islemPaneli.add(dugmeler, BorderLayout.SOUTH);

            JComboBox<Secenek> durum = Secenek.liste(servis.durumlar(), null);
            JPanel durumSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
            durumSatiri.add(new JLabel("Yeni durum:"));
            durumSatiri.add(durum);
            durumSatiri.add(Pencere.dugme("Durumu değiştir", () -> {
                servis.durumDegistir(kayitId, Secenek.secilen(durum));
                yenile();
            }));
            ust2.add(durumSatiri, BorderLayout.SOUTH);
        }

        JPanel orta = new JPanel(new GridLayout(2, 1, 5, 5));
        orta.add(islemPaneli);
        orta.add(gecmisPaneli);
        add(ust2, BorderLayout.NORTH);
        add(orta, BorderLayout.CENTER);
        yenile();
        setSize(780, 600);
        setLocationRelativeTo(ust);
    }

    private void yenile() {
        Tablo k = servis.bul(kayitId);
        baslik.setText(k.deger(0, 4) + "  |  " + k.deger(0, 5) + "  |  Durum: " + k.deger(0, 2)
                + "  |  Toplam: " + k.deger(0, 6) + " TL");
        islemler.goster(servis.islemler(kayitId));
        gecmis.goster(servis.gecmis(kayitId));
    }

    private void islemFormu(Integer islemId) {
        JTextField aciklama = new JTextField(28);
        JTextField ucret = new JTextField();
        if (islemId != null) {
            aciklama.setText((String) islemler.secili(1));
            ucret.setText(islemler.secili(2).toString());
        }
        Pencere.formGoster(this, islemId == null ? "İşlem ekle" : "İşlemi düzenle",
                Pencere.form("Yapılan iş", aciklama, "Ücret (TL)", ucret), () -> {
                    if (islemId == null) {
                        servis.islemEkle(kayitId, aciklama.getText(), ucret.getText());
                    } else {
                        servis.islemGuncelle(kayitId, islemId, aciklama.getText(), ucret.getText());
                    }
                    yenile();
                });
    }

    private void islemSil() {
        int id = islemler.seciliId();
        if (Pencere.onay(this, "Seçili işlem silinsin mi?")) {
            servis.islemSil(kayitId, id);
            yenile();
        }
    }
}
