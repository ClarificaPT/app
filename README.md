# Clarifica

O Clarifica é uma aplicação Android criada como projeto escolar para a ULS de Barcelos/Esposende. Ajuda as pessoas a encontrar informação de saúde e a organizar alguns cuidados do dia a dia.

A app foi pensada para o público em geral, incluindo pessoas mais velhas e pessoas que preferem letras maiores e passos simples. O objetivo é apresentar a informação de forma clara, com botões fáceis de usar e cores consistentes.

## O que a aplicação faz

- **Aprender sobre saúde:** procurar temas, abrir artigos, avançar por etapas e guardar o progresso.
- **Gerir medicamentos:** procurar no catálogo, ler a embalagem com a câmara ou introduzir um medicamento manualmente.
- **Organizar tomas:** definir dias, horas e quantidades; receber lembretes no telemóvel; marcar tomas como tomadas ou ignoradas.
- **Consultar o calendário:** ver as tomas e os procedimentos na página inicial e no widget do ecrã principal.
- **Preparar procedimentos:** consultar informações e criar checklists para acompanhar a preparação antes e os cuidados depois de um exame ou cirurgia.
- **Usar o assistente:** fazer perguntas sobre um medicamento através do assistente baseado na API Groq.
- **Acompanhar outros dados de saúde:** consultar ferramentas de saúde, stock de medicamentos e diário, conforme os dados disponíveis na conta.
- **Personalizar e proteger o acesso:** escolher opções de acessibilidade, ajustar o tamanho do texto e usar um PIN ou a biometria do telemóvel.

O PIN e as opções pessoais ficam no dispositivo. Os medicamentos guardados, o progresso de aprendizagem, os registos de tomas e as checklists ficam associados à conta Firebase do utilizador.

## Como o projeto está organizado

O código principal está em `app/src/main/java/com/example/clarifica/`:

```text
com.example.clarifica/
├── core/
│   ├── data/       sessão e autenticação
│   ├── di/         criação dos serviços partilhados
│   ├── network/    ligação a serviços online
│   └── ui/         componentes, segurança, preferências e tema
├── features/
│   ├── achievements/ conquistas e progresso
│   ├── auth/          ecrãs de acesso e desbloqueio
│   ├── onboarding/    primeiro acesso e configuração da conta
│   ├── home/          página inicial e calendário
│   ├── learn/         conteúdos e progresso de aprendizagem
│   ├── medications/   catálogo, planos, tomas e lembretes
│   ├── procedures/    procedimentos e checklists pessoais
│   ├── health/        ferramentas de saúde, stock e diário
│   ├── more/          definições
│   ├── notifications/ notificações da aplicação
│   └── questions/     perguntas para a consulta
├── navigation/     páginas e ligações entre páginas
└── ui/             estrutura geral da aplicação
```

Dentro das funcionalidades, `ui/` contém os ecrãs e elementos visuais, `data/` contém os modelos e o acesso aos dados, e `data/datasource/` contém as fontes de dados quando essa separação é usada.

Os recursos visuais, textos, ícones e configurações Android ficam em `app/src/main/res/`. As dependências e opções de compilação estão definidas em `app/build.gradle.kts`.

Em geral, os ecrãs apresentam a informação e recebem as ações da pessoa. Os ViewModels tratam do estado do ecrã e os repositórios e fontes de dados fazem a ligação aos dados locais ou ao Firebase. A navegação principal usa uma barra inferior com as áreas principais da aplicação.

### Dados guardados no Firestore

Os catálogos partilhados pela aplicação usam coleções principais como `topics`, `subtopics`, `pageSections`, `medications`, `tags` e `procedures`. Estas coleções precisam de ter os dados preparados no Firestore para as respetivas páginas apresentarem conteúdo.

Os dados pessoais ficam dentro do documento da conta, em `users/{uid}`. Exemplos de subcoleções usadas pela app:

- `learningProgress`: progresso nos conteúdos de aprendizagem.
- `savedMedications` e `medicationDoseLogs`: medicamentos guardados e registos das tomas.
- `procedureChecklists`: procedimentos planeados e progresso das checklists.
- `medicationStock`, `healthDiary` e `consultationQuestions`: stock, diário e perguntas para a consulta.

As regras do Firestore devem permitir a leitura dos catálogos e restringir os dados pessoais à conta que lhes pertence.

## O que é necessário para executar a app

### 1. Abrir no Android Studio

Abre a pasta do projeto no Android Studio e deixa-o sincronizar o Gradle. O projeto usa o módulo Android `app`, requer Android SDK 37 para compilar e pode correr em dispositivos com Android 7.0 (API 24) ou superior.

O Android Studio cria ou atualiza `local.properties` com o caminho do Android SDK. Esse caminho depende do computador; mantém o valor que o Android Studio gerar.

### 2. Configurar o Firebase

O Firebase é necessário para iniciar sessão e para carregar conteúdos, medicamentos e procedimentos, além de guardar os dados da conta.

1. Regista no Firebase uma aplicação Android com o identificador `com.example.clarifica`.
2. Ativa **Authentication** e o método de início de sessão com Google.
3. Cria ou ativa o **Cloud Firestore** e configura as regras para permitir a leitura dos conteúdos e o acesso de cada pessoa aos seus próprios dados.
4. Transfere o ficheiro de configuração `google-services.json` e coloca-o em `app/google-services.json`.

O ficheiro `google-services.json` não deve ser partilhado publicamente nem enviado para o repositório. Sem uma configuração Firebase válida, a app pode abrir, mas o início de sessão e os dados online não funcionarão corretamente. As páginas de conteúdo também precisam dos dados de catálogo indicados na secção anterior.

### 3. Preencher `local.properties`

Este ficheiro fica na pasta principal do projeto, ao lado de `settings.gradle.kts`. Está excluído do Git e cada computador deve ter o seu próprio ficheiro.

O Android Studio normalmente preenche `sdk.dir`. Para ativar o assistente de medicamentos em compilações de desenvolvimento, acrescenta `GROQ_API_KEY`:

```properties
sdk.dir=C:\\Users\\O_TEU_UTILIZADOR\\AppData\\Local\\Android\\Sdk
GROQ_API_KEY=COLOCA_AQUI_A_TUA_CHAVE_GROQ
```

Se o Android Studio já tiver criado `sdk.dir`, não substituas o caminho correto do teu computador. Acrescenta apenas a linha `GROQ_API_KEY`.

Sem `GROQ_API_KEY`, o resto da app pode funcionar, mas o assistente de medicamentos não consegue enviar perguntas à Groq. A chave é incluída apenas nas compilações `debug`; nas compilações `release` o projeto deixa este valor vazio. Não publiques uma chave pessoal num repositório ou numa versão pública da aplicação.

O Firebase **não** é configurado através de `local.properties`: usa o ficheiro `app/google-services.json` descrito acima.

## Lembretes de medicamentos

Os lembretes são agendados pelo próprio Android com base na hora local do telemóvel. A app pede as permissões necessárias para notificações e alarmes exatos. O sistema volta a agendar os próximos lembretes quando a app recebe os eventos Android apropriados, como o reinício do telemóvel.

## Serviços e ligação à internet

O início de sessão, o catálogo de conteúdos, medicamentos, procedimentos e os dados associados à conta precisam do Firebase e de ligação à internet. O leitor de rótulos usa a câmara e o reconhecimento de texto do Google ML Kit. O assistente de medicamentos precisa da chave Groq em `local.properties`.

## Nota

O Clarifica é um projeto escolar de apoio à organização e à aprendizagem. As instruções clínicas devem ser confirmadas com os profissionais de saúde que acompanham cada pessoa.

