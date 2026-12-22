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

public void incrementarMissoesSupervisionadas() {
    missoesSupervisionadas++;
}

public void decrementarMissoesSupervisionadas() {
    missoesSupervisionadas--;
}

@Override
public String toString() {
 return super.toString() +
 " | Missões supervisionadas: " + missoesSupervisionadas;
}
}
