package com.example.bookcatalog;

/**
 * Thrown when a book with the requested id does not exist.
 * {@link ApiExceptionHandler} turns it into 404 Not Found.
 */
public class BookNotFoundException extends RuntimeException {

	public BookNotFoundException(Long id) {
		super("Book with id " + id + " was not found");
	}

}
