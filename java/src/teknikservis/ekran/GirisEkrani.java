package teknikservis.ekran;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import teknikservis.servis.GirisServisi;
import teknikservis.servis.Oturum;

/** Kullanıcı giriş paneli. */
public class GirisEkrani extends JFrame {
    private final JTextField kullaniciAdi = new JTextField(18);
    private final JPasswordField sifre = new JPasswordField(18);

    public GirisEkrani() {
        super("Teknik Servis - Giriş");
        JLabel baslik = new JLabel("Teknik Servis Yönetim Sistemi", SwingConstants.CENTER);
        baslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        JButton giris = Pencere.dugme("Giriş yap", this::girisYap);

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        panel.add(baslik, BorderLayout.NORTH);
        panel.add(Pencere.form("Kullanıcı adı", kullaniciAdi, "Şifre", sifre), BorderLayout.CENTER);
        panel.add(giris, BorderLayout.SOUTH);
        add(panel);
        getRootPane().setDefaultButton(giris);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void girisYap() {
        Oturum oturum = new GirisServisi().girisYap(kullaniciAdi.getText(), new String(sifre.getPassword()));
        new AnaPencere(oturum).setVisible(true);
        dispose();
    }
}
