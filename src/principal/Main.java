package principal;

import sistema.Cliente;
import sistema.Servidor;
import java.util.Scanner;

public class Main {
    private static final int ITENS_POR_PAGINA = 10;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        // INICIALIZAÇÃO DO SISTEMA
        System.out.println("Iniciando o Sistema de Streaming SGBD...");
        Servidor servidor = new Servidor("filmes.csv");
        Cliente cliente = new Cliente(servidor);
        cliente.preencherCacheInicial();

        int paginaAtual = 1;
        String comando = "";

        // LOOP DA INTERFACE GRÁFICA
        while (!comando.equals("S")) {
            limparTerminal();

            String[] dadosCache = cliente.obterDadosPaginadosDoCache();
            
            int totalItens = 0;
            for (String linha : dadosCache) {
                if (linha != null) totalItens++;
                else break;
            }

            int totalPaginas = (int) Math.ceil((double) totalItens / ITENS_POR_PAGINA);
            if (totalPaginas == 0) totalPaginas = 1;
            if (paginaAtual > totalPaginas) paginaAtual = totalPaginas;

            // RENDERIZAÇÃO DO DASHBOARD
            System.out.println("======================================================");
            System.out.println("=== SISTEMA DE STREAMING - CACHE LOCAL (AVL LRU) ===");
            System.out.println("============= PESQUISAS RECENTES =================");
            System.out.println("======================================================");

            int inicio = (paginaAtual - 1) * ITENS_POR_PAGINA;
            int fim = Math.min(inicio + ITENS_POR_PAGINA, totalItens);

            for (int i = inicio; i < fim; i++) {
                System.out.println(dadosCache[i]);
            }

            System.out.println("------------------------------------------------------");
            System.out.printf("   Página %d de %d\n", paginaAtual, totalPaginas);
            System.out.println("======================================================");
            System.out.println("[N] Próxima Página  |  [A] Página Anterior");
            System.out.println("[I] Buscar por ID   |  [M] Buscar por Nome Exato");
            System.out.println("[T] Teste 20 Cons.  |  [S] Sair");
            System.out.print("Comando: ");

            comando = scanner.nextLine().trim().toUpperCase();

            // RETORNO DO USUARIO
            if (comando.equals("N")) {
                if (paginaAtual < totalPaginas) paginaAtual++;
            } else if (comando.equals("A")) {
                if (paginaAtual > 1) paginaAtual--;
            } else if (comando.equals("I")) {
                executarBuscaPorId(cliente, scanner);
            } else if (comando.equals("M")) {
                executarBuscaPorNome(cliente, scanner);
            } else if (comando.equals("T")) {
                executarBateriaDeTestes(cliente);
                System.out.println("\nPressione ENTER para retornar ao catálogo...");
                scanner.nextLine();
            }
        }
        
        System.out.println("Sistema encerrado com sucesso.");
        scanner.close();
    }

    private static void executarBuscaPorId(Cliente cliente, Scanner scanner) {
        System.out.print("\nDigite o ID do Filme: ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Usar Indexação O(1) na rede? (1 = SIM, 2 = NÃO [O(n)]): ");
            int mec = Integer.parseInt(scanner.nextLine().trim());
            boolean usarHash = (mec == 1);
            
            System.out.println("\n================ LOGS DE EXECUÇÃO ================");
            cliente.requisitarFilme(id, usarHash);
            System.out.println("==================================================");
    
        } catch (NumberFormatException e) {
            System.out.println("Erro: Entrada inválida. Digite apenas números.");
        }
        System.out.println("\nPressione ENTER para retornar...");
        scanner.nextLine();
    }

    private static void executarBuscaPorNome(Cliente cliente, Scanner scanner) {
        System.out.print("\nDigite o termo de busca (nome exato do filme): ");
        String termo = scanner.nextLine().trim();
        
        System.out.print("Após a tradução textual, usar Indexação O(1) na busca física? (1 = SIM, 2 = NÃO [O(n)]): ");
        try {
            int mec = Integer.parseInt(scanner.nextLine().trim());
            boolean usarHash = (mec == 1);

            System.out.println("\n================ LOGS DE EXECUÇÃO ================");
            cliente.requisitarFilmePorNome(termo, usarHash);
            System.out.println("==================================================");
        } catch (NumberFormatException e) {
            System.out.println("Erro: Opção inválida. Digite apenas 1 ou 2.");
        }
        System.out.println("\nPressione ENTER para retornar...");
        scanner.nextLine();
    }

    private static void limparTerminal() {
        try {
            String os = System.getProperty("os.name");
            if (os.contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[H\033[2J");
                System.out.flush();
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) System.out.println();
        }
    }

    private static void executarBateriaDeTestes(Cliente cliente) {
        System.out.println("\n==========================================================");
        System.out.println("=== INICIANDO BATERIA OBRIGATÓRIA DE 20 CONSULTAS ===");
        System.out.println("==========================================================");

        System.out.println("\n--- 1. DUAS CONSULTAS INVÁLIDAS ---");
        cliente.requisitarFilme(-5, true);
        cliente.requisitarFilme(9999, false);

        System.out.println("\n--- 2. SEIS CONSULTAS NO CACHE (HITS NA AVL) ---");
        int[] idsCache = {5, 12, 22, 34, 45, 50};
        for (int id : idsCache) cliente.requisitarFilme(id, true);

        System.out.println("\n--- 3. SEIS CONSULTAS SEM INDEXAÇÃO (LISTA LIGADA O(n)) ---");
        int[] idsLista = {120, 280, 430, 560, 710, 890};
        for (int id : idsLista) cliente.requisitarFilme(id, false);

        System.out.println("\n--- 4. SEIS CONSULTAS COM INDEXAÇÃO (TABELA HASH O(1)) ---");
        int[] idsHash = {150, 320, 490, 620, 780, 950};
        for (int id : idsHash) cliente.requisitarFilme(id, true);

        System.out.println("\n==========================================================");
        System.out.println("=== ANÁLISE DOS RESULTADOS OBTIDOS ===");
        System.out.println("==========================================================");
        System.out.println("1. Árvore AVL (Cache): Hit local com tempo logarítmico O(log n). Sem acesso de rede.");
        System.out.println("2. Tabela Hash (Índice Sec/Prim): Tradução e acesso direto O(1). Mínimo de comparações.");
        System.out.println("3. Lista Ligada (Armazenamento): Custo linear O(n). Alta latência computacional comprovada.");
    }
}