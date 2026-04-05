package com.wheres.api.ingestion.application.usecase;

import com.wheres.api.account.domain.entity.Account;
import com.wheres.api.account.domain.repository.AccountRepository;
import com.wheres.api.ingestion.application.gateway.OvertureDataGateway;
import com.wheres.api.placeOwner.domain.entity.PlaceOwner;
import com.wheres.api.placeOwner.domain.repository.PlaceOwnerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ImportOvertureDataUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ImportOvertureDataUseCase.class);
    private static final String CHARLOTTE_EMAIL = "charlotte@wheres.app";

    private final OvertureDataGateway overtureDataGateway;
    private final PlaceOwnerRepository placeOwnerRepository;
    private final AccountRepository accountRepository;
    private final ImportSinglePoiUseCase importSinglePoiUseCase;

    public ImportOvertureDataUseCase(
            OvertureDataGateway overtureDataGateway,
            PlaceOwnerRepository placeOwnerRepository,
            AccountRepository accountRepository,
            ImportSinglePoiUseCase importSinglePoiUseCase) {
        this.overtureDataGateway = overtureDataGateway;
        this.placeOwnerRepository = placeOwnerRepository;
        this.accountRepository = accountRepository;
        this.importSinglePoiUseCase = importSinglePoiUseCase;
    }

    public ImportResult execute(String sourcePath,
                                double minLat, double maxLat,
                                double minLon, double maxLon) {
        logger.info("Starting Overture import from {} within [{},{}] to [{},{}]",
                sourcePath, minLat, minLon, maxLat, maxLon);

        Account charlotteAccount = accountRepository.findByUsername(CHARLOTTE_EMAIL)
                .orElseThrow(() -> new IllegalStateException(
                        "System account 'charlotte' not found. Create it before running import."));

        PlaceOwner charlotteOwner = placeOwnerRepository.findByAccountId(charlotteAccount.getId())
                .orElseGet(() -> {
                    PlaceOwner newOwner = PlaceOwner.builder()
                            .account(charlotteAccount)
                            .build();
                    return placeOwnerRepository.save(newOwner);
                });

        int[] counters = {0, 0, 0}; // imported, skipped, failed

        overtureDataGateway.readPois(sourcePath, minLat, maxLat, minLon, maxLon)
                .forEach(poi -> {
                    try {
                        if (importSinglePoiUseCase.execute(poi, charlotteOwner)) {
                            counters[0]++;
                        } else {
                            counters[1]++;
                        }
                    } catch (Exception e) {
                        counters[2]++;
                        logger.debug("Failed to import POI {}: {}", poi.id(), e.getMessage());
                    }

                    int total = counters[0] + counters[1] + counters[2];
                    if (total % 500 == 0) {
                        logger.info("Import progress: {} imported, {} skipped, {} failed",
                                counters[0], counters[1], counters[2]);
                    }
                });

        logger.info("Overture import complete: {} imported, {} skipped, {} failed",
                counters[0], counters[1], counters[2]);
        return new ImportResult(counters[0], counters[1], counters[2]);
    }

    public record ImportResult(int imported, int skipped, int failed) {}
}
