package br.edu.ifpa.exemplos.cpf;

import br.edu.ifpa.componentes.cpf.Cpf;

/**
 * Segundo projeto que reutiliza o componente validador-cpf (PF-3).
 * Uso: mvn -q exec:java -Dexec.args="158.813.998-03 11111111111"
 */
public final class VerificadorCpf {

    private VerificadorCpf() {
    }

    public static String verificar(String cpf) {
        return Cpf.valido(cpf)
                ? Cpf.formatar(cpf) + " -> valido"
                : cpf + " -> invalido";
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Informe um ou mais CPFs. Ex.: 158.813.998-03");
            return;
        }
        for (String cpf : args) {
            System.out.println(verificar(cpf));
        }
    }
}
