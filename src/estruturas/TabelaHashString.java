package estruturas;

public class TabelaHashString {
    private EntradaHashString[] tabela;
    private int capacidade;

    public TabelaHashString(int capacidade) {
        this.capacidade = capacidade;
        this.tabela = new EntradaHashString[capacidade];
    }

    private int calcularHash(String chave) {
        return Math.abs(chave.toLowerCase().hashCode()) % capacidade;
    }

    public void inserir(String chaveNome, int idFilme) {
        int indice = calcularHash(chaveNome);
        EntradaHashString novaEntrada = new EntradaHashString(chaveNome.toLowerCase(), idFilme);
        novaEntrada.setProximo(tabela[indice]);
        tabela[indice] = novaEntrada;
    }

    public int descobrirIdPorNome(String chaveNome, int[] comparacoes) {
        int indice = calcularHash(chaveNome);
        EntradaHashString atual = tabela[indice];
        String termoBusca = chaveNome.toLowerCase();

        while (atual != null) {
            comparacoes[0]++;
            if (atual.getChaveNome().equals(termoBusca)) {
                return atual.getIdFilme();
            }
            atual = atual.getProximo();
        }
        return -1; 
    }
}