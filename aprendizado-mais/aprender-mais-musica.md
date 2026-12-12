# aprender mais musica

Aprendizado extra do motor YIO-1: aprender mais musica, sem IA.

## Programação

```java
public final class AprenderMaisMusica {
    private final java.util.List<String> aprendidos = new java.util.ArrayList<String>();
    public void aprender(String item) { if (item != null) aprendidos.add(item.trim()); }
    public int total() { return aprendidos.size(); }
}
```
