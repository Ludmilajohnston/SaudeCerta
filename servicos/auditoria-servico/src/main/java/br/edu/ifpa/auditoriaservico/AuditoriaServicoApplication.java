package br.edu.ifpa.auditoriaservico;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Servico de Auditoria (PF-1): processo e banco proprios, extraido do monolito SaudeCerta.
 * O monolito envia os eventos por REST (POST /eventos) e consulta a trilha (GET /eventos).
 */
@SpringBootApplication
public class AuditoriaServicoApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuditoriaServicoApplication.class, args);
    }
}
