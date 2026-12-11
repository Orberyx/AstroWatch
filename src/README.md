# Código-fonte

Este diretório segue a estrutura de código-fonte e testes do Maven.

- `main/java/` — código Java da aplicação. A implementação do AstroWatch está no [pacote io.github.orberyx.astrowatch](main/java/io/github/orberyx/astrowatch/README.md). O pacote `io.github.orberyx.agenda` contém o módulo integrado de Agenda de Contatos.
- [test/](test/README.md) — testes automatizados e programas de verificação manual do AstroWatch.

## Compilação e execução

Utilize um JDK 8 com JavaFX e Maven. Execute os comandos a partir da raiz do repositório, onde está o arquivo `pom.xml`:

```shell
mvn clean test
mvn clean package
```

O primeiro comando executa os testes configurados no Maven. O segundo compila e empacota a aplicação com suas dependências Maven em um JAR no diretório `target/`. Para executar o código pelo Maven:

```shell
mvn compile exec:java
```

O `pom.xml` configura `io.github.orberyx.astrowatch.ui.Main` como classe principal. Para disponibilizar uma nova versão em `dist/`, substitua conscientemente o JAR de distribuição pelo artefato gerado em `target/` após a validação. As bibliotecas JavaFX e o servidor MySQL precisam estar disponíveis no ambiente de execução.
