package backend;

import java.io.Serializable;

public class GestorColonia extends Utilizador implements Serializable  {

    private static final long serialVersionUID = 1L;

    private int missoesSupervisionadas;

    public GestorColonia(String nome, String email, String password) {
        super(nome, email, password);
        this.missoesSupervisionadas = 0;
    }

    public int getMissoesSupervisionadas() {
        return missoesSupervisionadas;
    }

    // Aumenta o contador quando uma missão é atribuída ao gestor.
    public void incrementarMissoesSupervisionadas() {
        missoesSupervisionadas++;
    }

    // Diminui o contador quando uma missão deixa de estar atribuída ao gestor.
    public void decrementarMissoesSupervisionadas() {
        missoesSupervisionadas--;
    }

    // Acrescenta o número de missões à informação devolvida pela classe Utilizador.
    @Override
    public String toString() {
        return super.toString() +
         " | Missões supervisionadas: " + missoesSupervisionadas;
     }
}
