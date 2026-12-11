# Banco de dados

Este diretório reúne a modelagem e o script de estrutura do banco MySQL do AstroWatch.

- [DER/](DER/README.md) — Diagrama Entidade-Relacionamento, com documentação e representação em PDF.
- [scripts/](scripts/schema.sql) — script SQL de criação do banco e de suas tabelas.

## Estrutura do banco

O arquivo `scripts/schema.sql` cria o banco `astrowatch` e as tabelas:

| Tabela | Finalidade |
| --- | --- |
| `usuario` | Dados de cadastro e hash da senha. |
| `asteroide` | Dados dos objetos identificados pela NASA. |
| `aproximacao` | Datas, velocidades e distâncias das aproximações de cada asteroide. |
| `favorito` | Associação entre usuários e asteroides favoritados. |

As chaves estrangeiras relacionam aproximações e favoritos aos asteroides, e favoritos aos usuários. Restrições de unicidade evitam usernames e associações de favoritos duplicados.

O Maven inclui `schema.sql` no JAR, e a classe `DatabaseInitializer` executa o script durante a preparação do banco. O MySQL Server precisa estar instalado e em execução, com credenciais locais que permitam criar a estrutura e consultar ou modificar seus registros. O script utiliza `IF NOT EXISTS`; ele não substitui tabelas existentes nem funciona como ferramenta de migração de esquema.

A implementação Java de conexão e inicialização está documentada no [pacote database](../src/main/java/io/github/orberyx/astrowatch/database/README.md).
