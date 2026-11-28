package ru.mirea.samsonova.cloudid.domain;

import ru.mirea.samsonova.cloudid.domain.repository.AuthRepository;

/** Продолжить как гость */
public class ContinueAsGuestUseCase {
    private final AuthRepository authRepository;

    public ContinueAsGuestUseCase(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void execute() {
        authRepository.continueAsGuest();
    }
}
