package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Rezervasyon {
    private String rezervasyonId;
    private String ogrenciNo;
    private String ekipmanKodu;
    private LocalDate tarih;
    private LocalTime baslangic;
    private LocalTime bitis;

    public Rezervasyon(String rezervasyonId, String ogrenciNo, String ekipmanKodu,
                       LocalDate tarih, LocalTime baslangic, LocalTime bitis) {
        this.rezervasyonId = rezervasyonId;
        this.ogrenciNo = ogrenciNo;
        this.ekipmanKodu = ekipmanKodu;
        this.tarih = tarih;
        this.baslangic = baslangic;
        this.bitis = bitis;
    }

    public String getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(String rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public String getOgrenciNo() {
        return ogrenciNo;
    }

    public void setOgrenciNo(String ogrenciNo) {
        this.ogrenciNo = ogrenciNo;
    }

    public String getEkipmanKodu() {
        return ekipmanKodu;
    }

    public void setEkipmanKodu(String ekipmanKodu) {
        this.ekipmanKodu = ekipmanKodu;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }

    public LocalTime getBaslangic() {
        return baslangic;
    }

    public void setBaslangic(LocalTime baslangic) {
        this.baslangic = baslangic;
    }

    public LocalTime getBitis() {
        return bitis;
    }

    public void setBitis(LocalTime bitis) {
        this.bitis = bitis;
    }

    @Override
    public String toString() {
        return rezervasyonId + " | " + ekipmanKodu + " | " + ogrenciNo + " | " + tarih + " " + baslangic + "-" + bitis;
    }
}
