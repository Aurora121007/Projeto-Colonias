package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Representa uma missão de uma colónia, com um gestor responsável e uma equipa de habitantes.
public class Missao implements Serializable  {

    private static final long serialVersionUID = 1L;

    private static int proximoID = 1;

    private final int id;
    private String designacao;
    private String objetivo;
    private List<Habitante> equipa;
    private GestorColonia gestorResponsavel;
    private Colonia colonia;
    private String estado; // Um de três valores: "Planeada", "Em curso" ou "Concluída" (validado em setEstado).

    // Toda a missão tem gestor e colónia; começa "Planeada" e com a equipa vazia.
   public Missao(String designacao, String objetivo, GestorColonia gestorResponsavel, Colonia colonia) {

    if (designacao == null || designacao.equals("")) {
        throw new IllegalArgumentException("A designação não pode estar vazia.");
    }

    if (objetivo == null || objetivo.equals("")) {
        throw new IllegalArgumentException("O objetivo não pode estar vazio.");
    }

    if (gestorResponsavel == null) {
        throw new IllegalArgumentException("A missão tem de ter um gestor responsável.");
    }

   if (colonia == null) {
        throw new IllegalArgumentException("Colónia inválida");
    }


    this.id = proximoID;
    proximoID++;
    this.designacao = designacao;
    this.objetivo = objetivo;
    this.gestorResponsavel = gestorResponsavel;
    this.colonia = colonia;
    this.equipa = new ArrayList<>();
    this.estado = "Planeada";
}


    public int getId() {
        return id;
    }

    public String getDesignacao() {
        return designacao;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public List<Habitante> getEquipa() {
        return equipa;
    }

    public GestorColonia getGestorResponsavel() {
        return gestorResponsavel;
    }

   public Colonia getColonia() {
    return colonia;
}


    public String getEstado() {
        return estado;
    }
     
 // Altera a designação e o objetivo, validando os novos valores.
   public void setDesignacao(String designacao) {
    if (designacao == null || designacao.equals("")) {
        throw new IllegalArgumentException("A designação não pode estar vazia.");
    }
    this.designacao = designacao;
}

public void setObjetivo(String objetivo) {
    if (objetivo == null || objetivo.equals("")) {
        throw new IllegalArgumentException("O objetivo não pode estar vazio.");
    }
    this.objetivo = objetivo;
}

// Só aceita os três estados válidos; qualquer outro valor lança exceção.
public void setEstado(String estado) {
    if (estado == null || (!estado.equals("Planeada") &&  !estado.equals("Em curso") &&  !estado.equals("Concluída"))) {
        throw new IllegalArgumentException("Estado inválido.");
    }
    this.estado = estado;
}


//Gerir os habitantes que fazem parte da equipa de uma missão. 
public void adicionarParticipante(Habitante habitante) {
    // Verifica se o habitante existe.
    if (habitante == null) {
        throw new IllegalArgumentException("Habitante inválido.");
    }

    // Verifica se o habitante já pertence à equipa.
    for (int i = 0; i < equipa.size(); i++) {
        if (equipa.get(i) == habitante) {
            throw new IllegalArgumentException("Habitante já pertence à equipa.");
        }
    }

    equipa.add(habitante);
}


    public void removerParticipante(Habitante habitante) {
        equipa.remove(habitante);
    }

@Override
public String toString() {
    return "Missão ID: " + id +
           " | Designação: " + designacao +
           " | Objetivo: " + objetivo +
           " | Colónia: " + colonia.getNome() +
           " | Gestor: " + gestorResponsavel.getNome() +
           " | Estado: " + estado +
           " | Participantes: " + equipa.size();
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
