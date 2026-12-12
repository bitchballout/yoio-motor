package com.pedroca.yoio.temas;

/**
 * densidade de texto — parte "tecnologia" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class TecnologiaDensidadeDeTexto {
    public static final String TITULO="densidade de texto";
    public static final String PASTA="tecnologia";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"densidade", "de", "texto"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "densidade de texto: " + entrada.trim();
    }

    /** Uso concreto de densidade de texto dentro do yoio. */
    public String uso() {
        return "quando o assunto é densidade de texto, o motor procura em tecnologia, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de densidade de texto"; }
    public String exemploSaida() {
        return "densidade de texto: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
