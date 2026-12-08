# Planejamento de implementação de máscaras e melhorias nos campos de formulário

Analise o projeto atual e crie um **plano detalhado para implementar máscaras, teclados apropriados e preenchimento inteligente nos campos dos formulários do aplicativo**.

## Objetivo

Melhorar a experiência do usuário ao preencher formulários, tornando a entrada de dados mais fácil, rápida, intuitiva e padronizada, reduzindo erros de digitação e facilitando o preenchimento das informações.

## O que deve ser analisado e planejado

### 1. Máscaras nos campos
Identifique os campos que precisam de máscaras de formatação, como:

- CPF: `000.000.000-00`
- Telefone: `(00) 00000-0000`
- CEP: `00000-000`
- Valores monetários: formatação automática para reais (R$)
- Datas: formato adequado, caso existam campos de data

Analise quais campos do aplicativo realmente precisam dessas máscaras, considerando os formulários já existentes.

### 2. Teclados apropriados
Planeje a implementação de teclados específicos para cada tipo de campo, por exemplo:

- Campos de telefone, CPF, CEP e valores numéricos: teclado numérico.
- E-mail: teclado com opções facilitadas para digitação de e-mail.
- Campos de texto: teclado padrão.
- Campos de senha: teclado adequado e recursos de segurança.

O teclado deve ser definido de acordo com o tipo de informação que o usuário precisa inserir.

### 3. Preenchimento inteligente e sugestões
Analise possibilidades para facilitar o preenchimento dos campos, como:

- Completar ou sugerir informações enquanto o usuário digita.
- Formatação automática dos dados, sem que o usuário precise inserir pontos, traços, parênteses ou outros caracteres manualmente.
- Sugestões de dados já cadastrados, quando fizer sentido e sem comprometer a consistência.
- Autopreenchimento de informações que possam ser recuperadas de outros dados já existentes no aplicativo.
- Evitar que o usuário precise digitar novamente informações que já foram fornecidas anteriormente.

### 4. Validação dos dados
Planeje como os dados poderiam ser validados durante a digitação ou ao enviar o formulário, incluindo:

- Verificação do formato correto.
- Limite de caracteres.
- Campos obrigatórios.
- Prevenção de entradas inválidas.
- Mensagens de erro claras e amigáveis.
- Separação entre o valor exibido com máscara e o valor armazenado no banco de dados, quando necessário.

## Restrições técnicas

- Considere a arquitetura e as tecnologias já utilizadas no projeto.
- Mantenha a compatibilidade com Kotlin, Jetpack Compose e Material 3.
- Evite adicionar bibliotecas ou dependências desnecessárias.
- Preserve o funcionamento atual dos formulários, banco de dados, ViewModels e demais funcionalidades.
- Priorize soluções nativas do Android e do Jetpack Compose, sempre que possível.
- Considere reutilizar componentes para evitar implementações repetidas de máscaras em diferentes telas.
- Mande o arquivo do plano para a pasta output

## Resultado esperado

Crie um plano de implementação organizado por etapas, contendo:

1. Análise dos formulários e campos existentes.
2. Identificação de quais campos receberão máscaras.
3. Definição do tipo de teclado de cada campo.
4. Estratégia para preenchimento inteligente e sugestões.
5. Estratégia de validação.
6. Componentes que poderão ser reutilizados.
7. Arquivos que provavelmente precisarão ser alterados ou criados.
8. Ordem recomendada de implementação.
9. Possíveis riscos, impactos e cuidados para não quebrar funcionalidades existentes.
10. Sugestões de testes para verificar o funcionamento.

**Importante: neste momento, NÃO execute nenhuma implementação. Não altere, crie, exclua ou modifique arquivos. Não escreva código no projeto. Apenas analise o código existente e apresente um plano detalhado de implementação para que eu possa revisá-lo e aprová-lo antes de qualquer alteração.**
