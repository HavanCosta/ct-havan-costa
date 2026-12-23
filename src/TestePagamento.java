import java.math.BigDecimal;
import java.time.LocalDate;

public class TestePagamento {
    void main() {
        Pagamento pagamento = new Pagamento(
                7,
                new BigDecimal("200.00"),
                LocalDate.of(2026, 11, 15),
                LocalDate.of(2026, 11, 12),
                LocalDate.of(2026, 12, 11)
        );

        IO.println("Aluno: " + pagamento.getIdAluno());
        IO.println("Pago até: " + pagamento.getFimPeriodo());

        GerenciadorPagamentos gerenciador = new GerenciadorPagamentos();
        gerenciador.registrarPagamento(pagamento);
        Pagamento pagamentoDezembro = new Pagamento(
                7,
                new BigDecimal("200.00"),
                LocalDate.of(2026, 12, 12),
                LocalDate.of(2026, 12, 12),
                LocalDate.of(2027, 1, 11)
        );
        gerenciador.registrarPagamento(pagamentoDezembro);

        IO.println(gerenciador.buscarPagamentosPorAluno(7).size());
        IO.println(gerenciador.buscarPagamentosPorAluno(8).size());
        IO.println("Total pago pelo aluno 7: R$ " + gerenciador.calcularTotalPagoPorAluno(7));
        for (Pagamento recebido : gerenciador.buscarPagamentosPorAluno(7)) {
            IO.println("Data do pagamento: " + recebido.getDataPagamento());
            IO.println("Valor recebido: R$ " + recebido.getValorPago());
            IO.println("Período: " + recebido.getInicioPeriodo() + " até " + recebido.getFimPeriodo());
        }
    }
}