package model;

import java.time.LocalTime;

public class ZamanDilimi {
    private LocalTime baslangic;
    private LocalTime bitis;

    public ZamanDilimi(LocalTime baslangic, LocalTime bitis) {
        this.baslangic = baslangic;
        this.bitis = bitis;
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

    public boolean cakisiyorMu(LocalTime digerBas, LocalTime digerBit) {
        return baslangic.isBefore(digerBit) && digerBas.isBefore(bitis);
    }

    @Override
    public String toString() {
        return baslangic + "-" + bitis;
    }
}
