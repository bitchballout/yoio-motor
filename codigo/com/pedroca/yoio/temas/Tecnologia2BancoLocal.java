package com.pedroca.yoio.temas;

/**
 * banco local — parte "tecnologia-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Tecnologia2BancoLocal {
    public static final String TITULO="banco local";
    public static final String PASTA="tecnologia-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"banco", "local"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "banco local: " + entrada.trim();
    }

    /** Uso concreto de banco local dentro do yoio. */
    public String uso() {
        return "quando o assunto é banco local, o motor procura em tecnologia-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de banco local"; }
    public String exemploSaida() {
        return "banco local: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
