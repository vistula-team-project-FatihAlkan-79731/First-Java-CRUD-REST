package com.example.bookcatalog;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * REST API for books. It uses the same {@link BookRepository} as the Vaadin
 * user interface, so the API and the UI always work on the same data.
 *
 * @author Fatih Alkan (79731)
 */
@RestController
@RequestMapping("/api/books")
public class BookRestController {

	private final BookRepository repository;

	public BookRestController(BookRepository repository) {
		this.repository = repository;
	}

	/**
	 * GET /api/books - all books (200).
	 * Optional filters: ?title=sol and/or ?author=lem (part of the text, case-insensitive).
	 */
	@GetMapping
	public List<Book> getBooks(@RequestParam(required = false) String title,
			@RequestParam(required = false) String author) {
		boolean byTitle = StringUtils.hasText(title);
		boolean byAuthor = StringUtils.hasText(author);

		if (byTitle && byAuthor) {
			return repository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCase(title.trim(), author.trim());
		}
		if (byTitle) {
			return repository.findByTitleContainingIgnoreCase(title.trim());
		}
		if (byAuthor) {
			return repository.findByAuthorContainingIgnoreCase(author.trim());
		}
		return repository.findAll();
	}

	/** GET /api/books/{id} - one book (200) or 404 Not Found. */
	@GetMapping("/{id}")
	public Book getBook(@PathVariable Long id) {
		return findOrThrow(id);
	}

	/** POST /api/books - create a book: 201 Created with a Location header, or 400 Bad Request. */
	@PostMapping
	public ResponseEntity<Book> createBook(@Valid @RequestBody BookRequest request) {
		Book book = new Book();
		request.copyTo(book);
		Book saved = repository.save(book);

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
			.path("/{id}")
			.buildAndExpand(saved.getId())
			.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	/** PUT /api/books/{id} - replace all fields of a book: 200, 400 or 404. */
	@PutMapping("/{id}")
	public Book updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest request) {
		Book book = findOrThrow(id);
		request.copyTo(book);
		return repository.save(book);
	}

	/** DELETE /api/books/{id} - 204 No Content, or 404 if the book does not exist. */
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
		Book book = findOrThrow(id);
		repository.delete(book);
		return ResponseEntity.noContent().build();
	}

	private Book findOrThrow(Long id) {
		return repository.findById(id).orElseThrow(() -> new BookNotFoundException(id));
	}

}
