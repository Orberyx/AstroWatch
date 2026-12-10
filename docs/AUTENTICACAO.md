# Módulo de autenticação — AstroWatch

## 1. Objetivo

O módulo de autenticação é responsável pelo cadastro de usuários, validação de credenciais, gerenciamento de sessões e integração dessas funcionalidades com a interface gráfica do AstroWatch.

Sua implementação reaproveita e adapta funcionalidades desenvolvidas no projeto Sistema-Login, pertencente à organização Orberyx.

## 2. Tecnologias utilizadas

- Java 8;
- JavaFX;
- MySQL;
- JDBC;
- BCrypt (jBCrypt 0.4);
- Maven;
- JUnit 4.13.2;
- Maven Surefire 3.2.5.

## 3. Organização das classes

| Classe | Responsabilidade |
|---|---|
| Usuario | Representar os dados do usuário. |
| UsuarioDAO | Executar operações de persistência e consulta de usuários. |
| AuthService | Implementar as regras de cadastro e autenticação. |
| Sessao | Gerenciar o usuário autenticado durante a execução. |
| CadastroException | Representar erros de validação do cadastro. |
| ErroBancoException | Representar falhas de acesso ao banco de dados. |
| TelaLogin | Integrar login e cadastro à interface gráfica. |
| Main | Controlar a navegação e encerrar a sessão ao sair. |
| AuthServiceTest | Verificar automaticamente as regras de autenticação. |

## 4. Fluxo de cadastro

1. O usuário informa nome, username e senha.
2. A interface verifica a confirmação da senha.
3. O AuthService valida os dados.
4. O UsuarioDAO verifica se o username já está cadastrado.
5. A senha é processada pelo BCrypt.
6. O UsuarioDAO insere os dados no MySQL.
7. A interface informa o resultado da operação.

### Regras de validação

- Nome obrigatório, com até 100 caracteres.
- Username entre 3 e 50 caracteres.
- Username composto por letras sem acento, números, pontos, hífens ou sublinhados.
- Senha com pelo menos 8 caracteres e no máximo 72 bytes em UTF-8.
- Username único no banco de dados.

## 5. Fluxo de autenticação

1. O usuário informa username e senha.
2. O AuthService solicita o hash armazenado ao UsuarioDAO.
3. O BCrypt verifica a correspondência entre a senha informada e o hash.
4. Os dados do usuário são recuperados.
5. Uma sessão é iniciada.
6. A interface permite o acesso ao painel principal.

Credenciais inválidas não permitem o acesso ao painel.

## 6. Gerenciamento de sessão

A classe Sessao mantém a referência ao usuário autenticado durante a execução da aplicação.

Seus principais métodos são:

- iniciar(): inicia uma sessão.
- getUsuario(): recupera o usuário autenticado.
- getUsuarioId(): recupera o identificador do usuário autenticado.
- estaLogado(): verifica a existência de uma sessão.
- encerrar(): encerra a sessão.

Ao retornar à tela de seleção, a aplicação encerra a sessão e limpa a identificação do usuário armazenada na interface.

## 7. Segurança

O módulo utiliza BCrypt com fator de custo 12 para gerar hashes das senhas.

As senhas não são armazenadas diretamente em texto puro no banco de dados.

As consultas SQL utilizam PreparedStatement, reduzindo o risco de injeção de SQL nas operações de autenticação.

A restrição UNIQUE do banco impede a existência de usernames duplicados.

As falhas de acesso ao banco são diferenciadas das falhas de validação e autenticação.

## 8. Conceitos de programação orientada a objetos

- Encapsulamento: atributos privados e métodos de acesso da classe Usuario.
- Abstração: separação entre regras de negócio, persistência e interface gráfica.
- Herança: extensão de UsuarioDAO pelo DAO falso dos testes.
- Polimorfismo: substituição do DAO real por uma implementação em memória.
- Sobrescrita: redefinição dos métodos do DAO durante os testes.
- Injeção de dependência: recebimento de UsuarioDAO pelo construtor de AuthService.

## 9. Testes automatizados

A classe AuthServiceTest possui 15 testes unitários que verificam:

- Cadastro válido e armazenamento de hash;
- Rejeição de dados inválidos;
- Rejeição de usuários duplicados;
- Login com credenciais corretas e incorretas;
- Login com usuário inexistente;
- Validação de campos vazios;
- Gerenciamento de sessão;
- Logout;
- Tratamento de falhas simuladas no banco;
- Normalização do username.

Para executar exclusivamente os testes de autenticação:

```shell
mvn clean test -Dtest=AuthServiceTest
```

### Resultado obtido em 09/12/2026

- Testes executados: 15
- Falhas: 0
- Erros: 0
- Testes ignorados: 0
- Resultado: BUILD SUCCESS

Os testes utilizam um DAO em memória e não dependem de um servidor MySQL.

Também foram realizados testes manuais de integração com o MySQL e a interface gráfica, com funcionamento confirmado durante o desenvolvimento.

## 10. Relação com o Sistema-Login

O Sistema-Login constitui um projeto independente de autenticação desenvolvido na organização Orberyx.

O AstroWatch reaproveita e adapta suas soluções de validação, tratamento de exceções, autenticação e testes unitários.

Cada projeto mantém sua própria estrutura e configuração de banco de dados. O AstroWatch não depende diretamente do Sistema-Login como biblioteca Maven.

Repositório de origem:

https://github.com/Orberyx/sistema-login

## 11. Responsabilidades e colaboração

A autenticação integra as responsabilidades de persistência de usuários, regras de negócio e interface gráfica.

Responsável pelo módulo de autenticação: Mayrllon.

Colaboração na implementação, revisão, adaptação e integração: Renan.

## 12. Limitações atuais

- A sessão é mantida em memória durante a execução.
- As operações de autenticação são síncronas.
- Não existe mecanismo de recuperação de senha.
- Os testes unitários não substituem os testes de integração com o MySQL.
- A integração dos dados reais de asteroides e favoritos ao painel principal pertence a outra etapa do projeto.
