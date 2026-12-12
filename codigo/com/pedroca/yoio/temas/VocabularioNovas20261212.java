package com.pedroca.yoio.temas;

/**
 * novas 2026 12 12 — parte "vocabulario" do motor YIO-1 do yoio.
 * Regra, memória e pesquisa. Sem IA, sem frase pronta.
 */
public final class VocabularioNovas20261212 {
    public static final String TITULO="novas 2026 12 12";
    public static final String PASTA="vocabulario";

    public String explicar() {
        return TITULO + ": o yoio entende o assunto, usa o contexto "
             + "se for follow-up (mais/continua/por quê) e responde do jeito dele.";
    }

    public String[] palavrasChave() {
        return new String[]{"novas", "2026", "12", "12"};
    }

    public String significado(){ return "palavra do vocabulário do yoio: novas 2026 12 12"; }

    /** Uso concreto de novas 2026 12 12 dentro do yoio. */
    public String uso() {
        return "quando o assunto é novas 2026 12 12, o motor procura em vocabulario, "
             + "cruza com a memória da conversa e só pesquisa fora se faltar fato";
    }

    public String exemploEntrada() { return "me fala de novas 2026 12 12"; }
    public String exemploSaida() {
        return "novas 2026 12 12: entendi o assunto, vou pelo contexto e respondo curto primeiro";
    }
}
