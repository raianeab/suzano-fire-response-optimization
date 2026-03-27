package routing.server;

import com.sun.net.httpserver.HttpServer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/**
 * Servidor HTTP leve para expor a API REST de alocação.
 * Usa o HttpServer nativo do Java (sem frameworks externos).
 */
public class ApiServer {

    private static final Logger LOG = Logger.getLogger(ApiServer.class.getName());
    private static final int DEFAULT_PORT = 8080;

    private final HttpServer server;
    private final ExecutorService executor;

    /**
     * Cria o servidor HTTP na porta especificada e registra o endpoint de alocação.
     *
     * @param port porta TCP em que o servidor irá escutar
     * @throws IOException se não for possível abrir o socket na porta informada
     */
    public ApiServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/alocacao", new AlocacaoHandler());
        // Usar daemon threads para que o JVM possa encerrar normalmente ao receber SIGTERM
        executor = Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r);
            t.setDaemon(true);
            return t;
        });
        server.setExecutor(executor);
    }

    /**
     * Inicia o servidor HTTP e começa a aceitar requisições.
     */
    public void start() {
        server.start();
        LOG.info("API Server iniciado na porta " + server.getAddress().getPort());
        System.out.println("API Server rodando em http://localhost:" + server.getAddress().getPort());
        System.out.println("Endpoint: GET/POST http://localhost:" + server.getAddress().getPort() + "/api/alocacao");
    }

    /**
     * Para o servidor HTTP graciosamente, aguardando até 2 segundos
     * para as requisições em andamento serem concluídas.
     */
    public void stop() {
        server.stop(2);
        executor.shutdownNow();
        LOG.info("API Server parado.");
    }

    /**
     * Carrega variáveis de ambiente a partir de um arquivo {@code .env} localizado
     * em caminhos candidatos relativos ao diretório atual. Variáveis já definidas
     * no ambiente do sistema não são sobrescritas.
     */
    static void carregarEnv() {
        String[] candidatos = { ".env", "../.env", "apps/.env", "../apps/.env" };
        for (String caminho : candidatos) {
            File f = new File(caminho);
            if (!f.exists()) continue;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String linha;
                while ((linha = br.readLine()) != null) {
                    linha = linha.trim();
                    if (linha.isEmpty() || linha.startsWith("#")) continue;
                    int eq = linha.indexOf('=');
                    if (eq < 1) continue;
                    String chave = linha.substring(0, eq).trim();
                    String valor = linha.substring(eq + 1).trim();
                    if (System.getenv(chave) == null)
                        System.setProperty(chave, valor);
                }
                System.out.println(".env carregado de: " + f.getAbsolutePath());
            } catch (IOException e) {
                System.err.println("Aviso: não foi possível ler " + caminho);
            }
            break;
        }
    }

    /**
     * Ponto de entrada da aplicação. Carrega o arquivo {@code .env}, instancia
     * e inicia o servidor, registrando um shutdown hook para encerramento limpo.
     *
     * @param args argumentos opcionais: {@code args[0]} define a porta (padrão: 8080)
     */
    public static void main(String[] args) {
        carregarEnv();
        try {
            int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
            ApiServer api = new ApiServer(port);
            api.start();
            Runtime.getRuntime().addShutdownHook(new Thread(api::stop));
        } catch (IOException e) {
            System.err.println("Erro ao iniciar API Server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
