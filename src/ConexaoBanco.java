import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBanco {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/ct_havan_costa";

    private static final String USUARIO = "postgres";

    private static final String SENHA =
            System.getenv("CT_DB_SENHA");

    public static Connection conectar() throws SQLException {
        if (SENHA == null || SENHA.isBlank()) {
            throw new SQLException("Senha do banco não configurada!");
        }

        return DriverManager.getConnection(URL, USUARIO, SENHA);
    }
}
