package teknikservis.veri;

import java.util.ArrayList;
import java.util.List;

/** Bir SELECT sonucunu tutar: sütun adları ve satırlar. */
public class Tablo {
    public final List<String> sutunlar = new ArrayList<>();
    public final List<Object[]> satirlar = new ArrayList<>();

    public boolean bosMu() {
        return satirlar.isEmpty();
    }

    /** Hücre değeri. Satır ve sütun 0'dan başlar. */
    public Object deger(int satir, int sutun) {
        return satirlar.get(satir)[sutun];
    }

    public int sayi(int satir, int sutun) {
        return ((Number) deger(satir, sutun)).intValue();
    }
}
