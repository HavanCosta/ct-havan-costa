import java.sql.SQLException;
import java.util.List;

public class TesteConsultaBanco {

    void main() {
        try {
            AlunoDAO dao = new AlunoDAO();

            List<Aluno> alunos = dao.listarTodos();

            for (Aluno aluno : alunos) {
                IO.println(
                        aluno.getID() + " - " +
                                aluno.getNome() + " - " +
                                aluno.getMensalidade()
                );
            }

        } catch (SQLException e) {
            IO.println("Erro ao consultar: " + e.getMessage());
        }
    }
}
