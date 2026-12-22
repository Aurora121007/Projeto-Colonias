package backend;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class PersistenciaFicheiro {

    public static void guardar(Sistema sistema, String caminho) throws IOException {
        if (sistema == null) {
            throw new IllegalArgumentException("Não existe um sistema para guardar.");
        }

        File ficheiro = new File(caminho).getAbsoluteFile();
        File temporario = new File(caminho + ".tmp").getAbsoluteFile();
        File copiaSeguranca = new File(caminho + ".bak").getAbsoluteFile();

        if (ficheiro.exists() && !ficheiro.isFile()) {
            throw new IOException("O caminho dos dados não corresponde a um ficheiro.");
        }
        if (copiaSeguranca.exists() && !copiaSeguranca.isFile()) {
            throw new IOException("O caminho da cópia de segurança não corresponde a um ficheiro.");
        }

        FileOutputStream ficheiroSaida = new FileOutputStream(temporario);
        try {
            ObjectOutputStream saida = new ObjectOutputStream(ficheiroSaida);
            try {
                saida.writeUTF("COLONIAS_V1");
                saida.writeObject(sistema.criarCopiaParaGravar());
                saida.writeInt(Utilizador.getProximoID());
                saida.writeInt(Colonia.getProximoID());
                saida.writeInt(Missao.getProximoID());
                saida.writeInt(Descoberta.getProximoID());
            } finally {
                saida.close();
            }
        } finally {
            ficheiroSaida.close();
        }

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

        FileInputStream ficheiroEntrada = new FileInputStream(ficheiro);
        try {
            ObjectInputStream entrada = new ObjectInputStream(ficheiroEntrada);
            try {
                if (!entrada.readUTF().equals("COLONIAS_V1")) {
                    throw new IOException("O formato do ficheiro não é reconhecido.");
                }

                Object objeto = entrada.readObject();
                if (!(objeto instanceof Sistema)) {
                    throw new IOException("O ficheiro não contém os dados de um Sistema.");
                }
                Sistema sistema = (Sistema) objeto;
                int proximoUtilizador = entrada.readInt();
                int proximaColonia = entrada.readInt();
                int proximaMissao = entrada.readInt();
                int proximaDescoberta = entrada.readInt();

                if (proximoUtilizador < 1 || proximaColonia < 1 ||
                    proximaMissao < 1 || proximaDescoberta < 1) {
                    throw new IOException("Os contadores de IDs do ficheiro são inválidos.");
                }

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
