public class Eveniment {
    private String nume;
    private String data;
    private Locatie locatie;
    private int bileteDisponibile;
    private double pretBilet;

    public Eveniment(String nume, String data, Locatie locatie, int bileteDisponibile, double pretBilet) {
        this.nume = nume;
        this.data = data;
        this.locatie = locatie;
        this.bileteDisponibile = bileteDisponibile;
        this.pretBilet = pretBilet;
    }


    public String getNume() {
        return nume;
    }

    public String getData() {
        return data;
    }

    public Locatie getLocatie() {
        return locatie;
    }

    public int getBileteDisponibile() {
        return bileteDisponibile;
    }

    public double getPretBilet() {
        return pretBilet;
    }

    public void scadeBilet() {
        bileteDisponibile--;
    }

    public void cresteBilet() {
        bileteDisponibile++;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setBileteDisponibile(int bileteDisponibile) {
        this.bileteDisponibile = bileteDisponibile;
    }

    @Override
    public String toString() {
        return nume + " | " + data + " | " + locatie + " | Pret: " + pretBilet + " RON | Bilete disponibile: " + bileteDisponibile;
    }
}
