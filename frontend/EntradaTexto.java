package frontend;

import java.util.Scanner;
public class EntradaTexto {
    private Scanner teclado = new Scanner(System.in);
    public String lerTexto(String mensagem) {
        System.out.print(mensagem);
        if (!teclado.hasNextLine()) return "";
        return teclado.nextLine();
    }
    public String lerOpcao() {
        System.out.print("Opção: ");
        if (!teclado.hasNextLine()) return "0";
        return teclado.nextLine();
    }
    
    public int lerId(String mensagem) {
        try {
            int id = Integer.parseInt(lerTexto(mensagem));
            if (id > 0) return id;
        } catch (NumberFormatException e) {
            System.out.println("Introduza um ID numérico positivo.");
            return -1;
        }
        System.out.println("O ID deve ser positivo.");
        return -1;
    }

    public void resultado(boolean valor) {
        if (valor) System.out.println("Operação realizada.");
        else System.out.println("Operação recusada. Verifique os dados, permissões e associações existentes.");
    }
}
