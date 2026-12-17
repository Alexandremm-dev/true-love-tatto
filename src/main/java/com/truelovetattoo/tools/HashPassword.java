package com.truelovetattoo.tools;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilitário de linha de comando para gerar o hash BCrypt da senha do painel.
 *
 * Uso:
 *   mvn -q exec:java -Dexec.mainClass=com.truelovetattoo.tools.HashPassword \
 *       -Dexec.args="SuaSenhaForte"
 *
 * Cole o resultado em ADMIN_PASSWORD_HASH. Assim a senha em texto puro
 * não fica nem no código nem nas variáveis de ambiente.
 */
public final class HashPassword {

    private HashPassword() { }

    public static void main(String[] args) {
        if (args.length == 0 || args[0].length() < 10) {
            System.err.println("Informe uma senha com pelo menos 10 caracteres.");
            System.exit(1);
        }
        System.out.println("ADMIN_PASSWORD_HASH=" + new BCryptPasswordEncoder().encode(args[0]));
    }
}
