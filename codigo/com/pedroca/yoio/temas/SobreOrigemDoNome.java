package com.pedroca.yoio.temas;

/**
 * origem do nome — parte "sobre" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class SobreOrigemDoNome {
    public static final String TITULO="origem do nome";
    public static final String PASTA="sobre";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"origem", "do", "nome"};
    }

    public String responder(String entrada){
        if(entrada==null||entrada.trim().length()==0) return explicar();
        return "origem do nome: " + entrada.trim();
    }

    /** Uso concreto de origem do nome dentro do yoio. */
    public String uso() {
        return "quando o assunto é origem do nome, o motor procura em sobre, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de origem do nome"; }
    public String exemploSaida() {
        return "origem do nome: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
