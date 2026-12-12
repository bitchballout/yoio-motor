package com.pedroca.yoio.temas;

/**
 * semi inteligencia — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreSemiInteligencia {
    public static final String TITULO="semi inteligencia";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"semi", "inteligencia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "semi inteligencia: " + entrada.trim();
    }

    /** Uso concreto de semi inteligencia dentro do yoio. */
    public String uso() {
        return "quando o assunto é semi inteligencia, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de semi inteligencia"; }
    public String exemploSaida() {
        return "semi inteligencia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
