# Testes

O código de teste está em `java/io/github/orberyx/astrowatch/` e é separado do código principal.

| Pacote | Conteúdo |
| --- | --- |
| [auth/](java/io/github/orberyx/astrowatch/auth/) | `AuthServiceTest`: testes JUnit das regras de autenticação com DAO em memória. |
| [database/](java/io/github/orberyx/astrowatch/database/) | Verificações da preparação do MySQL, diálogo de configuração e operações dos DAOs, incluindo favoritos. |
| [nasa/](java/io/github/orberyx/astrowatch/nasa/) | `NasaIntegracaoManual`: programa de verificação da integração com a NASA. |
| [ui/](java/io/github/orberyx/astrowatch/ui/) | `RepositorioTest`: verificação manual do repositório de dados da interface. |

## Testes automatizados

A partir da raiz do repositório:

```shell
mvn clean test
mvn clean test -Dtest=AuthServiceTest
```

O Maven Surefire está configurado para excluir `ConsultaDAOTest`, `DAOTest`, `DatabaseDialogTest`, `DatabaseSetupTest`, `FavoritoDAOTest` e `RepositorioTest` da execução automática. `NasaIntegracaoManual` também é um programa manual, não um teste JUnit descoberto pelo padrão de nomes do Surefire.

As verificações manuais podem ser executadas pelo IDE nas classes correspondentes. Dependendo do teste, é necessário MySQL configurado, JavaFX ou acesso à internet. Utilize um ambiente de teste: verificações de persistência podem gravar dados no banco.
