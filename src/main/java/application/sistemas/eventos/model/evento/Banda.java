package application.sistemas.eventos.model.evento;

import application.sistemas.eventos.enums.EstiloMusical;
import application.sistemas.eventos.model.artista.Artista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Banda {
    private String          nome;
    private LocalDate       dataFormacao;
    private EstiloMusical   estilo;
    private List<Artista>   membros;
    private double          cacheBanda;

    public Banda(String nome, LocalDate dataFormacao, EstiloMusical estilo, double cacheBanda) {
        this.nome = nome;
        this.dataFormacao = dataFormacao;
        this.estilo = estilo;
        this.cacheBanda = cacheBanda;
        this.membros = new ArrayList<>();
    }

    public void adicionarMembro(Artista artista) {
        if (artista != null && !membros.contains(artista)) {
            membros.add(artista);
            System.out.println(artista.getNomeArtistico() + " entrou para a banda " + nome);
        }
    }

    public void removerMembro(Artista artista) {
        if (membros.remove(artista)) {
            System.out.println(artista.getNomeArtistico() + " saiu da banda " + nome);
        }
    }

    public void tocarMusica(String musica) {
        System.out.println("A banda " + nome + " está executando '" + musica + "'");
        for (Artista a : membros) {
            a.apresentar();
        }
    }

    public void exibirInformacoes() {
        System.out.println("===== BANDA =====");
        System.out.println("Nome: " + nome);
        System.out.println("Formação: " + dataFormacao);
        System.out.println("Estilo: " + estilo);
        System.out.println("Cache da banda: R$" + cacheBanda);
        System.out.println("Membros (" + membros.size() + "):");

        for (Artista a : membros) {
            System.out.println("- " + a.getNomeArtistico() + " (" + a.getClass().getSimpleName() + ")");
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public LocalDate getDataFormacao() {
        return dataFormacao;
    }

    public void setDataFormacao(LocalDate dataFormacao) {
        this.dataFormacao = dataFormacao;
    }

    public EstiloMusical getEstilo() {
        return estilo;
    }

    public void setEstilo(EstiloMusical estilo) {
        this.estilo = estilo;
    }

    public List<Artista> getMembros() {
        return membros;
    }

    public void setMembros(List<Artista> membros) {
        this.membros = membros;
    }

    public double getCacheBanda() {
        return cacheBanda;
    }

    public void setCacheBanda(double cacheBanda) {
        this.cacheBanda = cacheBanda;
    }

}
