# Plano: Wheres vs Craigslist — Comunidade Vence Classificados

## TL;DR

O Craigslist é um **quadro de avisos morto** — sem identidade, sem confiança, sem conexão humana. A força do Wheres é ser uma **comunidade viva com contexto geográfico e social**. Para vencer, não é preciso copiar o Craigslist — é preciso fazer com que produtos, serviços e necessidades brotem organicamente da vida comunitária, com confiança, reputação e relevância local. O plano foca em 5 frentes: (1) ativar o sistema de Posts como base social, (2) criar a entidade Announcement como expressão humana de necessidade comunitária, (3) expandir o modelo de Product/Service para serem mais sociais e menos transacionais, (4) turbinar Search e Feed para surfar no contexto comunitário, e (5) construir confiança através de sinais sociais.

---

## Diagnóstico: Onde Vocês Já Vencem

| Dimensão | Craigslist | Wheres |
|----------|-----------|--------|
| Identidade | Anônimo, sem perfil | Alias com reputação, QR code, fotos |
| Confiança | Zero — golpes endêmicos | Reviews, followers, favorites, histórico |
| Descoberta | Busca por texto + cidade | Elasticsearch multi-índice + geo-proximidade + feed por relevância |
| Comunidade | Inexistente | Follow, Favorite, Feed social, Feed comunitário com hero card |
| Contexto local | Cidade genérica | Raio em km, "happening now", "trending", "new nearby" |
| Estrutura de dados | Texto livre | Campos estruturados (preço, condição, entrega, negociável, etc.) |
| i18n | Só inglês | pt-BR + en-US com categorias traduzidas |

**Conclusão**: Tecnologicamente vocês já são 10x superiores. O gap está em **completude funcional** e **fluxo de usuário** que transforme essa infraestrutura em experiência irresistível.

---

## Diagnóstico: O Que Falta

1. **Sem Posts/Social timeline** — o `PostEntity` está comentado. Sem isso, o feed social é só "coisas que as pessoas que eu sigo publicaram para vender". Não tem conversa, não tem vida.
2. **Sem Announcements** — "procuro um encanador", "achei um cachorro", "doo sofá" não têm onde morar. Isso é o coração da comunidade.
3. **Product sem reviews** — `ReviewedEntityType` só aceita PLACE e SERVICE. Produto fica sem reputação social.
4. **Categorias de Product são um enum de 10 valores** — `ProductCategory` tem `GENERAL, ELECTRONICS, VEHICLES, REAL_ESTATE, CLOTHING, FURNITURE, SPORTS, BOOKS_MEDIA, TOOLS, FOOD`. Nenhuma subcategoria. Service usa o sistema de Category do banco (i18n), mas Product não.
5. **Follow/Favorite não contemplam Product/Service** — `AliasType` é só `PLACE, PERSON, EVENT`. Não dá para "salvar" um produto ou serviço nos favoritos.
6. **Search sem filtros de categoria para Product** — o `SearchController` aceita `condition`, `minPrice`, `maxPrice`, `currency`, mas não `category` para produtos. No frontend, `category` está no `SearchFilter` model mas não é enviado ao backend.
7. **Sort no search** — frontend tem `sortBy` (relevance/name/rating/date/distance) no model mas não envia ao backend.
8. **Report sem backend** — o modal de denúncia existe no frontend mas não há controller backend.
9. **Sem seller rating / trust score** — não existe reputação agregada do vendedor como pessoa (só do serviço/lugar individual).

---

## Steps

### Fase 1 — Ativar o Coração Social (Posts)

**1.1** Descomentar e completar o `PostEntity`. Implementar o domínio completo seguindo o padrão Boundary-Control-Entity:
   - `Post` (domain entity) com `author` (Alias), `contents` (List\<Content\>), `parentPost` (para replies), `mentions` (List\<Alias\>)
   - `ContentType` enum: `TEXT`, `IMAGE`, `LINK` (evitar `POLL` no MVP — complexidade desnecessária)
   - Use cases: `CreatePostUseCase`, `DeletePostUseCase`, `GetPostsByAliasUseCase`, `GetPostRepliesUseCase`
   - Controller: `POST /api/auth/posts`, `DELETE /api/auth/posts/{id}`, `GET /api/public/posts?alias=`, `GET /api/public/posts/{id}/replies`

**1.2** Criar `PostFeedSource` e `CommunityPostFeedSource` para injetar posts no feed social e comunitário. Adicionar `POST` ao `FeedItemType` enum. Posts de aliases seguidos aparecem no feed social; posts com localização aparecem no feed comunitário.

**1.3** No frontend, criar o componente de timeline no perfil do alias (`/:aliasName`) e no feed. Post card com: avatar do autor, texto, imagens, timestamp, reply count. Botão de "postar" disponível para qualquer alias (pessoa, lugar, evento).

**Por que isso importa**: Um café pode postar "Hoje temos bolo de cenoura fresquinho!". Uma pessoa pode postar "Alguém conhece um bom mecânico por aqui?". **Isso é comunidade. Isso é o que o Craigslist nunca vai ter.**

---

### Fase 2 — Entidade Announcement (A Necessidade Humana)

**2.1** Criar a entidade `Announcement` como pacote `com.wheres.api.announcement`:
   - **Filosofia**: Não é um "classificado". É uma pessoa expressando uma necessidade ou oferta à comunidade. A linguagem deve ser humana, não comercial.
   - **Campos essenciais**:
     - `id` (UUID), `slug` (String)
     - `ownerAccountId` (UUID), `ownerAlias` (Alias)
     - `title` (String, max 100)
     - `description` (String, TEXT)
     - `announcementType` enum: `LOOKING_FOR` (procura-se), `OFFERING` (oferece-se/doação), `LOST_AND_FOUND` (perdidos e achados), `COMMUNITY` (avisos gerais — "cuidado com buraco na rua X")
     - `status` enum: `ACTIVE`, `RESOLVED`, `EXPIRED`
     - `address` / `place` (opcional — geo-localização)
     - `contactPhone`, `contactEmail` (opcional)
     - `photoUrls` (List\<String\>)
     - `expiresAt` (Instant — auto-expira em 30 dias por padrão)
     - `createdAt`, `updatedAt`
   - **SEM preço** — se tem preço, é Product ou Service. Announcement é para necessidades não-transacionais ou de valor indeterminado.

**2.2** API REST seguindo o padrão existente:
   - `POST /api/auth/announcements` — criar
   - `PUT /api/auth/announcements/{slug}` — editar
   - `DELETE /api/auth/announcements/{slug}` — deletar
   - `PATCH /api/auth/announcements/{slug}/status` — marcar como resolvido
   - `GET /api/public/announcements/{slug}` — ver
   - `GET /api/public/announcements?q=&type=&page=` — buscar
   - `POST /api/auth/announcements/{slug}/photos` — upload de foto

**2.3** Indexar no Elasticsearch como `AnnouncementDocument` no índice `announcements`. Registrar `AnnouncementSearchProvider` no `SearchProviderRegistry`. Adicionar `announcement` como tipo no search.

**2.4** Criar `AnnouncementFeedSource` e `CommunityAnnouncementFeedSource`. Adicionar `ANNOUNCEMENT` ao `FeedItemType`. No feed comunitário seccionado, criar seção `community_board` (order 5) — "O que a vizinhança precisa".

**2.5** No frontend: ativar o botão "Announcement" (ícone `campaign`) no wizard de criação. Criar `AnnouncementCreateComponent`, `AnnouncementDetailComponent`, `AnnouncementSearchComponent` seguindo o padrão dos demais.

**2.6** Rota `/announcements` para busca e `/a/:slug` para detalhe.

**Por que isso importa**: "Procuro alguém para passear com meu cachorro às terças", "Achei uma carteira na praça central", "Doando roupas de bebê" — são necessidades humanas que o Craigslist resolve com texto morto. No Wheres, têm localização, perfil do autor com reputação, feed comunitário, e expiração automática.

---

### Fase 3 — Product e Service Mais Sociais

**3.1** Migrar `ProductCategory` de enum para o sistema de `Category` do banco (igual a Service/Place):
   - Categorias ilimitadas e extensíveis sem deploy
   - i18n automático (pt-BR, en-US)
   - Subcategorias via `sectionCategory`
   - Busca por categoria via endpoint existente `GET /api/public/categories/search`
   - **Documento de referência**: CPC (Central Product Classification) Ver. 2.1 — padrão da ONU complementar ao ISIC Rev 5
   - Usar `sectionCategory = "PRODUCT"` para separar categorias de produto das de serviço/lugar
   - Mapeamento CPC → Categorias de Produto do Wheres:

| CPC Division | Categoria Wheres | Exemplo |
|-------------|-----------------|---------|
| 27-29 (Electrical equipment) | Eletrônicos | Celulares, laptops, TVs |
| 49 (Motor vehicles) | Veículos | Carros, motos, bicicletas |
| 28 (Wearing apparel) | Roupas & Acessórios | Camisetas, sapatos, bolsas |
| 38 (Furniture) | Móveis | Sofás, mesas, estantes |
| 21-24 (Food products) | Alimentos | Orgânicos, artesanais |
| 32-33 (Chemical products) | Saúde & Beleza | Cosméticos, suplementos |
| 36-37 (Rubber/plastic/glass) | Casa & Jardim | Decoração, utensílios |
| 41-43 (Machinery) | Ferramentas | Furadeiras, chaves |
| 38 (Sports goods, toys) | Esportes & Lazer | Equipamentos, jogos |
| 32 (Books, printed matter) | Livros & Mídia | Livros, vinis, DVDs |
| 39 (Musical instruments) | Instrumentos Musicais | Guitarras, teclados |
| 38 (Baby articles) | Bebê & Infantil | Carrinhos, roupas |
| 38 (Jewelry) | Joias & Relógios | Anéis, colares |
| 38 (Art, collectibles) | Arte & Colecionáveis | Quadros, moedas |
| 17 (Animal products) | Pets | Rações, acessórios |
| 53 (Constructions) | Materiais de Construção | Cimento, pisos |
| 54 (Real estate) | Imóveis | Apartamentos, terrenos |
| — | Outros | Catch-all |

**3.2** Adicionar review de Product — incluir `PRODUCT` no enum `ReviewedEntityType`. Reusar toda a infra existente de reviews (`ReviewSummary` embedded, score/priceRange/averageSpent calculados). Adicionar endpoints `POST /api/auth/products/{slug}/review`, `GET /api/public/products/{slug}/reviews` no `ProductController` (igual ao padrão do `ServiceController`).

**3.3** Criar `PRODUCT` e `SERVICE` no enum `FavoriteTargetType` para permitir salvar produtos/serviços como favoritos. Adicionar campo `targetSlug` no `Favorite` como alternativa ao `targetAliasName`, usado quando o target é PRODUCT ou SERVICE.

**3.4** Adicionar o conceito de **Seller Reputation** (trust score): um score agregado no `Person` baseado em:
   - Média das reviews dos seus produtos + serviços
   - Quantidade de transações (produtos marcados como SOLD)
   - Idade da conta
   - Exibir como badge no perfil e nos cards de produto/serviço

**3.5** Adicionar campo `tags` (List\<String\>) em Product e Service para busca por termos livres que não são categorias. Ex: "vintage", "artesanal", "orgânico", "urgente". Indexar no Elasticsearch.

---

### Fase 4 — Search Inteligente

**4.1** Adicionar `category` como parâmetro de filtro no `SearchController` e nos providers de Product/Service no Elasticsearch. Conectar o campo `category` que já existe no `SearchFilter` do frontend.

**4.2** Implementar `sortBy` no backend — aceitar o parâmetro no `SearchController` e delegar para Elasticsearch:
   - `relevance` — score padrão do ES (já funciona)
   - `date` — sort por `createdAt` DESC
   - `price_asc` / `price_desc` — sort por `price`
   - `rating` — sort por `rating` DESC
   - `distance` — sort por distância quando lat/lon fornecidos

**4.3** Adicionar **search suggestions** baseadas em buscas populares da região. Criar entidade `SearchLog` que registra queries + lat/lon. Endpoint `GET /api/public/search/trending?lat=&lon=` que retorna as 10 queries mais frequentes no raio.

**4.4** **Unified search experience**: quando o usuário busca "encanador", o search deve retornar:
   - Serviços de encanamento (alta relevância)
   - Announcements do tipo LOOKING_FOR mencionando encanador
   - Posts mencionando encanador
   - Produtos relacionados (ferramentas de encanamento)
   
   Isso já funciona com a busca multi-índice — basta indexar announcements e posts no ES e registrar os providers.

---

### Fase 5 — Sinais de Confiança (O Que Mata Craigslist)

**5.1** Implementar o backend do Report: `ReportController` com `POST /api/auth/reports`, entidade `Report` com `reporterAlias`, `targetAlias/Slug`, `reason` (enum: SPAM, FRAUD, INAPPROPRIATE, MISLEADING, OTHER), `description`. Isso fecha o gap entre o modal do frontend que já existe e o backend.

**5.2** **Selo de verificação**: campo `verified` booleano no `Person`/`Place` — inicialmente setado manualmente (admin). No card e perfil, exibir ícone de verificação. Isso é um trust signal poderoso.

**5.3** **"Membro desde"**: já existe `createdAt` no Person. Exibir no perfil e nos cards de produto/serviço como "Membro desde Jan 2025". Tempo na plataforma = confiança.

**5.4** **Response rate**: quando o chat for implementado no futuro, medir taxa de resposta. Por enquanto, exibir `viewCount` nos produtos como "X pessoas viram este item" — prova social.

---

## Fluxo de Usuário Superior — O Que as Pessoas Buscam

O fluxo do Craigslist: **Entrar → Escolher cidade → Escolher categoria → Ler lista de texto → Clicar → Ver texto com foto ruim → Mandar email → Torcer para não ser golpe.**

O fluxo do Wheres deve ser:

1. **Abrir o app → Feed comunitário personalizado pelo GPS** — Hero card mostra o evento acontecendo agora OU o produto trending OU o announcement "Procuro babá para sábado". Seções: "Acontecendo agora", "Novidades perto de você", "O que a vizinhança precisa", "Tendências", "Favoritos locais".

2. **Buscar "bicicleta"** → Resultados unificados: produto bicicleta à venda (com fotos, preço, estado, reviews do vendedor) + serviço de conserto de bicicleta (com rating 4.8) + announcement "Procuro bicicleta infantil usada" + post de um lugar "Oficina do João" dizendo "Promoção de revisão de bike esta semana!".

3. **Clicar no produto** → Página com fotos organizadas, vendedor com badge "Membro desde 2024", 15 vendas anteriores, score 4.6, "Entrega ou retirada", preço negociável. Botão de "Salvar nos favoritos".

4. **Postar necessidade** → "Procuro alguém para montar um armário" → Announcement tipo LOOKING_FOR → aparece no feed comunitário da região → alguém que oferece serviço de montagem vê e responde.

5. **Perfil do vendedor** → Timeline com posts, produtos à venda, serviços oferecidos, reviews recebidas, selo verificado, "8 seguidores", "Membro desde 2024".

**Esse fluxo é impossível no Craigslist. É isso que vence.**

---

## Prioridade de Implementação

| Prioridade | Step | Impacto | Esforço |
|-----------|------|---------|---------|
| 🔴 P0 | 2 (Announcements) | Alto — preenche o gap mais visível | Médio — segue padrão idêntico ao Product |
| 🔴 P0 | 3.1 (Categories dinâmicas via CPC 2.1) | Alto — produto sem categorias adequadas é inutilizável | Baixo — infra de Category já existe |
| 🟡 P1 | 3.2 (Product reviews) | Alto — confiança | Baixo — infra de Review já existe |
| 🟡 P1 | 4.1-4.2 (Search filters + sort) | Alto — usabilidade | Baixo — ES queries simples |
| 🟡 P1 | 5.1 (Report backend) | Alto — segurança | Baixo — CRUD simples |
| 🟡 P1 | 3.3 (Favorite p/ Product/Service) | Médio — engajamento | Médio — refatorar FavoriteTargetType |
| 🟢 P2 | 1 (Posts) | Alto mas complexo | Alto — sistema novo completo |
| 🟢 P2 | 3.4 (Seller reputation) | Médio — confiança | Médio — agregação + UI |
| 🟢 P2 | 4.3 (Search trending) | Médio — discovery | Médio — novo sistema |
| 🔵 P3 | 5.2-5.3 (Verificação + membro desde) | Baixo — incremental | Baixo |
| 🔵 P3 | 3.5 (Tags) | Médio — discovery | Baixo |

---

## Verification

- **Announcements**: criar um announcement tipo LOOKING_FOR com localização → verificar que aparece no feed comunitário de quem está no raio → buscar pelo texto no search → verificar que aparece nos resultados unificados
- **Product Categories**: migrar ProductCategory de enum para Category → verificar que produtos existentes mantêm categoria → criar produto com nova categoria que antes não existia
- **Product Reviews**: criar review em um produto → verificar `ReviewSummary` recalculado → verificar que aparece no feed social de quem segue o reviewer
- **Search**: buscar com `category` + `sortBy=price_asc` → verificar ordenação correta → buscar com `type=announcement` → verificar resultados
- **Report**: enviar report via modal existente do frontend → verificar que `Report` entity é persistida no banco
- **Testes**: cada feature deve ter testes unitários nos use cases + teste de integração no controller (seguindo padrão existente em `src/test/`)

---

## Decisions

- **Announcement SEM preço**: se tem preço, é Product ou Service. Announcement é para necessidades comunitárias.
- **Announcement com expiração automática (30 dias)**: evita acúmulo de conteúdo morto (problema do Craigslist).
- **Posts como P2, não P0**: são o coração social mas têm alta complexidade. Announcements resolvem 80% do gap comunitário com 30% do esforço.
- **Mensageria mantida como está**: telefone/email por enquanto. Reduz complexidade e mantém simplicidade.
- **Mapa para depois**: foco em completude funcional antes de UX avançada.
- **Sem monetização agora**: todas as features gratuitas, foco em crescimento e comunidade.
- **Product categories migradas para DB via CPC 2.1**: elimina o código rígido do enum de 10 valores e aproveita toda a infra de i18n + sections que já existe para Service/Place. Usa CPC Ver. 2.1 (complementar ao ISIC Rev 5 já usado para serviços) como documento de referência.
