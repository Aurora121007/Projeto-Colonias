package frontend;

import backend.*;
import java.io.IOException;
public class MenuAutenticacao {
    private Sistema sistema;
    private EntradaTexto entrada;
    public MenuAutenticacao(Sistema sistema) {
        this.sistema = sistema;
        this.entrada = new EntradaTexto();
    }
    public void iniciar() {
        String opcao = "";
        while (!opcao.equals("0")) {
            System.out.println("\n--- Sistema de gestão de colónias ---");
            System.out.println("1 - Entrar");
            if (sistema.getUtilizadores().isEmpty()) System.out.println("2 - Criar o primeiro administrador");
            System.out.println("0 - Sair do programa");
            opcao = entrada.lerOpcao();
            if (opcao.equals("1")) entrar();
            else if (opcao.equals("2") && sistema.getUtilizadores().isEmpty()) criarAdministradorInicial();
            else if (opcao.equals("0")) System.out.println("A terminar o programa...");
            else System.out.println("Opção inválida.");
        }
    }
    public boolean guardarAntesDeSair(String caminho) {
        while (true) {
            try {
                PersistenciaFicheiro.guardar(sistema, caminho);
                System.out.println("Dados guardados.");
                return true;
            } catch (IOException e) {
                System.out.println("Não foi possível guardar os dados: " + e.getMessage());
            } catch (SecurityException e) {
                System.out.println("Sem permissão para guardar: " + e.getMessage());
            }
            System.out.println("1 - Tentar guardar novamente");
            System.out.println("2 - Voltar ao menu");
            System.out.println("0 - Sair sem guardar as alterações desta execução");
            String opcao = entrada.lerOpcao();
            if (opcao.equals("2")) return false;
            if (opcao.equals("0")) {
                System.out.println("Alterações desta execução não guardadas.");
                return true;
            }
            if (!opcao.equals("1")) {
                System.out.println("Opção inválida.");
            }
        }
    }

    // Método privado para criar o primeiro administrador do sistema, solicitando ao utilizador o nome, email e palavra-passe, e tratando exceções caso os dados sejam inválidos.
    private void criarAdministradorInicial() {
        String nome = entrada.lerTexto("Nome: ");
        String email = entrada.lerTexto("Email: ");
        String password = entrada.lerTexto("Palavra-passe: ");
        try {
            entrada.resultado(sistema.criarAdministradorInicial(new Administrador(nome, email, password)));
        } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }

    // Método privado para autenticar um utilizador, solicitando email e palavra-passe, e iniciando o menu correspondente ao tipo de utilizador autenticado.
    private void entrar() {
        String email = entrada.lerTexto("Email: ");
        String password = entrada.lerTexto("Palavra-passe: ");
        Utilizador u = sistema.autenticar(email, password);
        if (u == null) {
            System.out.println("Email ou palavra-passe incorretos.");
            return;
        }
        System.out.println("Bem-vindo, " + u.getNome() + ".");
        if (u instanceof Habitante) new MenuHabitante(sistema, (Habitante) u, entrada).iniciar();
        else if (u instanceof GestorColonia) new MenuGestor(sistema, (GestorColonia) u, entrada).iniciar();
        else if (u instanceof Administrador) new MenuAdministrador(sistema, (Administrador) u, entrada).iniciar();
        else System.out.println("Perfil não reconhecido. Acesso recusado.");
        sistema.terminarSessao();
        System.out.println("Sessão terminada.");
    }
}

