package br.edu.ifpa.saudecerta.auditoria.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/** ADR 0013: a auditoria roda fora da thread da requisicao (e pode voltar ao modo sincrono). */
class AuditoriaAssincronaConfigTest {

    private final AuditoriaAssincronaConfig config = new AuditoriaAssincronaConfig();

    @Test
    @DisplayName("modo assincrono grava em outra thread")
    void assincronoRodaEmOutraThread() throws Exception {
        Executor executor = config.auditoriaExecutor(true);
        CompletableFuture<String> thread = new CompletableFuture<>();

        executor.execute(() -> thread.complete(Thread.currentThread().getName()));

        assertThat(thread.get(5, TimeUnit.SECONDS))
                .startsWith("auditoria-")
                .isNotEqualTo(Thread.currentThread().getName());
        ((ThreadPoolTaskExecutor) executor).shutdown();
    }

    @Test
    @DisplayName("modo sincrono grava na propria thread")
    void sincronoRodaNaMesmaThread() {
        Executor executor = config.auditoriaExecutor(false);
        String[] thread = new String[1];

        executor.execute(() -> thread[0] = Thread.currentThread().getName());

        assertThat(thread[0]).isEqualTo(Thread.currentThread().getName());
    }
}
