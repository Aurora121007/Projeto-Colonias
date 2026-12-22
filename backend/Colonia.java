package backend;

import java.io.Serializable;

import java.util.List;
import java.util.ArrayList;

public class Colonia implements Serializable {

    private static final long serialVersionUID = 1L;

    private static int proximoID = 1;

    private final int id;
    private String nome;
    private String planeta;
    private List<Habitante> habitantes;
    private int missoesConcluidas;

    public Colonia(String nome, String planeta) {
    if (nome == null || nome.equals("")) {
        throw new IllegalArgumentException("O nome da colónia não pode estar vazio.");
    }

    if (planeta == null || planeta.equals("")) {
        throw new IllegalArgumentException("O planeta não pode estar vazio.");
    }

    this.id = proximoID;
    proximoID++;
    this.nome = nome;
    this.planeta = planeta;
    this.habitantes = new ArrayList<>();
    this.missoesConcluidas = 0;
}

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getPlaneta() {
        return planeta;
    }

    public List<Habitante> getHabitantes() {
        return habitantes;
    }

    public int getMissoesConcluidas() {
        return missoesConcluidas;
    }



public void setNome(String nome) {
    if (nome == null || nome.equals("")) {
        throw new IllegalArgumentException("O nome não pode estar vazio.");
    }
    this.nome = nome;
}

public void setPlaneta(String planeta) {
    if (planeta == null || planeta.equals("")) {
        throw new IllegalArgumentException("O planeta não pode estar vazio.");
    }
    this.planeta = planeta;
}

//Adicionar ou remover um habitante de uma colónia específica. 
   public void adicionarHabitante(Habitante habitante) {
    if (habitante == null) {
        throw new IllegalArgumentException("Habitante inválido.");
    }

//habitantes.get(i) vai buscar o habitante que está na posição i da lista.
//== habitante verifica se é o mesmo objeto que estamos a tentar adicionar.
//Se já existir, é lançada uma exceção e o habitante não é adicionado.

    for (int i = 0; i < habitantes.size(); i++) {  //verifica se i ainda é inferior ao número de habitantes na lista. 
        if (habitantes.get(i) == habitante) {
            throw new IllegalArgumentException("Habitante já pertence à colónia.");
        }
    }

    habitantes.add(habitante);
}


    public void removerHabitante(Habitante habitante) {
        habitantes.remove(habitante);
    }

public void incrementarMissoesConcluidas() {
    missoesConcluidas++;
}

public void decrementarMissoesConcluidas() {
    missoesConcluidas--;
}

// Verifica se o habitante com este id pertence à colónia
public boolean temHabitante(int idHabitante) {

    for (int i = 0; i < habitantes.size(); i++) {

        if (habitantes.get(i).getId() == idHabitante) {
            return true;
        }
    }

    return false;
}


@Override
public String toString() {
    return "ID: " + id +
           " | Nome: " + nome +
           " | Planeta: " + planeta +
           " | Número de habitantes: " + habitantes.size() +
           " | Missões concluídas: " + missoesConcluidas;
}



    public static int getProximoID() {
        return proximoID;
    }

    public static void atualizarProximoID(int valor) {
        if (valor > proximoID) {
            proximoID = valor;
        }
    }
}
