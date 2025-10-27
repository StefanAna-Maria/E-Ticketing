public class Bilet {
    private Eveniment eveniment;
    private Client client;

    public Bilet(Eveniment eveniment, Client client) {
        this.eveniment = eveniment;
        this.client = client;
    }

    public Eveniment getEveniment() {
        return eveniment;
    }

    public Client getClient() {
        return client;
    }
}
