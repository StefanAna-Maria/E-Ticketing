import java.util.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.sql.Timestamp;

public class ServiciuETicketing {
    private Map<String, Client> clienti = new HashMap<>();
    private Map<String, Eveniment> evenimente = new TreeMap<>();
    private List<Bilet> bilete = new ArrayList<>();
    private List<Plata> plati = new ArrayList<>();

    public void inregistreazaClient(Client client) {
        clienti.put(client.getEmail(), client);
    }

    public Client autentificareClient(String email) {
        return clienti.get(email);
    }

    public void adaugaEveniment(Eveniment e) {
        evenimente.put(e.getNume(), e);
    }

    public void modificaEveniment(String numeEveniment, String nouaData, int noiBilete) {
        Eveniment e = evenimente.get(numeEveniment);
        if (e != null) {
            e.setData(nouaData);
            e.setBileteDisponibile(noiBilete);
            System.out.println("Evenimentul a fost modificat.");
        } else {
            System.out.println("Eveniment inexistent.");
        }
    }

    public void anuleazaEveniment(String nume) {
        if (evenimente.containsKey(nume)) {
            evenimente.remove(nume);
            System.out.println("Eveniment anulat.");
        } else {
            System.out.println("Evenimentul nu exista.");
        }
    }

    public void afiseazaEvenimente() {
        for (Eveniment e : evenimente.values()) {
            System.out.println(e);
        }
    }

    public Eveniment cautaEveniment(String nume) {
        return evenimente.get(nume);
    }

    public void verificaDisponibilitate(String numeEveniment) {
        Eveniment e = evenimente.get(numeEveniment);
        if (e != null) {
            System.out.println("Bilete disponibile: " + e.getBileteDisponibile());
        } else {
            System.out.println("Eveniment inexistent.");
        }
    }

    public void cumparaBilet(String email, String numeEveniment, int nrBilete, double suma, String metoda, String dataPlata) {
        Client c = clienti.get(email);
        Eveniment e = evenimente.get(numeEveniment);
        if (c != null && e != null && e.getBileteDisponibile() >= nrBilete) {
            for (int i = 0; i < nrBilete; i++) {
                e.scadeBilet();
                bilete.add(new Bilet(e, c));
            }
            plati.add(new Plata(c, suma * nrBilete, metoda, dataPlata));
            System.out.println("Bilete cumparate cu succes: " + nrBilete);
            System.out.println("Notificare: Ai achizitionat " + nrBilete + " bilet(e) pentru " + e.getNume());
        } else {
            System.out.println("Eroare: Nu sunt suficiente bilete disponibile sau utilizatorul/evenimentul nu exista.");
        }
    }

    public void anuleazaRezervare(String email, String numeEveniment, int nrBileteDeAnulat) {
        int anulate = 0;
        Iterator<Bilet> it = bilete.iterator();
        while (it.hasNext() && anulate < nrBileteDeAnulat) {
            Bilet b = it.next();
            if (b.getClient().getEmail().equals(email) && b.getEveniment().getNume().equals(numeEveniment)) {
                b.getEveniment().cresteBilet();
                it.remove();
                anulate++;
            }
        }

        if (anulate > 0) {
            System.out.println("Au fost anulate " + anulate + " bilet(e) pentru evenimentul \"" + numeEveniment + "\".");
        } else {
            System.out.println("Nu au fost gasite bilete de anulat.");
        }
    }

    public void afiseazaPlati() {
        for (Plata p : plati) {
            System.out.println(p);
        }
    }
// ETAPA 2:

    public Client cautaClient(String email) {
        return clienti.get(email);
    }

    //OPERATII CRUD PT CLIENT:
    //INSERT
    public void adaugaClientInDB(Client c) {
        String sql = "INSERT INTO clienti (nume, email) VALUES (?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getNume());
            stmt.setString(2, c.getEmail());
            //stmt.executeUpdate();
            //System.out.println("Client adaugat in baza de date.");
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Client ADAUGAT in baza de date.");
            } else {
                System.out.println("Clientul NU a fost adaugat!");
            }
        } catch (SQLException e) {
            System.out.println("Eroare la inserarea clientului in DB: " + e.getMessage());
        }
    }

    //SELECT
    public List<Client> getTotiClientiiDinDB() {
        List<Client> clienti = new ArrayList<>();
        String sql = "SELECT * FROM clienti";
        Connection conn = DBConnection.getConnection();  // << conexiunea nu se închide aici
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nume = rs.getString("nume");
                String email = rs.getString("email");
                clienti.add(new Client(nume, email));
            }

        } catch (SQLException e) {
            System.out.println("Eroare la citire clienti: " + e.getMessage());
        }
        return clienti;
    }

    //UPDATE
    public void actualizeazaClientInDB(String emailVechi, String numeNou) {
        String sql = "UPDATE clienti SET nume = ? WHERE email = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, numeNou);
            stmt.setString(2, emailVechi);
            int count = stmt.executeUpdate();

            if (count > 0) {
                System.out.println("Client actualizat.");
            } else {
                System.out.println("Clientul cu emailul specificat nu exista.");
            }

        } catch (SQLException e) {
            System.out.println("Eroare la actualizare client: " + e.getMessage());
        }
    }

    //DELETE
    public void stergeClientDinDB(String email) {
        String sql = "DELETE FROM clienti WHERE email = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            int count = stmt.executeUpdate();

            if (count > 0) {
                System.out.println("Client sters.");
            } else {
                System.out.println("Clientul nu a fost gasit.");
            }

        } catch (SQLException e) {
            System.out.println("Eroare la stergere client: " + e.getMessage());
        }
    }

    //OPERATII CRUD PT EVENIMENT:
    //INSERT
    public void adaugaEvenimentInDB(Eveniment e) {
        String sql = "INSERT INTO evenimente (nume, data, locatie, bilete_disponibile, pret_bilet) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, e.getNume());
            stmt.setString(2, e.getData());
            stmt.setString(3, e.getLocatie().getNume());
            stmt.setInt(4, e.getBileteDisponibile());
            stmt.setDouble(5, e.getPretBilet());
            stmt.executeUpdate();
            System.out.println("Eveniment adaugat in baza de date.");
        } catch (SQLException ex) {
            System.out.println("Eroare la inserarea evenimentului: " + ex.getMessage());
        }
    }

    //SELECT
    public List<Eveniment> getToateEvenimenteleDinDB() {
        List<Eveniment> lista = new ArrayList<>();
        String sql = "SELECT * FROM evenimente";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String nume = rs.getString("nume");
                String data = rs.getString("data");
                String locatie = rs.getString("locatie");
                int bilete = rs.getInt("bilete_disponibile");
                double pret = rs.getDouble("pret_bilet");
                lista.add(new Eveniment(nume, data, new Locatie(locatie, "-"), bilete, pret));
            }
        } catch (SQLException e) {
            System.out.println("Eroare la citirea evenimentelor: " + e.getMessage());
        }
        return lista;
    }

    //UPDATE
    public void actualizeazaEvenimentInDB(String nume, String nouaData, int noiBilete) {
        String sql = "UPDATE evenimente SET data = ?, bilete_disponibile = ? WHERE nume = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nouaData);
            stmt.setInt(2, noiBilete);
            stmt.setString(3, nume);
            int count = stmt.executeUpdate();
            if (count > 0) {
                System.out.println("Eveniment actualizat.");
            } else {
                System.out.println("Evenimentul nu a fost gasit.");
            }
        } catch (SQLException e) {
            System.out.println("Eroare la actualizare eveniment: " + e.getMessage());
        }
    }

    //DELETE
    public void stergeEvenimentDinDB(String nume) {
        String sql = "DELETE FROM evenimente WHERE nume = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, nume);
            int count = stmt.executeUpdate();
            if (count > 0) {
                System.out.println("Eveniment sters.");
            } else {
                System.out.println("Evenimentul nu a fost gasit.");
            }
        } catch (SQLException e) {
            System.out.println("Eroare la stergere eveniment: " + e.getMessage());
        }
    }

    //OPERATII CRUD PT BILET:
    //INSERT
//    public void adaugaBiletInDB(Bilet b) {
//        String sql = "INSERT INTO bilete (cod, client_email, eveniment_nume) VALUES (?, ?, ?)";
//        Connection conn = DBConnection.getConnection();
//        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
//            stmt.setString(1, b.getCod());
//            stmt.setString(2, b.getClient().getEmail());
//            stmt.setString(3, b.getEveniment().getNume());
//            stmt.executeUpdate();
//            System.out.println("Bilet salvat in baza de date.");
//        } catch (SQLException e) {
//            System.out.println("Eroare la salvarea biletului: " + e.getMessage());
//        }
//    }
//
//    //SELECT
//    public List<Bilet> getToateBileteleDinDB() {
//        List<Bilet> bilete = new ArrayList<>();
//        String sql = "SELECT * FROM bilete";
//        Connection conn = DBConnection.getConnection();
//        try (Statement stmt = conn.createStatement();
//             ResultSet rs = stmt.executeQuery(sql)) {
//
//            while (rs.next()) {
//                String cod = rs.getString("cod");
//                String email = rs.getString("client_email");
//                String ev = rs.getString("eveniment_nume");
//
//                Client c = clienti.get(email); // presupunem ca ai clientul înregistrat în memorie
//                Eveniment e = evenimente.get(ev); // presupunem ca evenimentul e deja cunoscut
//
//                if (c != null && e != null) {
//                    bilete.add(new Bilet(cod, c, e));
//                }
//            }
//        } catch (SQLException e) {
//            System.out.println("Eroare la citirea biletelor: " + e.getMessage());
//        }
//        return bilete;
//    }

    //OPERATII CRUD PT PLATA:
    //INSERT
    public void adaugaPlataInDB(Plata p) {
        String sql = "INSERT INTO plati (client_email, suma, metoda) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getClient().getEmail());
            stmt.setDouble(2, p.getSuma());
            stmt.setString(3, p.getMetoda());
            stmt.executeUpdate();
            System.out.println("Plata inregistrata in baza de date.");
        } catch (SQLException e) {
            System.out.println("Eroare la inregistrarea platii: " + e.getMessage());
        }
    }

    //SELECT
    public List<Plata> getPlatiDinDB() {
        List<Plata> lista = new ArrayList<>();
        String sql = "SELECT * FROM plati";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String email = rs.getString("client_email");
                double suma = rs.getDouble("suma");
                String metoda = rs.getString("metoda");
                Timestamp data = rs.getTimestamp("data_plata");

                Client c = clienti.get(email);
                if (c != null) {
                    lista.add(new Plata(c, suma, metoda, data.toString()));
                }
            }
        } catch (SQLException e) {
            System.out.println("Eroare la citirea platilor: " + e.getMessage());
        }
        return lista;
    }

    //OPERATII CRUD PT PLATI ANULATE:
    //INSERT
    public void adaugaPlataAnulataInDB(String email, String eveniment, int bileteAnulate, double sumaReturnata) {
        String sql = "INSERT INTO plati_anulate (client_email, eveniment_nume, suma_returnata, bilete_anulate) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, eveniment);
            stmt.setDouble(3, sumaReturnata);
            stmt.setInt(4, bileteAnulate);
            stmt.executeUpdate();
            System.out.println("Anulare plata inregistrata in baza de date.");
        } catch (SQLException e) {
            System.out.println("Eroare la inregistrarea anularii: " + e.getMessage());
        }
    }

    //SELECT:
    public void afiseazaPlatiAnulateDinDB() {
        String sql = "SELECT * FROM plati_anulate";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.println("Client: " + rs.getString("client_email") +
                        " | Eveniment: " + rs.getString("eveniment_nume") +
                        " | Suma returnata: " + rs.getDouble("suma_returnata") +
                        " | Bilete: " + rs.getInt("bilete_anulate") +
                        " | Data: " + rs.getTimestamp("data_anulare"));
            }
        } catch (SQLException e) {
            System.out.println("Eroare la citirea platilor anulate: " + e.getMessage());
        }
    }

    //OPERATII CRUD PT LOCATIE
    //INSERT
    public void adaugaLocatieInDB(Locatie l) {
        String sql = "INSERT INTO locatii (nume, oras) VALUES (?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, l.getNume());
            stmt.setString(2, l.getOras());
            stmt.executeUpdate();
            System.out.println("Locatie salvata in baza de date.");
        } catch (SQLException e) {
            System.out.println("Eroare la salvarea locatiei: " + e.getMessage());
        }
    }

    //SELECT
    public List<Locatie> getLocatiiDinDB() {
        List<Locatie> lista = new ArrayList<>();
        String sql = "SELECT * FROM locatii";
        Connection conn = DBConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String nume = rs.getString("nume");
                String oras = rs.getString("oras");
                lista.add(new Locatie(nume, oras));
            }
        } catch (SQLException e) {
            System.out.println("Eroare la citirea locatiilor: " + e.getMessage());
        }
        return lista;
    }

    //functie cautare locatie dupa nume in DB
    public Locatie cautaLocatieInDB(String numeLocatie) {
        String sql = "SELECT * FROM locatii WHERE nume = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, numeLocatie);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String oras = rs.getString("oras");
                return new Locatie(numeLocatie, oras);
            }
        } catch (SQLException e) {
            System.out.println("Eroare la cautarea locatiei: " + e.getMessage());
        }
        return null;
    }
}
