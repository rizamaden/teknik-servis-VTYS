package teknikservis.ekran;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import teknikservis.veri.ServisHatasi;

/** Ekranların ortak pencereleri: form, onay ve hata. */
class Pencere {

    /** Etiket ve alanları alt alta dizer: "Ad", adAlani, "Soyad", soyadAlani ... */
    static JPanel form(Object... etiketVeAlanlar) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints yer = new GridBagConstraints();
        yer.insets = new Insets(5, 5, 5, 5);
        yer.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < etiketVeAlanlar.length; i += 2) {
            yer.gridy = i / 2;
            yer.gridx = 0;
            yer.weightx = 0;
            panel.add(new JLabel((String) etiketVeAlanlar[i]), yer);
            yer.gridx = 1;
            yer.weightx = 1;
            panel.add((JComponent) etiketVeAlanlar[i + 1], yer);
        }
        return panel;
    }

    /** Formu gösterir. Kaydetme hata verirse yazılanları koruyarak formu yeniden açar. */
    static void formGoster(Component ust, String baslik, JPanel form, Runnable kaydet) {
        while (JOptionPane.showConfirmDialog(ust, form, baslik, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            if (dene(ust, kaydet)) {
                return;
            }
        }
    }

    /** İşi çalıştırır, hata olursa mesajını gösterir. */
    static boolean dene(Component ust, Runnable is) {
        try {
            is.run();
            return true;
        } catch (ServisHatasi e) {
            JOptionPane.showMessageDialog(ust, e.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    static boolean onay(Component ust, String soru) {
        return JOptionPane.showConfirmDialog(ust, soru, "Onay", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    static JButton dugme(String yazi, Runnable is) {
        JButton dugme = new JButton(yazi);
        dugme.addActionListener(olay -> dene(dugme.getTopLevelAncestor(), is));
        return dugme;
    }
}
