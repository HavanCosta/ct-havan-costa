import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ArquivoPagamentos {
    private String montarLinha(Pagamento pagamento) {
        return pagamento.getIdAluno() + ";" +
               pagamento.getValorPago().toPlainString() + ";" +
               pagamento.getDataPagamento() + ";" +
               pagamento.getInicioPeriodo() + ";" +
               pagamento.getFimPeriodo();
    }

    public void salvarPagamento(Pagamento pagamento) throws IOException {
        Path caminho = Path.of("pagamentos.csv");
        String linha = montarLinha(pagamento) + System.lineSeparator();

        Files.writeString(caminho,linha,StandardOpenOption.CREATE,StandardOpenOption.APPEND);
    }
}
