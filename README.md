# FitControl

Sistema de gerenciamento de academia desenvolvido como trabalho da disciplina **Banco de Dados**, do curso de **Engenharia de Software** da **UCSAL** (Universidade Católica do Salvador).

O sistema foi feito em **Java** e usa um banco de dados **PostgreSQL**. A interface roda no navegador, servida por um servidor HTTP embutido no próprio Java.

## Funcionalidades

- **Alunos**: cadastro, busca, edição e exclusão
- **Professores**: cadastro e gerenciamento
- **Matrículas**: vínculo de alunos a planos
- **Treinos**: montagem de treinos com exercícios e grupos musculares
- **Avaliações físicas**: registro de avaliações com cálculo de IMC
- **Relatórios**: consultas como matrículas ativas e receita por plano

## Tecnologias

- Java (JDK 17 ou superior recomendado)
- PostgreSQL
- Driver JDBC do PostgreSQL (`postgresql-42.7.4.jar`)
- `com.sun.net.httpserver` para a interface web

## Estrutura do projeto

```
fitcontrol/
├── src/
│   ├── Main.java          # Ponto de entrada: conecta ao banco e inicia o servidor
│   ├── conectaBD/         # Conexão com o PostgreSQL
│   ├── model/             # Classes de domínio (Aluno, Professor, Plano, Treino...)
│   ├── service/           # Acesso ao banco e regras de negócio
│   └── ui/                # Páginas HTML e servidor HTTP
└── sql/
    ├── DDL_fitcontrol.sql      # Criação das tabelas, view e função
    ├── DML_fitcontrol.sql      # Dados de exemplo
    └── Todo_sql_do_site.sql    # Consultas usadas pelo sistema
```

## Banco de dados

Tabelas principais: `aluno`, `professor`, `plano`, `matricula`, `avaliacao_fisica`, `grupo_muscular`, `exercicio`, `treino` e `exercicio_treino`.

O banco também tem:

- a view `vw_matriculas_ativas`
- a função `func_calcular_imc`

## Como executar

1. **Crie o banco** no PostgreSQL:

   ```sql
   CREATE DATABASE fitcontrol;
   ```

2. **Rode os scripts** na ordem:

   ```bash
   psql -U postgres -d fitcontrol -f sql/DDL_fitcontrol.sql
   psql -U postgres -d fitcontrol -f sql/DML_fitcontrol.sql
   ```

3. **Baixe o driver JDBC** do PostgreSQL ([jdbc.postgresql.org](https://jdbc.postgresql.org/download/)) e coloque o `.jar` na pasta `lib/`.

4. **Ajuste a conexão**, se precisar, em [src/Main.java](src/Main.java):

   ```java
   private static final String URL     = "jdbc:postgresql://localhost:5432/fitcontrol";
   private static final String USUARIO = "postgres";
   private static final String SENHA   = "admin";
   ```

5. **Compile e execute**:

   ```bash
   javac -cp "lib/*" -d out $(find src -name "*.java")
   java -cp "out:lib/*" Main
   ```

   No Windows, use `;` no lugar de `:` no classpath (`out;lib/*`). Também é possível abrir o projeto no IntelliJ IDEA e rodar a classe `Main`.

6. O sistema abre automaticamente em **http://localhost:8080**.

## Contexto acadêmico

- **Instituição:** UCSAL — Universidade Católica do Salvador
- **Curso:** Engenharia de Software
- **Disciplina:** Banco de Dados
