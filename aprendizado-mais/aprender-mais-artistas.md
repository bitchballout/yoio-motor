# aprender mais artistas

Aprendizado extra do motor YIO-1: aprender mais artistas, sem IA.

## Programação

```java
public final class AprenderMaisArtistas {
    private final java.util.List<String> aprendidos = new java.util.ArrayList<String>();
    public void aprender(String item) { if (item != null) aprendidos.add(item.trim()); }
    public int total() { return aprendidos.size(); }
}
```
