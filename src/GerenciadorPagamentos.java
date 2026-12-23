import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorPagamentos {
    private final List<Pagamento> pagamentos = new ArrayList<>();

    public void registrarPagamento(Pagamento pagamento) {
        pagamentos.add(pagamento);
    }

    public List<Pagamento> buscarPagamentosPorAluno(int idAluno) {
        List<Pagamento> encontrados = new ArrayList<>();

        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getIdAluno() == idAluno) {
                encontrados.add(pagamento);
            }
        }
        return encontrados;
    }

    public BigDecimal calcularTotalPagoPorAluno(int idAluno) {
        BigDecimal total = BigDecimal.ZERO;

        for (Pagamento pagamento : buscarPagamentosPorAluno(idAluno)) {
            total = total.add(pagamento.getValorPago());
        }
        return total;
    }
}
