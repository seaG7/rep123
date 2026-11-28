package ru.mirea.samsonova.Lesson9;

import org.junit.Test;

import ru.mirea.samsonova.Lesson9.domain.models.Movie;
import ru.mirea.samsonova.Lesson9.domain.repository.MovieRepository;
import ru.mirea.samsonova.Lesson9.domain.usecases.GetFavoriteFilmUseCase;
import ru.mirea.samsonova.Lesson9.domain.usecases.SaveMovieToFavoriteUseCase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MovieUseCasesTest {

    private static class FakeMovieRepository implements MovieRepository {
        private Movie stored = new Movie(-1, "unknown");

        @Override
        public boolean saveMovie(Movie movie) {
            stored = movie;
            return true;
        }

        @Override
        public Movie getMovie() {
            return stored;
        }
    }

    @Test
    public void saveRejectsBlankMovieName() {
        FakeMovieRepository repo = new FakeMovieRepository();
        SaveMovieToFavoriteUseCase save = new SaveMovieToFavoriteUseCase(repo);

        assertFalse(save.execute(new Movie(2, "")));
        assertFalse(save.execute(new Movie(2, "   ")));
        assertEquals("unknown", new GetFavoriteFilmUseCase(repo).execute().getName());
    }

    @Test
    public void saveAndGetFavoriteMovieRoundTrip() {
        FakeMovieRepository repo = new FakeMovieRepository();
        SaveMovieToFavoriteUseCase save = new SaveMovieToFavoriteUseCase(repo);
        GetFavoriteFilmUseCase get = new GetFavoriteFilmUseCase(repo);

        assertTrue(save.execute(new Movie(2, "Interstellar")));
        Movie loaded = get.execute();
        assertEquals(2, loaded.getId());
        assertEquals("Interstellar", loaded.getName());
    }
}
