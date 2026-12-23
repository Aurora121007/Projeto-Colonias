package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


// Classe central do sistema: guarda e gere utilizadores, colónias, missões e descobertas.
// Também controla a autenticação e as permissões dos diferentes perfis.
public class Sistema implements Serializable {

    private static final long serialVersionUID = 1L;

    private Utilizador utilizadorAutenticado;
    private List<Colonia> colonias;
    private List<Utilizador> utilizadores;
    private List<Missao> missoes;
    private List<Descoberta> descobertas;

    // Construtor que inicializa as listas utilizadas para guardar os dados.
    public Sistema() {
        colonias = new ArrayList<>();
        utilizadores = new ArrayList<>();
        missoes = new ArrayList<>();
        descobertas = new ArrayList<>();
    }
    
 // Procura um utilizador pelo ID e devolve-o; devolve null se não existir.
public Utilizador procurarUtilizador(int id) {
    for (int i = 0; i < utilizadores.size(); i++) {
        Utilizador u = utilizadores.get(i);
        if (u.getId() == id) {  // Verifica se o ID do utilizador corresponde ao ID procurado.
            return u;
        }
    }
    return null;
}

 // Procura um utilizador pelo email, sem distinguir maiúsculas de minúsculas.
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

// Adiciona um administrador, desde que a sessão seja de um administrador e que não exista outro utilizador com o mesmo ID ou email.
public boolean adicionarAdministrador(Administrador administrador) {
        if (!(eAdministrador())) {
            return false;
        }

    if (administrador == null) {
        return false;
    }
    for (int i = 0; i < utilizadores.size(); i++) {
        Utilizador u = utilizadores.get(i);
        if (u.getId() == administrador.getId() || u.getEmail().equalsIgnoreCase(administrador.getEmail())) {
            return false;
        }
    }
    utilizadores.add(administrador);
    return true;
}

// Identifica o perfil de um utilizador e devolve o respetivo nome.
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

// Devolve uma cópia da lista de colónias.
public List<Colonia> getColonias() {
    return new ArrayList<>(colonias);
}

// Devolve uma cópia da lista de utilizadores.
public List<Utilizador> getUtilizadores() {
    return new ArrayList<>(utilizadores);
}

    // Autentica um utilizador através do email e da palavra-passe.
    // Devolve o utilizador se os dados estiverem corretos; caso contrário, devolve null.
    public Utilizador autenticar(String email, String password) {
        utilizadorAutenticado = null;
        // Percorre a lista de utilizadores até encontrar os dados de autenticação.
        for (int i = 0; i < utilizadores.size(); i++) {
            if (utilizadores.get(i).autenticar(email, password)) {
                utilizadorAutenticado = utilizadores.get(i);
                return utilizadores.get(i);
            }
        }
        return null;
    }

    // ======================= GESTÃO DE COLÓNIAS =======================

    // Procura uma colónia pelo ID e devolve-a; devolve null se não existir.
    public Colonia procurarColonia(int id) {
        for (int i = 0; i < colonias.size(); i++) {
            if (colonias.get(i).getId() == id) {   // Verifica se o ID da colónia corresponde ao ID procurado.
                return colonias.get(i);
            }
        }
        return null;
    }

    //Adiciona uma colónia, impedindo duplicados.
    // Só pode ser utilizada por um administrador.
    public boolean adicionarColonia(Colonia colonia) {
        if (!(eAdministrador())) {
            return false;
        }
        if (colonia == null) {
            return false;
        }

        // Percorre as colónias para verificar se já existe uma igual.
        for (int i = 0; i < colonias.size(); i++) {
            Colonia c = colonias.get(i);

            // Não permite repetir o ID nem o nome e planeta.
            if (c.getId() == colonia.getId() ||
                (c.getNome().equalsIgnoreCase(colonia.getNome()) &&
                 c.getPlaneta().equalsIgnoreCase(colonia.getPlaneta()))) {
                return false;
            }
        }

        colonias.add(colonia);
        return true;
    }

    // Remove uma colónia se existir e não tiver habitantes nem missões associadas.
    public boolean removerColonia(int id) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(id);

        // Verifica se a colónia existe e se não tem habitantes.
        if (c == null || c.getHabitantes().size() != 0) {
            return false;
        }

        // Percorre as missões para verificar se alguma pertence à colónia.
        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getColonia().getId() == id) {
                return false;
            }
        }

        colonias.remove(c);
        return true;
    }

    // Altera o nome e o planeta de uma colónia, impedindo dados inválidos e duplicados.
    public boolean editarColonia(int id, String nome, String planeta) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(id);

        if (c == null || nome == null || planeta == null ||
            nome.equals("") || planeta.equals("")) {
            return false;
        }

         // Percorre as colónias para verificar se outra já tem o mesmo nome e planeta.
        for (int i = 0; i < colonias.size(); i++) {
            Colonia outra = colonias.get(i);

            // Ignora a própria colónia e verifica se existe outra com os mesmos dados.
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

     // Procura um habitante pelo ID e devolve-o; devolve null se não existir.
    public Habitante procurarHabitante(int id) {
        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            // Verifica se é um habitante e se tem o ID procurado.
            if (u instanceof Habitante && u.getId() == id) {
                return (Habitante) u;
            }
        }
        return null;
    }

    // verifica se a colónia existe e se o habitante não está repetido; depois adiciona às duas listas
    // Adiciona um habitante à colónia indicada e à lista geral de utilizadores.
    // Impede a repetição do ID ou do email.
    public boolean adicionarHabitante(Habitante habitante, int idColonia) {
        if (!(eAdministrador())) {
            return false;
        }
        Colonia c = procurarColonia(idColonia);

        if (c == null || habitante == null) {
            return false;
        }

        // Percorre os utilizadores para verificar se o habitante já está registado.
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

        // Percorre as missões para verificar se o habitante pertence a alguma equipa.
        for (int i = 0; i < missoes.size(); i++) {
            if (estaNaEquipa(missoes.get(i), id)) {
                return false;
            }
        }

        // Percorre as descobertas para verificar se o habitante é responsável por alguma.
        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getHabitanteResponsavel().getId() == id) {
                return false;
            }
        }

        // Percorre as colónias para remover o habitante de todas as listas onde possa estar.
        for (int i = 0; i < colonias.size(); i++) {
            colonias.get(i).removerHabitante(h);
        }

        utilizadores.remove(h);
        return true;
    }

     // Altera o nome e o email de um habitante.
    // Pode ser utilizado por um administrador ou pelo próprio habitante.
    public boolean editarHabitante(int id, String nome, String email) {
       
        // Verifica se o utilizador não é administrador nem o próprio habitante.
        if (!(eAdministrador() || (utilizadorAutenticado instanceof Habitante && utilizadorAutenticado.getId() == id))) {
            return false;
        }
        Habitante h = procurarHabitante(id);

        if (h == null || nome == null || email == null ||
            nome.equals("") || email.equals("") || !email.contains("@")) {
            return false;
        }

         // Percorre os utilizadores para verificar se outro já utiliza esse email.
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

    // Procura um gestor pelo ID e devolve-o; devolve null se não existir.
    public GestorColonia procurarGestor(int id) {
        for (int i = 0; i < utilizadores.size(); i++) {
            Utilizador u = utilizadores.get(i);

            // Verifica se é um gestor e se tem o ID procurado.
            if (u instanceof GestorColonia && u.getId() == id) {
                return (GestorColonia) u;
            }
        }
        return null;
    }

    // adiciona um gestor à lista de utilizadores; não permite gestores nulos, com IDs repetidos ou com email já usado
    public boolean adicionarGestor(GestorColonia gestor) {
        // Verifica se o utilizador autenticado não é administrador, se não for, retorna false.
        if (!(eAdministrador())) {
            return false;
        }
        if (gestor == null) {
            return false;
        }

        // Percorre os utilizadores para verificar se o gestor já está registado.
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

    // // Remove um gestor se existir e não supervisionar nenhuma missão.
    // (a verificação é feita na lista de missões, que é a fonte de verdade)
    public boolean removerGestor(int id) {
        if (!(eAdministrador())) {
            return false;
        }
        GestorColonia g = procurarGestor(id);

        if (g == null) {
            return false;
        }

        // Percorre as missões para verificar se o gestor supervisiona alguma.
        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getGestorResponsavel().getId() == id) {
                return false;
            }
        }

        utilizadores.remove(g);
        return true;
    }

    // Devolve uma lista com todos os gestores registados.
    public List<GestorColonia> getGestores() {
        List<GestorColonia> resultado = new ArrayList<>();

        // Percorre os utilizadores e seleciona apenas os gestores.
        for (int i = 0; i < utilizadores.size(); i++) {
            if (utilizadores.get(i) instanceof GestorColonia) {
                resultado.add((GestorColonia) utilizadores.get(i));
            }
        }
        return resultado;
    }

    // ======================= GESTÃO DE MISSÕES =======================

    // Procura uma missão pelo ID e devolve-a; devolve null se não existir.
    public Missao procurarMissao(int id) {
        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getId() == id) {    // Verifica se o ID da missão corresponde ao ID procurado.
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

            // Verifica se não é a missão a ignorar, se pertence à mesma colónia e se tem a mesma designação.
            if (m.getId() != idIgnorar &&
                m.getColonia().getId() == idColonia &&
                m.getDesignacao().equalsIgnoreCase(designacao)) {
                return true;
            }
        }
        return false;
    }

    // Cria e regista uma missão a partir dos ids do gestor e da colónia (devolve null se falhar).
    // Pode ser utilizada por um administrador ou pelo gestor responsável.
    public Missao criarMissao(String designacao, String objetivo, int idGestor, int idColonia) {
        if (!eAdministrador() && !(utilizadorAutenticado instanceof GestorColonia &&
            utilizadorAutenticado.getId() == idGestor)) {
            return null;
        }
        GestorColonia g = procurarGestor(idGestor);   // Procura o gestor pelo ID.
        Colonia c = procurarColonia(idColonia);       // Procura a colónia pelo ID.

        if (g == null || c == null ||
            designacao == null || designacao.equals("") ||
            objetivo == null || objetivo.equals("")) {
            return null;
        }

        // Verifica se já existe uma missão com a mesma designação nessa colónia.
        if (existeMissaoIgual(designacao, idColonia, -1)) {        //-1: não encontrou o elemento
            return null;
        }

        Missao m = new Missao(designacao, objetivo, g, c);    // Cria a missão com estado "Planeada" e equipa vazia.

        if (!adicionarMissao(m)) {      // Adiciona a missão ao sistema; se falhar, devolve null.
            return null;
        }
        return m;
    }

    /// Adiciona uma missão ao sistema e atualiza os contadores do gestor e da colónia.
    // A colónia e o gestor têm de ser os mesmos objetos que estão registados no sistema para que os contadores sejam atualizados nos objetos certos
    public boolean adicionarMissao(Missao missao) {
       
        // Só o administrador ou o gestor responsável podem adicionar missões.
        if (!eAdministrador() && !(utilizadorAutenticado instanceof GestorColonia &&
            missao != null && missao.getGestorResponsavel() == utilizadorAutenticado)) { 
            return false;
        }
        if (missao == null || missao.getColonia() == null || missao.getGestorResponsavel() == null) { //
            return false;
        }

        // Verifica se a colónia da missão é a mesma que está registada no sistema.
        if (procurarColonia(missao.getColonia().getId()) != missao.getColonia()) {    
            return false;
        }

        // Verifica se o gestor da missão é o mesmo que está registado no sistema.
        if (procurarGestor(missao.getGestorResponsavel().getId()) != missao.getGestorResponsavel()) {  
            return false;
        }

        // Verifica se já existe uma missão com o mesmo ID no sistema.
        if (procurarMissao(missao.getId()) != null) {     
            return false;
        }

        // Verifica se já existe uma missão com a mesma designação na mesma colónia.
        if (existeMissaoIgual(missao.getDesignacao(), missao.getColonia().getId(), missao.getId())) {  
            return false;
        }

        missoes.add(missao);
        missao.getGestorResponsavel().incrementarMissoesSupervisionadas();

         // Se a missão já estiver concluída, atualiza também o contador da colónia.
        // por segurança: se a missão já viesse concluída, o contador da colónia ficava errado
        if (missao.getEstado().equals("Concluída")) {
            missao.getColonia().incrementarMissoesConcluidas();
        }

        return true;
    }

    // Altera a designação e o objetivo de uma missão.
    // Só pode ser utilizada por um administrador ou pelo gestor responsável.
    public boolean editarMissao(int id, String designacao, String objetivo) {
        if (!(podeGerirMissao(id))) {   // Verifica se o utilizador autenticado pode gerir a missão.
            return false;
        }
        Missao m = procurarMissao(id);  // Procura a missão pelo ID.

        if (m == null || designacao == null || designacao.equals("") ||
            objetivo == null || objetivo.equals("")) {
            return false;
        }

        // Verifica se já existe outra missão com a mesma designação na mesma colónia.
        if (existeMissaoIgual(designacao, m.getColonia().getId(), id)) {  
            return false;
        }

        m.setDesignacao(designacao); 
        m.setObjetivo(objetivo);
        return true;
    }

    // Remove uma missão se não tiver descobertas associadas.
    // Atualiza os contadores da colónia e do gestor antes de a remover.
    public boolean removerMissao(int id) {
        if (!(podeGerirMissao(id))) { 
            return false;
        }
        Missao m = procurarMissao(id); 

        if (m == null) {
            return false;
        }

        // Não se pode remover uma missão que tenha descobertas associadas.
        if (contarDescobertasDaMissao(id) > 0) {
            return false;
        }

        // Atualiza os contadores da colónia e do gestor antes de remover a missão.
        if (m.getEstado().equals("Concluída")) {// Se a missão estava concluída, decrementa o contador de missões concluídas da colónia.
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

    // Adiciona um habitante à equipa de uma missão.
    // O habitante tem de existir e pertencer à colónia da missão.
    public boolean adicionarParticipante(int idMissao, int idHabitante) {
        if (!(podeGerirMissao(idMissao))) {
            return false;
        }
        Missao m = procurarMissao(idMissao);
        Habitante h = procurarHabitante(idHabitante); 

        if (m == null || h == null) {
            return false;
        }

        if (estaNaEquipa(m, idHabitante)) { // Verifica se o habitante já faz parte da equipa da missão.
            return false;
        }

        // o habitante tem de pertencer à colónia da missão
        if (!m.getColonia().temHabitante(idHabitante)) {
            return false;
        }

        m.adicionarParticipante(h);
        return true;
    }

     // Remove um habitante da equipa de uma missão, respeitando as regras da missão.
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

        // Percorre as descobertas para verificar se o habitante registou alguma nesta missão.
        // Não se pode tirar da equipa quem registou descobertas nesta missão
        for (int i = 0; i < descobertas.size(); i++) {
            Descoberta d = descobertas.get(i);

            if (d.getMissaoAssociada().getId() == idMissao && // Verifica se a descoberta pertence à missão e se o habitante é o responsável.
                d.getHabitanteResponsavel().getId() == idHabitante) { // Se o habitante registou descobertas nesta missão, não pode ser removido da equipa.
                return false;
            }
        }

        // uma missão em curso ou concluída não pode ficar sem equipa
        if (!m.getEstado().equals("Planeada") && m.getEquipa().size() == 1) { // Verifica se a missão não está planeada e se a equipa tem apenas um habitante.
            return false;
        }
       
        m.removerParticipante(h);
        return true;
    }

     // Verifica se o estado indicado é um dos três estados permitidos.
    private boolean estadoValido(String estado) {
        return estado != null &&
               (estado.equals("Planeada") ||
                estado.equals("Em curso") ||
                estado.equals("Concluída"));
    }

     // Altera o estado de uma missão e atualiza o contador de missões concluídas da colónia.
    public boolean alterarEstadoMissao(int id, String estado) {
        if (!(podeGerirMissao(id))) {
            return false;
        }
        Missao m = procurarMissao(id);

        if (m == null || !estadoValido(estado)) {
            return false;
        }

        String estadoAnterior = m.getEstado(); // Guarda o estado anterior da missão para verificar se houve alteração.

        if (estadoAnterior.equals(estado)) {
            return true;
        }

        // Uma missão só pode começar ou ser concluída se tiver participantes.
        if (!estado.equals("Planeada") && m.getEquipa().isEmpty()) {  // Verifica se a missão não está planeada e se a equipa está vazia.
            return false;
        }

        // Verifica se a missão está a ser alterada para "Planeada" e se já tem descobertas registadas.
        // uma missão com descobertas não pode voltar a "Planeada"
        if (estado.equals("Planeada") && contarDescobertasDaMissao(id) > 0) { 
            return false;
        }

        // Atualiza o contador de missões concluídas da colónia com base na alteração do estado da missão.
        if (!estadoAnterior.equals("Concluída") && estado.equals("Concluída")) { // Se a missão estava em outro estado e agora está concluída, incrementa o contador de missões concluídas da colónia.
            m.getColonia().incrementarMissoesConcluidas();
        } else if (estadoAnterior.equals("Concluída") && !estado.equals("Concluída")) { // Se a missão estava concluída e agora está em outro estado, decrementa o contador de missões concluídas da colónia.
            m.getColonia().decrementarMissoesConcluidas();
        }

        m.setEstado(estado);
        return true;
    }

    // Devolve uma cópia da lista de missões.
    public List<Missao> getMissoes() {
        return new ArrayList<>(missoes);
    }

    // Devolve as missões supervisionadas por um determinado gestor.
    public List<Missao> getMissoesDoGestor(int idGestor) {
        List<Missao> resultado = new ArrayList<>();

        // Percorre todas as missões e seleciona as que pertencem ao gestor indicado.
        for (int i = 0; i < missoes.size(); i++) {
            if (missoes.get(i).getGestorResponsavel().getId() == idGestor) {
                resultado.add(missoes.get(i));
            }
        }
        return resultado;
    }

    // Devolve as missões em que um determinado habitante faz parte da equipa.
    public List<Missao> getMissoesDoHabitante(int idHabitante) {
        List<Missao> resultado = new ArrayList<>();

        // Percorre todas as missões e verifica se o habitante faz parte de cada equipa.
        for (int i = 0; i < missoes.size(); i++) {
            if (estaNaEquipa(missoes.get(i), idHabitante)) {
                resultado.add(missoes.get(i));
            }
        }
        return resultado;
    }

    // Devolve o número de missões realizadas/concluídas por um determinado habitante.
    public int contarMissoesRealizadas(int idHabitante) {
        int total = 0;

         // Percorre todas as missões para contar as concluídas em que o habitante participou.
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

        descobertas.add(new Descoberta(m, h, tipo, data, descricao)); // Cria uma nova descoberta e adiciona-a à lista de descobertas.
        return true;
    }

    // versão usada pelo gestor: só permite registar descobertas em missões que estejam sob a sua responsabilidade.
    public boolean registarDescoberta(int idGestor, int idMissao, int idHabitante, String tipo, String data, String descricao) {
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

    // Remove uma descoberta se existir e se o utilizador autenticado puder gerir a missão associada.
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

    // Devolve uma cópia da lista de descobertas.
    public List<Descoberta> getDescobertas() {
        return new ArrayList<>(descobertas);
    }

    // Devolve as descobertas registadas numa determinada missão.
    public List<Descoberta> getDescobertasDaMissao(int idMissao) {
        List<Descoberta> resultado = new ArrayList<>();

        // Percorre as descobertas e seleciona as que pertencem à missão indicada.
        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getMissaoAssociada().getId() == idMissao) {
                resultado.add(descobertas.get(i));
            }
        }
        return resultado;
    }
    // Conta o número de descobertas associadas a uma missão.
    public int contarDescobertasDaMissao(int idMissao) {
        return getDescobertasDaMissao(idMissao).size();
    }

    // Conta o número de descobertas registadas por um determinado habitante.
    public int contarDescobertas(int idHabitante) {
        int total = 0;

        // Percorre as descobertas e aumenta o contador quando encontra o habitante.
        for (int i = 0; i < descobertas.size(); i++) {
            if (descobertas.get(i).getHabitanteResponsavel().getId() == idHabitante) {
                total++;
            }
        }
        return total;
    }

    // Cria o primeiro administrador, apenas se ainda não existirem utilizadores.
    public boolean criarAdministradorInicial(Administrador administrador) {
        if (administrador == null || !utilizadores.isEmpty()) { // Só permite criar o administrador inicial se não houver utilizadores registados.
            return false;
        }
        utilizadores.add(administrador);
        return true;
    }

    // Termina a sessão do utilizador autenticado, definindo-o como null.
    public void terminarSessao() {
        utilizadorAutenticado = null;
    }

    // Verifica se a sessão do utilizador indicado está ativa, ou seja, se é o mesmo que está autenticado e se existe no sistema.
    public boolean sessaoAtiva(Utilizador u) {
        return u != null && utilizadorAutenticado == u && procurarUtilizador(u.getId()) == u;
    }

    // Verifica se existe uma sessão ativa de administrador.
    private boolean eAdministrador() {
        return sessaoAtiva(utilizadorAutenticado) && utilizadorAutenticado instanceof Administrador;
    }

    // Verifica se o utilizador autenticado pode gerir a missão indicada, ou seja, se é administrador ou gestor responsável.
    private boolean podeGerirMissao(int idMissao) {
        Missao m = procurarMissao(idMissao);
        return m != null && sessaoAtiva(utilizadorAutenticado) &&
               (eAdministrador() || (utilizadorAutenticado instanceof GestorColonia &&
                m.getGestorResponsavel() == utilizadorAutenticado));
    }

// Cria uma cópia do sistema para gravar, evitando problemas de concorrência e garantindo que os dados gravados são consistentes.
    public Sistema criarCopiaParaGravar() {
        Sistema copia = new Sistema();
        copia.colonias = new ArrayList<>(colonias);
        copia.utilizadores = new ArrayList<>(utilizadores);
        copia.missoes = new ArrayList<>(missoes);
        copia.descobertas = new ArrayList<>(descobertas);
        return copia;
    }
}
