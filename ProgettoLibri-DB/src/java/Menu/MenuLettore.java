import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class MenuLettore extends MenuPrincipale {
    public MenuLettore(Connection connection) throws SQLException {
        super(connection);
    }

    public int checkSceltaLettore(String inputUtente){
        inputUtente = inputUtente.trim();

        if (inputUtente.isBlank()) {
            throw new NoSuchElementException("Input vuoto, inserisci un numero valido da 1 a 10");
        }

        for (char c : inputUtente.toCharArray()) {
            if (Character.isLetter(c)) {
                throw new NumberFormatException("Puoi inserire solo numeri da 1 a 10");
            }
        }

        int scelta = Integer.parseInt(inputUtente);

        return scelta;
    }

    public String menuLettore(Utente utenteCorrente, Input input) throws Exception {
        int sceltaLettore;

        do {
            System.out.println("Scegli un numero per accedere alla diverse funzionalità:");
            System.out.println("1 Cerca un libro");
            System.out.println("2 Aggiungi un libro alla lista dei libri letti");
            System.out.println("3 Aggiungi un libro alla tua lista desideri");
            System.out.println("4 Visualizza i libri già letti");
            System.out.println("5 Visualizza la lista desideri");
            System.out.println("6 Modifica email");
            System.out.println("7 Modifica password");
            System.out.println("8 Modifica immagine del profilo");
            System.out.println("9 Modifica nome utente");
            System.out.println("10 LogOut");

            try {
                String lettura = input.scr.nextLine().trim();
                sceltaLettore = checkSceltaLettore(lettura);

                switch (sceltaLettore) {
                    case 1:
                        utenteCorrente.cercaLibro();
                        break;
                    case 2:
                        lettore.aggiungiLibriLetti(utenteCorrente);
                        break;
                    case 3:
                        lettore.aggiungiListaDesideri(utenteCorrente);
                        break;
                    case 4:
                        lettore.visioneLibriLetti(utenteCorrente);
                        break;
                    case 5:
                        lettore.visioneListaDesideri(utenteCorrente);
                        break;
                    case 6:
                        utenteCorrente.modificaEmail(utenteCorrente);
                        break;
                    case 7:
                        utenteCorrente.modificaPassword(utenteCorrente);
                        break;
                    case 8:
                        utenteCorrente.modificaImmagineProfilo(utenteCorrente);
                        break;
                    case 9:
                        utenteCorrente.modificaNomeUtente(utenteCorrente);
                        break;
                    default:
                        if ((sceltaLettore < 1) || (sceltaLettore > 10)) {
                            throw new IllegalArgumentException("Scegli una tra le 10 funzionalità");
                        }
                        break;
                }

            } catch (NumberFormatException | NoSuchElementException e) {
                return e.getMessage();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Scegli una tra le 10 funzionalità");
            }
        }while(sceltaLettore != 10);
        return "Arrivederci";
    }

}
