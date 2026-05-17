package estruturas;

public class EntradaHashString {
    private String chaveNome;
    private int idFilme;
    private EntradaHashString proximo;

    public EntradaHashString(String chaveNome, int idFilme) {
        this.chaveNome = chaveNome;
        this.idFilme = idFilme;
        this.proximo = null;
    }

    public String getChaveNome() { return chaveNome; }
    public int getIdFilme() { return idFilme; }
    public EntradaHashString getProximo() { return proximo; }
    public void setProximo(EntradaHashString proximo) { this.proximo = proximo; }
}