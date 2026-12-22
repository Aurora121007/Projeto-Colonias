package testes;

import backend.*;


public class TesteGestores {

    private static int ok = 0;
    private static int falhas = 0;

    private static void verifica(String descricao, boolean condicao) {
        if (condicao) {
            ok++;
            System.out.println("[OK]    " + descricao);
        } else {
            falhas++;
            System.out.println("[FALHA] " + descricao);
        }
    }

    public static void main(String[] args) {
        Sistema s = new Sistema();
        s.criarAdministradorInicial(new Administrador("Admin Teste", "admin@teste.pt", "ficticia"));
        s.autenticar("admin@teste.pt", "ficticia");

        // ---------- gestores ----------
        GestorColonia g1 = new GestorColonia("Ana Gestora", "ana@col.pt", "123");
        GestorColonia g2 = new GestorColonia("Rui Gestor", "rui@col.pt", "123");
        GestorColonia gRepetido = new GestorColonia("Outro", "ANA@col.pt", "123");

        verifica("adicionar gestor g1", s.adicionarGestor(g1));
        verifica("adicionar gestor g2", s.adicionarGestor(g2));
        verifica("não adicionar o mesmo gestor duas vezes", !s.adicionarGestor(g1));
        verifica("não adicionar gestor com email repetido", !s.adicionarGestor(gRepetido));
        verifica("não adicionar gestor nulo", !s.adicionarGestor(null));
        verifica("procurarGestor encontra g1", s.procurarGestor(g1.getId()) == g1);
        verifica("procurarGestor devolve null se não existe", s.procurarGestor(9999) == null);
        verifica("getGestores tem 2", s.getGestores().size() == 2);
        verifica("gestor autentica-se", s.autenticar("ana@col.pt", "123") == g1);
        s.autenticar("admin@teste.pt", "ficticia");

        // ---------- colónia e habitantes ----------
        Colonia c1 = new Colonia("Nova Esperança", "Marte");
        Colonia c2 = new Colonia("Outra", "Europa");
        s.adicionarColonia(c1);
        s.adicionarColonia(c2);

        Explorador e1 = new Explorador("Eva", "eva@col.pt", "1");
        Explorador e2 = new Explorador("Rex", "rex@col.pt", "1");
        Explorador eOutraColonia = new Explorador("Zed", "zed@col.pt", "1");
        s.adicionarHabitante(e1, c1.getId());
        s.adicionarHabitante(e2, c1.getId());
        s.adicionarHabitante(eOutraColonia, c2.getId());

        // ---------- missões ----------
        Missao m1 = s.criarMissao("Exploração Alfa", "Mapear cratera", g1.getId(), c1.getId());
        verifica("criar missão m1", m1 != null);
        verifica("contador do gestor = 1 após criar", g1.getMissoesSupervisionadas() == 1);
        verifica("estado inicial Planeada", m1 != null && m1.getEstado().equals("Planeada"));
        verifica("não criar missão duplicada na mesma colónia",
                 s.criarMissao("exploração alfa", "x", g1.getId(), c1.getId()) == null);
        verifica("não criar missão com gestor inexistente",
                 s.criarMissao("Beta", "x", 9999, c1.getId()) == null);
        verifica("não criar missão com colónia inexistente",
                 s.criarMissao("Beta", "x", g1.getId(), 9999) == null);
        verifica("contador do gestor continua 1 após falhas", g1.getMissoesSupervisionadas() == 1);

        Missao m2 = s.criarMissao("Recolha Beta", "Recolher amostras", g2.getId(), c1.getId());
        verifica("criar missão m2 (gestor g2)", m2 != null);
        verifica("getMissoesDoGestor(g1) tem 1", s.getMissoesDoGestor(g1.getId()).size() == 1);

        verifica("editar missão", s.editarMissao(m1.getId(), "Exploração Alfa 2", "Novo objetivo"));
        verifica("não editar para designação de outra missão da colónia",
                 !s.editarMissao(m1.getId(), "Recolha Beta", "x"));

        // ---------- remover gestor ----------
        verifica("não remover gestor que supervisiona missões", !s.removerGestor(g1.getId()));
        verifica("remover gestor inexistente falha", !s.removerGestor(9999));

        // ---------- participantes ----------
        verifica("adicionar participante e1", s.adicionarParticipante(m1.getId(), e1.getId()));
        verifica("adicionar participante e2", s.adicionarParticipante(m1.getId(), e2.getId()));
        verifica("não repetir participante", !s.adicionarParticipante(m1.getId(), e1.getId()));
        verifica("não adicionar habitante de outra colónia",
                 !s.adicionarParticipante(m1.getId(), eOutraColonia.getId()));

        // ---------- estados e contador da colónia ----------
        verifica("não arrancar missão sem equipa", !s.alterarEstadoMissao(m2.getId(), "Em curso"));
        verifica("estado inválido recusado", !s.alterarEstadoMissao(m1.getId(), "Cancelada"));
        verifica("descoberta em missão Planeada recusada",
                 !s.registarDescoberta(m1.getId(), e1.getId(), "Mineral", "01/01/2026", "Ferro"));

        verifica("m1 passa a Em curso", s.alterarEstadoMissao(m1.getId(), "Em curso"));
        verifica("colónia ainda com 0 concluídas", c1.getMissoesConcluidas() == 0);

        // ---------- descobertas ----------
        verifica("gestor errado não regista descoberta",
                 !s.registarDescoberta(g2.getId(), m1.getId(), e1.getId(), "Mineral", "01/01/2026", "Ferro"));
        verifica("gestor certo regista descoberta",
                 s.registarDescoberta(g1.getId(), m1.getId(), e1.getId(), "Mineral", "01/01/2026", "Ferro"));
        verifica("habitante fora da equipa não regista",
                 !s.registarDescoberta(m1.getId(), eOutraColonia.getId(), "Mineral", "01/01/2026", "Ferro"));
        verifica("campos vazios recusados",
                 !s.registarDescoberta(m1.getId(), e1.getId(), "", "01/01/2026", "Ferro"));
        verifica("1 descoberta na missão", s.contarDescobertasDaMissao(m1.getId()) == 1);
        verifica("e1 tem 1 descoberta", s.contarDescobertas(e1.getId()) == 1);

        verifica("não tirar da equipa quem tem descobertas",
                 !s.removerParticipante(m1.getId(), e1.getId()));
        verifica("tirar da equipa quem não tem descobertas", s.removerParticipante(m1.getId(), e2.getId()));
        verifica("m1 não pode voltar a Planeada com descobertas",
                 !s.alterarEstadoMissao(m1.getId(), "Planeada"));

        // ---------- concluídas ----------
        verifica("m1 concluída", s.alterarEstadoMissao(m1.getId(), "Concluída"));
        verifica("colónia com 1 concluída", c1.getMissoesConcluidas() == 1);
        verifica("repetir mesmo estado não duplica contador",
                 s.alterarEstadoMissao(m1.getId(), "Concluída") && c1.getMissoesConcluidas() == 1);
        verifica("e1 tem 1 missão realizada", s.contarMissoesRealizadas(e1.getId()) == 1);
        verifica("m1 volta a Em curso", s.alterarEstadoMissao(m1.getId(), "Em curso"));
        verifica("colónia volta a 0 concluídas", c1.getMissoesConcluidas() == 0);
        verifica("m1 concluída outra vez", s.alterarEstadoMissao(m1.getId(), "Concluída"));
        verifica("colónia com 1 concluída (2.ª vez)", c1.getMissoesConcluidas() == 1);

        // ---------- remoção de missão / descoberta ----------
        verifica("não remover missão com descobertas", !s.removerMissao(m1.getId()));
        Descoberta d = s.getDescobertasDaMissao(m1.getId()).get(0);
        verifica("remover descoberta", s.removerDescoberta(d.getId()));
        verifica("remover descoberta inexistente falha", !s.removerDescoberta(d.getId()));
        verifica("remover missão concluída", s.removerMissao(m1.getId()));
        verifica("colónia volta a 0 concluídas após remover", c1.getMissoesConcluidas() == 0);
        verifica("contador do gestor g1 volta a 0", g1.getMissoesSupervisionadas() == 0);
        verifica("remover missão inexistente falha", !s.removerMissao(m1.getId()));

        // ---------- remover gestor ----------
        verifica("agora g1 pode ser removido", s.removerGestor(g1.getId()));
        verifica("g1 já não existe", s.procurarGestor(g1.getId()) == null);
        verifica("g1 já não se autentica", s.autenticar("ana@col.pt", "123") == null);
        s.autenticar("admin@teste.pt", "ficticia");
        verifica("g2 ainda tem missão -> não removível", !s.removerGestor(g2.getId()));
        verifica("remover m2", s.removerMissao(m2.getId()));
        verifica("contador g2 = 0", g2.getMissoesSupervisionadas() == 0);
        verifica("remover g2", s.removerGestor(g2.getId()));

        System.out.println();
        System.out.println("Resultado: " + ok + " OK, " + falhas + " falhas");
        if (falhas > 0) {
            System.exit(1);
        }
    }
}
