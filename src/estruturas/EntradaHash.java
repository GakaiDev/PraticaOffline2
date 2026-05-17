package estruturas;

public class EntradaHash {

	private int chaveId;
	private NoLista referenciaLista;
	private EntradaHash proximo;
	
	
	public EntradaHash(int chaveId, NoLista referenciaLista) {
		this.chaveId = chaveId;
		this.referenciaLista = referenciaLista;
		this.proximo = null;
	}
	
	public int getChaveId() {
		return chaveId;
	}
	
	public void setChaveId(int chaveId) {
		this.chaveId = chaveId;
	}
	
	public NoLista getReferenciaLista() {
		return referenciaLista;
	}
	
	public void setReferenciaLista(NoLista referenciaLista) {
		this.referenciaLista = referenciaLista;
	}
	
	public EntradaHash getProximo() {
		return proximo;
	}
	
	public void setProximo(EntradaHash proximo) {
		this.proximo = proximo;
	} 
	
}
