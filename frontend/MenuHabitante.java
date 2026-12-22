package frontend;

import backend.*;
import java.util.List;
public class MenuHabitante {
    private Sistema sistema;
    private Habitante habitante;
    private EntradaTexto entrada;
    public MenuHabitante(Sistema sistema, Habitante habitante, EntradaTexto entrada) {
        this.sistema = sistema;
        this.habitante = habitante;
        this.entrada = entrada;
    }
    public void iniciar() {
        String opcao = "";
        while (!opcao.equals("0") && sistema.sessaoAtiva(habitante)) {
            System.out.println("\n--- Menu de Habitante ---");
            System.out.println("1 - Consultar os meus dados");
            System.out.println("2 - Editar nome e email");
            System.out.println("3 - Consultar as minhas missões");
            System.out.println("4 - Consultar as minhas estatísticas");
            System.out.println("5 - Alterar palavra-passe");
            System.out.println("6 - Editar área científica ou especialidade técnica");
            System.out.println("0 - Terminar sessão");
            opcao = entrada.lerOpcao();
            try {
                if (opcao.equals("1")) System.out.println(habitante);
                else if (opcao.equals("2")) {
                    String nome = entrada.lerTexto("Novo nome: ");
                    String email = entrada.lerTexto("Novo email: ");
                    entrada.resultado(sistema.editarHabitante(habitante.getId(), nome, email));
                } else if (opcao.equals("3")) {
                    List<Missao> missoes = sistema.getMissoesDoHabitante(habitante.getId());
                    if (missoes.isEmpty()) System.out.println("Não participa em missões.");
                    for (int i = 0; i < missoes.size(); i++) System.out.println(missoes.get(i));
                } else if (opcao.equals("4")) {
                    System.out.println("Missões realizadas: " + sistema.contarMissoesRealizadas(habitante.getId()));
                    System.out.println("Descobertas registadas: " + sistema.contarDescobertas(habitante.getId()));
                } else if (opcao.equals("5")) {
                    habitante.setPassword(entrada.lerTexto("Nova palavra-passe : "));
                    System.out.println("Palavra-passe alterada.");
                } else if (opcao.equals("6")) {
                    if (habitante instanceof Cientista) {
                        ((Cientista) habitante).setAreaCientificaPrincipal(entrada.lerTexto("Nova área científica: "));
                        System.out.println("Área científica alterada.");
                    } else if (habitante instanceof Engenheiro) {
                        ((Engenheiro) habitante).setEspecialidadeTecnica(entrada.lerTexto("Nova especialidade técnica: "));
                        System.out.println("Especialidade técnica alterada.");
                    } else System.out.println("O explorador não tem dados específicos adicionais.");
                } else if (!opcao.equals("0")) System.out.println("Opção inválida.");
            } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }
}
