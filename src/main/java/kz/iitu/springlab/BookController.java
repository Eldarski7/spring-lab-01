package kz.iitu.springlab;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BookController {
    private final BookService service;

    public BookController(BookService service) { this.service = service; }

    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/books")
    public String list(Model model) {
        model.addAttribute("books", service.findAll());
        return "books";
    }

    @PostMapping("/books")
    public String create(@RequestParam("title") String title) {
        service.add(title);
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String delete(@PathVariable("id") long id) {
        service.delete(id);
        return "redirect:/books";
    }
}