package teknikservis.ekran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import teknikservis.servis.Oturum;
import teknikservis.servis.RaporServisi;

class RaporPaneli extends JPanel {
    private static final String[] RAPORLAR = {"Duruma göre kayıtlar", "Markaya göre servise geliş",
        "Teknisyenlere göre iş", "Ortalamadan pahalı kayıtlar", "Tarih aralığında gelir"};
    private final RaporServisi servis;
    private final JComboBox<String> rapor = new JComboBox<>(RAPORLAR);
    private final JTextField baslangic =
            new JTextField(LocalDate.now().withDayOfMonth(1).format(RaporServisi.TARIH), 9);
    private final JTextField bitis = new JTextField(LocalDate.now().format(RaporServisi.TARIH), 9);
    private final VeriTablosu tablo = new VeriTablosu();

    RaporPaneli(Oturum oturum) {
        super(new BorderLayout(5, 5));
        servis = new RaporServisi(oturum);
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ust.add(new JLabel("Rapor:"));
        ust.add(rapor);
        ust.add(new JLabel("Başlangıç:"));
        ust.add(baslangic);
        ust.add(new JLabel("Bitiş:"));
        ust.add(bitis);
        ust.add(Pencere.dugme("Göster", this::yenile));
        rapor.addActionListener(olay -> Pencere.dene(this, this::yenile));
        add(ust, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
    }

    void yenile() {
        boolean tarihli = rapor.getSelectedIndex() == 4;
        baslangic.setEnabled(tarihli);
        bitis.setEnabled(tarihli);
        tablo.goster(switch (rapor.getSelectedIndex()) {
            case 0 -> servis.durumaGore();
            case 1 -> servis.markayaGore();
            case 2 -> servis.teknisyeneGore();
            case 3 -> servis.ortalamaninUstu();
            default -> servis.gelir(baslangic.getText(), bitis.getText());
        });
    }
}
