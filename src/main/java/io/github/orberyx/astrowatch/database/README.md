# Conexão e preparação do banco

Este pacote gerencia o acesso ao MySQL e a configuração necessária para iniciar o AstroWatch.

| Classe | Responsabilidade |
| --- | --- |
| [DatabaseConnection.java](DatabaseConnection.java) | Mantém as credenciais em memória e fornece conexões JDBC ao servidor e ao banco `astrowatch`. |
| [DatabaseInitializer.java](DatabaseInitializer.java) | Carrega `/schema.sql` do classpath e executa seus comandos SQL. |
| [DatabaseSetup.java](DatabaseSetup.java) | Verifica se o servidor está acessível e coordena a preparação do banco. |
| [DatabaseSetupDialog.java](DatabaseSetupDialog.java) | Exibe avisos, solicita credenciais e trata falhas na preparação. |
| [MySQLSetupGuide.java](MySQLSetupGuide.java) | Identifica o sistema operacional e abre o guia oficial de instalação do MySQL. |

## Configuração

O servidor é acessado em `localhost:3306`. As variáveis de ambiente `ASTROWATCH_DB_USER` e `ASTROWATCH_DB_PASSWORD` podem fornecer as credenciais iniciais. Quando necessário, o diálogo solicita o usuário e a senha do MySQL. Não publique credenciais no repositório.

A preparação cria a estrutura necessária a partir do script SQL empacotado pelo Maven. O guia de instalação apenas direciona o usuário à documentação oficial: não instala o servidor automaticamente.
