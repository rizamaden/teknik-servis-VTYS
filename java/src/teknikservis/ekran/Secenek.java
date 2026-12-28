package teknikservis.ekran;

import java.util.Vector;
import javax.swing.JComboBox;
import teknikservis.veri.Tablo;

/** Açılır listedeki bir satır: ekranda ad görünür, id saklanır. */
record Secenek(Integer id, String ad) {

    @Override
    public String toString() {
        return ad;
    }

    /** İlk sütunu id, ikinci sütunu ad olan sorgudan açılır liste yapar. */
    static JComboBox<Secenek> liste(Tablo tablo, String bosSecenek) {
        Vector<Secenek> secenekler = new Vector<>();
        if (bosSecenek != null) {
            secenekler.add(new Secenek(null, bosSecenek));
        }
        for (Object[] satir : tablo.satirlar) {
            secenekler.add(new Secenek((Integer) satir[0], (String) satir[1]));
        }
        return new JComboBox<>(secenekler);
    }

    static Integer secilen(JComboBox<Secenek> liste) {
        Secenek s = (Secenek) liste.getSelectedItem();
        return s == null ? null : s.id();
    }

    static void sec(JComboBox<Secenek> liste, Object id) {
        for (int i = 0; i < liste.getItemCount(); i++) {
            Integer aday = liste.getItemAt(i).id();
            if (aday == null ? id == null : aday.equals(id)) {
                liste.setSelectedIndex(i);
                return;
            }
        }
    }
}
