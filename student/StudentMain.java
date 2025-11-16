package student;

import rs.ac.bg.etf.sab.operations.*;
import rs.ac.bg.etf.sab.tests.TestHandler;
import rs.ac.bg.etf.sab.tests.TestRunner;

public class StudentMain {
    public static void main(String[] args) throws Exception {
        GeneralOperations generalOperations = new um220244_GeneralOperations();
        GenresOperations genresOperations = new um220244_GenresOperations();
        MoviesOperations moviesOperations = new um220244_MoviesOperations();
        RatingsOperations ratingsOperation = new um220244_RatingsOperations();
        TagsOperations tagsOperations = new um220244_TagsOperations();
        UsersOperations usersOperations = new um220244_UsersOperations();
        WatchlistsOperations watchlistsOperations = new um220244_WatchlistsOperations();

        TestHandler.createInstance(
                genresOperations,
                moviesOperations,
                ratingsOperation,
                tagsOperations,
                usersOperations,
                watchlistsOperations,
                generalOperations);
        TestRunner.runTests();
    }
}