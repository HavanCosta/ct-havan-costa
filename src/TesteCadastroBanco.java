import java.sql.SQLException;

public class TesteCadastroBanco {

    void main() {
        try {
            Aluno aluno = new Aluno(
                    100,
                    "Aluno Teste",
                    25,
                    200.00,
                    true
            );

            AlunoDAO dao = new AlunoDAO();
            dao.cadastrar(aluno);

            IO.println("Aluno cadastrado no PostgreSQL!");

        } catch (SQLException e) {
            IO.println("Erro ao cadastrar: " + e.getMessage());
        }
    }
}

