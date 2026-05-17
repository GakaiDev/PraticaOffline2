package sistema;

import estruturas.ListaLigada;
import estruturas.NoLista;
import estruturas.TabelaHash;
import estruturas.TabelaHashString;
import modelo.Filme;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Servidor {
    private ListaLigada armazenamentoFisico;
    private TabelaHash indexacao;
    private TabelaHashString indexacaoPorNome;

    public Servidor(String caminhoArquivo) {
        this.armazenamentoFisico = new ListaLigada();
        this.indexacao = new TabelaHash(509);
        this.indexacaoPorNome = new TabelaHashString(1021); 
        inicializarCatalogoMestre(caminhoArquivo);
    }

    private void inicializarCatalogoMestre(String caminhoArquivo) {
        int contador = 0;
        
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha = br.readLine(); // Pula a linha de cabeçalho (id;nome;sinopse;ano)
            
            while ((linha = br.readLine()) != null) {
                String[] dados = linha.split(";");
                
                if (dados.length >= 4) {
                    int id = Integer.parseInt(dados[0].trim());
                    String nome = dados[1].trim();
                    String sinopse = dados[2].trim();
                    int ano = Integer.parseInt(dados[3].trim());
                    
                    Filme filme = new Filme(id, nome, sinopse, ano);
                    
                    // Armazenamento físico em Lista Ligada
                    NoLista referenciaFisica = armazenamentoFisico.inserir(filme);
                    
                    // Indexação lógica em Tabela Hash apontando para o nó da lista
                    indexacao.inserir(id, referenciaFisica);
                    indexacaoPorNome.inserir(nome, id);
                    contador++;
                }
            }
            System.out.println("[Servidor] Catálogo mestre inicializado. Registros carregados: " + contador);
            
        } catch (IOException e) {
            System.err.println("[Servidor] Erro ao ler o arquivo de dados: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("[Servidor] Erro de conversão numérica nos dados do CSV: " + e.getMessage());
        }
    }

    public Filme buscarComIndexacao(int id, int[] comparacoes) {
        return indexacao.buscarIndexado(id, comparacoes);
    }

    public Filme buscarSemIndexacao(int id, int[] comparacoes) {
        return armazenamentoFisico.buscarSequencial(id, comparacoes);
    }

    public int descobrirIdPorNome(String nomeExato, int[] comparacoes) {
        return indexacaoPorNome.descobrirIdPorNome(nomeExato, comparacoes);
    }
}