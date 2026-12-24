package com.example.demo.controller;

import com.example.demo.model.Movie;
import com.example.demo.model.User;
import com.example.demo.service.MovieService;
import com.example.demo.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class MovieRestController {

    private final MovieService movieService;
    private final UserDetailsServiceImpl userDetailsService;

    public MovieRestController(MovieService movieService, UserDetailsServiceImpl userDetailsService) {
        this.movieService = movieService;
        this.userDetailsService = userDetailsService;
    }

    // 1. Получить данные текущего авторизованного пользователя (для профиля и навбара)
    @GetMapping("/user/current")
    public ResponseEntity<User> getCurrentUser(@AuthenticationPrincipal User user) {
        User currentUser = userDetailsService.findUserById(user.getId());
        return ResponseEntity.ok(currentUser);
    }

    // 2. Получить список всех фильмов
    @GetMapping("/movies")
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    // 3. Получить один фильм по ID (для модалки редактирования)
    @GetMapping("/movies/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getMovie(id));
    }

    // 4. Добавить новый фильм
    @PostMapping("/movies")
    public ResponseEntity<?> createMovie(@Valid @RequestBody Movie movie, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }
        Movie saved = movieService.saveMovie(movie);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // 5. Обновить фильм
    @PutMapping("/movies/{id}")
    public ResponseEntity<?> updateMovie(@PathVariable Long id,
                                         @Valid @RequestBody Movie movie,
                                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            List<String> errors = bindingResult.getAllErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList());
            return ResponseEntity.badRequest().body(errors);
        }
        movie.setId(id);
        movieService.saveMovie(movie);
        return ResponseEntity.ok().build();
    }

    // 6. Удалить фильм
    @DeleteMapping("/movies/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.removeMovieById(id);
        return ResponseEntity.noContent().build();
    }
}

