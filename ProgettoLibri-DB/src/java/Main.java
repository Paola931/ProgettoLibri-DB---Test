import java.sql.Connection;

public class Main {
    public static void main(String[] args) throws Exception {
        Connection c = DBManager.getInstance().getConnection();
        MenuPrincipale menu = new MenuPrincipale(c);
        Input input = new Input();

        menu.menuPrincipale(input);


    }




}

