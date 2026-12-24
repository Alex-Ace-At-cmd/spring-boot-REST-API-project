package com.example.demo.service;

import com.example.demo.model.Movie;

import java.util.List;


public interface MovieService {


    Movie saveMovie(Movie movie);

    void removeMovieById(Long id);

    Movie updateMovie(Movie movie);

    List<Movie> getAllMovies();

    Movie getMovie(Long id);

    List<Movie> searchMovies(String title);


}
