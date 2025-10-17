import java.sql.Connection;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class MenuPrincipale {
    private Connection c;
    RegistrazioneAccesso registrazioneAccesso;
    MenuAmministratore menuAmministratore;
    Amministratore amministratore;
    MenuLettore menuLettore;
    Lettore lettore;

    public MenuPrincipale(Connection connection) throws SQLException{
        this.c = connection;
        this.registrazioneAccesso = new RegistrazioneAccesso(connection);
        this.amministratore = new Amministratore(connection);
        this.lettore = new Lettore(connection);
    }

    public MenuPrincipale() throws SQLException {
    }

    public void setMenuFigli(MenuAmministratore menuAmministratore, MenuLettore menuLettore){
        this.menuAmministratore = menuAmministratore;
        this.menuLettore = menuLettore;
    }

    public String menuPrincipale(Input input) throws Exception {
        int scelta;
        do {
            System.out.println("Benvenuto! Premi:");
            System.out.println("1 - Registrati");
            System.out.println("2 - Accedi");
            System.out.println("0 - Esci");

            String inputUtente = input.scr.nextLine().trim();
            for (char c : inputUtente.toCharArray()) {
                if (Character.isLetter(c)) {
                    throw new NumberFormatException("Puoi inserire solo numeri da 0 a 2");
                }
            }
            if (inputUtente.isBlank()) {
                throw new NoSuchElementException("Input vuoto,inserisci un numero valido (0, 1 o 2)");
            }

            scelta = Integer.parseInt(inputUtente);

            switch (scelta) {
                case 0:
                    System.out.println("Stai uscendo, arrivederci!");
                    break;
                case 1:
                    registrazioneAccesso.registrazione();
                    break;
                case 2:
                    Utente utenteCorrente = registrazioneAccesso.accesso();
                    if (utenteCorrente != null) {
                        if (utenteCorrente.getTipoUtenza() == TipoUtenza.AMMINISTRATORE) {
                            menuAmministratore.menuAmminisratore(utenteCorrente,input);
                        } else if (utenteCorrente.getTipoUtenza() == TipoUtenza.LETTORE) {
                            menuLettore.menuLettore(utenteCorrente,input);
                        }
                    } else {
                        System.out.println("Login fallito. Riprova.");
                    }
                    break;
                default:
                    return "Puoi scegliere solo tra tre opzioni (0, 1, 2)";
            }
        } while (scelta != 0);

        return "Arrivederci";
    }




}
