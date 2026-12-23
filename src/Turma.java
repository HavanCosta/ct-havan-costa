import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

public class Turma {
    private String codigo;
    private String nome;
    private int capacidade;
    private boolean ativa;
    private TipoTurma tipo;
    private LocalTime horarioInicio;
    private LocalTime horarioFim;
    private Set<DayOfWeek> diasSemana;
    private String local;

    public Turma(
            String codigo, String nome, int capacidade,
            boolean ativa, TipoTurma tipo,
            LocalTime horarioInicio, LocalTime horarioFim,
            Set<DayOfWeek> diasSemana, String local) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Código da turma inválido!");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da turma inválido!");
        }

        if (capacidade <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero!");
        }
        if (horarioInicio == null || horarioFim == null) {
            throw new IllegalArgumentException("Os horários são obrigatórios!");
        }
        if (!horarioFim.isAfter(horarioInicio)) {
            throw new IllegalArgumentException("O horário final deve ser posterior ao inicial!");
        }

        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da turma é obrigatório!");
        }
        if (diasSemana == null || diasSemana.isEmpty()) {
            throw new IllegalArgumentException("Selecione pelo menos um dia da semana!");
        }

        this.codigo = codigo;
        this.nome = nome;
        this.capacidade = capacidade;
        this.ativa = ativa;
        this.tipo = tipo;
        this.horarioInicio = horarioInicio;
        this.horarioFim = horarioFim;
        this.diasSemana = Set.copyOf(diasSemana);
        setLocal(local);
    }

    public Turma(String codigo, String nome, int capacidade,
                 boolean ativa, TipoTurma tipo,
                 LocalTime horarioInicio, LocalTime horarioFim,
                 Set<DayOfWeek> diasSemana) {
        this(codigo, nome, capacidade, ativa, tipo,
                horarioInicio, horarioFim, diasSemana,
                "Praia da Costa");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getCapacidade() {
        return capacidade;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public TipoTurma getTipo() {
        return tipo;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public LocalTime getHorarioFim() {
        return horarioFim;
    }

    public Set<DayOfWeek> getDiasSemana() {
        return diasSemana;
    }

    public boolean temAulaNoDia(DayOfWeek dia) {
        return ativa && diasSemana.contains(dia);
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String local) {
        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException(
                    "O local de treinamento é obrigatório!"
            );
        }

        this.local = local.trim();
    }
}
