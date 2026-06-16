package br.pucpr.taskflow.task.infrastructure.config;

import com.azure.messaging.servicebus.ServiceBusClientBuilder;
import com.azure.messaging.servicebus.ServiceBusSenderClient;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.util.Objects;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

/**
 * Configura o produtor de eventos do Azure Service Bus.
 *
 * <p>Na inicialização da aplicação, cria um cliente emissor para o tópico configurado.
 * O mesmo cliente é reutilizado pelo adaptador de publicação de eventos e fechado no
 * encerramento da aplicação.</p>
 */
@ApplicationScoped
public class ServiceBusConfig {

    private static final Logger LOG = Logger.getLogger(ServiceBusConfig.class);

    private final ServiceBusClientBuilder clientBuilder;
    private final String topic;

    private ServiceBusSenderClient sender;

    @Inject
    public ServiceBusConfig(ServiceBusClientBuilder clientBuilder,
                            @ConfigProperty(name = "servicebus.topic") String topic) {
        this.clientBuilder = Objects.requireNonNull(clientBuilder, "clientBuilder must not be null");
        this.topic = requireText(topic, "topic");
    }

    void onStart(@Observes StartupEvent event) {
        sender = clientBuilder
                .sender()
                .topicName(topic)
                .buildClient();

        LOG.infof("Service Bus producer started: topic=%s", topic);
    }

    void onStop(@Observes ShutdownEvent event) {
        if (sender != null) {
            sender.close();
            LOG.info("Service Bus producer stopped");
        }
    }

    /**
     * Devolve o cliente emissor configurado para o tópico de eventos de tarefas.
     */
    public ServiceBusSenderClient sender() {
        if (sender == null) {
            throw new IllegalStateException("Service Bus sender is not initialized.");
        }
        return sender;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}