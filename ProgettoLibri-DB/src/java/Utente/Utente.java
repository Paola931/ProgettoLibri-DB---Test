import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

enum TipoUtenza {
    AMMINISTRATORE,
    LETTORE
}


public class Utente {
    int id;
    String email;
    String password;
    String nomeUtente;
    String immagineProfilo;
    TipoUtenza tipoUtenza;

    RegistrazioneAccesso registrazioneAccesso;
    static UpDownload ud = new UpDownload();
    Connection c;

    public Utente(int id, String email, String password, String nomeUtente, String immagineProfilo, TipoUtenza tipoUtenza, Connection connection) throws SQLException {
        this(connection);
        this.id = id;
        this.email = email;
        this.password = password;
        this.nomeUtente = nomeUtente;
        this.immagineProfilo = immagineProfilo;
        this.tipoUtenza = tipoUtenza;
    }

    public Utente(Connection connection) throws SQLException {
        this.c = connection;
        this.registrazioneAccesso = new RegistrazioneAccesso(connection);
    }

    public Connection getConn() {
        return this.c;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public TipoUtenza getTipoUtenza() {
        return tipoUtenza;
    }

    public void setTipoUtenza(TipoUtenza tipoUtenza) {
        this.tipoUtenza = tipoUtenza;
    }

    public String getNomeUtente() {
        return nomeUtente;
    }

    public void setNomeUtente(String nomeUtente) {
        this.nomeUtente = nomeUtente;
    }

    public void setImmagineProfilo(String immagineProfilo) {
        this.immagineProfilo = immagineProfilo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    //METODI

    public void modificaNomeUtente(Utente utenteLoggato) throws SQLException {
        String nuovoNome;
        do {
            System.out.println("Scegli il tuo nuovo nome utente");
            nuovoNome = Input.scr.nextLine();
        } while (registrazioneAccesso.checkNomeUtente(nuovoNome, true));

        String q = "UPDATE " + "utente" + " SET nome_utente = '" + nuovoNome + "' WHERE id = " + utenteLoggato.getId();
        try (Statement s = utenteLoggato.getConn().createStatement()) {
            int righeModificate = s.executeUpdate(q);

            if (righeModificate > 0) {
                utenteLoggato.setNomeUtente(nuovoNome);
            } else {
                System.out.println("Nessun utente trovato con ID " + utenteLoggato.getId());
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }

    }

    public void modificaEmail(Utente utenteloggato) throws SQLException {

        String email;
        do {
            System.out.println("Per modificare la mail inserisci la tua mail attuale");
            email = Input.scr.nextLine().trim();
        } while (registrazioneAccesso.checkEmail(email, false) || email.isBlank());

        String passw;
        do {
            System.out.println("Ora inserisci la tua password");
            passw = Input.scr.nextLine();
        } while (!registrazioneAccesso.checkPassword(email, passw, false) || passw.isBlank());

        String nuovaE;
        do {
            System.out.println("Ora inserisci la nuova email");
            nuovaE = Input.scr.nextLine();
        } while (registrazioneAccesso.checkEmail(nuovaE, true) || nuovaE.isBlank());
        try (Statement s = utenteloggato.getConn().createStatement()) {


            String q = "UPDATE " + "utente" + " SET email = '" + nuovaE + "' where id = '" + utenteloggato.getId() + "'";
            s.executeUpdate(q);
            utenteloggato.setEmail(nuovaE);
            System.out.println("Email modificata con successo");
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void modificaPassword(Utente utenteloggato) throws SQLException {

        String vecchiap;
        do {
            System.out.println("Ora inserisci la vecchia password");
            vecchiap = Input.scr.nextLine();
        } while (!registrazioneAccesso.checkPassword(utenteloggato.getEmail(), vecchiap, false) || vecchiap.isBlank());

        String nuovap;
        do {
            System.out.println("Ora inserisci la nuova password");
            nuovap = Input.scr.nextLine();
        } while (!registrazioneAccesso.checkPassword(utenteloggato.getEmail(), nuovap, true) || nuovap.isBlank());

        try (Statement s = utenteloggato.getConn().createStatement()) {

            String q = "UPDATE " + "utente" + " SET password = '" + nuovap + "' where id = " + utenteloggato.getId();
            s.executeUpdate(q);
            utenteloggato.setPassword(nuovap);
            System.out.println("Password modificata correttamente");
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public void modificaImmagineProfilo(Utente utenteloggato) throws SQLException {
        String fotoP;
        boolean caricata;
        do {
            System.out.println("Aggiungi il path per l'immagine del profilo");
            fotoP = Input.scr.nextLine().trim();
            caricata = this.ud.caricaFoto(fotoP);
        } while (!caricata);

        try (Statement s = utenteloggato.getConn().createStatement()) {

            String q = "UPDATE " + "utente" + " SET immagine_profilo = '" + fotoP + "' where id = '" + utenteloggato.getId() + "'";
            s.executeUpdate(q);
            utenteloggato.setImmagineProfilo(fotoP);
            System.out.println("Foto aggiornata correttamente per l'utente: " + utenteloggato.getNomeUtente());
            ud.mostraFoto(fotoP);

        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public boolean checkEsisteLibro(String titolo, String autore, boolean isCreazione) throws SQLException {
        try (Statement s = c.createStatement()) {
            String qEsiste = "SELECT EXISTS(SELECT * FROM " + "libro" + " WHERE LOWER(TRIM(titolo)) = LOWER('" + titolo + "') AND LOWER(TRIM(autore)) = LOWER('" + autore + "')) AS esiste";
            ResultSet rs = s.executeQuery(qEsiste);

            if (isCreazione) {
                if (rs.next()) {
                    boolean esiste = rs.getBoolean("esiste");
                    if (esiste) {
                        System.out.println("Libro già presente!");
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
                        return true;
                    }
                }
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());

        }
        return false;
    }

    public int cercaLibro() throws SQLException {
        System.out.println("Scrivi il titolo del libro che stai cercando:");
        String titolo = Input.scr.nextLine();
        System.out.println("Scrivi ora l'autore: ");
        String autore = Input.scr.nextLine();
        if (checkEsisteLibro(titolo, autore, false)) {
            System.out.println("Libro inesistente");
            return -1;
        }

        try (Statement s = c.createStatement()) {

            String q = "SELECT id_Libro, titolo, autore, copertina, ce FROM " + "libro " +
                    " WHERE LOWER(TRIM(titolo)) = LOWER('" + titolo + "') " +
                    "AND LOWER(TRIM(autore)) = LOWER('" + autore + "')";
            ResultSet rs = s.executeQuery(q);

            if (rs.next()) {
                int idLibro = rs.getInt("id_libro");

                System.out.println("Titolo: " + rs.getString("titolo"));
                System.out.println("Autore: " + rs.getString("autore"));
                System.out.println("Copertina: " + rs.getString("copertina"));
                ud.mostraFoto(rs.getString("copertina"));
                System.out.println("CE: " + rs.getString("ce"));
                System.out.println("idLibro: " + idLibro);
                return idLibro;

            } else {
                System.out.println("Libro non trovato--Titolo o autore errati, riprova!");
                return -1;
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }
}






