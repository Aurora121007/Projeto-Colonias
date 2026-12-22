package frontend;

import backend.*;
import java.util.List;
public class MenuAdministrador {
    private Sistema sistema;
    private Administrador administrador;
    private EntradaTexto entrada;
    public MenuAdministrador(Sistema sistema, Administrador administrador, EntradaTexto entrada) {
        this.sistema = sistema;
        this.administrador = administrador;
        this.entrada = entrada;
    }
    public void iniciar() {
        String opcao = "";
        while (!opcao.equals("0") && sistema.sessaoAtiva(administrador)) {
            System.out.println("\n--- Menu de Administrador ---");
            System.out.println("1 - Listar colónias");
            System.out.println("2 - Criar colónia");
            System.out.println("3 - Editar colónia");
            System.out.println("4 - Remover colónia");
            System.out.println("5 - Listar habitantes e gestores");
            System.out.println("6 - Adicionar habitante");
            System.out.println("7 - Remover habitante");
            System.out.println("8 - Adicionar gestor");
            System.out.println("9 - Remover gestor");
            System.out.println("10 - Monitorizar missões e estatísticas");
            System.out.println("0 - Terminar sessão");
            opcao = entrada.lerOpcao();
            try {
                if (opcao.equals("1")) {
                    List<Colonia> colonias = sistema.getColonias();
                    if (colonias.isEmpty()) System.out.println("Sem colónias registadas.");
                    for (int i = 0; i < colonias.size(); i++) System.out.println(colonias.get(i));
                } else if (opcao.equals("2")) {
                    String nome = entrada.lerTexto("Nome da colónia: ");
                    String planeta = entrada.lerTexto("Planeta: ");
                    entrada.resultado(sistema.adicionarColonia(new Colonia(nome, planeta)));
                } else if (opcao.equals("3")) {
                    int id = entrada.lerId("ID da colónia: ");
                    String nome = entrada.lerTexto("Novo nome: ");
                    String planeta = entrada.lerTexto("Novo planeta: ");
                    entrada.resultado(sistema.editarColonia(id, nome, planeta));
                } else if (opcao.equals("4")) entrada.resultado(sistema.removerColonia(entrada.lerId("ID da colónia: ")));
                else if (opcao.equals("5")) {
                    List<Utilizador> utilizadores = sistema.getUtilizadores();
                    for (int i = 0; i < utilizadores.size(); i++) {
                        Utilizador u = utilizadores.get(i);
                        if (u instanceof Habitante || u instanceof GestorColonia) System.out.println(u);
                    }
                } else if (opcao.equals("6")) adicionarHabitante();
                else if (opcao.equals("7")) entrada.resultado(sistema.removerHabitante(entrada.lerId("ID do habitante: ")));
                else if (opcao.equals("8")) {
                    String nome = entrada.lerTexto("Nome do gestor: ");
                    String email = entrada.lerTexto("Email: ");
                    String password = entrada.lerTexto("Palavra-passe: ");
                    entrada.resultado(sistema.adicionarGestor(new GestorColonia(nome, email, password)));
                } else if (opcao.equals("9")) entrada.resultado(sistema.removerGestor(entrada.lerId("ID do gestor: ")));
                else if (opcao.equals("10")) mostrarEstatisticas();
                else if (!opcao.equals("0")) System.out.println("Opção inválida.");
            } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }
    private void adicionarHabitante() {
        int idColonia = entrada.lerId("ID da colónia: ");
        if (sistema.procurarColonia(idColonia) == null) {
            System.out.println("Colónia inexistente.");
            return;
        }
        System.out.println("1 - Cientista\n2 - Engenheiro\n3 - Explorador");
        String tipo = entrada.lerOpcao();
        if (!tipo.equals("1") && !tipo.equals("2") && !tipo.equals("3")) {
            System.out.println("Opção inválida.");
            return;
        }
        String nome = entrada.lerTexto("Nome: ");
        String email = entrada.lerTexto("Email: ");
        String password = entrada.lerTexto("Palavra-passe: ");
        Habitante h;
        if (tipo.equals("1")) h = new Cientista(nome, email, password, entrada.lerTexto("Área científica: "));
        else if (tipo.equals("2")) h = new Engenheiro(nome, email, password, entrada.lerTexto("Especialidade técnica: "));
        else h = new Explorador(nome, email, password);
        entrada.resultado(sistema.adicionarHabitante(h, idColonia));
    }
    private void mostrarEstatisticas() {
        List<Missao> missoes = sistema.getMissoes();
        if (missoes.isEmpty()) System.out.println("Sem missões registadas.");
        for (int i = 0; i < missoes.size(); i++) {
            Missao m = missoes.get(i);
            System.out.println(m);
            System.out.println("Descobertas: " + sistema.contarDescobertasDaMissao(m.getId()));
        }
        List<Colonia> colonias = sistema.getColonias();
        for (int i = 0; i < colonias.size(); i++) System.out.println(colonias.get(i));
        List<Utilizador> utilizadores = sistema.getUtilizadores();
        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);
            if (u instanceof Habitante) System.out.println(u.getNome() + " | Missões realizadas: " +
                sistema.contarMissoesRealizadas(u.getId()) + " | Descobertas: " + sistema.contarDescobertas(u.getId()));
        }
    }
}
