package testes;

import backend.*;

public class TestePerfis {
    private static int total = 0;

    private static void verificar(boolean resultado, String descricao) {
        if (!resultado) throw new AssertionError(descricao);
        total++;
    }

    public static void main(String[] args) {
        Sistema s = new Sistema();
        Administrador a = new Administrador("Admin", "admin@teste.pt", "ficticia");
        verificar(!s.adicionarAdministrador(a), "Sem sessão não regista administradores");
        verificar(s.criarAdministradorInicial(a), "Cria o primeiro administrador");
        verificar(!s.criarAdministradorInicial(a), "Não repete a criação inicial");
        verificar(s.autenticar("admin@teste.pt", "ficticia") == a, "Entra como administrador");
        Colonia c = new Colonia("Aurora", "Marte");
        verificar(s.adicionarColonia(c), "Administrador cria colónia");
        GestorColonia g1 = new GestorColonia("Gestor 1", "g1@teste.pt", "ficticia");
        GestorColonia g2 = new GestorColonia("Gestor 2", "g2@teste.pt", "ficticia");
        verificar(s.adicionarGestor(g1) && s.adicionarGestor(g2), "Administrador regista gestores");
        Explorador h1 = new Explorador("Eva", "eva@teste.pt", "ficticia");
        Explorador h2 = new Explorador("Rui", "rui@teste.pt", "ficticia");
        verificar(s.adicionarHabitante(h1, c.getId()) && s.adicionarHabitante(h2, c.getId()), "Regista habitantes");
        verificar(s.autenticar("g1@teste.pt", "ficticia") == g1, "Entra como gestor");
        verificar(!s.adicionarColonia(new Colonia("Outra", "Terra")), "Gestor não cria colónias");
        verificar(!s.adicionarGestor(new GestorColonia("Outro", "outro@teste.pt", "x")), "Gestor não regista gestores");
        verificar(s.criarMissao("Outra", "Teste", g2.getId(), c.getId()) == null, "Gestor não cria para outro gestor");
        Missao m = s.criarMissao("Alfa", "Explorar", g1.getId(), c.getId());
        verificar(m != null, "Gestor cria missão própria");
        verificar(s.adicionarParticipante(m.getId(), h1.getId()), "Adiciona participante");
        verificar(s.alterarEstadoMissao(m.getId(), "Em curso"), "Inicia missão");
        s.autenticar("g2@teste.pt", "ficticia");
        verificar(!s.editarMissao(m.getId(), "Intrusão", "x"), "Outro gestor não edita");
        verificar(!s.removerMissao(m.getId()), "Outro gestor não remove");
        verificar(!s.adicionarParticipante(m.getId(), h2.getId()), "Outro gestor não altera equipa");
        verificar(!s.registarDescoberta(g1.getId(), m.getId(), h1.getId(), "Mineral", "09/12/2026", "Ferro"), "Não usa o ID de outro gestor");
        s.autenticar("g1@teste.pt", "ficticia");
        verificar(s.registarDescoberta(g1.getId(), m.getId(), h1.getId(), "Mineral", "09/12/2026", "Ferro"), "Gestor responsável regista descoberta");
        s.autenticar("eva@teste.pt", "ficticia");
        verificar(!s.editarHabitante(h2.getId(), "Alterado", "novo@teste.pt"), "Habitante não edita outro");
        verificar(!s.editarHabitante(h1.getId(), "Alterado", "invalido") && h1.getNome().equals("Eva"), "Email inválido não altera o nome");
        verificar(s.editarHabitante(h1.getId(), "Eva Nova", "eva@teste.pt"), "Habitante edita os próprios dados");
        verificar(!s.alterarEstadoMissao(m.getId(), "Concluída"), "Habitante não gere missão");
        verificar(!s.removerGestor(g2.getId()), "Habitante não remove gestores");
        verificar(s.contarDescobertas(h1.getId()) == 1, "Consulta estatísticas pessoais");
        s.terminarSessao();
        verificar(!s.sessaoAtiva(h1), "Termina sessão");
        verificar(!s.editarHabitante(h1.getId(), "Intrusão", "eva@teste.pt"), "Sem sessão não edita");
        s.autenticar("admin@teste.pt", "ficticia");
        verificar(s.autenticar("admin@teste.pt", "errada") == null && !s.sessaoAtiva(a), "Falha de login limpa sessão");
        System.out.println("Permissões: " + total + " verificações sem falhas.");
    }
}
