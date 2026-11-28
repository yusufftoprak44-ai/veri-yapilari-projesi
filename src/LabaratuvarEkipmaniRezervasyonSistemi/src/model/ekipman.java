package model;

public class ekipman {
	private String ekipmanKodu;       // sayi cok buyuk olabiliceginden veya kodda
	                                  //karakter de olabileceginden String tercih ettim
	private String ekipmanAdi;
	


public ekipman(String ekipmanKodu,String ekipmanAdi, String ekipmanKategori) {
	this.ekipmanKodu=ekipmanKodu;
	this.ekipmanAdi=ekipmanAdi;
	
	
}
// getter ve setter metotlari
public String ekipmanKodu() {
	return ekipmanKodu;
}

public void setekipmanKodu(String ekipmanKodu) {
	this.ekipmanKodu=ekipmanKodu;
}
public String ekipmanAdi() {
	return ekipmanAdi;
}
public void setekipmanAdi(String ekipmanAdi) {
	this.ekipmanAdi=ekipmanAdi;
}

@ Override
public String toString() {
	return ekipmanAdi+"-- Ekipman kodu:"+ekipmanKodu;
} // buradaki toString arayuzde kodun nesnelerin daha duzgun gorunmelerini saglıyor.
 // yazdir metodu gibi düsünülenebilir


}