package teknikservis.veri;

public class CihazDeposu {

    private static final String LISTE = """
            SELECT c.cihaz_id AS "No", m.ad || ' ' || m.soyad AS "Müşteri", cm.marka AS "Marka",
                   cm.model_adi AS "Model", cm.tur AS "Tür", c.seri_no AS "Seri no"
            FROM cihazlar c
                 JOIN musteriler m ON c.musteri_id = m.musteri_id
                 JOIN cihaz_modelleri cm ON c.model_id = cm.model_id
            WHERE (m.ad || ' ' || m.soyad ILIKE ? OR cm.marka || ' ' || cm.model_adi ILIKE ?
                   OR cm.tur ILIKE ? OR c.seri_no ILIKE ?)
            """;

    public Tablo listele(String arama) {
        String k = "%" + arama + "%";
        return Veritabani.sorgula(LISTE + " ORDER BY c.cihaz_id", k, k, k, k);
    }

    public Tablo musterininCihazlari(int musteriId, String arama) {
        String k = "%" + arama + "%";
        return Veritabani.sorgula(LISTE + " AND c.musteri_id = ? ORDER BY c.cihaz_id", k, k, k, k, musteriId);
    }

    public Tablo bul(int cihazId) {
        return Veritabani.sorgula("SELECT musteri_id, model_id, seri_no FROM cihazlar WHERE cihaz_id = ?", cihazId);
    }

    public void ekle(int musteriId, int modelId, String seriNo) {
        Veritabani.guncelle("INSERT INTO cihazlar (musteri_id, model_id, seri_no) VALUES (?, ?, ?)",
                musteriId, modelId, seriNo);
    }

    public int guncelle(int cihazId, int musteriId, int modelId, String seriNo) {
        return Veritabani.guncelle(
                "UPDATE cihazlar SET musteri_id = ?, model_id = ?, seri_no = ? WHERE cihaz_id = ?",
                musteriId, modelId, seriNo, cihazId);
    }

    public int sil(int cihazId) {
        return Veritabani.guncelle("DELETE FROM cihazlar WHERE cihaz_id = ?", cihazId);
    }

    public Tablo modeller() {
        return Veritabani.sorgula("""
                SELECT model_id, marka || ' ' || model_adi || ' (' || tur || ')'
                FROM cihaz_modelleri ORDER BY marka, model_adi""");
    }

    public void modelEkle(String marka, String modelAdi, String tur) {
        Veritabani.guncelle("INSERT INTO cihaz_modelleri (marka, model_adi, tur) VALUES (?, ?, ?)",
                marka, modelAdi, tur);
    }
}
