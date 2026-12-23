package backend;

import java.io.Serializable;

// Classe base abstrata dos três perfis (Administrador, GestorColonia e Habitante).
// Serializable permite gravar os objetos num ficheiro (ver PersistenciaFicheiro).
public abstract class Utilizador implements Serializable  {

    // Versão da classe na serialização (evita erros ao ler ficheiros gravados antes).
    private static final long serialVersionUID = 1L;

    // Contador partilhado por todos os utilizadores (static): gera os IDs automáticos.
    private static int proximoID = 1;

    private final int id;
    private String nome;
    private String email;
    private String password; 

// Valida os dados e só depois atribui o ID; dados inválidos lançam IllegalArgumentException.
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

// Métodos para consultar os dados do utilizador.
    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

// Métodos para alterar os dados, validando os novos valores.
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

    // Devolve uma representação textual do utilizador.
    @Override
    public String toString() {
        return "ID: " + id +
               " | Nome: " + nome +
               " | Email: " + email;
    }

    // Usados pela persistência: como o contador é static, não é gravado com os objetos.
    public static int getProximoID() {
        return proximoID;
    }

    // Só faz subir o contador, para os novos IDs nunca repetirem os já existentes.
    public static void atualizarProximoID(int valor) {
        if (valor > proximoID) {
            proximoID = valor;
        }
    }
}
