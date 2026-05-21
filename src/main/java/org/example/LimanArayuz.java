package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class LimanArayuz extends Application {

    private TextArea gunlukAlani = new TextArea();
    private LimanSimulasyonMotoru motor;

    @Override
    public void start(Stage sahne) {
        // Motoru ilklendiriyoruz ve günlük alanına yazma görevini bağlıyoruz
        motor = new LimanSimulasyonMotoru(mesaj -> gunlukAlani.appendText(mesaj));

        Canvas denizTuvali = new Canvas(1100, 820);

        AnimationTimer denizAnimasyonu = new AnimationTimer() {
            double zaman = 0;

            @Override
            public void handle(long simdi) {
                zaman += 0.035;
                denizCiz(denizTuvali, zaman);
            }
        };
        denizAnimasyonu.start();

        gunlukAlani.setEditable(false);
        gunlukAlani.setStyle("""
            -fx-font-family: 'Consolas';
            -fx-font-size: 13px;
            -fx-control-inner-background: rgba(2,6,23,0.72);
            -fx-text-fill: #e0f2fe;
            -fx-border-color: #0284c7;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
        """);

        Label baslik = new Label("YENİ ARAÇ KAYDI");
        baslik.setStyle("""
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
        """);

        Label etiketPlaka = new Label("Plaka");
        Label etiketSaat = new Label("Gişe Saati");
        Label etiketTip = new Label("Araç Tipi");

        etiketPlaka.setStyle("-fx-text-fill: white;");
        etiketSaat.setStyle("-fx-text-fill: white;");
        etiketTip.setStyle("-fx-text-fill: white;");

        TextField metinKutusuPlaka = new TextField();
        metinKutusuPlaka.setPromptText("Örn: 34ABC123");

        TextField metinKutusuSaat = new TextField();
        metinKutusuSaat.setPromptText("Örn: 11.45");

        ComboBox<String> secimKutusuTip = new ComboBox<>();
        secimKutusuTip.getItems().addAll("1 - Ağır Vasıta", "2 - Otomobil");
        secimKutusuTip.getSelectionModel().selectFirst();

        Button butonEkle = new Button("ARAÇ KAYDET");
        butonEkle.setPrefHeight(42);
        butonEkle.setStyle("""
            -fx-background-color: linear-gradient(to right, #0284c7, #1d4ed8);
            -fx-text-fill: white;
            -fx-font-size: 14px;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        """);

        butonEkle.setOnAction(etkinlik -> {
            String plaka = metinKutusuPlaka.getText().trim().toUpperCase();
            String saatMetni = metinKutusuSaat.getText().trim();
            int tip = secimKutusuTip.getSelectionModel().getSelectedIndex() + 1;

            if (plaka.isEmpty() || saatMetni.isEmpty()) {
                gunlukAlani.appendText("HATA: Plaka ve saat boş bırakılamaz!\n");
                return;
            }

            try {
                double saat = Double.parseDouble(saatMetni);
                motor.aracEkle(plaka, saat, tip);
                metinKutusuPlaka.clear();
                metinKutusuSaat.clear();
            } catch (NumberFormatException istisna) {
                gunlukAlani.appendText("HATA: Geçersiz saat formatı!\n");
            }
        });

        GridPane formDizeni = new GridPane();
        formDizeni.setHgap(18);
        formDizeni.setVgap(10);

        formDizeni.add(etiketPlaka, 0, 0);
        formDizeni.add(etiketSaat, 1, 0);
        formDizeni.add(etiketTip, 2, 0);

        formDizeni.add(metinKutusuPlaka, 0, 1);
        formDizeni.add(metinKutusuSaat, 1, 1);
        formDizeni.add(secimKutusuTip, 2, 1);
        formDizeni.add(butonEkle, 3, 1);

        VBox aracPaneli = new VBox(14, baslik, formDizeni);
        aracPaneli.setPadding(new Insets(20));
        aracPaneli.setMaxWidth(720);
        aracPaneli.setStyle("""
            -fx-background-color: rgba(2,6,23,0.82);
            -fx-background-radius: 14;
            -fx-border-color: #0284c7;
            -fx-border-radius: 14;
        """);

        Button butonSimuleEt = new Button("▶  SİMÜLASYONU BAŞLAT");
        butonSimuleEt.setPrefSize(360, 55);
        butonSimuleEt.setStyle("""
            -fx-background-color: linear-gradient(to right, #15803d, #16a34a);
            -fx-text-fill: white;
            -fx-font-size: 20px;
            -fx-font-weight: bold;
            -fx-background-radius: 12;
            -fx-cursor: hand;
        """);
        butonSimuleEt.setOnAction(etkinlik -> {
            gunlukAlani.clear();
            motor.calistir();
        });

        Label raporBasligi = new Label("OPERASYON SONUÇ RAPORU");
        raporBasligi.setStyle("""
            -fx-text-fill: white;
            -fx-font-size: 18px;
            -fx-font-weight: bold;
        """);

        VBox raporPaneli = new VBox(10, raporBasligi, gunlukAlani);
        raporPaneli.setPadding(new Insets(16));
        raporPaneli.setStyle("""
            -fx-background-color: rgba(2,6,23,0.65);
            -fx-background-radius: 14;
            -fx-border-color: #0284c7;
            -fx-border-radius: 14;
        """);

        VBox.setVgrow(gunlukAlani, Priority.ALWAYS);
        VBox.setVgrow(raporPaneli, Priority.ALWAYS);

        VBox kullanıcıArayuzu = new VBox(18, aracPaneli, butonSimuleEt, raporPaneli);
        kullanıcıArayuzu.setPadding(new Insets(22));

        StackPane kokPanel = new StackPane(denizTuvali, kullanıcıArayuzu);

        denizTuvali.widthProperty().bind(kokPanel.widthProperty());
        denizTuvali.heightProperty().bind(kokPanel.heightProperty());

        sahne.setScene(new Scene(kokPanel, 1100, 820));
        sahne.setTitle("Liman Feribot Simülasyonu");
        sahne.show();
    }

    private void denizCiz(Canvas tuval, double t) {
        GraphicsContext grafikIcerigi = tuval.getGraphicsContext2D();

        double genislik = tuval.getWidth();
        double yukseklik = tuval.getHeight();

        grafikIcerigi.setFill(Color.rgb(3, 7, 18));
        grafikIcerigi.fillRect(0, 0, genislik, yukseklik);

        grafikIcerigi.setFill(Color.rgb(8, 22, 42));
        grafikIcerigi.fillRect(0, 0, genislik, yukseklik);

        grafikIcerigi.setStroke(Color.rgb(80, 180, 255, 0.22));
        grafikIcerigi.setLineWidth(2);

        for (int koordinatY = 240; koordinatY < yukseklik; koordinatY += 28) {
            grafikIcerigi.beginPath();

            for (int koordinatX = 0; koordinatX <= genislik; koordinatX += 12) {
                double dalgaYüksekligi =
                        Math.sin((koordinatX * 0.025) + t + koordinatY * 0.03) * 14
                                + Math.sin((koordinatX * 0.045) - t * 1.7) * 7;

                double yeniY = koordinatY + dalgaYüksekligi;

                if (koordinatX == 0) {
                    grafikIcerigi.moveTo(koordinatX, yeniY);
                } else {
                    grafikIcerigi.lineTo(koordinatX, yeniY);
                }
            }

            grafikIcerigi.stroke();
        }

        grafikIcerigi.setStroke(Color.rgb(180, 230, 255, 0.35));
        grafikIcerigi.setLineWidth(1.2);

        for (int i = 0; i < 18; i++) {
            double koordinatX = (i * 90 + t * 70) % (genislik + 120) - 120;
            double koordinatY = 350 + Math.sin(t + i) * 80 + i * 18;
            grafikIcerigi.strokeLine(koordinatX, koordinatY, koordinatX + 70, koordinatY + 8);
        }

        grafikIcerigi.setFill(Color.rgb(255, 255, 255, 0.08));

        for (int i = 0; i < 40; i++) {
            double koordinatX = (i * 53 + t * 120) % genislik;
            double koordinatY = 330 + ((i * 37) % 420);
            grafikIcerigi.fillOval(koordinatX, koordinatY, 3, 3);
        }

        grafikIcerigi.setStroke(Color.rgb(180, 220, 255, 0.25));
        grafikIcerigi.setLineWidth(1);

        for (int i = 0; i < 20; i++) {
            double koordinatX = (i * 80 + t * 90) % genislik;
            grafikIcerigi.strokeLine(koordinatX, 0, koordinatX - 30, yukseklik);
        }

        double gemiY = 230 + Math.sin(t) * 8;

        grafikIcerigi.setFill(Color.rgb(240, 248, 255, 0.96));
        grafikIcerigi.fillRect(genislik - 330, gemiY, 230, 45);

        grafikIcerigi.setFill(Color.rgb(255, 255, 255, 0.98));
        grafikIcerigi.fillRect(genislik - 285, gemiY - 45, 130, 48);

        grafikIcerigi.setFill(Color.rgb(220, 230, 240, 0.98));
        grafikIcerigi.fillPolygon(
                new double[]{genislik - 350, genislik - 75, genislik - 115, genislik - 315},
                new double[]{gemiY + 45, gemiY + 45, gemiY + 85, gemiY + 85},
                4
        );

        grafikIcerigi.setStroke(Color.rgb(255, 255, 255, 0.95));
        grafikIcerigi.setLineWidth(2);
        grafikIcerigi.strokeLine(genislik - 220, gemiY - 45, genislik - 220, gemiY - 110);

        grafikIcerigi.setFill(Color.rgb(255, 255, 200, 0.95));

        for (int i = 0; i < 5; i++) {
            grafikIcerigi.fillOval(genislik - 270 + i * 24, gemiY - 25, 8, 8);
        }

        grafikIcerigi.setStroke(Color.rgb(255, 255, 255, 0.55));
        grafikIcerigi.setLineWidth(1.5);
        grafikIcerigi.strokeLine(genislik - 250, gemiY - 110, genislik - 180, gemiY - 60);
    }

    public static void main(String[] args) {
        launch(args);
    }
}