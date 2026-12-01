package com.example.bookcatalog;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * JSON body of POST /api/books and PUT /api/books/{id}.
 * The id is not part of the body: it is generated (POST) or taken from the URL (PUT).
 */
public record BookRequest(

		@NotBlank(message = "Title is required")
		@Size(max = 200, message = "Title can have at most 200 characters")
		String title,

		@NotBlank(message = "Author is required")
		@Size(max = 100, message = "Author can have at most 100 characters")
		String author,

		@Size(max = 50, message = "Genre can have at most 50 characters")
		String genre,

		@Min(value = 0, message = "Publication year cannot be negative")
		@Max(value = 2100, message = "Publication year cannot be later than 2100")
		Integer publicationYear) {

	/** Copies the values from this request into a book entity. */
	void copyTo(Book book) {
		book.setTitle(title.trim());
		book.setAuthor(author.trim());
		book.setGenre(genre);
		book.setPublicationYear(publicationYear);
	}

}
