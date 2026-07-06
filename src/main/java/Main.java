import util.DataBaseConnection;
import view.LoginFrame;

public class Main {
    public static void main(String[] args) {
        DataBaseConnection.initializeDatabase();
        LoginFrame frame = new LoginFrame();
    }
}
