# DAO — Data Access Object

Este pacote centraliza as operações de persistência do AstroWatch. As classes DAO utilizam JDBC para acessar o MySQL e isolam as consultas SQL das demais partes da aplicação.

| Classe | Responsabilidade |
| --- | --- |
| [UsuarioDAO.java](UsuarioDAO.java) | Cadastro de usuários, verificação de username e consulta do hash e dos dados do usuário. |
| [AsteroideDAO.java](AsteroideDAO.java) | Persistência dos asteroides e consulta de aproximações dos próximos sete dias. |
| [AproximacaoDAO.java](AproximacaoDAO.java) | Persistência dos registros de aproximação dos asteroides. |
| [FavoritoDAO.java](FavoritoDAO.java) | Consulta, inclusão e remoção de favoritos associados ao usuário. |

As operações trabalham com a conexão configurada no pacote [database](../database/README.md). As regras de autenticação permanecem no pacote `auth`, e a sincronização com a API no pacote `nasa`.
