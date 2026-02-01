package com.videoteca.domain;

public class Film {
    private String id;
    private String titolo;
    private String regista;
    private int annoUscita;
    private Genere genere;
    private Integer valutazione; // 1..5
    private StatoVisione statoVisione;

    public Film() {}

    public Film(String id, String titolo, String regista, int annoUscita,
                Genere genere, Integer valutazione, StatoVisione statoVisione) {
        this.id = id;
        this.titolo = titolo;
        this.regista = regista;
        this.annoUscita = annoUscita;
        this.genere = genere;
        this.valutazione = valutazione;
        this.statoVisione = statoVisione;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitolo() { return titolo; }
    public void setTitolo(String titolo) { this.titolo = titolo; }
    public String getRegista() { return regista; }
    public void setRegista(String regista) { this.regista = regista; }
    public int getAnnoUscita() { return annoUscita; }
    public void setAnnoUscita(int annoUscita) { this.annoUscita = annoUscita; }
    public Genere getGenere() { return genere; }
    public void setGenere(Genere genere) { this.genere = genere; }
    public Integer getValutazione() { return valutazione; }
    public void setValutazione(Integer valutazione) { this.valutazione = valutazione; }
    public StatoVisione getStatoVisione() { return statoVisione; }
    public void setStatoVisione(StatoVisione statoVisione) { this.statoVisione = statoVisione; }
}
