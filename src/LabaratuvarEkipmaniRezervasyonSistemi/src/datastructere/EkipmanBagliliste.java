package datastructere;
import model.ekipman; // model paketindeki ekipman sınıfını içeri aktarıyoruz

public class EkipmanBagliliste {
    private Dugum bas; 
        
    public EkipmanBagliliste() {
        this.bas = null;   // başta liste boş
    }

    // Ekipman ekleme metodu
    public void ekipmanEkle(ekipman yeniEkipman) {
        if (bas != null) {
            Dugum gezici = bas;
            while (gezici != null) {
                if (gezici.veri.ekipmanKodu().equalsIgnoreCase(yeniEkipman.ekipmanKodu())) {
                    System.out.println(" Bu ekipman kodu zaten kayıtlı!!!");
                    return; // Aynı kod varsa metottan çık 
                }
                gezici = gezici.sonraki;
            }
        }
        
        // ---EKLEME VE SİLME İŞLEMLERİ EKİPMANKODUNA GÖRE YAPILIYOR---

        // Ekleme işlemleri 
        Dugum yeniDugum = new Dugum(yeniEkipman);
        if (bas == null) {
            bas = yeniDugum;
        } else {
            Dugum gezici = bas;
            while (gezici.sonraki != null) {
                gezici = gezici.sonraki;
            }
            gezici.sonraki = yeniDugum;
        }
        System.out.println(" Ekipman eklendi.");
    }

    // Silme işlemleri
    public void ekipmanSil(String ekipmanKodu) {
        if (bas == null) {
            System.out.println("Liste boş!");
            return;
        }

        // Silinecek eleman listenin başında ise
        if (bas.veri.ekipmanKodu().equalsIgnoreCase(ekipmanKodu)) {
            bas = bas.sonraki; // Başı bir sonraki düğüme kaydır
            System.out.println("Başarıyla silindi.");
            return;
        }

        Dugum gezici = bas;
        
        // Gezicinin sonrakisi null olana ve aradığımız kodu bulana kadar ilerler
        while (gezici.sonraki != null) {
            if (gezici.sonraki.veri.ekipmanKodu().equalsIgnoreCase(ekipmanKodu)) {
                gezici.sonraki = gezici.sonraki.sonraki; 
                System.out.println("Başarıyla silindi.");
                return;
            }
            gezici = gezici.sonraki;
        }
        
        System.out.println("Aranan ekipman bulunamadı!!!");
    }
    
    
    // Yazdırma işlemi
    public void yazdir() {
    	if(bas==null) {
         System.out.println("Sistemde kayıtlı ekipman bulunmamaktadır");
    		return;
    	}
         System.out.println("-----LABARATUVARDAKİ EKİPMANLAR------------");
    	Dugum gezici=bas;
    	
    	while(gezici!=null) {
         System.out.println("Ekipman Kodu: " + gezici.veri.ekipmanKodu() + " | Adı: " + gezici.veri.ekipmanAdi());	
    		gezici=gezici.sonraki;
    	}
    	
    }
    // Ekipman guncelleme işlemi
 
    public boolean ekipmanBilgisiGuncelle(String arananKod, String yeniEkipmanAdi) {
        if (bas == null) {
            System.out.println("Listede ekipman yok!");
            return false;
        }

        Dugum gezici = bas;
        while (gezici != null) {
            if (gezici.veri.ekipmanKodu().equalsIgnoreCase(arananKod)) {
                
                gezici.veri.setekipmanAdi(yeniEkipmanAdi); 
                System.out.println("Ekipman bilgileri  güncellendi.");
                return true;
            }
            gezici = gezici.sonraki;
        }

        System.out.println("Aranan koda sahip ekipman bulunamadı!");
        return false;
    }
    
    
}