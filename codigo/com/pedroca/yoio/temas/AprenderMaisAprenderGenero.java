package com.pedroca.yoio.temas;

/**
 * aprender genero — parte "aprender-mais" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class AprenderMaisAprenderGenero {
    public static final String TITULO="aprender genero";
    public static final String PASTA="aprender-mais";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"aprender", "genero"};
    }

    private final java.util.List<String> aprendidos=new java.util.ArrayList<String>();
    public void aprender(String item){ if(item!=null&&item.trim().length()>0) aprendidos.add(item.trim()); }
    public java.util.List<String> aprendidos(){ return aprendidos; }

    /** Uso concreto de aprender genero dentro do yoio. */
    public String uso() {
        return "quando o assunto é aprender genero, o motor procura em aprender-mais, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de aprender genero"; }
    public String exemploSaida() {
        return "aprender genero: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
