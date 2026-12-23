package frontend;

import backend.*;
import java.util.List;
public class MenuGestor {
    private Sistema sistema;
    private GestorColonia gestor;
    private EntradaTexto entrada;
    public MenuGestor(Sistema sistema, GestorColonia gestor, EntradaTexto entrada) {
        this.sistema = sistema;
        this.gestor = gestor;
        this.entrada = entrada;
    }
    public void iniciar() {
        String opcao = "";
        while (!opcao.equals("0") && sistema.sessaoAtiva(gestor)) {
            System.out.println("\n--- Menu de Gestor ---");
            System.out.println("1 - Consultar as minhas missões e os seus estados");
            System.out.println("2 - Criar missão");
            System.out.println("3 - Editar missão");
            System.out.println("4 - Adicionar participante");
            System.out.println("5 - Remover participante");
            System.out.println("6 - Alterar estado da missão");
            System.out.println("7 - Registar descoberta");
            System.out.println("8 - Consultar equipa e descobertas de uma missão");
            System.out.println("9 - Remover missão");
            System.out.println("0 - Terminar sessão");
            opcao = entrada.lerOpcao();
            try {
                if (opcao.equals("1")) {
                    List<Missao> missoes = sistema.getMissoesDoGestor(gestor.getId());
                    if (missoes.isEmpty()) System.out.println("Não supervisiona missões.");
                    for (int i = 0; i < missoes.size(); i++) System.out.println(missoes.get(i));
                } else if (opcao.equals("2")) {
                    List<Colonia> colonias = sistema.getColonias();
                    if (colonias.isEmpty()) {
                        System.out.println("O administrador precisa de registar uma colónia.");
                        continue;
                    }
                    for (int i = 0; i < colonias.size(); i++) System.out.println(colonias.get(i));
                    int idColonia = entrada.lerId("ID da colónia: ");
                    String designacao = entrada.lerTexto("Designação: ");
                    String objetivo = entrada.lerTexto("Objetivo: ");
                    entrada.resultado(sistema.criarMissao(designacao, objetivo, gestor.getId(), idColonia) != null);
                } else if (opcao.equals("3") || opcao.equals("4") || opcao.equals("5") ||
                           opcao.equals("6") || opcao.equals("7") || opcao.equals("8") || opcao.equals("9")) {
                    Missao m = escolherMissao();
                    if (m == null) continue;
                    if (opcao.equals("3")) {
                        String designacao = entrada.lerTexto("Nova designação: ");
                        String objetivo = entrada.lerTexto("Novo objetivo: ");
                        entrada.resultado(sistema.editarMissao(m.getId(), designacao, objetivo));
                    } else if (opcao.equals("4")) {
                        List<Habitante> habitantes = m.getColonia().getHabitantes();
                        for (int i = 0; i < habitantes.size(); i++) System.out.println(habitantes.get(i));
                        entrada.resultado(sistema.adicionarParticipante(m.getId(), entrada.lerId("ID do habitante: ")));
                    } else if (opcao.equals("5")) {
                        mostrarEquipa(m);
                        entrada.resultado(sistema.removerParticipante(m.getId(), entrada.lerId("ID do habitante: ")));
                    } else if (opcao.equals("6")) {
                        System.out.println("1 - Planeada\n2 - Em curso\n3 - Concluída");
                        String estado = entrada.lerOpcao();
                        if (estado.equals("1")) estado = "Planeada";
                        else if (estado.equals("2")) estado = "Em curso";
                        else if (estado.equals("3")) estado = "Concluída";
                        else { System.out.println("Opção inválida."); continue; }
                        entrada.resultado(sistema.alterarEstadoMissao(m.getId(), estado));
                    } else if (opcao.equals("7")) {
                        mostrarEquipa(m);
                        int idHabitante = entrada.lerId("ID do responsável pela descoberta: ");
                        String tipo = entrada.lerTexto("Tipo: ");
                        String data = entrada.lerTexto("Data (dia/mês/ano): ");
                        String descricao = entrada.lerTexto("Descrição: ");
                        entrada.resultado(sistema.registarDescoberta(gestor.getId(), m.getId(), idHabitante, tipo, data, descricao));
                    } else if (opcao.equals("8")) {
                        mostrarEquipa(m);
                        List<Descoberta> descobertas = sistema.getDescobertasDaMissao(m.getId());
                        if (descobertas.isEmpty()) System.out.println("Sem descobertas.");
                        for (int i = 0; i < descobertas.size(); i++) System.out.println(descobertas.get(i));
                    } else entrada.resultado(sistema.removerMissao(m.getId()));
                } else if (!opcao.equals("0")) System.out.println("Opção inválida.");
            } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
        }
    }

    // Método privado para escolher uma missão do gestor, solicitando o ID da missão e verificando se pertence ao gestor autenticado.
    private Missao escolherMissao() {
        Missao m = sistema.procurarMissao(entrada.lerId("ID da missão: "));
        if (m == null || m.getGestorResponsavel() != gestor) {
            System.out.println("Missão inexistente ou pertencente a outro gestor.");
            return null;
        }
        return m;
    }

    // Método privado para mostrar a equipa de uma missão, listando os habitantes que fazem parte da equipa.
    private void mostrarEquipa(Missao m) {
        List<Habitante> equipa = m.getEquipa();
        if (equipa.isEmpty()) System.out.println("Equipa vazia.");
        for (int i = 0; i < equipa.size(); i++) System.out.println(equipa.get(i));
    }
}
