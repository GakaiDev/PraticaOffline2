package estruturas;

import modelo.Filme;

public class ArvoreAVL {
    private NoAVL raiz;
    private int tamanhoAtual;
    private final int LIMITE_CACHE = 50;

    public ArvoreAVL() {
        this.raiz = null;
        this.tamanhoAtual = 0;
    }

    public NoAVL getRaiz() { return raiz; }


    public Filme buscarCache(int chave, int[] comparacoes) {            
        NoAVL resultado = buscarRecursivo(getRaiz(), chave, comparacoes);
        if (resultado != null) {
            resultado.ultimoAcesso = System.currentTimeMillis();    //guarda pra ordenar por tempo de acesso
            return resultado.filme;
        }
        return null;
    }

    private NoAVL buscarRecursivo(NoAVL arv, int chave, int[] comparacoes) {
        if (arv == null) return null;
        
        comparacoes[0]++; // contagem de comparacoes de cache
        
        if (arv.getChave() > chave)
            return buscarRecursivo(arv.getEsq(), chave, comparacoes);
        else if (arv.getChave() < chave)
            return buscarRecursivo(arv.getDir(), chave, comparacoes);
        else
            return arv; // Hit
    }

    private NoAVL buscarInterno(NoAVL arv, int chave) {
        if (arv == null) return null;
        if (arv.getChave() > chave) return buscarInterno(arv.getEsq(), chave);
        if (arv.getChave() < chave) return buscarInterno(arv.getDir(), chave);
        return arv;
    }


    public void inserir(int chave, Filme filme) {
        if (tamanhoAtual >= LIMITE_CACHE && buscarInterno(getRaiz(), chave) == null) { // verifica se o limite de cache foi alcançado
            executarEviction();
        }
        this.raiz = this.inserirRecursivo(getRaiz(), chave, filme);
    }

    private NoAVL inserirRecursivo(NoAVL arv, int chave, Filme filme) {
        if (arv == null) {
            tamanhoAtual++;
            return new NoAVL(chave, filme);
        } else if (chave < arv.getChave()) {
            arv.esq = this.inserirRecursivo(arv.getEsq(), chave, filme);
        } else if (chave > arv.getChave()) {
            arv.dir = this.inserirRecursivo(arv.getDir(), chave, filme);
        } else {
            return arv; // chave já existe
        }

        arv = verificarBalanceamento(arv);
        return arv;
    }

    private void executarEviction() {       // sistema de ativacao de LRU
        NoAVL noMaisAntigo = encontrarMaisAntigo(getRaiz(), null);
        if (noMaisAntigo != null) {
            System.out.println("\n [ALERTA LRU] Capacidade máxima atingida (50/50).");
            System.out.println(" [ALERTA LRU] Removendo o acesso mais antigo: ID " + noMaisAntigo.getChave());
            remover(noMaisAntigo.getChave());
        }
    }

    private NoAVL encontrarMaisAntigo(NoAVL atual, NoAVL maisAntigoAteAgora) {
        if (atual == null) return maisAntigoAteAgora;
        
        if (maisAntigoAteAgora == null || atual.ultimoAcesso < maisAntigoAteAgora.ultimoAcesso) {
            maisAntigoAteAgora = atual;
        }
        
        maisAntigoAteAgora = encontrarMaisAntigo(atual.getEsq(), maisAntigoAteAgora);
        maisAntigoAteAgora = encontrarMaisAntigo(atual.getDir(), maisAntigoAteAgora);
        
        return maisAntigoAteAgora;
    }


    public void remover(int chave) {
        raiz = removerRecursivo(this.getRaiz(), chave);
    }

    private NoAVL removerRecursivo(NoAVL arv, int chave) {
        if (arv == null) return arv;

        if (chave < arv.chave)
            arv.esq = removerRecursivo(arv.esq, chave);
        else if (chave > arv.chave)
            arv.dir = removerRecursivo(arv.dir, chave);
        else {
            if (arv.esq == null && arv.dir == null) {
                arv = null;
                tamanhoAtual--;
            } else if (arv.esq == null) {
                NoAVL temp = arv;
                arv = temp.dir;
                tamanhoAtual--;
            } else if (arv.dir == null) {
                NoAVL temp = arv;
                arv = temp.esq;
                tamanhoAtual--;
            } else {
                NoAVL temp = noMenorChave(arv.dir);
                arv.chave = temp.chave;
                arv.filme = temp.filme;
                arv.ultimoAcesso = temp.ultimoAcesso;
                temp.chave = chave;
                arv.dir = removerRecursivo(arv.dir, temp.chave);
            }
        }
        
        if (arv == null) return arv;
        arv = verificarBalanceamento(arv);
        return arv;
    }

    private NoAVL noMenorChave(NoAVL no) {
        NoAVL temp = no;
        while (temp.esq != null) temp = temp.esq;
        return temp;
    }


    public int maior(int a, int b) { return (a > b) ? a : b; }

    public int altura(NoAVL arv) {
        if (arv == null) return -1;
        return arv.alturaNo;
    }

    public int obterFB(NoAVL arv) {
        if (arv == null) return 0;
        return this.altura(arv.getEsq()) - this.altura(arv.getDir());
    }

    private NoAVL verificarBalanceamento(NoAVL arv) {
        arv.alturaNo = 1 + maior(altura(arv.esq), altura(arv.dir));

        int fb = obterFB(arv);
        int fbSubArvEsq = obterFB(arv.esq);
        int fbSubArvDir = obterFB(arv.dir);

        if (fb > 1 && fbSubArvEsq >= 0) arv = rds(arv);
        if (fb < -1 && fbSubArvDir <= 0) arv = res(arv);
        if (fb > 1 && fbSubArvEsq < 0) {
            arv.esq = res(arv.esq);
            arv = rds(arv);
        }
        if (fb < -1 && fbSubArvDir > 0) {
            arv.dir = rds(arv.dir);
            arv = res(arv);
        }
        return arv;
    }

    private NoAVL res(NoAVL x) {
        NoAVL y = x.dir;
        NoAVL z = y.esq;
        y.esq = x;
        x.dir = z;
        x.alturaNo = 1 + this.maior(this.altura(x.getEsq()), this.altura(x.getDir()));
        y.alturaNo = 1 + this.maior(this.altura(y.getEsq()), this.altura(y.getDir()));
        return y;
    }

    public NoAVL rds(NoAVL y) {
        NoAVL x = y.getEsq();
        NoAVL z = x.getDir();
        x.dir = y;
        y.esq = z;
        y.alturaNo = 1 + this.maior(this.altura(y.getEsq()), this.altura(y.getDir()));
        x.alturaNo = 1 + this.maior(this.altura(x.getEsq()), this.altura(x.getDir()));
        return x;
    }
    

    public String[] obterLinhasCacheOrdenadas() {   // extrai os nos e ordena pelos mais recentes
        NoAVL[] vetorNos = new NoAVL[50]; 
        int[] indice = {0};
    

        extrairNosVetor(this.raiz, vetorNos, indice);
        int totalItens = indice[0];
        
        
        for (int i = 0; i < totalItens - 1; i++) {
            for (int j = 0; j < totalItens - i - 1; j++) {
                if (vetorNos[j].getUltimoAcesso() < vetorNos[j + 1].getUltimoAcesso()) {
                    NoAVL temp = vetorNos[j];
                    vetorNos[j] = vetorNos[j + 1];
                    vetorNos[j + 1] = temp;
                }
            }
        }
        
        
        String[] linhas = new String[50];
        long tempoAtual = System.currentTimeMillis(); 
        
        for (int i = 0; i < totalItens; i++) {
            NoAVL no = vetorNos[i];
            
            long diffSegundos = (tempoAtual - no.getUltimoAcesso()) / 1000;
            String tempoFormatado;
            
            if (diffSegundos <= 1) {
                tempoFormatado = "agora mesmo";
            } else if (diffSegundos < 60) {
                tempoFormatado = String.format("há %2d seg  ", diffSegundos);
            } else {
                long min = diffSegundos / 60;
                tempoFormatado = String.format("há %2d min  ", min);
            }

            linhas[i] = String.format("   [ID: %04d] Ultimo acesso: %-12s | Filme: %s", 
                                      no.getChave(), tempoFormatado, no.getFilme().getNome());
        }
        
        return linhas;
    }

    private void extrairNosVetor(NoAVL no, NoAVL[] vetor, int[] indice) {
        if (no != null && indice[0] < vetor.length) {
            extrairNosVetor(no.getEsq(), vetor, indice);
            vetor[indice[0]] = no; 
            indice[0]++;
            extrairNosVetor(no.getDir(), vetor, indice);
        }
    }
}