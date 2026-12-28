package teknikservis.servis;

import teknikservis.veri.ServisHatasi;

/** Giriş yapan kullanıcı. kisiId: rolüne göre musteri_id veya teknisyen_id, yöneticide null. */
public record Oturum(int kullaniciId, String kullaniciAdi, String rol, Integer kisiId) {

    public boolean yoneticiMi() {
        return rol.equals("YONETICI");
    }

    public boolean teknisyenMi() {
        return rol.equals("TEKNISYEN");
    }

    public boolean musteriMi() {
        return rol.equals("MUSTERI");
    }

    /** Yönetici değilse işlemi durdurur. Düğmeyi gizlemek yetki kontrolü sayılmaz. */
    void yoneticiIste() {
        if (!yoneticiMi()) {
            throw new ServisHatasi("Bu işlem için yetkiniz yok.");
        }
    }
}
