package com.pedroca.yoio.temas;

/**
 * personalidade — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobrePersonalidade {
    public static final String TITULO="personalidade";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"personalidade"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "personalidade: " + entrada.trim();
    }

    /** Uso concreto de personalidade dentro do yoio. */
    public String uso() {
        return "quando o assunto é personalidade, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de personalidade"; }
    public String exemploSaida() {
        return "personalidade: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
