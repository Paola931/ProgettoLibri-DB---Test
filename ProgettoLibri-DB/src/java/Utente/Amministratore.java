import java.sql.*;

public class Amministratore extends Utente {
    String casaEditrice;


    public Amministratore(int id, String email, String password, String nomeUtente, String immagineProfilo, TipoUtenza tipoUtenza, String casaEditrice,Connection connection) throws SQLException {
        super(id, email, password, nomeUtente, immagineProfilo, tipoUtenza,connection);
        this.casaEditrice = casaEditrice;
    }

    public Amministratore(Connection connection) throws SQLException {
       super(connection);
    }



    @Override
    public String toString() {
        return "Amministratore{" +
                "casaEditrice='" + casaEditrice + '\'' +
                ", id=" + id +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", nomeUtente='" + nomeUtente + '\'' +
                ", immagineProfilo='" + immagineProfilo + '\'' +
                ", tipoUtenza=" + tipoUtenza +
                '}';
    }



    public void aggiungiLibroCatalogo(Utente utenteloggato) throws SQLException {
        System.out.println("Scrivi le informazioni del libro che vuoi aggiungere: Titolo");
        String titolo = Input.scr.nextLine();
        System.out.println("Autore");
        String autore = Input.scr.nextLine();
        System.out.println("Aggiungi il path per copertina");
        String copertina = Input.scr.nextLine();
        ud.caricaFoto(copertina);
        System.out.println("Aggiungi la CE");
        String ce = Input.scr.nextLine();

        try (Statement s =utenteloggato.getConn().createStatement()) {

           if(!checkEsisteLibro(titolo, autore,true)) {
               String q = "INSERT INTO " + "libro" + " (titolo, autore, copertina, ce , id_utente) VALUES" +
                       "('" + titolo + "', '" + autore + "', '" + copertina + "',  '" + ce + "', "+utenteloggato.getId()+")";
               s.executeUpdate(q);
               String q2 = "SELECT * FROM " + "libro" + " WHERE titolo = '" + titolo + "' AND autore = '" + autore + "'";
               ResultSet result = s.executeQuery(q2);
               if (result.next()) {
                   System.out.println("IdLibro: " + result.getInt("id_Libro"));
                   System.out.println("Titolo: " + result.getString("titolo"));
                   System.out.println("Autore: " + result.getString("autore"));
                   System.out.println("copertina: " + ud.mostraFoto(result.getString("copertina")));
                   System.out.println("mediaVoti: " + result.getString("media_voti"));
                   System.out.println("CE: " + result.getString("ce"));
               } else {
                   System.out.println("Errore nel caricamento del libro");
               }
           }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
    }

    public String eliminaLibro(Utente utenteLoggato) throws SQLException {
        System.out.println("Scrivi il titolo del libro che vuoi eliminare: ");
        String titolo = Input.scr.nextLine();
        System.out.println("Ora scrivi l'autore:");
        String autore = Input.scr.nextLine();

        try (Statement s = utenteLoggato.getConn().createStatement()) {

            if(!checkEsisteLibro(titolo,autore,false)) {
                String q = "DELETE FROM " + "libro" + " WHERE titolo = '" + titolo + "' AND autore = '" + autore + "' ";
                s.executeUpdate(q);
                return "Libro eliminato correttamente";
            }
        } catch (SQLException e) {
            throw new SQLException(e.getMessage());
        }
        return null;
    }
}
