package datastructure;

import model.Rezervasyon;

public class RezervasyonYonetimi {
    private BagliListe<Rezervasyon> liste;
    private int sayac;

    public RezervasyonYonetimi() {
        this.liste = new BagliListe<>();
        this.sayac = 0;
    }

    public boolean cakismaVarMi(String ekipmanKodu, String tarih, String saatDilimi) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu) && temp.getTarih().equals(tarih)
                    && temp.getSaatDilimi().equals(saatDilimi)) {
                return true;
            }
        }

        return false;
    }

    public boolean rezervasyonEkle(String ogrenciNo, String ekipmanKodu, String tarih, String saatDilimi) {
        if (cakismaVarMi(ekipmanKodu, tarih, saatDilimi)) {
            System.err.println("Aynı ekipman aynı saat diliminde iki kez rezerve edilemez.");
            return false;
        }

        String rezervasyonId = "R-" + this.sayac;
        this.sayac++;
        Rezervasyon r = new Rezervasyon(rezervasyonId, ogrenciNo, ekipmanKodu, tarih, saatDilimi);

        this.liste.ekle(r);

        return true;
    }

    public boolean rezervasyonSil(String rezervasyonId) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = this.liste.getir(i);

            if (temp.getRezervasyonId().equals(rezervasyonId)) {
                this.liste.indeksIleSil(i);
                return true;
            }
        }

        return false;
    }

    public boolean rezervasyonGuncelle(String rezervasyonId, String ogrenciNo, String ekipmanKodu, String tarih,
            String saatDilimi) {
        Rezervasyon eskiKayit = rezervasyonIdGoreAra(rezervasyonId);

        if (eskiKayit == null) {
            System.out.println("Güncellenecek rezervasyon bulunamadı.");
            return false;
        }

        if (eskiKayit.getEkipmanKodu().equals(ekipmanKodu) && eskiKayit.getTarih().equals(tarih)
                && eskiKayit.getSaatDilimi().equals(saatDilimi)) {
            eskiKayit.setOgrenciNo(ogrenciNo);
            return true;
        }

        if (cakismaVarMi(ekipmanKodu, tarih, saatDilimi)) {
            System.out.println("Güncellemeye çalıştığınız bilgiler başka bir rezervasyon ile çakışıyor");

            return false;
        } else {
            eskiKayit.setOgrenciNo(ogrenciNo);
            eskiKayit.setEkipmanKodu(ekipmanKodu);
            eskiKayit.setTarih(tarih);
            eskiKayit.setSaatDilimi(saatDilimi);

            return true;
        }
    }

    public boolean ekipmaninRezervasyonuVarMi(String ekipmanKodu) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu)) {
                return true;
            }
        }

        return false;
    }

    public BagliListe<Rezervasyon> tumRezervasyonlariGetir() {
        BagliListe<Rezervasyon> kopya = new BagliListe<>();

        for (int i = 0; i < this.liste.boyut(); i++) {
            kopya.ekle(this.liste.getir(i));
        }

        return kopya;
    }

    public Rezervasyon rezervasyonIdGoreAra(String rezervasyonId) {
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getRezervasyonId().equals(rezervasyonId)) {
                return temp;
            }
        }

        return null;
    }

    public BagliListe<Rezervasyon> ogrenciyeGoreAra(String ogrenciNo) {
        BagliListe<Rezervasyon> bulunanlar = new BagliListe<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getOgrenciNo().equals(ogrenciNo)) {
                bulunanlar.ekle(temp);
            }
        }

        return bulunanlar;
    }

    public BagliListe<Rezervasyon> ekipmanaGoreAra(String ekipmanKodu) {
        BagliListe<Rezervasyon> bulunanlar = new BagliListe<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getEkipmanKodu().equals(ekipmanKodu)) {
                bulunanlar.ekle(temp);
            }
        }

        return bulunanlar;
    }

    public BagliListe<Rezervasyon> guneGoreAra(String tarih) {
        BagliListe<Rezervasyon> bulunanlar = new BagliListe<>();
        Rezervasyon temp;

        for (int i = 0; i < this.liste.boyut(); i++) {
            temp = liste.getir(i);

            if (temp.getTarih().equals(tarih)) {
                bulunanlar.ekle(temp);
            }
        }

        return bulunanlar;
    }

    public void tumRezervasyonlariYazdir() {
        if (this.liste.boyut() == 0) {
            System.out.println("Liste boş");
            return;
        }

        for (int i = 0; i < this.liste.boyut(); i++) {
            System.out.println("Eleman " + (i + 1));
            System.out.println(this.liste.getir(i));
        }
    }
}