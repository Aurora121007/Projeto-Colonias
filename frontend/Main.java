package frontend;

import backend.PersistenciaFicheiro;
import backend.Sistema;
import java.io.File;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        String caminho = "dados.dat";
        if (args.length > 0) {
            caminho = args[0];
        }

        Sistema sistema;
        // Tenta carregar o estado do sistema a partir do ficheiro especificado, tratando exceções e informando o utilizador sobre problemas de leitura ou formato.
        try {
            boolean ficheiroExiste = new File(caminho).exists();  
            boolean copiaExiste = new File(caminho + ".bak").exists(); // Verifica se o ficheiro principal ou a cópia de segurança existem antes de tentar carregar os dados.
            sistema = PersistenciaFicheiro.carregar(caminho);
            if (ficheiroExiste) {
                System.out.println("Dados carregados.");
            } else if (copiaExiste) {
                System.out.println("Ficheiro principal ausente. Dados recuperados da cópia de segurança.");
            } else {
                System.out.println("Primeira execução: ainda não existem dados guardados.");
            }
        } catch (ClassNotFoundException e) {
            System.out.println("Não foi possível carregar: faltam classes necessárias à leitura dos dados.");
            System.out.println("Detalhe: " + e.getMessage());
            return;
        } catch (IOException e) {
            System.out.println("Não foi possível carregar os dados: " + e.getMessage());
            System.out.println("O programa não vai substituir o ficheiro existente.");
            return;
        } catch (SecurityException e) {
            System.out.println("Sem permissão para ler o ficheiro: " + e.getMessage());
            return;
        }

        MenuAutenticacao menu = new MenuAutenticacao(sistema);
        boolean terminar = false;
        while (!terminar) {
            menu.iniciar();
            terminar = menu.guardarAntesDeSair(caminho);
        }
        System.out.println("Programa terminado.");
    }
}
