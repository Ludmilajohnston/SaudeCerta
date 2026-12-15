# verificador-cpf

Programa mínimo de linha de comando que **reutiliza** o componente `validador-cpf` (missão PF-3). Ele existe para provar que o componente funciona fora do SaúdeCerta.

```
cd exemplos/verificador-cpf
mvn -q exec:java -Dexec.args="158.813.998-03 11111111111"
```

Saída:

```
158.813.998-03 -> valido
11111111111 -> invalido
```

Antes, rode `mvn install` na raiz do repositório para instalar o componente.
