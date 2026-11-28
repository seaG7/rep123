package ru.mirea.samsonova.cloudid.domain;

import java.util.List;

import ru.mirea.samsonova.cloudid.domain.models.CatalogLoad;
import ru.mirea.samsonova.cloudid.domain.models.CloudType;
import ru.mirea.samsonova.cloudid.domain.repository.CloudRepository;

/** Просмотреть каталог родов */
public class GetCloudCatalogUseCase {
    private final CloudRepository cloudRepository;

    public GetCloudCatalogUseCase(CloudRepository cloudRepository) {
        this.cloudRepository = cloudRepository;
    }

    public List<CloudType> executeLocal() {
        return cloudRepository.getLocalCatalog();
    }

    public CatalogLoad execute() {
        return new CatalogLoad(cloudRepository.getCatalog(), cloudRepository.lastWarning());
    }
}
