package com.pedroca.yoio.temas;

/**
 * pergunta quando — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaPerguntaQuando {
    public static final String TITULO="pergunta quando";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"pergunta", "quando"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "pergunta quando: " + entrada.trim();
    }

    /** Uso concreto de pergunta quando dentro do yoio. */
    public String uso() {
        return "quando o assunto é pergunta quando, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de pergunta quando"; }
    public String exemploSaida() {
        return "pergunta quando: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
