package backend;


public abstract class Habitante extends Utilizador {

    private static final long serialVersionUID = 1L;

  private final String profissao;

   public Habitante(String nome, String email, String password, String profissao) {
    super(nome, email, password);

    if (profissao == null || profissao.equals("")) {
        throw new IllegalArgumentException("A profissão não pode estar vazia.");
    }

    this.profissao = profissao;
}

    public String getProfissao() {
        return profissao;
    }

    @Override
    public String toString() {
        return super.toString() +
               " | Profissão: " + profissao;
    }
}
