import java.math.BigDecimal;
import java.time.LocalDate;

public class Pagamento {
    private int idAluno;
    private BigDecimal valorPago;
    private LocalDate dataPagamento;
    private LocalDate inicioPeriodo;
    private LocalDate fimPeriodo;

    public Pagamento(int idAluno,BigDecimal valorPago, LocalDate dataPagamento, LocalDate inicioPeriodo,LocalDate fimPeriodo) {
        if (valorPago == null || valorPago.signum() <= 0) {
            throw new IllegalArgumentException("O valor pago deve ser maior que zero.");
        }
        if (dataPagamento == null || inicioPeriodo == null || fimPeriodo == null) {
            throw new IllegalArgumentException("Informe a data do pagamento, o início e o fim do período.");
        }
        if (fimPeriodo.isBefore(inicioPeriodo)) {
            throw new IllegalArgumentException("O fim do período deve ser igual ou posterior ao início.");
        }
      this.idAluno = idAluno;
      this.valorPago = valorPago;
      this.dataPagamento = dataPagamento;
      this.inicioPeriodo = inicioPeriodo;
      this.fimPeriodo = fimPeriodo;
    }

    public int getIdAluno() {
            return idAluno;
    }
    public BigDecimal getValorPago() {
        return valorPago;
    }
    public LocalDate getDataPagamento() {
        return dataPagamento;
    }
    public LocalDate getInicioPeriodo() {
        return inicioPeriodo;
    }
    public LocalDate getFimPeriodo() {
        return fimPeriodo;
    }
}
