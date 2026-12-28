package teknikservis;

import java.awt.Color;
import java.awt.Font;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import teknikservis.ekran.GirisEkrani;

/** Programın başlangıcı. */
public class Uygulama {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            gorunumuAyarla();
            new GirisEkrani().setVisible(true);
        });
    }

    public static void gorunumuAyarla() {
        try {
            UIManager.put("nimbusBase", new Color(31, 78, 121));
            UIManager.put("nimbusBlueGrey", new Color(176, 190, 204));
            UIManager.put("control", new Color(243, 246, 249));
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Nimbus yoksa Java'nın varsayılan görünümü kullanılır.
        }
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "Vazgeç");
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
    }
}
