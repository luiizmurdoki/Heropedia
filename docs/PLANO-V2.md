# Heropedia 2.0: análise e plano

Estado: design B (Cinema) escolhido e app reescrito. Faltam os pôsteres (servidor publicado com as chaves) e as capas de quadrinhos.

O que mudou em relação à proposta:

- Favoritos e progresso ficam no DataStore e o cache em arquivos JSON; o Room não foi necessário.
- `core/network` e `core/database` viraram um módulo só, `core/data`.
- A trilha usa filmes e séries com ID do TMDB, jogos com ID do IGDB e quadrinhos cadastrados no Wikidata.

## O que o app faz hoje

Três telas (boas-vindas, busca, ficha), MVP com XML e MVP (Model View Presenter), usando a superheroapi.

## Problemas encontrados (leitura do código; o app não foi compilado)

| Onde | Problema |
|---|---|
| Build | `jcenter()`, `kotlin-android-extensions`, Kotlin 1.3 e AGP 4.1: não compila num Android Studio atual |
| Loja | `applicationId` é `com.example.herography` (o Google Play recusa `com.example`); `targetSdk` 29 (o Play exige 36) |
| Segurança | Token da API escrito no código |
| Imagens | As URLs da superheroapi (superherodb.com) responderam 403 num teste fora do app |
| Busca | Erro HTTP sem corpo não mostra mensagem; o nome vai na URL sem codificar |
| Estado | Sem ViewModel: a busca se perde ao girar a tela; o diálogo de carregamento pode vazar a janela |
| Ficha | Listas aparecem como `[a, b]`; alinhamento aparece em inglês |
| Lottie | A biblioteca e dois JSON estão no projeto, mas nenhuma tela usa |
| Sobras | RxJava, Glide junto com Picasso, MockWebServer no app final, testes só de exemplo |

## Arquitetura proposta

- Kotlin 2.5, Jetpack Compose com Material 3, uma Activity, Navigation 3
- Fluxo de dados em um só sentido: ViewModel + StateFlow, um estado por tela
- Camadas `data` / `domain` / `ui`, com Hilt para injeção
- Retrofit 3 + kotlinx.serialization, Coil 3, Room (favoritos e cache), Lottie Compose 6.7
- Módulos: `app`, `core/{model,network,database,designsystem}`, `feature/{home,personagem,arena,colecao}`
- `minSdk` 26, `targetSdk` 36
- Testes de ViewModel e repositório desde a primeira tela

## Dados

| Conteúdo | Fonte | Observação |
|---|---|---|
| Personagem e poderes | akabab/superhero-api | 563 personagens, imagens carregaram no teste, base estática em inglês |
| Ligação personagem → obras | Wikidata | Teste com Batman: 34 filmes, 13 séries, 31 jogos com ID de TMDB ou IGDB |
| Pôster, ano, nota | TMDB | Não tem busca por personagem. Uso comercial exige acordo |
| Jogos | IGDB | Exige credencial da Twitch, que fica só no servidor |
| Quadrinhos | Comic Vine | Tem edições por personagem. Somente uso não comercial, com link de volta |

Um servidor pequeno (por exemplo, Supabase Edge Functions) guarda as chaves, junta as fontes e faz cache. Nenhuma chave vai no APK.

## Etapas

- [x] Base nova: Gradle atual, Compose, design Cinema
- [x] Busca e ficha com os dados de personagem
- [x] Arena e trilha do personagem
- [x] Animações Lottie próprias (`tools/lottie/gerar.py`)
- [x] Código do servidor de pôsteres
- [ ] Publicar o servidor com as chaves
- [ ] Capas de quadrinhos
- [x] Fichas em português: tradução própria e resumos da Wikipédia (`tools/fichas`)
- [ ] Preparação para a loja: assinatura, política de privacidade, créditos do TMDB e do IGDB

## Ideias

- **Trilha do personagem**: filmes, jogos e HQs em ordem, com "já vi / já joguei / já li" e sugestão de por onde começar
- **Arena**: duelo por atributos, com voto, duelo do dia e cartão para compartilhar

## Antes de publicar

Imagens e nomes de personagens são protegidos. O app precisa creditar as fontes e deixar claro que não é oficial.
