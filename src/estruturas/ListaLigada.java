package estruturas;

import modelo.Filme;

public class ListaLigada {
	private NoLista cabeca;
	
	public ListaLigada() {
		this.cabeca = null;
	}
	
	public NoLista getCabeca() {
		return cabeca;
	}
	
	public NoLista inserir(Filme filme) {
        NoLista novoNo = new NoLista(filme);
        novoNo.setProximo(cabeca);
        cabeca = novoNo;
        return novoNo;
    }
	
	public Filme buscarSequencial(int id, int[] comparacoes) {
        NoLista atual = cabeca;
        
        while (atual != null) {
            comparacoes[0]++;
            if (atual.getFilme().getId() == id) {
                return atual.getFilme();
            }
            atual = atual.getProximo();
        }
        
        return null;
    }
	
}
