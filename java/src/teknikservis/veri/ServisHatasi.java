package teknikservis.veri;

/** Kullanıcıya gösterilecek Türkçe hata. */
public class ServisHatasi extends RuntimeException {
    public ServisHatasi(String mesaj) {
        super(mesaj);
    }
}
