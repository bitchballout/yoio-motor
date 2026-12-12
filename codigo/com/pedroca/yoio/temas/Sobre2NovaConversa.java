package com.pedroca.yoio.temas;

/**
 * nova conversa — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2NovaConversa {
    public static final String TITULO="nova conversa";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"nova", "conversa"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "nova conversa: " + entrada.trim();
    }

    /** Uso concreto de nova conversa dentro do yoio. */
    public String uso() {
        return "quando o assunto é nova conversa, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de nova conversa"; }
    public String exemploSaida() {
        return "nova conversa: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
