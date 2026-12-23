package backend;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

// Classe responsável por guardar e carregar o estado do sistema em ficheiros.
public class PersistenciaFicheiro {

    // Guarda o estado do sistema num ficheiro, criando uma cópia de segurança e um ficheiro temporário para evitar perda de dados.
    public static void guardar(Sistema sistema, String caminho) throws IOException {
        if (sistema == null) {
            throw new IllegalArgumentException("Não existe um sistema para guardar.");
        }

        File ficheiro = new File(caminho).getAbsoluteFile(); // Garante que o caminho é absoluto para evitar problemas de diretório relativo.
        File temporario = new File(caminho + ".tmp").getAbsoluteFile(); // Ficheiro temporário para gravar os dados antes de substituir o ficheiro original.
        File copiaSeguranca = new File(caminho + ".bak").getAbsoluteFile();  // Ficheiro de cópia de segurança para manter os dados anteriores caso a gravação falhe.

        if (ficheiro.exists() && !ficheiro.isFile()) { // Verifica se o caminho do ficheiro original é válido.
            throw new IOException("O caminho dos dados não corresponde a um ficheiro.");
        }
        if (copiaSeguranca.exists() && !copiaSeguranca.isFile()) { // Verifica se o caminho da cópia de segurança é válido.
            throw new IOException("O caminho da cópia de segurança não corresponde a um ficheiro.");
        }

        // Grava os dados do sistema no ficheiro temporário.
        FileOutputStream ficheiroSaida = new FileOutputStream(temporario); // Abre o ficheiro temporário para escrita.
        // Bloco try-finally para garantir que o ficheiro é fechado mesmo que ocorra uma exceção.
        try { 
            ObjectOutputStream saida = new ObjectOutputStream(ficheiroSaida); // Cria um ObjectOutputStream para escrever objetos no ficheiro.
           
            // Escreve uma string de identificação do formato do ficheiro e os dados do sistema, incluindo os contadores de IDs.
            try { 
                saida.writeUTF("COLONIAS_V1");  // Identificador do formato do ficheiro para verificar compatibilidade ao carregar.
                saida.writeObject(sistema.criarCopiaParaGravar());  // Grava uma cópia do sistema para evitar problemas de concorrência e garantir consistência dos dados.
                saida.writeInt(Utilizador.getProximoID());  // Grava o próximo ID de utilizador para manter a sequência correta ao carregar os dados.
                saida.writeInt(Colonia.getProximoID());  
                saida.writeInt(Missao.getProximoID());
                saida.writeInt(Descoberta.getProximoID());
            } finally {
                saida.close();
            }
        } finally {
            ficheiroSaida.close();
        }

        // Se o ficheiro original existia, cria uma cópia de segurança antes de substituir o ficheiro original pelo temporário.
        // Se a cópia de segurança não puder ser criada, mantém os dados anteriores e lança uma exceção.
        boolean existiaFicheiro = ficheiro.exists();
        if (existiaFicheiro) {
            if (copiaSeguranca.exists() && !copiaSeguranca.delete()) {
                throw new IOException("Não foi possível substituir a cópia de segurança. Os dados anteriores foram mantidos.");
            }
            if (!ficheiro.renameTo(copiaSeguranca)) {
                throw new IOException("Não foi possível criar a cópia de segurança. O ficheiro anterior foi mantido.");
            }
        }

        if (!temporario.renameTo(ficheiro)) {
            if (existiaFicheiro && !copiaSeguranca.renameTo(ficheiro)) {
                throw new IOException("A gravação falhou. Os dados anteriores continuam no ficheiro .bak.");
            }
            throw new IOException("Não foi possível concluir a gravação. Os dados anteriores foram mantidos.");
        }
    }

    // Carrega o estado do sistema a partir de um ficheiro, verificando a compatibilidade do formato e restaurando os contadores de IDs.
    public static Sistema carregar(String caminho) throws IOException, ClassNotFoundException {
        File ficheiro = new File(caminho);
        if (!ficheiro.exists()) {
            File copiaSeguranca = new File(caminho + ".bak");
            if (copiaSeguranca.exists()) {
                ficheiro = copiaSeguranca;
            } else {
                return new Sistema();
            }
        }

        // Abre o ficheiro para leitura e cria um ObjectInputStream para ler objetos do ficheiro.
        FileInputStream ficheiroEntrada = new FileInputStream(ficheiro);
        try {
            ObjectInputStream entrada = new ObjectInputStream(ficheiroEntrada);  
            try {
                if (!entrada.readUTF().equals("COLONIAS_V1")) {  // Verifica se o ficheiro tem o formato correto, caso contrário lança uma exceção.
                    throw new IOException("O formato do ficheiro não é reconhecido.");
                }

                Object objeto = entrada.readObject();  // Lê o objeto do ficheiro, que deve ser uma instância da classe Sistema.
                if (!(objeto instanceof Sistema)) {
                    throw new IOException("O ficheiro não contém os dados de um Sistema.");
                }
                // Lê os contadores de IDs do ficheiro para restaurar a sequência correta ao carregar os dados.
                Sistema sistema = (Sistema) objeto;  // Converte o objeto lido para a classe Sistema.
                int proximoUtilizador = entrada.readInt(); 
                int proximaColonia = entrada.readInt();
                int proximaMissao = entrada.readInt();
                int proximaDescoberta = entrada.readInt();

                // Verifica se os contadores de IDs são válidos (maiores que zero), caso contrário lança uma exceção.
                if (proximoUtilizador < 1 || proximaColonia < 1 ||
                    proximaMissao < 1 || proximaDescoberta < 1) {
                    throw new IOException("Os contadores de IDs do ficheiro são inválidos.");
                }

                // Atualiza os contadores de IDs das classes correspondentes para manter a sequência correta ao criar novos objetos.
                Utilizador.atualizarProximoID(proximoUtilizador);
                Colonia.atualizarProximoID(proximaColonia);
                Missao.atualizarProximoID(proximaMissao);
                Descoberta.atualizarProximoID(proximaDescoberta);
                sistema.terminarSessao();
                return sistema;
            } finally {
                entrada.close();
            }
        } finally {
            ficheiroEntrada.close();
        }
    }
}
