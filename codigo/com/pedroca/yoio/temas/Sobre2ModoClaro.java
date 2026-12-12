package com.pedroca.yoio.temas;

/**
 * modo claro — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2ModoClaro {
    public static final String TITULO="modo claro";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"modo", "claro"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "modo claro: " + entrada.trim();
    }

    /** Uso concreto de modo claro dentro do yoio. */
    public String uso() {
        return "quando o assunto é modo claro, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de modo claro"; }
    public String exemploSaida() {
        return "modo claro: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
