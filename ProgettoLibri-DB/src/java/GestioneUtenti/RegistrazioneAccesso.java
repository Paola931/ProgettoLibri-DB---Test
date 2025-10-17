import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class RegistrazioneAccesso {
    Connection c;

    public RegistrazioneAccesso(Connection c) {
        this.c = c;
    }

    public RegistrazioneAccesso(){

    }

    //METODI

    public void registrazione() throws SQLException {

        System.out.println("Per iniziare la tua registrazione scegli l'utenza: 1 Amministratore 2 Lettore");
        int utenza = Integer.parseInt(Input.scr.nextLine().trim());
        switch (utenza) {
            case 1:
                amministratoreRegistrazione();
                break;
            case 2:
                lettoreRegistrazione();
                break;
            default:
                System.out.println("Puoi scegliere solo tra due tipi di utenza");
                break;
        }
    }


    public Utente accesso() throws SQLException {
        Utente utenteLoggato = null;

        try (Statement s = c.createStatement()) {

            while (utenteLoggato == null) {
                System.out.println("Bentornato, inserisci le tue credenziali per accedere:");

                System.out.print("Email: ");
                String emailInput = Input.scr.nextLine().trim();

                if (checkEmail(emailInput, false) || emailInput.isBlank()) {
                    continue;
                }

                System.out.print("Password: ");
                String passwordInput = Input.scr.nextLine().trim();

                if (!checkPassword(emailInput, passwordInput, false) || passwordInput.isBlank()) {
                    continue;
                }

                String q = "SELECT * FROM " + "utente" +
                        " WHERE LOWER(TRIM(email)) = LOWER('" + emailInput + "') " +
                        "AND TRIM(password) = '" + passwordInput + "'";

                try (ResultSet rs = s.executeQuery(q)) {
                    if (rs.next()) {
                        int id = rs.getInt("id");
                        String nomeUtente = rs.getString("nome_utente");
                        String email = rs.getString("email");
                        String password = rs.getString("password");
                        String immagineProfilo = rs.getString("immagine_profilo");
                        TipoUtenza tipoEnum = TipoUtenza.valueOf(rs.getString("tipo_utenza").toUpperCase());
                        utenteLoggato = new Utente(id, email, password, nomeUtente, immagineProfilo, tipoEnum, this.c);
                        System.out.println("Login effettuato con successo! Benvenuto/a " + utenteLoggato.getNomeUtente());
                    } else {
                        System.out.println("Errore imprevisto: utente non trovato nel DB.");
                    }
                }
            }
        }

        return utenteLoggato;
    }

    public boolean checkEmail(String email, boolean isRegistrazione) throws SQLException {
        try (Statement s = c.createStatement()) {
            if (email.isBlank()) {
                System.out.println("Devi inserire una email valida");
                return true;
            }
            String q = "SELECT EXISTS (SELECT * FROM " + "utente" + " u WHERE u.email = '" + email + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);
            if (isRegistrazione) {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Email già esistente");
                        return true;
                    } else {
                        return false;
                    }
                }
            } else {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        return false;
                    } else {
                        System.out.println("Email invalida");
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }


    public boolean checkPassword(String email, String password, boolean isRegistrazione) throws SQLException {
        if(password.isBlank()){
            System.out.println("Devi inserire una password valida");
            return false;
        }
        if (isRegistrazione) {
            if (password.length() < 5) {
                System.out.println("La password deve contenere almeno 5 caratteri");
                return false;
            }
            return true;
        } else {
            try (Statement s = c.createStatement()) {

                String q = "SELECT EXISTS (SELECT * FROM " + "utente" + " u WHERE u.password = '" + password + "' AND u.email = '" + email + "') AS esiste ;";
                ResultSet rs = s.executeQuery(q);

                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        return true;
                    } else {
                        System.out.println("Email o Password invalidi");
                        return false;
                    }
                }
            } catch (SQLException e) {
                throw new SQLException(e.getMessage());
            }
        }
        return false;
    }


    private boolean checkCE(String casaE) throws SQLException {
        try (Statement s = c.createStatement()) {

            if (casaE.isBlank()) {
                System.out.println("Devi inserire la tua casa editrice");
                return true;
            }else {
                String q = "SELECT COUNT(*) AS totale FROM " + "utente" + " WHERE ce = '" + casaE + "'";
                ResultSet rs = s.executeQuery(q);
                if (rs.next()) {
                    int count = rs.getInt("totale");
                    if (count > 0) {
                        System.out.println("Esiste già un Amministratore per questa CE");
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return false;
    }

    public boolean checkNomeUtente(String nUtente, boolean isRegistrazione) throws SQLException {
        if (nUtente.isBlank()) {
            System.out.println("Devi inserire un nome utente");
            return true;
        }
        try (Statement s = c.createStatement()) {

            String q = "SELECT EXISTS (SELECT 1 FROM " + "utente" + " WHERE nome_utente = '" + nUtente + "') AS esiste ;";
            ResultSet rs = s.executeQuery(q);

            if (isRegistrazione) {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Nome utente non disponibile");
                        return true;
                    } else {
                        System.out.println("Nome utente modificato correttamente");
                        System.out.println("Adesso il tuo nome utente è: " + nUtente);
                        return false;
                    }
                }
            }else{
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Nome utente non valido");
                        return true;
                    } else {
                        return false;
                    }
                }
            }
            System.out.println("Questo nome utente non esiste");
            return true;

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public String amministratoreRegistrazione() throws SQLException {

        String email;
        do {
            System.out.println("Inserisci la tua email:");
            email = Input.scr.nextLine().trim();
        } while (checkEmail(email, true));

        String nome;
        do {
            System.out.println("Il tuo nome e cognome separati da un punto");
            System.out.println("ATTENZIONE");
            System.out.println("Questo dato non potrà più essere modificato");
            nome = Input.scr.nextLine().trim();
        } while (checkNomeUtente(nome, true));

        String password;
        do {
            System.out.println("Ora imposta una password con almeno 5 caratteri");
            password = Input.scr.nextLine().trim();
        } while (!checkPassword("", password, true));

        String CE;
        do {
            System.out.println("Ora scrivi la CE a cui appartieni");
            CE = Input.scr.nextLine().trim();
        } while (checkCE(CE));

        try (Statement s = c.createStatement()) {

            String q = "INSERT INTO " + "utente" + " (email, password, nome_utente, immagine_profilo, tipo_utenza, ce) VALUES" +
                    "('" + email + "', '" + password + "', '" + nome + "', '" + null + "', '" + TipoUtenza.AMMINISTRATORE + "', '" + CE + "');";
            s.executeUpdate(q);
            String q2 = "SELECT * FROM " + "utente" + " WHERE email = '" + email + "' AND password = '" + password + "'";
            ResultSet result = s.executeQuery(q2);
            if (result.next()) {
                System.out.println("ID: " + result.getInt("id"));
                System.out.println("Email: " + result.getString("email"));
                System.out.println("NomeUtente: " + result.getString("nome_utente"));
                System.out.println("TipoUtenza: " + result.getString("tipo_utenza"));
                System.out.println("ImmagineProfilo: " + result.getString("immagine_profilo"));
                System.out.println("CE: " + result.getString("ce"));
            } else {
                System.out.println("Utente non trovato");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return "Registrazione avvenuta con successo!";
    }

    public String lettoreRegistrazione() throws SQLException {

        String nomeUtente;
        do {
            System.out.println("Inserisci il tuo nome utente:");
            nomeUtente = Input.scr.nextLine().trim();
        } while (checkNomeUtente(nomeUtente, true));

        String email;
        do {
            System.out.println("Inserisci la tua email:");
            email = Input.scr.nextLine().trim();
        } while (!checkEmail(email, true));

        String password;
        do {
            System.out.println("Ora imposta una password con almeno 5 caratteri");
            password = Input.scr.nextLine().trim();
        } while (!checkPassword("", password, true));

        try (Statement s = c.createStatement()) {

            String q = "INSERT INTO " + "utente" + " (email, password, nome_utente, immagine_profilo, tipo_utenza, ce) VALUES" +
                    "('" + email + "', '" + password + "', '" + nomeUtente + "', '" + null + "', '" + TipoUtenza.LETTORE + "', '" + null + "');";
            s.executeUpdate(q);
            String q2 = "SELECT * FROM " + "utente" + " WHERE email = '" + email + "' AND password = '" + password + "'";
            ResultSet result = s.executeQuery(q2);
            if (result.next()) {
                System.out.println("ID: " + result.getInt("id"));
                System.out.println("Email: " + result.getString("email"));
                System.out.println("NomeUtente: " + result.getString("nome_utente"));
                System.out.println("TipoUtenza: " + result.getString("tipo_utenza"));
                System.out.println("ImmagineProfilo: " + result.getString("immagine_profilo"));
            } else {
                System.out.println("Utente non trovato");
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        System.out.println("Registrazione avvenuta con successo!");
        return "Registrazione avvenuta con successo!";
    }
}



