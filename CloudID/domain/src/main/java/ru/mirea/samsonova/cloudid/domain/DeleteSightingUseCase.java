package ru.mirea.samsonova.cloudid.domain;

import ru.mirea.samsonova.cloudid.domain.models.User;
import ru.mirea.samsonova.cloudid.domain.repository.AtlasRepository;
import ru.mirea.samsonova.cloudid.domain.repository.AuthRepository;

/** Удалить наблюдение из атласа */
public class DeleteSightingUseCase {
    private final AtlasRepository atlasRepository;
    private final AuthRepository authRepository;

    public DeleteSightingUseCase(AtlasRepository atlasRepository, AuthRepository authRepository) {
        this.atlasRepository = atlasRepository;
        this.authRepository = authRepository;
    }

    public boolean execute(int sightingId) {
        if (sightingId <= 0) {
            return false;
        }
        User user = authRepository.getProfile();
        if (user == null || user.isGuest()) {
            return false;
        }
        return atlasRepository.deleteById(sightingId);
    }
}
