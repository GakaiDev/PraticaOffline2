package modelo;

public class Filme {
	private int id;
	private String nome;
	private String sinopse;
	private int ano;
	
	public Filme(int id, String nome, String sinopse, int ano) {
		this.id = id;
		this.nome = nome;
		this.sinopse = sinopse;
		this.ano = ano;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getNome() {
		return nome;
	}

	public void setNome(String nome) {
		this.nome = nome;
	}

	public String getSinopse() {
		return sinopse;
	}

	public void setSinopse(String sinopse) {
		this.sinopse = sinopse;
	}

	public int getAno() {
		return ano;
	}

	public void setAno(int ano) {
		this.ano = ano;
	}

	@Override
	public String toString() {
		return "Filme [id=" + id + ", nome=" + nome + ", sinopse=" + sinopse + ", ano=" + ano + "]";
	}
	
}
