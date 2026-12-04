# Plano de implementação — máscaras e melhorias dos formulários

## 1. Resultado da análise dos formulários existentes

O projeto utiliza Jetpack Compose, Material 3, Room e Navigation Compose. Os campos com entrada de dados estão concentrados nas telas de login e novo orçamento; a tela inicial possui apenas busca por texto.

### Tela de login/cadastro

- **Usuário:** texto livre, atualmente sem teclado ou validação específica.
- **E-mail:** usa campo de texto sem teclado de e-mail.
- **Senha:** já possui transformação visual para ocultar a senha e botão de visibilidade.

A tela alterna entre login e cadastro. Ao cadastrar, valida apenas campos em branco e consulta duplicidade por usuário/e-mail no repositório. Ao entrar, valida usuário, e-mail e senha no Room.

### Tela de novo orçamento

Campos existentes:

- Nome do cliente: texto.
- Telefone do cliente: atualmente usa `KeyboardType.Phone`, sem máscara.
- E-mail do cliente: atualmente usa `KeyboardType.Email`, sem validação ou máscara.
- Nome do serviço: texto.
- Preço unitário: usa `KeyboardType.Decimal`, mas ainda aceita texto livre. Há limpeza manual de `R$`, espaços e vírgula antes de converter para `Double`.
- Quantidade: usa `KeyboardType.Number`, mas não limita caracteres nem impede valores inválidos durante a digitação.
- Características: texto livre.

O salvamento já separa parcialmente os conceitos por meio da entidade `Cliente`, da entidade `Servico` e da entidade `Orcamento`, porém a implementação atual sempre cria novos cliente e serviço e não reutiliza registros existentes.

### Tela inicial

- Campo de busca por cliente ou serviço: usa texto livre, sem teclado específico, que é adequado como teclado padrão.
- A busca já compara no estado local e o repositório também possui uma consulta por texto no DAO.

### Tela de detalhes

- Não há formulário editável atualmente.
- Exibe telefone apenas de forma indireta ao buscar o cliente pelo nome para abrir o WhatsApp.
- Exibe valores com `String.format`, sem locale brasileiro definido explicitamente.
- O status do pedido é uma atualização por ação, não um campo de entrada.

### Entidades relevantes

- `Cliente`: nome, telefone e e-mail.
- `Servico`: nome, descrição, preço unitário e unidade.
- `Orcamento`: cliente, serviço, quantidade, características, valor e status.
- `Pedido`: data e status.
- `Login`: usuário, e-mail e senha.

Não existem campos reais de CPF ou CEP no projeto. Logo, máscaras de CPF e CEP não devem ser adicionadas sem alteração de escopo. O campo de data de pedido usa o formato `yyyy-MM-dd` no repositório, mas não é digitado pelo usuário; não requer máscara enquanto não houver um formulário de data.

## 2. Máscaras que poderão ser aplicadas

### Obrigatórias/mais adequadas ao fluxo atual

| Campo | Máscara/formatação proposta | Armazenamento | Observação |
|---|---|---:|---|
| Telefone do cliente | `(00) 00000-0000` | Somente dígitos no banco | Aceitar celular de 11 dígitos; opcionalmente permitir 10 dígitos para telefone fixo. |
| Preço unitário | `R$ 0,00`, com separação de milhares | `Double` no Room | O campo exibirá texto formatado, enquanto o estado continuará podendo conter somente dígitos ou um utilitário converterá o texto em centavos. |
| Quantidade | Dígitos inteiros | `Int` no Room | Remover letras, sinais e ponto automático; exigir `> 0`. |
| E-mail do cliente e do login | Sem máscara visual | `String` trim no banco | Validar formato completo e definir teclado de e-mail. |
| Senha | Sem máscara de caracteres além da ocultação visual | `String` atual no Room | Não aplicar máscara numérica nem criar formatação. |

### Não incluir agora

- **CPF:** não existe na entidade nem no formulário.
- **CEP:** explicitamente fora do escopo no PRD e não relacionado ao orçamento ou cliente atual.
- **Data:** o pedido cria a data automaticamente no repositório. Não há campo para o usuário digitar.
- **Cartão, pagamento ou campos relacionados:** fora do escopo.

## 3. Teclados apropriados

- Usuário: `KeyboardType.Text`, `ImeAction.Next`.
- E-mail de login e do cliente: `KeyboardType.Email`, `ImeAction.Next`, preferencialmente `autoCorrect = false`.
- Senha: `KeyboardType.Password`, `ImeAction.Next` ou `Done`, visualização alternativa já existente.
- Telefone: `KeyboardType.Phone` ou `KeyboardType.Number`, com `ImeAction.Next`. Para manter a máscara e os parênteses exibidos sem exigir entrada manual, pode-se usar `KeyboardType.Phone`.
- Preço unitário: `KeyboardType.Decimal`, `ImeAction.Next`.
- Quantidade: `KeyboardType.Number`, `ImeAction.Next`; impedir entrada não numérica antes da atualização do estado.
- Nome, serviço e características: `KeyboardType.Text`, `ImeAction.Next`, exceto características com `ImeAction.Done`.
- Busca: teclado padrão, pois o usuário pode procurar por texto misto e não por apenas números.

A ação do botão de finalizar pode usar `ImeAction.Done` no último campo e avançar o foco nos demais campos por meio de `FocusRequester` ou ordem natural dos composables, sem alterar a navegação geral.

## 4. Preenchimento inteligente e sugestões

### Sugestão de clientes

Criar uma consulta para localizar clientes enquanto o nome é digitado. Ela pode usar um novo método no `ClienteDao`, como uma busca por prefixo/contém em `nome`, `telefone` ou `e-mail`, e expor o resultado ao estado da tela.

Ao selecionar um cliente sugerido:

1. Preencher nome, telefone e e-mail.
2. Manter uma referência local opcional ao cliente escolhido.
3. Evitar criar duplicatas no `salvarOrcamento`.
4. Permitir editar o telefone ou e-mail caso o dado tenha mudado.

Um componente visual reutilizável poderá apresentar sugestões usando `ExposedDropdownMenuBox` ou uma lista limitada abaixo do campo. Deve haver limite de resultados e estado vazio claro para não esconder o formulário.

### Sugestão de serviços

Criar uma consulta no `ServicoDao` por nome ou descrição. Ao selecionar um serviço sugerido:

- Preencher nome do serviço.
- Preencher preço unitário.
- Preencher descrição no campo de características apenas se ele estiver vazio, sem sobrescrever informação digitada pelo usuário.
- Considerar unidade, caso a aplicação passe a utilizá-la.

Como o projeto ainda não tem uma tela própria de cadastro de serviços, as sugestões dependerão dos serviços já criados pelos orçamentos. Deve-se definir como o repositório evita duplicar o mesmo serviço em novos orçamentos.

### Dados já fornecidos anteriormente

- O campo telefone deve continuar como fonte usada pelo WhatsApp.
- Ao buscar pelo nome do cliente no WhatsApp, manter o telefone limpo somente no momento da geração da URI.
- Evitar salvar o telefone já formatado como dígitos, parênteses e traços misturados; formar o texto mascarado apenas na interface.
- O repositório poderá reutilizar o cliente e o serviço encontrados em vez de sempre executar três inserções independentes.

### Autopreenchimento seguro

Não ativar preenchimento automático genérico com dados externos ou senha armazenada em outros aplicativos. Para a senha, manter `PasswordVisualTransformation` e não habilitar sugestões de senha pelo campo. E-mails e nomes podem usar `KeyboardOptions`/sugestões locais, sem persistir dados fora do Room.

## 5. Estratégia de validação

### Validações durante a digitação

- Telefone: aceitar somente dígitos no estado lógico e limitar a 11 caracteres. Exibir erro quando houver menos de 10 dígitos após o usuário sair do campo.
- E-mail: remover espaços nas extremidades; sinalizar formato incompleto após o campo perder o foco ou no envio.
- Quantidade: aceitar apenas dígitos; no máximo um limite razoável definido pela equipe, por exemplo 9 dígitos. Bloquear zero e negativos.
- Preço: aceitar apenas dígitos no valor lógico; representar duas casas decimais; bloquear valor zero e limites excessivos antes do cálculo.
- Nome do cliente, serviço e usuário: bloquear strings vazias após `trim`; definir um limite de caracteres adequado.
- Senha: exigir preenchimento; decidir separadamente se haverá tamanho mínimo sem alterar o usuário administrativo atual antes da aprovação do grupo.

### Validações no envio

- Nome do cliente, telefone e serviço permanecem obrigatórios conforme as mensagens e regras atuais.
- Quantidade deve converter para `Int` e ser maior que zero.
- Preço deve converter de centavos para `Double` sem perder a separação decimal.
- E-mail será validado quando informado ou destacado como obrigatório apenas se a regra de PRD do grupo confirmar isso.
- O login continuará exigindo usuário, e-mail e senha.
- Antes de salvar no Room, o repositório deve voltar a validar dados essenciais para evitar chamadas diretas inválidas.

### Mensagens novas em `strings.xml`

Sugestões de mensagens reutilizáveis:

- Telefone incompleto.
- E-mail inválido.
- Quantidade inválida.
- Preço inválido.
- Número de caracteres excedido.
- Cliente ou serviço não encontrado durante uma ação específica, caso necessário.

Todas as mensagens visíveis devem continuar em `strings.xml`, conforme o `AGENTS.md` e o RNF05.

## 6. Separação entre visualização e persistência

A implementação futura deve preservar o seguinte princípio:

- **Estado exibido:** texto com máscara ou pontuação visual, por exemplo telefone formatado ou preço em reais.
- **Estado lógico:** dígitos/inteiros/decimais sem pontuação visual, por exemplo `11999999999`, quantidade `10` e preço representado como centavos ou `Double`.
- **Persistência:** manter o tipo já definido pelas entidades. Reusar o valor normalizado no repositório.

Para preço, o grupo pode preferir representar a entrada como texto de centavos e converter para `Double` apenas no momento de salvar. Para evitar inconsistências de ponto flutuante no cálculo, o plano mais seguro é centralizar a conversão em uma única classe utilitária e manter o valor final em centavos até o cálculo.

## 7. Componentes reutilizáveis recomendados

### `PrintFlowTextField`

Ampliar o componente existente em `Components.kt` para aceitar, preferencialmente:

- `keyboardOptions`.
- `keyboardActions`.
- `isError` e mensagem de apoio.
- Limite visual de caracteres.
- `singleLine` controlável.

Não duplicar `OutlinedTextField` em novas telas sem necessidade.

### Utilitário de máscara

Criar, por exemplo, um arquivo em `ui/components` ou `ui/format` contendo funções puras:

- Aplicar máscara de telefone.
- Remover máscara de telefone.
- Formatar centavos como real.
- Converter texto monetário em centavos.
- Filtrar somente dígitos.
- Validar e-mail.
- Validar telefone brasileiro.

Não converter diretamente dentro de cada `onValueChange` do formulário para evitar divergências entre telas.

### Componente de campo monetário

Criar um wrapper baseado em `PrintFlowTextField`, mantendo a quantidade de centavos no estado da tela. Isso reduz duplicação quando houver mais de um campo de valor no futuro.

### Sugestões do Room

Criar componentes opcionais para apresentar sugestões de cliente e serviço, evitando acoplamento direto entre Compose e DAO.

## 8. Arquivos provavelmente alterados ou criados

### Prováveis alterações

- `ui/components/Components.kt`: suporte a erro, teclado/ações e, opcionalmente, campos especializados.
- `ui/screens/login/LoginScreen.kt`: teclados de usuário/e-mail/senha, validação de e-mail e mensagens de erro localizadas.
- `ui/screens/budget/BudgetScreen.kt`: máscara de telefone, formatação de preço, quantidade somente numérica, validações e sugestões.
- `ui/screens/home/HomeScreen.kt`: manter teclado padrão e, se necessário, `KeyboardOptions/KeyboardActions` na busca.
- `ui/screens/details/DetailsScreen.kt`: formatar telefone na apresentação se houver, usar formato monetário localizado e `Locale` explícito.
- `data/ClienteDao.kt`: consulta de sugestões e eventualmente busca por nome sem distinção de caixa.
- `data/ServicoDao.kt`: consulta de sugestões por nome/descrição.
- `data/repository/PrintFlowRepository.kt`: normalização, validação central, reutilização de clientes/serviços e busca de sugestões.
- `res/values/strings.xml`: mensagens novas e rótulos de erros, mantendo todo texto visível localizado.
- Arquivos de teste unitário/Instrumented: testes de máscara, conversão monetária e validação.

### Possível criação

- Classe ou objeto utilitário em `ui/format/FieldFormatters.kt`.
- Modelo pequeno de estado de formulário para tela de orçamento ou login, caso o código deixe de ser simples de manter.
- ViewModel para orçamento, somente se a equipe decidir que o estado e as consultas futuras não devem permanecer na tela Composable.

Não criar novas entidades ou tabelas neste escopo, pois não há necessidade de persistir estados mascarados separadamente.

## 9. Ordem recomendada de implementação

1. Mapear e testar o comportamento atual dos formulários, sem mudanças.
2. Criar funções puras de formatação e normalização.
3. Adicionar testes unitários para máscara de telefone, preço, quantidade e e-mail.
4. Evoluir `PrintFlowTextField` com `isError`, ação de teclado e suporte de apoio visual.
5. Aplicar máscaras e teclados na tela de login, sem alterar o fluxo de cadastro/login existente.
6. Aplicar quantidade e preço na tela de orçamento.
7. Aplicar telefone e e-mail na tela de orçamento.
8. Adicionar limites e mensagens de erro em `strings.xml`.
9. Criar consultas de sugestão no Room, inicialmente para clientes e serviços.
10. Integrar sugestões ao formulário sem alterar a persistência existente até serem validadas.
11. Ajustar o repositório para reutilizar cliente/serviço e normalizar dados.
12. Ajustar WhatsApp e detalhes para continuar recebendo números normalizados e exibir valores consistente.
13. Executar testes locais e instrumentados em telas reais.
14. Rever a implementação pela equipe antes da entrega.

## 10. Riscos, impactos e cuidados

- Máscara aplicada com `VisualTransformation` deve manter posição do cursor adequada. Evitar recomputar texto de modo que o cursor “salte” a cada caractere.
- Preço com `Double` pode produzir erros como `0.1 + 0.2`. Preferir `Long` em centavos durante entrada/cálculo ou converter apenas no limite final.
- `String.format` pode variar por locale e pode usar vírgula/ponto diferente. Definir `Locale("pt", "BR")` para os textos em reais.
- Filtrar o telefone no WhatsApp continua necessário; não deixar parênteses ou traços chegarem à URI.
- Alterar telefone ou e-mail para o mesmo cliente pode exigir revisão da regra de duplicidade. A implementação não deve criar registros inconsistentes sem confirmação do usuário.
- Consultas de sugestões sem índice podem afetar pouco o projeto pequeno, mas o banco deve manter limites e consultas simples.
- Sugestões não devem sobrescrever dados já editados pelo usuário.
- Reutilizar cliente ou serviço pode mudar o comportamento atual de inserir novos registros em cada orçamento. Essa alteração precisa ser feita somente após aprovada pela equipe.
- Senhas já cadastradas não devem ser convertidas ou apagadas em uma alteração de login. Não migrar dados sem necessidade.
- CPF e CEP não devem ser adicionados ao banco apenas para cumprir o prompt sem requisitos reais.
- Todas as mudanças devem preservar o fallback de Room e a navegação atual.

## 11. Testes sugeridos

### Testes unitários dos formatadores

- Telefone vazio retorna vazio.
- `11999999999` retorna `(11) 99999-9999`.
- `1133334444` retorna `(11) 3333-4444` ou sinaliza que ainda está incompleto, conforme a regra adotada.
- A remoção da máscara retorna somente dígitos.
- Valor de entrada em centavos retorna corretamente `R$ 12,34`.
- `123456` em centavos retorna `R$ 1.234,56`.
- Conversão inválida não aceita letras, símbolos ou mais de duas casas decimais.
- Quantidade `0`, negativa ou vazia é inválida.

### Testes unitários do repositório/validações

- Campos obrigatórios vazios não executam inserções.
- E-mail inválido é recusado conforme a regra definida.
- Telefone com menos de 10 dígitos não permite salvar.
- Preço maior que zero é salvo.
- Cliente/serviço sugerido não cria duplicata indevida.
- Erro de Room continua retornando `Result.failure` e não fecha o app.

### Testes de tela (instrumentados)

- Login: o campo de e-mail mostra teclado de e-mail e senha permanece oculta.
- Login: mensagem clara aparece para campos vazios e credenciais inválidas.
- Cadastro: formato de e-mail/validação não altera o fluxo existente.
- Novo orçamento: telefone é formatado ao digitar.
- Novo orçamento: preço é exibido em reais sem o usuário digitar separadores manualmente.
- Novo orçamento: quantidade não aceita letras.
- Novo orçamento: campos inválidos não permitem salvar e não apagam os dados já digitados.
- Sugestão de cliente: seleção preenche nome, telefone e e-mail.
- Sugestão de serviço: seleção preenche nome e preço sem apagar características digitadas pelo usuário.
- Detalhes: WhatsApp recebe telefone normalizado e mensagem preenchida.
- Detalhes: WhatsApp indisponível mantém a tela e exibe erro localizado.
- Persistência: fechar e abrir o app mantém cliente, serviço e orçamento com dados consistentes.

### Testes de regressão

- A navegação atual continua funcionando.
- Login administrativo existente continua funcionando.
- Cálculo de quantidade × preço unitário permanece correto.
- Aprovação continua criando pedido e atualizando status.
- Busca da tela inicial continua filtrando por cliente e serviço.
- Nenhum texto novo fica escrito diretamente no código.

## 12. Critério de conclusão deste planejamento

A etapa de implementação só deverá começar após a equipe aprovar:

- Se telefone aceita 10 ou 11 dígitos.
- O formato monetário de entrada.
- Se e-mail é obrigatório no orçamento.
- Se a sugestão pode reutilizar clientes/serviços existentes.
- Limites mínimos de senha e tamanho dos campos.

Sem essas decisões, o plano mantém a máscara de telefone como principal melhoria comprovável e evita alterar regras que não estão documentadas no PRD.

