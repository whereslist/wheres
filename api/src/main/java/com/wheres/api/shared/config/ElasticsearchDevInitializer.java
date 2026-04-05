package com.wheres.api.shared.config;

import com.wheres.api.event.domain.entity.Event;
import com.wheres.api.event.domain.repository.EventRepository;
import com.wheres.api.eventDocument.domain.repository.EventDocumentRepository;
import com.wheres.api.activity.domain.entity.Activity;
import com.wheres.api.activity.domain.repository.ActivityRepository;
import com.wheres.api.activityDocument.domain.repository.ActivityDocumentRepository;
import com.wheres.api.follow.domain.entity.TargetType;
import com.wheres.api.follow.domain.repository.FollowRepository;
import com.wheres.api.person.domain.entity.Person;
import com.wheres.api.person.domain.repository.PersonRepository;
import com.wheres.api.personDocument.domain.repository.PersonDocumentRepository;
import com.wheres.api.place.domain.entity.Place;
import com.wheres.api.place.domain.repository.PlaceRepository;
import com.wheres.api.placeDocument.domain.repository.PlaceDocumentRepository;
import com.wheres.api.product.domain.entity.Product;
import com.wheres.api.product.domain.repository.ProductRepository;
import com.wheres.api.productDocument.domain.repository.ProductDocumentRepository;
import com.wheres.api.announcement.domain.entity.Announcement;
import com.wheres.api.announcement.domain.repository.AnnouncementRepository;
import com.wheres.api.announcementDocument.domain.repository.AnnouncementDocumentRepository;
import com.wheres.api.serviceProviderDocument.application.usecase.IndexServiceProviderUseCase;
import com.wheres.api.serviceProvider.domain.entity.ServiceProvider;
import com.wheres.api.serviceProvider.domain.repository.ServiceProviderRepository;
import com.wheres.api.post.domain.entity.Post;
import com.wheres.api.post.domain.repository.PostRepository;
import com.wheres.api.postDocument.domain.repository.PostDocumentRepository;
import com.wheres.api.activityDocument.domain.entity.ActivityDocument;
import com.wheres.api.announcementDocument.domain.entity.AnnouncementDocument;
import com.wheres.api.eventDocument.domain.entity.EventDocument;
import com.wheres.api.personDocument.domain.entity.PersonDocument;
import com.wheres.api.placeDocument.domain.entity.PlaceDocument;
import com.wheres.api.postDocument.domain.entity.PostDocument;
import com.wheres.api.productDocument.domain.entity.ProductDocument;
import com.wheres.api.service.domain.entity.Service;
import com.wheres.api.service.domain.repository.ServiceRepository;
import com.wheres.api.serviceDocument.domain.entity.ServiceDocument;
import com.wheres.api.serviceDocument.domain.repository.ServiceDocumentRepository;
import com.wheres.api.serviceProviderDocument.domain.entity.ServiceProviderDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.IndexOperations;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Profile("dev")
public class ElasticsearchDevInitializer {

    private static final Logger logger = LoggerFactory.getLogger(ElasticsearchDevInitializer.class);

        private static final List<Class<?>> ROOT_DOCUMENT_ENTITIES = List.of(
            PersonDocument.class,
            EventDocument.class,
            ActivityDocument.class,
            PlaceDocument.class,
            ProductDocument.class,
            ServiceDocument.class,
            AnnouncementDocument.class,
            ServiceProviderDocument.class,
            PostDocument.class
        );

    private final ElasticsearchOperations elasticsearchOperations;
    private final PersonRepository personRepository;
    private final PersonDocumentRepository personDocumentRepository;
    private final FollowRepository followRepository;
    private final EventRepository eventRepository;
    private final EventDocumentRepository eventDocumentRepository;
    private final ActivityRepository activityRepository;
    private final ActivityDocumentRepository activityDocumentRepository;
    private final PlaceRepository placeRepository;
    private final PlaceDocumentRepository placeDocumentRepository;
    private final ProductRepository productRepository;
    private final ProductDocumentRepository productDocumentRepository;
    private final ServiceRepository serviceRepository;
    private final ServiceDocumentRepository serviceDocumentRepository;
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementDocumentRepository announcementDocumentRepository;
    private final ServiceProviderRepository serviceProviderRepository;
    private final IndexServiceProviderUseCase indexServiceProviderUseCase;
    private final PostRepository postRepository;
    private final PostDocumentRepository postDocumentRepository;

    public ElasticsearchDevInitializer(ElasticsearchOperations elasticsearchOperations,
                                       PersonRepository personRepository,
                                       PersonDocumentRepository personDocumentRepository,
                                       FollowRepository followRepository,
                                       EventRepository eventRepository,
                                       EventDocumentRepository eventDocumentRepository,
                                       ActivityRepository activityRepository,
                                       ActivityDocumentRepository activityDocumentRepository,
                                       PlaceRepository placeRepository,
                                       PlaceDocumentRepository placeDocumentRepository,
                                       ProductRepository productRepository,
                                       ProductDocumentRepository productDocumentRepository,
                                       ServiceRepository serviceRepository,
                                       ServiceDocumentRepository serviceDocumentRepository,
                                       AnnouncementRepository announcementRepository,
                                       AnnouncementDocumentRepository announcementDocumentRepository,
                                       ServiceProviderRepository serviceProviderRepository,
                                       IndexServiceProviderUseCase indexServiceProviderUseCase,
                                       PostRepository postRepository,
                                       PostDocumentRepository postDocumentRepository) {
        this.elasticsearchOperations = elasticsearchOperations;
        this.personRepository = personRepository;
        this.personDocumentRepository = personDocumentRepository;
        this.followRepository = followRepository;
        this.eventRepository = eventRepository;
        this.eventDocumentRepository = eventDocumentRepository;
        this.activityRepository = activityRepository;
        this.activityDocumentRepository = activityDocumentRepository;
        this.placeRepository = placeRepository;
        this.placeDocumentRepository = placeDocumentRepository;
        this.productRepository = productRepository;
        this.productDocumentRepository = productDocumentRepository;
        this.serviceRepository = serviceRepository;
        this.serviceDocumentRepository = serviceDocumentRepository;
        this.announcementRepository = announcementRepository;
        this.announcementDocumentRepository = announcementDocumentRepository;
        this.serviceProviderRepository = serviceProviderRepository;
        this.indexServiceProviderUseCase = indexServiceProviderUseCase;
        this.postRepository = postRepository;
        this.postDocumentRepository = postDocumentRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.LOWEST_PRECEDENCE)
    @Transactional(readOnly = true)
    public void runAfterStartup() {
        try {
            recreateIndices();
            synchronizeData();
        } catch (Exception e) {
            logger.error("Failed to synchronize data to Elasticsearch. The application will continue without search functionality. Error: {}", e.getMessage());
            logger.warn("You can manually trigger re-indexing by restarting the application when Elasticsearch is fully available.");
        }
    }

    private void recreateIndices() {
        logger.warn("Recreating all Elasticsearch indices in dev");

        ROOT_DOCUMENT_ENTITIES.forEach(entityType -> {
            IndexOperations indexOps = elasticsearchOperations.indexOps(entityType);
            String indexName = indexOps.getIndexCoordinates().getIndexName();
            if (indexOps.exists()) {
                logger.info("Deleting existing index: {}", indexName);
                indexOps.delete();
            }
            logger.info("Creating new index: {}", indexName);
            indexOps.createWithMapping();
            logger.info("Index '{}' recreated successfully.", indexName);
        });
        logger.info("Index recreation process completed.");
    }

    private void synchronizeData() {
        logger.info("Starting data synchronization for Elasticsearch");

        List<Person> peopleFromDb = personRepository.findAll();
        if (!peopleFromDb.isEmpty()) {
            peopleFromDb.forEach(person -> {
                Long followerCount = followRepository.countFollowers(TargetType.PERSON, person.getId());
                // followerId is account.id, not person.id
                Long followingCount = person.getAccountId() != null
                        ? followRepository.countFollowing(person.getAccountId())
                        : 0L;
                personDocumentRepository.save(person, followerCount, followingCount);
            });
            logger.info("{} Person entities were synchronized to Elasticsearch.", peopleFromDb.size());
        }

        List<Event> eventsFromDb = eventRepository.findAllActiveEvents();
        if (!eventsFromDb.isEmpty()) {
            eventsFromDb.forEach(event -> {
                Long followerCount = followRepository.countFollowers(TargetType.EVENT, event.getId());
                eventDocumentRepository.save(event, followerCount);
            });
            logger.info("{} Event entities were synchronized to Elasticsearch.", eventsFromDb.size());
        }

        List<Activity> activitiesFromDb = activityRepository.findAll();
        if (!activitiesFromDb.isEmpty()) {
            activitiesFromDb.forEach(activityDocumentRepository::save);
            logger.info("{} Activity entities were synchronized to Elasticsearch.", activitiesFromDb.size());
        }

        List<Place> placesFromDb = placeRepository.findAll();
        if (!placesFromDb.isEmpty()) {
            placesFromDb.forEach(place -> {
                Long followerCount = followRepository.countFollowers(TargetType.PLACE, place.getId());
                logger.info("Indexing place: {} - rating: {}, priceRange: {}, followerCount: {}",
                    place.getAlias().getAliasName(),
                    place.getReviewSummary() != null ? place.getReviewSummary().getScore() : null,
                    place.getReviewSummary() != null ? place.getReviewSummary().getPriceRange() : null,
                    followerCount);
                placeDocumentRepository.save(place, followerCount);
            });
            logger.info("{} Place entities were synchronized to Elasticsearch.", placesFromDb.size());
        }

        List<Product> productsFromDb = productRepository.findAll();
        if (!productsFromDb.isEmpty()) {
            productsFromDb.forEach(productDocumentRepository::save);
            logger.info("{} Product entities were synchronized to Elasticsearch.", productsFromDb.size());
        }

        List<Service> servicesFromDb = serviceRepository.findAll();
        if (!servicesFromDb.isEmpty()) {
            servicesFromDb.forEach(serviceDocumentRepository::save);
            logger.info("{} Service entities were synchronized to Elasticsearch.", servicesFromDb.size());
        }

        List<Announcement> announcementsFromDb = announcementRepository.findAll();
        if (!announcementsFromDb.isEmpty()) {
            announcementsFromDb.forEach(announcementDocumentRepository::save);
            logger.info("{} Announcement entities were synchronized to Elasticsearch.", announcementsFromDb.size());
        }

        List<ServiceProvider> serviceProvidersFromDb = serviceProviderRepository.findAll();
        if (!serviceProvidersFromDb.isEmpty()) {
            serviceProvidersFromDb.forEach(indexServiceProviderUseCase::execute);
            logger.info("{} ServiceProvider entities were synchronized to Elasticsearch.", serviceProvidersFromDb.size());
        }

        List<Post> postsFromDb = postRepository.findAll();
        if (!postsFromDb.isEmpty()) {
            postsFromDb.forEach(postDocumentRepository::save);
            logger.info("{} Post entities were synchronized to Elasticsearch.", postsFromDb.size());
        }

        logger.info("Data synchronization for Elasticsearch completed.");
    }
}
