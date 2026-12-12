package com.pedroca.yoio.temas;

/**
 * dicionario vivo — parte "aprendizado" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprendizadoDicionarioVivo {
    public static final String TITULO="dicionario vivo";
    public static final String PASTA="aprendizado";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"dicionario", "vivo"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de dicionario vivo dentro do yoio. */
    public String uso() {
        return "quando o assunto é dicionario vivo, o motor procura em aprendizado, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de dicionario vivo"; }
    public String exemploSaida() {
        return "dicionario vivo: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
