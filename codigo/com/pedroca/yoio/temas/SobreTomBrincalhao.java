package com.pedroca.yoio.temas;

/**
 * tom brincalhao — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreTomBrincalhao {
    public static final String TITULO="tom brincalhao";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"tom", "brincalhao"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "tom brincalhao: " + entrada.trim();
    }

    /** Uso concreto de tom brincalhao dentro do yoio. */
    public String uso() {
        return "quando o assunto é tom brincalhao, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de tom brincalhao"; }
    public String exemploSaida() {
        return "tom brincalhao: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
