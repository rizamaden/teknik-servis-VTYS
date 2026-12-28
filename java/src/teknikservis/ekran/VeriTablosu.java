package teknikservis.ekran;

import java.awt.Color;
import java.awt.Component;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import teknikservis.veri.ServisHatasi;
import teknikservis.veri.Tablo;

/** Sorgu sonucunu gösteren, elle değiştirilemeyen tablo. */
class VeriTablosu extends JTable {
    private static final DateTimeFormatter ZAMAN = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DecimalFormat PARA =
            new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(new Locale("tr", "TR")));

    VeriTablosu() {
        setRowHeight(28);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        getTableHeader().setReorderingAllowed(false);
        setDefaultRenderer(Object.class, new Hucre());
    }

    void goster(Tablo tablo) {
        setModel(new DefaultTableModel(tablo.satirlar.toArray(new Object[0][]), tablo.sutunlar.toArray()) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        });
        for (int i = 0; i < getColumnCount(); i++) {
            String ad = getColumnName(i);
            int genislik = ad.equals("No") ? 45
                    : ad.equals("Arıza") || ad.equals("Cihaz") || ad.equals("Yapılan iş") ? 190 : 115;
            getColumnModel().getColumn(i).setPreferredWidth(genislik);
        }
    }

    /** Seçili satırın ilk sütunundaki numara. */
    int seciliId() {
        return (Integer) secili(0);
    }

    Object secili(int sutun) {
        if (getSelectedRow() < 0) {
            throw new ServisHatasi("Önce listeden bir satır seçin.");
        }
        return getValueAt(getSelectedRow(), sutun);
    }

    private static class Hucre extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tablo, Object deger, boolean secili,
                boolean odak, int satir, int sutun) {
            String yazi = deger == null ? "-" : deger.toString();
            if (deger instanceof Timestamp zaman) {
                yazi = zaman.toLocalDateTime().format(ZAMAN);
            } else if (deger instanceof Number && tablo.getColumnName(sutun).contains("TL")) {
                yazi = PARA.format(deger);
            }
            super.getTableCellRendererComponent(tablo, yazi, secili, false, satir, sutun);
            setHorizontalAlignment(deger instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (!secili) {
                setForeground(tablo.getColumnName(sutun).equals("Durum") ? durumRengi(yazi) : Color.BLACK);
                setBackground(satir % 2 == 0 ? Color.WHITE : new Color(238, 243, 248));
            }
            return this;
        }

        private Color durumRengi(String durum) {
            return switch (durum) {
                case "Bekliyor" -> new Color(176, 58, 46);
                case "İnceleniyor", "Tamir Ediliyor" -> new Color(160, 90, 0);
                case "Tamamlandı" -> new Color(30, 120, 60);
                default -> new Color(90, 90, 90);
            };
        }
    }
}
