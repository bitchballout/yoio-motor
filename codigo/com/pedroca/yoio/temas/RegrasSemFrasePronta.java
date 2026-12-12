package com.pedroca.yoio.temas;

/**
 * sem frase pronta — parte "regras" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class RegrasSemFrasePronta {
    public static final String TITULO="sem frase pronta";
    public static final String PASTA="regras";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"sem", "frase", "pronta"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "sem frase pronta: " + entrada.trim();
    }

    /** Uso concreto de sem frase pronta dentro do yoio. */
    public String uso() {
        return "quando o assunto é sem frase pronta, o motor procura em regras, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de sem frase pronta"; }
    public String exemploSaida() {
        return "sem frase pronta: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
