package dev.stockmanagement.stock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.context.ConfigurableApplicationContext;

@RestController
@RequestMapping("/admin")
public class ShutdownController {

    @Autowired
    private ConfigurableApplicationContext context;

    @PostMapping("/shutdown")
    public String shutdown() {
        // Adiciona um Shutdown Hook para garantir que o MongoDB embutido e outros recursos sejam limpos
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                // Espera um tempo para garantir que o contexto seja fechado
                Thread.sleep(1000); // Aguarda 2 segundos
                // Limpeza do MongoDB embutido deve ser feita aqui ou na classe de configuração
                EmbeddedMongoConfig embeddedMongoConfig = context.getBean(EmbeddedMongoConfig.class);
                embeddedMongoConfig.cleanUp();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));

        // Encerra a aplicação Spring Boot
        SpringApplication.exit(context, () -> 0);

        return "Server is shutting down...";
    }
}
