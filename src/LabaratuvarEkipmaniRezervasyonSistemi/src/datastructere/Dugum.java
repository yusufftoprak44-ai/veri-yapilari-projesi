package datastructere;

import model.ekipman; // model paketindeki ekipman sınıfını içeri aktarıyoruz
                      // karışıklığı önlemek için ayrı ayrı paket ve yazarız

// Düğüm sınıfı
public class Dugum{
	public ekipman veri;  //  Düğümde ekipman nesnesini tutacak
	public Dugum sonraki;  
	
	public Dugum(ekipman veri){
		this.veri=veri;
		this.sonraki=null;  
	}
}
