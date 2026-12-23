package backend;


public class Explorador extends Habitante {

    private static final long serialVersionUID = 1L;


    // Não tem atributos próprios: só passa a profissão "Explorador" ao construtor de Habitante.
    public Explorador(String nome, String email, String password) {
        super(nome, email, password, "Explorador");
    }
}
