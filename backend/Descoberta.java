package backend;

import java.io.Serializable;

public class Descoberta implements Serializable  {

    private static final long serialVersionUID = 1L;

    private static int proximoID = 1;

    private final int id;
    private Missao missaoAssociada;
    private Habitante habitanteResponsavel;
    private String tipo;
    private String data;
    private String descricao;

    // Construtor que valida os dados e associa a descoberta a uma missão e a um habitante.
    public Descoberta(Missao missaoAssociada, Habitante habitanteResponsavel, String tipo, String data, String descricao) {

    if (missaoAssociada == null) {
        throw new IllegalArgumentException("A missão é obrigatória.");
    }

    if (habitanteResponsavel == null) {
        throw new IllegalArgumentException("O habitante responsável é obrigatório.");
    }

    if (tipo == null || tipo.equals("")) {
        throw new IllegalArgumentException("O tipo não pode estar vazio.");
    }

    if (data == null || data.equals("")) {
        throw new IllegalArgumentException("A data não pode estar vazia.");
    }

    if (descricao == null || descricao.equals("")) {
        throw new IllegalArgumentException("A descrição não pode estar vazia.");
    }

    this.id = proximoID;
    proximoID++;
    this.missaoAssociada = missaoAssociada;
    this.habitanteResponsavel = habitanteResponsavel;
    this.tipo = tipo;
    this.data = data;
    this.descricao = descricao;
}


    public int getId() {
        return id;
    }

    public Missao getMissaoAssociada() {
        return missaoAssociada;
    }

    public Habitante getHabitanteResponsavel() {
        return habitanteResponsavel;
    }

    public String getTipo() {
        return tipo;
    }

    public String getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

  public void setTipo(String tipo) {
    if (tipo == null || tipo.equals("")) {
        throw new IllegalArgumentException("O tipo não pode estar vazio.");
    }
    this.tipo = tipo;
}

public void setData(String data) {
    if (data == null || data.equals("")) {
        throw new IllegalArgumentException("A data não pode estar vazia.");
    }
    this.data = data;
}

public void setDescricao(String descricao) {
    if (descricao == null || descricao.equals("")) {
        throw new IllegalArgumentException("A descrição não pode estar vazia.");
    }
    this.descricao = descricao;
}

@Override
public String toString() {
    return "Descoberta ID: " + id +
           " | Missão: " + missaoAssociada.getDesignacao() +
           " | Responsável: " + habitanteResponsavel.getNome() +
           " | Tipo: " + tipo +
           " | Data: " + data +
           " | Descrição: " + descricao;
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
