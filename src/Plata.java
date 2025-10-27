public class Plata {
    private Client client;
    private double suma;
    private String metoda;
    private String data;

    public Plata(Client client, double suma, String metoda, String data) {
        this.client = client;
        this.suma = suma;
        this.metoda = metoda;
        this.data = data;
    }

    public Client getClient() {
        return client;
    }

    public double getSuma() {
        return suma;
    }

    public String getMetoda() {
        return metoda;
    }

    public String getDataPlata() {
        return data;
    }

    @Override
    public String toString() {
        return "Plata [client=" + client.getEmail() + ", suma=" + suma + ", metoda=" + metoda + ", data=" + data + "]";
    }
}

