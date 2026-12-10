package kz.iitu.springlab;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class BookService {
    private final Map<Long, String> books = new LinkedHashMap<>();
    private long nextId = 1;

    public BookService() {
        add("Dune");
        add("1984");
    }

    public Map<Long, String> findAll() { return books; }

    public void add(String title) { books.put(nextId++, title); }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long id) { books.remove(id); }
}
