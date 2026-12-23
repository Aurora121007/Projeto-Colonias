package frontend;

import java.util.Scanner;

// Classe auxiliar para ler texto e opções do utilizador a partir da consola.
public class EntradaTexto {
    private Scanner teclado = new Scanner(System.in); // Scanner para ler a entrada do utilizador.
    
    // Lê uma linha de texto do utilizador, mostrando uma mensagem antes da leitura.
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        if (!teclado.hasNextLine()) return "";  // Se não houver mais linhas, retorna uma string vazia.
        return teclado.nextLine();  // Retorna a linha lida do utilizador.
    }
    // Lê uma opção do utilizador, mostrando uma mensagem antes da leitura.
    public String lerOpcao() {
        System.out.print("Opção: ");
        if (!teclado.hasNextLine()) return "0";  // Se não houver mais linhas, retorna "0".
        return teclado.nextLine();
    }

    // Lê um ID numérico positivo do utilizador, mostrando uma mensagem antes da leitura. Retorna -1 se a entrada for inválida.
    public int lerId(String mensagem) {
        
        // Tenta converter a entrada do utilizador para um número inteiro. Se a conversão falhar ou o número for negativo, retorna -1.
        try {
            int id = Integer.parseInt(lerTexto(mensagem));  // Lê o texto do utilizador e tenta convertê-lo para um inteiro.
            if (id > 0) return id;
        } catch (NumberFormatException e) {  // Se a conversão falhar, informa o utilizador que o ID deve ser numérico e positivo.
            System.out.println("Introduza um ID numérico positivo.");
            return -1;
        }
        System.out.println("O ID deve ser positivo.");
        return -1;
    }

    // Mostra o resultado de uma operação ao utilizador, indicando se foi bem-sucedida ou não.
    public void resultado(boolean valor) {
        if (valor) System.out.println("Operação realizada.");
        else System.out.println("Operação recusada. Verifique os dados, permissões e associações existentes.");
    }
}
