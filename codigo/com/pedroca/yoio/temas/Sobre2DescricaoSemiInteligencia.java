package com.pedroca.yoio.temas;

/**
 * descricao semi inteligencia — parte "sobre-2" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class Sobre2DescricaoSemiInteligencia {
    public static final String TITULO="descricao semi inteligencia";
    public static final String PASTA="sobre-2";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"descricao", "semi", "inteligencia"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "descricao semi inteligencia: " + entrada.trim();
    }

    /** Uso concreto de descricao semi inteligencia dentro do yoio. */
    public String uso() {
        return "quando o assunto é descricao semi inteligencia, o motor procura em sobre-2, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de descricao semi inteligencia"; }
    public String exemploSaida() {
        return "descricao semi inteligencia: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
