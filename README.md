# Perfil Fitness AP2

Aplicativo Android desenvolvido para a AP2 da disciplina de Desenvolvimento Mobile.

O projeto consiste em um sistema de avaliação de perfil fitness. O usuário informa dados pessoais, objetivo, hábitos e preferências de treino. Essas informações são enviadas para uma API REST, que processa os dados, gera uma recomendação personalizada e salva o resultado em um banco de dados relacional MySQL.

Além do fluxo do aluno, o aplicativo possui uma Área do Personal, onde é possível consultar alunos cadastrados, visualizar o histórico do treino gerado automaticamente, montar um treino personalizado, salvar alterações e apagar registros.

## Tecnologias utilizadas

- Android nativo com Kotlin
- Activities e Fragment
- Retrofit
- Material Components
- RecyclerView
- Spring Boot
- Spring Web
- Spring Data JPA
- MySQL
- Swagger/OpenAPI com Springdoc
- Gradle

## Estrutura do projeto

```text
.
├── app/       Projeto Android
├── backend/   API REST com Spring Boot
├── docs/      Prints do aplicativo
└── ap2_mobile.sql
```

## Funcionalidades

- Coleta de dados pessoais do usuário.
- Questionário com objetivo, nível de atividade e local de treino.
- Seleção de preferências, tempo disponível, frequência semanal e restrições.
- Envio das respostas para a API REST.
- Geração de resultado e treino personalizado.
- Persistência das avaliações em MySQL.
- Consulta de alunos cadastrados na Área do Personal.
- Montagem dinâmica de treino por dia, grupo muscular e exercício.
- Alteração e remoção de dados pela API.
- Uso de Intent explícita entre telas.
- Uso de Intent implícita para compartilhar o resultado.
- Uso de Fragment funcional na tela inicial.

## Telas do aplicativo

O aplicativo possui as seguintes telas:

1. Tela inicial (`MainActivity`)
2. Dados pessoais (`DadosActivity`)
3. Objetivo e hábitos (`HabitosActivity`)
4. Preferências (`PreferenciasActivity`)
5. Resultado personalizado (`ResultadoActivity`)
6. Histórico (`HistoricoActivity`)
7. Área do Personal (`PersonalActivity`)

O Fragment utilizado é o `DicasFragment`, exibido na tela inicial com uma dica rápida ao usuário.

## Prints/screenshots do aplicativo

<table>
  <tr>
    <td align="center">
      <strong>Tela inicial</strong><br>
      <img src="docs/screenshots/01-tela-inicial.png" width="220">
    </td>
    <td align="center">
      <strong>Dados pessoais</strong><br>
      <img src="docs/screenshots/02-dados-pessoais.png" width="220">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Objetivo e hábitos</strong><br>
      <img src="docs/screenshots/03-objetivo-habitos.png" width="220">
    </td>
    <td align="center">
      <strong>Preferências</strong><br>
      <img src="docs/screenshots/04-preferencias.png" width="220">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Resultado personalizado</strong><br>
      <img src="docs/screenshots/05-resultado.png" width="220">
    </td>
    <td align="center">
      <strong>Área do Personal</strong><br>
      <img src="docs/screenshots/06-area-personal.png" width="220">
    </td>
  </tr>
  <tr>
    <td align="center">
      <strong>Montagem dinâmica</strong><br>
      <img src="docs/screenshots/07-montagem-dinamica.png" width="220">
    </td>
    <td align="center">
      <strong>Ações do Personal</strong><br>
      <img src="docs/screenshots/08-acoes-personal.png" width="220">
    </td>
  </tr>
</table>

## API REST

A API REST está no módulo `backend` e foi implementada com Spring Boot.

Base local:

```text
http://localhost:8080
```

Swagger/OpenAPI:

```text
http://localhost:8080/swagger-ui.html
```

Endpoints principais:

```text
GET    /api/avaliacoes
GET    /api/avaliacoes/{id}
POST   /api/avaliacoes
PUT    /api/avaliacoes/{id}
PUT    /api/avaliacoes/{id}/treino
DELETE /api/avaliacoes/{id}
```

Descrição dos endpoints:

- `GET /api/avaliacoes`: lista todas as avaliações cadastradas.
- `GET /api/avaliacoes/{id}`: busca uma avaliação pelo ID.
- `POST /api/avaliacoes`: cadastra uma nova avaliação e gera o treino automático.
- `PUT /api/avaliacoes/{id}`: atualiza os dados de uma avaliação.
- `PUT /api/avaliacoes/{id}/treino`: atualiza apenas o treino personalizado do aluno.
- `DELETE /api/avaliacoes/{id}`: remove uma avaliação.

Exemplo de JSON para cadastro:

```json
{
  "nome": "Breno",
  "idade": 22,
  "objetivo": "Condicionamento",
  "nivelAtividade": "Intermediário",
  "tempoDisponivel": 40,
  "treinaEmCasa": true,
  "peso": 78.5,
  "altura": 1.76,
  "frequenciaSemanal": 3,
  "restricoes": "Sem restrições",
  "interesses": "Força, Cardio"
}
```

A resposta da API retorna os dados salvos, o resultado do perfil, a recomendação, o treino automático, o status do treino e as datas de criação e atualização.

## Banco de dados

O backend utiliza MySQL como banco de dados relacional.

Configuração local:

```text
banco: ap2_mobile
usuário: root
senha: admin
```

URL configurada:

```text
jdbc:mysql://localhost:3306/ap2_mobile?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo
```

O Spring Data JPA cria e atualiza as tabelas automaticamente ao iniciar o backend.

Também há um script SQL na raiz do projeto:

```text
ap2_mobile.sql
```

## Como executar

1. Inicie o MySQL.
2. Confirme que existe o usuário `root` com senha `admin`.
3. Execute a API:

```powershell
.\gradlew.bat :backend:run
```

4. Acesse o Swagger:

```text
http://localhost:8080/swagger-ui.html
```

5. Abra o projeto no Android Studio ou IntelliJ e execute o módulo `app`.

No emulador Android, o aplicativo acessa a API por:

```text
http://10.0.2.2:8080
```

Para gerar o APK debug:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Publicação

Este repositório contém:

- projeto Android completo no módulo `app`;
- código do backend/API no módulo `backend`;
- documentação do projeto neste `README.md`;
- prints do aplicativo na pasta `docs/screenshots`;
- script SQL `ap2_mobile.sql`.
