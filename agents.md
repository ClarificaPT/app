# Clarifica — Guia de trabalho para o próximo chat

## 1. Contexto do projeto

O Clarifica é uma aplicação Android desenvolvida como projeto escolar para a ULS de Barcelos/Esposende.

A aplicação destina-se ao público geral, incluindo pessoas idosas, pessoas com dificuldades de leitura e utilizadores com pouca experiência tecnológica.

## 2. Arquitetura

- Kotlin e Jetpack Compose.
- Clean Architecture.
- MVVM.
- Dagger Hilt para injeção de dependências.
- Firebase Authentication e Cloud Firestore.
- Organizar o código por funcionalidades (`features`).
- Separar UI, ViewModel, repositórios e fontes de dados.
- Manter os modelos de dados separados dos componentes Compose.
- Evitar ficheiros enormes. Extrair componentes quando fizer sentido.
- Reutilizar os componentes existentes antes de criar novos.
- A UI comunica com o ViewModel. O acesso ao Firebase passa pela camada de dados.
- Persistir os dados do utilizador no Firebase quando forem dados da conta.

## 3. Estrutura do projeto

Manter a organização existente, seguindo este padrão:

    com.example.clarifica/
      core/
        ui/
          components/
          theme/
        data/
        result/
      features/
        learn/
          data/
          ui/
        medications/
          data/
            datasource/
          ui/
      navigation/
      ui/

Consultar os ficheiros reais antes de alterar a estrutura.

## 4. Design e acessibilidade

Estas regras são prioritárias em todas as páginas.

- Textos grandes e fáceis de ler.
- Usar tamanhos de texto adequados ao conteúdo e respeitar a escala de letra do Android.
- Botões grandes, com áreas de toque confortáveis.
- Contraste elevado entre texto e fundo.
- Nunca usar texto branco sobre fundos claros.
- Usar as cores definidas no tema da aplicação.
- Evitar cores roxas inesperadas nos botões.
- Usar principalmente os verdes do tema.
- Evitar excesso de cartões, caixas e containers.
- Evitar títulos repetidos.
- Evitar grandes blocos de texto quando uma apresentação simples funciona.
- Manter a interface limpa, moderna e consistente.
- Ter atenção aos idosos e a pessoas com dificuldades motoras ou visuais.
- Fornecer descrições acessíveis aos ícones interativos.
- Não depender apenas da cor para comunicar estados.
- Garantir que o conteúdo não fica escondido pela barra de navegação do telemóvel.

## 5. Componentes e navegação

- As páginas principais usam `MainPageLayout`.
- As subpáginas usam o `SubpageLayout` partilhado.
- Manter o mesmo design nas páginas de detalhes, pesquisa e seleção.
- Evitar criar layouts específicos de uma funcionalidade quando existe um layout partilhado.
- Preservar a navegação ao voltar de uma página.
- Atualizar os dados ao regressar às listas.
- Evitar margens duplicadas e sobreposição de barras inferiores.

## 6. Bottom sheets

- Seguir o design dos sheets já existentes.
- Usar títulos claros, espaçamento consistente e botões grandes.
- Em fluxos com vários passos, mostrar um passo de cada vez.
- Manter os botões Anterior e Seguinte visíveis no fundo.
- Permitir deslocar o conteúdo quando necessário.
- Validar os dados antes de avançar.
- Preservar os valores ao voltar ao passo anterior.
- Abrir o sheet suficientemente expandido para os botões ficarem visíveis.
- Usar as cores do tema nos botões e estados selecionados.

## 7. Funcionalidade Learn

- A página Learn apresenta Continuar, Temas e Em destaque.
- Cada secção tem Ver todos, com navegação para uma página própria.
- Mostrar progresso e número de etapas dos subtopics.
- Permitir refazer conteúdos concluídos.
- A pesquisa deve encontrar temas e subtopics.
- Usar skeletons durante o carregamento.
- O conteúdo de um subtopic apresenta uma secção de cada vez.
- Guardar o progresso e as respostas do utilizador.
- Cada pergunta de um quiz pode corresponder a uma etapa.
- Uma checklist só permite avançar quando todos os itens obrigatórios estão marcados.
- Suportar os tipos de secção do Firestore.

Tipos de secção existentes

- RICH_TEXT
- VIDEO
- IMAGE
- FILE_DOWNLOAD
- ALERT_BOX
- EMERGENCY_CTA
- CHECKLIST
- STEP_BY_STEP
- MYTH_VS_FACT
- FAQ
- QUIZ

Os dados podem estar em `textModule`, `mediaModule`, `alertModule`, `items` ou `quiz`. Consultar o formato real antes de alterar o parser.

## 8. Funcionalidade de medicação

- A página principal mostra os medicamentos guardados pelo utilizador.
- Cada medicamento apresenta o ícone e a cor escolhidos.
- Mostrar nome, apresentação e resumo dos dias de toma.
- Compactar horários extensos.
- Permitir editar, remover e reordenar medicamentos.
- Pedir confirmação antes de remover um medicamento.
- Guardar a ordem e os dados no Firestore.
- Permitir procurar medicamentos no catálogo e ler códigos de barras.
- Permitir adicionar medicamentos manualmente.
- Não bloquear o catálogo apenas por `isPublished` ser falso no ambiente atual.

### Configuração de medicamentos

- `ConfigureMedicationScheduleSheet` contém o fluxo de horário, ícone, cores e revisão.
- `AddMedicationSheet` permite também introduzir os dados básicos de medicamentos manuais.
- O modo `DETAILS` começa pelo nome, tipo e força.
- O modo `SCHEDULE` começa diretamente no horário.
- Importação e edição devem começar no horário.
- A criação manual deve permitir preencher os dados antes de configurar as tomas.
- Reutilizar o mesmo padrão visual em todos os passos.
- Garantir que os dados introduzidos chegam ao objeto guardado no Firestore.

### Horários

- Permitir todos os dias ou dias específicos.
- Permitir vários horários por dia.
- Permitir grupos de dias com horários diferentes.
- Permitir configurar a quantidade e unidade de cada toma.
- Usar seletores de hora fáceis de utilizar.
- Manter os valores editados legíveis.
- Guardar os dados da conta no Firestore.

## 9. Regras para alterações de código

- Ler os ficheiros envolvidos antes de editar.
- Verificar os componentes e modelos existentes.
- Respeitar os nomes e padrões usados no projeto.
- Atualizar todos os locais que chamam uma função quando a assinatura muda.
- Evitar duplicação desnecessária.
- Preservar alterações do utilizador.
- Não alterar funcionalidades sem relação com o pedido.
- Resolver erros de imports e referências antes de concluir.
- Nunca afirmar que a aplicação compilou se a compilação não foi executada.
- Quando a compilação falhar, indicar o erro concreto.
- O ambiente anterior apresentou problemas com Java e JAVA_HOME.

## 10. Como colaborar comigo

- Responder em português de Portugal.
- Comunicar de forma direta e simples.
- Quando pedir uma alteração, implementar no projeto.
- Não pedir confirmação para alterações normais dentro do pedido.
- Explicar brevemente o que mudou.
- Manter o design que já foi aprovado.
- Se eu enviar imagens, analisar a estrutura visual e os passos apresentados.
- Prestar especial atenção às diferenças entre os dados do catálogo e os dados introduzidos manualmente.
- Não repetir soluções anteriores que eu tenha revertido.
  - Se eu pedir um componente específico, respeitar essa estrutura.