import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {

    void main() {
        try {
            Connection conexao = ConexaoBanco.conectar();

            IO.println("Conexão com PostgreSQL realizada com sucesso!");

            conexao.close();

        } catch (SQLException e) {
            IO.println("Erro ao conectar: " + e.getMessage());
        }
    }
}

