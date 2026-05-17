package estruturas;

import modelo.Filme;

public class TabelaHash {
	private EntradaHash[] tabela;
	private int capacidade;
	
	public TabelaHash(int capacidade) {
		this.capacidade = capacidade;
		this.tabela = new EntradaHash[capacidade];	
	}
	
	private int calcularHash(int chave) {
		return Math.abs(chave) % capacidade;	//metodo de divisao
	}
	
	public void inserir(int chaveId, NoLista referencia) {
        int indice = calcularHash(chaveId);
        EntradaHash novaEntrada = new EntradaHash(chaveId, referencia);
        
        novaEntrada.setProximo(tabela[indice]);
        
        tabela[indice] = novaEntrada;
    }
	
	public Filme buscarIndexado(int chaveId, int[] comparacoes) {
		int indice = calcularHash(chaveId);
		EntradaHash atual = tabela[indice];
		
		while (atual != null) {
			comparacoes[0]++;
			if (atual.getChaveId() == chaveId) {
				return atual.getReferenciaLista().getFilme();
			}
			
			atual = atual.getProximo();
		}
		
		return null; // nao encontrado
		
	}
	
	
}
