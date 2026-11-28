package ru.mirea.samsonova.cloudid.domain;

import java.util.List;

import ru.mirea.samsonova.cloudid.domain.models.Classification;
import ru.mirea.samsonova.cloudid.domain.models.CloudType;
import ru.mirea.samsonova.cloudid.domain.models.IdentificationResult;

/** Определить облако по фото: включает классификацию моделью и получение карточки рода */
public class IdentifyCloudUseCase {
    private final ClassifyCloudUseCase classifyCloudUseCase;
    private final GetCloudDetailsUseCase getCloudDetailsUseCase;

    public IdentifyCloudUseCase(ClassifyCloudUseCase classifyCloudUseCase,
                                GetCloudDetailsUseCase getCloudDetailsUseCase) {
        this.classifyCloudUseCase = classifyCloudUseCase;
        this.getCloudDetailsUseCase = getCloudDetailsUseCase;
    }

    public IdentificationResult execute(float[] nhwc224) {
        List<Classification> top = classifyCloudUseCase.execute(nhwc224);
        String code = top.isEmpty() ? "Cu" : top.get(0).getCode();
        CloudType details = getCloudDetailsUseCase.execute(code);
        return new IdentificationResult(details, top);
    }
}
