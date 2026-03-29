package com.wheres.api.shared.config;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.alias.domain.entity.Alias;
import com.wheres.api.alias.domain.model.AliasType;
import com.wheres.api.channel.domain.entity.Channel;
import com.wheres.api.channel.domain.repository.ChannelRepository;
import com.wheres.api.community.domain.entity.Community;
import com.wheres.api.community.domain.entity.CommunityMember;
import com.wheres.api.community.domain.model.CommunityMemberStatus;
import com.wheres.api.community.domain.model.CommunityRole;
import com.wheres.api.community.domain.model.CommunityVisibility;
import com.wheres.api.community.domain.repository.CommunityMemberRepository;
import com.wheres.api.community.domain.repository.CommunityRepository;
import com.wheres.api.message.domain.entity.Message;
import com.wheres.api.message.domain.repository.MessageRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.topic.domain.entity.Topic;
import com.wheres.api.topic.domain.repository.TopicRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Component
@org.springframework.context.annotation.Profile("dev")
@Order(11)
public class DevCommunityInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DevCommunityInitializer.class);

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final ChannelRepository channelRepository;
    private final TopicRepository topicRepository;
    private final MessageRepository messageRepository;
    private final AccountRepository accountRepository;
    private final PersonRepository personRepository;

    public DevCommunityInitializer(
            CommunityRepository communityRepository,
            CommunityMemberRepository communityMemberRepository,
            ChannelRepository channelRepository,
            TopicRepository topicRepository,
            MessageRepository messageRepository,
            AccountRepository accountRepository,
            PersonRepository personRepository) {
        this.communityRepository = communityRepository;
        this.communityMemberRepository = communityMemberRepository;
        this.channelRepository = channelRepository;
        this.topicRepository = topicRepository;
        this.messageRepository = messageRepository;
        this.accountRepository = accountRepository;
        this.personRepository = personRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        logger.info("Checking test communities...");

        // ── Crystal Cove Mystery Gang ────────────────────────────────────
        Account fred    = findAccount("fred@mysterymachine.com");
        Account daphne  = findAccount("daphne@mysterymachine.com");
        Account velma   = findAccount("velma@mysterymachine.com");
        Account shaggy  = findAccount("shaggy@mysterymachine.com");
        Account scooby  = findAccount("scooby@mysterymachine.com");

        if (fred != null) {
            seedCrystalCoveCommunity(fred, daphne, velma, shaggy, scooby);
        }

        // ── New York City ────────────────────────────────────────────────
        Account bobdylan   = findAccount("bobdylan@greenwich.com");
        Account kerouac    = findAccount("jackkerouac@greenwich.com");
        Account ginsberg   = findAccount("allenginsberg@greenwich.com");
        Account baez       = findAccount("joanbaez@greenwich.com");
        Account vanronk    = findAccount("davevanronk@greenwich.com");
        Account peter      = findAccount("peter@dailybugle.com");
        Account mj         = findAccount("mj@midtown.edu");
        Account ned        = findAccount("ned@midtown.edu");
        Account tony       = findAccount("tony@starkindustries.com");
        Account steve      = findAccount("steve@avengers.org");
        Account natasha    = findAccount("natasha@avengers.org");

        if (bobdylan != null) {
            seedNewYorkCommunity(bobdylan, kerouac, ginsberg, baez, vanronk,
                    peter, mj, ned, tony, steve, natasha);
        }
    }

    // ── Crystal Cove ─────────────────────────────────────────────────────

    private void seedCrystalCoveCommunity(Account fred, Account daphne,
                                          Account velma, Account shaggy, Account scooby) {
        String aliasName = "crystalcovemysterygang";

        if (communityRepository.findByAliasName(aliasName).isPresent()) {
            logger.info("Community '{}' already exists — skipping", aliasName);
            return;
        }

        Community community = communityRepository.save(Community.builder()
                .ownerAccountId(fred.getId())
                .profile(new com.wheres.api.shared.feature.domain.entity.Profile(
                        "Crystal Cove Mystery Gang",
                        "The official community for Crystal Cove's finest mystery solvers. "
                                + "Sharing clues, sightings, and the occasional Scooby Snack recipe.",
                        null))
                .alias(new Alias(null, aliasName, AliasType.COMMUNITY))
                .about("We solve mysteries in Crystal Cove and keep the town safe from ghosts, "
                        + "ghouls, and the occasional Old Man Jenkins in a costume. "
                        + "Founded by Fred Jones after one too many unsolved hauntings.")
                .guidelines("1. No unmasking villains without evidence\n"
                        + "2. Scooby Snacks are for sharing\n"
                        + "3. Traps must be approved by Fred\n"
                        + "4. Jinkies, zoinks, and jeepers are all valid exclamations")
                .locationHint("Crystal Cove, CA")
                .visibility(CommunityVisibility.PUBLIC)
                .tags(List.of("mystery", "crystal-cove", "detective", "community"))
                .build());

        UUID cid = community.getId();

        // Members
        addMember(cid, fred.getId(),    CommunityRole.OWNER);
        addMember(cid, daphne.getId(),  CommunityRole.ADMIN);
        addMember(cid, velma.getId(),   CommunityRole.MODERATOR);
        addMember(cid, shaggy.getId(),  CommunityRole.MEMBER);
        addMember(cid, scooby.getId(),  CommunityRole.MEMBER);

        // Channels
        Channel geral = createChannel(aliasName + "-geral", cid, "Geral",
                "Canal geral da community", 0, true);
        Channel clues = createChannel(aliasName + "-pistas", cid, "Pistas e Mistérios",
                "Compartilhe pistas e mistérios encontrados pela cidade", 1, false);
        Channel food = createChannel(aliasName + "-comida", cid, "Comida",
                "Os melhores lugares para comer em Crystal Cove (curadoria do Shaggy)", 2, false);
        Channel events = createChannel(aliasName + "-eventos", cid, "Eventos",
                "Eventos e encontros da gangue", 3, false);

        // Topics + Messages — Geral
        Alias fredAlias   = getPersonAlias(fred.getId());
        Alias velmaAlias  = getPersonAlias(velma.getId());
        Alias shaggyAlias = getPersonAlias(shaggy.getId());
        Alias daphneAlias = getPersonAlias(daphne.getId());
        Alias scoobyAlias = getPersonAlias(scooby.getId());

        Topic welcome = createTopic(aliasName + "-geral-boas-vindas", geral.getId(), cid,
                fred.getId(), fredAlias, "Bem-vindos à community!", true, hoursAgo(48));
        addMessage(welcome, fred.getId(), fredAlias,
                "Galera, bem-vindos ao nosso espaço oficial! Aqui vamos organizar nossas investigações e manter todo mundo atualizado.", hoursAgo(48));
        addMessage(welcome, velma.getId(), velmaAlias,
                "Ótima iniciativa, Fred! Já criei o canal de Pistas e Mistérios pra gente catalogar tudo direitinho.", hoursAgo(47));
        addMessage(welcome, shaggy.getId(), shaggyAlias,
                "Tipo, legal e tal... mas cadê o canal de comida? Um detetive não funciona de estômago vazio!", hoursAgo(46));
        addMessage(welcome, scooby.getId(), scoobyAlias,
                "Rooby Rooby Roo! 🐾", hoursAgo(46));

        // Topics — Pistas e Mistérios
        Topic lighthouse = createTopic(aliasName + "-pistas-farol", clues.getId(), cid,
                velma.getId(), velmaAlias, "Luzes estranhas no farol", false, hoursAgo(24));
        addMessage(lighthouse, velma.getId(), velmaAlias,
                "Alguém mais viu luzes piscando no farol abandonado ontem à noite? Parecia um padrão de código Morse.", hoursAgo(24));
        addMessage(lighthouse, fred.getId(), fredAlias,
                "Interessante! Vou montar uma armadilha lá hoje à noite. Quem topa ir?", hoursAgo(23));
        addMessage(lighthouse, daphne.getId(), daphneAlias,
                "Eu vou! Mas dessa vez podemos NÃO nos separar, por favor?", hoursAgo(22));
        addMessage(lighthouse, shaggy.getId(), shaggyAlias,
                "Tipo, eu e o Scoob vamos ficar no carro. Pra vigiar. De longe. Bem de longe.", hoursAgo(21));

        Topic footprints = createTopic(aliasName + "-pistas-pegadas", clues.getId(), cid,
                fred.getId(), fredAlias, "Pegadas na praia", false, hoursAgo(12));
        addMessage(footprints, fred.getId(), fredAlias,
                "Encontrei pegadas gigantes na praia de Crystal Cove hoje de manhã. Parecem de algum monstro marinho.", hoursAgo(12));
        addMessage(footprints, velma.getId(), velmaAlias,
                "Já analisei as fotos. O padrão da sola é de um tênis tamanho 48. Estamos procurando alguém com pés bem grandes.", hoursAgo(11));

        // Topics — Comida
        Topic sandwich = createTopic(aliasName + "-comida-sanduiche", food.getId(), cid,
                shaggy.getId(), shaggyAlias, "Melhor sanduíche do Malt Shop", false, hoursAgo(6));
        addMessage(sandwich, shaggy.getId(), shaggyAlias,
                "Gente, tipo, o novo sanduíche triplo do Malt Shop é INCRÍVEL. Três camadas de queijo, picles, e Scooby Snacks por cima!", hoursAgo(6));
        addMessage(sandwich, scooby.getId(), scoobyAlias,
                "Rum rum rum! Relicioso! 🥪", hoursAgo(5));

        // Topics — Eventos
        Topic cleanup = createTopic(aliasName + "-eventos-limpeza", events.getId(), cid,
                fred.getId(), fredAlias, "Mutirão de limpeza na praia", false, hoursAgo(3));
        addMessage(cleanup, fred.getId(), fredAlias,
                "Sábado que vem: mutirão de limpeza na praia de Crystal Cove! Vamos manter nossa cidade bonita. Tragam luvas e sacos de lixo.", hoursAgo(3));
        addMessage(cleanup, daphne.getId(), daphneAlias,
                "Combinado! Eu levo o lanche pra todo mundo.", hoursAgo(2));

        logger.info("Created community '{}' with {} members, {} channels, {} topics",
                aliasName, 5, 4, 6);
    }

    // ── New York City ────────────────────────────────────────────────────

    private void seedNewYorkCommunity(Account bobdylan, Account kerouac, Account ginsberg,
                                      Account baez, Account vanronk, Account peter,
                                      Account mj, Account ned, Account tony,
                                      Account steve, Account natasha) {
        String aliasName = "newyorkcity";

        if (communityRepository.findByAliasName(aliasName).isPresent()) {
            logger.info("Community '{}' already exists — skipping", aliasName);
            return;
        }

        Community community = communityRepository.save(Community.builder()
                .ownerAccountId(bobdylan.getId())
                .profile(new com.wheres.api.shared.feature.domain.entity.Profile(
                        "New York City",
                        "A community for the people of New York — artists, heroes, dreamers, and everyone in between.",
                        null))
                .alias(new Alias(null, aliasName, AliasType.COMMUNITY))
                .about("From Greenwich Village coffeehouses to Midtown skyscrapers, "
                        + "this is the gathering place for New Yorkers who want to connect, share, "
                        + "and build something together. The times they are a-changin', "
                        + "but this city never sleeps.")
                .guidelines("1. Respect all neighborhoods and boroughs\n"
                        + "2. No spoiling secret identities\n"
                        + "3. Keep it civil — we're all New Yorkers here\n"
                        + "4. Share, don't spam")
                .locationHint("New York, NY")
                .visibility(CommunityVisibility.PUBLIC)
                .tags(List.of("new-york", "nyc", "culture", "music", "community"))
                .build());

        UUID cid = community.getId();

        // Members
        addMember(cid, bobdylan.getId(),  CommunityRole.OWNER);
        addMember(cid, kerouac.getId(),   CommunityRole.ADMIN);
        addMember(cid, ginsberg.getId(),  CommunityRole.MODERATOR);
        if (baez    != null) addMember(cid, baez.getId(),    CommunityRole.MEMBER);
        if (vanronk != null) addMember(cid, vanronk.getId(), CommunityRole.MEMBER);
        if (peter   != null) addMember(cid, peter.getId(),   CommunityRole.MEMBER);
        if (mj      != null) addMember(cid, mj.getId(),     CommunityRole.MEMBER);
        if (ned     != null) addMember(cid, ned.getId(),     CommunityRole.MEMBER);
        if (tony    != null) addMember(cid, tony.getId(),    CommunityRole.MEMBER);
        if (steve   != null) addMember(cid, steve.getId(),   CommunityRole.MEMBER);
        if (natasha != null) addMember(cid, natasha.getId(), CommunityRole.MEMBER);

        // Channels
        Channel geral = createChannel(aliasName + "-geral", cid, "Geral",
                "Canal geral da community", 0, true);
        Channel music = createChannel(aliasName + "-musica", cid, "Música",
                "Shows, jams, e tudo sobre a cena musical de NYC", 1, false);
        Channel heroes = createChannel(aliasName + "-herois", cid, "Heróis e Vigilantes",
                "Avistamentos, notícias e discussões sobre os heróis da cidade", 2, false);
        Channel gastro = createChannel(aliasName + "-gastronomia", cid, "Gastronomia",
                "As melhores comidas de Nova York — de pizza a falafel", 3, false);
        Channel arts = createChannel(aliasName + "-arte", cid, "Arte e Literatura",
                "Exposições, livros, poesia e expressão artística", 4, false);

        // Aliases
        Alias dylanAlias   = getPersonAlias(bobdylan.getId());
        Alias kerouacAlias = getPersonAlias(kerouac.getId());
        Alias ginsbergAlias = getPersonAlias(ginsberg.getId());
        Alias baezAlias    = baez != null ? getPersonAlias(baez.getId()) : null;
        Alias vanronkAlias = vanronk != null ? getPersonAlias(vanronk.getId()) : null;
        Alias peterAlias   = peter != null ? getPersonAlias(peter.getId()) : null;
        Alias tonyAlias    = tony != null ? getPersonAlias(tony.getId()) : null;
        Alias steveAlias   = steve != null ? getPersonAlias(steve.getId()) : null;
        Alias natashaAlias = natasha != null ? getPersonAlias(natasha.getId()) : null;

        // Topics + Messages — Geral
        Topic welcome = createTopic(aliasName + "-geral-bem-vindos", geral.getId(), cid,
                bobdylan.getId(), dylanAlias, "Bem-vindos a NYC!", true, daysAgo(3));
        addMessage(welcome, bobdylan.getId(), dylanAlias,
                "Come gather 'round, people. Esse é o nosso espaço pra conectar todo mundo que faz parte dessa cidade incrível.", daysAgo(3));
        addMessage(welcome, kerouacAlias != null ? kerouac.getId() : null, kerouacAlias,
                "A estrada sempre nos traz de volta a Nova York. Bom estar aqui com vocês.", daysAgo(3));
        if (tonyAlias != null) {
            addMessage(welcome, tony.getId(), tonyAlias,
                    "Stark Industries aprova esta iniciativa. Eu trouxe os petiscos.", daysAgo(2));
        }
        if (steveAlias != null) {
            addMessage(welcome, steve.getId(), steveAlias,
                    "Fico feliz em ver a comunidade se unindo. Me lembra dos velhos tempos em Brooklyn.", daysAgo(2));
        }

        // Topics — Música
        Topic cafeWha = createTopic(aliasName + "-musica-cafewha", music.getId(), cid,
                bobdylan.getId(), dylanAlias, "Noites no Cafe Wha?", false, daysAgo(2));
        addMessage(cafeWha, bobdylan.getId(), dylanAlias,
                "Toquei umas músicas novas no Cafe Wha? ontem. O café continua forte e o palco continua mágico.", daysAgo(2));
        if (baezAlias != null) {
            addMessage(cafeWha, baez.getId(), baezAlias,
                    "Estou ensaiando um novo arranjo de Diamonds & Rust para sexta. Quem quiser ouvir, aparece!", daysAgo(1));
        }
        if (vanronkAlias != null) {
            addMessage(cafeWha, vanronk.getId(), vanronkAlias,
                    "O Village precisa de mais noites assim. A cena tá viva!", daysAgo(1));
        }

        // Topics — Heróis
        if (peterAlias != null) {
            Topic spidey = createTopic(aliasName + "-herois-aranha", heroes.getId(), cid,
                    peter.getId(), peterAlias, "Avistamento do Homem-Aranha em Queens", false, hoursAgo(18));
            addMessage(spidey, peter.getId(), peterAlias,
                    "Consegui umas fotos INCRÍVEIS do Homem-Aranha ontem em Queens. Ele salvou um gato de uma árvore e depois impediu um assalto. Cara, eu gostaria de ser tão legal.", hoursAgo(18));
            if (tonyAlias != null) {
                addMessage(spidey, tony.getId(), tonyAlias,
                        "Boas fotos, kid. Diz pro seu amigo aranha que o upgrade do traje tá pronto.", hoursAgo(16));
            }
            if (natashaAlias != null) {
                addMessage(spidey, natasha.getId(), natashaAlias,
                        "Técnica decente. Precisa trabalhar a aterrissagem.", hoursAgo(14));
            }
        }

        if (steveAlias != null) {
            Topic brooklyn = createTopic(aliasName + "-herois-brooklyn", heroes.getId(), cid,
                    steve.getId(), steveAlias, "Brooklyn antigamente vs hoje", false, hoursAgo(10));
            addMessage(brooklyn, steve.getId(), steveAlias,
                    "Passei pela minha rua antiga em Brooklyn Heights hoje. O prédio onde eu morava virou um café artesanal de $8 o cappuccino. Os tempos realmente mudaram.", hoursAgo(10));
            if (tonyAlias != null) {
                addMessage(brooklyn, tony.getId(), tonyAlias,
                        "Inflação, Cap. Bem-vindo ao século 21. Mas admito que $8 é absurdo.", hoursAgo(9));
            }
        }

        // Topics — Gastronomia
        Topic pizza = createTopic(aliasName + "-gastronomia-pizza", gastro.getId(), cid,
                kerouac.getId(), kerouacAlias, "Melhor pizza de NYC?", false, daysAgo(1));
        addMessage(pizza, kerouac.getId(), kerouacAlias,
                "Na estrada da vida, só uma coisa é certa: a melhor pizza do mundo está em Nova York. Mas qual? Joe's? Di Fara? L&B Spumoni?", daysAgo(1));
        if (peterAlias != null) {
            addMessage(pizza, peter.getId(), peterAlias,
                    "Joe's Pizza em Greenwich, sem discussão. O dono já me deu pizza de graça uma vez quando eu... tava com muita fome.", hoursAgo(20));
        }
        addMessage(pizza, bobdylan.getId(), dylanAlias,
                "A resposta, my friend, is blowin' in the wind... mas provavelmente é a do Joe's mesmo.", hoursAgo(18));

        // Topics — Arte e Literatura
        Topic poetry = createTopic(aliasName + "-arte-poesia", arts.getId(), cid,
                ginsberg.getId(), ginsbergAlias, "Sarau de poesia no Village", false, hoursAgo(8));
        addMessage(poetry, ginsberg.getId(), ginsbergAlias,
                "Organizando um sarau de poesia no East Village nesse fim de semana. Tragam versos, tragam voz, tragam alma. A cidade precisa ouvir o que vocês têm pra dizer.", hoursAgo(8));
        addMessage(poetry, kerouac.getId(), kerouacAlias,
                "Estarei lá. As melhores palavras são as que saem sem pensar, como jazz em forma de texto.", hoursAgo(7));
        if (steveAlias != null) {
            addMessage(poetry, steve.getId(), steveAlias,
                    "Posso não ser poeta, mas vou levar meu caderno de desenhos. Inspiro melhor ouvindo palavras bonitas.", hoursAgo(6));
        }

        int memberCount = 3; // owner + admin + moderator (always present)
        for (Account a : List.of(baez, vanronk, peter, mj, ned, tony, steve, natasha)) {
            if (a != null) memberCount++;
        }

        logger.info("Created community '{}' with {} members, {} channels",
                aliasName, memberCount, 5);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private Account findAccount(String email) {
        return accountRepository.findByUsername(email).orElse(null);
    }

    private Alias getPersonAlias(UUID accountId) {
        Person person = personRepository.findByAccountId(accountId).orElse(null);
        return person != null ? person.getAlias() : null;
    }

    private void addMember(UUID communityId, UUID accountId, CommunityRole role) {
        communityMemberRepository.save(CommunityMember.builder()
                .communityId(communityId)
                .accountId(accountId)
                .role(role)
                .status(CommunityMemberStatus.ACTIVE)
                .build());
    }

    private Channel createChannel(String slug, UUID communityId, String name,
                                  String description, int position, boolean isDefault) {
        return channelRepository.save(Channel.builder()
                .slug(slug)
                .communityId(communityId)
                .name(name)
                .description(description)
                .position(position)
                .isDefault(isDefault)
                .build());
    }

    private Topic createTopic(String slug, UUID channelId, UUID communityId,
                              UUID authorAccountId, Alias authorAlias, String title,
                              boolean pinned, Instant createdAt) {
        return topicRepository.save(Topic.builder()
                .slug(slug)
                .channelId(channelId)
                .communityId(communityId)
                .authorAccountId(authorAccountId)
                .authorAlias(authorAlias)
                .title(title)
                .pinned(pinned)
                .messageCount(0)
                .lastActivityAt(createdAt)
                .createdAt(createdAt)
                .build());
    }

    private void addMessage(Topic topic, UUID authorAccountId, Alias authorAlias,
                            String content, Instant createdAt) {
        if (authorAccountId == null || authorAlias == null) return;

        messageRepository.save(Message.builder()
                .topicId(topic.getId())
                .authorAccountId(authorAccountId)
                .authorAlias(authorAlias)
                .content(content)
                .createdAt(createdAt)
                .build());

        topic.incrementMessageCount();
        topicRepository.save(topic);
    }

    private Instant hoursAgo(int hours) {
        return Instant.now().minus(hours, ChronoUnit.HOURS);
    }

    private Instant daysAgo(int days) {
        return Instant.now().minus(days, ChronoUnit.DAYS);
    }
}
