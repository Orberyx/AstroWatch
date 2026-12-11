# Integração com a NASA

Este pacote consulta o serviço Near Earth Object Web Service (NeoWs) e converte as respostas para os modelos do AstroWatch.

## Organização

- `NasaApiConfig.java` — obtém a chave da variável de ambiente `NASA_API_KEY`, utilizando `DEMO_KEY` quando não há chave própria configurada.
- `NasaApiService.java` — realiza requisições ao endpoint `/neo/rest/v1/feed` e transforma as respostas em objetos de domínio.
- `SincronizacaoNasaService.java` — sincroniza os dados dos próximos sete dias com o banco por meio de `AsteroideDAO` e `AproximacaoDAO`.
- [dto/](dto/) — classes que representam a estrutura da resposta da API (`FeedResponseDto`, `AsteroideDto` e `AproximacaoDto`).
- [mapper/](mapper/) — classes que convertem os DTOs em objetos de domínio (`AsteroideMapper` e `AproximacaoMapper`).

A comunicação depende de acesso à internet e da disponibilidade da API. Uma chave própria pode ser configurada no ambiente sem alterar o código nem publicá-la no GitHub.
