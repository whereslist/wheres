# Plano Completo do Wheres — Os 4 Pilares

## Os 4 pilares do Wheres

| Pilar | Pergunta do usuário | Entidades que respondem | Icone |
|---|---|---|---|
| **Marketplace** | "O que posso ter/alugar?" | Products | Carrinho |
| **Servicos** | "Quem resolve meu problema?" | Services + ServiceProviders | Ferramenta |
| **Comunidade** | "Quem é minha tribo?" | Communities | Pessoas |
| **Vida** | "O que posso fazer agora?" | Activities (+ Events) | Raio |

Os 4 juntos formam um ciclo completo:

```
Descubro uma Activity (Yoga no Parque)
  -> Vou, conheço pessoas
    -> Entro na Community (Bem-Estar do Bairro)
      -> Descubro um ServiceProvider (@ProfYoga)
        -> Contrato um Service (aula particular)
          -> Compro um Product (tapete de yoga do @ProfYoga)
            -> Tudo no Wheres, tudo local, tudo conectado
```

Sem o pilar "Vida" (Activity), o ciclo nao tem **porta de entrada organica**. A pessoa precisa já saber o que quer. Com Activity, ela descobre por curiosidade — "o que ta rolando perto de mim?" — e o ciclo começa naturalmente.

---

## O que JÁ EXISTE (completo)

| # | Entidade/Feature | Backend | ES Index | Frontend | Profile |
|---|---|---|---|---|---|
| 1 | **Place** | OK | `places` | OK CRUD + Search | OK |
| 2 | **Event** | OK | `events` | OK CRUD + Search | OK |
| 3 | **Product** | OK | `products` | OK CRUD + Search | — |
| 4 | **Service** | OK | `services` | OK CRUD + Search | — |
| 5 | **ServiceProvider** | OK | `service_providers` | OK CRUD + Search | OK |
| 6 | **Announcement** | OK | `announcements` | OK CRUD + Search | — |
| 7 | **NeighborhoodAlert** | OK | — | OK CRUD + Voting | — |
| 8 | **Review** | OK (Place/Service/SP) | — | OK | — |
| 9 | **Follow** | OK (Person/Place/Event/SP) | — | OK | — |
| 10 | **Favorite** | OK (mesmos targets) | — | OK | — |
| 11 | **Feed** | OK (26 sources) | — | OK (Following + Neighborhood/Mural) | — |
| 12 | **Search** | OK (7 indices) | OK | OK (9 tipos) | — |
| 13 | **Agenda** | OK | — | OK | — |
| 14 | **Account/Auth** | OK | — | OK | — |
| 15 | **Person** | OK | `persons` | OK | OK |
| 16 | **Post** | OK | `posts` | Parcial (card, create, profile) | — |

---

## O que FALTA construir

### FASE 1 — Post (Fundacao social — desbloqueia Community e Activity) [PARCIALMENTE FEITO]

**Por que primeiro:** Post é o atomo de conteudo social. Sem Post, Community nao tem o que mostrar, e Activity nao tem como gerar conversa.

| Item | Descricao |
|---|---|
| **Entidade Post** | `Post { id, ownerAlias, content (texto), mediaUrls[], mentionedEntities[] (alias refs), audienceType (NEIGHBORHOOD/FOLLOWERS/COMMUNITY), audienceId? (communityId), location?, createdAt, updatedAt }` |
| **Mentioned Entities** | Post pode referenciar Place, Event, Product, Service, SP via `@aliasName` -> renderiza como card rico inline |
| **Reacoes** | Like/reactions simples (nao precisa ser complexo no MVP) |
| **Comentarios** | `Comment { id, postId, ownerAlias, content, createdAt }` — flat, sem threading no MVP |
| **ES Index** | `posts` — para busca por conteudo, geo, comunidade |
| **Feed Integration** | `PostFeedSource` (following) + `CommunityPostFeedSource` (vizinhanca) -> posts aparecem no feed principal |
| **Frontend** | Composer (seletor de audiencia: Vizinhanca / Seguidores / Community X), Post card no feed, Post detail com comentarios |
| **AudienceType** | `NEIGHBORHOOD` (aparece no mural/community feed por geo), `FOLLOWERS` (aparece no following feed), `COMMUNITY` (aparece pra membros da community) |

**Deliverables:**
- [x] Backend: Domain entity Post + Comment + Reaction
- [x] Backend: Persistence (JPA), Use Cases (CRUD), REST API
- [x] Backend: PostDocument + ES index `posts`
- [x] Backend: PostFeedSource + NeighborhoodPostFeedSource
- [ ] Frontend: PostComposerComponent (com seletor de audiencia e mention de entidades)
- [x] Frontend: PostCardComponent (para feed) + PostDetailComponent (com comentarios) — parcial
- [x] Frontend: Integracao no feed existente (Following + Neighborhood)

---

### FASE 2 — Community (A tribo — agrega pessoas)

**Por que segundo:** Depende de Post existir (posts sao o conteudo da community). Sem Post, community seria um grupo vazio.

| Item | Descricao |
|---|---|
| **Entidade Community** | `Community { id, alias (COMMUNITY type), name, description, photoUrl, coverUrl, communityType (GEOGRAPHIC/INTEREST/ENTITY_LINKED/INSTITUTIONAL), visibility (PUBLIC/CLOSED/PRIVATE), location (GeoPoint), geoArea? (GeoPolygon), linkedEntityAlias?, creatorAccountId, rules, memberCount, createdAt }` |
| **AliasType** | Novo: `COMMUNITY("CO")` — community ganha alias como as outras entidades |
| **Membership** | `CommunityMember { communityId, accountId, role (ADMIN/MODERATOR/MEMBER), joinedAt }` |
| **Join flow** | PUBLIC -> entra direto / CLOSED -> pede acesso (pedido + aprovacao) / PRIVATE -> so convite |
| **ES Index** | `communities` — busca por nome, tipo, localizacao geo |
| **Feed Integration** | Posts com `audienceType=COMMUNITY` filtram por membership. Filtro por community no feed Following. Posts de communities publicas aparecem no feed Vizinhanca |
| **Profile** | ProfileCommunityComponent — banner, descricao, membros, entidades pinadas, regras. NAO é destino de consumo diario |
| **Entidades Pinadas** | `CommunityPin { communityId, entityAlias, pinnedBy, pinnedAt }` — Places, Events, SPs pinados na community |
| **Frontend** | Busca de communities, join/leave, seletor de audiencia atualizado no PostComposer, filtro no feed |

**Deliverables:**
- [ ] Backend: Domain entity Community + CommunityMember + CommunityPin
- [ ] Backend: AliasType.COMMUNITY("CO"), TargetType.COMMUNITY, Follow/Favorite support
- [ ] Backend: Persistence, Use Cases (Create, Join, Leave, Approve, Pin, CRUD)
- [ ] Backend: CommunityDocument + ES index `communities`
- [ ] Backend: CommunityPostFeedSource atualizado (filtrar por membership)
- [ ] Frontend: CommunitySearchComponent + CommunitySearchCard
- [ ] Frontend: ProfileCommunityComponent (profile page da community)
- [ ] Frontend: CreateCommunityComponent
- [ ] Frontend: Filtro por community no feed Following
- [ ] Frontend: PostComposer atualizado com communities do usuario no seletor de audiencia
- [ ] i18n: `community.*` keys

---

### FASE 3 — Activity (A vida pulsante — o que fazer agora)

**Por que terceiro:** Depende de Place existir (ja existe) e opcionalmente de Community. Activity pode existir sem Community, mas o combo é poderoso.

#### O que é Activity?

Nao é Spot (spot é um lugar, ja é Place). Nao é Community (community é pessoas unidas por vinculo). Nao é Event (event é pontual e organizado).

**Activity** é a unidade atomica de "vida acontecendo":

```
Activity = Lugar + Horario + Interesse + Pessoas
```

Exemplos concretos:

| Activity | Place vinculado | Recorrencia | Vibe |
|---|---|---|---|
| Futebol society | @CampoDoParque | Terca e Quinta, 19h | Qualquer nivel, chega e joga |
| Roda de samba | @BarDoZé | Sexta, 21h | Ao vivo, sem couvert |
| Yoga no parque | @PracaDaLiberdade | Sabado, 7h | Gratuito, traga seu mat |
| Feira de troca | @EscolaMonteAlegre | 1o domingo do mes | Traga o que nao usa |
| Clube do livro | @CaféLetra | Quarta, 19h30 | Livro do mes: Saramago |
| Pedal noturno | @PracaOsorio (saida) | Sexta, 22h | 20km, ritmo moderado |
| Aula de danca | @EstudioMove | Seg/Qua/Sex 18h | Forro, nivel iniciante |

#### O que diferencia Activity de Event?

| | Event | Activity |
|---|---|---|
| Natureza | Acontece uma vez (ou poucas) | **Recorrente, continua** |
| Organizacao | Formal, tem organizador | **Organica, comunitaria** |
| Barreira | Ingresso, inscricao, convite | **Chega e participa** |
| Descoberta | "Vai ter X no dia Y" | **"Sempre tem X aqui"** |
| Ciclo de vida | Nasce -> acontece -> morre | **Nasce -> pulsa -> evolui** |

#### Activity como entidade

| Item | Descricao |
|---|---|
| **Entidade Activity** | `Activity { id, slug, ownerAlias, title, description, place (Alias), schedule (recurrence pattern), category, cost (FREE ou Price), skillLevel (ALL/BEGINNER/INTERMEDIATE/ADVANCED), capacity?, status (ACTIVE/PAUSED/CANCELLED), linkedCommunity? (Alias), photoUrls[], tags[], createdAt, updatedAt }` |
| **Schedule** | Recurrence: `ActivitySchedule { dayOfWeek, startTime, endTime, recurrenceType (WEEKLY/BIWEEKLY/MONTHLY_FIRST/MONTHLY_LAST) }` — calculavel para `nextOccurrence` |
| **Participacao** | `ActivityParticipant { activityId, accountId, status (INTERESTED/GOING/REGULAR), joinedAt }` — "regulares" vs "vou nessa" |
| **ES Index** | `activities` — busca por localizacao (herdada do Place), horario, categoria, nextOccurrence |
| **Feed Integration** | `ActivityFeedSource` — activities proximas com `nextOccurrence` calculado. `HappeningNowFeedSource` atualizado para incluir activities |
| **Killer query** | "O que tem pra fazer perto de mim agora?" -> busca geo + `nextOccurrence <= now + 2h` |
| **Profile** | Activity nao tem profile proprio (nao é um alias). Tem detail page (`/act/:slug`). Aparece no profile do Place vinculado e da Community vinculada |
| **Frontend** | ActivityDetailComponent, ActivitySearchComponent, ActivityCardComponent (no feed), CreateActivityComponent |

**Activity NAO tem endereco proprio — herda do Place vinculado.** Activity sempre tem um `place` obrigatorio. O endereco e lat/long vem do Place.

**Deliverables:**
- [ ] Backend: Domain entity Activity + ActivitySchedule + ActivityParticipant
- [ ] Backend: Persistence, Use Cases (CRUD, Join, Leave, CalculateNextOccurrence)
- [ ] Backend: ActivityDocument + ES index `activities`
- [ ] Backend: ActivityFeedSource + atualizar HappeningNowFeedSource
- [ ] Frontend: ActivityDetailComponent (`/act/:slug`)
- [ ] Frontend: ActivitySearchComponent + ActivitySearchCard
- [ ] Frontend: CreateActivityComponent + EditActivityComponent
- [ ] Frontend: ActivityCardComponent (para feed — com countdown "comeca em 2h")
- [ ] Frontend: Tab "Activities" no profile de Place e Community
- [ ] Frontend: Tela "O que fazer agora?" (discovery view com mapa + lista temporal)
- [ ] i18n: `activity.*` keys

#### Killer feature de descoberta

```
+------------------------------------------+
|  Atividades perto de voce                |
|  Centro, Curitiba - Agora: 18:45        |
|                                          |
|  Acontecendo agora:                      |
|  |-- Yoga no Parque (ate 19:30) - 400m  |
|  +-- Open Mic @BarDaEsquina - 200m      |
|                                          |
|  Em breve:                               |
|  |-- Futebol Society - 19:00 - 1.2km    |
|  +-- Clube do Livro - 19:30 - 800m      |
|                                          |
|  Essa semana:                            |
|  |-- Pedal Noturno - Sex 22h - 500m     |
|  |-- Feira de Troca - Dom 9h - 2km      |
|  +-- +12 atividades                      |
+------------------------------------------+
```

**Nenhum app no mundo faz isso bem.** Google Maps mostra lugares. Eventbrite mostra eventos formais. Meetup é so pra tech/hobby e morreu. Ninguem mostra a **vida pulsante informal e recorrente** de um bairro.

---

### FASE 4 — Notifications (O sistema nervoso)

**Por que quarto:** Com Post, Community e Activity rodando, o volume de eventos que o usuario precisa saber cresce exponencialmente. Sem notificacoes, engagement cai.

| Item | Descricao |
|---|---|
| **Entidade Notification** | `Notification { id, recipientAccountId, type, title, body, entityType, entityId, read, createdAt }` |
| **Tipos** | `NEW_FOLLOWER`, `NEW_REVIEW`, `POST_COMMENT`, `POST_REACTION`, `COMMUNITY_JOIN_REQUEST`, `COMMUNITY_APPROVED`, `ACTIVITY_REMINDER` (30min antes), `ACTIVITY_CANCELLED`, `EVENT_STARTING`, `COMMUNITY_ALERT_NEARBY`, `MENTION_IN_POST` |
| **Canais** | In-app (MVP) -> Push notification (depois) -> Email digest (depois) |
| **Preferencias** | Respeitar AccountPreference — quais tipos o usuario quer receber |
| **Frontend** | NotificationBellComponent no header, NotificationListComponent, badge de contagem, mark as read |

**Deliverables:**
- [ ] Backend: Domain entity Notification + NotificationType enum
- [ ] Backend: NotificationService (create, markRead, list)
- [ ] Backend: Event listeners (FollowCreatedEvent -> Notification, etc.)
- [ ] Backend: REST API (list, count unread, mark read)
- [ ] Frontend: NotificationBellComponent + badge no header
- [ ] Frontend: NotificationListComponent (dropdown ou page)
- [ ] Frontend: Mark as read + deep link para entidade referenciada

---

### FASE 5 — Melhorias em entidades existentes

| Item | Descricao | Prioridade |
|---|---|---|
| **Review para Event** | Adicionar `EVENT` ao `ReviewedEntityType` — "como foi o evento?" | Alta |
| **Review para Product** | Adicionar `PRODUCT` ao `ReviewedEntityType` — "o produto era como descrito?" | Media |
| **NeighborhoodAlert no ES** | Indexar alerts no Elasticsearch para busca geo mais eficiente | Media |
| **Event recurrence** | Eventos recorrentes (complementa Activity — para eventos formais repetitivos) | Baixa |

---

## Mapa de dependencias

```
FASE 1: Post
  (fundacao social)
        |
        v
FASE 2: Community
  (depende de Post para ter conteudo)
        |
        v
FASE 3: Activity
  (depende de Place [OK], opcionalmente Community)
        |
        v
FASE 4: Notifications
  (depende de tudo — Post, Community, Activity
   geram eventos que precisam de notificacao)

FASE 5: Melhorias
  (paralela, pode intercalar com qualquer fase)
```

---

## Community — Endereço e Geo

Community **depende do tipo**:

| Tipo | Tem endereco/geo? | Como? |
|---|---|---|
| **Geographic** | Sim — poligono ou ponto + raio | É a definicao da community. "Moradores do Jardim Botanico" = poligono do bairro |
| **Interest + Local** | Regiao textual + ponto central aproximado | "Ciclistas do Centro" -> centro de Curitiba como ponto de referencia, sem poligono preciso |
| **Entity-linked** | Herda do entity vinculado | "Comunidade do @CafeDoBeco" -> lat/lng do Place |
| **Institutional** | Herda ou define proprio | Prefeitura pode ter poligono do bairro, escola tem endereco |

```
Community
|-- address: String (opcional)        <- endereco textual
|-- location: GeoPoint (opcional)     <- lat/lng para busca geo
|-- geoArea: GeoPolygon (opcional)    <- so para GEOGRAPHIC
+-- linkedEntity: Alias (opcional)    <- se ENTITY_LINKED, herda location
```

`location` é obrigatorio na pratica (todo community tem uma regiao) mas pode ser preenchido de formas diferentes:
- Geographic -> centroide do poligono
- Interest -> ponto central da regiao de referencia
- Entity-linked -> lat/lng da entidade
- Institutional -> endereco da instituicao

---

## Resumo dos 4 pilares com entidades

```
+----------------------------------------------------------+
|                      WHERES                               |
|                                                           |
|  MARKETPLACE            SERVICOS                          |
|  |-- Product [OK]       |-- Service [OK]                 |
|  +-- Announcement [OK]  +-- ServiceProvider [OK]          |
|                                                           |
|  COMUNIDADE             VIDA                              |
|  |-- Community [FASE 2] |-- Activity [FASE 3]            |
|  |-- Post [FASE 1]      |-- Event [OK]                   |
|  +-- NeighborhoodAlert  +-- HappeningNow [OK] (feed)     |
|      [OK]                                                 |
|                                                           |
|  INFRAESTRUTURA                                           |
|  |-- Place [OK]         |-- Review [OK]                  |
|  |-- Person [OK]        |-- Follow/Favorite [OK]         |
|  |-- Alias [OK]         |-- Feed (26 sources) [OK]       |
|  |-- Search (7 idx) [OK]|-- Agenda [OK]                  |
|  |-- Account/Auth [OK]  +-- Notification [FASE 4]        |
|                                                           |
|  [OK] = existe     [FASE N] = precisa construir          |
+----------------------------------------------------------+
```

## Estimativa de escopo por fase

| Fase | Entidades novas | ES Index novo | Feed Sources novos | Frontend components novos |
|---|---|---|---|---|
| **1 — Post** | Post, Comment, Reaction | `posts` | 2 | ~6 |
| **2 — Community** | Community, Member, Pin | `communities` | 1-2 | ~8 |
| **3 — Activity** | Activity, Schedule, Participant | `activities` | 1-2 | ~7 |
| **4 — Notifications** | Notification | — | — | ~3 |
| **5 — Melhorias** | — | — | — | ~2 |
