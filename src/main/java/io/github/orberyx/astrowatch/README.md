# Pacote AstroWatch

Este pacote reúne as classes Java responsáveis pelo acompanhamento de asteroides, autenticação de usuários, acesso ao banco e interface gráfica.

## Organização

| Pacote | Responsabilidade |
| --- | --- |
| [auth/](auth/) | `AuthService` e exceções de cadastro e acesso ao banco. |
| [dao/](dao/README.md) | Operações de persistência e consulta dos dados. |
| [database/](database/README.md) | Conexão JDBC, preparação do MySQL e inicialização do esquema. |
| [filter/](filter/) | Busca por nome, filtragem por perigo potencial e ordenação por diâmetro, distância, velocidade e data de aproximação. |
| [model/](model/) | Classes de domínio `Asteroide`, `Aproximacao` e `Usuario`. |
| [nasa/](nasa/README.md) | Consulta à API da NASA, conversão das respostas e sincronização com o banco. |
| [ui/](ui/) | Telas JavaFX, componentes visuais e repositórios de dados utilizados pela interface. |

## Classes na raiz do pacote

- `App.java` — classe auxiliar que atualmente apenas imprime `Hello World!`; não é o ponto de entrada do JAR.
- `Sessao.java` — mantém os dados do usuário autenticado durante a execução.
- `TesteBanco.java` — programa de verificação manual do banco.

## Fluxo principal

`ui.Main` prepara o banco, exibe a tela de seleção e coordena a navegação. Após login e abertura do painel do AstroWatch, a sincronização com a NASA é executada em uma tarefa em segundo plano. Os dados são persistidos pelos DAOs e apresentados pela interface por meio de `AsteroideRepositorioMySQL`. Se a sincronização falhar, a aplicação tenta apresentar os registros disponíveis no MySQL. A sessão é encerrada ao retornar à seleção ou ao finalizar a aplicação.

O pacote `ui` possui uma classe `Asteroide` própria para representação na interface, distinta da classe de domínio de mesmo nome em `model`.
