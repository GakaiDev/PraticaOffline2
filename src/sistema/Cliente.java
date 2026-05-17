package sistema;

import estruturas.ArvoreAVL;
import modelo.Filme;

public class Cliente {
    private ArvoreAVL cache;
    private Servidor servidor;

    public Cliente(Servidor servidor) {
        this.cache = new ArvoreAVL();
        this.servidor = servidor;
    }

    public void preencherCacheInicial() {
        System.out.println("[Cliente] Inicializando cache local com as primeiras 50 consultas...");
        int[] comparacoesOcultas = {0}; 
        
        for (int i = 1; i <= 50; i++) {
            Filme f = servidor.buscarComIndexacao(i, comparacoesOcultas);
            if (f != null) {
                cache.inserir(f.getId(), f);
            }
        }
        System.out.println("[Cliente] Cache preenchido com sucesso (Limite: 50 registros).");
    }
    
    public String[] obterDadosPaginadosDoCache() {
        return cache.obterLinhasCacheOrdenadas();
    }

    public void requisitarFilme(int id, boolean usarIndexacao) {
        System.out.println("\n----------------------------------------------------------");
        System.out.println(">>> DETALHES DA REQUISIÇÃO: FILME ID " + id);
        System.out.println("----------------------------------------------------------");

        int[] comparacoesAVL = {0};
        Filme filmeEncontrado = cache.buscarCache(id, comparacoesAVL);

        if (filmeEncontrado != null) {
            System.out.println(" [CACHE] Status: HIT (Encontrado na Árvore AVL)");
            System.out.println(" [CACHE] Custo da Busca: " + comparacoesAVL[0] + " comparação(ões)");
        } else {
            System.out.println(" [CACHE] Status: MISS (Ausente. Acessando Servidor...)");
            
            int[] comparacoesServidor = {0};
            if(usarIndexacao) {
                System.out.println(" [REDE]  Estratégia: Tabela Hash O(1)");
                filmeEncontrado = servidor.buscarComIndexacao(id, comparacoesServidor);
            } else {
                System.out.println(" [REDE]  Estratégia: Varredura Linear O(n)");
                filmeEncontrado = servidor.buscarSemIndexacao(id, comparacoesServidor);
            }
            
            System.out.println(" [REDE]  Custo da Busca: " + comparacoesServidor[0] + " comparação(ões)");
            
            if (filmeEncontrado != null) {
                cache.inserir(id, filmeEncontrado); 
            }
        }

        System.out.println("----------------------------------------------------------");
        if (filmeEncontrado != null) {
            System.out.println(" [RESULTADO] SUCESSO: " + filmeEncontrado.getNome() + " (" + filmeEncontrado.getAno() + ")");
            System.out.println(" [SINOPSE]   " + filmeEncontrado.getSinopse());
        } else {
            System.out.println(" [RESULTADO] FALHA: Filme não cadastrado no banco.");
        }
        System.out.println("----------------------------------------------------------");
    }

    public void requisitarFilmePorNome(String termo, boolean usarIndexacaoO1) {
        System.out.println("\n----------------------------------------------------------");
        System.out.println(">>> TRADUÇÃO DE ROTA: BUSCANDO ID PARA '" + termo + "'");
        System.out.println("----------------------------------------------------------");
        
        int[] comparacoesTraducao = {0};
        int idDescoberto = servidor.descobrirIdPorNome(termo, comparacoesTraducao);
        
        if (idDescoberto != -1) {
            System.out.println(" [TRADUTOR] Sucesso: O filme '" + termo + "' corresponde ao ID " + idDescoberto);
            System.out.println(" [TRADUTOR] Custo da tradução O(1): " + comparacoesTraducao[0] + " comparação(ões)");
            System.out.println("----------------------------------------------------------");
            
            // verifica a avl com esse id
            this.requisitarFilme(idDescoberto, usarIndexacaoO1);
            
        } else {
            System.out.println(" [TRADUTOR] Falha: O termo '" + termo + "' não consta no índice de nomes do Servidor.");
            System.out.println("----------------------------------------------------------");
        }
    }
}