package br.edu.ifpa.saudecerta.auditoria.config;

import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SyncTaskExecutor;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * Auditoria ASSINCRONA (ADR 0013): a trilha e gravada em uma thread propria,
 * fora do caminho da requisicao.
 *
 * A propriedade saudecerta.auditoria.assincrona (padrao: true) permite voltar
 * ao modo sincrono. Os testes de integracao usam o modo sincrono para conferir
 * a trilha logo depois da operacao (src/test/resources/config/application.properties).
 */
@Configuration
@EnableAsync(proxyTargetClass = true)
public class AuditoriaAssincronaConfig {

    public static final String EXECUTOR = "auditoriaExecutor";

    @Bean(name = EXECUTOR)
    public Executor auditoriaExecutor(@Value("${saudecerta.auditoria.assincrona:true}") boolean assincrona) {
        if (!assincrona) {
            return new SyncTaskExecutor();
        }
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("auditoria-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        return executor;
    }
}
