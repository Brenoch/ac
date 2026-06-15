# Perfil Fitness AP2

Aplicativo Android desenvolvido para a AP2 de Desenvolvimento Mobile. O app funciona como um questionário interativo de perfil fitness: coleta os dados do aluno, processa as respostas em uma API REST, gera um treino personalizado e salva tudo em banco MySQL.

## Tecnologias utilizadas

- Android nativo com Kotlin
- Activities e Fragment
- Retrofit para consumo da API REST
- Histórico de alunos dentro da Área do Personal
- Backend Java com Spring Boot
- Spring Data JPA
- MySQL
- Swagger/OpenAPI com Springdoc
- Gradle

## Funcionalidades do aplicativo

- Tela inicial com Fragment funcional de dicas
- Coleta de nome, idade, peso e altura
- Coleta de objetivo, nível de atividade e local de treino
- Coleta de preferências, tempo disponível, frequência semanal e restrições
- Envio dos dados para API REST
- Resultado personalizado organizado em cards
- Histórico disponível somente na Área do Personal
- Área do Personal com busca de alunos, status do treino e montagem dinâmica por dia da semana
- Personalização do treino com seleção de grupo muscular, exercício, séries, repetições, descanso e observações
- Ações para salvar alterações no treino e apagar aluno
- Intent explícita entre telas
- Intent implícita para compartilhar o resultado

## Telas

1. Tela inicial (`MainActivity`)
2. Dados pessoais (`DadosActivity`)
3. Hábitos e objetivo (`HabitosActivity`)
4. Preferências (`PreferenciasActivity`)
5. Resultado personalizado (`ResultadoActivity`)
6. Histórico interno para o personal (`HistoricoActivity`)
7. Área do Personal (`PersonalActivity`)

Na área do aluno não existe botão de histórico. Depois de receber o resultado, o aluno pode voltar para a tela inicial ou compartilhar o treino.

## Backend/API

Base local:

```text
http://localhost:8080
```

Swagger:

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

Exemplo de JSON para `POST /api/avaliacoes`:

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

A resposta da API inclui `resultado`, `recomendacao`, `treino`, `treinoAutomatico`, status e datas de criação/alteração.

O endpoint `PUT /api/avaliacoes/{id}/treino` permite que o personal personalize apenas o treino do aluno, sem alterar nome, idade, objetivo ou demais dados pessoais.

## Banco de dados

O backend usa MySQL com:

```text
usuário: root
senha: admin
banco: ap2_mobile
```

URL configurada:

```text
jdbc:mysql://localhost:3306/ap2_mobile?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo
```

Com o MySQL ligado, o Spring cria/atualiza as tabelas automaticamente por JPA/Hibernate.

Também existe um script SQL pronto na raiz do projeto:

```text
ap2_mobile.sql
```

Para importar manualmente:

```powershell
mysql -uroot -padmin < ap2_mobile.sql
```

## Como executar

1. Inicie o MySQL no PC.
2. Confirme que o usuário `root` usa a senha `admin`.
3. Rode o backend:

```powershell
.\gradlew.bat :backend:run
```

4. Abra o Swagger:

```text
http://localhost:8080/swagger-ui.html
```

5. Rode o app Android no emulador ou celular pelo Android Studio ou gere o APK:

```powershell
.\gradlew.bat :app:assembleDebug
```

No emulador Android, o app acessa a API usando:

```text
http://10.0.2.2:8080
```

## Prints/screenshots

Adicionar aqui os prints reais do aplicativo para a entrega no GitHub:

- Tela inicial
- Tela de dados
- Tela de hábitos
- Tela de preferências
- Tela de resultado
- Área do Personal
- Montagem dinâmica do treino
