import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class MenuAmministratore extends MenuPrincipale {

    public MenuAmministratore(Connection connection) throws SQLException {
        super(connection);

    }


    public int checkSceltaAdmin(String inputUtente){
        inputUtente = inputUtente.trim();

        if (inputUtente.isBlank()) {
            throw new NoSuchElementException("Input vuoto, inserisci un numero valido da 1 a 7");
        }

        for (char c : inputUtente.toCharArray()) {
            if (Character.isLetter(c)) {
                throw new NumberFormatException("Puoi inserire solo numeri da 1 a 7");
            }
        }

        int scelta = Integer.parseInt(inputUtente);

        return scelta;
    }


    public String menuAmminisratore(Utente utenteCorrente, Input input) throws SQLException {
        int sceltaMenu;
        do {
            System.out.println("Scegli un numero per accedere alla diverse funzionalità:");
            System.out.println("1 Aggiungi un libro al catalogo");
            System.out.println("2 Elimina un libro dal catalogo");
            System.out.println("3 Modifica la tua email");
            System.out.println("4 Modifica la tua password");
            System.out.println("5 Modifica l'immagine del profilo");
            System.out.println("6 Cerca un libro");
            System.out.println("7 LogOut");

            try {
                String lettura = input.scr.nextLine().trim();
                sceltaMenu = checkSceltaAdmin(lettura);

                switch (sceltaMenu) {
                    case 1:
                        amministratore.aggiungiLibroCatalogo(utenteCorrente);
                        break;
                    case 2:
                        amministratore.eliminaLibro(utenteCorrente);
                        break;
                    case 3:
                        utenteCorrente.modificaEmail(utenteCorrente);
                        break;
                    case 4:
                        utenteCorrente.modificaPassword(utenteCorrente);
                        break;
                    case 5:
                        utenteCorrente.modificaImmagineProfilo(utenteCorrente);
                        break;
                    case 6:
                        utenteCorrente.cercaLibro();
                        break;
                    default:
                        if (sceltaMenu < 1 || sceltaMenu > 7) {
                            throw new IllegalArgumentException("Scegli una tra le 7 funzionalità");
                        }
                        break;
                }
            } catch (NumberFormatException e) {
                return e.getMessage();
            } catch (NoSuchElementException e) {
                return e.getMessage();
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Scegli una tra le 7 funzionalità");
            }
        }while(sceltaMenu != 7);

        return "Arrivederci";
    }
}
