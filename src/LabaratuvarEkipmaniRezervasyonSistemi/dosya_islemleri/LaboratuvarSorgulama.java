package LabaratuvarEkipmaniRezervasyonSistemi.dosya_islemleri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class LaboratuvarSorgulama {

    public static class ZamanDilimi {
        private LocalTime baslangic;
        private LocalTime bitis;

        public ZamanDilimi(LocalTime baslangic, LocalTime bitis) {
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public LocalTime getBaslangic() {
            return baslangic;
        }

        public LocalTime getBitis() {
            return bitis;
        }

        @Override
        public String toString() {
            return baslangic + " - " + bitis;
        }
    }

    public static class Ekipman {
        private String ekipmanKodu;
        private String ad;
        private List<ZamanDilimi> gunlukZamanDilimleri;

        public Ekipman(String ekipmanKodu, String ad, List<ZamanDilimi> gunlukZamanDilimleri) {
            this.ekipmanKodu = ekipmanKodu;
            this.ad = ad;
            this.gunlukZamanDilimleri = gunlukZamanDilimleri != null
                    ? new ArrayList<>(gunlukZamanDilimleri)
                    : new ArrayList<>();
        }

        public String getEkipmanKodu() {
            return ekipmanKodu;
        }

        public String getAd() {
            return ad;
        }

        public List<ZamanDilimi> getGunlukZamanDilimleri() {
            return gunlukZamanDilimleri;
        }
    }

    public static class Rezervasyon {
        private String ekipmanKodu;
        private String ogrenciNo;
        private LocalDate tarih;
        private LocalTime baslangic;
        private LocalTime bitis;

        public Rezervasyon(String ekipmanKodu, String ogrenciNo, LocalDate tarih,
                           LocalTime baslangic, LocalTime bitis) {
            this.ekipmanKodu = ekipmanKodu;
            this.ogrenciNo = ogrenciNo;
            this.tarih = tarih;
            this.baslangic = baslangic;
            this.bitis = bitis;
        }

        public String getEkipmanKodu() {
            return ekipmanKodu;
        }

        public String getOgrenciNo() {
            return ogrenciNo;
        }

        public LocalDate getTarih() {
            return tarih;
        }

        public LocalTime getBaslangic() {
            return baslangic;
        }

        public LocalTime getBitis() {
            return bitis;
        }
    }

    public static List<ZamanDilimi> bosZamanDilimleriniGetir(
            Ekipman ekipman,
            List<Rezervasyon> gunlukRezervasyonlar) {
        List<ZamanDilimi> bosDilimler = new ArrayList<>();
        if (ekipman == null || ekipman.getGunlukZamanDilimleri() == null) {
            return bosDilimler;
        }

        List<Rezervasyon> rezervasyonListesi = gunlukRezervasyonlar != null
                ? gunlukRezervasyonlar
                : new ArrayList<>();

        for (ZamanDilimi dilim : ekipman.getGunlukZamanDilimleri()) {
            boolean cakismaVar = false;

            for (Rezervasyon rez : rezervasyonListesi) {
                boolean aralikCakisiyor =
                        dilim.getBaslangic().isBefore(rez.getBitis()) &&
                        rez.getBaslangic().isBefore(dilim.getBitis());

                if (aralikCakisiyor) {
                    cakismaVar = true;
                    break;
                }
            }

            if (!cakismaVar) {
                bosDilimler.add(dilim);
            }
        }

        return bosDilimler;
    }

    public static List<Rezervasyon> filtreliRezervasyonAra(
            List<Rezervasyon> rezervasyonlar,
            String ekipmanKodu,
            String ogrenciNo,
            LocalDate gun) {
        if (rezervasyonlar == null) {
            return new ArrayList<>();
        }

        return rezervasyonlar.stream()
                .filter(r -> ekipmanKodu == null || ekipmanKodu.isBlank() ||
                        r.getEkipmanKodu().equalsIgnoreCase(ekipmanKodu.trim()))
                .filter(r -> ogrenciNo == null || ogrenciNo.isBlank() ||
                        r.getOgrenciNo().equalsIgnoreCase(ogrenciNo.trim()))
                .filter(r -> gun == null || r.getTarih().equals(gun))
                .collect(Collectors.toList());
    }

    // Kural geregi: Acilista ozel uzantili dosyadan (.hot / .oot / .lab) RAM'deki listeye toplu yukleme
    public static void dosyadanYukle(
            Path dosyaYolu,
            List<Ekipman> ekipmanlar,
            List<Rezervasyon> rezervasyonlar) throws IOException {
        ekipmanlar.clear();
        rezervasyonlar.clear();

        if (!Files.exists(dosyaYolu)) {
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(dosyaYolu, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = br.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty() || satir.startsWith("#")) {
                    continue;
                }

                String[] parcalar = satir.split("\\|", -1);
                if ("EKP".equals(parcalar[0]) && parcalar.length >= 4) {
                    String kod = parcalar[1];
                    String ad = parcalar[2];
                    List<ZamanDilimi> dilimler = parseZamanDilimleri(parcalar[3]);
                    ekipmanlar.add(new Ekipman(kod, ad, dilimler));
                } else if ("REZ".equals(parcalar[0]) && parcalar.length >= 6) {
                    String kod = parcalar[1];
                    String ogrenciNo = parcalar[2];
                    LocalDate tarih = LocalDate.parse(parcalar[3]);
                    LocalTime baslangic = LocalTime.parse(parcalar[4]);
                    LocalTime bitis = LocalTime.parse(parcalar[5]);
                    rezervasyonlar.add(new Rezervasyon(kod, ogrenciNo, tarih, baslangic, bitis));
                }
            }
        }
    }

    // Kural geregi: Kaydetme aninda RAM'deki veri yapisinin tamamini dosyaya sifirdan toplu yazma
    public static void dosyayaKaydet(
            Path dosyaYolu,
            List<Ekipman> ekipmanlar,
            List<Rezervasyon> rezervasyonlar) throws IOException {
        if (dosyaYolu.getParent() != null) {
            Files.createDirectories(dosyaYolu.getParent());
        }

        try (BufferedWriter bw = Files.newBufferedWriter(
                dosyaYolu,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            for (Ekipman e : ekipmanlar) {
                String dilimStr = e.getGunlukZamanDilimleri().stream()
                        .map(d -> d.getBaslangic() + "~" + d.getBitis())
                        .collect(Collectors.joining(","));

                bw.write(String.join("|", "EKP", e.getEkipmanKodu(), e.getAd(), dilimStr));
                bw.newLine();
            }

            for (Rezervasyon r : rezervasyonlar) {
                bw.write(String.join(
                        "|",
                        "REZ",
                        r.getEkipmanKodu(),
                        r.getOgrenciNo(),
                        r.getTarih().toString(),
                        r.getBaslangic().toString(),
                        r.getBitis().toString()));
                bw.newLine();
            }
        }
    }

    private static List<ZamanDilimi> parseZamanDilimleri(String ham) {
        List<ZamanDilimi> liste = new ArrayList<>();
        if (ham == null || ham.isBlank()) {
            return liste;
        }
        for (String parca : ham.split(",")) {
            String[] saatler = parca.trim().split("~");
            if (saatler.length == 2) {
                liste.add(new ZamanDilimi(LocalTime.parse(saatler[0]), LocalTime.parse(saatler[1])));
            }
        }
        return liste;
    }
}
