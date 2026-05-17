package estruturas;

import modelo.Filme;

public class NoAVL {
    int chave;
    Filme filme;
    int alturaNo;
    NoAVL esq;
    NoAVL dir;
    long ultimoAcesso;

    public NoAVL(int chave, Filme filme) {
        this.chave = chave;
        this.filme = filme;
        this.alturaNo = 0;
        this.ultimoAcesso = System.currentTimeMillis();
    }

    public int getChave() { return chave; }
    public Filme getFilme() { return filme; }
    public NoAVL getEsq() { return esq; }
    public long getUltimoAcesso() {return ultimoAcesso; }
	public NoAVL getDir() { return dir; }
}