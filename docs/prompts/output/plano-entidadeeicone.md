Arquivos encontrados que já atendem parte da solicitação
strings.xml

Já define app_name = Print-Flow.
Provavelmente não precisará de alteração.
AndroidManifest.xml

Já usa @string/app_name, @mipmap/ic_launcher e @mipmap/ic_launcher_round.
Necessita apontar para o novo tema personalizado.
Atualmente utiliza Theme.Projetofinalprintflow, nome derivado do modelo padrão.
themes.xml

Contém apenas o tema básico Theme.Projetofinalprintflow.
Precisará ser renomeado ou atualizado para o tema próprio do aplicativo.
colors.xml

Contém a paleta roxa e verde padrão do Android Studio.
Será necessário substituir a paleta por cores da identidade Print-Flow.
Color.kt

Já contém as cores usadas pelo Jetpack Compose:
PrimaryPink = #D10056
PrimaryBlue = #007DCC
SecondaryYellow = #FFB900
Será necessário verificar a sincronização com colors.xml.
Theme.kt

Usa PrimaryPink como cor principal.
Atualmente permite cores dinâmicas do Android 12+, podendo substituir a identidade do app.
Será necessário desativar esse comportamento ou deixar claro que o tema próprio deve prevalecer.
Arquivos modificados durante a implementação
strings.xml
Confirmar ou manter o nome Print-Flow.
Nenhum texto adicional deve ser criado diretamente em código Kotlin.
colors.xml
Remover:
purple_200
purple_500
purple_700
teal_200
teal_700
Criar a cor principal do app, preferencialmente baseada no valor já utilizado:
Primária: #D10056
Azul opcional: #007DCC
Amarelo opcional: #FFB900
themes.xml
Criar um tema com nome próprio do Print-Flow, por exemplo Theme.PrintFlow.
Configurar o tema claro e a barra superior sem interferir no funcionamento do Compose.
Associar recursos como fundo e cor da janela à nova paleta.
AndroidManifest.xml
Substituir Theme.Projetofinalprintflow por Theme.PrintFlow.
Essa alteração deve ser feita tanto no <application> quanto na <activity>.
Manter @string/app_name, @mipmap/ic_launcher e @mipmap/ic_launcher_round.
Theme.kt
Sincronizar as cores Compose com as cores da identidade.
Desativar dynamicColor ou removê-la do esquema atual para evitar que o sistema substitua o rosa pelo tema dinâmico do usuário.
Preservar os esquemas claro e escuro já existentes.
Arquivos do ícone existentes
O Image Asset Studio poderá modificar/criar:

ic_launcher_background.xml
ic_launcher_foreground.xml
ic_launcher.xml
ic_launcher_round.xml
Ícones legacy em:
mipmap-mdpi
mipmap-hdpi
mipmap-xhdpi
mipmap-xxhdpi
mipmap-xxxhdpi
Esses arquivos substituem os recursos Android padrão existentes.

Arquivos a serem criados
loja/
loja/icone-512.png
O diretório loja/ ainda não existe na estrutura atual.

Existe o arquivo appicon.png na raiz do projeto, mas ele possui 1254×1254. Ele poderá ser utilizado como fonte visual, porém deverá ser exportado novamente como PNG exato de 512×512 em loja/icone-512.png.

Possíveis problemas e dependências
A cor principal está atualmente duplicada entre Color.kt e colors.xml; a implementação deverá manter os valores sincronizados.
O tema Compose com cores dinâmicas pode sobrescrever a identidade visual em Android 12 ou superior.
O ícone atual contém recursos padrão, inclusive um fundo verde semelhante ao projeto Android padrão.
O PNG existente não possui o tamanho exigido pela loja.
build.gradle.kts usa applicationId = br.edu.ifpe.projeto_final_print_flow, enquanto o PRD menciona br.edu.ifpe.printflow.
O applicationId não faz parte desta solicitação e não será alterado agora para evitar uma mudança fora do escopo.
Há mudanças locais não relacionadas no repositório, incluindo arquivos de documentação não rastreados ou excluídos. Elas não devem ser sobrescritas durante esta tarefa.
Sequência recomendada
Confirmar #D10056 como cor principal, seguindo o tema Compose atual.
Remover a paleta roxa e verde padrão de colors.xml.
Adicionar a identidade de cores de Print-Flow.
Atualizar o tema XML em themes.xml.
Fazer o AndroidManifest.xml apontar para o novo tema.
Sincronizar Theme.kt e desativar a cor dinâmica.
Abrir o projeto no Android Studio.
Entrar em res → New → Image Asset → Launcher Icons Adaptive and Legacy.
Selecionar o desenho ou a arte existente do Print-Flow como imagem de origem.
Gerar os ícones adaptativos, redondos e legacy em todas as densidades.
Exportar o PNG exato de 512×512.
Criar a pasta loja/ e salvar loja/icone-512.png.
Executar Gradle Sync e compilar o aplicativo.
Instalar em um emulador ou dispositivo e conferir nome, ícone, tema e funcionamento das telas existentes.


