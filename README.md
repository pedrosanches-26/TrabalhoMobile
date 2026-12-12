# 🍽️ Prato da Semana

Aplicativo Android para **planejar as refeições da semana**. A pessoa busca receitas, vê os ingredientes e o modo
de preparo, agenda a receita em um dia da semana e acompanha o plano, que fica salvo no aparelho.

Toda a interface é feita em **Jetpack Compose**, em uma única `Activity`, com navegação pelo **Navigation 3**.

---

## ✅ Pré-requisitos (versões exatas)

| Ferramenta | Versão |
|---|---|
| **Android Studio** | **Quail 2 (2026.1.2) ou mais novo**. É a primeira versão compatível com o AGP 9.3 usado no projeto, conforme a [tabela oficial de compatibilidade](https://developer.android.com/build/releases/about-agp#android_gradle_plugin_and_android_studio_compatibility). |
| **JDK** (para rodar o Gradle) | **JDK 17, 21 ou 25**. A compilação, os testes e o lint foram executados com essas três versões no GitHub Actions. No Android Studio, é o JDK escolhido em *Settings ▸ Build, Execution, Deployment ▸ Build Tools ▸ Gradle ▸ Gradle JDK*. |
| **Android SDK** | **SDK Platform 37** (`compileSdk = 37`). O Android Studio oferece a instalação durante o *Gradle Sync*, caso ainda não esteja instalada. |
| **Aparelho ou emulador** | **Android 8.0 (API 26) ou superior**, **com acesso à internet** (as receitas vêm de uma API). |

O Gradle (9.5.0) é baixado automaticamente pelo *Gradle Wrapper* na primeira execução; não é preciso instalá-lo.

> **Nenhuma chave de API, senha ou arquivo extra é necessário.** A API usada ([DummyJSON](https://dummyjson.com/docs/recipes))
> é pública e não exige autenticação.

---

## ▶️ Como compilar e executar

### Pelo Android Studio
1. Clone o repositório:
   ```bash
   git clone https://github.com/pedrosanches-26/TrabalhoMobile.git
   ```
2. No Android Studio, use *File ▸ Open* e selecione a **pasta raiz** do repositório (`TrabalhoMobile`).
3. Aguarde o *Gradle Sync* terminar (na primeira vez, o Gradle e as dependências são baixados).
4. Escolha a configuração **app**, selecione um emulador ou aparelho (API 26+) e clique em ▶ **Run**.

### Pela linha de comando
Com o Android SDK instalado e indicado pela variável `ANDROID_HOME` (ou por `sdk.dir` no arquivo `local.properties`):

```bash
./gradlew installDebug                # compila e instala no emulador/aparelho conectado
./gradlew testDebugUnitTest           # testes unitários (não precisam de emulador)
./gradlew connectedDebugAndroidTest   # testes de interface no emulador/aparelho (usam a API real)
./gradlew lintDebug                   # análise do lint (relatório em app/build/reports/)
```
No Windows, use `gradlew.bat` no lugar de `./gradlew`.

---

## 🎯 Objetivo e fluxo do aplicativo

Ajudar quem quer se organizar na cozinha: **descobrir receitas → conferir os ingredientes → agendar no dia certo →
acompanhar o plano da semana**.

| Tela | O que faz |
|---|---|
| **1. Receitas** | Busca receitas na API (enquanto a pessoa digita) e mostra o resultado em uma `LazyColumn`. |
| **2. Detalhes** | Mostra foto, origem, tempo, nota, porções, ingredientes e modo de preparo. Botão **Agendar**. |
| **3. Agendar refeição** | Formulário com dia da semana, porções e observação, com validação e mensagens por campo. |
| **4. Meu plano da semana** | Lista as refeições agrupadas por dia (segunda a domingo). Permite remover, com opção **Desfazer**. |

Fluxo completo: **buscar** (API) → **ver detalhes** (API) → **agendar** (formulário) → **salvar** no aparelho →
**ver o plano**, que continua salvo depois de fechar e abrir o app.

**Tudo aparece em português.** A API DummyJSON só tem receitas em inglês, então o app leva junto a tradução das
50 receitas (`app/src/main/assets/receitas_pt.json`). A camada `data` busca os dados na API e troca nome,
ingredientes, modo de preparo, origem e dificuldade pelos textos em português. A busca aceita português, sem
diferenciar maiúsculas e acentos: experimente *pizza*, *frango*, *salada*, *macarrao*…

---

## 🧱 Arquitetura

```
ui (telas Compose)  ──▶  ViewModel (UiState em StateFlow)  ──▶  domain (modelos + interfaces de repositório)
                                                                          ▲
                                       data (implementações) ─────────────┘
                                         ├─ remote: Retrofit + kotlinx.serialization (API DummyJSON)
                                         └─ local:  DataStore com arquivo JSON (plano da semana)
                                                    + traduções em português (assets/receitas_pt.json)
```

- **`domain`**: modelos (`Recipe`, `RecipeSummary`, `PlannedMeal`, `WeekDay`, `DataError`) e interfaces dos repositórios.
  É Kotlin puro: **não depende de Android, de JSON nem da interface**.
- **`data`**: DTOs `@Serializable` da API (`RecipeDto`), registros `@Serializable` salvos em disco (`MealPlanRecord`),
  as traduções (`RecipeTranslations`) e os **mapeadores** que convertem tudo para o domínio, já em português. Os DTOs nunca saem da camada de dados.
- **`ui`**: telas, `ViewModel`s e estados de tela. Cada tela recebe um `UiState` e envia eventos ao `ViewModel`
  (**fluxo unidirecional de dados**).
- **`di/AppContainer`**: injeção de dependências manual. Cria as dependências uma vez e entrega as interfaces.
- **Navegação**: as rotas carregam **apenas o id da receita**; cada tela busca o que precisa pelo repositório.

---

## 📋 Onde cada item da avaliação é atendido

| Item | Onde está |
|---|---|
| Pelo menos 3 telas em Compose, sem layouts XML | 4 telas em `ui/recipes`, `ui/detail`, `ui/planform` e `ui/plan`. Não há nenhum layout XML. |
| Lista com `LazyColumn`/`LazyRow` | `RecipeListScreen` (resultados), `MealPlanScreen` (plano agrupado por dia) e `RecipeDetailScreen`. |
| `ViewModel` para estado e ações | `RecipeListViewModel`, `RecipeDetailViewModel`, `PlanFormViewModel` e `MealPlanViewModel`, com `StateFlow` e `collectAsStateWithLifecycle`. |
| Operação assíncrona com coroutines | Chamadas à API em `DefaultRecipeRepository` (`suspend` + `withContext(Dispatchers.IO)`). A busca tem *debounce* e cancela a busca anterior (`searchJob?.cancel()`). Leitura e gravação do plano no DataStore. |
| Feedback para cada estado | `LoadingState`, `ErrorState` (com **Tentar novamente**), `EmptyState` e conteúdo, em `ui/common/StateViews.kt`. Usados nas 4 telas, com mensagens diferentes para sem internet, não encontrado e erro inesperado. |
| Navigation 3 em uma única `Activity` | `MainActivity` (única Activity), `ui/navigation/Routes.kt` (rotas `@Serializable` que implementam `NavKey`) e `AppNavigation.kt` (`rememberNavBackStack`, `NavDisplay`, `entryProvider`, ViewModel por entrada). |
| Valores opcionais (`String?`, `Int?`) | Campos opcionais da API (`cuisine`, `prepTimeMinutes`, `rating`, `imageUrl`, `servings`…) viram `null` nos mapeadores e a UI mostra um texto padrão (`ui/common/RecipeFormat.kt`). A observação do plano é `String?`, e o dia ainda não escolhido no formulário é `WeekDay?`. |
| `kotlinx.serialization` | Desserialização do JSON da API (`data/remote/RecipeDtos.kt` + conversor do Retrofit). Serialização e desserialização do plano salvo (`data/local/MealPlanSerializer.kt`). Leitura das traduções (`data/local/RecipeTranslations.kt`). Rotas da navegação `@Serializable`. |
| Dados sensíveis fora do repositório | O projeto não usa chave, senha nem token. `.gitignore` bloqueia `local.properties`, `secrets.properties`, `.env` e chaves de assinatura. |
| Dados sensíveis fora dos logs | O app não escreve nada no Logcat (não há `Log.*` nem `println`) e o OkHttp não tem interceptor de log, então URLs e respostas não são registradas. |

Também há:
- **Testes unitários** dos mapeadores, do validador do formulário e dos ViewModels, com repositórios *fake*.
- **Testes de interface** que percorrem o fluxo completo no emulador.
- **Animações** nas trocas de estado (`AnimatedContent`).
- **Acessibilidade**: descrições nos ícones e imagens, títulos marcados como *heading*, erros anunciados pelo leitor de tela, paleta com contraste adequado e suporte a tema escuro.

---

## 📚 Bibliotecas externas

| Biblioteca | Para que é usada |
|---|---|
| **Jetpack Compose (BOM) + Material 3** | Toda a interface e os componentes visuais. |
| **Material Icons (core)** | Ícones das telas (busca, voltar, remover etc.). |
| **Activity Compose** | `setContent` e *edge-to-edge* na `MainActivity`. |
| **Navigation 3** (`navigation3-runtime`, `navigation3-ui`) | Navegação com rotas (`NavKey`), *back stack* e `NavDisplay`. |
| **Lifecycle** (`viewmodel-compose`, `runtime-compose`, `viewmodel-navigation3`) | `ViewModel`, coleta de `StateFlow` respeitando o ciclo de vida e um ViewModel para cada tela da pilha. |
| **Kotlin Coroutines** | Operações assíncronas e `Flow`. |
| **kotlinx.serialization (JSON)** | Conversão entre JSON e classes Kotlin (API, arquivo do plano e rotas). |
| **Retrofit + converter kotlinx.serialization** | Cliente HTTP da API DummyJSON. |
| **OkHttp** | Conexões HTTP do Retrofit e do Coil (com *timeouts* configurados). |
| **DataStore** | Persistência do plano da semana em um arquivo JSON, exposto como `Flow`. |
| **Coil 3** (`coil-compose`, `coil-network-okhttp`) | Carregamento das fotos das receitas. |
| **AndroidX Core KTX** | Extensões Kotlin do Android. |
| **JUnit 4, kotlinx-coroutines-test** | Testes unitários. |
| **Compose UI Test, AndroidX Test** | Testes de interface no emulador. |

---

## 🔧 Versões e por que algumas estão fixadas

| Item | Versão |
|---|---|
| Gradle | 9.5.0 (via wrapper) |
| Android Gradle Plugin (AGP) | 9.3.3 |
| Kotlin | 2.2.10 (embutido no AGP 9.3) |
| `compileSdk` / `targetSdk` / `minSdk` | 37 / 37 / 26 |

- O **AGP 9.3** e o **Gradle 9.5.0** são os mesmos do projeto de referência da disciplina (AC322B_MediaTracker), o que
  garante compatibilidade com o mesmo Android Studio. O AGP 9.4 e o 9.5 exigiriam o Gradle 9.6 e um Android Studio
  mais novo (Quail 4 ou Rabbit).
- O AGP 9.3 traz o **Kotlin 2.2.10**, que só lê bibliotecas compiladas até o Kotlin 2.3. Por isso o **kotlinx-serialization**
  (1.11.0) e o **Coil** (3.4.0) estão nas últimas versões compatíveis com esse Kotlin. O **Compose BOM** (2026.09.00) é o
  último que funciona com `compileSdk` 37. Os demais estão nas versões mais recentes.
- O arquivo `app/lint.xml` documenta essas escolhas e silencia **somente** os avisos de "versão mais nova disponível"
  dessas bibliotecas. Com isso, `./gradlew lintDebug` termina com **"No issues found"**.
