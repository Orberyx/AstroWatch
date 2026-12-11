# Distribuição

Este diretório contém o arquivo executável [AstroWatch.jar](AstroWatch.jar), disponibilizado para execução da aplicação.

## Requisitos

- Java com suporte a JavaFX. O projeto tem como alvo Java 8; utilize uma distribuição de JDK 8 que inclua JavaFX.
- MySQL Server instalado e em execução em `localhost:3306`.
- Credenciais MySQL locais com permissões para inicializar e utilizar o banco.
- Internet para atualização dos dados da NASA.

## Execução

Baixe `AstroWatch.jar` e execute o comando abaixo em um terminal aberto na pasta em que o arquivo foi salvo:

```shell
java -jar AstroWatch.jar
```

A aplicação verifica se o servidor MySQL está acessível. Se necessário, oferece um link para o guia de instalação correspondente ao sistema operacional; a instalação do MySQL é manual. Caso as credenciais não estejam configuradas, a interface as solicita. As credenciais do MySQL não são o mesmo que o login de usuário do AstroWatch.

O ponto de entrada configurado no Maven é `io.github.orberyx.astrowatch.ui.Main`. Consulte [src/README.md](../src/README.md) para gerar um novo JAR. O arquivo em `dist/` não é atualizado automaticamente pelo Maven.
