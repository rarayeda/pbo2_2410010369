package model;

public class FaktorSWOT {
    private int id;
    private String matriks;
    private String kategori;
    private String faktor;
    private double bobot;
    private double rating;
    private double skor;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMatriks() { return matriks; }
    public void setMatriks(String matriks) { this.matriks = matriks; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public String getFaktor() { return faktor; }
    public void setFaktor(String faktor) { this.faktor = faktor; }

    public double getBobot() { return bobot; }
    public void setBobot(double bobot) { this.bobot = bobot; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public double getSkor() { return skor; }
    public void setSkor(double skor) { this.skor = skor; }

    public double hitungSkor() {
        this.skor = this.bobot * this.rating;
        return this.skor;
    }
}