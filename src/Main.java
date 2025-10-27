import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ServiciuETicketing serviciu = new ServiciuETicketing();
        Locatie locatieDefault = new Locatie("Sala Palatului", "Bucuresti");

        boolean ruleaza = true;
        while (ruleaza) {
            System.out.println("\n--- MENIU E-TICKETING ---");
            System.out.println("1. Inregistrare client");
            System.out.println("2. Autentificare client");
            System.out.println("3. Adaugare eveniment nou");
            System.out.println("4. Listare evenimente");
            System.out.println("5. Cautare eveniment");
            System.out.println("6. Rezervare bilet");
            System.out.println("7. Anulare rezervare");
            System.out.println("8. Verificare bilete disponibile");
            System.out.println("9. Generare raport vanzari");
            System.out.println("10. Modificare eveniment");
            System.out.println("11. Anulare eveniment");
            System.out.println("12. Afisare clienti din baza de date");
            System.out.println("13. Actualizare client in baza de date");
            System.out.println("14. Stergere client din baza de date");
            System.out.println("15. Adaugare eveniment in baza de date");
            System.out.println("16. Listare evenimente din baza de date");
            System.out.println("17. Actualizare eveniment din baza de date");
            System.out.println("18. Stergere eveniment din baza de date");
            //System.out.println("19. Salvare bilet in baza de date");
            //System.out.println("20. Afisare bilete din baza de date");
            System.out.println("21. Afisare plati din baza de date");
            System.out.println("22. Afisare plati anulate din baza de date");
            System.out.println("23. Adaugare locatie in baza de date");
            System.out.println("24. Afisare locatii din baza de date");
            System.out.println("0. Iesire");
            System.out.print("Alege o optiune: ");
            int opt = sc.nextInt();
            sc.nextLine();

            switch (opt) {
                case 1 -> {
                    System.out.print("Nume: ");
                    String nume = sc.nextLine();
                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    Client client = new Client(nume, email);
                    serviciu.inregistreazaClient(client);
                    serviciu.adaugaClientInDB(client);
                    AuditService.getInstance().logAction("adaugare_client_db");
                }

                case 2 -> {
                    System.out.print("Email: ");
                    String email = sc.nextLine();
                    Client c = serviciu.autentificareClient(email);
                    System.out.println(c != null ? "Autentificare reusita." : "Utilizator inexistent.");
                    AuditService.getInstance().logAction("autentificare_client");
                }

                case 3 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();

                    System.out.print("Data: ");
                    String data = sc.nextLine();

                    System.out.print("Nume locatie (alege doar dintre cele existente): ");
                    String numeLocatie = sc.nextLine();

                    // Cauta locatia in baza de date
                    Locatie locatie = serviciu.cautaLocatieInDB(numeLocatie);
                    if (locatie == null) {
                        System.out.println("Locatia nu exista in baza de date. Creeaza mai intai locatia.");
                        break;
                    }

                    System.out.print("Pret bilet: ");
                    double pret = sc.nextDouble();

                    System.out.print("Numar bilete disponibile: ");
                    int bilete = sc.nextInt();
                    sc.nextLine(); // curata buffer

                    Eveniment e = new Eveniment(nume, data, locatie, bilete, pret);
                    serviciu.adaugaEveniment(e);
                    AuditService.getInstance().logAction("adaugare_eveniment_nou");
                }

                case 4 -> {
                    serviciu.afiseazaEvenimente();
                    AuditService.getInstance().logAction("listare_evenimente");
                }

                case 5 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();
                    Eveniment e = serviciu.cautaEveniment(nume);
                    System.out.println(e != null ? e : "Eveniment inexistent.");
                    AuditService.getInstance().logAction("cautare_eveniment");
                }

                case 6 -> {
                    System.out.print("Email client: ");
                    String email = sc.nextLine();
                    System.out.print("Eveniment: ");
                    String ev = sc.nextLine();
                    System.out.print("Numar bilete: ");
                    int nrBilete = sc.nextInt();
                    sc.nextLine();

                    Eveniment eveniment = serviciu.cautaEveniment(ev);
                    if (eveniment == null) {
                        System.out.println("Eveniment inexistent.");
                        break;
                    }

                    double suma;
                    while (true) {
                        System.out.print("Suma pe bilet: ");
                        suma = sc.nextDouble();
                        sc.nextLine();
                        if (suma < eveniment.getPretBilet()) {
                            System.out.println("Plata respinsa! Suma prea mica.");
                            break; // ne intoarcem in meniu
                        } else if (suma > eveniment.getPretBilet()) {
                            System.out.println("Suma introdusa nu este corecta. Va rugam introduceti din nou.");
                        } else {
                            System.out.print("Metoda plata: ");
                            String metoda = sc.nextLine();
                            System.out.print("Data plata: ");
                            String data = sc.nextLine();
                            serviciu.cumparaBilet(email, ev, nrBilete, suma, metoda, data);
                            Client client = serviciu.cautaClient(email);
                            if (client != null) {
                                Plata plata = new Plata(client, suma * nrBilete, metoda, data);
                                serviciu.adaugaPlataInDB(plata);
                            }
                            break;
                        }
                    }
                    AuditService.getInstance().logAction("rezervare_bilet");
                }

                case 7 -> {
                    System.out.print("Email client: ");
                    String email = sc.nextLine();
                    System.out.print("Eveniment: ");
                    String ev = sc.nextLine();
                    System.out.print("Numar bilete de anulat: ");
                    int nr = sc.nextInt();
                    sc.nextLine();

                    serviciu.anuleazaRezervare(email, ev, nr);

                    Eveniment e = serviciu.cautaEveniment(ev); // apelezi corect pe obiectul serviciu
                    if (e != null) {
                        double sumaReturnata = e.getPretBilet() * nr;
                        serviciu.adaugaPlataAnulataInDB(email, ev, nr, sumaReturnata); // apel corect
                    }
                    AuditService.getInstance().logAction("anulare_rezervare");
                }

                case 8 -> {
                    System.out.print("Eveniment: ");
                    String ev = sc.nextLine();
                    serviciu.verificaDisponibilitate(ev);
                    AuditService.getInstance().logAction("verificare_disponibilitate_bilete");
                }

                case 9 -> {
                    serviciu.afiseazaPlati();
                    AuditService.getInstance().logAction("generare_raport_vanzari");
                }

                case 10 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();
                    System.out.print("Noua data: ");
                    String data = sc.nextLine();
                    System.out.print("Noi bilete disponibile: ");
                    int nr = sc.nextInt();
                    sc.nextLine();
                    serviciu.modificaEveniment(nume, data, nr);
                    AuditService.getInstance().logAction("modificare_eveniment");
                }

                case 11 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();
                    serviciu.anuleazaEveniment(nume);
                    AuditService.getInstance().logAction("anulare_eveniment");
                }

                case 12 -> {
                    List<Client> lista = serviciu.getTotiClientiiDinDB();
                    if (lista.isEmpty()) {
                        System.out.println("Nu exista clienti in baza de date.");
                    } else {
                        for (Client c : lista) {
                            System.out.println(c.getNume() + " - " + c.getEmail());
                        }
                    }
                    AuditService.getInstance().logAction("afisare_clienti_db");
                }

                case 13 -> {
                    System.out.print("Email client de actualizat: ");
                    String emailVechi = sc.nextLine();
                    System.out.print("Nume nou: ");
                    String numeNou = sc.nextLine();
                    serviciu.actualizeazaClientInDB(emailVechi, numeNou);
                    AuditService.getInstance().logAction("actualizare_client_db");
                }

                case 14 -> {
                    System.out.print("Email client de sters: ");
                    String email = sc.nextLine();
                    serviciu.stergeClientDinDB(email);
                    AuditService.getInstance().logAction("stergere_client_db");
                }

                case 15 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();
                    System.out.print("Data: ");
                    String data = sc.nextLine();
                    System.out.print("Numar bilete: ");
                    int nr = sc.nextInt();
                    System.out.print("Pret bilet: ");
                    double pret = sc.nextDouble();
                    sc.nextLine(); // consum newline

                    Eveniment e = new Eveniment(nume, data, locatieDefault, nr, pret);
                    serviciu.adaugaEvenimentInDB(e);
                    AuditService.getInstance().logAction("adaugare_eveniment_db");
                }

                case 16 -> {
                    List<Eveniment> evenimente = serviciu.getToateEvenimenteleDinDB();
                    if (evenimente.isEmpty()) {
                        System.out.println("Nu exista evenimente in baza de date.");
                    } else {
                        for (Eveniment e : evenimente) {
                            System.out.println(e);
                        }
                    }
                    AuditService.getInstance().logAction("afisare_evenimente_db");
                }

                case 17 -> {
                    System.out.print("Nume eveniment: ");
                    String nume = sc.nextLine();
                    System.out.print("Noua data: ");
                    String data = sc.nextLine();
                    System.out.print("Numar nou de bilete disponibile: ");
                    int nr = sc.nextInt();
                    sc.nextLine();

                    serviciu.actualizeazaEvenimentInDB(nume, data, nr);
                    AuditService.getInstance().logAction("actualizare_eveniment_db");
                }
                case 18 -> {
                    System.out.print("Nume eveniment de sters: ");
                    String nume = sc.nextLine();
                    serviciu.stergeEvenimentDinDB(nume);
                    AuditService.getInstance().logAction("stergere_eveniment_db");
                }

//                case 19 -> {
//                    System.out.print("Email client: ");
//                    String email = sc.nextLine();
//                    System.out.print("Eveniment: ");
//                    String ev = sc.nextLine();
//
//                    Client c = serviciu.cautaClient(email);
//                    Eveniment e = serviciu.cautaEveniment(ev);
//
//                    if (c != null && e != null) {
//                        Bilet b = new Bilet(UUID.randomUUID().toString(), c, e);
//                        serviciu.adaugaBiletInDB(b);
//                    } else {
//                        System.out.println("Client sau eveniment inexistent.");
//                    }
//                }
//
//                case 20 -> {
//                    List<Bilet> bilete = serviciu.getToateBileteleDinDB();
//                    if (bilete.isEmpty()) {
//                        System.out.println("Nu exista bilete.");
//                    } else {
//                        for (Bilet b : bilete) {
//                            System.out.println("Bilet " + b.getCod() + " | " + b.getClient().getEmail() + " → " + b.getEveniment().getNume());
//                        }
//                    }
//                }

                case 21 -> {
                    List<Plata> plati = serviciu.getPlatiDinDB();
                    if (plati.isEmpty()) {
                        System.out.println("Nu exista plati in baza de date.");
                    } else {
                        for (Plata p : plati) {
                            System.out.println(p.getClient().getEmail() + " - " + p.getSuma() + " lei prin " + p.getMetoda() + " la " + p.getDataPlata());
                        }
                    }
                    AuditService.getInstance().logAction("afisare_plati_db");
                }

                case 22 -> {
                    serviciu.afiseazaPlatiAnulateDinDB();
                    AuditService.getInstance().logAction("afisare_plati_anulate");
                }

                case 23 -> {
                    System.out.print("Nume locatie: ");
                    String nume = sc.nextLine();
                    System.out.print("Oras: ");
                    String oras = sc.nextLine();
                    Locatie l = new Locatie(nume, oras);
                    serviciu.adaugaLocatieInDB(l);
                    AuditService.getInstance().logAction("adaugare_locatie_db");
                }

                case 24 -> {
                    List<Locatie> locatii = serviciu.getLocatiiDinDB();
                    if (locatii.isEmpty()) {
                        System.out.println("Nu exista locatii in baza de date.");
                    } else {
                        for (Locatie l : locatii) {
                            System.out.println("Locatie: " + l.getNume() + ", Oras: " + l.getOras());
                        }
                    }
                    AuditService.getInstance().logAction("afisare_locatii_db");
                }

                case 0 -> ruleaza = false;
                default -> System.out.println("Optiune invalida.");
            }
        }

        sc.close();
    }
}
