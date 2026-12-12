package com.pedroca.yoio.temas;

/**
 * icone verde — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2IconeVerde {
    public static final String TITULO="icone verde";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"icone", "verde"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "icone verde: " + entrada.trim();
    }

    /** Uso concreto de icone verde dentro do yoio. */
    public String uso() {
        return "quando o assunto é icone verde, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de icone verde"; }
    public String exemploSaida() {
        return "icone verde: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
