package backend;

import java.io.Serializable;

public abstract class Utilizador implements Serializable  {

    private static final long serialVersionUID = 1L;

    private static int proximoID = 1;

    private final int id;
    private String nome;
    private String email;
    private String password; 


public Utilizador(String nome, String email, String password) {
    if (nome == null || nome.equals("")) {
        throw new IllegalArgumentException("O nome não pode estar vazio.");
    }

    if (email == null || email.equals("") || !email.contains("@")) {
        throw new IllegalArgumentException("Email inválido.");
    }
 
    if (password == null || password.equals("")) {
            throw new IllegalArgumentException("A palavra-passe não pode estar vazia.");
        }

    this.id = proximoID;
    proximoID++;
    this.nome = nome;
    this.email = email;
    this.password = password;
}

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

public void setNome(String nome) {
    if (nome == null || nome.equals("")) {
        throw new IllegalArgumentException("O nome não pode estar vazio.");
    }
    this.nome = nome;
}

public void setEmail(String email) {
    if (email == null || email.equals("") || !email.contains("@")) {
        throw new IllegalArgumentException("Email inválido.");
    }
    this.email = email;
}

public void setPassword(String password) {
        if (password == null || password.equals("")) {
            throw new IllegalArgumentException("A palavra-passe não pode estar vazia.");
        }
        this.password = password;
    }

  // Devolve true se o email e a palavra-passe coincidirem com os deste utilizador.
    public boolean autenticar(String email, String password) {
        return this.email.equalsIgnoreCase(email) && this.password.equals(password);
    }

    @Override
    public String toString() {
        return "ID: " + id +
               " | Nome: " + nome +
               " | Email: " + email;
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
