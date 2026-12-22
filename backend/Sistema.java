package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Sistema implements Serializable {

    private static final long serialVersionUID = 1L;

    private Utilizador utilizadorAutenticado;
    private List<Colonia> colonias;
    private List<Utilizador> utilizadores;
    private List<Missao> missoes;
    private List<Descoberta> descobertas;

    public Sistema() {
        colonias = new ArrayList<>();
        utilizadores = new ArrayList<>();
        missoes = new ArrayList<>();
        descobertas = new ArrayList<>();
    }
    
public Utilizador procurarUtilizador(int id) {
    for (int i = 0; i < utilizadores.size(); i++) {
        Utilizador u = utilizadores.get(i);
        if (u.getId() == id) {
            return u;
        }
    }
    return null;
}

public Utilizador procurarUtilizador(String email) {
    if (email == null || email.equals("")) {
        return null;
    }
    for (int i = 0; i < utilizadores.size(); i++) {
        Utilizador u = utilizadores.get(i);
        if (u.getEmail().equalsIgnoreCase(email)) {
            return u;
        }
    }
    return null;
}


public boolean adicionarAdministrador(Administrador administrador) {
        if (!(eAdministrador())) {
            return false;
        }
    if (administrador == null) {
        return false;
    }
    for (int i = 0; i < utilizadores.size(); i++) {
        Utilizador u = utilizadores.get(i);
        if (u.getId() == administrador.getId() ||
            u.getEmail().equalsIgnoreCase(administrador.getEmail())) {
            return false;
        }
    }
    utilizadores.add(administrador);
    return true;
}


public String identificarPerfil(Utilizador u) {
    if (u instanceof Habitante) {
        return "Habitante";
    }
    if (u instanceof GestorColonia) {
        return "Gestor";
    }
    if (u instanceof Administrador) {
        return "Administrador";
    }
    return null;
}


public List<Colonia> getColonias() {
    return new ArrayList<>(colonias);
}


public List<Utilizador> getUtilizadores() {
    return new ArrayList<>(utilizadores);
}

    // Autenticacao dos Utilizadores
    public Utilizador autenticar(String email, String password) {
        utilizadorAutenticado = null;
        for (int i = 0; i < utilizadores.size(); i++) {
            if (utilizadores.get(i).autenticar(email, password)) {
                utilizadorAutenticado = utilizadores.get(i);
                return utilizadores.get(i);
            }
        }
        return null;
    }

    // ======================= GESTÃO DE COLÓNIAS =======================

    // procura uma colónia pelo ID
    public Colonia procurarColonia(int id) {
        for (int i = 0; i < colonias.size(); i++) {
            if (colonias.get(i).getId() == id) {
                return colonias.get(i);
            }
        }
        return null;
    }

    // equalsIgnoreCase compara strings ignorando maiúsculas/minúsculas
    public boolean adicionarColonia(Colonia colonia) {
        if (!(eAdministrador())) {
            return false;
        }
        if (colonia == null) {
            return false;
        }

        for (int i = 0; i < colonias.size(); i++) {
            Colonia c = colonias.get(i);

            if (c.getId() == colonia.getId() ||
                (c.getNome().equalsIgnoreCase(colonia.getNome()) &&
                 c.getPlaneta().equalsIgnoreCase(colonia.getPlaneta()))) {
                return false;
            }
        }

        colonias.add(colonia);
        return true;
    }

    // remove a colónia se existir, não tiver habitantes e não tiver missões
    public boolean removerColonia(int id) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(id);

        if (c == null || c.getHabitantes().size() != 0) {
            return false;
        }

        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getColonia().getId() == id) {
                return false;
            }
        }

        colonias.remove(c);
        return true;
    }

    public boolean editarColonia(int id, String nome, String planeta) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(id);

        if (c == null || nome == null || planeta == null ||
            nome.equals("") || planeta.equals("")) {
            return false;
        }

        for (int i = 0; i < colonias.size(); i++) {
            Colonia outra = colonias.get(i);

            if (outra.getId() != id &&
                outra.getNome().equalsIgnoreCase(nome) &&
                outra.getPlaneta().equalsIgnoreCase(planeta)) {
                return false;
            }
        }

        c.setNome(nome);
        c.setPlaneta(planeta);
        return true;
    }

    // ======================= GESTÃO DE HABITANTES =======================

    public Habitante procurarHabitante(int id) {
        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            if (u instanceof Habitante && u.getId() == id) {
                return (Habitante) u;
            }
        }
        return null;
    }

    // verifica se a colónia existe e se o habitante não está repetido; depois adiciona às duas listas
    public boolean adicionarHabitante(Habitante habitante, int idColonia) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(idColonia);

        if (c == null || habitante == null) {
            return false;
        }

        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            if (u.getId() == habitante.getId() ||
                u.getEmail().equalsIgnoreCase(habitante.getEmail())) {
                return false;
            }
        }

        c.adicionarHabitante(habitante);
        utilizadores.add(habitante);
        return true;
    }

    // remove o habitante (se não estiver em nenhuma equipa nem tiver descobertas)
    public boolean removerHabitante(int id) {
        if (!(eAdministrador())) {
            return false;
        }
        Habitante h = procurarHabitante(id);

        if (h == null) {
            return false;
        }

        for (int i = 0; i < missoes.size(); i++) {
            if (estaNaEquipa(missoes.get(i), id)) {
                return false;
            }
        }

        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getHabitanteResponsavel().getId() == id) {
                return false;
            }
        }

        for (int i = 0; i < colonias.size(); i++) {
            colonias.get(i).removerHabitante(h);
        }

        utilizadores.remove(h);
        return true;
    }

    // as duas listas guardam referências para o mesmo objeto, por isso basta alterar o objeto
    public boolean editarHabitante(int id, String nome, String email) {
        if (!(eAdministrador() || (utilizadorAutenticado instanceof Habitante && utilizadorAutenticado.getId() == id))) {
            return false;
        }
        Habitante h = procurarHabitante(id);

        if (h == null || nome == null || email == null ||
            nome.equals("") || email.equals("") || !email.contains("@")) {
            return false;
        }

        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            if (u.getId() != id && u.getEmail().equalsIgnoreCase(email)) {
                return false;
            }
        }

        h.setNome(nome);
        h.setEmail(email);
        return true;
    }

    // ======================= GESTÃO DE GESTORES =======================

    public GestorColonia procurarGestor(int id) {
        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            if (u instanceof GestorColonia && u.getId() == id) {
                return (GestorColonia) u;
            }
        }
        return null;
    }

    // adiciona um gestor; não permite gestores nulos, repetidos ou com email já usado
    public boolean adicionarGestor(GestorColonia gestor) {
        if (!(eAdministrador())) {
            return false;
        }
        if (gestor == null) {
            return false;
        }

        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            if (u.getId() == gestor.getId() ||
                u.getEmail().equalsIgnoreCase(gestor.getEmail())) {
                return false;
            }
        }

        utilizadores.add(gestor);
        return true;
    }

    // remove um gestor; não é possível se ainda supervisionar alguma missão
    // (a verificação é feita na lista de missões, que é a fonte de verdade)
    public boolean removerGestor(int id) {
        if (!(eAdministrador())) {
            return false;
        }
        GestorColonia g = procurarGestor(id);

        if (g == null) {
            return false;
        }

        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getGestorResponsavel().getId() == id) {
                return false;
            }
        }

        utilizadores.remove(g);
        return true;
    }

    public List<GestorColonia> getGestores() {
        List<GestorColonia> resultado = new ArrayList<>();

        for (int i = 0; i < utilizadores.size(); i++) {
            if (utilizadores.get(i) instanceof GestorColonia) {
                resultado.add((GestorColonia) utilizadores.get(i));
            }
        }
        return resultado;
    }

    // ======================= GESTÃO DE MISSÕES =======================

    public Missao procurarMissao(int id) {
        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getId() == id) {
                return missoes.get(i);
            }
        }
        return null;
    }

    // verifica se já existe outra missão com a mesma designação na mesma colónia
    // (idIgnorar permite ignorar a própria missão ao editar; usar -1 se não se aplica)
    private boolean existeMissaoIgual(String designacao, int idColonia, int idIgnorar) {
        for (int i = 0; i < missoes.size(); i++) {
            Missao m = missoes.get(i);

            if (m.getId() != idIgnorar &&
                m.getColonia().getId() == idColonia &&
                m.getDesignacao().equalsIgnoreCase(designacao)) {
                return true;
            }
        }
        return false;
    }

    // cria e regista uma missão a partir dos ids do gestor e da colónia (devolve null se falhar)
    public Missao criarMissao(String designacao, String objetivo, int idGestor, int idColonia) {
        if (!eAdministrador() && !(utilizadorAutenticado instanceof GestorColonia &&
            utilizadorAutenticado.getId() == idGestor)) {
            return null;
        }
        GestorColonia g = procurarGestor(idGestor);
        Colonia c = procurarColonia(idColonia);

        if (g == null || c == null ||
            designacao == null || designacao.equals("") ||
            objetivo == null || objetivo.equals("")) {
            return null;
        }

        if (existeMissaoIgual(designacao, idColonia, -1)) {
            return null;
        }

        Missao m = new Missao(designacao, objetivo, g, c);

        if (!adicionarMissao(m)) {
            return null;
        }
        return m;
    }

    // a colónia e o gestor da missão têm de ser exatamente os objetos que estão no sistema,
    // para que os contadores sejam atualizados nos objetos certos
    public boolean adicionarMissao(Missao missao) {
        if (!eAdministrador() && !(utilizadorAutenticado instanceof GestorColonia &&
            missao != null && missao.getGestorResponsavel() == utilizadorAutenticado)) {
            return false;
        }
        if (missao == null || missao.getColonia() == null || missao.getGestorResponsavel() == null) {
            return false;
        }

        if (procurarColonia(missao.getColonia().getId()) != missao.getColonia()) {
            return false;
        }

        if (procurarGestor(missao.getGestorResponsavel().getId()) != missao.getGestorResponsavel()) {
            return false;
        }

        if (procurarMissao(missao.getId()) != null) {
            return false;
        }

        if (existeMissaoIgual(missao.getDesignacao(), missao.getColonia().getId(), missao.getId())) {
            return false;
        }

        missoes.add(missao);
        missao.getGestorResponsavel().incrementarMissoesSupervisionadas();

        // por segurança: se a missão já viesse concluída, o contador da colónia ficava errado
        if (missao.getEstado().equals("Concluída")) {
            missao.getColonia().incrementarMissoesConcluidas();
        }

        return true;
    }

    public boolean editarMissao(int id, String designacao, String objetivo) {
        if (!(podeGerirMissao(id))) {
            return false;
        }
        Missao m = procurarMissao(id);

        if (m == null || designacao == null || designacao.equals("") ||
            objetivo == null || objetivo.equals("")) {
            return false;
        }

        if (existeMissaoIgual(designacao, m.getColonia().getId(), id)) {
            return false;
        }

        m.setDesignacao(designacao);
        m.setObjetivo(objetivo);
        return true;
    }

    // não remove missões com descobertas; atualiza os contadores da colónia e do gestor
    public boolean removerMissao(int id) {
        if (!(podeGerirMissao(id))) {
            return false;
        }
        Missao m = procurarMissao(id);

        if (m == null) {
            return false;
        }

        if (contarDescobertasDaMissao(id) > 0) {
            return false;
        }

        if (m.getEstado().equals("Concluída")) {
            m.getColonia().decrementarMissoesConcluidas();
        }

        m.getGestorResponsavel().decrementarMissoesSupervisionadas();
        missoes.remove(m);
        return true;
    }

    // verifica se o habitante com este id faz parte da equipa da missão
    private boolean estaNaEquipa(Missao m, int idHabitante) {
        for (int i = 0; i < m.getEquipa().size(); i++) {
            if (m.getEquipa().get(i).getId() == idHabitante) {
                return true;
            }
        }
        return false;
    }

    public boolean adicionarParticipante(int idMissao, int idHabitante) {
        if (!(podeGerirMissao(idMissao))) {
            return false;
        }
        Missao m = procurarMissao(idMissao);
        Habitante h = procurarHabitante(idHabitante);

        if (m == null || h == null) {
            return false;
        }

        if (estaNaEquipa(m, idHabitante)) {
            return false;
        }

        // o habitante tem de pertencer à colónia da missão
        if (!m.getColonia().temHabitante(idHabitante)) {
            return false;
        }

        m.adicionarParticipante(h);
        return true;
    }

    public boolean removerParticipante(int idMissao, int idHabitante) {
        if (!(podeGerirMissao(idMissao))) {
            return false;
        }
        Missao m = procurarMissao(idMissao);
        Habitante h = procurarHabitante(idHabitante);

        if (m == null || h == null) {
            return false;
        }

        if (!estaNaEquipa(m, idHabitante)) {
            return false;
        }

        // não se pode tirar da equipa quem registou descobertas nesta missão
        for (int i = 0; i < descobertas.size(); i++) {
            Descoberta d = descobertas.get(i);

            if (d.getMissaoAssociada().getId() == idMissao &&
                d.getHabitanteResponsavel().getId() == idHabitante) {
                return false;
            }
        }

        // uma missão em curso ou concluída não pode ficar sem equipa
        if (!m.getEstado().equals("Planeada") && m.getEquipa().size() == 1) {
            return false;
        }
       
        m.removerParticipante(h);
        return true;
    }

    private boolean estadoValido(String estado) {
        return estado != null &&
               (estado.equals("Planeada") ||
                estado.equals("Em curso") ||
                estado.equals("Concluída"));
    }

    // altera o estado e mantém o contador de missões concluídas da colónia sempre certo
    public boolean alterarEstadoMissao(int id, String estado) {
        if (!(podeGerirMissao(id))) {
            return false;
        }
        Missao m = procurarMissao(id);

        if (m == null || !estadoValido(estado)) {
            return false;
        }

        String estadoAnterior = m.getEstado();

        if (estadoAnterior.equals(estado)) {
            return true;
        }

        // uma missão só pode arrancar/concluir se tiver equipa
        if (!estado.equals("Planeada") && m.getEquipa().isEmpty()) {
            return false;
        }

        // uma missão com descobertas não pode voltar a "Planeada"
        if (estado.equals("Planeada") && contarDescobertasDaMissao(id) > 0) {
            return false;
        }

        if (!estadoAnterior.equals("Concluída") && estado.equals("Concluída")) {
            m.getColonia().incrementarMissoesConcluidas();
        } else if (estadoAnterior.equals("Concluída") && !estado.equals("Concluída")) {
            m.getColonia().decrementarMissoesConcluidas();
        }

        m.setEstado(estado);
        return true;
    }

    public List<Missao> getMissoes() {
        return new ArrayList<>(missoes);
    }

    // missões supervisionadas por um gestor
    public List<Missao> getMissoesDoGestor(int idGestor) {
        List<Missao> resultado = new ArrayList<>();

        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getGestorResponsavel().getId() == idGestor) {
                resultado.add(missoes.get(i));
            }
        }
        return resultado;
    }

    // todas as missões em que o habitante faz parte da equipa
    public List<Missao> getMissoesDoHabitante(int idHabitante) {
        List<Missao> resultado = new ArrayList<>();

        for (int i = 0; i < missoes.size(); i++) {
            if (estaNaEquipa(missoes.get(i), idHabitante)) {
                resultado.add(missoes.get(i));
            }
        }
        return resultado;
    }

    public int contarMissoesRealizadas(int idHabitante) {
        int total = 0;

        for (int i = 0; i < missoes.size(); i++) {
            Missao m = missoes.get(i);

            if (m.getEstado().equals("Concluída") && estaNaEquipa(m, idHabitante)) {
                total++;
            }
        }
        return total;
    }

    // ======================= GESTÃO DE DESCOBERTAS =======================

    // regista uma descoberta; só em missões "Em curso" e por habitantes da equipa
    public boolean registarDescoberta(int idMissao, int idHabitante, String tipo, String data, String descricao) {
        if (!(podeGerirMissao(idMissao))) {
            return false;
        }
        Missao m = procurarMissao(idMissao);
        Habitante h = procurarHabitante(idHabitante);

        if (m == null || h == null || tipo == null || tipo.equals("") ||
            data == null || data.equals("") ||
            descricao == null || descricao.equals("")) {
            return false;
        }

        if (!m.getEstado().equals("Em curso")) {
            return false;
        }

        if (!estaNaEquipa(m, idHabitante)) {
            return false;
        }

        descobertas.add(new Descoberta(m, h, tipo, data, descricao));
        return true;
    }

    // versão usada pelo gestor: só pode registar em missões que ele supervisiona
    public boolean registarDescoberta(int idGestor, int idMissao, int idHabitante,
                                      String tipo, String data, String descricao) {
        Missao m = procurarMissao(idMissao);

        if (procurarGestor(idGestor) == null || m == null ||
            m.getGestorResponsavel().getId() != idGestor) {
            return false;
        }

        return registarDescoberta(idMissao, idHabitante, tipo, data, descricao);
    }

    public Descoberta procurarDescoberta(int id) {
        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getId() == id) {
                return descobertas.get(i);
            }
        }
        return null;
    }

    public boolean removerDescoberta(int id) {
        Descoberta encontrada = procurarDescoberta(id);
        if (encontrada == null || !podeGerirMissao(encontrada.getMissaoAssociada().getId())) {
            return false;
        }
        Descoberta d = procurarDescoberta(id);

        if (d == null) {
            return false;
        }

        descobertas.remove(d);
        return true;
    }

    public List<Descoberta> getDescobertas() {
        return new ArrayList<>(descobertas);
    }

    public List<Descoberta> getDescobertasDaMissao(int idMissao) {
        List<Descoberta> resultado = new ArrayList<>();

        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getMissaoAssociada().getId() == idMissao) {
                resultado.add(descobertas.get(i));
            }
        }
        return resultado;
    }

    public int contarDescobertasDaMissao(int idMissao) {
        return getDescobertasDaMissao(idMissao).size();
    }

    // número de descobertas registadas por um habitante
    public int contarDescobertas(int idHabitante) {
        int total = 0;

        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getHabitanteResponsavel().getId() == idHabitante) {
                total++;
            }
        }
        return total;
    }

    public boolean criarAdministradorInicial(Administrador administrador) {
        if (administrador == null || !utilizadores.isEmpty()) {
            return false;
        }
        utilizadores.add(administrador);
        return true;
    }

    public void terminarSessao() {
        utilizadorAutenticado = null;
    }

    public boolean sessaoAtiva(Utilizador u) {
        return u != null && utilizadorAutenticado == u && procurarUtilizador(u.getId()) == u;
    }

    private boolean eAdministrador() {
        return sessaoAtiva(utilizadorAutenticado) && utilizadorAutenticado instanceof Administrador;
    }

    private boolean podeGerirMissao(int idMissao) {
        Missao m = procurarMissao(idMissao);
        return m != null && sessaoAtiva(utilizadorAutenticado) &&
               (eAdministrador() || (utilizadorAutenticado instanceof GestorColonia &&
                m.getGestorResponsavel() == utilizadorAutenticado));
    }


    public Sistema criarCopiaParaGravar() {
        Sistema copia = new Sistema();
        copia.colonias = new ArrayList<>(colonias);
        copia.utilizadores = new ArrayList<>(utilizadores);
        copia.missoes = new ArrayList<>(missoes);
        copia.descobertas = new ArrayList<>(descobertas);
        return copia;
    }
}
