package com.example.demo.controller;


import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.RoleService;
import com.example.demo.service.UserDetailsServiceImpl;
import jakarta.validation.Valid;
import com.example.demo.model.Movie;
import com.example.demo.service.MovieService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import java.security.Principal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;


@Controller
public class MovieController {

    private final MovieService movieService;
    private final UserDetailsServiceImpl userDetailsService;
    private final RoleService roleService;


    public MovieController(MovieService movieService, UserDetailsServiceImpl userDetailsService,
                           RoleService roleService) {
        this.movieService = movieService;
        this.userDetailsService = userDetailsService;

        this.roleService = roleService;
    }

    @GetMapping("/admin/users")
    public String users() {
        return "users";
    }

    @GetMapping("/admin")
    public String homeAdmin() {
        return "redirect:/admin/users";
    }

    @GetMapping("/movies")
    public String movies(Model model) {
        model.addAttribute("movies", movieService.getAllMovies());
        model.addAttribute("newMovie", new Movie());
        return "movies";
    }

    @PostMapping("/movies/delete")
    public String deleteMovie(Movie movie) {
        movieService.removeMovieById(movie.getId());
        return "redirect:/movies";
    }

    @GetMapping("/movies/new")
    public String newMovie(Model model) {
        model.addAttribute("newMovie", new Movie());
        return "add";
    }

    @PostMapping("/movies/add")
    public String addMovie(@Valid @ModelAttribute("newMovie") Movie movies,
                           BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "add";
        }
        movieService.saveMovie(movies);
        return "redirect:/movies";
    }



    @PostMapping("/movies/edit")
    public String updateMovie(@Valid @ModelAttribute("editMovie") Movie movies,
                              BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("movies", movieService.getAllMovies());

            String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", "Ошибка редактирования: " + errorMessage);

            return "movies";
        }
        movieService.updateMovie(movies);
        return "redirect:/movies";
    }



//    @GetMapping("/admin/users")
//    public String users(Model model) {
//        model.addAttribute("allRoles",roleService.findAll());
//        model.addAttribute("users",userDetailsService.findAllUsers());
//        model.addAttribute("newUser", new User());
//        return "users";
//    }

    @PostMapping("/admin/users/delete")
    public String deleteUser(User user) {
        userDetailsService.deleteUserById(user.getId());
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/users/new")
    public String newUser(Model model) {
        model.addAttribute("newUser", new User());
        model.addAttribute("allRoles", roleService.findAll());
        return "addUser";
    }

    @PostMapping("/admin/users/add")
    public String addUser(@Valid @ModelAttribute("newUser") User user,
                           BindingResult bindingResult, Model model) {
        if (user.getSelectedRoleIds() == null || user.getSelectedRoleIds().isEmpty()) {
            bindingResult.rejectValue("selectedRoleIds", "error.user", "Please select at least one role");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("allRoles", roleService.findAll());
            return "addUser";
        }
        Set<Role> selectedRoles = new HashSet<>(
                roleService.findAllById(user.getSelectedRoleIds())
        );

        userDetailsService.registerUserByAdmin(
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                selectedRoles
        );

        return "redirect:/admin/users";
    }


    @PostMapping("/admin/users/edit")
    public String updateUsers(@Valid  @ModelAttribute("editUser") User form,
                              BindingResult bindingResult, Model model) {
        if (form.getSelectedRoleIds() == null || form.getSelectedRoleIds().isEmpty()) {
            bindingResult.rejectValue("selectedRoleIds", "error.user", "Please select at least one role");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("users", userDetailsService.findAllUsers());
            model.addAttribute("allRoles", roleService.findAll());

            String errorMessage = bindingResult.getAllErrors().get(0).getDefaultMessage();
            model.addAttribute("errorMessage", "Ошибка редактирования: " + errorMessage);

            return "users";
        }
        userDetailsService.updateUser(form.getId(), form);
        return "redirect:/admin/users";
    }
}


