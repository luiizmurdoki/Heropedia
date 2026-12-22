# Heropedia

App Android para descobrir heróis e vilões: ficha com poderes, a trilha de filmes, séries, games e HQs em que cada um aparece, e uma arena para colocá-los frente a frente.

## O que tem

- **Início**: um personagem em destaque por dia e os mais famosos
- **Explorar**: busca entre 563 personagens pelo nome original ou brasileiro, nome civil ou apelido
- **Ficha**: gráfico de poderes, resumo e dados em português
- **Trilha do personagem**: as obras ano a ano, com "já vi / já joguei / já li", "você está aqui" e sinopse escondida para evitar spoiler
- **Arena**: duelo por atributos, com aposta e compartilhamento
- **Coleção**: favoritos, guardados só no aparelho

## Tecnologias

Kotlin, Jetpack Compose, Navigation 3, Hilt, Coroutines e Flow, Retrofit, DataStore, Coil e Lottie.

```
app                 navegação e tema da janela
core/model          modelos e regras puras (trilha, duelo, busca)
core/data           rede, cache em arquivo e preferências
core/designsystem   cores, fonte, componentes, animações e textos
feature/*           home (início e explorar), character, arena, collection
supabase/functions  servidor opcional de pôsteres
tools/lottie        gerador das animações
tools/fichas        tradução das fichas e resumos da Wikipédia
```

## Rodar

Precisa de JDK 21 e do Android SDK 37.2.

```bash
./gradlew :app:installDebug
```

Testes:

```bash
./gradlew :core:model:test testDebugUnitTest
```

```bash
node --test supabase/functions/posters/posters.test.ts
```

## Pôsteres, notas e sinopses (opcional)

Sem servidor, cada obra aparece com uma capa desenhada pelo app. Para usar as imagens do TMDB e do IGDB, publique a função, que guarda as chaves fora do APK:

1. Cadastre os segredos `TMDB_READ_TOKEN`, `TWITCH_CLIENT_ID` e `TWITCH_CLIENT_SECRET` no projeto do Supabase.
2. Publique com `supabase functions deploy posters --no-verify-jwt`.
3. Em `~/.gradle/gradle.properties`, defina `HEROPEDIA_SERVER_URL=https://SEU_PROJETO.supabase.co/functions/v1`.

## Fichas em português

A base de personagens é em inglês. O app leva junto `core/data/src/main/assets/fichas-pt.json`, com a tradução e os resumos. Para refazer o arquivo, a partir de `tools/fichas`:

```bash
curl -o all.json https://cdn.jsdelivr.net/gh/akabab/superhero-api@0.3.0/api/all.json
```

```bash
python3 biografias.py biografias.json
```

```bash
python3 traduzir.py all.json biografias.json ../../core/data/src/main/assets/fichas-pt.json
```

Os nomes brasileiros ficam em `nomes.json` e o artigo de cada personagem, em `artigos.json`.

## Fontes

- Personagens: [superhero-api](https://github.com/akabab/superhero-api)
- Resumos: [Wikipédia em português](https://pt.wikipedia.org) (CC BY-SA 4.0), com link para o artigo em cada ficha
- Obras: [Wikidata](https://www.wikidata.org) (CC0)
- Fonte Sora: SIL Open Font License

App não oficial. Personagens e imagens pertencem aos seus donos.

## Versão 1

O MVP original, em XML e MVP, está no histórico do Git.

![Telas da versão 1](docs/img/v1-banner.png)

## Autor

**Luiz Coutinho**: [@luiizmurdoki](https://github.com/luiizmurdoki)
