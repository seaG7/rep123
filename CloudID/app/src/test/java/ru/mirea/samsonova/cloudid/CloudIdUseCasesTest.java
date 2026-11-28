package ru.mirea.samsonova.cloudid;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import ru.mirea.samsonova.cloudid.domain.ClassifyCloudUseCase;
import ru.mirea.samsonova.cloudid.domain.ContinueAsGuestUseCase;
import ru.mirea.samsonova.cloudid.domain.DeleteSightingUseCase;
import ru.mirea.samsonova.cloudid.domain.GetCloudCatalogUseCase;
import ru.mirea.samsonova.cloudid.domain.GetCloudDetailsUseCase;
import ru.mirea.samsonova.cloudid.domain.GetMyAtlasUseCase;
import ru.mirea.samsonova.cloudid.domain.IdentifyCloudUseCase;
import ru.mirea.samsonova.cloudid.domain.LoginUseCase;
import ru.mirea.samsonova.cloudid.domain.LogoutUseCase;
import ru.mirea.samsonova.cloudid.domain.RegisterUseCase;
import ru.mirea.samsonova.cloudid.domain.SaveSightingUseCase;
import ru.mirea.samsonova.cloudid.domain.SelectPhotoFromGalleryUseCase;
import ru.mirea.samsonova.cloudid.domain.models.CatalogLoad;
import ru.mirea.samsonova.cloudid.domain.models.Classification;
import ru.mirea.samsonova.cloudid.domain.models.CloudType;
import ru.mirea.samsonova.cloudid.domain.models.IdentificationResult;
import ru.mirea.samsonova.cloudid.domain.models.Sighting;
import ru.mirea.samsonova.cloudid.domain.models.User;
import ru.mirea.samsonova.cloudid.domain.repository.AtlasRepository;
import ru.mirea.samsonova.cloudid.domain.repository.AuthCallback;
import ru.mirea.samsonova.cloudid.domain.repository.AuthRepository;
import ru.mirea.samsonova.cloudid.domain.repository.CloudClassifierRepository;
import ru.mirea.samsonova.cloudid.domain.repository.CloudRepository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class CloudIdUseCasesTest {

    private static class FakeAuthRepository implements AuthRepository {
        User current = new User(0, "guest", true, "");

        @Override
        public void login(String email, String password, AuthCallback callback) {
            current = new User(1, email, false, "2026-11-28");
            callback.onSuccess();
        }

        @Override
        public void register(String email, String password, AuthCallback callback) {
            current = new User(2, email, false, "2026-11-28");
            callback.onSuccess();
        }

        @Override
        public void continueAsGuest() {
            current = new User(0, "guest", true, "");
        }

        @Override
        public User getProfile() {
            return current;
        }

        @Override
        public void logout() {
            current = new User(0, "guest", true, "");
        }
    }

    private static class FakeAtlasRepository implements AtlasRepository {
        final List<Sighting> items = new ArrayList<>();
        int nextId = 1;

        @Override
        public boolean save(Sighting sighting) {
            items.add(new Sighting(nextId++, sighting.getCloudCode(), sighting.getCloudName(),
                    sighting.getNote(), sighting.getTakenAt(), sighting.getPhotoUri()));
            return true;
        }

        @Override
        public List<Sighting> getAll() {
            return new ArrayList<>(items);
        }

        @Override
        public boolean deleteById(int id) {
            return items.removeIf(item -> item.getId() == id);
        }
    }

    private static class FakeCloudRepository implements CloudRepository {
        final List<CloudType> catalog = Arrays.asList(
                new CloudType("Cu", "Кучевые", "Cumulus", "file:///android_asset/clouds/Cu.jpg", "Описание Cu"),
                new CloudType("Ci", "Перистые", "Cirrus", "file:///android_asset/clouds/Ci.jpg", "Описание Ci")
        );

        @Override
        public List<CloudType> getLocalCatalog() {
            return catalog;
        }

        @Override
        public List<CloudType> getCatalog() {
            return catalog;
        }

        @Override
        public String lastWarning() {
            return "";
        }

        @Override
        public CloudType getDetails(String code) {
            for (CloudType type : catalog) {
                if (type.getCode().equals(code)) {
                    return type;
                }
            }
            return null;
        }
    }

    @Test
    public void loginAndRegisterValidateEmailAndPassword() {
        FakeAuthRepository auth = new FakeAuthRepository();
        LoginUseCase login = new LoginUseCase(auth);
        RegisterUseCase register = new RegisterUseCase(auth);

        AtomicReference<String> error = new AtomicReference<>();
        AtomicBoolean ok = new AtomicBoolean(false);
        AuthCallback cb = new AuthCallback() {
            @Override
            public void onSuccess() {
                ok.set(true);
            }

            @Override
            public void onError(String message) {
                error.set(message);
            }
        };

        login.execute("invalid-email", "123456", cb);
        assertFalse(ok.get());
        assertNotNull(error.get());

        error.set(null);
        register.execute("user@mirea.ru", "123", cb);
        assertFalse(ok.get());
        assertNotNull(error.get());

        error.set(null);
        login.execute("user@mirea.ru", "123456", cb);
        assertTrue(ok.get());
        assertFalse(auth.getProfile().isGuest());
        assertEquals("user@mirea.ru", auth.getProfile().getLogin());

        new LogoutUseCase(auth).execute();
        assertTrue(auth.getProfile().isGuest());
    }

    @Test
    public void guestCannotSaveOrViewAtlasWhileSignedInUserCanSaveAndDelete() {
        FakeAuthRepository auth = new FakeAuthRepository();
        FakeAtlasRepository atlas = new FakeAtlasRepository();
        SaveSightingUseCase save = new SaveSightingUseCase(atlas, auth);
        GetMyAtlasUseCase getAtlas = new GetMyAtlasUseCase(atlas, auth);
        DeleteSightingUseCase delete = new DeleteSightingUseCase(atlas, auth);

        new ContinueAsGuestUseCase(auth).execute();
        assertFalse(save.execute(new Sighting(0, "Cu", "Кучевые", "Заметка", "2026-11-28", "")));
        assertTrue(getAtlas.execute().isEmpty());

        auth.login("olga@mirea.ru", "secret12", new AuthCallback() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {}
        });

        assertTrue(save.execute(new Sighting(0, "Cu", "Кучевые", "Над парком", "2026-11-28", "")));
        List<Sighting> saved = getAtlas.execute();
        assertEquals(1, saved.size());
        assertEquals("Над парком", saved.get(0).getNote());

        assertTrue(delete.execute(saved.get(0).getId()));
        assertTrue(getAtlas.execute().isEmpty());
    }

    @Test
    public void identifyCloudCombinesClassifierAndCatalogDetails() {
        FakeCloudRepository clouds = new FakeCloudRepository();
        CloudClassifierRepository classifier = nhwc -> Collections.singletonList(
                new Classification("Ci", "Перистые", 0.94f)
        );
        IdentifyCloudUseCase identify = new IdentifyCloudUseCase(
                new ClassifyCloudUseCase(classifier),
                new GetCloudDetailsUseCase(clouds)
        );

        IdentificationResult result = identify.execute(new float[1]);
        assertNotNull(result.getCloudType());
        assertEquals("Ci", result.getCloudType().getCode());
        assertEquals(1, result.getTopMatches().size());

        CatalogLoad load = new GetCloudCatalogUseCase(clouds).execute();
        assertEquals(2, load.getTypes().size());
    }

    @Test
    public void selectPhotoValidatesUriSchemes() {
        SelectPhotoFromGalleryUseCase useCase = new SelectPhotoFromGalleryUseCase();
        assertEquals("file:///tmp/sky.jpg", useCase.execute("  file:///tmp/sky.jpg "));
        assertEquals("content://media/1", useCase.execute("content://media/1"));
        assertEquals("", useCase.execute("not_a_uri"));
        assertEquals("", useCase.execute(null));
    }
}
