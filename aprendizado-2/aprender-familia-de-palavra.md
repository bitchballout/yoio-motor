# aprender familia de palavra

## O que é
Parte `aprendizado-2` do motor YIO-1 do yoio, responsável por **aprender familia de palavra**.
Não é IA: é regra, memória local e pesquisa por dentro, do jeito do yoio.

## Como funciona no motor
1. A mensagem passa pelo `Normalizador` (acento, gíria, abreviação).
2. A `Intencao` classifica: quem, o que, quando, onde, por que, como, qual, quantos, comando ou conversa.
3. Se for reação curta ou sentimento, responde local na hora, sem pesquisar.
4. Se precisar de fato, pesquisa por dentro e resume com TF-IDF/TextRank/MMR.
5. O resultado vira aprendizado: palavras e frases recortadas entram no cérebro local.
6. A resposta final é montada pelo motor, sem frase pronta e sem copiar a fonte.

## Exemplo
- Entrada ligada a aprender familia de palavra: o yoio entende o assunto, usa o último contexto se for follow-up ("mais", "continua", "por quê?") e responde curto primeiro.
- Se não souber: pesquisa, resume e guarda o que aprendeu para a próxima vez.

## Código relacionado
`codigo/com/pedroca/yoio/motor/` — Motor, Normalizador, Intencao,
ReacaoCurta, Sentimento, Tfidf, Markov, Resumo, Corretor, Escolha,
Contexto e Dicionario. No app, a implementação completa vive em
`MainActivity.java` no repositório `yoio-bot`.

## Regras
- Entidade exata: nunca trocar a pessoa nem o assunto.
- Sem IA/LLM e sem API de resposta pronta.
- Paródia (!zoar) nunca vira fonte séria nem aprendizado.

## Programação

```java
package com.pedroca.yoio.temas;

/** aprender familia de palavra: regra do motor YIO-1, sem IA. */
public final class Aprendizado2AprenderFamiliaDePalavra {
    private final java.util.List<String> memoria =
        new java.util.ArrayList<String>();

    public String responder(String entrada) {
        if (entrada == null || entrada.trim().length() == 0)
            return "aprender familia de palavra: me fala mais disso";
        memoria.add(entrada.trim());
        return "aprender familia de palavra: entendi, guardei e sigo pelo contexto";
    }

    public int tamanhoMemoria() { return memoria.size(); }
}
```
