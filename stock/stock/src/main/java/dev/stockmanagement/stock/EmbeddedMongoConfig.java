package dev.stockmanagement.stock;

import com.mongodb.client.MongoClients;
import de.flapdoodle.embed.mongo.MongodExecutable;
import de.flapdoodle.embed.mongo.MongodStarter;
import de.flapdoodle.embed.mongo.config.IMongodConfig;
import de.flapdoodle.embed.mongo.config.MongodConfigBuilder;
import de.flapdoodle.embed.mongo.config.Storage;
import de.flapdoodle.embed.mongo.distribution.Version;
import de.flapdoodle.embed.process.runtime.Network;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.SimpleMongoClientDatabaseFactory;

import javax.annotation.PreDestroy;
import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

@Configuration
public class EmbeddedMongoConfig {

    private MongodExecutable mongodExecutable;
    private final int port = 27017;
    private final String ip = "localhost";

    @Bean
    @ConditionalOnMissingBean
    public MongoTemplate mongoTemplate() throws IOException {
        if (!isMongoRunning()) {
            startEmbeddedMongo();
        }

        return new MongoTemplate(new SimpleMongoClientDatabaseFactory(
                MongoClients.create(String.format("mongodb://%s:%d", ip, port)), "stock-api-db"));
    }

    @PostConstruct
    public void init() throws IOException {
        startEmbeddedMongo();
    }

    private boolean isMongoRunning() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ip, port), 2000);
            return true; // MongoDB is running
        } catch (IOException e) {
            return false; // MongoDB is not running
        }
    }

    private void startEmbeddedMongo() throws IOException {
        MongodStarter starter = MongodStarter.getDefaultInstance();
        String dataDir = "BD/"; // Defina o caminho para um diretório de dados persistente

        // Obtém o caminho absoluto da pasta BD
        File dataDirFile = new File(dataDir);
        String absolutePath = dataDirFile.getAbsolutePath();
        System.out.println("MongoDB data directory: " + absolutePath);

        IMongodConfig mongodConfig = new MongodConfigBuilder()
                .version(Version.Main.PRODUCTION)
                .net(new de.flapdoodle.embed.mongo.config.Net(ip, port, Network.localhostIsIPv6()))
                .replication(new Storage(dataDir, null, 0))
                .build();

        mongodExecutable = starter.prepare(mongodConfig);
        mongodExecutable.start();
    }

    @PreDestroy
    public void cleanUp() {
        if (mongodExecutable != null) {
            mongodExecutable.stop();
        }
    }
}
