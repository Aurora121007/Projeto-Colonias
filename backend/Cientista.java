package backend;


public class Cientista extends Habitante {

    private static final long serialVersionUID = 1L;

    private String areaCientificaPrincipal;

    // Chama o construtor de Habitante; Valida apenas o atributo próprio.
  public Cientista(String nome, String email, String password, String areaCientificaPrincipal) {
    super(nome, email, password, "Cientista");

    if (areaCientificaPrincipal == null || areaCientificaPrincipal.equals("")) {
        throw new IllegalArgumentException("A área científica não pode estar vazia.");
    }

    this.areaCientificaPrincipal = areaCientificaPrincipal;
}


    public String getAreaCientificaPrincipal() {
        return areaCientificaPrincipal;
    }

 public void setAreaCientificaPrincipal(String areaCientificaPrincipal) {
    if (areaCientificaPrincipal == null || areaCientificaPrincipal.equals("")) {
        throw new IllegalArgumentException("A área científica não pode estar vazia.");
    }
    this.areaCientificaPrincipal = areaCientificaPrincipal;
}

    @Override
    public String toString() {
        return super.toString() +
               " | Área científica: " + areaCientificaPrincipal;
    }
}
