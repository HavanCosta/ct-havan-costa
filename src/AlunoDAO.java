import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.ResultSet;
import java.util.List;

public class AlunoDAO {

    public void cadastrar(Aluno aluno) throws SQLException {

        String sql = """
                INSERT INTO alunos (id, nome, idade, mensalidade, ativo)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, aluno.getID());
            comando.setString(2, aluno.getNome());
            comando.setInt(3, aluno.getIdade());
            comando.setDouble(4, aluno.getMensalidade());
            comando.setBoolean(5, aluno.isAtivo());

            comando.executeUpdate();
        }
    }

    public List<Aluno> listarTodos() throws SQLException {
        List<Aluno> alunos = new ArrayList<>();

        String sql = "SELECT * FROM alunos ORDER BY id";

        try (Connection conexao = ConexaoBanco.conectar();
        PreparedStatement comando = conexao.prepareStatement(sql);
        ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                Aluno aluno = new Aluno(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getInt("idade"),
                        resultado.getDouble("mensalidade"),
                        resultado.getBoolean("ativo")
                );
                alunos.add(aluno);
            }
        }
        return alunos;
    }

    public Aluno buscarPorNome(String nome) throws SQLException {

        String sql = "SELECT * FROM alunos WHERE LOWER(nome) = LOWER(?)";

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome.trim());

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return new Aluno(
                            resultado.getInt("id"),
                            resultado.getString("nome"),
                            resultado.getInt("idade"),
                            resultado.getDouble("mensalidade"),
                            resultado.getBoolean("ativo")
                    );
                }
            }
        }

        return null;
    }

}

