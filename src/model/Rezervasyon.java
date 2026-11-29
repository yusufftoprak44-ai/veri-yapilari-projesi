package model;

public class Rezervasyon {
    private String rezervasyonId;
    private String ogrenciNo;
    private String ekipmanKodu;
    private String tarih;
    private String saatDilimi;

    public Rezervasyon(String rezervasyonId, String ogrenciNo, String ekipmanKodu, String tarih, String saatDilimi) {
        this.rezervasyonId = rezervasyonId;
        this.ogrenciNo = ogrenciNo;
        this.ekipmanKodu = ekipmanKodu;
        this.tarih = tarih;
        this.saatDilimi = saatDilimi;
    }

    public String getRezervasyonId() {
        return this.rezervasyonId;
    }

    public void setRezervasyonId(String rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public String getOgrenciNo() {
        return this.ogrenciNo;
    }

    public void setOgrenciNo(String ogrenciNo) {
        this.ogrenciNo = ogrenciNo;
    }

    public String getEkipmanKodu() {
        return this.ekipmanKodu;
    }

    public void setEkipmanKodu(String ekipmanKodu) {
        this.ekipmanKodu = ekipmanKodu;
    }

    public String getTarih() {
        return this.tarih;
    }

    public void setTarih(String tarih) {
        this.tarih = tarih;
    }

    public String getSaatDilimi() {
        return this.saatDilimi;
    }

    public void setSaatDilimi(String saatDilimi) {
        this.saatDilimi = saatDilimi;
    }

    @Override
    public String toString() {
        return "ID: " + rezervasyonId + ", Öğrenci no: " + ogrenciNo + ", Ekipman kodu: " + ekipmanKodu + ", Tarih: " + tarih
                + " (" + saatDilimi + ")";
    }
}