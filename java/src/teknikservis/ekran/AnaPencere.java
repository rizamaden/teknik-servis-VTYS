package teknikservis.ekran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import teknikservis.servis.GirisServisi;
import teknikservis.servis.Oturum;

/** Giriş yapan kullanıcının rolüne göre sekmeleri açar. */
class AnaPencere extends JFrame {
    private final Oturum oturum;

    AnaPencere(Oturum oturum) {
        super("Teknik Servis Yönetim Sistemi");
        this.oturum = oturum;
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Servis kayıtları", new KayitPaneli(oturum));
        if (oturum.yoneticiMi()) {
            sekmeler.addTab("Müşteriler", new MusteriPaneli(oturum));
            sekmeler.addTab("Teknisyenler", new TeknisyenPaneli(oturum));
        }
        if (!oturum.teknisyenMi()) {
            sekmeler.addTab(oturum.musteriMi() ? "Cihazlarım" : "Cihazlar", new CihazPaneli(oturum));
        }
        if (oturum.yoneticiMi()) {
            sekmeler.addTab("Raporlar", new RaporPaneli(oturum));
        }
        sekmeler.addChangeListener(olay -> yenile(sekmeler));

        String rolAdi = oturum.yoneticiMi() ? "Yönetici" : oturum.teknisyenMi() ? "Teknisyen" : "Müşteri";
        JPanel ust = new JPanel(new BorderLayout());
        ust.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 6));
        ust.add(new JLabel(oturum.kullaniciAdi() + " (" + rolAdi + ")"), BorderLayout.WEST);
        JPanel dugmeler = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        dugmeler.add(Pencere.dugme("Şifre değiştir", this::sifreDegistir));
        dugmeler.add(Pencere.dugme("Çıkış yap", () -> {
            dispose();
            new GirisEkrani().setVisible(true);
        }));
        ust.add(dugmeler, BorderLayout.EAST);

        add(ust, BorderLayout.NORTH);
        add(sekmeler, BorderLayout.CENTER);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1080, 640);
        setLocationRelativeTo(null);
        yenile(sekmeler);
    }

    /** Sekme her açıldığında veriler yeniden okunur. */
    private void yenile(JTabbedPane sekmeler) {
        Pencere.dene(this, () -> {
            if (sekmeler.getSelectedComponent() instanceof ListePaneli liste) {
                liste.yenile();
            } else if (sekmeler.getSelectedComponent() instanceof RaporPaneli raporlar) {
                raporlar.yenile();
            }
        });
    }

    private void sifreDegistir() {
        JPasswordField eski = new JPasswordField(18);
        JPasswordField yeni = new JPasswordField();
        JPasswordField tekrar = new JPasswordField();
        Pencere.formGoster(this, "Şifre değiştir",
                Pencere.form("Eski şifre", eski, "Yeni şifre", yeni, "Yeni şifre (tekrar)", tekrar), () -> {
                    new GirisServisi().sifreDegistir(oturum, new String(eski.getPassword()),
                            new String(yeni.getPassword()), new String(tekrar.getPassword()));
                    JOptionPane.showMessageDialog(this, "Şifre değiştirildi.");
                });
    }
}
