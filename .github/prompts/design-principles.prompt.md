# Wheres — Design Principles

These 12 principles guide every UI/UX decision in the Wheres platform. They are non-negotiable. If a design violates any of these, it must be reworked.

Brand colors: `#f99c57` (orange), `#4a90e2` (blue).

---

## 1. Zero corporativo

Nada de uppercase, letter-spacing, grids rígidos, cinzas frios, ícones de dashboard, seções com bordas formais. Material Design é corporativo por padrão — sempre sobrescrever os defaults. Se parece um painel de gestão, está errado.

## 2. Amigo contando

A UI é uma pessoa mostrando coisas, não um sistema listando dados. Separadores de tempo parecem timestamps de chat (centralizados, pequenos, casual), não headers de seção. Cards são convites, não registros de banco de dados. O tom é "olha o que tem pra fazer!", não "resultados encontrados: 12".

## 3. Teste do idoso / criança

Hierarquia visual óbvia com UMA ação por card. Tap targets grandes. Cada card é auto-explicativo — não depende de ler um header de seção pra entender. Se precisa pensar, falhou. Se um idoso não entende em 2 segundos, a plataforma falhou.

## 4. Foto primeiro, texto depois

Conteúdo visual domina. Cards verticais com foto grande pra itens importantes. O olho vê a imagem antes de ler qualquer texto. Texto é apoio importante, não protagonista.

## 5. Paleta quente da marca

`#f99c57` (laranja),`#4a90e2` (azul) como âncoras. Backgrounds em creme quente (`#FFF8F5`), textos em marrom quente (`#2D2926`, `#8E8580`). Nunca cinza frio. Nunca verde genérico. Nunca cores que pareçam "enterprise software".

## 6. Sistema invisível

O usuário não deve "ver o sistema". Nada de `type: ACTIVITY`, badges de categoria, labels técnicos, ícones de tipo. Ele vê coisas pra fazer — o nome, o lugar e quando. Se o usuário percebe que existe uma arquitetura por trás, tem abstração de menos.

## 7. Orgânico, não mecânico

Cantos bem arredondados (18-20px), sombras com tom quente (rgba marrom), espaçamento generoso, animações suaves de "pop". Nada de bordas retas, sombras cinza, transições lineares. Tudo deve parecer feito à mão, não gerado por máquina.

## 8. Alegria, não ansiedade

Sem patterns de urgência/FOMO. O único indicador de urgência é um pulse dot suave pra "acontecendo agora". O resto é convidativo, relaxado — como se você tivesse todo o tempo do mundo. A plataforma convida, nunca pressiona.

## 9. Bangalô, não arranha-céu

Estrutura mínima. A UI é quase invisível — só o suficiente pra segurar o conteúdo. Sem nesting complexo, sem chrome pesado, sem decoração que não seja o conteúdo em si. Um bangalô é um teto, uns pilares, e o oceano faz o resto.

## 10. A beleza vem do conteúdo, não do frame

A UI não tenta SER bonita com gradients, sombras elaboradas e efeitos. Ela é um quadro simples. A beleza vem das fotos, dos nomes, dos lugares, das pessoas. O bangalô é madeira simples — quem olha vê o oceano, não a parede.

## 11. Cardápio de praia

Mostra menos, mostra maior. Um bar de praia tem 5 drinks num quadro de giz, não 50 num menu de couro. Se a tela tem muitos cards, é cidade. Se tem 3-4 coisas grandes e claras, é praia. Densidade de informação é o oposto do que queremos.

## 12. Pessoas, não categorias

Mostra o elemento humano. Quem tá fazendo, quem vai. Não tipos abstratos e ícones de sistema. Na praia você não vê "CATEGORIA: ESPORTE AQUÁTICO" — você vê o João surfando.
