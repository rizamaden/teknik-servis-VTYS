package teknikservis.ekran;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import teknikservis.veri.Tablo;

/** Ortak ekran düzeni: üstte arama, ortada liste, altta düğmeler. */
abstract class ListePaneli extends JPanel {
    protected final JTextField arama = new JTextField(22);
    protected final VeriTablosu tablo = new VeriTablosu();
    protected final JPanel ustSatir = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.LEFT));

    ListePaneli() {
        super(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        ustSatir.add(new JLabel("Ara:"));
        ustSatir.add(arama);
        ustSatir.add(Pencere.dugme("Ara", this::yenile));
        arama.addActionListener(olay -> Pencere.dene(this, this::yenile));
        add(ustSatir, BorderLayout.NORTH);
        add(new JScrollPane(tablo), BorderLayout.CENTER);
        add(altSatir, BorderLayout.SOUTH);
    }

    /** Listeyi veritabanından getirir. */
    protected abstract Tablo getir(String aranan);

    void yenile() {
        tablo.goster(getir(arama.getText()));
    }

    protected void dugmeEkle(String yazi, Runnable is) {
        altSatir.add(Pencere.dugme(yazi, is));
    }
}
