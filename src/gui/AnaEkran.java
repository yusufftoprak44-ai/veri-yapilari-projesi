package gui;

import dosyaislemleri.DosyaYoneticisi;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.Ekipman;
import model.Rezervasyon;
import model.ZamanDilimi;
import service.LabYonetim;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnaEkran {
    private static final Path VERI_DOSYASI = Paths.get("veriler.lab");
    private static final int MAX_SAAT = 4;

    private final LabYonetim yonetim = new LabYonetim();
    private TableView<Ekipman> ekipmanTablosu;
    private TableView<Rezervasyon> rezTablosu;
    private ComboBox<Ekipman> cmbEkipman;
    private Label durumLabel;
    private boolean degisiklikVar = false;

    public void baslat(Stage stage) {
        durumLabel = new Label("Hazır");
        durumLabel.getStyleClass().add("durum-yazi");

        try {
            DosyaYoneticisi.dosyadanYukle(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
            yonetim.sayaciGuncelle();
            durumLabel.setText("Yüklendi: " + VERI_DOSYASI);
        } catch (IOException ex) {
            uyari("Dosya okuma hatası: " + ex.getMessage());
        }

        Label baslik = new Label("Laboratuvar Ekipmanı Rezervasyon Sistemi");
        baslik.getStyleClass().add("baslik-yazi");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button btnYukle = new Button("Dosyadan Yükle");
        btnYukle.getStyleClass().add("btn-ikincil");
        Button btnKaydet = new Button("Kaydet");
        btnKaydet.getStyleClass().add("btn-yesil");

        btnYukle.setOnAction(e -> {
            if (degisiklikVar) {
                Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
                onay.setTitle("Onay");
                onay.setHeaderText(null);
                onay.setContentText("Şu anda yaptığınız kaydedilmemiş değişiklikler kaybolacaktır. Dosyadan tekrar yüklemek istiyor musunuz?");
                ButtonType sonuc = onay.showAndWait().orElse(ButtonType.CANCEL);
                if (sonuc != ButtonType.OK) {
                    return;
                }
            }
            try {
                DosyaYoneticisi.dosyadanYukle(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
                yonetim.sayaciGuncelle();
                tablolariYenile();
                durumNormale("Veriler dosyadan yenilendi.");
            } catch (IOException ex) {
                uyari("Yükleme hatası: " + ex.getMessage());
            }
        });
        btnKaydet.setOnAction(e -> kaydet());

        VBox baslikKutusu = new VBox(2, baslik, durumLabel);
        HBox ustBar = new HBox(12, baslikKutusu, bosluk, btnYukle, btnKaydet);
        ustBar.getStyleClass().add("ust-bar");
        ustBar.setAlignment(Pos.CENTER_LEFT);

        TabPane sekmeler = new TabPane();
        sekmeler.getTabs().addAll(
                new Tab("Ekipmanlar", ekipmanPaneli()),
                new Tab("Rezervasyonlar", rezervasyonPaneli()),
                new Tab("Sorgula / Boş Dilim", sorgulamaPaneli())
        );
        for (Tab t : sekmeler.getTabs()) {
            t.setClosable(false);
        }

        BorderPane kok = new BorderPane();
        kok.setTop(ustBar);
        kok.setCenter(sekmeler);

        tablolariYenile();

        Scene scene = new Scene(kok, 1080, 700);
        String css = getClass().getResource("style.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Laboratuvar Ekipmanı Rezervasyon Sistemi");
        stage.setScene(scene);
        stage.show();
    }

    private VBox ekipmanPaneli() {
        ekipmanTablosu = new TableView<>();
        TableColumn<Ekipman, String> cKod = new TableColumn<>("Kod");
        cKod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanKodu()));
        TableColumn<Ekipman, String> cAd = new TableColumn<>("Ekipman Adı");
        cAd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanAdi()));
        TableColumn<Ekipman, String> cKat = new TableColumn<>("Kategori");
        cKat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKategori()));
        TableColumn<Ekipman, String> cSaat = new TableColumn<>("Çalışma Saatleri");
        cSaat.setCellValueFactory(d -> new SimpleStringProperty("09:00 - 17:00"));
        ekipmanTablosu.getColumns().addAll(cKod, cAd, cKat, cSaat);
        ekipmanTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(ekipmanTablosu, Priority.ALWAYS);

        TextField txtKod = new TextField();
        txtKod.setPromptText("Örn: OSL-01");
        TextField txtAd = new TextField();
        txtAd.setPromptText("Ekipman adı");

        ComboBox<String> cmbKategori = new ComboBox<>(FXCollections.observableArrayList(LabYonetim.KATEGORILER));
        cmbKategori.setValue(LabYonetim.KATEGORILER[0]);
        cmbKategori.setPrefWidth(160);

        Button btnEkle = new Button("Ekle");
        btnEkle.getStyleClass().add("btn-yesil");
        Button btnGuncelle = new Button("Güncelle");
        Button btnSil = new Button("Sil");
        btnSil.getStyleClass().add("btn-tehlike");
        Button btnEkipTemizle = new Button("Temizle");
        btnEkipTemizle.getStyleClass().add("btn-ikincil");

        Runnable ekipFormTemizle = () -> {
            ekipmanTablosu.getSelectionModel().clearSelection();
            txtKod.clear();
            txtAd.clear();
            cmbKategori.setValue(LabYonetim.KATEGORILER[0]);
        };
        btnEkipTemizle.setOnAction(e -> ekipFormTemizle.run());

        ekipmanTablosu.setRowFactory(tv -> {
            TableRow<Ekipman> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    ekipFormTemizle.run();
                } else if (event.getClickCount() == 1 && row.getItem() == ekipmanTablosu.getSelectionModel().getSelectedItem()) {
                    if (Boolean.TRUE.equals(row.getProperties().get("wasSelected"))) {
                        ekipFormTemizle.run();
                        row.getProperties().put("wasSelected", false);
                    } else {
                        row.getProperties().put("wasSelected", true);
                    }
                }
            });
            row.selectedProperty().addListener((obs, oldSel, newSel) -> {
                if (!newSel) {
                    row.getProperties().put("wasSelected", false);
                }
            });
            return row;
        });

        btnEkle.setOnAction(e -> {
            String hata = yonetim.ekipmanEkle(txtKod.getText(), txtAd.getText(), cmbKategori.getValue(), null);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                txtKod.clear();
                txtAd.clear();
                cmbKategori.setValue(LabYonetim.KATEGORILER[0]);
            }
        });

        btnGuncelle.setOnAction(e -> {
            String hata = yonetim.ekipmanGuncelle(txtKod.getText(), txtAd.getText(), cmbKategori.getValue(), null);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
            }
        });

        btnSil.setOnAction(e -> {
            Ekipman secili = ekipmanTablosu.getSelectionModel().getSelectedItem();
            String kod = (secili != null) ? secili.getEkipmanKodu() : txtKod.getText();
            String hata = yonetim.ekipmanSil(kod);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
            }
        });

        ekipmanTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                txtKod.setText(yeni.getEkipmanKodu());
                txtAd.setText(yeni.getEkipmanAdi());
                cmbKategori.setValue(yeni.getKategori());
            }
        });

        HBox form = new HBox(10,
                new Label("Kod:"), txtKod,
                new Label("Ad:"), txtAd,
                new Label("Kategori:"), cmbKategori
        );
        form.setAlignment(Pos.CENTER_LEFT);

        HBox butonlar = new HBox(8, btnEkle, btnGuncelle, btnSil, btnEkipTemizle);
        VBox kart = new VBox(12, form, butonlar);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, ekipmanTablosu);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private VBox rezervasyonPaneli() {
        rezTablosu = new TableView<>();
        TableColumn<Rezervasyon, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRezervasyonId()));
        TableColumn<Rezervasyon, String> cOgr = new TableColumn<>("Öğrenci No");
        cOgr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOgrenciNo()));
        TableColumn<Rezervasyon, String> cEkip = new TableColumn<>("Ekipman");
        cEkip.setCellValueFactory(d -> {
            Ekipman e = yonetim.ekipmanBul(d.getValue().getEkipmanKodu());
            String yazi = (e != null) ? e.getEkipmanKodu() + " - " + e.getEkipmanAdi() : d.getValue().getEkipmanKodu();
            return new SimpleStringProperty(yazi);
        });
        TableColumn<Rezervasyon, String> cTarih = new TableColumn<>("Tarih");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTarih().toString()));
        TableColumn<Rezervasyon, String> cSaat = new TableColumn<>("Saat");
        cSaat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBaslangic() + "-" + d.getValue().getBitis()));
        rezTablosu.getColumns().addAll(cId, cOgr, cEkip, cTarih, cSaat);
        rezTablosu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(rezTablosu, Priority.ALWAYS);

        TextField txtOgr = new TextField();
        txtOgr.setPromptText("Öğrenci no");

        cmbEkipman = new ComboBox<>();
        cmbEkipman.setPromptText("Ekipman seçin");
        cmbEkipman.setPrefWidth(260);

        DatePicker dpTarih = new DatePicker(LocalDate.now());

        List<ToggleButton> saatButonlari = new ArrayList<>();
        HBox saatKutusu = new HBox(8);
        saatKutusu.setAlignment(Pos.CENTER_LEFT);
        for (int saat = 9; saat < 17; saat++) {
            String etiket = String.format("%02d:00-%02d:00", saat, saat + 1);
            ToggleButton btn = new ToggleButton(etiket);
            btn.getStyleClass().add("saat-btn");
            btn.setUserData(saat);
            btn.setOnAction(e -> {
                long seciliSayisi = saatButonlari.stream().filter(ToggleButton::isSelected).count();
                if (seciliSayisi > MAX_SAAT) {
                    btn.setSelected(false);
                    uyari("Tek seferde en fazla " + MAX_SAAT + " saat seçebilirsiniz.");
                }
            });
            saatButonlari.add(btn);
            saatKutusu.getChildren().add(btn);
        }

        Runnable butonlariYenile = () -> {
            Ekipman seciliEkip = cmbEkipman.getValue();
            String kod = (seciliEkip != null) ? seciliEkip.getEkipmanKodu() : null;
            LocalDate gun = dpTarih.getValue();
            Rezervasyon seciliRez = rezTablosu.getSelectionModel().getSelectedItem();
            String haricId = (seciliRez != null) ? seciliRez.getRezervasyonId() : null;
            for (ToggleButton btn : saatButonlari) {
                int s = (int) btn.getUserData();
                boolean dolu = (kod != null && gun != null)
                        && yonetim.cakismaVarMi(kod, gun, LocalTime.of(s, 0), LocalTime.of(s + 1, 0), haricId);
                btn.setDisable(dolu);
                if (dolu) {
                    btn.setSelected(false);
                }
            }
        };

        cmbEkipman.setOnAction(e -> butonlariYenile.run());
        dpTarih.setOnAction(e -> butonlariYenile.run());

        Button btnEkle = new Button("Oluştur");
        btnEkle.getStyleClass().add("btn-yesil");
        Button btnGuncelle = new Button("Seçiliyi Güncelle");
        Button btnSil = new Button("Seçiliyi Sil");
        btnSil.getStyleClass().add("btn-tehlike");
        Button btnRezTemizle = new Button("Temizle");
        btnRezTemizle.getStyleClass().add("btn-ikincil");

        Runnable rezFormTemizle = () -> {
            rezTablosu.getSelectionModel().clearSelection();
            txtOgr.clear();
            cmbEkipman.setValue(null);
            dpTarih.setValue(LocalDate.now());
            saatButonlari.forEach(b -> {
                b.setSelected(false);
                b.setDisable(false);
            });
        };
        btnRezTemizle.setOnAction(e -> rezFormTemizle.run());

        rezTablosu.setRowFactory(tv -> {
            TableRow<Rezervasyon> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (row.isEmpty()) {
                    rezFormTemizle.run();
                } else if (event.getClickCount() == 1 && row.getItem() == rezTablosu.getSelectionModel().getSelectedItem()) {
                    if (Boolean.TRUE.equals(row.getProperties().get("wasSelected"))) {
                        rezFormTemizle.run();
                        row.getProperties().put("wasSelected", false);
                    } else {
                        row.getProperties().put("wasSelected", true);
                    }
                }
            });
            row.selectedProperty().addListener((obs, oldSel, newSel) -> {
                if (!newSel) {
                    row.getProperties().put("wasSelected", false);
                }
            });
            return row;
        });
        Button btnTarihSirala = new Button("Tarihe Göre Sırala");
        btnTarihSirala.getStyleClass().add("btn-ikincil");
        Button btnAdSirala = new Button("Ekipman Adına Göre Sırala");
        btnAdSirala.getStyleClass().add("btn-ikincil");

        btnEkle.setOnAction(e -> {
            LocalTime[] aralik = seciliAralik(saatButonlari);
            if (aralik == null) {
                return;
            }
            String hata = yonetim.rezervasyonEkle(txtOgr.getText(), cmbEkipman.getValue() != null ? cmbEkipman.getValue().getEkipmanKodu() : null, dpTarih.getValue(), aralik[0], aralik[1]);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                butonlariYenile.run();
                saatButonlari.forEach(b -> b.setSelected(false));
            }
        });

        btnGuncelle.setOnAction(e -> {
            Rezervasyon secili = rezTablosu.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyari("Önce tablodan bir rezervasyon seçin.");
                return;
            }
            LocalTime[] aralik = seciliAralik(saatButonlari);
            if (aralik == null) {
                return;
            }
            String hata = yonetim.rezervasyonGuncelle(
                    secili.getRezervasyonId(), txtOgr.getText(), cmbEkipman.getValue() != null ? cmbEkipman.getValue().getEkipmanKodu() : null, dpTarih.getValue(), aralik[0], aralik[1]);
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                butonlariYenile.run();
            }
        });

        btnSil.setOnAction(e -> {
            Rezervasyon secili = rezTablosu.getSelectionModel().getSelectedItem();
            if (secili == null) {
                uyari("Önce silinecek rezervasyonu seçin.");
                return;
            }
            String hata = yonetim.rezervasyonSil(secili.getRezervasyonId());
            if (hata != null) {
                uyari(hata);
            } else {
                tablolariYenile();
                degisiklikYapildi();
                butonlariYenile.run();
            }
        });

        btnTarihSirala.setOnAction(e -> {
            yonetim.tariheGoreSirala();
            tablolariYenile();
        });

        btnAdSirala.setOnAction(e -> {
            yonetim.ekipmanAdinaGoreSirala();
            tablolariYenile();
        });

        rezTablosu.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> {
            if (yeni != null) {
                txtOgr.setText(yeni.getOgrenciNo());
                cmbEkipman.setValue(yonetim.ekipmanBul(yeni.getEkipmanKodu()));
                dpTarih.setValue(yeni.getTarih());
                butonlariYenile.run();
                for (ToggleButton btn : saatButonlari) {
                    int s = (int) btn.getUserData();
                    boolean icinde = !LocalTime.of(s, 0).isBefore(yeni.getBaslangic())
                            && LocalTime.of(s + 1, 0).compareTo(yeni.getBitis()) <= 0;
                    btn.setSelected(icinde);
                }
            }
        });

        HBox ustForm = new HBox(10,
                new Label("Öğrenci No:"), txtOgr,
                new Label("Ekipman:"), cmbEkipman,
                new Label("Tarih:"), dpTarih
        );
        ustForm.setAlignment(Pos.CENTER_LEFT);

        Label saatBaslik = new Label("Saat Seçimi (en fazla " + MAX_SAAT + " ardışık saat, kırmızı = dolu):");

        Region araBosluk = new Region();
        HBox.setHgrow(araBosluk, Priority.ALWAYS);
        HBox butonlar = new HBox(8, btnEkle, btnGuncelle, btnSil, btnRezTemizle, araBosluk, btnTarihSirala, btnAdSirala);

        VBox kart = new VBox(12, ustForm, saatBaslik, saatKutusu, butonlar);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, rezTablosu);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private LocalTime[] seciliAralik(List<ToggleButton> saatButonlari) {
        List<Integer> secilenler = new ArrayList<>();
        for (ToggleButton btn : saatButonlari) {
            if (btn.isSelected()) {
                secilenler.add((int) btn.getUserData());
            }
        }
        if (secilenler.isEmpty()) {
            uyari("En az 1 saat dilimi seçmelisiniz.");
            return null;
        }
        Collections.sort(secilenler);
        for (int i = 1; i < secilenler.size(); i++) {
            if (secilenler.get(i) != secilenler.get(i - 1) + 1) {
                uyari("Lütfen ardışık saat dilimleri seçin.");
                return null;
            }
        }
        return new LocalTime[]{
                LocalTime.of(secilenler.get(0), 0),
                LocalTime.of(secilenler.get(secilenler.size() - 1) + 1, 0)
        };
    }

    private VBox sorgulamaPaneli() {
        TextField txtEkipKod = new TextField();
        txtEkipKod.setPromptText("Ekipman kodu");

        TextField txtEkipAd = new TextField();
        txtEkipAd.setPromptText("Ekipman adı");

        ComboBox<String> cmbKatFiltre = new ComboBox<>();
        cmbKatFiltre.getItems().add("Tümü");
        cmbKatFiltre.getItems().addAll(LabYonetim.KATEGORILER);
        cmbKatFiltre.setValue("Tümü");

        TextField txtOgr = new TextField();
        txtOgr.setPromptText("Öğrenci no");

        DatePicker dpTarih = new DatePicker();
        dpTarih.setPromptText("Tarih");

        ComboBox<String> cmbSaat = new ComboBox<>();
        cmbSaat.getItems().add("Tümü");
        for (int s = 9; s < 17; s++) {
            cmbSaat.getItems().add(String.format("%02d:00-%02d:00", s, s + 1));
        }
        cmbSaat.setValue("Tümü");

        TableView<Rezervasyon> sonucTablo = new TableView<>();
        TableColumn<Rezervasyon, String> cId = new TableColumn<>("ID");
        cId.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRezervasyonId()));
        TableColumn<Rezervasyon, String> cOgr = new TableColumn<>("Öğrenci No");
        cOgr.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOgrenciNo()));
        TableColumn<Rezervasyon, String> cKod = new TableColumn<>("Ekipman Kodu");
        cKod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEkipmanKodu()));
        TableColumn<Rezervasyon, String> cAd = new TableColumn<>("Ekipman Adı");
        cAd.setCellValueFactory(d -> {
            Ekipman e = yonetim.ekipmanBul(d.getValue().getEkipmanKodu());
            return new SimpleStringProperty(e != null ? e.getEkipmanAdi() : "-");
        });
        TableColumn<Rezervasyon, String> cKat = new TableColumn<>("Kategori");
        cKat.setCellValueFactory(d -> {
            Ekipman e = yonetim.ekipmanBul(d.getValue().getEkipmanKodu());
            return new SimpleStringProperty(e != null ? e.getKategori() : "-");
        });
        TableColumn<Rezervasyon, String> cTarih = new TableColumn<>("Tarih");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTarih().toString()));
        TableColumn<Rezervasyon, String> cSaat = new TableColumn<>("Saat");
        cSaat.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBaslangic() + "-" + d.getValue().getBitis()));

        sonucTablo.getColumns().addAll(cId, cOgr, cKod, cAd, cKat, cTarih, cSaat);
        sonucTablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        sonucTablo.setPlaceholder(new Label("Henüz arama yapılmadı veya eşleşen kayıt yok."));
        VBox.setVgrow(sonucTablo, Priority.ALWAYS);

        Label bosDilimLabel = new Label("Boş zaman dilimi sorgulamak için ekipman kodu ve tarih girin.");
        bosDilimLabel.setWrapText(true);

        Button btnAra = new Button("Rezervasyon Ara");
        Button btnTemizle = new Button("Temizle");
        btnTemizle.getStyleClass().add("btn-ikincil");
        Button btnBos = new Button("Boş Zaman Dilimlerini Göster");
        btnBos.getStyleClass().add("btn-yesil");

        btnAra.setOnAction(e -> {
            LocalTime bas = null;
            LocalTime bit = null;
            String seciliSaat = cmbSaat.getValue();
            if (seciliSaat != null && !"Tümü".equals(seciliSaat)) {
                String[] parca = seciliSaat.split("-");
                bas = LocalTime.parse(parca[0]);
                bit = LocalTime.parse(parca[1]);
            }
            List<Rezervasyon> bulunan = yonetim.filtrele(
                    txtEkipKod.getText(),
                    txtEkipAd.getText(),
                    cmbKatFiltre.getValue(),
                    txtOgr.getText(),
                    dpTarih.getValue(),
                    bas,
                    bit
            );
            sonucTablo.setItems(FXCollections.observableArrayList(bulunan));
            sonucTablo.refresh();
            bosDilimLabel.setText(bulunan.size() + " adet rezervasyon bulundu.");
        });

        btnTemizle.setOnAction(e -> {
            txtEkipKod.clear();
            txtEkipAd.clear();
            cmbKatFiltre.setValue("Tümü");
            txtOgr.clear();
            dpTarih.setValue(null);
            cmbSaat.setValue("Tümü");
            sonucTablo.getItems().clear();
            bosDilimLabel.setText("Filtreler temizlendi.");
        });

        btnBos.setOnAction(e -> {
            if (txtEkipKod.getText().isBlank() || dpTarih.getValue() == null) {
                uyari("Boş dilim sorgulamak için ekipman kodu ve tarih girin.");
                return;
            }
            Ekipman ekip = yonetim.ekipmanBul(txtEkipKod.getText());
            if (ekip == null) {
                uyari("Bu koda sahip ekipman bulunamadı.");
                return;
            }
            List<ZamanDilimi> boslar = yonetim.bosDilimleriGetir(txtEkipKod.getText(), dpTarih.getValue());
            if (boslar.isEmpty()) {
                bosDilimLabel.setText(ekip.getEkipmanAdi() + " (" + ekip.getEkipmanKodu() + ") için " + dpTarih.getValue() + " tarihinde boş dilim yok.");
            } else {
                StringBuilder sb = new StringBuilder();
                sb.append(ekip.getEkipmanAdi()).append(" (").append(ekip.getEkipmanKodu()).append(") - ").append(dpTarih.getValue()).append(" boş saatler: ");
                for (int i = 0; i < boslar.size(); i++) {
                    if (i > 0) sb.append(" | ");
                    sb.append(boslar.get(i));
                }
                bosDilimLabel.setText(sb.toString());
            }
        });

        GridPane filtreGrid = new GridPane();
        filtreGrid.setHgap(10);
        filtreGrid.setVgap(10);
        filtreGrid.addRow(0,
                new Label("Ekipman Kodu:"), txtEkipKod,
                new Label("Ekipman Adı:"), txtEkipAd,
                new Label("Kategori:"), cmbKatFiltre
        );
        filtreGrid.addRow(1,
                new Label("Öğrenci No:"), txtOgr,
                new Label("Tarih:"), dpTarih,
                new Label("Saat Dilimi:"), cmbSaat
        );

        HBox butonlar = new HBox(10, btnAra, btnBos, btnTemizle);
        butonlar.setAlignment(Pos.CENTER_LEFT);

        VBox kart = new VBox(12, filtreGrid, butonlar, bosDilimLabel);
        kart.getStyleClass().add("kart");

        VBox kutu = new VBox(12, kart, sonucTablo);
        kutu.setPadding(new Insets(16));
        return kutu;
    }

    private void tablolariYenile() {
        List<Ekipman> eListe = yonetim.getEkipmanlar().listeyeCevir();
        ekipmanTablosu.setItems(FXCollections.observableArrayList(eListe));
        ekipmanTablosu.refresh();
        rezTablosu.setItems(FXCollections.observableArrayList(yonetim.getRezervasyonlar().listeyeCevir()));
        rezTablosu.refresh();

        if (cmbEkipman != null) {
            Ekipman secili = cmbEkipman.getValue();
            cmbEkipman.setItems(FXCollections.observableArrayList(eListe));
            if (secili != null) {
                Ekipman guncel = yonetim.ekipmanBul(secili.getEkipmanKodu());
                if (guncel != null) {
                    cmbEkipman.setValue(guncel);
                }
            }
        }
    }

    private void degisiklikYapildi() {
        degisiklikVar = true;
        durumLabel.getStyleClass().remove("durum-yazi");
        if (!durumLabel.getStyleClass().contains("durum-uyari")) {
            durumLabel.getStyleClass().add("durum-uyari");
        }
        durumLabel.setText("Değişiklikler kaydedilmedi!");
    }

    private void durumNormale(String mesaj) {
        degisiklikVar = false;
        durumLabel.getStyleClass().remove("durum-uyari");
        if (!durumLabel.getStyleClass().contains("durum-yazi")) {
            durumLabel.getStyleClass().add("durum-yazi");
        }
        durumLabel.setText(mesaj);
    }

    private void kaydet() {
        try {
            DosyaYoneticisi.dosyayaKaydet(VERI_DOSYASI, yonetim.getEkipmanlar(), yonetim.getRezervasyonlar());
            durumNormale("Değişiklikler kaydedildi.");
        } catch (IOException ex) {
            uyari("Kaydetme hatası: " + ex.getMessage());
        }
    }

    private void uyari(String mesaj) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Uyarı");
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
}
