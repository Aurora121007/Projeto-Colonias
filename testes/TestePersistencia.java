package testes;

import backend.*;

public class TestePersistencia {
    private static void verificar(boolean resultado, String descricao) {
        if (!resultado) throw new AssertionError(descricao);
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.out.println("Argumentos: gravar ou carregar, seguido do caminho de um ficheiro de teste.");
            return;
        }
        if (args[0].equals("gravar")) {
            Sistema s = new Sistema();
            s.criarAdministradorInicial(new Administrador("Admin", "admin@teste.pt", "ficticia"));
            s.autenticar("admin@teste.pt", "ficticia");
            GestorColonia g = new GestorColonia("Gestor", "gestor@teste.pt", "ficticia");
            s.adicionarGestor(g);
            Cientista h = new Cientista("Eva", "eva@teste.pt", "ficticia", "Biologia");
            Colonia c = new Colonia("Aurora", "Marte");
            s.adicionarColonia(c);
            s.adicionarHabitante(h, c.getId());
            Missao m = s.criarMissao("Alfa", "Explorar", g.getId(), c.getId());
            s.adicionarParticipante(m.getId(), h.getId());
            s.alterarEstadoMissao(m.getId(), "Em curso");
            s.registarDescoberta(g.getId(), m.getId(), h.getId(), "Mineral", "09/12/2026", "Ferro");
            s.alterarEstadoMissao(m.getId(), "Concluída");
            new Explorador("Não registado", "fora@teste.pt", "ficticia");
            new Colonia("Não registada", "Terra");
            new Missao("Não registada", "Teste", g, c);
            new Descoberta(m, h, "Outro", "09/12/2026", "Não registada");
            PersistenciaFicheiro.guardar(s, args[1]);
            verificar(s.sessaoAtiva(s.procurarUtilizador(1)), "Guardar não termina a sessão em memória");
            System.out.println("Gravação de teste concluída.");
        } else if (args[0].equals("carregar")) {
            Sistema s = PersistenciaFicheiro.carregar(args[1]);
            verificar(s.getUtilizadores().size() == 3, "Utilizadores recuperados");
            verificar(s.getColonias().size() == 1, "Colónias recuperadas");
            verificar(s.getMissoes().size() == 1, "Missões recuperadas");
            verificar(s.getDescobertas().size() == 1, "Descobertas recuperadas");
            verificar(!s.sessaoAtiva(s.procurarUtilizador(1)), "Sessão não recuperada");
            verificar(!s.removerGestor(2), "Exige autenticação após carregar");
            verificar(Utilizador.getProximoID() == 5, "Contador de utilizadores recuperado");
            verificar(Colonia.getProximoID() == 3, "Contador de colónias recuperado");
            verificar(Missao.getProximoID() == 3, "Contador de missões recuperado");
            verificar(Descoberta.getProximoID() == 3, "Contador de descobertas recuperado");
            Habitante h = s.procurarHabitante(3);
            Missao m = s.procurarMissao(1);
            verificar(m.getColonia() == s.procurarColonia(1), "Referência à mesma colónia");
            verificar(m.getGestorResponsavel() == s.procurarGestor(2), "Referência ao mesmo gestor");
            verificar(m.getEquipa().get(0) == h, "Referência ao mesmo habitante");
            verificar(s.procurarDescoberta(1).getMissaoAssociada() == m, "Referência à mesma missão");
            verificar(s.procurarDescoberta(1).getHabitanteResponsavel() == h, "Responsável recuperado");
            verificar(s.procurarColonia(1).getMissoesConcluidas() == 1, "Contador de concluídas");
            verificar(s.contarMissoesRealizadas(3) == 1 && s.contarDescobertas(3) == 1, "Estatísticas recuperadas");
            verificar(s.autenticar("eva@teste.pt", "ficticia") == h, "Credenciais recuperadas");
            verificar(new Explorador("Novo", "novo@teste.pt", "ficticia").getId() == 5, "Novo ID sem repetição");
            System.out.println("Carregamento de teste: 19 verificações sem falhas.");
        } else {
            System.out.println("Modo inválido. Use gravar ou carregar.");
        }
    }
}
